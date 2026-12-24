"""What the checks read in the samples of a sound and in its file."""

from pathlib import Path

import numpy as np
import pytest

from sounds import checks
from sounds.synth import Audio

RATE = 48_000
LEVEL = (-20.0, -3.0)


def stereo(*channels: Audio) -> Audio:
    return np.stack(channels if len(channels) > 1 else channels * 2, axis=1)


def sine(hertz: float, seconds: float = 1) -> Audio:
    return 0.5 * np.sin(2 * np.pi * hertz * np.arange(int(seconds * RATE)) / RATE)


@pytest.fixture
def file(tmp_path: Path) -> Path:
    path = tmp_path / "sound.wav"
    path.write_bytes(b"RIFF" + bytes(96))
    return path


def test_measures_length_loudness_and_size(file: Path) -> None:
    found = checks.measure(stereo(sine(440, 0.5)), LEVEL, file, loop=False)
    assert (found.seconds, found.loudness, found.peak, found.size) == (
        0.5,
        -20,
        -3,
        100,
    )


def test_measures_when_a_sound_begins(file: Path) -> None:
    audio = np.concatenate([np.zeros(RATE // 50), sine(440, 0.1)])
    found = checks.measure(stereo(audio), LEVEL, file, loop=False)
    assert found.onset == pytest.approx(0.02, abs=0.001)


def test_measures_the_first_and_last_sample(file: Path) -> None:
    audio = np.full(100, 0.1)
    audio[-1] = 0.001
    found = checks.measure(stereo(audio), LEVEL, file, loop=False)
    assert (found.start_level, found.end_level) == pytest.approx((-20, -60))


def test_measures_the_loss_in_mono(file: Path) -> None:
    bass = sine(60)
    found = checks.measure(stereo(bass, -0.5 * bass), LEVEL, file, loop=False)
    assert (found.mono_loss > 3, found.bass_mono_loss > 3) == (True, True)


def test_measures_the_share_that_hurts(file: Path) -> None:
    found = checks.measure(stereo(sine(10_000) + sine(500)), LEVEL, file, loop=False)
    assert found.harsh == pytest.approx(0.5, abs=0.01)


@pytest.mark.parametrize(("hertz", "present"), [(14_000, True), (9000, False)])
def test_measures_whether_the_highs_are_there(
    file: Path, hertz: float, *, present: bool
) -> None:
    audio = sine(500) + 0.05 * sine(hertz)
    found = checks.measure(stereo(audio), LEVEL, file, loop=False)
    assert (found.highs > -60) == present


def test_measures_no_jump_where_a_loop_goes_on(file: Path) -> None:
    found = checks.measure(stereo(sine(440)), LEVEL, file, loop=True)
    assert found.seam_jump <= 1


def test_measures_the_jump_at_the_seam_of_a_loop(file: Path) -> None:
    found = checks.measure(stereo(sine(440.25)), LEVEL, file, loop=True)
    assert found.seam_jump > 2


def test_measures_a_step_of_the_level_at_the_seam(file: Path) -> None:
    audio = sine(440) * np.linspace(0.3, 1, RATE)
    found = checks.measure(stereo(audio), LEVEL, file, loop=True)
    assert found.seam_step > 6


@pytest.mark.parametrize("header", [b"Xing", b"Info"])
def test_notices_the_header_that_names_the_delay(tmp_path: Path, header: bytes) -> None:
    path = tmp_path / "sound.mp3"
    path.write_bytes(b"\xff\xfb\xb4\x64" + bytes(32) + header + bytes(100))
    assert checks.measure(stereo(sine(440)), LEVEL, path, loop=False).xing

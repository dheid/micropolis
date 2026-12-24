"""The formats of the sound files and what the game plays of them."""

from pathlib import Path

import numpy as np
import pytest

from fakes import FakePrograms
from sounds import files

RATE = 48_000
LOOP = np.arange(2 * RATE, dtype=float).reshape(-1, 1)


@pytest.mark.parametrize(
    ("seconds", "loop", "mp3"), [(2, False, False), (2.1, False, True), (1, True, True)]
)
def test_makes_long_sounds_and_loops_mp3(
    seconds: float, *, loop: bool, mp3: bool
) -> None:
    assert files.is_mp3(np.zeros(int(seconds * RATE)), loop=loop) == mp3


def test_puts_the_end_of_a_loop_before_it_and_its_start_after_it() -> None:
    found = files.padded(LOOP)
    assert (found[0, 0], found[-1, 0], len(found)) == (
        len(LOOP) - 4800,
        4799,
        len(LOOP) + 9600,
    )


def test_plays_a_wav_file_whole() -> None:
    assert len(files.played(LOOP, Path("a.wav"), loop=False)) == len(LOOP)


def test_cuts_the_delay_of_an_mp3_file() -> None:
    assert files.played(LOOP, Path("a.mp3"), loop=False)[0, 0] == 1105


def test_plays_of_a_loop_what_lies_between_run_in_and_run_out() -> None:
    decoded = np.arange(1105 + 9600 + 9600 + 431, dtype=float)
    found = files.played(decoded, Path("a.mp3"), loop=True)
    assert (found[0], len(found)) == (1105 + 4800, 9600)


def test_writes_a_short_sound_as_dithered_wav(
    fake: FakePrograms, tmp_path: Path
) -> None:
    files.write(np.zeros(RATE), tmp_path, "tick", loop=False)
    assert "dither_method=triangular" in " ".join(fake.commands[-1])


@pytest.mark.parametrize(("seconds", "loop"), [(3, False), (8, True)])
def test_writes_every_mp3_without_the_header_of_its_delay(
    fake: FakePrograms, tmp_path: Path, seconds: int, *, loop: bool
) -> None:
    files.write(np.zeros(seconds * RATE), tmp_path, "long", loop=loop)
    command = fake.commands[-1]
    assert command[command.index("-write_xing") + 1] == "0"


@pytest.mark.usefixtures("fake")
def test_refuses_a_loop_of_a_broken_tenth_of_a_second(tmp_path: Path) -> None:
    with pytest.raises(SystemExit, match="whole tenths of a second"):
        files.write(np.zeros(8 * RATE + 1), tmp_path, "wind", loop=True)


def test_hears_a_mono_file_on_both_speakers(fake: FakePrograms) -> None:
    fake.audio = np.ones((10, 1), np.float32)
    found = files.heard(Path("a.wav"), 1, loop=False)
    assert found.shape == (10, 2)


def test_sets_the_loudness_by_a_constant_gain(fake: FakePrograms) -> None:
    fake.audio = np.ones((10, 1), np.float32)
    fake.momentary = -20.0
    files.leveled(np.zeros(10), -23)
    assert "volume=-3.00dB" in " ".join(fake.commands[-1])

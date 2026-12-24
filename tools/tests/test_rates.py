"""The blocks of the music that the sound effects use at another sample rate."""

from typing import Any

import numpy as np
import numpy.typing as npt
import pytest

import filters
import studio
import synth

FAST = 96_000
Audio = npt.NDArray[np.floating[Any]]


def sine(hertz: float, seconds: float = 0.5) -> Audio:
    return np.sin(2 * np.pi * hertz * np.arange(int(seconds * FAST)) / FAST)


def strongest(audio: Audio) -> float:
    size = 1 << 19
    mono = audio if audio.ndim == 1 else audio.sum(1)
    return float(np.abs(np.fft.rfft(mono, size)).argmax() * FAST / size)


def click(seconds: float = 0.5) -> Audio:
    audio = np.zeros((int(seconds * FAST), 2))
    audio[0] = 1
    return audio


def test_shapes_a_sound_of_another_rate_at_its_frequencies() -> None:
    def below(frequencies: Audio) -> Audio:
        return np.asarray((frequencies < 750).astype(float))

    found = filters.shaped(sine(1000), below, FAST)
    assert np.abs(found[FAST // 8 : -FAST // 8]).max() < 0.1


def test_cuts_a_band_at_the_rate_it_is_told() -> None:
    # a tone on the edge of the band loses 3 dB, one octave higher far more
    found = synth.band(sine(4000), 20, 4000, FAST)
    assert np.sqrt((found[FAST // 8 : -FAST // 8] ** 2).mean()) == pytest.approx(
        0.5, abs=0.02
    )


def test_makes_noise_of_the_length_at_the_rate() -> None:
    assert len(synth.noise(0.25, 1, 100, 1000, FAST)) == FAST // 4


@pytest.mark.parametrize(
    "sound",
    [synth.Relay(), synth.Steam(), synth.Press(), synth.Boom(), synth.Transformer()],
    ids=["relay", "steam", "press", "boom", "transformer"],
)
def test_sounds_as_long_at_another_rate(sound: synth.Sound) -> None:
    slow = sound.sound(43, 0.2, 1)
    fast = sound.sound(43, 0.2, 1, FAST)  # type: ignore[call-arg]
    assert len(fast) == pytest.approx(2 * len(slow), abs=2)


@pytest.mark.parametrize(
    ("sound", "hertz"),
    [(synth.Press(), 105), (synth.Boom(), 45), (synth.Transformer(), 98)],
    ids=["press", "boom", "transformer"],
)
def test_keeps_the_pitch_at_another_rate(sound: synth.Sound, hertz: float) -> None:
    audio = sound.sound(43, 1, 1, FAST)  # type: ignore[call-arg]
    assert strongest(audio) == pytest.approx(hertz, rel=0.05)


def test_echoes_after_the_same_time() -> None:
    found = studio.echoes(click(), studio.Echo(0.1, 0.7, 1), FAST)
    repeat = int(np.abs(found[1000:, 0]).argmax()) + 1000
    assert repeat == pytest.approx(0.1 * FAST, abs=20)


def test_lets_the_copy_of_a_chorus_follow_after_the_same_time() -> None:
    audio = np.roll(click(), 100, axis=0)
    found = studio.chorus(audio, 0, FAST)
    assert int(np.abs(found[200:, 0]).argmax()) + 200 == 100 + round(0.011 * FAST)


def test_begins_the_room_after_the_same_time() -> None:
    found = studio.room(click(), 0.2, FAST)
    begin = int(np.argmax(np.abs(found[:, 0]) > np.abs(found).max() / 10))
    assert begin == pytest.approx(0.018 * FAST, abs=0.003 * FAST)


def test_ducks_at_the_same_time() -> None:
    gain = studio.ducking(FAST, [0.5], 0.8, 0.2, FAST)
    assert int(gain.argmin()) == pytest.approx(0.504 * FAST, abs=0.005 * FAST)

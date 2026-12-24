"""Engines and the voices of a crowd."""

import numpy as np
import pytest

from sounds import voices
from sounds.synth import RATE, Audio

SHORT = RATE // 4


def near(audio: Audio, hertz: float) -> float:
    power = np.abs(np.fft.rfft(audio)) ** 2
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    inside = (frequencies > hertz * 0.8) & (frequencies < hertz * 1.2)
    return float(power[inside].sum() / (power.sum() + 1e-20))


def test_fires_an_engine_as_often_as_told() -> None:
    found = voices.engine(np.full(SHORT, 40.0), 1)
    loud = np.abs(found) > 0.5 * np.abs(found).max()
    starts = np.flatnonzero(loud[1:] & ~loud[:-1])
    assert len(starts[np.diff(starts, prepend=-RATE) > RATE // 60]) == pytest.approx(
        10, abs=1
    )


def test_repeats_the_unequal_strokes_of_the_cylinders() -> None:
    spectrum = np.abs(np.fft.rfft(voices.engine(np.full(RATE, 40.0), 1)))
    turn, beside = spectrum[10], spectrum[[7, 8, 12, 13]].max()
    assert turn > 2 * beside


def test_lets_a_diesel_knock() -> None:
    petrol, diesel = (
        near(voices.engine(np.full(SHORT, 40.0), 1, kind), 2000)
        for kind in (voices.PETROL, voices.DIESEL)
    )
    assert diesel > 3 * petrol


def test_gives_every_vowel_its_formant() -> None:
    a, u = (voices.voice(np.full(SHORT, 150.0), vowel, 1) for vowel in "au")
    assert near(a, 750) > 3 * near(u, 750)


def test_makes_a_crowd_as_long_as_told() -> None:
    assert len(voices.crowd(0.25, 1, 5, "a")) == SHORT


def test_makes_the_same_crowd_from_the_same_seed() -> None:
    first, second = (voices.crowd(0.25, 1, 3, "a") for _ in range(2))
    assert np.array_equal(first, second)


def test_lets_a_crowd_have_more_than_one_pitch() -> None:
    crowd, alone = (voices.crowd(0.25, 1, count, "a") for count in (8, 1))
    assert not np.allclose(crowd, alone)

"""What passes the ear."""

import numpy as np
import pytest

from sounds import motion
from sounds.motion import Way
from sounds.synth import RATE, Audio

WAY = Way(speed=15, nearest=5)
TWO = np.sin(2 * np.pi * 800 * np.arange(2 * RATE) / RATE)


def strongest(audio: Audio) -> float:
    size = 1 << 20
    return float(np.abs(np.fft.rfft(audio, size)).argmax() * RATE / size)


def level(audio: Audio) -> float:
    return float(np.sqrt((audio**2).mean()))


def test_is_loudest_in_the_middle() -> None:
    found = motion.passing(TWO, WAY)
    parts = [level(part) for part in np.array_split(found, 5)]
    assert parts[2] > 2 * max(parts[0], parts[4])


def test_falls_in_pitch_as_it_passes() -> None:
    found = motion.passing(TWO, WAY)
    pitches = [strongest(found[: RATE // 2]), strongest(found[-RATE // 2 :])]
    assert pitches == pytest.approx([800 * 1.04, 800 * 0.96], rel=0.01)


def test_is_duller_from_afar() -> None:
    noise = np.random.default_rng(1).standard_normal(2 * RATE)
    found = motion.passing(noise, WAY)
    power = [
        np.abs(np.fft.rfft(part)) ** 2
        for part in (found[: RATE // 4], found[RATE - RATE // 8 : RATE + RATE // 8])
    ]
    high = np.fft.rfftfreq(RATE // 4, 1 / RATE) > 5000
    far, close = (float(each[high].sum() / each.sum()) for each in power)
    assert far < close / 2


def test_begins_and_ends_in_silence() -> None:
    found = motion.passing(TWO, WAY)
    assert np.abs(found[[0, -1]]).max() < 0.001

"""Loops as circles: what does not end before the seam goes on at the start.

A noise, a slow change and a place are all computed for the whole circle, so a loop has
no seam that would need a fade. A second of it is as likely as any other.
"""

from collections.abc import Callable, Sequence
from typing import NamedTuple

import numpy as np

from sounds.synth import RATE, Audio

SHARED = 0.75  # share of the power of a wide noise that both ears have in common
LAG = 0.12  # seconds until what the wind does on the left is heard on the right
PLACE = 0.1  # seconds, whose level is compared to find a place for the seam
Gain = Callable[[Audio], Audio]  # of each frequency in Hz


class Band(NamedTuple):
    """A part of a noise that gets louder and softer with the wind or the traffic."""

    middle: float  # Hz
    octaves: float  # to each side, until it has fallen by 6 dB
    level: float  # dB
    swing: float  # dB for each unit of the course


def bell(middle: float, octaves: float, steep: float = 4) -> Gain:
    """A gain that is 1 at a frequency and falls to both sides."""

    def gain(frequencies: Audio) -> Audio:
        away = np.abs(np.log2(np.maximum(frequencies, 1) / middle)) / octaves
        return np.asarray(1 / (1 + away**steep))

    return gain


def hiss(seconds: float, seed: int, gain: Gain) -> Audio:
    """Noise of that colour that goes round, with an effective level of 1."""
    size = round(seconds * RATE)
    white = np.fft.rfft(np.random.default_rng(seed).standard_normal(size))
    found = np.fft.irfft(white * gain(np.fft.rfftfreq(size, 1 / RATE)), size)
    return np.asarray(found / np.sqrt((found**2).mean()))


def wander(seconds: float, seed: int, quickest: float) -> Audio:
    """A course that goes round, around 0 with a deviation of 1.

    It takes at least quickest seconds from one height over a depth to the next one.
    """
    size = round(seconds * RATE)
    count = int(seconds / quickest)
    random = np.random.default_rng(seed)
    waves = np.zeros(size // 2 + 1, np.complex128)
    waves[1 : count + 1] = random.standard_normal((count, 2)) @ (1, 1j)
    found = np.fft.irfft(waves, size)
    return np.asarray(found / found.std())


def wide(seconds: float, seed: int, gain: Gain) -> Audio:
    """Noise that goes round, a little different on each ear."""
    middle, *own = (hiss(seconds, seed + number, gain) for number in range(3))
    return np.stack(
        [np.sqrt(SHARED) * middle + np.sqrt(1 - SHARED) * ear for ear in own], axis=1
    )


def moving(seconds: float, seed: int, bands: Sequence[Band], course: Audio) -> Audio:
    """Noise in bands that follow a course, first on the left, then on the right."""
    lag = round(LAG * RATE)
    ears = np.stack([course, np.roll(course, lag)], axis=1)
    return np.asarray(
        sum(
            wide(seconds, seed + 10 * number, bell(band.middle, band.octaves))
            * 10 ** ((band.level + band.swing * ears) / 20)
            for number, band in enumerate(bands)
        )
    )


def put(circle: Audio, audio: Audio, second: float, side: float = 0) -> None:
    """Adds a mono sound to a stereo circle; what passes the seam goes on behind it."""
    places = (round(second * RATE) + np.arange(len(audio))) % len(circle)
    circle[places] += audio[:, None] * np.sqrt(np.array([1 - side, 1 + side]))


def turned(circle: Audio) -> Audio:
    """The circle from its most even place on, so that no stroke lies at the seam."""
    size = round(PLACE * RATE)
    parts = np.sqrt((circle**2).mean(axis=1).reshape(-1, size).mean(axis=1))
    levels = 20 * np.log10(parts + 1e-9)
    away = np.abs(levels - np.roll(levels, 1)) + np.abs(levels - np.median(levels))
    return np.roll(circle, -int(away.argmin()) * size, axis=0)

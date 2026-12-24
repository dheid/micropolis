"""What animals and toy figures call: a pitch and a level that glide.

A cry is written down as points of time, pitch and level, as one would draw it.
"""

from collections.abc import Sequence
from typing import NamedTuple

import numpy as np
import scipy.interpolate

from sounds.synth import RATE, Audio, times


class Point(NamedTuple):
    """Where a cry is at a moment."""

    second: float
    hertz: float
    level: float  # 0 to 1


def curves(points: Sequence[Point]) -> tuple[Audio, Audio]:
    """The pitch and the level of a cry for each sample, without a corner."""
    at = np.array([point.second for point in points])
    seconds = times(at[-1])
    pitch, level = (
        scipy.interpolate.PchipInterpolator(at, values)(seconds)
        for values in (
            np.log2([point.hertz for point in points]),
            [point.level for point in points],
        )
    )
    return 2**pitch, np.maximum(level, 0)


def cry(points: Sequence[Point], overtones: Sequence[float] = (1,)) -> Audio:
    """A voice that whistles or, with more overtones, calls; its peak is near 1."""
    pitch, level = curves(points)
    angle = 2 * np.pi * np.cumsum(pitch) / RATE
    whole = sum(
        gain * np.sin(number * angle) for number, gain in enumerate(overtones, 1)
    )
    return np.asarray(whole * level / np.sum(overtones))


def chirp(low: float, high: float, seconds: float) -> list[Point]:
    """The shortest call: a glide that swells and is gone."""
    middle = (low * high) ** 0.5
    return [Point(0, low, 0), Point(seconds / 2, middle, 1), Point(seconds, high, 0)]

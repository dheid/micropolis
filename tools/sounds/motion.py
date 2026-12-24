"""What passes the ear: it swells, gets brighter, falls in pitch and goes away."""

from typing import NamedTuple

import numpy as np

from sounds.synth import RATE, Audio, shaded

SOUND = 343  # metres per second
CLOSE = 14_000  # Hz, up to which the nearest point is heard in full
DULLER = 1.3  # power of the distance with which the highs go
QUIETER = 1.3  # and the level
EDGE = 0.25  # share of the time over which it comes out of the silence and goes back


class Way(NamedTuple):
    """A straight way past the ear."""

    speed: float  # metres per second
    nearest: float  # metres


def passing(audio: Audio, way: Way) -> Audio:
    """The sound as it passes, nearest in the middle.

    It stays mono, because the game knows from which side it comes.
    """
    size = len(audio)
    at = np.arange(size) / RATE
    place = way.speed * (at - at[-1] / 2)
    distance = np.hypot(place, way.nearest)
    heard = np.interp(at - (distance - way.nearest) / SOUND, at, audio)
    near = way.nearest / distance

    def gain(frequencies: Audio, seconds: Audio) -> Audio:
        cutoff = CLOSE * np.interp(seconds, at, near) ** DULLER
        return np.asarray(1 / (1 + (frequencies / cutoff) ** 2))

    edge = np.clip(np.minimum(at, at[-1] - at) / (EDGE * at[-1]), 0, 1)
    return np.asarray(shaded(heard, gain) * near**QUIETER * np.sin(np.pi / 2 * edge))

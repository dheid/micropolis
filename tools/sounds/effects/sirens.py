"""The sirens of a toy city, which pass by softly a few streets away.

Their tunes are our own and copy no horn of a real country: the fire engine rocks on a
major third, low and long, high and short; the police car hops three times over a fifth
and holds the fourth hop. They swell, are dull and never step down, so that nobody takes
them for a warning of the game.
"""

import itertools
from typing import NamedTuple

import numpy as np

from sounds import distance, motion, synth
from sounds.distance import Away
from sounds.families import SCENERY, Effect
from sounds.motion import Way
from sounds.synth import Audio

Tune = tuple[tuple[float, float], ...]  # seconds and Hz of its notes, until it repeats
FIRE: Tune = ((0, 392), (0.52, 493.88), (0.84, 392))  # G4 B4
POLICE: Tune = ((0, 587.33), (0.17, 880), (0.34, 587.33), (0.51, 880), (0.88, 587.33))


class Siren(NamedTuple):
    """A tune, the horn that plays it and the way of the car."""

    tune: Tune
    begins: float  # seconds into the tune, at which it is first heard
    glide: float  # seconds from one note to the next
    funnel: float  # Hz that the horn brings forward
    way: Way
    away: Away
    seconds: float


STREETS = Away(highest=1900, echo=-9, seconds=0.9)
FARTHER = Away(highest=1200, echo=-5, seconds=1.2)
FIRES = (
    Siren(FIRE, 0, 0.05, 1000, Way(9, 16), STREETS, 4.9),
    Siren(FIRE, 0.52, 0.05, 1000, Way(-7, 20), FARTHER, 4.4),
)
PATROL = Siren(POLICE, 0, 0.09, 1200, Way(11, 17), STREETS, 4.6)


def fire(seed: int) -> Audio:
    """The fire engine: a low and a high tin horn by turns."""
    return _passing(FIRES[(seed - 1) % len(FIRES)])


def police(_seed: int) -> Audio:
    """The police car: its horn hops, hops, and holds."""
    return _passing(PATROL)


def _passing(siren: Siren) -> Audio:
    pitch = _repeated(siren)
    horn = synth.tone(pitch, "square") + 0.4 * synth.tone(2 * pitch)

    def funnel(frequencies: Audio, _seconds: Audio) -> Audio:
        octaves = np.log2(np.maximum(frequencies, 1) / siren.funnel)
        return np.asarray(1 / (1 + np.abs(octaves) ** 3))

    formed = synth.normalized(synth.shaded(horn, funnel))
    return distance.far(motion.passing(formed, siren.way), siren.away)


def _repeated(siren: Siren) -> Audio:
    """The pitch of each moment, with a small slide into each note."""
    at = np.mod(synth.times(siren.seconds) + siren.begins, siren.tune[-1][0])
    points = [(0.0, siren.tune[-2][1])]
    for (start, hertz), (end, _) in itertools.pairwise(siren.tune):
        points += [(start + siren.glide, hertz), (end, hertz)]
    seconds, notes = zip(*points, strict=True)
    return np.asarray(np.exp(np.interp(at, seconds, np.log(notes))))


SOUNDS = (
    Effect("siren-fire", SCENERY, fire, variants=2, muffled=True),
    Effect("siren-police", SCENERY, police, muffled=True),
)

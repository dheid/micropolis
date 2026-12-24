"""Things that are struck or plucked."""

from typing import NamedTuple

import numpy as np

from sounds import kernels
from sounds.synth import RATE, Audio, noise, times

SPREAD = 0.015  # how far a partial of another variant is off, as a share
KNOCK = 0.001  # seconds a plucked string is excited after its first turn
ATTACK = 0.0005  # seconds, so that a stroke does not begin with a click
SILENT = 1e-3  # the level a partial has when its decay time is over


class Body(NamedTuple):
    """The partials of a body that is struck."""

    ratios: tuple[float, ...]  # of the frequencies to the first one
    gains: tuple[float, ...]
    decays: tuple[float, ...]  # seconds until each one has died away


# a bar of wood, a thin plate of metal and a glass, after their measured modes
WOOD = Body((1, 2.76, 5.4, 8.9), (1, 0.4, 0.2, 0.08), (0.12, 0.07, 0.04, 0.02))
METAL = Body(
    (1, 1.59, 2.14, 2.65, 3.6, 4.9, 6.2),
    (1, 0.7, 0.55, 0.45, 0.3, 0.2, 0.12),
    (1.6, 1.3, 1.1, 0.9, 0.6, 0.4, 0.3),
)
GLASS = Body(
    (1, 2.32, 4.25, 6.63, 9.38), (1, 0.5, 0.3, 0.15, 0.1), (0.9, 0.5, 0.3, 0.2, 0.1)
)


def struck(body: Body, hertz: float, seconds: float, seed: int) -> Audio:
    """A stroke on a body, with a peak of 1; another seed, another body of its kind."""
    random = np.random.default_rng(seed)
    off = 1 + SPREAD * random.uniform(-1, 1, len(body.ratios))
    frequencies = hertz * np.array(body.ratios) * off
    # the first partial is the pitch that was asked for
    frequencies[0] = hertz * (1 + SPREAD / 3 * random.uniform(-1, 1))
    heard = frequencies < RATE / 4
    size = round(seconds * RATE)
    found = kernels.resonate(
        2 * np.pi * frequencies[heard] / RATE,
        SILENT ** (1 / (np.array(body.decays)[heard] * RATE)),
        np.array(body.gains)[heard] * random.uniform(0.8, 1.2, heard.sum()),
        size,
    )
    found *= np.minimum(1, times(seconds) / ATTACK)
    return np.asarray(found / np.abs(found).max())


def plucked(hertz: float, seconds: float, seed: int) -> Audio:
    """A plucked string with a peak of 1."""
    delay = RATE / hertz - 0.5  # the average of two samples delays half a sample
    knock = noise(KNOCK + 1 / hertz, seed, 100, 9000)
    excitation = np.ascontiguousarray(knock, np.float64)
    found = kernels.string(excitation, delay, 0.996, round(seconds * RATE))
    return np.asarray(found / np.abs(found).max())

"""Water: what is heard of it are the bubbles that it closes in.

A bubble rings like a small bell whose pitch follows from its size, and rises while it
comes up (after K. van den Doel, "Physically based models for liquid sounds", 2005).
"""

import numpy as np

from sounds.synth import RATE, Audio

RISING = 0.14  # share of its pitch that a bubble rises until it has fallen to a third
LENGTH = 6  # falls to a third until a bubble is silent


def bubble(hertz: float, rising: float = RISING) -> Audio:
    """One bubble, with a peak near 1."""
    size = hertz / 3  # one over its radius in metres
    rate = 0.13 * size + 0.0072 * size**1.5
    at = np.arange(round(LENGTH / rate * RATE)) / RATE
    turns = hertz * (at + rising * rate * at**2 / 2)
    return np.asarray(np.sin(2 * np.pi * turns) * np.exp(-rate * at))


def bubbling(low: float, high: float, course: Audio, seed: int) -> Audio:
    """Bubbles between two pitches, as many per second as told, with a peak of 1."""
    random = np.random.default_rng(seed)
    due = np.cumsum(course) / RATE
    starts = np.searchsorted(due, random.uniform(0, due[-1], round(due[-1])))
    found = np.zeros(len(course))
    for start in starts:
        hertz = low * (high / low) ** random.uniform()
        # large bubbles are louder than small ones
        level = (low / hertz) ** 0.5 * random.uniform(0.2, 1)
        one = level * bubble(hertz, RISING * random.uniform(0.3, 2))
        kept = one[: len(found) - start]
        found[start : start + len(kept)] += kept
    return np.asarray(found / (np.abs(found).max() or 1))

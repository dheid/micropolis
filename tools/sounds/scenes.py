"""The ambience as the game mixes it, to judge its files together before they ship.

What Traffic, WholeCity, Nature and Districts of the game ask for is written down as a
score: the levels of the loops from a second on, and the single sounds. The rest is
done as LoudnessBudget, AmbienceProgram, StepBack and StereoGain of the game do it.
"""

import itertools
from collections.abc import Mapping, Sequence
from typing import NamedTuple

import numpy as np

from sounds.audition import RATE, Takes
from sounds.synth import Audio

FADE = 1  # seconds that a loop takes to its new level
SOFTEST = 0.05  # level, a softer loop is not heard
MOST_POWER = 0.75  # of all single sounds together, that of one loop being 1
LEAST_POWER = 0.01  # a single sound that finds less than this left is not heard
DOWN, BACK = 0.2, 1.5  # seconds in which the loops make room, and come back
CAR = 0.45  # level of a car or a bus that passes
SWEEP = 0.5  # how far to each side of its place a car goes
WIDEST = 0.7  # pan, so that no ear is left alone


class Mix(NamedTuple):
    """The levels of the loops from a second on."""

    seconds: float
    loops: Mapping[str, float]


class Single(NamedTuple):
    """A single sound, on its way from one pan to the other."""

    seconds: float
    name: str
    variant: int
    level: float = 1
    pan: float = 0
    end: float | None = None  # pan, the same if it does not move


def shared(loops: Mapping[str, float], most: int) -> dict[str, float]:
    """The loudest loops, which together have no more power than one at level 1."""
    heard = [name for name in loops if loops[name] >= SOFTEST]
    chosen = sorted(heard, key=lambda name: (-loops[name], name))[:most]
    power = sum(loops[name] ** 2 for name in chosen)
    factor = 1 / np.sqrt(max(1, power))
    return {name: float(loops[name] * factor) for name in chosen}


def car(seconds: float, name: str, variant: int, pan: float, way: int = 1) -> Single:
    """A car that passes at a place, to the right (1), to the left (-1) or along (0)."""
    start, end = np.clip((pan - way * SWEEP, pan + way * SWEEP), -WIDEST, WIDEST)
    return Single(seconds, name, variant, CAR, float(start), float(end))


def panned(level: float, pan: Audio) -> Audio:
    """The gains of both ears, of constant power and 1 in the middle."""
    angle = (pan + 1) * np.pi / 4
    return np.asarray(
        level * np.sqrt(2) * np.stack([np.cos(angle), np.sin(angle)], axis=1)
    )


def played(
    takes: Takes, mixes: Sequence[Mix], singles: Sequence[Single], seconds: float
) -> Audio:
    """The ambience of so many seconds, not yet at the volume of the game."""
    size = round(seconds * RATE)
    found = np.zeros((size, 2))
    for name in dict.fromkeys(name for mix in mixes for name in mix.loops):
        loop = takes[name][0]
        repeated = np.resize(loop, (size, 2))
        found += _level(name, mixes, size)[:, None] * repeated
    sounds, power = _singles(takes, singles, size)
    return found * _room(power)[:, None] + sounds


def _level(name: str, mixes: Sequence[Mix], size: int) -> Audio:
    """The level of a loop, which goes to each new one in a straight line."""
    points = [(0.0, mixes[0].loops.get(name, 0.0))]
    for mix in mixes[1:]:
        points.append((mix.seconds, points[-1][1]))
        points.append((mix.seconds + FADE, mix.loops.get(name, 0.0)))
    at, levels = zip(*points, strict=True)
    return np.asarray(np.interp(np.arange(size) / RATE, at, levels))


def _singles(takes: Takes, singles: Sequence[Single], size: int) -> tuple[Audio, Audio]:
    """The sum of the single sounds and the power they were given at each moment."""
    found, power = np.zeros((size, 2)), np.zeros(size)
    for single in sorted(singles, key=lambda each: each.seconds):
        start = round(single.seconds * RATE)
        audio = takes[single.name][single.variant][: size - start]
        given = min(single.level**2, MOST_POWER - power[start])
        if given < LEAST_POWER:
            continue
        end = single.pan if single.end is None else single.end
        gains = panned(np.sqrt(given), np.linspace(single.pan, end, len(audio)))
        found[start : start + len(audio)] += audio * gains
        power[start : start + len(audio)] += given
    return found, power


def _room(power: Audio) -> Audio:
    """How far the loops step back, quickly down and slowly up again."""
    targets = np.sqrt(1 - power)
    edges = [0, *(np.flatnonzero(np.diff(targets)) + 1), len(targets)]
    level = np.empty(len(targets))
    now = 1.0
    for first, last in itertools.pairwise(edges):
        target = targets[first]
        length = (DOWN if target < now else BACK) * RATE
        way = np.minimum(np.arange(1, last - first + 1) / length, 1)
        level[first:last] = now + (target - now) * way
        now = level[last - 1]
    return level

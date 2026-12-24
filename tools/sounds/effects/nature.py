"""The loops of nature: birds by day, crickets by night and the leaves of the wood."""

from typing import NamedTuple

import numpy as np

from sounds import circles, distance, synth
from sounds.circles import Band
from sounds.cries import chirp, cry
from sounds.distance import Away
from sounds.families import AMBIENCE, Effect
from sounds.synth import RATE, Audio, Layer

DAY = 40  # seconds
GROUPS = 7  # times that some birds talk to each other, with a rest behind each
TALK = (1.2, 3.3)  # seconds in which their phrases begin
PHRASES = (3, 6)  # in a group
GARDENS = Away(highest=5200, echo=-7, seconds=0.6)
MORNING_AIR = -27  # dB, so that a rest is no hole

NIGHT = 32  # seconds
CRICKETS = 9
CARRIERS = (4100, 5600)  # Hz, each of them another one, so that no tone stays
SCRATCH = 0.014  # seconds of one stroke of the wings
STROKES = 3  # of a chirp
STROKE_GAP = 0.029  # seconds
NIGHT_AIR = -5  # dB beside the crickets, warm and low

WOOD = 30  # seconds
BREEZE = 2.6  # seconds, the quickest
CANOPY = (
    Band(330, 1, -5, 2.4),
    Band(800, 0.6, -13, 3),
    Band(2300, 0.7, -10, 3.3),
    Band(5600, 0.75, 0, 3.6),
    Band(12_500, 0.5, -14, 4),
)
FLUTTER = 0.035  # seconds, how quickly single leaves turn
FLUTTERING = 0.3  # of the level


class Phrase(NamedTuple):
    """Some chirps of one small bird."""

    times: int
    gap: float  # seconds from one to the next
    low: float  # Hz
    high: float  # Hz
    seconds: float  # of a chirp


def birds(seed: int) -> Audio:
    """Small birds in the gardens that talk, and listen for a while."""
    random = np.random.default_rng(seed)
    found = np.zeros((DAY * RATE, 2))
    for group in range(GROUPS):
        begins = (group + random.uniform(-0.14, 0.14)) * DAY / GROUPS
        talk, count = random.uniform(*TALK), random.integers(*PHRASES, endpoint=True)
        for start in random.uniform(0, talk, count):
            level = 10 ** (random.uniform(-7, 0) / 20)
            phrase = level * _phrase(random)
            circles.put(found, phrase, begins + start, random.uniform(-0.8, 0.8))
    air = circles.wide(DAY, seed + 1, circles.bell(420, 1.6, 2))
    level = np.abs(found).max() * 10 ** (MORNING_AIR / 20) / 3
    return synth.normalized(found + level * air)


def _phrase(random: np.random.Generator) -> Audio:
    """One of the ways in which small birds talk, never twice the same."""
    base = random.uniform(3800, 5700)
    kinds = (
        Phrase(int(random.integers(3, 7)), 0.11, base, 0.8 * base, 0.06),
        Phrase(int(random.integers(1, 4)), 0.24, 1.15 * base, 0.95 * base, 0.15),
        Phrase(int(random.integers(5, 10)), 0.075, 0.85 * base, 1.05 * base, 0.05),
    )
    phrase = kinds[random.integers(len(kinds))]
    chirps = []
    for number in range(phrase.times):
        off = random.uniform(0.94, 1.06)
        note = chirp(off * phrase.low, off * phrase.high, phrase.seconds)
        start = number * phrase.gap * random.uniform(0.95, 1.05)
        chirps.append(Layer(cry(note, (1, 0.1)), start, random.uniform(-4, 0)))
    return distance.far(synth.layered(*chirps), GARDENS)


def crickets(seed: int) -> Audio:
    """Crickets in the grass; now this one rests, now that one."""
    random = np.random.default_rng(seed)
    found = np.zeros((NIGHT * RATE, 2))
    for number in range(CRICKETS):
        near = 10 ** (-random.uniform(0, 9) / 20)
        carrier = np.geomspace(*CARRIERS, CRICKETS)[number]
        # its wings are no tuning fork: the tone is a narrow noise
        wings = circles.hiss(NIGHT, seed + 10 + number, circles.bell(carrier, 0.03))
        one = wings * _strokes(random)
        circles.put(found, near * one, 0, random.uniform(-0.8, 0.8))
    level = np.sqrt((found**2).mean()) * 10 ** (NIGHT_AIR / 20)
    air = circles.wide(NIGHT, seed + 1, circles.bell(330, 1.3, 3))
    return synth.normalized(found + level * air)


def _strokes(random: np.random.Generator) -> Audio:
    """When the wings of one cricket meet, with a rest after some chirps."""
    found = np.zeros((NIGHT * RATE, 2))
    stroke = np.hanning(round(SCRATCH * RATE))
    second, pace = random.uniform(0, 3), random.uniform(0.42, 0.62)
    end = second + NIGHT - 2
    while second < end:
        for _ in range(random.integers(6, 15)):
            if second >= end:
                break
            for number in range(STROKES):
                level = (0.6, 0.9, 1)[number]
                circles.put(found, level * stroke, second + number * STROKE_GAP)
            second += pace * random.uniform(0.96, 1.04)
        second += random.uniform(1.5, 4.5)
    return found[:, 0]


def leaves(seed: int) -> Audio:
    """A breeze in the tops of the trees, thousands of leaves and no single one."""
    breeze = np.minimum(circles.wander(WOOD, seed, BREEZE), 1.5)
    whole = circles.moving(WOOD, seed + 1, CANOPY, breeze)
    turning = circles.wander(WOOD, seed + 2, FLUTTER)
    return synth.normalized(whole * np.exp(FLUTTERING * turning)[:, None])


SOUNDS = (
    Effect("birds-day", AMBIENCE, birds),
    Effect("leaves", AMBIENCE, leaves),
    Effect("crickets-night", AMBIENCE, crickets),
)

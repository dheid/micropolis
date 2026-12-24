"""Single animals of the woods, the gardens and the shore, each known at once.

They are far enough away to be a part of the scene, softer and duller than the voices
with which a building answers.
"""

from collections.abc import Sequence
from typing import NamedTuple

import numpy as np

from sounds import bodies, distance, synth
from sounds.cries import Point, chirp, cry
from sounds.distance import Away
from sounds.families import SCENERY, Effect
from sounds.synth import RATE, Audio, Layer

TREES = Away(highest=6500, echo=-15, seconds=0.45)
EDGE = Away(highest=5000, echo=-12, seconds=0.7)  # of the wood
POND = Away(highest=3800, echo=-13, seconds=0.35)
FLUTE = (1, 0.12, 0.04)  # overtones of a bird
TIT = (5274.04, 3951.07)  # Hz, E8 and B7
BLACKBIRD = (  # seconds, Hz from and to: D7 E7, B6, G7 and a long D7
    (0.0, 0.17, 2280, 2349),
    (0.19, 0.13, 2560, 2637),
    (0.35, 0.2, 2050, 1976),
    (0.6, 0.11, 3000, 3136),
    (0.74, 0.34, 2400, 2349),
)
SQUEAKS = ((1.16, 5200, 7000), (1.24, 6900, 5300), (1.33, 5600, 7200))  # its last word
SPARROW = (0, 0.2, 0.52, 0.71)  # seconds of its cheeps
TRILL = 11  # notes of the chaffinch before its flourish


class Drum(NamedTuple):
    """How a woodpecker knocks on a branch."""

    strokes: int
    first: float  # seconds between the first two strokes
    last: float  # and between the last two
    branch: float  # Hz


DRUMS = (Drum(13, 0.058, 0.041, 880), Drum(21, 0.068, 0.05, 620))


def bird(seed: int) -> Audio:
    """A great tit, a blackbird, a chaffinch and a sparrow."""
    songs = (_tit, _blackbird, _chaffinch, _sparrow)
    return distance.far(songs[(seed - 1) % len(songs)](), TREES)


def _tit() -> Audio:
    """High and low by turns, like a small pump that wants oil."""
    high, low = TIT
    pair = synth.layered(
        Layer(cry(chirp(1.04 * high, 0.98 * high, 0.1), FLUTE)),
        Layer(cry(chirp(1.03 * low, 0.98 * low, 0.13), FLUTE), 0.115),
    )
    return synth.layered(*(Layer(pair, 0.27 * turn, -turn) for turn in range(4)))


def _blackbird() -> Audio:
    """A calm phrase on the flute, then a squeak that does not quite succeed."""
    flute = [
        Layer(cry(_held(seconds, low, high), FLUTE), start)
        for start, seconds, low, high in BLACKBIRD
    ]
    squeaks = [
        Layer(cry(chirp(low, high, 0.07), FLUTE), start, -13)
        for start, low, high in SQUEAKS
    ]
    return synth.layered(*flute, *squeaks)


def _held(seconds: float, low: float, high: float) -> list[Point]:
    """A note that is reached from another pitch, with a tiny fall at its end."""
    return [
        Point(0, low, 0),
        Point(0.2 * seconds, high, 0.9),
        Point(0.7 * seconds, high, 1),
        Point(seconds, 0.96 * high, 0),
    ]


def _chaffinch() -> Audio:
    """A trill that runs down the stairs and jumps at the bottom."""
    notes, start = [], 0.0
    for number in range(TRILL):
        way = number / TRILL
        high = 5600 * 0.62**way
        notes.append(Layer(cry(chirp(high, 0.72 * high, 0.065), FLUTE), start, 3 * way))
        start += 0.125 - 0.035 * way
    jump = [
        Point(0, 2900, 0),
        Point(0.05, 3400, 1),
        Point(0.12, 5000, 0.9),
        Point(0.2, 3500, 0),
    ]
    return synth.layered(*notes, Layer(cry(jump, FLUTE), start + 0.02, 4))


def _sparrow() -> Audio:
    """Cheeps on the gutter, not one of them on the beat."""
    cheeps = []
    for number, start in enumerate(SPARROW):
        top = (4900, 4500, 5100, 4300)[number]
        points = [
            Point(0, 0.62 * top, 0),
            Point(0.025, top, 1),
            Point(0.06, 0.8 * top, 0.7),
            Point(0.1, 0.66 * top, 0),
        ]
        cheeps.append(Layer(cry(points, (1, 0.3, 0.1)), start, -number % 2))
    return synth.layered(*cheeps)


def woodpecker(seed: int) -> Audio:
    """A roll on a dry branch that gets faster and softer."""
    drum = DRUMS[(seed - 1) % len(DRUMS)]
    gaps = np.linspace(drum.first, drum.last, drum.strokes - 1)
    course = np.interp(
        np.arange(drum.strokes), (0, 2, 5, drum.strokes - 1), (-5, 0, 0, -9)
    )
    strokes = [
        Layer(bodies.struck(bodies.WOOD, drum.branch, 0.12, seed), start, level)
        for start, level in zip((0, *np.cumsum(gaps)), course, strict=True)
    ]
    return distance.far(synth.layered(*strokes), EDGE)


HOOTS = (  # seconds, length, Hz and shiver of each hoot: G4 and B4
    ((0, 0.62, 493.88, 0), (1.15, 0.13, 440, 0), (1.42, 1.05, 493.88, 0.55)),
    ((0, 0.2, 392, 0), (0.33, 0.7, 392, 0)),
)
SHIVER = 11  # per second
OCARINA = (1, 0.16, 0.1, 0.02)  # overtones, so that small speakers play it too


def owl(seed: int) -> Audio:
    """An owl on an ocarina: far away, round and a little sleepy."""
    hoots = [
        Layer(_hoot(seconds, hertz, shiver, seed + number), start)
        for number, (start, seconds, hertz, shiver) in enumerate(HOOTS[(seed - 1) % 2])
    ]
    return distance.far(synth.layered(*hoots), EDGE._replace(highest=3000))


def _hoot(seconds: float, hertz: float, shiver: float, seed: int) -> Audio:
    points = [
        Point(0, 0.93 * hertz, 0),
        Point(0.18 * seconds, hertz, 0.85),
        Point(0.6 * seconds, 1.01 * hertz, 1),
        Point(seconds, 0.94 * hertz, 0),
    ]
    tone = cry(points, OCARINA)
    at = np.arange(len(tone)) / RATE
    breath = synth.noise(seconds, seed, 0.8 * hertz, 3 * hertz)[: len(tone)]
    breath *= np.abs(np.sin(np.pi * at / seconds))
    tremble = 1 - shiver * (0.5 - 0.5 * np.cos(2 * np.pi * SHIVER * at))
    return np.asarray((tone + 0.05 * breath) * tremble)


class Croak(NamedTuple):
    """What a frog says, as pulses of its throat through its mouth."""

    starts: Sequence[float]  # seconds
    seconds: float
    pulses: tuple[float, float]  # per second, at the start and at the end
    mouth: tuple[tuple[float, float], ...]  # Hz and level


CROAKS = (
    Croak((0, 0.34, 0.68, 1.1), 0.24, (52, 88), ((620, 1), (1250, 0.7), (2300, 0.4))),
    Croak((0, 0.17, 0.34, 0.51, 0.68), 0.09, (105, 135), ((950, 1), (2100, 0.7))),
    Croak((0,), 0.85, (26, 62), ((430, 1), (900, 0.8), (1700, 0.4))),
)
THROAT = 95  # per second, with which a pulse dies away
AIR = 0.06  # level of the breath in a croak


def frog(seed: int) -> Audio:
    """A pond frog, a tree frog, and one that opens like an old door."""
    croak = CROAKS[(seed - 1) % len(CROAKS)]
    calls = [
        Layer(_croak(croak, seed + 10 * number), start, -1.5 * number)
        for number, start in enumerate(croak.starts)
    ]
    return distance.far(synth.layered(*calls), POND)


def _croak(croak: Croak, seed: int) -> Audio:
    random = np.random.default_rng(seed)
    size = round(croak.seconds * RATE)
    turns = np.cumsum(np.linspace(*croak.pulses, size)) / RATE
    pulses = np.diff(np.floor(turns), prepend=-1).clip(0, 1)
    pulses *= random.uniform(0.7, 1, size)
    hertz, levels = np.array(croak.mouth).T
    ringing = bodies.rung(hertz, np.full(len(hertz), THROAT), levels, RATE // 20)
    found = np.convolve(pulses, ringing)
    swell = np.sin(np.pi * np.linspace(0, 1, len(found)) ** 0.7) ** 0.7
    air = synth.noise(len(found) / RATE, seed + 1, 1500, 15_000)
    return synth.normalized((synth.normalized(found) + AIR * air) * swell)


SOUNDS = (
    Effect("bird-call", SCENERY, bird, variants=4),
    Effect("woodpecker", SCENERY, woodpecker, variants=2),
    Effect("owl-night", SCENERY, owl, variants=2, muffled=True),
    Effect("frog", SCENERY, frog, variants=3),
)

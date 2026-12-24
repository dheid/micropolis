"""The building site behind a few houses: hammers, a hand saw and a small crane."""

from typing import NamedTuple

import numpy as np

from sounds import bodies, distance, synth
from sounds.distance import Away
from sounds.families import SCENERY, Effect
from sounds.synth import RATE, Audio, Layer

SITE = Away(highest=5000, echo=-11, seconds=0.45)
BOARD = bodies.WOOD._replace(ratios=(1, 1.9, 2.9, 4.4), leak=20)
NAIL = bodies.STEEL._replace(loss=0.012, leak=35)
SHORTER = 1.035  # times that the note of a nail rises with every blow


class Hammering(NamedTuple):
    """The blows on one nail or beam."""

    blows: tuple[tuple[float, float, float], ...]  # seconds, Hz of the board, dB
    nail: float  # Hz
    steel: float  # dB of the nail beside the board


HAMMERS = (
    # a nail goes in
    Hammering(
        (
            (0, 262, -5),
            (0.42, 262, -2),
            (0.82, 262, -1),
            (1.21, 262, 0),
            (1.63, 262, 0),
        ),
        1320,
        -7,
    ),
    # a small nail goes in quickly
    Hammering(
        tuple((0.21 * at, 392.0, -abs(at - 4) * 1.2) for at in range(9)), 1760, -5
    ),
    # two carpenters take turns
    Hammering(
        (
            (0, 220, 0),
            (0.3, 294, -3),
            (0.63, 220, 0),
            (0.92, 294, -3),
            (1.27, 220, 0),
            (1.58, 294, -2),
        ),
        1175,
        -10,
    ),
)


def hammering(seed: int) -> Audio:
    """A carpenter with a nail, one with a small nail, and two who take turns."""
    work = HAMMERS[(seed - 1) % len(HAMMERS)]
    layers = []
    for number, (start, board, level) in enumerate(work.blows):
        nail = work.nail * SHORTER**number
        layers += [
            Layer(bodies.struck(BOARD, board, 0.2, seed), start, level),
            Layer(bodies.struck(NAIL, nail, 0.12, seed), start, level + work.steel),
        ]
    return distance.far(synth.layered(*layers), SITE)


class Sawing(NamedTuple):
    """How a saw goes through a board."""

    strokes: tuple[tuple[float, float], ...]  # length there and back, in seconds
    teeth: float  # per second at full speed
    middle: float  # Hz of the board that sings with it


SAWS = (
    Sawing(((0.34, 0.27), (0.33, 0.26), (0.33, 0.27), (0.38, 0.32)), 95, 820),
    Sawing(((0.2, 0.16),) * 4 + ((0.23, 0.2), (0.27, 0.24)), 150, 1150),
)
BACK = 0.4  # level of the way back
LIFTED = 0.05  # seconds between two ways


def saw(seed: int) -> Audio:
    """A hand saw goes there and back: a long one, and a small one in a hurry."""
    work = SAWS[(seed - 1) % len(SAWS)]
    layers: list[Layer] = []
    start = 0.0
    for number, stroke in enumerate(work.strokes):
        for way, seconds in enumerate(stroke):
            part = _way(work, seconds, seed + 10 * number + way, there=way == 0)
            layers.append(Layer(part, start))
            start += seconds + LIFTED
    return distance.far(synth.layered(*layers), SITE._replace(echo=-17))


def _way(work: Sawing, seconds: float, seed: int, *, there: bool) -> Audio:
    """The teeth tear at the board, faster in the middle of the way."""
    at = synth.times(seconds)
    speed = np.sin(np.pi * at / seconds) ** 0.9
    teeth = 0.55 + 0.45 * synth.tone(np.asarray(work.teeth * (0.35 + 0.65 * speed)))
    middle = work.middle * (1 if there else 0.72)

    def board(frequencies: Audio, moments: Audio) -> Audio:
        singing = middle * (0.75 + 0.5 * np.clip(moments / seconds, 0, 1))
        away = np.log2(np.maximum(frequencies, 1) / singing) / 0.8
        hollow = 0.5 / (1 + (np.log2(np.maximum(frequencies, 1) / 340) / 0.3) ** 2)
        return np.asarray(1 / (1 + np.abs(away) ** 3) + hollow)

    torn = synth.shaded(synth.colored(seconds, seed, 0), board)
    torn /= np.sqrt((torn**2).mean())
    return np.asarray(torn * teeth * speed * (1 if there else BACK))


WINCH = ((0, 98), (0.45, 196), (1.75, 196), (2.35, 92))  # seconds and Hz: up to G3
LOAD = (5.5, 0.012)  # per second, and as a share of the pitch, that the load swings
HOOK = (2.38, -5)  # seconds and dB at which it hangs still
# seconds from one click of the ratchet to the next, at the start, at speed, at the end
RATCHET = ((0, 0.16), (0.6, 0.075), (1.6, 0.07), (2.2, 0.17))
PAWL = bodies.TIN._replace(loss=0.05, leak=70)
FRAME = bodies.WOOD._replace(leak=45)


def crane(seed: int) -> Audio:
    """A small winch pulls something up, and the next time somebody turns a crank."""
    work = _winch(seed) if seed == 1 else _crank(seed)
    return distance.far(work, SITE._replace(highest=4200))


def _winch(seed: int) -> Audio:
    """The little motor gets going, pulls, and runs down."""
    seconds = WINCH[-1][0]
    at = synth.times(seconds)
    swings, deep = LOAD
    pitch = synth.envelope(seconds, *WINCH)
    pitch = pitch * (1 + deep * np.sin(2 * np.pi * swings * at))
    motor = 2 * ((np.cumsum(pitch) / RATE) % 1) - 1
    gears = synth.tone(3.02 * pitch)

    def case(frequencies: Audio, _moments: Audio) -> Audio:
        first, second = (
            1 / (1 + ((frequencies - middle) / width) ** 2)
            for middle, width in ((390, 160), (900, 260))
        )
        return np.asarray(first + 0.45 * second + 0.02)

    oil = 0.03 * synth.noise(seconds, seed, 1500, 15_000)
    whole = synth.normalized(synth.shaded(motor + 0.5 * gears, case)) + oil
    whole *= synth.envelope(
        seconds, (0, 0), (0.15, 0.7), (0.5, 1), (1.7, 0.9), (seconds, 0)
    )
    start, level = HOOK
    hook = bodies.struck(PAWL._replace(leak=22), 392, 0.25, seed)
    return synth.layered(Layer(whole), Layer(hook, start, level))


def _crank(seed: int) -> Audio:
    """The pawl of a hand winch clicks from tooth to tooth."""
    layers: list[Layer] = []
    seconds, gaps = np.transpose(RATCHET)
    start = 0.0
    while start < seconds[-1]:
        number = len(layers)
        click = synth.layered(
            Layer(bodies.struck(PAWL, 740 + 25 * (number % 3), 0.05, seed)),
            Layer(bodies.struck(FRAME, 330, 0.08, seed), level=1),
        )
        layers.append(Layer(click, start, -1.5 * (number % 2)))
        start += float(np.interp(start, seconds, gaps))
    return synth.layered(*layers)


SOUNDS = (
    Effect("hammering", SCENERY, hammering, variants=3),
    Effect("saw", SCENERY, saw, variants=2),
    Effect("crane", SCENERY, crane, variants=2),
)

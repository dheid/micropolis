"""What answers where nobody lives: the wind, a duck, birds in the woods and a fire."""

from typing import NamedTuple

import numpy as np

from sounds import bodies, debris, synth, toys, water
from sounds.families import VOICES, Effect
from sounds.synth import RATE, Audio, Grain, Layer
from sounds.toys import Point, Shape, Sound


class Gust(NamedTuple):
    """One breath of the wind over the grass."""

    pitch: tuple[Point, ...]
    course: tuple[Point, ...]


GUSTS = (
    Gust(
        ((0, 470), (0.42, 930), (0.75, 700), (1.25, 420)),
        ((0, 0.2), (0.4, 1), (0.7, 0.5), (1.25, 0)),
    ),
    Gust(
        ((0, 640), (0.2, 780), (0.42, 520), (0.8, 1050), (1.25, 560)),
        ((0, 0.3), (0.2, 0.75), (0.42, 0.25), (0.78, 1), (1.25, 0)),
    ),
)
WHISTLE = 0.07  # octaves, of the note that the wind finds
GRASS = Grain(per_second=170, low=2500, high=10_000, length=0.0016)


def wind(seed: int) -> Audio:
    """A breath of wind whistles over the grass, which rustles."""
    gust = toys.variant(GUSTS, seed)
    seconds = gust.pitch[-1][0]
    force = toys.curve(gust.course)
    octave = tuple((at, 2.02 * hertz) for at, hertz in gust.pitch)
    grass = synth.normalized(synth.grains(seconds, seed + 3, GRASS))
    layers = [
        Layer(toys.air(gust.pitch, WHISTLE, seed) * force),
        Layer(toys.air(octave, WHISTLE, seed + 1) * force**1.5, level=-10),
        Layer(toys.air(gust.pitch, 1.4, seed + 2) * force, level=-9),
        Layer(grass * force**2, level=-15),
    ]
    return toys.ended(layers, seconds, 0.15)


# seconds, bend of the pitch and dB of each quack
QUACKS = (
    ((0, 1, 0), (0.27, 0.9, -2)),
    ((0, 1.12, 0), (0.2, 1.02, -2), (0.38, 0.93, -4)),
)
QUACK = 0.18  # seconds


def quack(bend: float, seed: int) -> Audio:
    """The nose of a duck: wide open at once, and shut again."""
    return toys.voiced(
        Sound(
            pitch=tuple(
                (at, bend * hertz)
                for at, hertz in ((0, 235), (0.03, 300), (0.1, 275), (QUACK, 190))
            ),
            course=((0, 0), (0.008, 1), (0.1, 0.8), (QUACK, 0)),
            mouth=(
                Shape(0, (620, 1250, 2500)),
                Shape(0.06, (1050, 1850, 2900)),
                Shape(QUACK, (650, 1200, 2500)),
            ),
            breath=0.15,
            rough=0.35,
            rattle=74,
            drive=2.5,
        ),
        seed,
    )


def duck(seed: int) -> Audio:
    """A duck on the pond says what it thinks, and the water drips from it."""
    said = toys.variant(QUACKS, seed)
    layers = [
        Layer(quack(bend, seed + number), start, level)
        for number, (start, bend, level) in enumerate(said)
    ]
    drop = said[-1][0] + QUACK + 0.05
    layers.append(Layer(water.bubble(880 + 110 * seed, 0.3), drop, -11))
    return toys.ended(layers, drop + 0.2, 0.05)


# seconds and the notes of a call: (seconds in the note, Hz)
CALLS = (
    tuple(
        (0.125 * number, ((0, hertz), (0.1, 0.96 * hertz)))
        for number, hertz in enumerate((4186, 3136, 4186, 3136, 4186, 3136))
    ),
    (
        (0, ((0, 4300), (0.09, 3900))),
        (0.12, ((0, 4100), (0.08, 3700))),
        (0.225, ((0, 3800), (0.07, 3400))),
        (0.315, ((0, 3500), (0.06, 3100))),
        (0.395, ((0, 3200), (0.06, 2800))),
        (0.48, ((0, 2400), (0.07, 2700), (0.13, 4000), (0.2, 3600))),
    ),
)
LEAVES = Grain(per_second=120, low=1800, high=9000, length=0.002)


def birds(seed: int) -> Audio:
    """A small bird calls from the leaves: a titmouse, or a chaffinch."""
    call = toys.variant(CALLS, seed)
    layers = [
        Layer(toys.whistled(note, seed + number), start, -0.4 * number)
        for number, (start, note) in enumerate(call)
    ]
    seconds = call[-1][0] + 0.32
    rustle = synth.grains(seconds, seed, LEAVES)
    rustle *= synth.envelope(seconds, (0, 0.5), (0.3, 1), (seconds, 0))
    layers.append(Layer(synth.normalized(rustle), level=-19))
    return toys.ended(layers, seconds, 0.12, 0.35)


# seconds and the leap of the startled chirps
FRIGHTS = (
    ((0, (2300, 5200, 4600)), (0.1, (2700, 6000, 4300))),
    ((0, (3000, 5600, 5200)), (0.075, (3000, 5900, 5200)), (0.15, (2500, 6100, 3600))),
)
FLAPS = 8
FLAP = 0.052  # seconds between two of its first strokes of the wings


def startled(seed: int) -> Audio:
    """A bird gives a start, cries out and flutters away."""
    cries = toys.variant(FRIGHTS, seed)
    layers = [
        Layer(
            toys.whistled(((0, low), (0.035, high), (0.075, last)), seed + number),
            start,
        )
        for number, (start, (low, high, last)) in enumerate(cries)
    ]
    start = cries[-1][0] + 0.07
    for number in range(FLAPS):
        wing = toys.air(((0, 700), (0.035, 1500)), 1.1, seed + 10 + number)
        wing *= np.hanning(len(wing))
        layers.append(Layer(wing, start, -5 - 2.2 * number))
        start += FLAP * (1 + 0.03 * number)
    return toys.ended(layers, start + 0.08, 0.08)


# seconds, Hz and dB of the knots in the wood that burst
KNOTS = (
    ((0, 740, 0), (0.16, 1180, -7), (0.47, 590, -2), (0.56, 1480, -9)),
    ((0, 1050, -3), (0.09, 660, 0), (0.33, 1320, -8), (0.68, 830, -3)),
)
KNOT = bodies.WOOD._replace(loss=0.09, leak=45)
SPARKS = debris.Heap(low=800, high=6000, ring=1.4, contact=1.4, bouncing=0.2)
BURNS = 0.95  # seconds


def crackle(seed: int) -> Audio:
    """A camp fire: knots burst in the wood, and sparks crackle after them."""
    knots = toys.variant(KNOTS, seed)
    many = np.full(round(BURNS * RATE), 45.0)
    for start, _, _ in knots:
        first = round(start * RATE)
        many[first : first + round(0.08 * RATE)] += 130
    glow = toys.air(((0, 330), (BURNS, 260)), 1.2, seed)
    layers = [
        *toys.strokes(KNOT, knots, 0.07, seed, bodies.HAMMER),
        Layer(debris.tumbling(SPARKS, many, seed), level=-3),
        Layer(glow * synth.envelope(BURNS, (0, 0.6), (0.5, 1), (BURNS, 0)), level=-18),
    ]
    return toys.ended(layers, BURNS, 0.2)


SOUNDS = (
    Effect("voice-land", VOICES, wind, variants=2),
    Effect("voice-water", VOICES, duck, variants=2),
    Effect("voice-woods", VOICES, birds, variants=2),
    Effect("voice-bird", VOICES, startled, variants=2),
    Effect("voice-fire", VOICES, crackle, variants=2),
)

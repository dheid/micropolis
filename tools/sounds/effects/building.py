"""What is built and torn down, each sound one single touch of the material."""

from typing import NamedTuple

import numpy as np

from sounds import bodies, debris, finish, synth
from sounds.families import BUILDING, TICK, Effect
from sounds.synth import Audio, Layer

# a stone or a board that lies on the ground cannot ring
SLAB = bodies.Body(debris.FORMS, loss=0.13, leak=45)
PEG = bodies.WOOD._replace(loss=0.12, leak=60)
SOFT = bodies.Beater(0.0009, 0.25)

SLABS = (430, 510, 380, 470)  # Hz

# the clank of a rail is in its higher modes, counted here from the second one of a
# bar; its sleeper lets them ring only shortly, or it would be a bell
RAILS = bodies.Body((1, 1.96, 3.24, 4.84), loss=0.0035, leak=17, split=0.001)
FIRST_MODE = 1 / 2.757
SLEEPERS = ((1720, 262), (1960, 220), (1480, 294), (2230, 247))  # Hz: steel and wood
IRON = bodies.Beater(0.00015, 0.3)
BED = debris.SHINGLE._replace(low=380, high=6000)

SOIL = debris.Grit(low=240, high=3400, touches=9000, many=1, quiet=0.6, uneven=0.4)
STAKE = bodies.WOOD._replace(loss=0.045, leak=18)
STAKES = ((659, 0.05), (784, 0.035), (587, 0.065), (880, 0.045))  # Hz, s into the soil

# the hall is a wooden box whose tin roof trembles as it touches the ground
BOX = bodies.Body(bodies.PLATE, loss=0.07, leak=9)
SETTLING = debris.WRECKAGE._replace(low=300, high=5000)
ROOF = bodies.TIN._replace(loss=0.011, leak=6)
HOUSES = ((220, 466, 23), (185, 415, 19))  # Hz of the box, its roof and its trembling

CONTACT = bodies.TIN._replace(loss=0.013, leak=70)

LEAVES = synth.Grain(per_second=2600, low=2200, high=8500, length=0.0016)
# Hz of the trunk, seconds that the leaves move, how often per second they swing
TREES = ((587, 0.34, 9), (494, 0.42, 7), (698, 0.28, 11))

PUSHES = ((105, 1), (88, 0.85), (122, 1.15))  # Hz of the ground, size of the rubble
TICKS = (620, 700, 540, 790, 480)  # Hz


def _swell(seconds: float, rise: float, fall: float, start: float = 0.45) -> Audio:
    """One gesture: it is there at once, leans in and lets go."""
    at = synth.times(seconds)
    up = start + (1 - start) * np.sin(np.pi / 2 * np.clip(at / rise, 0, 1))
    gone = np.clip((at - rise) / fall, 0, 1)
    return np.asarray(up * np.cos(np.pi / 2 * gone) ** 2)


def _of(values: tuple[float, ...], seed: int) -> float:
    return values[(seed - 1) % len(values)]


def set_stone(seed: int) -> Audio:
    """A paving stone is set down into sand, one short dull knock."""
    hertz = _of(SLABS, seed)
    slab = bodies.struck(SLAB, hertz, 0.16, seed, SOFT)
    ground = synth.tone(0.3 * hertz * (1 + 0.5 * synth.fall(12_000, 0.01)))
    ground *= synth.fall(len(ground), 0.026)
    # the sand gives way in the same moment, so that both are one
    sand = debris.grinding(debris.SHINGLE, _swell(0.13, 0.008, 0.11, 0.8), seed)
    mix = synth.layered(Layer(slab), Layer(ground, level=-8), Layer(sand, level=-2))
    return finish.in_room(synth.saturate(synth.normalized(mix), 1.4), 0.15)


def push(seed: int) -> Audio:
    """The blade pushes once, and what stood there gives way."""
    hertz, scale = PUSHES[(seed - 1) % len(PUSHES)]
    course = _swell(0.24, 0.01, 0.22, 0.9)
    grit = debris.WRECKAGE._replace(low=210 * scale, high=6000 * scale)
    rubble = debris.grinding(grit, course, seed)
    size = len(rubble)
    ground = synth.tone(hertz * (1 + 0.9 * synth.fall(size, 0.03)))
    ground *= synth.fall(size, 0.07)
    boards = bodies.struck(PEG, 3.8 * hertz, 0.12, seed, SOFT)
    mix = synth.layered(
        Layer(rubble, level=-6),
        Layer(ground, level=-6),
        Layer(boards),
    )
    return finish.in_room(synth.saturate(synth.normalized(mix), 1.6), 0.15)


def tick(seed: int) -> Audio:
    """The road grows by a tile: a tiny peg of wood, softer than any other sound."""
    hertz = _of(TICKS, seed)
    return synth.layered(
        Layer(bodies.struck(PEG, hertz, 0.045, seed, bodies.Beater(0.0005, 0.15))),
        Layer(bodies.struck(PEG, 0.5 * hertz, 0.045, seed + 9, SOFT), level=-9),
    )


class Current(NamedTuple):
    """A contact that closes: how the current buzzes in it."""

    hertz: float  # twice the turns of the current, D G A B as in the music
    seconds: float
    middle: float  # Hz, around which it sizzles


CURRENTS = (
    Current(196, 0.2, 1900),
    Current(246.94, 0.16, 2500),
    Current(146.83, 0.24, 1500),
    Current(220, 0.13, 3100),
)


def lay_rail(seed: int) -> Audio:
    """A rail is laid on its sleeper: steel meets wood once."""
    steel, wood = SLEEPERS[(seed - 1) % len(SLEEPERS)]
    rail = bodies.struck(RAILS, steel, 0.3, seed, IRON)
    whole = bodies.struck(PEG, FIRST_MODE * steel, 0.2, seed + 9, bodies.STICK)
    sleeper = bodies.struck(PEG, wood, 0.14, seed + 5, SOFT)
    bed = debris.grinding(BED, _swell(0.07, 0.006, 0.06, 0.8), seed)
    mix = synth.layered(
        Layer(rail, level=-2),
        Layer(whole, level=-6),
        Layer(sleeper),
        Layer(bed, level=-12),
    )
    return finish.in_room(synth.saturate(synth.normalized(mix), 1.3), 0.15)


def close_circuit(seed: int) -> Audio:
    """The wire touches its pole, and the current jumps into it with a buzz."""
    current = CURRENTS[(seed - 1) % len(CURRENTS)]
    course = _swell(current.seconds, 0.008, current.seconds - 0.01, 0.8)
    size = len(course)
    # an arc lights up twice in every turn of the current, each time a little unlike
    turns = synth.times(current.seconds) * current.hertz
    unlike = np.random.default_rng(seed).uniform(0.6, 1, int(turns[-1]) + 1)
    lit = np.abs(np.cos(np.pi * turns)) ** 5 * unlike[turns.astype(int)]
    arc = lit * synth.noise(current.seconds, seed, 500, 11_000)
    hum = synth.tone(np.full(size, current.hertz), "saw")
    buzz = synth.normalized(synth.shaded(arc + 0.5 * hum, _around(current.middle)))
    contact = bodies.struck(CONTACT, current.middle, 0.05, seed, IRON)
    mix = synth.layered(
        Layer(buzz * course), Layer(0.35 * hum * course), Layer(contact, level=-4)
    )
    return finish.in_room(synth.saturate(synth.normalized(mix), 1.5), 0.12)


def _around(middle: float) -> synth.Shade:
    """The colour of what sounds in something small: its middle, and a little above."""

    def gain(frequencies: Audio, _seconds: Audio) -> Audio:
        octaves = np.log2(np.maximum(frequencies, 1) / middle)
        return np.asarray(1 / (1 + (octaves / 1.2) ** 4) + 0.02)

    return gain


def drive_peg(seed: int) -> Audio:
    """One blow of the mallet drives the peg of a plot into the soil."""
    hertz, depth = STAKES[(seed - 1) % len(STAKES)]
    peg = bodies.struck(STAKE, hertz, 0.16, seed, bodies.STICK)
    soil = debris.grinding(SOIL, _swell(depth + 0.05, 0.008, depth + 0.04, 0.9), seed)
    ground = synth.tone(0.4 * hertz * (1 + 0.6 * synth.fall(9600, 0.012)))
    ground *= synth.fall(len(ground), 0.022)
    mix = synth.layered(Layer(peg), Layer(soil, level=-3), Layer(ground, level=-10))
    return finish.in_room(synth.saturate(synth.normalized(mix), 1.3), 0.15)


def set_down(seed: int) -> Audio:
    """A whole hall is set down: it is heavy, and its tin roof trembles."""
    hertz, tin, trembling = HOUSES[(seed - 1) % len(HOUSES)]
    box = bodies.struck(BOX, hertz, 0.7, seed, bodies.Beater(0.0012, 0.2))
    ground = synth.tone(0.5 * hertz * (1 + 0.8 * synth.fall(len(box), 0.03)))
    ground *= synth.fall(len(box), 0.11)
    course = _swell(0.55, 0.012, 0.53, 0.9)
    rubble = debris.grinding(SETTLING, course, seed)
    roof = bodies.struck(ROOF, tin, 0.7, seed + 3, SOFT)
    roof *= 0.65 + 0.35 * np.cos(2 * np.pi * trembling * synth.times(0.7))
    mix = synth.layered(
        Layer(box, level=-3),
        Layer(ground, level=-12),
        Layer(rubble, level=-5),
        Layer(roof),
    )
    return finish.in_room(synth.saturate(synth.normalized(mix), 1.7), 0.2)


def plant(seed: int) -> Audio:
    """A small tree is set into loose soil, and its leaves shake."""
    hertz, seconds, swinging = TREES[(seed - 1) % len(TREES)]
    trunk = bodies.struck(PEG, hertz, 0.08, seed, SOFT)
    soil = debris.grinding(SOIL, _swell(0.13, 0.01, 0.12, 0.8), seed)
    course = _swell(seconds, 0.03, seconds - 0.03, 0.5) ** 1.5
    course *= 0.8 + 0.2 * np.cos(2 * np.pi * swinging * synth.times(seconds))
    leaves = synth.normalized(synth.grains(seconds, seed, LEAVES)) * course
    mix = synth.layered(
        Layer(trunk, level=-6), Layer(soil, level=-3), Layer(leaves, level=0)
    )
    return finish.in_room(synth.normalized(mix), 0.15)


ROAD = Effect("build-road", BUILDING, set_stone, 4, replaces="layzone.wav", often=True)
BULLDOZER = Effect("bulldoze", BUILDING, push, variants=3, often=True)
RAIL = Effect("build-rail", BUILDING, lay_rail, variants=4, often=True)
WIRE = Effect("build-wire", BUILDING, close_circuit, variants=4, often=True)
ZONE = Effect("build-zone", BUILDING, drive_peg, variants=4, often=True)
HOUSE = Effect("build-building", BUILDING, set_down, variants=2, often=True)
PARK = Effect("build-park", BUILDING, plant, variants=3, often=True)
BUILT = (ROAD, BULLDOZER, RAIL, WIRE, ZONE, HOUSE, PARK)
SOUNDS = (*BUILT, Effect("drag-tick", TICK, tick, variants=5))

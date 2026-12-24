"""What is built and torn down, each sound one single touch of the material."""

import numpy as np

from sounds import bodies, debris, finish, synth
from sounds.families import BUILDING, TICK, Effect
from sounds.synth import Audio, Layer

# a stone or a board that lies on the ground cannot ring
SLAB = bodies.Body(debris.FORMS, loss=0.13, leak=45)
PEG = bodies.WOOD._replace(loss=0.12, leak=60)
SOFT = bodies.Beater(0.0009, 0.25)

SLABS = (430, 510, 380, 470)  # Hz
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


ROAD = Effect("build-road", BUILDING, set_stone, 4, replaces="layzone.wav", often=True)
BULLDOZER = Effect("bulldoze", BUILDING, push, variants=3, often=True)
SOUNDS = (ROAD, BULLDOZER, Effect("drag-tick", TICK, tick, variants=5))

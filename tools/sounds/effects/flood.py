"""A flood: drops, a rush that grows, a wall of water, and a duck that bobs by."""

import numpy as np

from sounds import bodies, drama, synth, water
from sounds.drama import Hit
from sounds.families import DISASTER, Effect
from sounds.synth import RATE, Audio, Layer

SECONDS = 3.95
WALL = 1.5  # seconds, when the wall of water is there: the climax
HOLE = 2.45  # seconds, when it draws back
WINK = 2.95  # seconds, when the duck comes
DROPS = (Hit(0, 587, -6, -0.3), Hit(0.13, 880, -8, 0.4), Hit(0.27, 494, -6, 0.1))
CARRIED = (Hit(0.05, 196, 0, -0.6), Hit(0.24, 247, -3, 0.6), Hit(0.45, 185, -4, 0))
PAIL = (Hit(0.34, 294, -7, 0.5),)
SQUEAK = 0.17  # seconds


def flooding(seed: int) -> Audio:
    """It drips and rushes, a wall of water rolls over all, and a duck stays on top."""
    force = synth.envelope(
        SECONDS,
        (0, 0.15),
        (0.5, 0.19),
        (1.1, 0.45),
        (WALL - 0.12, 0.6),
        (WALL, 0.45),  # it takes a breath before it falls
        (WALL + 0.12, 1),
        (HOLE - 0.25, 0.75),
        (HOLE, 0.06),
        (HOLE + 0.12, 0.06),
        (HOLE + 0.45, 0.3),
        (SECONDS, 0.1),
    )
    drops = [
        Layer(water.bubble(drop.hertz, 0.3), drop.start, drop.level - 5.5, drop.side)
        for drop in DROPS
    ]

    def rushing(ear: int) -> Audio:
        return _rush(force, ear)

    def gurgling(ear: int) -> Audio:
        small = water.bubbling(420, 3200, 120 + 900 * force, ear)
        large = water.bubbling(190, 900, 14 + 300 * force**1.5, ear + 40)
        return np.asarray(0.7 * small * force**0.8 + large * force)

    layers = [
        Layer(drama.wide(rushing, seed), level=2),
        Layer(drama.wide(gurgling, seed + 10), level=2),
        *drops,
        Layer(_wall(seed), start=WALL, level=0),
        Layer(duck(seed), start=WINK, level=-20, side=-0.45),
    ]
    return drama.finished(layers, SECONDS)


def _rush(force: Audio, seed: int) -> Audio:
    """The foam on top of it, which is brighter the harder the water comes."""
    at = np.arange(len(force)) / RATE
    swell = np.exp(0.25 * drama.wavering(SECONDS, 5, seed + 5))

    def foam(frequencies: Audio, seconds: Audio) -> Audio:
        strong = np.interp(seconds, at, force)
        open_to = 500 + 6000 * strong**1.3
        low = 1 / (1 + (160 / np.maximum(frequencies, 1)) ** 4)
        return np.asarray(low / (1 + (frequencies / open_to) ** 1.3))

    air = synth.shaded(synth.colored(SECONDS, seed, -3), foam)
    return synth.normalized(air) * force * np.minimum(swell, 1.6) / 1.6


def _wall(seed: int) -> Audio:
    """The wall breaks: a heavy slap, and what stood there is carried away."""
    seconds = HOLE - WALL
    size = round(seconds * RATE)

    def slap(ear: int) -> Audio:
        blow = synth.noise(seconds, ear, 140, 3500)
        return np.asarray(blow * synth.fall(size, 0.16))

    layers = [
        Layer(drama.boom(82, seconds, 0.22), level=-5),
        Layer(drama.wide(slap, seed + 20), level=-1),
        *drama.hits(bodies.WOOD, CARRIED, 0.4, seed + 30),
        *drama.hits(bodies.TIN, PAIL, 0.4, seed + 40),
    ]
    return synth.normalized(synth.layered(*layers)[:size])


def duck(seed: int) -> Audio:
    """A bath duck is squeezed by a wave: in, out, and once more farther away."""
    wheeze = [_squeak(1, seed), _squeak(0.8, seed + 1)]
    return synth.layered(
        Layer(wheeze[0]),
        Layer(wheeze[1], start=SQUEAK + 0.03, level=-3),
        Layer(wheeze[0], start=0.56, level=-7),
        Layer(wheeze[1], start=0.56 + SQUEAK + 0.03, level=-10),
    )


def _squeak(bend: float, seed: int) -> Audio:
    """Air through the small tin whistle in its belly, which jumps to its note."""
    pitch = bend * synth.envelope(
        SQUEAK, (0, 620), (0.03, 980), (0.11, 1110), (SQUEAK, 900)
    )
    reed = synth.tone(pitch, "square") + 0.12 * synth.noise(SQUEAK, seed, 900, 9000)

    def belly(frequencies: Audio, _seconds: Audio) -> Audio:
        octaves = np.log2(np.maximum(frequencies, 1) / 1500)
        return np.asarray(1 / (1 + (octaves / 0.8) ** 4))

    points = (0, 0), (0.02, 1), (0.12, 0.8), (SQUEAK, 0)
    return synth.normalized(synth.shaded(reed, belly)) * synth.envelope(SQUEAK, *points)


SOUNDS = (Effect("disaster-flood", DISASTER, flooding),)

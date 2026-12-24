"""A crash: brakes and rattling tin, an impact, and the spring of the clockwork."""

import numpy as np

from sounds import bodies, debris, drama, synth
from sounds.drama import Hit
from sounds.families import DISASTER, Effect
from sounds.synth import RATE, Audio, Layer

SECONDS = 3.9
IMPACT = 1.35  # seconds: the climax
HOLE = 2.3  # seconds
WINK = 2.75  # seconds, when the spring jumps out
BRAKING = IMPACT - 0.03  # seconds; the brakes let go just before it
SQUEAL = ((0, 1180), (0.4, 1100), (1, 930), (BRAKING, 700))  # Hz of tin on tin
GRIP = 34  # times per second that the brake grips and slips
RATTLE = bodies.TIN._replace(loss=0.02, leak=30)
PARTS = (440, 587, 494, 740, 392)  # Hz of the loose parts of the bodywork
# what gives way: the front, the body, the doors, one after the other
TINS = (
    Hit(0, 165, 0, 0),
    Hit(0.03, 247, -2, -0.5),
    Hit(0.14, 196, -1, 0.6),
    Hit(0.27, 294, -2, -0.7),
    Hit(0.38, 175, 1, 0.3),
    Hit(0.53, 233, 0, -0.5),
    Hit(0.66, 208, -3, 0.6),
)
CRUSHED = bodies.TIN._replace(loss=0.02, leak=5)
SHEET = debris.Grit(low=200, high=6500, touches=15_000, many=0.5, quiet=0.6, uneven=0.7)
WINDOW = debris.Heap(low=2600, high=8000, ring=9, contact=0.3, bouncing=0.6)
LOOSE = (Hit(2.47, 392, -13, 0.7), Hit(2.6, 330, -16, -0.7), Hit(2.7, 494, -17, 0.4))
JUMP = 1.0  # seconds that the spring swings
SWING = 10.5  # times per second at first


def crashing(seed: int) -> Audio:
    """Brakes squeal, tin rattles, all of it is crushed, and a spring jumps out."""
    near = synth.envelope(IMPACT, (0, 0.19), (0.5, 0.21), (1, 0.5), (IMPACT, 0.75))
    layers = [
        Layer(_brakes(seed) * near, level=-6),
        *_rattling(near, seed),
        Layer(_rolling(near, seed), level=-1),
        Layer(_impact(seed), start=IMPACT, level=2),
        Layer(drama.wide(_settling, seed + 70), start=HOLE, level=-14),
        *drama.hits(RATTLE, LOOSE, 0.25, seed + 60),
        Layer(spring(seed), start=WINK, level=-19, side=-0.4),
    ]
    return drama.finished(layers, SECONDS)


def _brakes(seed: int) -> Audio:
    """The wheels stand still and slide: a squeal that grips and slips, and falls."""
    size = round(IMPACT * RATE)
    pitch = synth.envelope(IMPACT, *SQUEAL)
    pitch *= 1 + 0.02 * drama.wavering(IMPACT, 25, seed)
    grip = 0.6 + 0.4 * np.sin(2 * np.pi * GRIP * synth.times(IMPACT))
    squeal = synth.tone(pitch, "saw") + 0.6 * synth.tone(1.47 * pitch)
    squeal += 0.3 * synth.noise(IMPACT, seed, 700, 8000)

    def soft(frequencies: Audio, _seconds: Audio) -> Audio:
        return np.asarray(1 / (1 + (frequencies / 1900) ** 2))

    found = synth.normalized(synth.shaded(squeal, soft)) * grip
    end = synth.envelope(IMPACT, (0, 1), (BRAKING - 0.02, 1), (BRAKING, 0))
    return np.asarray(found[:size] * end)


def _rattling(near: Audio, seed: int) -> list[Layer]:
    """Everything that is loose on it knocks, harder and harder."""
    random = np.random.default_rng(seed + 3)
    starts = np.cumsum(np.concatenate([[0], random.uniform(0.035, 0.085, 30)]))
    thrown = [
        Hit(
            float(start),
            PARTS[int(random.integers(len(PARTS)))],
            20 * np.log10(near[int(start * RATE)]) - random.uniform(2, 7),
            float(random.uniform(-0.6, 0.6)),
        )
        for start in starts
        if start < BRAKING - 0.05
    ]
    return drama.hits(RATTLE, thrown, 0.12, seed)


def _rolling(near: Audio, seed: int) -> Audio:
    """What comes nearer is heavy, which is felt only when it is close."""

    def rumbling(ear: int) -> Audio:
        def low(frequencies: Audio, _seconds: Audio) -> Audio:
            deep = 1 / (1 + (90 / np.maximum(frequencies, 1)) ** 4)
            return np.asarray(deep / (1 + (frequencies / 330) ** 3))

        air = synth.shaded(synth.colored(IMPACT, ear, -3), low)
        return np.asarray(synth.normalized(air) * near**1.7)

    return drama.wide(rumbling, seed + 50)


def _impact(seed: int) -> Audio:
    """It is pressed together like a tin toy under a boot, and its windows go."""
    seconds = HOLE - IMPACT
    course = synth.envelope(
        seconds, (0, 0.9), (0.1, 0.8), (0.32, 0.4), (0.38, 1), (0.7, 0.4), (seconds, 0)
    )

    def sheet(ear: int) -> Audio:
        glass = debris.tumbling(WINDOW, 150 * course, ear + 5) * course
        return np.asarray(debris.grinding(SHEET, course, ear) + 0.3 * glass)

    layers = [
        Layer(drama.boom(92, seconds, 0.2), level=-6),
        Layer(drama.wide(sheet, seed + 20), level=0),
        *drama.hits(CRUSHED, TINS, 0.6, seed + 30),
    ]
    return synth.normalized(synth.layered(*layers)[: len(course)])


def _settling(seed: int) -> Audio:
    """The last splinters and scraps come to rest, far to both sides."""
    seconds = SECONDS - HOLE
    course = synth.envelope(seconds, (0, 0), (0.12, 0), (0.3, 1), (seconds, 0.05))
    scraps = debris.tumbling(debris.RUBBLE, 60 * course, seed)
    glass = debris.tumbling(WINDOW, 30 * course, seed + 5)
    return np.asarray(scraps * course + 0.3 * glass * course)


def spring(seed: int) -> Audio:
    """The mainspring of the clockwork jumps out and swings: boing-oing-oing."""
    at = synth.times(JUMP)
    swinging = np.exp(-at / 0.38)
    turns = 2 * np.pi * np.cumsum(SWING * (1 + 0.5 * at / JUMP)) / RATE
    pitch = 196 * (1 + 0.5 * synth.fall(len(at), 0.03))
    pitch *= 1 + 0.07 * swinging * np.sin(turns)
    coil = synth.tone(pitch, "saw") + 0.04 * synth.noise(JUMP, seed, 800, 12_000)

    def bending(frequencies: Audio, seconds: Audio) -> Audio:
        # the colour swings with the coil, which says oi-oi-oi
        way = np.interp(seconds, at, swinging * np.sin(turns))
        middle = 1150 * 2 ** (1.1 * way)
        octaves = np.log2(np.maximum(frequencies, 1) / middle)
        return np.asarray(np.exp(-((octaves / 0.35) ** 2)) + 0.06)

    found = synth.normalized(synth.shaded(coil, bending)) * synth.fall(len(at), 0.33)
    clink = bodies.struck(RATTLE, 784, 0.15, seed)
    return synth.layered(Layer(clink, level=-5), Layer(found))


SOUNDS = (Effect("disaster-crash", DISASTER, crashing),)

"""A meltdown: the hooter of the plant, a lid that flies off, and an egg timer."""

import numpy as np

from sounds import bodies, debris, drama, synth
from sounds.drama import Hit
from sounds.families import DISASTER, Effect
from sounds.synth import RATE, Audio, Layer

SECONDS = 3.95
LID = 1.55  # seconds, when the lid flies off: the climax
HOLE = 2.45  # seconds, when all the power is gone
WINK = 2.95  # seconds, when somebody's egg is done
HOOT = 0.36  # seconds
HOOTS = ((0, -7), (0.52, -4), (1.04, 0))  # when, and dB below the last one
HORN = ((520, 160), (1150, 260), (2300, 500))  # Hz and width of its bell of tin
ROUGH = 58  # times per second that its membrane rattles
COUNTER = bodies.WOOD._replace(loss=0.1, leak=120)
PRESSURE = ((0, 62), (LID, 190), (HOLE - 0.15, 165), (HOLE + 0.1, 40), (SECONDS, 30))
PLATES = (Hit(0, 156, 1, 0), Hit(0.17, 208, -1, -0.7), Hit(0.36, 185, -2, 0.7))
PIPES = (Hit(0.08, 311, -8, 0.7), Hit(0.27, 370, -9, -0.7))
HALL = debris.WRECKAGE._replace(low=190, high=5000)
PUFFS = (Hit(2.56, 0, -10, -0.6), Hit(2.72, 0, -14, 0.6))  # of steam, in the tail
TICKING = 5  # ticks before the timer rings
CLOCK = bodies.TIN._replace(loss=0.02, leak=90)
GONG = bodies.Body((1, 2.4, 4.1, 5.9), loss=0.0016, leak=7, split=0.004)


def melting(seed: int) -> Audio:
    """The plant hoots, the pressure climbs, the lid flies off, and an egg is done."""
    force = synth.envelope(
        SECONDS,
        (0, 0.1),
        (0.5, 0.16),
        (1.1, 0.42),
        (LID, 0.8),
        (LID + 0.1, 1),
        (HOLE - 0.2, 0.6),
        (HOLE, 0.02),
        (SECONDS, 0),
    )
    hooting = [
        Layer(_hoot(seed + number), start, level - 12.5)
        for number, (start, level) in enumerate(HOOTS)
    ]

    def jet(ear: int) -> Audio:
        return _steam(force, ear)

    layers = [
        *hooting,
        Layer(_turbine(force), level=-10),
        Layer(drama.wide(jet, seed), level=-3),
        *_counter(seed),
        Layer(_lid(seed), start=LID, level=3),
        *(
            Layer(_puff(seed + number), puff.start, puff.level, puff.side)
            for number, puff in enumerate(PUFFS)
        ),
        Layer(egg_timer(seed), start=WINK, level=-20, side=0.45),
    ]
    return drama.finished(layers, SECONDS)


def _hoot(seed: int) -> Audio:
    """A membrane of tin that a motor drives: it winds up, holds and winds down."""
    pitch = synth.envelope(HOOT, (0, 150), (0.09, 233), (0.28, 238), (HOOT, 170))
    rattle = 1 + 0.35 * np.sin(2 * np.pi * ROUGH * synth.times(HOOT))
    source = synth.tone(pitch, "saw") * rattle
    source += 0.06 * synth.noise(HOOT, seed, 400, 9000)

    def bell(frequencies: Audio, _seconds: Audio) -> Audio:
        found = np.full(frequencies.shape, 0.12)
        for middle, width in HORN:
            found = found + 1 / (1 + ((frequencies - middle) / width) ** 2)
        return found

    points = (0, 0.3), (0.03, 0.8), (0.1, 1), (0.28, 0.9), (HOOT, 0)
    pressed = synth.saturate(synth.normalized(synth.shaded(source, bell)), 2)
    return np.asarray(pressed * synth.envelope(HOOT, *points))


def _turbine(force: Audio) -> Audio:
    """It turns faster and faster, and when the power is gone it runs down."""
    pitch = synth.envelope(SECONDS, *PRESSURE)
    whine = synth.tone(pitch, "saw") + 0.25 * synth.tone(3.01 * pitch)
    running_down = synth.envelope(
        SECONDS, (0, 0), (HOLE - 0.2, 0), (HOLE, 0.05), (HOLE + 0.35, 0.12), (3.4, 0)
    )

    def housing(frequencies: Audio, _seconds: Audio) -> Audio:
        return np.asarray(1 / (1 + (frequencies / 900) ** 2))

    turning = synth.normalized(synth.shaded(whine, housing))
    return np.asarray(turning * np.maximum(force, running_down))


def _steam(force: Audio, seed: int) -> Audio:
    """The pressure looks for a way out, higher and higher."""
    at = np.arange(len(force)) / RATE

    def nozzle(frequencies: Audio, seconds: Audio) -> Audio:
        middle = 700 + 2600 * np.interp(seconds, at, force)
        octaves = np.log2(np.maximum(frequencies, 1) / middle)
        return np.asarray(1 / (1 + (octaves / 0.8) ** 4))

    air = synth.shaded(synth.colored(SECONDS, seed, -3), nozzle)
    return np.asarray(synth.normalized(air) * force**1.3)


def _counter(seed: int) -> list[Layer]:
    """The counter ticks faster and faster until the lid flies off."""
    random = np.random.default_rng(seed + 7)
    due = np.cumsum(synth.envelope(LID, (0, 9), (0.6, 18), (LID, 70))) / RATE
    ticks = np.arange(0, due[-1], 1) + random.uniform(0, 0.7, int(np.ceil(due[-1])))
    starts = np.searchsorted(due, ticks[ticks < due[-1]]) / RATE
    thrown = [Hit(float(start), 1865, -15, 0.35) for start in starts]
    return drama.hits(COUNTER, thrown, 0.03, seed, bodies.HAMMER)


def _lid(seed: int) -> Audio:
    """The lid flies off with a clang, its bolts with it, and the hall comes down."""
    seconds = HOLE - LID
    size = round(seconds * RATE)
    course = synth.envelope(seconds, (0, 0.5), (0.08, 1), (0.5, 0.4), (seconds, 0))

    def hall(ear: int) -> Audio:
        rubble = debris.grinding(HALL, course, ear)
        jet = synth.noise(seconds, ear + 5, 300, 7000) * synth.fall(size, 0.13)
        return np.asarray(rubble + 0.35 * jet)

    heavy = bodies.TIN._replace(leak=5)
    layers = [
        Layer(drama.boom(74, seconds, 0.24), level=-4),
        Layer(drama.wide(hall, seed + 20), level=3),
        *drama.hits(heavy, PLATES, 0.8, seed + 30, bodies.FELT),
        *drama.hits(bodies.STEEL, PIPES, 0.4, seed + 40),
    ]
    return synth.normalized(synth.layered(*layers)[:size])


def _puff(seed: int) -> Audio:
    """The last steam leaves a pipe."""
    seconds = 0.24
    air = synth.noise(seconds, seed, 500, 5000)
    return air * synth.envelope(seconds, (0, 0), (0.04, 1), (0.12, 0.4), (seconds, 0))


def egg_timer(seed: int) -> Audio:
    """In the control room an egg is done: tick, tick, tick, drring."""
    ticks = [Hit(0.075 * number, 2100, -1) for number in range(TICKING)]
    first = 0.075 * TICKING
    strokes = [Hit(first + 0.036 * number, 1175, -0.4 * number) for number in range(9)]
    return synth.layered(
        *drama.hits(CLOCK, ticks, 0.04, seed),
        *drama.hits(GONG, strokes, 0.45, seed, bodies.HAMMER),
    )


SOUNDS = (Effect("disaster-meltdown", DISASTER, melting),)

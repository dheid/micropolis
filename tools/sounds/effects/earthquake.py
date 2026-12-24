"""An earthquake: the ground growls, the china rattles, and a street tears open."""

import numpy as np

from sounds import bodies, debris, drama, synth
from sounds.drama import Hit
from sounds.families import DISASTER, Effect
from sounds.synth import RATE, Audio, Layer

SECONDS = 3.95
TEAR = 1.45  # seconds, when the ground tears open: the climax
HOLE = 2.45  # seconds
WINK = 2.9  # seconds, when a cuckoo clock was shaken out of its time
SHAKES = ((0, 7), (TEAR, 13), (HOLE, 9), (SECONDS, 5))  # of the ground per second
CHINA = bodies.Body(bodies.CUP, loss=0.009, leak=14, split=0.002)
CUPS = (1175, 1480, 1319, 1760, 1568, 1976)  # Hz
SHELF = 9  # cups that touch per second at the start
CRACKS = 9  # touches of the crack that runs through the street
CRACKING = 0.62  # seconds that it takes
BLOCK = bodies.Body(debris.FORMS, loss=0.05, leak=14)
BOULDERS = debris.RUBBLE._replace(low=150, high=2600, bouncing=0.6)
RUBBLE = debris.WRECKAGE._replace(low=180, high=4500)
CALL = ((0, 493.88, 0.15), (0.24, 392, 0.24))  # start, Hz and seconds: B and G


def quaking(seed: int) -> Audio:
    """It growls, cups dance on their shelf, the street tears, and a cuckoo calls."""
    force = synth.envelope(
        SECONDS,
        (0, 0.14),
        (0.5, 0.17),
        (1.1, 0.5),
        (TEAR, 0.8),
        (TEAR + 0.12, 1),
        (HOLE - 0.25, 0.7),
        (HOLE, 0.03),
        (HOLE + 0.15, 0.03),
        (HOLE + 0.4, 0.17),
        (SECONDS, 0.03),
    )

    def growling(ear: int) -> Audio:
        return _ground(force, ear)

    def falling(ear: int) -> Audio:
        return debris.tumbling(BOULDERS, 130 * force**2, ear) * force

    layers = [
        Layer(drama.wide(growling, seed), level=0),
        Layer(drama.wide(falling, seed + 10), level=-3),
        *_china(force, seed),
        Layer(_tear(seed), start=TEAR, level=2),
        Layer(cuckoo(seed), start=WINK, level=-17, side=0.5),
    ]
    return drama.finished(layers, SECONDS)


def _ground(force: Audio, seed: int) -> Audio:
    """A growl that shakes; its overtones are what small speakers play of it."""
    at = synth.times(SECONDS)
    second, often = np.array(SHAKES).T
    turns = np.cumsum(np.interp(at, second, often)) / RATE
    shaking = 0.55 + 0.45 * np.sin(2 * np.pi * turns + 0.4 * seed)

    def deep(frequencies: Audio, _seconds: Audio) -> Audio:
        low = 1 / (1 + (100 / np.maximum(frequencies, 1)) ** 4)
        return np.asarray(low / (1 + (frequencies / 330) ** 2.5))

    raw = synth.normalized(synth.shaded(synth.colored(SECONDS, seed, -3), deep))
    return np.asarray(synth.saturate(raw, 4) * shaking * force)


def _china(force: Audio, seed: int) -> list[Layer]:
    """The cups on a shelf touch each other in the beat of the ground."""
    random = np.random.default_rng(seed + 3)
    due = np.cumsum(SHELF + 26 * force) / RATE
    starts = np.searchsorted(due, np.arange(0, due[-1], 1)) / RATE
    thrown = [
        Hit(
            float(start),
            CUPS[int(random.integers(len(CUPS)))],
            20 * np.log10(0.35 + 0.65 * force[int(start * RATE)])
            - random.uniform(0, 6),
            float(random.uniform(-0.8, 0.8)),
        )
        for start in starts
        if start < HOLE - 0.1
    ]
    layers = drama.hits(CHINA, thrown, 0.16, seed)
    return [layer._replace(level=layer.level - 11.5) for layer in layers]


def _crack() -> list[Hit]:
    """It runs from the left to the right and opens deeper with every touch."""
    way = np.linspace(0, 1, CRACKS)
    starts = CRACKING * (1 - (1 - way) ** 1.6)
    return [
        Hit(float(start), 330 - 144 * part, -5 * part, 1.6 * part - 0.8)
        for start, part in zip(starts, way, strict=True)
    ]


def _tear(seed: int) -> Audio:
    """The crack runs through the street, and what stood on it falls in."""
    seconds = HOLE - TEAR
    course = synth.envelope(seconds, (0, 0.6), (0.1, 1), (0.6, 0.5), (seconds, 0))

    def grinding(ear: int) -> Audio:
        return debris.grinding(RUBBLE, course, ear)

    layers = [
        Layer(drama.boom(74, seconds, 0.26), level=-6),
        Layer(drama.wide(grinding, seed + 20), level=-1),
        *drama.hits(BLOCK, _crack(), 0.25, seed + 30, bodies.HAMMER),
    ]
    return synth.normalized(synth.layered(*layers)[: len(course)])


def _decibels(level: float) -> float:
    return float(20 * np.log10(level))


def cuckoo(seed: int) -> Audio:
    """The small door of the clock opens, and its two pipes call."""
    door = bodies.struck(bodies.WOOD, 740, 0.08, seed)
    pipes = [
        Layer(_pipe(hertz, seconds, seed + number), 0.09 + start, -1.5 * number)
        for number, (start, hertz, seconds) in enumerate(CALL)
    ]
    return synth.layered(
        Layer(door, level=-7), *pipes, Layer(door, start=0.68, level=-9)
    )


def _pipe(hertz: float, seconds: float, seed: int) -> Audio:
    """A stopped pipe of wood, blown by a small bellows."""
    size = round(seconds * RATE)
    pitch = hertz * (1 - 0.05 * synth.fall(size, 0.012))
    breath = synth.noise(seconds, seed, 1500, 12_000)
    found = synth.tone(pitch) + 0.16 * synth.tone(3 * pitch) + 0.07 * breath
    points = (0, 0), (0.015, 1), (seconds - 0.05, 0.8), (seconds, 0)
    return np.asarray(found * synth.envelope(seconds, *points))


SOUNDS = (Effect("disaster-earthquake", DISASTER, quaking),)

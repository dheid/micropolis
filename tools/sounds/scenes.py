"""Places of the city as the game mixes them, to judge their sounds together.

The busy crossing follows issue #1495: the loop of the traffic, over it single vehicles
that pass from one side to the other, now and then a horn and brakes.
"""

import numpy as np

from sounds.audition import RATE, Start, Takes, mixed
from sounds.synth import Audio

SECONDS = 30
SEED = 1495
FIRST = 1.5  # seconds of the loop alone
GAPS = (0.9, 3.4)  # seconds between two vehicles
MOST = 3  # vehicles that pass at once
EVERY_BUS = 5  # that many vehicles, one is a bus
RARE = (("brakes", 12.4), ("horn", 21.2))  # seconds, once in the half minute
FARTHEST = 0.7  # to a side, so that no ear is left alone
STEP_BACK = 0.5  # of the loop, while a single sound is heard
EASE = 0.6  # seconds that the loop takes for it


def schedule(takes: Takes) -> list[Start]:
    """When which sound begins, in the order of the time."""
    random = np.random.default_rng(SEED)
    found = [Start(second, name, 0) for name, second in RARE]
    ends: list[float] = []
    car = 0
    second, number = FIRST, 0
    while True:
        number += 1
        name = "bus-pass" if number % EVERY_BUS == 0 else "car-pass"
        if name == "car-pass":
            # any other than the last one
            car += int(random.integers(1, len(takes[name])))
            car %= len(takes[name])
        variant = car if name == "car-pass" else 0
        length = len(takes[name][variant]) / RATE
        if len(ends) >= MOST:
            second = max(second, sorted(ends)[-MOST])
        if second + length > SECONDS:
            return sorted(found, key=lambda each: each.seconds)
        found.append(Start(second, name, variant))
        ends.append(second + length)
        second += float(random.uniform(*GAPS))


def moved(audio: Audio, way: int) -> Audio:
    """The sound on its way from the left to the right (1) or back (-1)."""
    side = way * FARTHEST * np.linspace(-1, 1, len(audio))
    ears = np.sqrt(np.stack([1 - side, 1 + side], axis=1))
    return np.asarray(audio.mean(axis=1)[:, None] * ears)


def crossing(takes: Takes) -> Audio:
    """Half a minute above a busy crossing, not yet at the volume of the game."""
    size = SECONDS * RATE
    level = np.ones(size)
    parts = []
    for number, start in enumerate(schedule(takes)):
        audio = moved(takes[start.name][start.variant], 1 if number % 2 else -1)
        parts.append((start.seconds, audio))
        at = np.arange(size) / RATE - start.seconds
        inside = np.minimum(at, len(audio) / RATE - at) / EASE
        level = np.minimum(level, 1 - (1 - STEP_BACK) * np.clip(inside, 0, 1))
    loop = np.resize(takes["traffic-dense"][0], (size, 2)) * level[:, None]
    return mixed([(0, loop), *parts])[:size]

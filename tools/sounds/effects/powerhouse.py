"""The power plant and its lines: a warm hum on G, and small sparks."""

from typing import NamedTuple

import numpy as np

from sounds import circles, distance, synth
from sounds.distance import Away
from sounds.families import AMBIENCE, SCENERY, Effect
from sounds.synth import RATE, Audio, Layer

HUM = 20  # seconds
G = 98.0  # Hz, a whole number of turns in the loop
# overtones that are G, B and D, so that the hum is a soft chord of G
OVERTONES = {1: 0.5, 2: 1, 3: 0.4, 4: 0.55, 5: 0.16, 6: 0.3, 8: 0.14, 10: 0.05}
BREATHING = 2.8  # seconds, the quickest in which an overtone comes forward or goes
BREATH = 0.22  # how far
APART = 0.5  # of a turn, by which the ears hear the overtones differently
COOLING = -9  # dB of the air of the fans
FIZZ = -25  # dB of the fine buzz above it, in step with the hum


def hum(seed: int) -> Audio:
    """The transformers of a power plant, as steady as a cat that purrs."""
    at = np.arange(HUM * RATE) / RATE
    phases = np.random.default_rng(seed).uniform(0, 1, len(OVERTONES))
    found = np.zeros((len(at), 2))
    for phase, (number, level) in zip(phases, OVERTONES.items(), strict=True):
        for ear in (0, 1):
            course = circles.wander(HUM, seed + 10 * number + ear, BREATHING)
            turns = number * G * at + phase + APART * ear / 4
            swell = level * np.exp(BREATH * course)
            found[:, ear] += swell * np.sin(2 * np.pi * turns)
    loud = np.sqrt((found**2).mean())
    fans = circles.wide(HUM, seed + 200, circles.bell(330, 1.1))
    buzz = circles.wide(HUM, seed + 300, circles.bell(1500, 0.8))
    buzz *= np.abs(np.sin(2 * np.pi * G * at))[:, None] ** 3
    found += loud * (10 ** (COOLING / 20) * fans + 10 ** (FIZZ / 20) * buzz)
    return synth.normalized(found)


MASTS = Away(highest=3200, echo=-15, seconds=0.3)


class Crackle(NamedTuple):
    """When the sparks jump, and the buzz that a longer one makes."""

    sparks: tuple[tuple[float, float], ...]  # seconds and dB
    buzz: tuple[float, float, float]  # second, length and dB


CRACKLES = (
    Crackle(
        ((0, -6), (0.07, -10), (0.11, -3), (0.52, -5), (0.6, -12)), (0.2, 0.24, -1)
    ),
    Crackle(((0, 0), (0.05, -9), (0.31, -4), (0.36, -8), (0.39, -2)), (0.72, 0.13, -5)),
)


def crackle(seed: int) -> Audio:
    """A drop of rain on an insulator: a few sparks and a small bzzt."""
    found = CRACKLES[(seed - 1) % len(CRACKLES)]
    layers = [
        Layer(_spark(seed + number), start, level)
        for number, (start, level) in enumerate(found.sparks)
    ]
    start, seconds, level = found.buzz
    at = synth.times(seconds)
    teeth = np.exp(-np.mod(at, 1 / G) / 0.0014)
    arc = synth.noise(seconds, seed + 50, 500, 6000) * teeth
    arc += 0.5 * np.sin(2 * np.pi * 784 * at) * teeth
    arc *= np.sin(np.pi * at / seconds) ** 0.4
    layers.append(Layer(synth.normalized(arc), start, level))
    return distance.far(synth.layered(*layers), MASTS)


def _spark(seed: int) -> Audio:
    """The snap of one spark, which falls in pitch while it cools."""
    seconds = 0.03
    at = synth.times(seconds)
    snap = synth.noise(seconds, seed, 700, 9000) * np.exp(-at / 0.0016)
    zap = synth.tone(np.asarray(700 + 1700 * np.exp(-at / 0.004)))
    return synth.normalized(snap + 0.6 * zap * np.exp(-at / 0.005))


SOUNDS = (
    Effect("power-hum", AMBIENCE, hum),
    Effect("power-crackle", SCENERY, crackle, variants=2),
)

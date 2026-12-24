"""The railway: small trains that clatter by, and their horn far away."""

from typing import NamedTuple

import numpy as np

from sounds import bodies, distance, synth, voices
from sounds.distance import Away
from sounds.families import SCENERY, Effect
from sounds.synth import Audio, Layer
from sounds.voices import Engine


class Train(NamedTuple):
    """A train and how it passes; its places are metres behind its front."""

    cars: int
    car: float  # metres
    bogies: tuple[float, float]  # metres behind the front of a car
    speed: float  # metres per second
    firing: float  # per second, of its motor
    engine: Engine
    motor: float  # dB beside the wheels


RAILCAR = Engine((1, 0.75, 0.9, 0.7, 0.95, 0.8), 130, 0.002, 0.25, 6, 0.04)
ELECTRIC = Engine((1,), 220, 0.0012, 0, 7, 0.9)
TRAINS = (
    Train(3, 13, (2.6, 10.4), 13.5, 52, RAILCAR, -6),
    Train(2, 16, (3, 13), 11, 71, ELECTRIC, -8),
)
COMING = 1.4  # seconds until the front is there
GONE = 1.4  # seconds after the end has passed
AXLES = 1.7  # metres between the two axles of a bogie
TRACK = 5  # metres to the track
RAIL = bodies.STEEL._replace(loss=0.022, leak=26)
SLEEPER = bodies.WOOD._replace(loss=0.07, leak=16)
JOINTS = ((0, 0), (12, -9))  # metres along the track, and dB
CLOSE = 9000  # Hz, up to which the nearest train is heard, as it is a part of the scene
DULLER, QUIETER = 2, 1.3  # powers of its distance
FADE = 1.1  # seconds at both ends


def train(seed: int) -> Audio:
    """A railcar with two carriages, and a short electric train."""
    kind = TRAINS[(seed - 1) % len(TRAINS)]
    length = kind.cars * kind.car
    seconds = COMING + length / kind.speed + GONE
    at = synth.times(seconds)
    front = kind.speed * (at - COMING)
    # how far away the nearest part of the train is
    nearest = _near(np.where(front < 0, front, np.maximum(front - length, 0)))
    wheels = synth.normalized(
        synth.layered(*(_joint(place, kind, seed) for place in _axles(kind)))
    )
    wheels = np.pad(wheels, (0, max(0, len(at) - len(wheels))))[: len(at)]
    motor = voices.engine(np.full(len(at), kind.firing), seed, kind.engine)
    rolling = synth.colored(seconds, seed + 1, -3)
    whole = (
        wheels
        + 0.5 * synth.normalized(synth.shaded(rolling, _roll)) * nearest**QUIETER
        + 10 ** (kind.motor / 20) * motor * _near(front - kind.car / 2)
    )

    def gain(frequencies: Audio, moments: Audio) -> Audio:
        cutoff = CLOSE * np.interp(moments, at, nearest) ** DULLER
        return np.asarray(1 / (1 + (frequencies / cutoff) ** 2))

    edge = np.clip(np.minimum(at, at[-1] - at) / FADE, 0, 1)
    return np.asarray(synth.shaded(whole, gain) * np.sin(np.pi / 2 * edge))


def _near(metres: Audio) -> Audio:
    return np.asarray(TRACK / np.hypot(TRACK, metres))


def _axles(kind: Train) -> list[float]:
    return [
        number * kind.car + bogie + axle
        for number in range(kind.cars)
        for bogie in kind.bogies
        for axle in (-AXLES / 2, AXLES / 2)
    ]


def _joint(place: float, kind: Train, seed: int) -> Layer:
    """One axle goes over the gaps between the rails: ta, and further on once more."""
    ta = synth.layered(
        Layer(bodies.struck(RAIL, 440, 0.12, seed)),
        Layer(bodies.struck(SLEEPER, 185, 0.18, seed, bodies.FELT), level=1),
    )
    both = synth.layered(
        *(Layer(ta, metres / kind.speed, level) for metres, level in JOINTS)
    )
    return Layer(both, COMING + place / kind.speed, -3 * (place % 2 > 1))


def _roll(frequencies: Audio, _seconds: Audio) -> Audio:
    """Steel wheels on steel, without a squeal."""
    octaves = np.log2(np.maximum(frequencies, 1) / 480)
    return np.asarray(1 / (1 + np.abs(octaves / 1.3) ** 3))


# Hz of its two pipes, D4 and B4, a sixth that is as warm as an old postcard
PIPES = (293.66, 493.88)
# second and length of the blasts
BLASTS = (((0, 1.5),), ((0, 0.32), (0.55, 1.0)))
VALLEY = Away(highest=2300, echo=-8, seconds=1.3)
VALVE = 0.07  # seconds until a pipe has its full breath


def horn(seed: int) -> Audio:
    """The horn of the train in the valley, once and long, or short and long."""
    blasts = [
        Layer(_blown(seconds, seed + number), start)
        for number, (start, seconds) in enumerate(BLASTS[(seed - 1) % len(BLASTS)])
    ]
    return distance.far(synth.layered(*blasts), VALLEY)


def _blown(seconds: float, seed: int) -> Audio:
    breath = synth.envelope(
        seconds, (0, 0), (VALVE, 1), (seconds - 0.12, 0.85), (seconds, 0)
    )
    bend = 1 - 0.05 * (1 - np.minimum(breath, 0.85) / 0.85) ** 2
    pipes = sum(synth.tone(np.asarray(hertz * bend), "saw") for hertz in PIPES)
    air = 0.12 * synth.noise(seconds, seed, 400, 6000)
    formed = synth.shaded(np.asarray(pipes) + air, _funnel)
    return np.asarray(synth.saturate(synth.normalized(formed), 1.3) * breath)


def _funnel(frequencies: Audio, _seconds: Audio) -> Audio:
    octaves = np.log2(np.maximum(frequencies, 1) / 850)
    return np.asarray(1 / (1 + np.abs(octaves / 1.1) ** 3))


SOUNDS = (
    Effect("train-pass", SCENERY, train, variants=2),
    Effect("train-horn", SCENERY, horn, variants=2, muffled=True),
)

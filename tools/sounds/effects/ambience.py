"""The living city: loops of what is far away and single sounds of what is near."""

from typing import NamedTuple

import numpy as np

from sounds import bodies, motion, synth, voices
from sounds.families import AMBIENCE, SCENERY, Effect
from sounds.motion import Way
from sounds.synth import RATE, Audio, Layer
from sounds.voices import Engine

LOOP = 24  # seconds of a loop
DENSE = 28  # vehicles that go by in it
SWELL = (3.5, 7)  # seconds that one of them is heard
# Hz of the two reeds of the horn: G and B, which fit every key of the music
REEDS = (392, 493.88)
BUS = Engine((1, 0.8, 0.92, 0.75, 0.96, 0.85), 140, 0.0014, 0.25, 7, 0.03)
SCOOTER = Engine((1, 0.93), 260, 0.0009, 0.06, 5, 0.03)
OLD = Engine((1, 0.62, 0.9, 0.7), 190, 0.0012, 0.05, 9, 0.02)
ELECTRIC = Engine((1,), 160, 0.0015, 0, 13, 0.5)


class Vehicle(NamedTuple):
    """What passes by."""

    engine: Engine
    firing: float  # per second
    tyres: float  # dB beside the engine
    wheels: float  # metres between the axles
    way: Way
    seconds: float


CARS = (
    Vehicle(voices.PETROL, 68, 5, 2.4, Way(13, 4.5), 3.2),
    Vehicle(OLD, 50, 2, 2.2, Way(11, 4.5), 3.6),
    Vehicle(ELECTRIC, 47, 6, 2.6, Way(14, 4.5), 3),
    Vehicle(SCOOTER, 96, -5, 1.2, Way(11, 4), 3),
)
COACH = Vehicle(BUS, 62, 4, 5.5, Way(8, 5.5), 4.6)


def car(seed: int) -> Audio:
    """A small car, an old one, an electric one and a scooter pass by."""
    return _vehicle(CARS[(seed - 1) % len(CARS)], seed)


def bus(seed: int) -> Audio:
    """A bus passes by and lets off its air."""
    hiss = synth.noise(0.35, seed, 1800, 9000)
    hiss *= synth.envelope(0.35, (0, 0), (0.02, 1), (0.12, 0.4), (0.35, 0))
    return synth.layered(
        Layer(_vehicle(COACH, seed)), Layer(hiss, start=3.1, level=-23)
    )


def _vehicle(vehicle: Vehicle, seed: int) -> Audio:
    """Engine, tyres, and the joint of the road under both axles."""
    seconds = vehicle.seconds
    size = len(synth.times(seconds))
    # it idles along, and only its way past the ear bends the pitch
    firing = np.full(size, vehicle.firing)
    engine = voices.engine(firing, seed, vehicle.engine)
    joint = synth.tone(np.full(size // 20, 92.0)) * synth.fall(size // 20, 0.018)
    slap = synth.noise(0.03, seed + 2, 250, 2200)
    joint[: len(slap)] += 0.7 * slap * synth.fall(len(slap), 0.006)
    axles = vehicle.wheels / vehicle.way.speed
    mix = synth.layered(
        Layer(engine),
        Layer(_tyres(seconds, seed + 1), level=vehicle.tyres),
        Layer(joint, start=seconds / 2 - axles / 2, level=-7),
        Layer(joint, start=seconds / 2 + axles / 2, level=-9),
    )
    return motion.passing(mix[:size], vehicle.way)


def _tyres(seconds: float, seed: int) -> Audio:
    """Rubber on asphalt: a rush around 700 Hz with a soft end above."""

    def rush(frequencies: Audio, _seconds: Audio) -> Audio:
        octaves = np.log2(np.maximum(frequencies, 1) / 700)
        return np.asarray(1 / (1 + (octaves / 1.1) ** 4) + 0.012)

    white = np.random.default_rng(seed).standard_normal(round(seconds * RATE))
    return 0.7 * synth.normalized(synth.shaded(white, rush))


def brakes(seed: int) -> Audio:
    """Soft old brakes: a short, thin squeal that slips down."""
    seconds = 0.6
    size = len(synth.times(seconds))
    pitch = (1300 + 260 * seed) * synth.envelope(seconds, (0, 1.03), (0.6, 0.94))
    shiver = 1 + 0.3 * np.sin(2 * np.pi * 31 * synth.times(seconds))
    squeal = synth.tone(pitch) + 0.35 * synth.tone(1.52 * pitch)
    squeal *= shiver * synth.envelope(seconds, (0, 0), (0.12, 1), (0.4, 0.6), (0.6, 0))
    return synth.layered(
        Layer(synth.normalized(squeal), level=0),
        Layer(_tyres(seconds, seed)[:size], level=-6),
    ) * synth.envelope(seconds, (0, 0), (0.1, 1), (0.6, 0))


def horn(seed: int) -> Audio:
    """The tin horn of a toy car, twice and friendly."""
    short, long = 0.1, 0.17 + 0.03 * seed
    return synth.layered(
        Layer(_honk(short, seed)), Layer(_honk(long, seed + 1), start=0.17, level=1)
    )


def _honk(seconds: float, seed: int) -> Audio:
    size = len(synth.times(seconds + 0.04))
    # the reeds need a moment until they are at their pitch
    reach = 1 - 0.05 * synth.fall(size, 0.012)
    low, high = (synth.tone(np.asarray(hertz * reach), "saw") for hertz in REEDS)
    tin = bodies.struck(bodies.TIN._replace(leak=60, loss=0.05), 820, 0.03, seed)
    both = low + high
    reeds = synth.normalized(np.convolve(both, tin)[:size]) + 0.3 * both
    course = synth.envelope(
        seconds + 0.04, (0, 0), (0.012, 1), (seconds, 0.85), (seconds + 0.04, 0)
    )
    return np.asarray(synth.saturate(synth.normalized(reeds), 1.4) * course)


def dense_traffic(seed: int) -> Audio:
    """Many vehicles around the corner, none of which the ear can follow.

    The loop is a circle: what does not end in it goes on at its start.
    """
    random = np.random.default_rng(seed)
    size = LOOP * RATE
    found = np.zeros((size, 2))
    motors = [
        synth.normalized(
            synth.shaded(
                voices.engine(np.full(round(SWELL[1] * RATE), firing), seed + number),
                _behind_houses,
            )
        )
        for number, firing in enumerate((41.0, 53.0, 67.0, 79.0))
    ]
    # evenly around the circle with some chance, so that neither gaps nor crowds return
    for number, start in enumerate(
        (np.arange(DENSE) + random.uniform(-0.3, 0.3, DENSE)) * size / DENSE
    ):
        length = round(random.uniform(*SWELL) * RATE)
        rush = _rush(length, random.uniform(260, 620), seed + 100 + number)
        motor = motors[number % len(motors)][:length]
        side = random.uniform(-0.8, 0.8)
        ears = np.sqrt(np.array([1 - side, 1 + side]) / 2)
        swell = np.hanning(length) ** 1.5 * random.uniform(0.6, 1)
        places = np.arange(round(start), round(start) + length) % size
        found[places] += ((rush + 0.6 * motor) * swell)[:, None] * ears
    return np.asarray(found / np.abs(found).max())


def _behind_houses(frequencies: Audio, _seconds: Audio) -> Audio:
    return np.asarray(1 / (1 + (frequencies / 420) ** 3))


def _rush(size: int, middle: float, seed: int) -> Audio:
    """The tyres of one vehicle, far enough away to have lost their highs."""

    def dull(frequencies: Audio, _seconds: Audio) -> Audio:
        octaves = np.log2(np.maximum(frequencies, 1) / middle)
        return np.asarray(1 / (1 + np.abs(octaves / 1.2) ** 3) + 0.0006)

    white = np.random.default_rng(seed).standard_normal(size)
    return synth.normalized(synth.shaded(white, dull))


SOUNDS = (
    Effect("traffic-dense", AMBIENCE, dense_traffic),
    Effect("car-pass", SCENERY, car, variants=4),
    Effect("bus-pass", SCENERY, bus),
    Effect("brakes", SCENERY, brakes, variants=2),
    Effect("horn", SCENERY, horn, variants=2, replaces="honkhonk-med.wav"),
)

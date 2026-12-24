"""What flies over the city: the helicopter far away, and jets like a long breath."""

from typing import NamedTuple

import numpy as np

from sounds import circles, distance, synth
from sounds.distance import Away
from sounds.families import AMBIENCE, SCENERY, Effect
from sounds.synth import RATE, Audio, Layer

FLYING = 20  # seconds
FLAPS = 211  # in the loop, so it never falls into step with its seconds
LATE = 0.06  # share of a turn by which a blade is early or late
FLAP = 0.085  # seconds
BLADES = 24  # different flaps that take turns by chance
WIND = 2.4  # seconds, the quickest in which the wind brings it nearer
CARRIED = 0.16  # how much
MOTOR = -9  # dB of the rush of its motor between the flaps
SKY = Away(highest=1400, echo=-9, seconds=0.5)


def rotor(seed: int) -> Audio:
    """Flap flap flap, over there: soft blades and a little motor behind them."""
    random = np.random.default_rng(seed)
    found = np.zeros((FLYING * RATE, 2))
    flaps = [_flap(seed + number) for number in range(BLADES)]
    chances = random.uniform(-LATE, LATE, FLAPS)
    for start in (np.arange(FLAPS) + chances) * FLYING / FLAPS:
        flap = flaps[random.integers(BLADES)] * random.uniform(0.75, 1)
        circles.put(found, flap, start, 0.25 * np.sin(2 * np.pi * start / FLYING))
    motor = circles.wide(FLYING, seed + 30, circles.bell(310, 0.6))
    found += motor * np.sqrt((found**2).mean()) * 10 ** (MOTOR / 20)
    carried = np.exp(CARRIED * circles.wander(FLYING, seed + 40, WIND))
    return distance.around(found * carried[:, None], SKY)


def _flap(seed: int) -> Audio:
    """One blade pushes the air: a soft knock with a puff in it."""
    at = synth.times(FLAP)
    course = np.minimum(at / 0.016, 1) * np.exp(-at / 0.024)
    course *= np.minimum(1, (FLAP - at) / 0.01)
    pitch = np.random.default_rng(seed).uniform(185, 235)
    knock = synth.tone(np.asarray(pitch * (1 + 0.8 * np.exp(-at / 0.012))))
    puff = synth.noise(FLAP, seed, 180, 900)
    return np.asarray((0.8 * knock + puff) * course)


class Flight(NamedTuple):
    """How a jet passes: its level, its colour and the song of its turbine."""

    level: tuple[tuple[float, float], ...]  # seconds and share
    highest: tuple[tuple[float, float], ...]  # seconds and Hz of the roar
    turbine: tuple[tuple[float, float], ...]  # seconds and Hz
    singing: float  # dB of the turbine beside the roar
    ground: tuple[tuple[float, float], ...]  # seconds, and how late the ground answers
    chirps: tuple[float, ...] = ()  # seconds at which a tyre touches the runway


TAKE_OFF = Flight(
    ((0, 0), (0.8, 0.25), (1.9, 0.85), (2.5, 1), (3.4, 0.6), (5.2, 0)),
    ((0, 420), (2.2, 1500), (3.2, 800), (5.2, 260)),
    ((0, 620), (1.8, 990), (2.6, 940), (3.6, 760), (5.2, 700)),
    -15,
    ((0, 0.0004), (2, 0.0006), (5.2, 0.0034)),
)
LANDING = Flight(
    ((0, 0), (1.2, 0.35), (2.2, 1), (2.9, 0.75), (3.8, 0.35), (5.1, 0)),
    ((0, 300), (2.2, 1200), (3.4, 600), (5.1, 260)),
    ((0, 860), (2, 820), (2.8, 640), (5.1, 330)),
    -13,
    ((0, 0.003), (2.3, 0.0005), (5.1, 0.0004)),
    (2.45, 2.58),
)
OVER_THERE = Away(highest=1700, echo=-12, seconds=0.5)
ANSWER = 0.55  # share of the roar that the ground throws back
CHIRP = -9  # dB
FADING = 1.7  # power with which the turbine goes sooner than the roar


def take_off(seed: int) -> Audio:
    """A small jet runs, lifts off and climbs away into the haze."""
    return _flown(TAKE_OFF, seed)


def landing(seed: int) -> Audio:
    """A small jet glides in, its tyres chirp, and its turbine sings itself to sleep."""
    return _flown(LANDING, seed)


def _flown(flight: Flight, seed: int) -> Audio:
    seconds = flight.level[-1][0]

    def roar(frequencies: Audio, moments: Audio) -> Audio:
        highest = np.interp(moments, *np.transpose(flight.highest))
        late = np.interp(moments, *np.transpose(flight.ground))
        low = 1 / (1 + (90 / np.maximum(frequencies, 1)) ** 3)
        # the ground answers a little later, which makes the colour glide
        comb = 1 + ANSWER * np.cos(2 * np.pi * frequencies * late)
        return np.asarray(low * comb / (1 + (frequencies / highest) ** 2.5))

    air = synth.normalized(synth.shaded(synth.colored(seconds, seed, -3), roar))
    pitch = synth.envelope(seconds, *flight.turbine)
    # a turbine is no flute: its note is a little rough
    rough = 1 + 0.35 * synth.noise(seconds, seed + 1, 20, 90)
    song = (synth.tone(pitch) + 0.3 * synth.tone(2.02 * pitch)) * rough
    course = synth.envelope(seconds, *flight.level) ** 1.3
    chirps = [
        Layer(_chirp(seed + number), start, CHIRP)
        for number, start in enumerate(flight.chirps)
    ]
    whole = synth.layered(
        Layer(np.asarray(air * course)),
        Layer(np.asarray(song * course**FADING), level=flight.singing),
        *chirps,
    )
    return distance.far(whole, OVER_THERE)


def _chirp(seed: int) -> Audio:
    """A tyre that has to turn at once: iek, very small."""
    seconds = 0.09
    at = synth.times(seconds)
    rubber = synth.tone(np.asarray(1250 - 2600 * at), "saw")
    return np.asarray(
        (rubber + 0.5 * synth.noise(seconds, seed, 600, 3000)) * np.hanning(len(at))
    )


SOUNDS = (
    Effect("rotor", AMBIENCE, rotor, muffled=True),
    Effect("jet-takeoff", SCENERY, take_off, muffled=True),
    Effect("jet-landing", SCENERY, landing, muffled=True),
)

"""The whole city from afar: one hum of traffic and life, and the wind above it."""

import numpy as np

from sounds import circles, synth, voices
from sounds.circles import Band
from sounds.families import AMBIENCE, Effect
from sounds.synth import RATE, Audio

HUM = 36  # seconds
# the motorway behind the hill: wheels and engines first, of the tyres only a rest
MOTORWAY = (Band(120, 1, -7, 0.6), Band(270, 0.9, 0, 0.9), Band(620, 0.8, -9, 1.8))
QUICKEST = 2.2  # seconds in which the traffic gets denser or thinner
LORRIES = 26  # that go by in the hum, always several at once
LORRY = (8, 14)  # seconds that one of them is heard
LORRY_LEVEL = -9  # dB beside the motorway
MOTORS = (31.0, 37.0, 43.0, 52.0, 59.0)  # strokes per second
# what people do all day, too far away to be told apart: it flickers like speech
LIFE = Band(560, 0.55, -17, 3.5)
SYLLABLE = 0.22  # seconds

WIND = 34  # seconds
GUST = 3.2  # seconds, the quickest
# a gust lifts the highs far more than the lows, which is what makes it wind
GUSTS = (
    Band(170, 0.9, -5, 1.5),
    Band(420, 0.8, 0, 2.6),
    Band(950, 0.7, -10, 4),
    Band(2300, 0.8, -21, 4.5),
    Band(5200, 1.2, -27, 5),
    Band(12_500, 0.6, -44, 5),
)
CALM = 1.4  # of the course, above which a gust gets no stronger


def hum(seed: int) -> Audio:
    """A motorway far away with the life of a city in it, one soft carpet."""
    traffic = circles.wander(HUM, seed, QUICKEST)
    found = circles.moving(HUM, seed + 1, MOTORWAY, traffic)
    lorries = _lorries(seed + 100)
    found += lorries * 10 ** (LORRY_LEVEL / 20) / np.sqrt((lorries**2).mean())
    talk = circles.wander(HUM, seed + 2, SYLLABLE)
    found += circles.moving(HUM, seed + 3, (LIFE,), talk)
    return synth.normalized(found)


def _lorries(seed: int) -> Audio:
    """Heavy engines, of which only the lowest overtones arrive."""
    random = np.random.default_rng(seed)
    found = np.zeros((HUM * RATE, 2))
    motors = [
        synth.normalized(
            synth.shaded(
                voices.engine(np.full(LORRY[1] * RATE, firing), seed + number),
                _behind_the_hill,
            )
        )
        for number, firing in enumerate(MOTORS)
    ]
    for number, chance in enumerate(random.uniform(-0.4, 0.4, LORRIES)):
        size = round(random.uniform(*LORRY) * RATE)
        swell = np.hanning(size) * random.uniform(0.6, 1)
        start = (number + chance) * HUM / LORRIES
        side = random.uniform(-0.6, 0.6)
        circles.put(found, motors[number % len(motors)][:size] * swell, start, side)
    return found


def _behind_the_hill(frequencies: Audio, _seconds: Audio) -> Audio:
    return np.asarray(1 / (1 + (frequencies / 330) ** 3))


def wind(seed: int) -> Audio:
    """The wind high above the land, in slow gusts, without a whistle."""
    course = np.minimum(circles.wander(WIND, seed, GUST), CALM)
    return synth.normalized(circles.moving(WIND, seed + 1, GUSTS, course))


SOUNDS = (
    Effect("city-hum", AMBIENCE, hum, muffled=True),
    Effect("wind-high", AMBIENCE, wind),
)

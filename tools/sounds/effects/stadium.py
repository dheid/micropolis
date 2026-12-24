"""The stadium beyond the houses: a full stand, a goal and a near miss."""

from typing import NamedTuple

import numpy as np

from sounds import babble, circles, distance, synth
from sounds.babble import Talk
from sounds.circles import Band
from sounds.distance import Away
from sounds.families import AMBIENCE, SCENERY, Effect
from sounds.synth import RATE, Audio, Layer
from sounds.voices import VOWELS

MATCH = 22  # seconds
# they call out instead of talking: long open syllables, a little higher
FANS = Talk(34, (190, 400), (1, 4), (0.3, 0.9), 0.35, "aoe", 90)
THRILL = 3.4  # seconds, the quickest in which the match gets more exciting
EXCITED = 0.1  # how much louder it is then
SEA = (
    Band(420, 0.9, 0, 0.8),
    Band(900, 0.6, -9, 1.4),
)  # the voices nobody can tell apart
SEA_LEVEL = -4  # dB beside the voices
BOWL = Away(highest=1700, echo=-4, seconds=1.1)


def stand(seed: int) -> Audio:
    """Thousands of small people in a bowl, more excited now and then."""
    calls = babble.around(MATCH, FANS, seed)
    course = circles.wander(MATCH, seed + 1, THRILL)
    sea = circles.moving(MATCH, seed + 2, SEA, course)
    level = np.sqrt((calls**2).mean() / (sea**2).mean()) * 10 ** (SEA_LEVEL / 20)
    whole = (calls + level * sea) * np.exp(EXCITED * course)[:, None]
    return distance.around(whole, BOWL)


class Cheer(NamedTuple):
    """What a whole stand calls."""

    level: tuple[tuple[float, float], ...]  # seconds and share
    pitch: tuple[tuple[float, float], ...]  # seconds, and share of each voice
    vowels: tuple[tuple[float, str], ...]  # seconds
    clapping: tuple[tuple[float, float], ...]  # seconds and share


GOAL = Cheer(
    ((0, 0), (0.35, 0.8), (0.9, 1), (1.7, 0.8), (3.6, 0)),
    ((0, 0.8), (0.4, 1.15), (1.4, 1.2), (3.6, 0.95)),
    ((0, "e"), (0.4, "a"), (3.6, "a")),
    ((0, 0), (0.8, 0.2), (1.6, 1), (3.6, 0)),
)
MISSED = Cheer(
    ((0, 0), (0.45, 0.9), (0.8, 1), (1.5, 0.6), (2.7, 0)),
    ((0, 0.95), (0.5, 1.15), (1.1, 1.02), (2.7, 0.68)),
    ((0, "o"), (0.9, "o"), (2.7, "u")),
    ((0, 0), (1.6, 0), (2, 0.35), (2.7, 0)),
)
VOICES = 48
LATE = 0.35  # seconds until the last one has seen it
HANDS = synth.Grain(per_second=260, low=500, high=2600, length=0.006)
CLAPPING = -7  # dB
HOARSE = 0.35  # level of the air beside the voices
BEYOND = Away(highest=2200, echo=-7, seconds=1.1)


def cheer(seed: int) -> Audio:
    """The stand cheers for a goal, or sighs, because it was so close."""
    found = (GOAL, MISSED)[(seed - 1) % 2]
    seconds = found.level[-1][0]
    at = synth.times(seconds)
    random = np.random.default_rng(seed)
    pitch = synth.envelope(seconds, *found.pitch)
    voices = np.zeros(len(at))
    for base, late in zip(
        np.geomspace(185, 430, VOICES), random.uniform(0, LATE, VOICES), strict=True
    ):
        sways = 1 + 0.025 * np.sin(2 * np.pi * random.uniform(3, 6.5) * at + base)
        turns = np.cumsum(np.interp(at - late, at, pitch) * base * sways) / RATE
        voices += (2 * (turns % 1) - 1) * np.clip((at - late) / 0.12, 0, 1)
    voices /= np.sqrt((voices**2).mean())
    voices += HOARSE * random.standard_normal(len(at))
    moments = [second for second, _ in found.vowels]
    formants = np.array([VOWELS[vowel] for _, vowel in found.vowels], np.float64)

    def mouths(frequencies: Audio, now: Audio) -> Audio:
        gain = np.full(np.broadcast_shapes(frequencies.shape, now.shape), 0.04)
        for number, level in enumerate((1, 0.6, 0.2)):
            middle = np.interp(now, moments, formants[:, number])
            gain += level / (1 + ((frequencies - middle) / (170 + 60 * number)) ** 2)
        return gain

    called = synth.normalized(synth.shaded(voices, mouths))
    called *= synth.envelope(seconds, *found.level)
    hands = synth.normalized(synth.grains(seconds, seed + 5, HANDS))
    hands *= synth.envelope(seconds, *found.clapping)
    whole = synth.layered(Layer(called), Layer(hands, level=CLAPPING))
    return distance.far(whole, BEYOND)


SOUNDS = (
    Effect("stadium-crowd", AMBIENCE, stand, muffled=True),
    Effect("stadium-cheer", SCENERY, cheer, variants=2, muffled=True),
)

"""Many people who talk at once: syllables with a melody, and never a word.

Every voice speaks phrases of its own through a small mouth that opens and closes. One
alone chatters like a toy; a dozen of them are a street, and three dozen a stand.
"""

from typing import NamedTuple

import numpy as np

from sounds import circles, synth
from sounds.synth import RATE, Audio
from sounds.voices import VOWELS

SMALL_HEAD = 1.12  # times that its resonances lie higher
WIDTHS = (110, 160, 260)  # Hz of the resonances
LEVELS = (1, 0.7, 0.25)  # of them
BREATH = 0.12  # level of the air beside a voice
FALLING = 0.3  # octaves that a phrase falls until its end
SWAY = 0.055  # octaves up and down
QUAVER = (2.5, 6)  # times per second
LAST = 1.5  # times that the last syllable is longer
UNEVEN = 0.45  # by which one syllable is weaker than another
CLEAR = 0.45  # power of the pitch with which a voice gets clearer
SIBILANT = (0.055, 3000, 15_000, -5)  # seconds, Hz from and to, and dB of an s
SPOKEN = 0.3  # share of the syllables that begin with one


class Talk(NamedTuple):
    """How people talk."""

    voices: float  # that are heard at once
    pitch: tuple[float, float]  # Hz, from the deepest to the highest voice
    syllables: tuple[int, int]  # in a phrase
    syllable: tuple[float, float]  # seconds
    melody: float  # octaves that an accent rises
    vowels: str
    different: int  # phrases; nobody hears in a crowd that one is said twice


STREET = Talk(15, (165, 340), (3, 11), (0.11, 0.24), 0.45, "aeiou", 110)


def phrase(talk: Talk, random: np.random.Generator) -> Audio:
    """What one of them says before taking a breath, with a peak of 1."""
    count = int(random.integers(*talk.syllables, endpoint=True))
    lengths = random.uniform(*talk.syllable, count)
    lengths[-1] *= LAST
    starts = np.cumsum(lengths) - lengths
    seconds = float(lengths.sum())
    at = synth.times(seconds)
    middles = starts + 0.45 * lengths
    accents = random.uniform(0, talk.melody, count) - FALLING * middles / seconds

    base = random.uniform(*np.log2(talk.pitch))
    octaves = base + np.interp(at, middles, accents)
    # nobody holds a note, least of all a long one
    octaves += SWAY * np.sin(2 * np.pi * random.uniform(*QUAVER) * at)
    turns = np.cumsum(2**octaves) / RATE
    source = 2 * (turns % 1) - 1 + BREATH * random.standard_normal(len(at))
    said = [VOWELS[each] for each in random.choice(list(talk.vowels), count)]
    formants = SMALL_HEAD * np.array(said, np.float64)

    def mouth(frequencies: Audio, moments: Audio) -> Audio:
        found = np.zeros(np.broadcast_shapes(frequencies.shape, moments.shape))
        for number, level in enumerate(LEVELS):
            middle = np.interp(moments, middles, formants[:, number])
            found += level / (1 + ((frequencies - middle) / WIDTHS[number]) ** 2)

        return found * (np.maximum(frequencies, 100) / 500) ** CLEAR

    which = np.searchsorted(starts, at, "right") - 1
    way = np.clip((at - starts[which]) / lengths[which], 0, 1)
    strengths = 1 - random.uniform(0, UNEVEN, count)
    lips = np.sin(np.pi * way) ** 0.7 * strengths[which]
    found = synth.normalized(synth.shaded(source, mouth) * lips)
    length, low, high, level = SIBILANT
    size = round(length * RATE)
    for start in starts[1:][random.uniform(size=count - 1) < SPOKEN]:
        place = round(start * RATE) - size // 2
        hiss = synth.noise(length, int(random.integers(99)), low, high)
        found[place : place + size] += 10 ** (level / 20) * hiss * np.hanning(size)
    return found


def around(seconds: float, talk: Talk, seed: int) -> Audio:
    """A loop of people who talk all around, each of them now and then."""
    random = np.random.default_rng(seed)
    found = np.zeros((round(seconds * RATE), 2))
    usual = np.mean(talk.syllables) * np.mean(talk.syllable)
    count = max(1, round(talk.voices * seconds / usual))
    said = [phrase(talk, random) for _ in range(min(count, talk.different))]
    # evenly around the circle with some chance, so that neither gaps nor crowds return
    starts = (np.arange(count) + random.uniform(-1, 1, count)) * seconds / count
    for number, start in enumerate(starts):
        one = random.uniform(0.6, 1) * said[number % len(said)]
        circles.put(found, one, start, random.uniform(-0.8, 0.8))
    return found

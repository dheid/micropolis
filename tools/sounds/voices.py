"""Engines and the voices of a crowd: noise and pulses through resonances."""

from typing import NamedTuple

import numpy as np
import scipy.signal

from sounds.bodies import rung
from sounds.synth import RATE, Audio, fall, noise, swept, times, tone

# Hz, the first three formants of the vowels
VOWELS = {
    "a": (750, 1200, 2600),
    "e": (450, 2000, 2700),
    "i": (300, 2300, 3000),
    "o": (500, 900, 2500),
    "u": (330, 800, 2300),
}
FORMANT_Q = 9
BREATH = 0.08  # share of noise in a voice


class Engine(NamedTuple):
    """What tells one engine from another."""

    cylinders: tuple[float, ...]  # how hard each one fires, in their order
    pipe: float  # Hz, the lowest resonance of the exhaust
    burst: float  # seconds until the pressure of a combustion has fallen to a third
    knock: float  # level of the hard combustion of a diesel
    gears: float  # teeth that meet with every combustion, whose whine is heard
    whine: float  # their level


PETROL = Engine((1, 0.86, 0.95, 0.8), 150, 0.0013, 0.04, 9, 0.02)
DIESEL = Engine((1, 0.72, 0.88), 95, 0.0022, 0.5, 11, 0.03)
UNEVEN = 0.08  # share by which a combustion is weaker or later than the one before
BLOCK = ((900, 260), (1650, 420), (2700, 600), (4100, 900))  # Hz and fall per second
PIPE = ((1, 1), (3, 0.55), (5, 0.3), (7, 0.18), (11, 0.08))  # overtones and levels
DAMPING = 0.9  # of the pipe, as a share of its pitch per second


def engine(firing: Audio, seed: int, kind: Engine = PETROL) -> Audio:
    """An engine that fires as often per second as the curve says, with a peak of 1.

    Its cylinders are not alike, which makes the slow beat below the tone; each
    combustion pushes the exhaust pipe and, in a diesel, knocks on the block.
    """
    random = np.random.default_rng(seed)
    turns = np.cumsum(firing) / RATE
    strikes = np.flatnonzero(np.diff(np.floor(turns), prepend=-1) > 0)
    late = random.uniform(0, UNEVEN / 2, len(strikes)) * RATE / firing[strikes]
    strikes = np.minimum(strikes + late.astype(int), len(firing) - 1)
    strengths = np.resize(np.array(kind.cylinders), len(strikes))
    pulses = np.zeros(len(firing))
    pulses[strikes] = strengths * random.uniform(1 - UNEVEN, 1, len(strikes))
    push = times(kind.burst * 8)
    push = push * np.exp(-push / kind.burst)
    # what an opening as small as an exhaust sends out is the change of the pressure
    pressure = _through(_through(pulses, push), _pipe(kind.pipe))
    exhaust = np.diff(pressure, prepend=0)
    knock = _through(pulses, _knock(seed + 1))
    whine = tone(firing * kind.gears) + 0.4 * tone(firing * kind.gears * 2)
    parts = ((exhaust, 1), (knock, kind.knock), (whine, kind.whine))
    found = sum(level * part / np.abs(part).max() for part, level in parts)
    return np.asarray(found / np.abs(found).max())


def _through(audio: Audio, response: Audio) -> Audio:
    return np.asarray(scipy.signal.fftconvolve(audio, response)[: len(audio)])


def _pipe(hertz: float) -> Audio:
    """What an exhaust answers to one push."""
    overtones, levels = np.array(PIPE).T
    rates = DAMPING * hertz * np.sqrt(overtones)
    return rung(hertz * overtones, rates, levels, round(RATE * 8 / rates[0]))


def _knock(seed: int) -> Audio:
    """The block of a diesel, on which the combustion hammers."""
    frequencies, rates = np.array(BLOCK, np.float64).T
    size = round(RATE * 8 / rates[0])
    found = rung(frequencies, rates, 1 / np.arange(1, len(BLOCK) + 1), size)
    rattle = noise(size / RATE, seed, 600, 7000) * fall(size, 0.0015)
    return np.asarray(found + 0.8 * rattle)


def voice(pitch: Audio, vowel: str, seed: int) -> Audio:
    """One voice that sings or shouts a vowel, with a peak of 1."""
    source = tone(pitch, "saw") + BREATH * noise(len(pitch) / RATE, seed, 200, 8000)
    found = sum(
        swept(source, formant, FORMANT_Q, "band") / number
        for number, formant in enumerate(VOWELS[vowel], 1)
    )
    return np.asarray(found / np.abs(found).max())


def crowd(seconds: float, seed: int, voices: int, vowel: str) -> Audio:
    """Voices with pitches, vibratos and beginnings of their own, with a peak of 1."""
    size = round(seconds * RATE)
    random = np.random.default_rng(seed)
    at = np.arange(size) / RATE
    found = np.zeros(size)
    for number in range(voices):
        base = random.uniform(130, 420)
        wobble = 0.03 * np.sin(2 * np.pi * random.uniform(4, 7) * at + number)
        one = voice(base * (1 + wobble), vowel, seed + number)
        start = random.uniform(0, seconds / 5)
        found += one * np.clip((at - start) / 0.08, 0, 1)
    return np.asarray(found / np.abs(found).max())

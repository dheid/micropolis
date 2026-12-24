"""Engines and the voices of a crowd: noise and pulses through resonances."""

import numpy as np

from sounds.synth import RATE, Audio, fall, noise, swept, tone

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
EXHAUST = ((110, 2.5), (380, 2), (1400, 1.2))  # Hz and Q of the resonances of an engine
FIRE = 0.004  # seconds until a combustion has fallen to a third


def engine(firing: Audio, seed: int) -> Audio:
    """An engine that fires as often per second as the curve says, with a peak of 1."""
    turns = np.cumsum(firing) / RATE
    strikes = np.flatnonzero(np.diff(np.floor(turns), prepend=-1) > 0)
    random = np.random.default_rng(seed)
    pulses = np.zeros(len(firing))
    pulses[strikes] = random.uniform(0.8, 1, len(strikes))
    burst = fall(round(FIRE * 6 * RATE), FIRE)
    burst *= noise(FIRE * 6, seed + 1, 40, 6000) + 0.5
    pulses = np.convolve(pulses, burst)[: len(firing)]
    found = sum(swept(pulses, hertz, q, "band") for hertz, q in EXHAUST)
    return np.asarray(found / np.abs(found).max())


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

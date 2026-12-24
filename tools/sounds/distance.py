"""What the way to the ear does to a sound: the highs go, and the land answers.

Close sounds need none of it; those that pass are in motion.py.
"""

from typing import NamedTuple

import numpy as np
import scipy.signal

import filters
from sounds.circles import SHARED
from sounds.synth import RATE, Audio, fall, noise

FIRST = 0.035  # seconds until the first answer comes back
EVEN = 1  # times its usual level, that the echo of a loop has at most at a pitch
SLOPE = 1.6  # power of the frequency with which the highs go


class Away(NamedTuple):
    """How far away something is."""

    highest: float  # Hz, from which on the highs are gone
    echo: float  # dB of what comes back, beside the sound itself
    seconds: float  # until that has died away by 60 dB
    seed: int = 1494


def far(audio: Audio, away: Away) -> Audio:
    """The sound from afar, in mono, longer by its echo, with a peak of 1."""
    size = round(away.seconds * RATE)
    answer = noise(away.seconds, away.seed, 150, away.highest)
    answer *= fall(size, away.seconds / np.log(1000))
    answer *= 10 ** (away.echo / 20) / np.sqrt((answer**2).sum())
    response = np.zeros(round(FIRST * RATE) + size)
    response[0] = 1
    response[-size:] += answer
    heard = scipy.signal.fftconvolve(audio, response)
    found = filters.shaped(
        heard, lambda hertz: 1 / (1 + (hertz / away.highest) ** SLOPE), RATE
    )
    return np.asarray(found / np.abs(found).max())


def around(circle: Audio, away: Away) -> Audio:
    """A stereo loop from afar, whose echo goes on behind the seam."""
    size = round(away.seconds * RATE)
    middle, *own = (
        noise(away.seconds, away.seed + number, 150, away.highest)
        * fall(size, away.seconds / np.log(1000))
        for number in range(3)
    )
    answers = np.zeros((round(FIRST * RATE) + size, 2))
    for ear, houses in enumerate(own):
        # each ear hears the houses on its own side a little more
        answer = np.sqrt(SHARED) * middle + np.sqrt(1 - SHARED) * houses
        answer *= 10 ** (away.echo / 20) / np.sqrt((answer**2).sum())
        answers[-size:, ear] += answer
    hertz = np.fft.rfftfreq(len(circle), 1 / RATE)[:, None]
    echo = np.fft.rfft(answers, len(circle), axis=0)
    # a loop would sing on the few notes that the houses throw back best
    echo /= np.maximum(1, np.abs(echo) / EVEN / 10 ** (away.echo / 20))
    heard = np.fft.rfft(circle, axis=0) * (1 + echo)
    heard /= 1 + (hertz / away.highest) ** SLOPE
    found = np.fft.irfft(heard, len(circle), axis=0)
    return np.asarray(found / np.abs(found).max())

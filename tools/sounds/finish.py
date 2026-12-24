"""What finishes a sound: the common room, the effects and the lower sample rate.

Only the built-in effects of pedalboard, never an external plugin, because nobody else
could make the sound again.
"""

from typing import NamedTuple

import numpy as np
import pedalboard
import scipy.signal

from sounds.synth import RATE, Audio, fall, noise

FILE_RATE = 48_000
STOPBAND = 100  # dB, how much of what folds back is taken away
PASS = 20_000  # Hz, up to here nothing is taken away
# the filter of the halving: from PASS to the half of the files' rate
TAPS, BETA = scipy.signal.kaiserord(STOPBAND, (FILE_RATE / 2 - PASS) / (RATE / 2))
LOWPASS = scipy.signal.firwin(
    TAPS | 1, (PASS + FILE_RATE / 2) / 2, window=("kaiser", BETA), fs=RATE
)


class Room(NamedTuple):
    """The small room that all sounds share."""

    seconds: float  # until it has died away by 60 dB
    delay: float  # seconds before its first echo
    low: float  # Hz, of what it throws back
    high: float  # Hz
    seed: int


ROOM = Room(seconds=0.3, delay=0.006, low=250, high=9000, seed=1993)


def room_response() -> Audio:
    """What the room answers to a single click, one column for each ear."""
    size = round(ROOM.seconds * RATE)
    shape = fall(size, ROOM.seconds / np.log(1000))
    ears = [
        noise(ROOM.seconds, ROOM.seed + ear, ROOM.low, ROOM.high) * shape
        for ear in (0, 1)
    ]
    silence = np.zeros((round(ROOM.delay * RATE), 2))
    return np.concatenate([silence, np.stack(ears, axis=1)])


def in_room(audio: Audio, amount: float) -> Audio:
    """The sound with so much of the room, longer by its ringing; 0 to 1."""
    response = room_response()
    dry = audio if audio.ndim > 1 else audio[:, None]
    dry = np.concatenate([dry, np.zeros((len(response), dry.shape[1]))])
    answer = response[:, : dry.shape[1]].T.astype(np.float32)
    convolution = pedalboard.Convolution(answer, 1.0, sample_rate=RATE)
    found = dry + amount * finished(dry, convolution)
    return found if audio.ndim > 1 else np.asarray(found[:, 0])


def finished(audio: Audio, *plugins: pedalboard.Plugin) -> Audio:
    """The sound through effects of pedalboard, in the shape it came."""
    found = np.atleast_2d(np.asarray(audio, np.float32).T)
    for plugin in plugins:
        found = plugin.process(found, RATE, reset=True)
    return np.asarray(found[0] if audio.ndim == 1 else found.T, np.float64)


def to_file_rate(audio: Audio) -> Audio:
    """The sound at the sample rate of the files."""
    return np.asarray(scipy.signal.resample_poly(audio, 1, 2, axis=0, window=LOWPASS))

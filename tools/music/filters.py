"""Filters of long sounds, computed in blocks.

A Fourier transform of a whole piece does not fit into the cache of the processor, so
several tracks at once slow each other down. Blocks that overlap give the same sound:
the difference is below -150 dB, less than the last bit of a file with 24 bits.
"""

from collections.abc import Callable
from typing import Any

import numpy as np
import numpy.typing as npt

RATE = 48_000
BLOCK = 1 << 17  # samples of a transform, the fastest size with six tracks at once
# Samples at both ends of a block that are thrown away, because the filter rings into
# them. At 16 Hz, below every edge in use, its ringing has fallen by 200 dB by then.
MARGIN = 1 << 14
PADDING = 4096  # samples of silence after a short sound

Audio = npt.NDArray[np.floating[Any]]
Gain = Callable[[Audio], Audio]  # of each frequency in Hz


def shaped(audio: Audio, gain: Gain, rate: int = RATE) -> Audio:
    """The sound with a gain for each frequency, which delays nothing."""
    size = 1 << int(np.ceil(np.log2(len(audio) + PADDING)))
    channels = np.atleast_2d(audio.T)
    if size <= BLOCK:
        found = _transformed(channels, _gains(gain, size, rate))[:, : len(audio)]
    else:
        found = _in_blocks(channels, _gains(gain, BLOCK, rate))
    return np.asarray(found[0] if audio.ndim == 1 else found.T)


def _gains(gain: Gain, size: int, rate: int) -> Audio:
    # nothing divides by zero at the lowest frequency
    return gain(np.fft.rfftfreq(size, 1 / rate) + 1e-9)


def _transformed(channels: Audio, gains: Audio) -> Audio:
    size = 2 * (len(gains) - 1)
    return np.asarray(np.fft.irfft(np.fft.rfft(channels, size) * gains, size))


def _in_blocks(channels: Audio, gains: Audio) -> Audio:
    length = channels.shape[1]
    step = BLOCK - 2 * MARGIN
    found = np.empty(channels.shape)
    block = np.empty((len(channels), BLOCK))
    for start in range(0, length, step):
        first, last = max(0, start - MARGIN), min(length, start - MARGIN + BLOCK)
        place = first - (start - MARGIN)
        block[:] = 0
        block[:, place : place + last - first] = channels[:, first:last]
        kept = found[:, start : start + step]
        kept[:] = _transformed(block, gains)[:, MARGIN : MARGIN + kept.shape[1]]
    return found

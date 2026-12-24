"""The loops that go sample by sample, compiled by numba.

Neither fastmath nor parallel is on, because they may change the samples between
computers. Random numbers come from outside, from a seeded generator of numpy.
"""

import numba
import numpy as np
import numpy.typing as npt

Samples = npt.NDArray[np.float64]
LOW, BAND, HIGH = 0, 1, 2  # outputs of the state variable filter


@numba.njit(cache=False)
def resonate(turns: Samples, radii: Samples, gains: Samples, size: int) -> Samples:
    """A sum of sines that die away, one for each partial.

    turns: radians per sample; radii: what remains of the amplitude after a sample.
    """
    found = np.zeros(size)
    for partial in range(len(turns)):
        twice = 2 * radii[partial] * np.cos(turns[partial])
        square = radii[partial] * radii[partial]
        before = 0.0
        now = gains[partial] * radii[partial] * np.sin(turns[partial])
        for at in range(1, size):
            found[at] += now
            before, now = now, twice * now - square * before
    return found


@numba.njit(cache=False)
def state_variable(
    audio: Samples, warped: Samples, damping: float, mode: int
) -> Samples:
    """A filter of 12 dB per octave whose cutoff may move from sample to sample.

    warped: tan(pi * cutoff / rate); damping: 1 / Q. After A. Simper, "Solving the
    continuous SVF equations using trapezoidal integration".
    """
    found = np.zeros(len(audio))
    first, second = 0.0, 0.0
    for at in range(len(audio)):
        g = warped[at]
        a = 1 / (1 + g * (g + damping))
        difference = audio[at] - second
        band = a * first + g * a * difference
        low = second + g * band
        first, second = 2 * band - first, 2 * low - second
        if mode == LOW:
            found[at] = low
        elif mode == BAND:
            found[at] = damping * band
        else:
            found[at] = audio[at] - damping * band - low
    return found


@numba.njit(cache=False)
def string(excitation: Samples, delay: float, damping: float, size: int) -> Samples:
    """A plucked string after Karplus and Strong, with a delay between two samples."""
    found = np.zeros(size)
    whole = int(delay)
    part = delay - whole
    previous = 0.0
    for at in range(size):
        value = excitation[at] if at < len(excitation) else 0.0
        if at > whole:
            delayed = (1 - part) * found[at - whole] + part * found[at - whole - 1]
            value += damping * 0.5 * (delayed + previous)
            previous = delayed
        found[at] = value
    return found

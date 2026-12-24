"""The building blocks of the sound effects, computed at 96 kHz.

Every random number comes from a seed, so a script always makes the same sound. Noise
and filters of a fixed edge are those of the music (tools/music/synth.py).
"""

from collections.abc import Callable
from typing import NamedTuple

import numpy as np
import scipy.signal

import filters
import synth as music
from sounds import kernels

# sounds are brought to the rate of the files only at the end (finish.to_file_rate),
# because saturation and bright waves would otherwise fold back into what is heard
RATE = 96_000
Audio = music.Audio

HIGHEST = 18_000  # Hz, the highest overtone of a wave
MODES = {"low": kernels.LOW, "band": kernels.BAND, "high": kernels.HIGH}
# the overtones of a wave: every how manyth, and the power of its number they fall with
SHAPES = {"saw": (1, 1), "square": (2, 1)}
OVERSAMPLING = 4  # of the saturation, so that no drive folds back into what is heard
SHARP = ("kaiser", 12.0)  # the window of the filters that change the rate for it
NEAR_NYQUIST = 0.45  # the highest cutoff of a moving filter, as a share of the rate
FRAME, HOP = 4096, 1024  # samples, of a sound whose colour moves
LOWEST = 20  # Hz, below which tilted noise is cut


# gain for the frequencies in a row at the seconds in a column
Shade = Callable[[Audio, Audio], Audio]


class Layer(NamedTuple):
    """A part of a sound: attack, body, tail or detail."""

    audio: Audio
    start: float = 0  # seconds
    level: float = 0  # dB
    side: float = 0  # -1 to 1, a layer with 0 stays mono


class Grain(NamedTuple):
    """Short bursts at random places: crackle, gravel or rain."""

    per_second: float
    low: float  # Hz
    high: float  # Hz
    length: float  # seconds until a burst has fallen to a third


def times(seconds: float) -> Audio:
    """The time of each sample."""
    return np.arange(round(seconds * RATE)) / RATE


def fall(size: int, seconds: float) -> Audio:
    """What dies away to a third in that time."""
    return np.asarray(np.exp(-np.arange(size) / RATE / seconds))


def envelope(seconds: float, *points: tuple[float, float]) -> Audio:
    """A line through (second, level) points."""
    at, levels = zip(*points, strict=True)
    return np.asarray(np.interp(times(seconds), at, levels))


def tone(hertz: Audio, shape: str = "sine") -> Audio:
    """A sine, saw or square wave with a pitch for each sample."""
    angle = 2 * np.pi * np.cumsum(hertz) / RATE
    if shape == "sine":
        return np.asarray(np.sin(angle))
    step, power = SHAPES[shape]
    found = np.zeros(len(hertz))
    for number in range(1, int(HIGHEST / hertz.min()) + 1, step):
        heard = number * hertz < HIGHEST
        found += heard * np.sin(number * angle) / number**power
    return np.asarray(found / np.abs(found).max())


def noise(seconds: float, seed: int, low: float, high: float) -> Audio:
    """White noise between two frequencies, with a peak of 1."""
    return music.noise(seconds, seed, low, high, RATE)


def colored(seconds: float, seed: int, tilt: float) -> Audio:
    """Noise whose spectrum rises by tilt dB per octave: 0 white, -3 pink, -6 brown."""
    raw = np.random.default_rng(seed).standard_normal(round(seconds * RATE))

    def gain(frequencies: Audio) -> Audio:
        octaves = np.log2(np.maximum(frequencies, LOWEST) / 1000)
        below = np.sqrt(1 + (LOWEST / frequencies) ** 4)
        return np.asarray(10 ** (tilt * octaves / 20) / below)

    found = filters.shaped(raw, gain, RATE)
    return np.asarray(found / np.abs(found).max())


def swept(audio: Audio, cutoff: Audio | float, q: float, mode: str) -> Audio:
    """The sound through a low, band or high pass whose cutoff may move."""
    moving = np.broadcast_to(np.asarray(cutoff, np.float64), len(audio))
    warped = np.tan(np.pi * np.minimum(moving, NEAR_NYQUIST * RATE) / RATE)
    mono = np.ascontiguousarray(audio, np.float64)
    return np.asarray(kernels.state_variable(mono, warped, 1 / q, MODES[mode]))


def shaded(audio: Audio, gain: Shade) -> Audio:
    """The sound with a gain for each frequency that changes with the time.

    gain gets the frequencies in a row and the seconds in a column. It moves slowly, as
    what turns or passes by; a stroke would be smeared over 40 ms. Much faster than the
    filters that go sample by sample.
    """
    window = np.sqrt(scipy.signal.windows.hann(FRAME, sym=False))
    starts = np.arange(0, len(audio) + FRAME, HOP)
    filled = np.pad(audio, (FRAME, FRAME + HOP))
    frames = filled[starts[:, None] + np.arange(FRAME)] * window
    middles = (starts[:, None] - FRAME / 2) / RATE
    gains = gain(np.fft.rfftfreq(FRAME, 1 / RATE)[None, :], middles)
    shaped = np.fft.irfft(np.fft.rfft(frames, axis=1) * gains, FRAME, axis=1) * window
    found = np.zeros(len(filled))
    for start, frame in zip(starts, shaped, strict=True):
        found[start : start + FRAME] += frame
    return found[FRAME:][: len(audio)] * 2 * HOP / FRAME


def saturate(audio: Audio, drive: float) -> Audio:
    """Soft clipping: the higher the drive, the harder; full scale stays full scale."""
    fine = scipy.signal.resample_poly(audio, OVERSAMPLING, 1, axis=0, window=SHARP)
    pressed = np.tanh(drive * fine) / np.tanh(drive)
    found = scipy.signal.resample_poly(pressed, 1, OVERSAMPLING, axis=0, window=SHARP)
    return np.asarray(found)


def layered(*layers: Layer) -> Audio:
    """The sound of its layers, stereo if one of them is."""
    stereo = any(layer.side or layer.audio.ndim > 1 for layer in layers)
    starts = [round(layer.start * RATE) for layer in layers]
    size = max(
        start + len(layer.audio) for start, layer in zip(starts, layers, strict=True)
    )
    found = np.zeros((size, 2) if stereo else size)
    for start, layer in zip(starts, layers, strict=True):
        audio = layer.audio * 10 ** (layer.level / 20)
        if stereo:
            audio = audio if audio.ndim > 1 else audio[:, None]
            audio = audio * music.sides(layer.side)
        found[start : start + len(audio)] += audio
    return found


def looped(audio: Audio, overlap: float) -> Audio:
    """A sound that can be repeated, shorter by the overlap.

    What follows the end is faded into the start with equal power, so that neither a
    jump nor a dip is heard at the seam.
    """
    size = round(overlap * RATE)
    found = audio[:-size].copy()
    way = np.linspace(0, np.pi / 2, size)
    rise, sink = np.sin(way), np.cos(way)
    if audio.ndim > 1:
        rise, sink = rise[:, None], sink[:, None]
    found[:size] = found[:size] * rise + audio[-size:] * sink
    return found


def grains(seconds: float, seed: int, grain: Grain) -> Audio:
    """Bursts of noise at random times and levels, as many per second as told."""
    random = np.random.default_rng(seed)
    size = round(seconds * RATE)
    burst = round(grain.length * 6 * RATE)
    found = np.zeros(size + burst)
    raw = noise(1, seed + 1, grain.low, grain.high)
    for start in random.integers(0, size, round(grain.per_second * seconds)):
        piece = random.integers(0, len(raw) - burst)
        found[start : start + burst] += (
            raw[piece : piece + burst]
            * fall(burst, grain.length)
            * random.uniform(0.3, 1)
        )
    return found[:size]


def normalized(audio: Audio) -> Audio:
    """The sound with a peak of 1."""
    return np.asarray(audio / np.abs(audio).max())

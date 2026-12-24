"""The sounds of the ambience by their names, and what their tests measure in them."""

import functools

import numpy as np

from sounds import registry
from sounds.synth import RATE, Audio

SAFE = (7, 9, 11, 2, 4)  # G A B D E, which fit every key of the music
MIDDLE_C = 261.6256  # Hz


@functools.cache
def made(name: str, seed: int = 1) -> Audio:
    """A sound of the game as its function returns it, in mono."""
    found = registry.unique(registry.scripts())[name].make(seed)
    return found if found.ndim == 1 else np.asarray(found.mean(axis=1))


def piece(audio: Audio, first: float, last: float) -> Audio:
    """The sound from one second to another."""
    return audio[round(first * RATE) : round(last * RATE)]


def level(audio: Audio) -> float:
    """The effective level."""
    return float(np.sqrt((audio**2).mean()))


def spectrum(audio: Audio) -> tuple[Audio, Audio]:
    """The frequencies in Hz and their power, four or more for each Hz."""
    size = max(len(audio), 4 * RATE)
    return np.fft.rfftfreq(size, 1 / RATE), np.abs(np.fft.rfft(audio, size)) ** 2


def share(audio: Audio, low: float, high: float = RATE) -> float:
    """The part of the energy between two frequencies."""
    hertz, power = spectrum(audio)
    return float(power[(hertz >= low) & (hertz < high)].sum() / power.sum())


def strongest(audio: Audio, low: float = 0, high: float = RATE) -> float:
    """The frequency with the most power between two others."""
    hertz, power = spectrum(audio * np.hanning(len(audio)))
    return float(hertz[np.where((hertz >= low) & (hertz < high), power, 0).argmax()])


def course(audio: Audio, seconds: float = 0.05) -> Audio:
    """The level of each moment."""
    size = round(seconds * RATE)
    frames = audio[: len(audio) // size * size].reshape(-1, size)
    return np.asarray(np.sqrt((frames**2).mean(axis=1)))


def off_key(hertz: float) -> float:
    """How many cents a pitch is away from the nearest safe note."""
    pitch = 12 * np.log2(hertz / MIDDLE_C)
    away = [abs((pitch - note + 6) % 12 - 6) for note in SAFE]
    return float(100 * min(away))


def strokes(audio: Audio, floor: float = 0.25) -> int:
    """How many times the level leaps up from one hundredth of a second to the next."""
    found = course(audio, 0.01)
    before = np.maximum.reduce([np.roll(found, 1), np.roll(found, 2)])
    leaps = (found > 1.6 * before) & (found > floor * found.max())
    leaps[0] = found[0] > floor * found.max()
    return int(np.count_nonzero(leaps[1:] & ~leaps[:-1]) + leaps[0])

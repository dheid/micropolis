"""Measures the answers of the buildings, each of which is made only once."""

import functools
import itertools

import numpy as np

from sounds import registry
from sounds.families import Effect
from sounds.synth import RATE, Audio

SCRIPTS = ("nature", "transport", "power", "town", "services")
VOICES = [effect for name in SCRIPTS for effect in registry.scripts()[f"voices_{name}"]]
JOKES = [
    effect
    for name in ("jokes", "jokes_machines")
    for effect in registry.scripts()[name]
]
TAKES = [
    (effect.name, variant)
    for effect in VOICES
    for variant in range(1, effect.variants + 1)
]
EVERY = {effect.name: effect for effect in (*VOICES, *JOKES)}
FRAME = RATE // 200  # samples, 5 ms
LEAP, QUIET = 4, -25  # dB, of a stroke, and below the loudest what is none
SHORTEST = 0.045  # seconds between two strokes
FLOOR = 30  # dB below the loudest, what counts when two are compared


@functools.cache
def take(name: str, variant: int = 1) -> Audio:
    """A variant of a sound, made once for all tests of a process."""
    effect: Effect = EVERY[name]
    return effect.make(variant)


def spectrum(audio: Audio) -> tuple[Audio, Audio]:
    """The frequencies and the power of each of them."""
    return np.fft.rfftfreq(len(audio), 1 / RATE), np.abs(np.fft.rfft(audio)) ** 2


def above(audio: Audio, hertz: float) -> float:
    """The share of the energy above a frequency."""
    frequencies, power = spectrum(audio)
    return float(power[frequencies > hertz].sum() / power.sum())


def strongest(audio: Audio) -> float:
    """Hz of the strongest tone."""
    frequencies, power = spectrum(np.pad(audio, (0, RATE)))
    return float(frequencies[np.argmax(power)])


def between(audio: Audio, first: float, last: float) -> Audio:
    """What is heard between two seconds."""
    return audio[round(first * RATE) : round(last * RATE)]


def level(audio: Audio, first: float, last: float) -> float:
    """The loudness between two seconds, in dB."""
    return float(10 * np.log10((between(audio, first, last) ** 2).mean() + 1e-12))


def begins_at_once(audio: Audio) -> bool:
    """Whether it is heard within 10 ms, 26 dB below its peak or louder."""
    size = np.abs(audio)
    return bool(size[: RATE // 100].max() > 0.05 * size.max())


def onsets(audio: Audio) -> list[float]:
    """The seconds at which something is struck, so that the level leaps."""
    window = np.ones(3 * FRAME) / (3 * FRAME)
    power = np.convolve(np.pad(audio**2, (len(window), 0)), window)[::FRAME]
    levels = 10 * np.log10(power / power.max() + 1e-4)
    leaps = levels[3:] - levels[:-3]
    found: list[float] = []
    for number in np.flatnonzero((leaps > LEAP) & (levels[3:] > QUIET)):
        second = float(number * FRAME / RATE)
        if not found or second - found[-1] > SHORTEST:
            found.append(second)
    return found


def apart(one: Audio, other: Audio) -> float:
    """By how many dB two sounds differ, in their colour and their course together."""
    size = max(len(one), len(other))
    first, second = (np.pad(sound, (0, size - len(sound))) for sound in (one, other))
    return _difference(_thirds(first), _thirds(second)) + _difference(
        _course(first), _course(second)
    )


def _thirds(audio: Audio) -> Audio:
    frequencies, power = spectrum(audio)
    edges = 60 * 2 ** (np.arange(26) / 3)
    return np.array(
        [
            power[(frequencies >= low) & (frequencies < high)].sum()
            for low, high in itertools.pairwise(edges)
        ]
    )


def _course(audio: Audio) -> Audio:
    frames = audio[: len(audio) // (2 * FRAME) * 2 * FRAME].reshape(-1, 2 * FRAME)
    return np.asarray((frames**2).sum(axis=1))


def _difference(one: Audio, other: Audio) -> float:
    levels = np.stack(
        [10 * np.log10(each / each.sum() + 1e-9) for each in (one, other)]
    )
    floor = levels.max() - FLOOR
    heard = (levels > floor).any(axis=0)
    first, second = np.maximum(levels, floor)
    return float(np.abs(first - second)[heard].mean())

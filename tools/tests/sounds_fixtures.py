"""Sounds and effects for the tests of the sound tools."""

import numpy as np

from sounds.families import BUILDING, Effect

RATE = 48_000


def good(seconds: float = 0.4) -> np.ndarray:
    """A sound that passes every check: a stroke with high notes that dies away."""
    at = np.arange(int(seconds * RATE)) / RATE
    wave = np.sin(2 * np.pi * 500 * at) + 0.1 * np.sin(2 * np.pi * 13_000 * at)
    wave *= 0.3 * np.exp(-at / 0.05) * np.minimum(1, at / 0.001)
    wave[-10:] = 0
    return np.column_stack([wave, wave]).astype(np.float32)


def stroke(seed: int) -> np.ndarray:
    """What the function of a sound returns, at 96 kHz."""
    at = np.arange(9600) / 96_000
    return np.sin(2 * np.pi * 300 * seed * at) * np.exp(-at / 0.02)


KNOCK = Effect("knock", BUILDING, stroke)

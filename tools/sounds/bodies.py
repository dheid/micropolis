"""Things that are struck or plucked.

A body rings in its modes, whose frequencies follow from its shape and whose decay
follows from its material: wood loses a part of its energy with every swing, so its high
modes are gone at once, while metal and glass keep theirs. What strikes it decides which
modes it wakes: the longer it stays in touch, the duller the stroke.
"""

from typing import NamedTuple

import numpy as np
import scipy.signal

from sounds import kernels
from sounds.synth import RATE, Audio, noise, times

SPREAD = 0.012  # how far a mode of another variant is off, as a share
KNOCK = 0.001  # seconds a plucked string is excited after its first turn
WEAKEST = 0.35  # of a mode, when the stroke hits near a point where it stands still
DARKER = 0.25  # power of its number with which a mode gets weaker
DAMPED = 0.012  # seconds in which a stroke ends that still rings
TOUCH = 0.004  # seconds of the noise with which beater and body meet


class Body(NamedTuple):
    """The modes of a body that is struck."""

    ratios: tuple[float, ...]  # of the frequencies to the first one
    loss: float  # share of the amplitude that a swing takes
    leak: float  # what it gives to the air and its hold, as a share per second
    split: float = 0  # by which the two forms of a mode differ, so that they beat


class Beater(NamedTuple):
    """What strikes a body."""

    contact: float  # seconds it stays in touch
    noise: float  # level of the noise of the touch, beside the ringing


BAR = (1, 2.757, 5.404, 8.933, 13.34, 18.64)  # a bar that lies free
PLATE = (1, 1.73, 2.33, 3.91, 4.11, 6.3, 6.71, 7.35, 10.07, 11.4)  # a free round plate
CUP = (1, 2.32, 4.25, 6.63, 9.38, 12.2)  # the rim of a glass
TONGUE = (1, 6.267, 17.55)  # a bar held at one end, as in a music box

WOOD = Body(BAR, loss=0.055, leak=6)
TIN = Body(PLATE, loss=0.011, leak=9, split=0.012)
STEEL = Body(BAR, loss=0.002, leak=2.5, split=0.0015)
GLASS = Body(CUP, loss=0.0045, leak=4, split=0.002)
TINE = Body(TONGUE, loss=0.003, leak=3.5)

HAMMER = Beater(0.00012, 0.35)
STICK = Beater(0.0003, 0.2)
FELT = Beater(0.002, 0.05)


def struck(
    body: Body, hertz: float, seconds: float, seed: int, beater: Beater = STICK
) -> Audio:
    """A stroke on a body, with a peak of 1; another seed, another place on it."""
    random = np.random.default_rng(seed)
    ratios = np.array(body.ratios)
    # the first mode is the pitch that was asked for
    off = 1 + SPREAD * random.uniform(-1, 1, len(ratios)) * (ratios > 1)
    gains = random.uniform(WEAKEST, 1, len(ratios)) / ratios**DARKER
    gains[0] = 1
    frequencies = hertz * ratios * off
    if body.split:
        frequencies = np.concatenate(
            [frequencies * (1 - body.split / 2), frequencies * (1 + body.split / 2)]
        )
        gains = np.concatenate([gains, 0.7 * gains])
    heard = frequencies < RATE / 4
    found = rung(
        frequencies[heard],
        body.leak + body.loss * frequencies[heard],
        gains[heard],
        round(seconds * RATE),
    )
    found = scipy.signal.fftconvolve(found, _push(beater))[: len(found)]
    found /= np.abs(found).max()
    touch = noise(TOUCH, seed + 1, 1 / (3 * beater.contact), 16_000)
    touch *= np.exp(-times(TOUCH) / (2 * beater.contact))
    size = min(len(touch), len(found))
    found[:size] += beater.noise * touch[:size]
    # a stroke that is cut short is damped, or its end would click
    damped = min(round(DAMPED * RATE), len(found))
    found[-damped:] *= np.cos(np.linspace(0, np.pi / 2, damped)) ** 2
    return np.asarray(found / np.abs(found).max())


def rung(frequencies: Audio, rates: Audio, gains: Audio, size: int) -> Audio:
    """A sum of sines that die away at a rate per second of their own."""
    at = np.arange(size) / RATE
    found = np.zeros(size)
    for hertz, rate, gain in zip(frequencies, rates, gains, strict=True):
        found += gain * np.exp(-rate * at) * np.sin(2 * np.pi * hertz * at)
    return found


def _push(beater: Beater) -> Audio:
    """The force of a stroke while beater and body are in touch."""
    size = max(2, round(beater.contact * RATE))
    return np.asarray(np.sin(np.pi * (np.arange(size) + 0.5) / size))


def plucked(hertz: float, seconds: float, seed: int) -> Audio:
    """A plucked string with a peak of 1."""
    delay = RATE / hertz - 0.5  # the average of two samples delays half a sample
    knock = noise(KNOCK + 1 / hertz, seed, 100, 9000)
    excitation = np.ascontiguousarray(knock, np.float64)
    found = kernels.string(excitation, delay, 0.996, round(seconds * RATE))
    return np.asarray(found / np.abs(found).max())

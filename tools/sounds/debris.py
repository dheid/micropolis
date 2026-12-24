"""What lies in heaps: gravel and rubble.

Filtered noise has no stones in it. Here every stone has a size, a voice that follows
from it and a moment at which it hits another one. `tumbling` lets single stones fall;
`grinding` presses a whole heap together, thousands of touches in a second.
"""

from typing import NamedTuple

import numpy as np
import scipy.signal

from sounds.synth import RATE, Audio

FORMS = (1, 1.61, 2.43, 3.7)  # the modes of a stone, which are nearly those of a ball
OFF = 0.18  # how far a stone is from a ball, as a share of each mode
LENGTH = 7  # falls to a third until a stone is silent
TOUCH = 0.15  # swings that two stones stay in touch
BOUNCES = 3  # that a stone makes at most
LOSS = 0.45  # what is left of its speed after each


class Heap(NamedTuple):
    """The stones that a heap is made of."""

    low: float  # Hz, the voice of the largest stone
    high: float  # Hz, that of the smallest
    ring: float  # swings until a voice has fallen to a third
    contact: float  # level of the noise with which stones meet, beside their voice
    bouncing: float  # share of the stones that bounce


GRAVEL = Heap(low=900, high=7500, ring=2.2, contact=0.5, bouncing=0.1)
RUBBLE = Heap(low=170, high=3800, ring=3, contact=0.35, bouncing=0.45)


class Grit(NamedTuple):
    """A heap under pressure.

    What is heard of two stones that touch is the push itself, not their ringing: its
    length and so its pitch follow from their size almost alone (Thorne 1986, on the
    noise of moving gravel), and large ones are louder.
    """

    low: float  # Hz, of the push of the largest stones
    high: float  # Hz, of the smallest
    touches: float  # per second
    many: float  # power of the pitch with which the touches get more
    quiet: float  # power of the pitch with which they get weaker
    uneven: float  # how much the pressure is let go in slips; 0 is a steady hiss


SHINGLE = Grit(low=450, high=9000, touches=14_000, many=1.2, quiet=0.5, uneven=0.5)
WRECKAGE = Grit(low=210, high=6000, touches=20_000, many=0.7, quiet=0.6, uneven=0.2)
SIZES = 14  # of stones that a heap under pressure is made of
SLIP = 0.012  # seconds between two slips
STRONGEST = 3  # touch, beside a usual one, or single pops would stand out
TAIL = 2.5  # power of the strength of the touches: a few are much stronger than most


def grinding(grit: Grit, course: Audio, seed: int) -> Audio:
    """A heap that is pressed together as hard as the course says, with a peak of 1."""
    random = np.random.default_rng(seed)
    size = len(course)
    slips = random.standard_normal(round(size / RATE / SLIP) + 2)
    at = np.arange(size) / RATE / SLIP
    pressure = np.exp(grit.uneven * np.interp(at, np.arange(len(slips)), slips))
    due = np.cumsum(course * pressure)
    due /= due[-1]
    pitches = np.geomspace(grit.low, grit.high, SIZES)
    shares = pitches**grit.many / (pitches**grit.many).sum()
    touches = grit.touches * course.sum() / RATE
    found = np.zeros(size)
    for pitch, share in zip(pitches, shares, strict=True):
        count = max(1, round(share * touches))
        starts = np.searchsorted(due, random.uniform(0, 1, count), "right")
        strengths = np.minimum(random.pareto(TAIL, count), STRONGEST)
        strengths *= random.choice((-1, 1), count)
        pushes = np.zeros(size)
        np.add.at(pushes, np.minimum(starts, size - 1), strengths)
        push = _push(pitch * random.uniform(0.9, 1.1))
        heard = scipy.signal.oaconvolve(pushes, push)[:size]
        found += heard * (grit.low / pitch) ** grit.quiet
    # nothing sounds before something moves, not even by rounding
    found *= np.arange(size) >= np.flatnonzero(course)[0]
    return np.asarray(found * np.sqrt(course) / np.abs(found).max())


def _push(pitch: float) -> Audio:
    """The sound of a short touch: air that is pushed away and drawn back."""
    length = 1 / pitch
    at = np.arange(round(2 * length * RATE)) / RATE / length
    return np.asarray(np.sin(2 * np.pi * at) * np.exp(-2.5 * at) * (1 - at / 2) ** 2)


def tumbling(heap: Heap, course: Audio, seed: int) -> Audio:
    """Stones that fall as often per second as the course says, with a peak of 1."""
    random = np.random.default_rng(seed)
    due = np.cumsum(course) / RATE
    starts = np.searchsorted(due, random.uniform(0, due[-1], round(due[-1])), "right")
    longest = round(LENGTH * heap.ring / heap.low * RATE)
    found = np.zeros(len(course) + longest)
    for start in starts:
        # small stones are many and quiet, large ones few and loud
        size = random.uniform(0, 1) ** 0.6
        hertz = heap.low * (heap.high / heap.low) ** size
        stone = _stone(heap, hertz, random)
        level = np.sqrt(heap.low / hertz) * random.uniform(0.15, 1) ** 2
        bounces = random.integers(1, BOUNCES + 1)
        bounces *= random.uniform() < heap.bouncing
        pause = random.uniform(0.02, 0.06)
        at = float(start)
        for _ in range(bounces + 1):
            place = int(at)
            if place >= len(course):
                break
            found[place : place + len(stone)] += level * stone
            at += pause * RATE
            pause *= LOSS + 0.2
            level *= LOSS
    kept = found[: len(course)]
    return np.asarray(kept / (np.abs(kept).max() or 1))


def _stone(heap: Heap, hertz: float, random: np.random.Generator) -> Audio:
    """One stone that hits another."""
    rate = hertz / heap.ring
    at = np.arange(round(LENGTH / rate * RATE)) / RATE
    stone = np.zeros(len(at))
    for number, form in enumerate(FORMS, 1):
        voice = hertz * form * (1 + OFF * random.uniform(-1, 1))
        turns = 2 * np.pi * voice * at
        stone += (
            random.uniform(0.3, 1) / number * np.exp(-rate * form * at) * np.sin(turns)
        )
    # large stones stay in touch longer, which makes their contact duller
    push = np.hanning(round(TOUCH / hertz * RATE) + 2)
    touch = np.convolve(random.standard_normal(len(at)), push / push.sum(), "same")
    touch *= np.exp(-3 * rate * at) * np.minimum(1, at * hertz)
    return np.asarray(stone + heap.contact * touch / np.abs(touch).max())

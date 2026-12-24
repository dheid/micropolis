"""Children who play far away: small toy figures with voices like a kazoo.

They say no word. A room behind children sounds eerie, so there is none: their voices
are dry, quick and in major, and one of them always laughs.
"""

from typing import NamedTuple

import numpy as np

import filters
from sounds import bodies, synth
from sounds.cries import Point, curves
from sounds.families import SCENERY, Effect
from sounds.synth import RATE, Audio, Layer

# Hz of the first two formants of a small head
VOWELS = {"i": (420, 2700), "u": (450, 1050), "e": (620, 2300), "a": (950, 1600)}
WIDTH = 0.28  # octaves of a formant
OPEN = 0.12  # what comes through between them
WOBBLE = (6.5, 0.012)  # per second, and as a share of the pitch
AWAY = 4200  # Hz, what the way across the lawn leaves of the highs
LAUGH = (1174.66, 987.77, 880, 783.99, 659.26)  # Hz, D6 B5 A5 G5 E5
HA, HA_EVERY = 0.085, 0.128  # seconds of a syllable, and from one to the next
RUBBER = bodies.Body((1, 1.59, 2.14), loss=0.03, leak=14)
BOUNCES = ((0, 0), (0.46, -2), (0.83, -5), (1.12, -8))  # seconds and dB of the ball


class Call(NamedTuple):
    """A syllable that glides from one vowel to the next."""

    points: tuple[Point, ...]
    vowels: tuple[str, str]


CATCH = (  # the falling third with which children call each other all over the world
    Call((Point(0, 740, 0), Point(0.04, 784, 1), Point(0.17, 784, 0)), ("i", "u")),
    Call(
        (
            Point(0, 700, 0),
            Point(0.05, 659, 1),
            Point(0.3, 659, 0.8),
            Point(0.44, 640, 0),
        ),
        ("u", "u"),
    ),
)
SLIDE = Call(  # down the slide
    (
        Point(0, 660, 0),
        Point(0.12, 880, 0.8),
        Point(0.32, 1175, 1),
        Point(0.7, 784, 0.8),
        Point(0.86, 587, 0),
    ),
    ("u", "i"),
)


def children(seed: int) -> Audio:
    """One calls and one laughs about a ball; then one slides and one laughs."""
    if seed == 1:
        first, second = (_voice(call, seed) for call in CATCH)
        ball = [Layer(_bounce(seed), at, level - 5) for at, level in BOUNCES]
        parts = [Layer(first, 0.08), Layer(second, 0.27), *ball]
        parts.append(Layer(_laugh(LAUGH, seed), 0.86, -3))
    else:
        parts = [Layer(_voice(SLIDE, seed)), Layer(_laugh(LAUGH[1:4], seed), 0.98, -3)]
        parts.append(Layer(_laugh(LAUGH[:3], seed), 1.3, -6))
    whole = synth.layered(*parts)
    return filters.shaped(whole, lambda hertz: 1 / (1 + (hertz / AWAY) ** 2), RATE)


def _laugh(notes: tuple[float, ...], seed: int) -> Audio:
    """Hihihi, down the stairs."""
    return synth.layered(
        *(
            Layer(
                _voice(
                    Call(
                        (
                            Point(0, 1.06 * hertz, 0),
                            Point(0.25 * HA, hertz, 1),
                            Point(HA, 0.94 * hertz, 0),
                        ),
                        ("i", "e"),
                    ),
                    seed,
                ),
                number * HA_EVERY,
            )
            for number, hertz in enumerate(notes)
        )
    )


def _voice(call: Call, seed: int) -> Audio:
    """A reed behind a mouth that moves."""
    pitch, level = curves(call.points)
    at = np.arange(len(pitch)) / RATE
    speed, depth = WOBBLE
    pitch = pitch * (1 + depth * np.sin(2 * np.pi * speed * at + seed))
    reed = synth.tone(pitch, "square") + 0.5 * synth.tone(pitch)
    whole = at[-1]
    starts, ends = (np.log2(VOWELS[vowel]) for vowel in call.vowels)

    def mouth(frequencies: Audio, seconds: Audio) -> Audio:
        way = np.clip(seconds / whole, 0, 1)
        octaves = np.log2(np.maximum(frequencies, 1))
        gain = np.full((len(way), octaves.shape[1]), OPEN)
        for number, (start, end) in enumerate(zip(starts, ends, strict=True)):
            middle = start + (end - start) * way
            gain += (1, 0.6)[number] / (1 + ((octaves - middle) / WIDTH) ** 2)
        return gain

    return synth.normalized(synth.shaded(reed, mouth) * level)


def _bounce(seed: int) -> Audio:
    return bodies.struck(RUBBER, 311, 0.14, seed, bodies.FELT)


SOUNDS = (Effect("children-playing", SCENERY, children, variants=2),)

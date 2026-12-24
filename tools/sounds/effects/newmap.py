"""A new map falls out of a small machine: it rattles, squeaks and says pling."""

import numpy as np

from sounds import bodies, instruments, synth, toys
from sounds.families import VOICES, Effect
from sounds.synth import RATE, Audio, Layer

WORKS = 1.12  # seconds that the machine is at work
PLING_AT = 1.3  # seconds, after it has held its breath
TEETH = ((0, 11), (0.3, 17), (0.85, 21), (WORKS, 15))  # per second, of its wheel
RATCHET = bodies.TIN._replace(loss=0.028, leak=38)
CASE = bodies.WOOD._replace(loss=0.07, leak=28)
SQUEAKS = ((0.36, 1180), (0.76, 1330))  # seconds and Hz: the crank wants oil
SQUEAK = 0.13  # seconds
PLING = (86, 91)  # MIDI: D6 and G6, both at once
SECONDS = 1.95


def map_made(seed: int) -> Audio:
    """A crank turns a rattling wheel, squeaks twice, stops, and it goes pling."""
    turns = np.cumsum(toys.curve(TEETH)) / RATE
    starts = np.flatnonzero(np.diff(np.floor(turns), prepend=-1)) / RATE
    # every third tooth is a worn one, so that it rattles and does not purr
    teeth = [
        (float(start), (784, 698, 880)[number % 3], (0, -4, -2)[number % 3] - 3)
        for number, start in enumerate(starts)
    ]
    case = [(start, 0.36 * hertz, level) for start, hertz, level in teeth]
    layers = [
        *toys.strokes(RATCHET, teeth, 0.07, seed),
        *toys.strokes(CASE, case, 0.09, seed),
        *(
            Layer(_squeaking(hertz, seed + number), start, -5)
            for number, (start, hertz) in enumerate(SQUEAKS)
        ),
    ]
    for pitch, level in zip(PLING, (0, -3), strict=True):
        hertz = 440 * 2 ** ((pitch - 69) / 12)
        tongue = bodies.struck(bodies.TINE, hertz, 0.65, seed, bodies.HAMMER)
        layers += [
            Layer(tongue, PLING_AT, level),
            Layer(instruments.synthetic("bell", pitch, 0.65), PLING_AT, level - 3),
        ]
    return toys.ended(layers, SECONDS, 0.4)


def _squeaking(hertz: float, seed: int) -> Audio:
    """The dry axle of the crank: up, and down again."""
    points = ((0, 0.8 * hertz), (0.06, 1.25 * hertz), (SQUEAK, 0.9 * hertz))
    pitch = toys.glide(points)
    shiver = 1 + 0.35 * np.sin(2 * np.pi * 47 * synth.times(SQUEAK))
    found = (synth.tone(pitch) + 0.4 * synth.tone(1.51 * pitch)) * shiver
    found += 0.06 * synth.noise(SQUEAK, seed, 1500, 12_000)
    return synth.normalized(found * np.hanning(len(found)))


SOUNDS = (Effect("map-made", VOICES, map_made),)

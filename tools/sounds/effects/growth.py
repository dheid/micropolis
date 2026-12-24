"""A building rises a step: a bright, short reward.

Its variants are the notes of one chord, from low to high: buildings that grow soon
after each other climb it.
"""

import numpy as np

from sounds import bodies, finish, instruments, synth
from sounds.families import REWARD, Effect
from sounds.synth import Audio, Layer

PITCHES = (74, 79, 83, 86)  # MIDI: D5 G5 B5 D6, of the leitmotif
CHORD = tuple(440 * 2 ** ((pitch - 69) / 12) for pitch in PITCHES)  # Hz
SECONDS = 0.7
FADE = 0.3  # seconds
GRACE = 0.055  # seconds from the touch of the wood to the ding


def _finished(*layers: Layer) -> Audio:
    """The layers in a little room, gone after SECONDS."""
    mix = finish.in_room(synth.layered(*layers), 0.12)
    fade = synth.envelope(SECONDS, (0, 1), (SECONDS - FADE, 1), (SECONDS, 0)) ** 2
    size = min(len(mix), len(fade))
    return np.asarray(mix[:size] * fade[:size])


def brick(seed: int) -> Audio:
    """A wooden brick is put on top, and in the same moment it rings."""
    hertz = CHORD[(seed - 1) % len(CHORD)]
    wood = bodies.struck(bodies.WOOD, hertz / 2, 0.12, seed)
    tongue = bodies.struck(bodies.TINE, hertz, SECONDS, seed + 1, bodies.STICK)
    ding = instruments.synthetic("bell", PITCHES[(seed - 1) % len(CHORD)], SECONDS)
    return _finished(
        Layer(wood, level=-5),
        Layer(tongue, start=GRACE, level=-3),
        Layer(ding, start=GRACE, level=-4),
    )


SOUNDS = (Effect("zone-grown", REWARD, brick, variants=4),)

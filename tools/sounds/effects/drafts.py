"""Second concepts for listening round 2a, to be deleted once one of two is chosen."""

from collections.abc import Sequence

import numpy as np

from sounds import bodies, finish, synth
from sounds.effects import helicopter
from sounds.effects.helicopter import Syllable
from sounds.families import BUILDING, NEWS, Effect
from sounds.synth import RATE, Audio, Layer

SECONDS = 0.36
LOWEST, HIGHEST = 180, 9000  # Hz, of the stroke that runs along the wire
SOFTER = 0.9  # power of the pitch with which it gets weaker
# seconds that a wave of 1 kHz needs to the next pole, and the Hz of the insulator
SPANS = ((0.02, 2100), (0.026, 1800), (0.016, 2500), (0.031, 1600))
WAYS = ((1, 1), (3, 0.4), (5, 0.15))  # there, and back again: lengths and levels
MUTED, OPEN = 480, 1500  # Hz, where the mute of the trumpet lets most through


def taut_wire(seed: int) -> Audio:
    """The wire snaps taut on its insulator, and the stroke runs along it.

    In a stiff wire high tones are faster than low ones, so that a stroke arrives as a
    short tone that falls.
    """
    span, glass = SPANS[(seed - 1) % len(SPANS)]
    size = round(SECONDS * RATE)
    frequencies = np.fft.rfftfreq(size, 1 / RATE)
    pitch = np.maximum(frequencies, 1)
    heard = 1 / (1 + (LOWEST / pitch) ** 4) / (1 + (pitch / HIGHEST) ** 4)
    late = 4 * np.pi * span * np.sqrt(1000 * pitch)
    waves = sum(level * np.exp(-1j * way * late) for way, level in WAYS)
    wire = np.fft.irfft(heard * pitch**-SOFTER * waves, size)
    wire *= synth.fall(size, 0.09)
    insulator = bodies.GLASS._replace(leak=60, loss=0.012)
    mix = synth.layered(
        Layer(synth.normalized(wire)),
        Layer(bodies.struck(insulator, glass, 0.08, seed), level=-7),
        Layer(bodies.struck(bodies.WOOD, 330, 0.1, seed + 5), level=-6),
    )
    return finish.in_room(synth.saturate(synth.normalized(mix), 1.3), 0.15)


def _muted_trumpet(said: Sequence[Syllable], seed: int) -> Audio:
    """The same report on a trumpet, whose mute opens with every syllable."""
    pitch, course, starts = helicopter.melody(said)
    opening = np.zeros(len(pitch))
    at = np.arange(len(pitch)) / RATE
    for start, syllable in zip(starts, said, strict=True):
        way = np.clip((at - start) / syllable.seconds, 0, 1)
        opening += np.sin(np.pi * way) ** 1.5 * syllable.loud
    brass = synth.tone(pitch, "saw") + 0.03 * synth.noise(
        len(pitch) / RATE, seed, 500, 9000
    )

    def mute(frequencies: Audio, seconds: Audio) -> Audio:
        middle = MUTED + (OPEN - MUTED) * np.interp(seconds, at, opening)
        octaves = np.log2(np.maximum(frequencies, 1) / middle)
        return np.asarray(1 / (1 + (octaves / 0.45) ** 4) + 0.05)

    return synth.normalized(synth.shaded(brass, mute)) * course


def trumpet_report(seed: int) -> Audio:
    """The report of the helicopter, played instead of spoken."""
    return helicopter.over_the_radio(_muted_trumpet, seed)


SOUNDS = (
    Effect("build-wire-b", BUILDING, taut_wire, variants=4, often=True),
    Effect("heavytraffic-b", NEWS, trumpet_report, replaces="heavytraffic.wav"),
)

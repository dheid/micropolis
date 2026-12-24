"""The helicopter reports heavy traffic, in a language that nobody has to translate."""

from collections.abc import Callable, Sequence
from typing import NamedTuple

import numpy as np

from sounds import bodies, finish, synth, voices
from sounds.effects import ambience
from sounds.families import NEWS, Effect
from sounds.synth import RATE, Audio, Layer

SECONDS = 2.85
BLADES = 12  # that pass in a second
FLAP = 0.022  # seconds until the slap of a blade has fallen to a third
ROTOR = ((0, 0.75), (0.2, 0.55), (1.9, 0.5), (2.2, 1), (SECONDS, 0))
MOTOR = 84  # firings per second of its small engine, seven for each blade
SPOKEN = 0.34  # seconds, when the voice begins
RADIO = (450, 3300)  # Hz that the radio lets through
SHOUT = 3  # drive of its amplifier
JAM = 2.14  # seconds, when the cars below are heard


class Syllable(NamedTuple):
    """One syllable of the report."""

    seconds: float
    pitch: float  # Hz
    vowel: str
    begin: str  # "t" with a small burst, "m" out of closed lips, "" flows on
    loud: float


# excited at first, then a list, and the full stop of a man who knows it all: it falls
SAID = (
    Syllable(0.12, 262, "a", "t", 0.8),
    Syllable(0.1, 294, "a", "t", 0.7),
    Syllable(0.24, 392, "o", "m", 1),
    Syllable(0.11, 294, "e", "t", 0.7),
    Syllable(0.11, 311, "i", "t", 0.7),
    Syllable(0.22, 349, "a", "m", 1),
    Syllable(0.11, 262, "e", "t", 0.7),
    Syllable(0.14, 247, "a", "t", 0.8),
    Syllable(0.3, 175, "o", "m", 0.95),
)
CLEAR = (0.7, 1, 0.8)  # levels of the first three resonances of the mouth
Speaking = Callable[[Sequence[Syllable], int], Audio]


def report(seed: int) -> Audio:
    """The radio clicks, a voice chatters over the rotor, and below it a car honks."""
    return over_the_radio(chatter, seed)


def over_the_radio(speaking: Speaking, seed: int) -> Audio:
    """The report as this voice speaks it."""
    said = speaking(SAID, seed)
    speech = synth.saturate(synth.normalized(synth.shaded(said, _radio)), SHOUT)
    end = SPOKEN + len(said) / RATE
    hiss = synth.noise(end - SPOKEN + 0.1, seed + 3, 800, 6000)
    mix = synth.layered(
        Layer(np.stack([_rotor(seed, 0), _rotor(seed, 1)], axis=1), level=-1),
        Layer(_click(seed)),
        Layer(0.8 * synth.normalized(synth.shaded(speech, _radio)), SPOKEN),
        Layer(hiss, SPOKEN - 0.05, -30),
        Layer(_click(seed + 1), end + 0.03, -5),
        Layer(synth.normalized(ambience.horn(1)), JAM, -14, 0.4),
    )
    return finish.in_room(mix[: round(SECONDS * RATE)], 0.12)


def chatter(said: Sequence[Syllable], seed: int) -> Audio:
    """A small voice that speaks syllables and no words."""
    pitch, course, starts = melody(said)
    breath = synth.noise(len(pitch) / RATE, seed, 300, 9000)
    source = synth.tone(pitch, "saw") + 0.1 * breath
    middles = starts + np.array([syllable.seconds for syllable in said]) * 0.4

    def mouth(frequencies: Audio, seconds: Audio) -> Audio:
        found = np.zeros(np.broadcast_shapes(frequencies.shape, seconds.shape))
        for number, width in enumerate((90, 130, 200)):
            formants = [voices.VOWELS[syllable.vowel][number] for syllable in said]
            # a small head: all its resonances lie higher
            middle = 1.15 * np.interp(seconds, middles, formants)
            found += CLEAR[number] / (1 + ((frequencies - middle) / width) ** 2)
        return found

    found = synth.normalized(synth.shaded(source, mouth)) * course
    tongue = [
        Layer(synth.noise(0.018, seed + number, 1500, 6000) * 0.3, float(start))
        for number, (start, syllable) in enumerate(zip(starts, said, strict=True))
        if syllable.begin == "t"
    ]
    return synth.layered(Layer(found), *tongue)[: len(found)]


def melody(said: Sequence[Syllable]) -> tuple[Audio, Audio, Audio]:
    """The pitch and the level of each moment, and when the syllables begin."""
    lengths = np.array([syllable.seconds for syllable in said])
    starts = np.cumsum(lengths) - lengths
    seconds = float(lengths.sum())
    pitches: list[tuple[float, float]] = []
    levels: list[tuple[float, float]] = []
    for start, syllable in zip(starts, said, strict=True):
        stop = start + syllable.seconds
        pitches += [
            (start + 0.02, 0.95 * syllable.pitch),
            (start + 0.4 * syllable.seconds, 1.04 * syllable.pitch),
            (stop - 0.02, 0.92 * syllable.pitch),
        ]
        closed = 0.03 if syllable.begin == "t" else 0.012
        levels += [
            (start, 0.08),
            (start + closed, 0.12),
            (start + closed + 0.02, syllable.loud),
            (stop - 0.03, 0.75 * syllable.loud),
            (stop - 0.004, 0.08),
        ]
    levels[-1] = (seconds, 0)
    return (
        synth.envelope(seconds, *pitches),
        synth.envelope(seconds, *levels),
        starts,
    )


def _rotor(seed: int, ear: int) -> Audio:
    """The slap of each blade and the small engine, as one of the ears hears them."""
    at = synth.times(SECONDS)
    since = np.mod(at + 0.008 * ear, 1 / BLADES)
    slap = np.minimum(since / 0.004, 1) * np.exp(-since / FLAP)
    air = synth.noise(SECONDS, seed + ear, 90, 900)
    # the same slap every time is what makes it a toy
    thump = np.sin(2 * np.pi * 150 * since * (1 + 0.6 * np.exp(-since / 0.01)))
    engine = voices.engine(np.full(len(at), float(MOTOR)), seed)
    found = 0.8 * air * slap + 0.8 * thump * slap + 0.12 * engine
    return np.asarray(found * synth.envelope(SECONDS, *ROTOR))


def _click(seed: int) -> Audio:
    """The key of the radio, and the air that it lets in for a moment."""
    key = bodies.struck(bodies.TIN._replace(loss=0.03, leak=80), 1568, 0.05, seed)
    size = len(synth.times(0.05))
    air = synth.noise(0.05, seed, 900, 13_000) * synth.fall(size, 0.014)
    return synth.layered(Layer(key), Layer(air, level=-4))


def _radio(frequencies: Audio, _seconds: Audio) -> Audio:
    low, high = RADIO
    pitch = np.maximum(frequencies, 1)
    return np.asarray(1 / (1 + (low / pitch) ** 6) / (1 + (pitch / high) ** 6))


SOUNDS = (Effect("heavytraffic", NEWS, report, replaces="heavytraffic.wav"),)

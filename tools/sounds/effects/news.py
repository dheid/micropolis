"""News: the clockwork of the town hall strikes the leitmotif of the music.

One signature for all messages: three short notes, a wooden tock where a fourth would
come, and the long note after it. Rising it is good news; falling, lower and slower,
over E instead of G, the same notes warn.
"""

from typing import NamedTuple

import numpy as np

from sounds import bodies, finish, instruments, synth
from sounds.families import NEWS, WARNING, Effect
from sounds.instruments import Note
from sounds.synth import Audio, Layer

VIBRAPHONE, MARIMBA = 11, 12  # General MIDI, counted from 0
E3, B3, E4, G4, A4, B4 = 52, 59, 64, 67, 69, 71  # MIDI
D5, G5, A5, B5, D6 = 74, 79, 81, 83, 86
UPBEAT = 0.5  # level of the first note beside the last, to which all leads
RING = 0.45  # seconds over which the end fades


class Signature(NamedTuple):
    """One form of the signature."""

    melody: tuple[Note, ...]
    harmony: tuple[Note, ...]
    tock: float  # Hz
    seconds: float
    beater: bodies.Beater


def _line(pitches: tuple[int, ...], step: float, seconds: float) -> tuple[Note, ...]:
    """The notes in the rhythm of the signature: the last one waits for the tock."""
    return tuple(
        Note(VIBRAPHONE, pitch, step * beat, seconds, velocity)
        for pitch, beat, velocity in zip(
            pitches, (0, 1, 2, 4), (52, 56, 60, 64), strict=True
        )
    )


GOOD = Signature(
    melody=_line((G5, A5, B5, D6), 0.105, 0.8),
    harmony=(
        Note(MARIMBA, G4, 0, 0.3, 44),
        Note(VIBRAPHONE, B4, 0.42, 0.9, 42),
        Note(VIBRAPHONE, G4, 0.42, 0.9, 44),
    ),
    tock=1174.66,
    seconds=1.45,
    beater=bodies.STICK,
)
WARNS = Signature(
    melody=_line((D5, B4, A4, G4), 0.14, 0.7),
    harmony=(
        Note(MARIMBA, B3, 0, 0.3, 48),
        Note(VIBRAPHONE, E4, 0.56, 0.8, 52),
        Note(MARIMBA, E3, 0.56, 0.5, 56),
    ),
    tock=493.88,
    seconds=1.45,
    beater=bodies.Beater(0.0006, 0.08),
)


def signature(form: Signature, seed: int) -> Audio:
    """The signature on tin tongues over vibraphone and marimba."""
    band = instruments.play((*form.melody, *form.harmony), form.seconds)
    goal = form.melody[-1].start
    layers = [Layer(synth.normalized(band), level=-3)]
    for number, note in enumerate(form.melody):
        hertz = 440 * 2 ** ((note.pitch - A4) / 12)
        tongue = bodies.struck(
            bodies.TINE, hertz, form.seconds - note.start, seed + number, form.beater
        )
        last = note is form.melody[-1]
        layers.append(Layer(tongue, start=note.start, level=-2 if last else -5))
    tock = bodies.struck(bodies.WOOD, form.tock, 0.12, seed)
    gap = goal * 3 / 4
    layers.append(Layer(tock, start=gap, level=-10))
    layers.append(Layer(tock, level=-16))
    points = (0, UPBEAT), (goal, 1), (form.seconds - RING, 1), (form.seconds, 0)
    mix = synth.layered(*layers)[: len(band)]
    mix *= synth.envelope(form.seconds, *points)[:, None]
    ringing = finish.in_room(mix, 0.25)
    return np.asarray(ringing[: len(band)])


def good(seed: int) -> Audio:
    """Good news: the signature rises to a bright G major."""
    return signature(GOOD, seed)


def warns(seed: int) -> Audio:
    """A warning: the signature falls, and E below turns the same notes to minor."""
    return signature(WARNS, seed)


SOUNDS = (
    Effect("news-good", NEWS, good),
    Effect("news-warning", WARNING, warns),
)

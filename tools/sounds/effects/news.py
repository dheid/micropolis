"""News: the clockwork of the town hall strikes the leitmotif of the music.

One signature for all messages: three short notes, a wooden tock where a fourth would
come, and the long note after it. Rising it is good news; falling, lower and slower,
over E instead of G, the same notes warn.

Its sisters keep the tock before their last note and differ in all else: a wish is only
the end of the signature, two soft notes that rise like a question; an emergency falls
twice, in a hurry; a milestone, a goal the player set in free play, is good news whose
last note opens. A milestone of the population has music of its own (signals.py).
"""

from typing import NamedTuple

import numpy as np
import pedalboard

from sounds import bodies, finish, instruments, synth
from sounds.families import NEWS, WARNING, Effect
from sounds.instruments import Note
from sounds.synth import Audio, Layer

VIBRAPHONE, MARIMBA = 11, 12  # General MIDI, counted from 0
GLOCKENSPIEL, STRINGS, HORN, BASSOON = 9, 48, 60, 70
G2, D3, E3, G3, A3, B3, D4, E4, G4, A4, B4 = (
    *(43, 50, 52, 55, 57, 59, 62, 64),
    *(67, 69, 71),
)  # MIDI
D5, G5, A5, B5, D6, G6 = 74, 79, 81, 83, 86, 91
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


class Sister(NamedTuple):
    """A signal beside the two forms of the signature."""

    melody: tuple[Note, ...]
    band: tuple[Note, ...]  # what plays below and around it
    tocks: tuple[float, ...]  # seconds
    step: float  # seconds
    seconds: float
    course: tuple[tuple[float, float], ...]  # (second, level)


HURRY = 0.105  # seconds a step, as fast as good news
AGAIN = 6  # steps after which an emergency falls once more
LIGHTER, LOWS = 330, -12  # Hz and dB, what an emergency has less of
PRESSED = 2.5  # drive of an emergency
OPENING = 0.42  # seconds, the last note of good news, which a milestone opens
GRAND = 0.84  # seconds, when all of it is open
WISH = Sister(
    melody=(
        Note(VIBRAPHONE, B4, 0, 0.35, 40),
        Note(VIBRAPHONE, D5, 0.28, 0.7, 46),
    ),
    band=(Note(MARIMBA, B3, 0, 0.3, 34), Note(MARIMBA, D4, 0.28, 0.4, 38)),
    tocks=(0.14,),
    step=0.14,
    seconds=1.1,
    course=((0, 0.6), (0.28, 1), (0.6, 0.9), (1.1, 0)),
)
URGENT = Sister(
    melody=(
        *_line((D5, B4, A4, G4), HURRY, 0.3),
        *(
            note._replace(start=note.start + AGAIN * HURRY, velocity=note.velocity + 12)
            for note in _line((D4, B3, A3, G3), HURRY, 0.45)
        ),
    ),
    band=(
        Note(MARIMBA, E4, 4 * HURRY, 0.2, 60),
        # the second time each note is struck on wood too, and a bassoon grumbles it:
        # its overtones are what small speakers play of notes so low
        *(
            Note(BASSOON, pitch, (AGAIN + beat) * HURRY, seconds, 104)
            for pitch, beat, seconds in (
                (D4, 0, 0.08),
                (B3, 1, 0.08),
                (A3, 2, 0.12),
                (G3, 4, 0.34),
            )
        ),
        *(
            Note(MARIMBA, pitch, (AGAIN + beat) * HURRY, 0.2, 72)
            for pitch, beat in ((D4, 0), (B3, 1), (A3, 2), (G3, 4))
        ),
        Note(VIBRAPHONE, E3, (AGAIN + 4) * HURRY, 0.4, 72),
        Note(MARIMBA, E3, (AGAIN + 4) * HURRY, 0.4, 80),
    ),
    tocks=(3 * HURRY, (AGAIN + 3) * HURRY),
    step=HURRY,
    seconds=1.5,
    course=((0, 0.6), (0.42, 0.9), (0.62, 0.7), (0.63, 1), (1.15, 1), (1.5, 0)),
)
MILESTONE = Sister(
    melody=(
        *(note._replace(seconds=0.8) for note in GOOD.melody),
        Note(VIBRAPHONE, D6, GRAND, 2, 74),
    ),
    band=(
        Note(MARIMBA, G4, 0, 0.3, 44),
        *(Note(VIBRAPHONE, pitch, OPENING, 2, 50) for pitch in (G4, B4)),
        # from here a note is added on both sides with every step
        Note(VIBRAPHONE, D4, OPENING + HURRY, 2, 52),
        Note(GLOCKENSPIEL, G5, OPENING + HURRY, 1, 80),
        Note(VIBRAPHONE, B3, OPENING + 2 * HURRY, 2, 56),
        Note(GLOCKENSPIEL, B5, OPENING + 2 * HURRY, 1, 86),
        Note(VIBRAPHONE, D3, OPENING + 3 * HURRY, 2, 60),
        Note(GLOCKENSPIEL, D6, OPENING + 3 * HURRY, 1, 92),
        Note(GLOCKENSPIEL, G6, GRAND, 1.6, 98),
        *(Note(HORN, pitch, GRAND, 1.5, 88) for pitch in (G3, D4, G4, B4)),
        *(Note(STRINGS, pitch, OPENING, 1.9, 66) for pitch in (G4, B4, D5)),
        *(Note(STRINGS, pitch, GRAND, 1.6, 72) for pitch in (G2, D3, G3, G5)),
    ),
    tocks=(3 * HURRY, GRAND - HURRY),
    step=HURRY,
    seconds=3,
    course=((0, 0.4), (0.42, 0.75), (GRAND, 1), (1.7, 1), (3, 0)),
)


def sister(form: Sister, seed: int, beater: bodies.Beater, tock: float) -> Audio:
    """One of the sisters: tin tongues over her band, and wood where she waits."""
    band = instruments.play((*form.melody, *form.band), form.seconds)
    loudest = max(note.velocity for note in form.melody)
    layers = [Layer(synth.normalized(band), level=-3)]
    for number, note in enumerate(form.melody):
        hertz = 440 * 2 ** ((note.pitch - A4) / 12)
        length = min(form.seconds - note.start, 2 * note.seconds)
        tongue = bodies.struck(bodies.TINE, hertz, length, seed + number, beater)
        layers.append(Layer(tongue, note.start, -3 - (loudest - note.velocity) / 4))
    wood = bodies.struck(bodies.WOOD, tock, 0.12, seed)
    layers += [Layer(wood, start, -10) for start in form.tocks]
    layers.append(Layer(wood, level=-16))
    mix = synth.layered(*layers)[: len(band)]
    mix *= synth.envelope(form.seconds, *form.course)[:, None]
    return np.asarray(finish.in_room(mix, 0.25)[: len(band)])


def wish(seed: int) -> Audio:
    """A wish: the end of the signature on felt, two soft notes and a question mark."""
    return sister(WISH, seed, bodies.Beater(0.0016, 0.03), 587.33)


def urgent(seed: int) -> Audio:
    """An emergency: the warning in a hurry, and once more an octave lower on wood."""
    signal = sister(URGENT, seed, bodies.STICK, 392)
    # small speakers play the overtones of notes so low, so these are brought forward
    lighter = finish.finished(signal, pedalboard.LowShelfFilter(LIGHTER, LOWS))
    return synth.saturate(synth.normalized(lighter), PRESSED)


def milestone(seed: int) -> Audio:
    """A milestone: good news whose last note opens like a curtain, with a cymbal."""
    signal = sister(MILESTONE, seed, bodies.STICK, 1174.66)
    lid = bodies.struck(bodies.TIN._replace(loss=0.0012, leak=2.5), 523, 1.6, seed)
    shimmer = synth.noise(1.6, seed, 4000, 14_000) * synth.fall(len(lid), 0.3)
    drum = bodies.struck(bodies.WOOD, 196, 0.3, seed + 1, bodies.FELT)
    mix = synth.layered(
        Layer(synth.normalized(signal)),
        Layer(lid, GRAND, -25, 0.3),
        Layer(shimmer, GRAND, -27, -0.3),
        Layer(drum, GRAND, -8),
    )
    return mix[: len(signal)]


def good(seed: int) -> Audio:
    """Good news: the signature rises to a bright G major."""
    return signature(GOOD, seed)


def warns(seed: int) -> Audio:
    """A warning: the signature falls, and E below turns the same notes to minor."""
    return signature(WARNS, seed)


SOUNDS = (
    Effect("news-good", NEWS, good),
    Effect("news-warning", WARNING, warns),
    Effect("news-wish", NEWS, wish),
    Effect("news-urgent", WARNING, urgent),
    Effect("news-milestone", NEWS, milestone),
)

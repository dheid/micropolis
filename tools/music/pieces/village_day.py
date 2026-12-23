"""Village by day: G major, 84 BPM with a light swing, 96 bars, 4:44.

Guitar alone, theme on the piano, theme on the flute, a middle part with the clarinet, a
piano solo over a walking bass, a quiet passage, the theme with a second voice, a calm
ending. The leitmotif G A B D opens the theme.
"""

import itertools
from collections.abc import Sequence
from typing import NamedTuple

from score import (
    BEATS,
    EXPRESSION,
    HALF_BAR,
    PEDAL,
    PHRASE_END,
    Instrument,
    Score,
    Span,
    Stroke,
    Touch,
    lowest,
)

TITLE = "Village by Day"
# General MIDI programs; the volumes fit the instruments of FluidR3 GM to each other
INSTRUMENTS = [
    Instrument("guitar", 24, 68, 46),
    Instrument("piano", 0, 100, 74),
    Instrument("bass", 32, 75, 62),
    Instrument("flute", 73, 67, 70),
    Instrument("clarinet", 71, 59, 46),
    Instrument("strings", 49, 47, 64),
    Instrument("glockenspiel", 9, 127, 88),
    Instrument("brushes", 40, 87, 58, drums=True),
]
KICK, SNARE, HAT, RIDE = 36, 40, 44, 51

FORM = [
    ("intro", "G|Cmaj7/G|G|Cmaj7/G|Em7|Cmaj7|Am7|Dsus D7"),
    ("A", "G|Em7|Cadd6|D/F#|G|B7/D#|Em7 Am7|D7|G|Em7|Cmaj7|Cm6|G/B|Am7|D7|G"),
    ("A2", "G|Em7|Cadd6|D/F#|G|B7/D#|Em7 Am7|D7|G|Em7|Cmaj7|Cm6|G/B|Am7|D7|G"),
    ("B", "Em7|Bm7|Cmaj7|G/B|Am7|Em7|Fmaj7|Dsus D7"),
    ("solo", "G|Em7|Am7|D7|Bm7|E7|Am7|D7|G|G7/B|Cmaj7|Cm6|G/D|Em7|Am7 D7|G"),
    ("breath", "Cmaj7|Cmaj7|G/B|G/B|Am7|Am7|Em7|D/F#"),
    ("A3", "G|Em7|Am7|D/F#|G|B7/D#|Em7 A7/C#|D7|G|D/F#|Em7|Cadd6 Cm6|G/B|Am7|D7|G"),
    ("coda", "Cmaj7|G/B|Am7 D7|Em7|Cadd6|Cm6|G|G"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
G4 .5 A4 .5 B4 1 D5 1.5 B4 .5|A4 1 G4 .5 E4 .5 G4 2
E4 .5 G4 .5 A4 1 C5 1.5 B4 .5|A4 3 r 1
G4 .5 A4 .5 B4 1 D5 1 E5 1|F#5 1 E5 .5 D#5 .5 B4 2
E5 1 B4 1 C5 1 A4 1|F#4 1 A4 2 r 1
G4 .5 A4 .5 B4 1 D5 1.5 B4 .5|A4 .5 B4 .5 G4 1 E4 2
E4 .5 G4 .5 A4 1 E5 1.5 D5 .5|Eb5 1.5 D5 .5 C5 2
B4 1 D5 1 G5 1.5 F#5 .5|E5 1 C5 .5 A4 .5 C5 2
B4 .5 A4 .5 F#4 1 A4 2|G4 3 r 1"""
THEME_FLUTE = """\
G4 .5 A4 .5 B4 1 D5 1 E5 .5 D5 .5|B4 1 A4 .5 G4 .5 E4 1 G4 1
E4 .5 G4 .5 A4 .5 B4 .5 C5 1.5 B4 .5|A4 1.5 B4 .5 A4 1 F#4 1
G4 .5 A4 .5 B4 1 D5 1 G5 1|F#5 1.5 E5 .5 D#5 1 B4 1
E5 .5 D5 .5 B4 1 C5 .5 B4 .5 A4 1|F#4 .5 A4 .5 D5 1 C5 1.5 A4 .5
B4 1 D5 1 G5 1.5 D5 .5|E5 .5 D5 .5 B4 1 G4 2
E5 1 D5 .5 C5 .5 E5 1 G5 1|Eb5 1 D5 .5 C5 .5 A4 1 C5 1
B4 .5 D5 .5 G5 1 A5 1 G5 1|E5 1 D5 .5 C5 .5 B4 .5 A4 .5 C5 1
B4 1 A4 1 F#4 .5 G4 .5 A4 1|G4 3 r 1"""
MIDDLE = """\
B4 1.5 G4 .5 E4 2|F#4 .5 A4 .5 D5 1 A4 2
G4 1 E4 .5 G4 .5 B4 1.5 A4 .5|G4 1 D4 2 r 1
E4 .5 G4 .5 A4 1 C5 1.5 B4 .5|B4 1 G4 1 E4 2
A4 1.5 G4 .5 E4 1 C5 1|A4 3 r 1"""
# The improvised chorus, written out: swing lines, approach notes and rests
SOLO = """\
r .5 D5 .5 B4 .5 G4 .5 A4 .5 B4 .5 D5 1|E5 1.5 D5 .5 B4 1 r 1
r .5 C5 .5 E5 .5 G5 .5 F#5 .5 E5 .5 C5 .5 A4 .5|B4 .5 C5 .5 A4 .5 F#4 .5 D4 1 r 1
r 1 F#5 .5 D5 .5 B4 .5 A4 .5 F#4 1|G#4 .5 B4 .5 D5 .5 F5 .5 E5 1 D5 .5 B4 .5
C5 1 r .5 E5 .5 A5 1 G5 .5 E5 .5|F#5 .5 E5 .5 D#5 .5 E5 .5 C5 1 r 1
G5 1.5 E5 .5 D5 .5 B4 .5 A4 .5 G4 .5|A4 .5 Bb4 .5 B4 .5 D5 .5 F5 1.5 D5 .5
E5 .5 G5 .5 B5 1 A5 .5 G5 .5 E5 1|Eb5 1 D5 .5 C5 .5 A4 .5 G4 .5 Eb4 1
D4 .5 G4 .5 A4 .5 B4 .5 D5 1 E5 1|G5 .5 F#5 .5 E5 .5 D5 .5 B4 2
C5 .5 E5 .5 D5 .5 C5 .5 B4 .5 A4 .5 F#4 .5 A4 .5|G4 1 B4 1 D5 2"""
BREATH = """\
E4 1 G4 1 B4 2|A4 1 G4 1 r 2
D4 1 G4 1 A4 2|B4 3 r 1
C5 1 B4 1 A4 1 E4 1|G4 2 r 2
B4 1 A4 1 G4 1 E4 1|F#4 1 A4 1 D5 2"""
THEME_LAST = """\
G4 .5 A4 .5 B4 1 D5 2|B4 .5 A4 .5 G4 1 A4 .5 G4 .5 E4 1
E4 .5 G4 .5 A4 1 C5 1 D5 1|A4 3 r 1
B4 .5 D5 .5 G5 1 F#5 .5 E5 .5 D5 1|D#5 1 F#5 1 B4 2
G4 .5 B4 .5 E5 1 E5 .5 C#5 .5 A4 1|D5 1.5 C5 .5 A4 1 r 1
G4 .5 A4 .5 B4 1 D5 1.5 B4 .5|A4 1 D5 1 F#5 2
E5 1 B4 .5 G4 .5 B4 1 D5 1|C5 1 E5 1 Eb5 1 C5 1
D5 1.5 G5 .5 G5 1 D5 1|C5 .5 D5 .5 E5 1 C5 1 A4 1
A4 .5 B4 .5 C5 1 A4 1 F#4 1|G4 3 r 1"""
CODA = """\
r 2 G4 1 A4 1|B4 1 D5 1 B4 2
C5 1 A4 1 F#4 2|G4 3 r 1
r 4|r 4
G4 1 A4 1 B4 2|D5 4"""
SECOND_VOICE = """\
B3 4|G3 2 B3 2
C4 2 E4 2|D4 1 F#4 .5 E4 .5 D4 2
D4 4|B3 2 D#4 2
E4 2 C#4 2|C4 1.5 D4 .5 F#4 2
B3 4|D4 2 A3 2
G3 2 B3 2|G3 2 A3 2
D4 2 B3 2|C4 2 E4 2
F#4 2 C4 2|B3 1 D4 1 G4 2"""
# Short answers in the rests of the melody: bar of the section, notes
PIANO_ANSWERS = {3: "r 2 F#4 .5 A4 .5 D5 1", 7: "r 4", 15: "r 1 D4 .5 G4 .5 B4 1 D5 1"}
FLUTE_ANSWERS = {3: "r 2 G4 .5 B4 .5 D5 1", 7: "r 1 D5 1 F#5 .5 E5 .5 D5 1"}
BELLS = {
    ("intro", 3): "r 2 B5 1 G5 1",
    ("intro", 7): "r 3 A5 1",
    ("A2", 7): "r 2 D6 .5 A5 .5 F#5 1",
    ("A2", 15): "r 2 G5 .5 B5 .5 D6 1",
    ("breath", 1): "r 2 B5 .5 D6 .5 G6 1",
    ("breath", 3): "r 2 r 1 D6 1",
    ("breath", 5): "r 2 E6 .5 D6 .5 B5 1",
    ("breath", 7): "r 2 r 1 A5 1",
    ("A3", 3): "r 2 F#5 .5 A5 .5 D6 1",
    ("A3", 15): "r 1 G5 .5 B5 .5 D6 1 B5 1",
    ("coda", 3): "r 2 B5 1 E6 1",
    ("coda", 7): "r 1 G5 1 B5 1 D6 1",
}

# Broken chords of the guitar in eighths: 0 is the bass, 1 to 3 the upper strings
PATTERNS = [
    "0 1 2 3 2 1 2 1",
    "0 2 1 3 2 3 1 2",
    "0 1 3 2 1 2 3 2",
    "0 - 1 2 3 - 2 1",
    "0 2 3 - 1 2 3 1",
]
SCALE = {0, 2, 4, 6, 7, 9, 11}  # G major
BASS_BOTTOM = 31  # the lowest bass note, G1
WIDEST_VOICING = 14  # semitones
INTRO_BARS = 8
QUIET_FIRST, QUIET_END = 64, 72  # the bars of the quiet passage


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: it starts and ends slowly."""
    if bar < INTRO_BARS:
        return 79 + 5 * bar / INTRO_BARS
    if QUIET_FIRST <= bar < QUIET_END:
        return 81
    if bar >= bars - 5:
        return 84 - 5.5 * (bar - (bars - 5))
    return 84


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, swing=0.09, seed=1989)
    guitar(score)
    bass(score)
    piano(score)
    winds(score)
    strings(score)
    for (section, bar), text in BELLS.items():
        line(score, "glockenspiel", section, text, How(44, legato=1.5, bar=bar))
    brushes(score)
    return score


class How(NamedTuple):
    """How a melody of a section is played."""

    velocity: float
    legato: float = 0.96
    bar: int = 0  # of the section


def line(score: Score, part: str, section: str, text: str, how: How) -> None:
    """Adds a melody to a section."""
    touch = Touch(legato=how.legato, accent=3, jitter=0.008)
    score.line(part, score.sections[section] + how.bar, text, how.velocity, touch)


def voicing(
    tones: list[int], bottom: int, top: int, last: Sequence[int] | None
) -> tuple[int, ...]:
    """Three notes close to the last chord.

    So every voice moves as little as possible.
    """

    def cost(notes: Sequence[int]) -> float:
        missing = len(set(tones[1:]) - {note % 12 for note in notes})
        moved = (
            sum(abs(a - b) for a, b in zip(notes, last, strict=True))
            if last
            else abs(sum(notes) / 3 - (bottom + top) / 2)
        )
        return missing * 6 + moved

    chosen = itertools.combinations(
        [note for note in range(bottom, top) if note % 12 in tones], 3
    )
    return min(
        (
            n
            for n in chosen
            if n[1] - n[0] > 1 and n[2] - n[1] > 1 and n[2] - n[0] <= WIDEST_VOICING
        ),
        key=cost,
    )


def guitar(score: Score) -> None:
    """Broken chords, strums in the solo and held chords at the edges."""
    velocities = {
        "intro": 58,
        "A": 54,
        "A2": 57,
        "B": 55,
        "solo": 50,
        "A3": 59,
        "coda": 52,
    }
    notes = None
    for bar in range(len(score.bars)):
        section = score.section(bar)
        for low, tones, at, length in score.chords(bar):
            notes = voicing(tones, 55, 68, notes)
            strings = [lowest(low, 40), *notes]
            beat = bar * BEATS + at
            if section == "breath" or bar >= len(score.bars) - 4:
                if section != "breath" or bar % 2 == 0:
                    for string, note in enumerate(strings):
                        score.note(
                            "guitar",
                            Stroke(
                                beat + string * 0.045,
                                length * 0.98,
                                note,
                                48 + string * 2,
                            ),
                            0.003,
                        )
            elif section == "solo":
                strum(
                    score,
                    Span(beat, length),
                    notes,
                    velocities[section],
                    odd=bar % 2 == 1,
                )
            else:
                number = bar // 4 + (bar % 4 == PHRASE_END) * 2 + (section == "A3")
                pattern = PATTERNS[number % len(PATTERNS)].split()[: length * 2]
                pluck(score, Span(beat, length), strings, pattern, velocities[section])


def strum(
    score: Score, span: Span, notes: Sequence[int], velocity: float, *, odd: bool
) -> None:
    """Short chords of the upper strings."""
    beat, length = span
    for at, duration in (
        [(0, 0.9), (1.5, 0.4), (3, 0.7)] if odd else [(0.5, 0.4), (2, 1.2), (3.5, 0.4)]
    ):
        if at < length:
            for string, note in enumerate(notes):
                score.note(
                    "guitar",
                    Stroke(
                        beat + at + string * 0.012,
                        min(duration, length - at),
                        note,
                        velocity,
                    ),
                    0.004,
                )


def pluck(
    score: Score, span: Span, strings: list[int], pattern: list[str], velocity: float
) -> None:
    """One broken chord in eighths."""
    beat, length = span
    for eighth, string in enumerate(pattern):
        if string != "-":
            at = eighth * 0.5
            ring = length - at if string == "0" else min(1.6, length - at)
            stress = (7 if eighth == 0 else 0) - (3 if eighth % 2 else 0)
            score.note(
                "guitar",
                Stroke(beat + at, ring, strings[int(string)], velocity + stress),
                0.007,
            )


def bass(score: Score) -> None:
    """Long notes that walk in the solo."""
    for bar in range(len(score.bars) - 4):
        section = score.section(bar)
        if section not in ("A2", "B", "solo", "A3", "coda"):
            continue
        following = lowest(score.chords(bar + 1)[0][0], BASS_BOTTOM)
        for low, tones, at, length in score.chords(bar):
            root, beat = lowest(low, BASS_BOTTOM), bar * BEATS + at
            if section == "solo":  # walking bass
                chord = [root] + [
                    note for note in range(root + 3, root + 11) if note % 12 in tones
                ]
                walk = [root, chord[1], chord[-1], following + (1 if bar % 2 else -1)][
                    :length
                ]
                for step, note in enumerate(walk):
                    score.note(
                        "bass",
                        Stroke(beat + step, 0.9, max(30, note), 60 if step % 2 else 66),
                        0.008,
                    )
            elif length == HALF_BAR or section == "coda":
                score.note("bass", Stroke(beat, length * 0.92, root, 62), 0.008)
            elif bar % 4 == PHRASE_END:
                score.note("bass", Stroke(beat, 2.8, root, 64), 0.008)
                score.note(
                    "bass", Stroke(beat + 3, 0.9, approach(following), 55), 0.008
                )
            else:
                fifth = next(
                    (note for note in range(root + 5, root + 9) if note % 12 in tones),
                    root,
                )
                score.note("bass", Stroke(beat, 1.9, root, 64), 0.008)
                score.note("bass", Stroke(beat + 2, 1.8, fifth, 56), 0.008)


def approach(target: int) -> int:
    """A neighbour of the next bass note, from the scale if possible."""
    if target - 2 >= BASS_BOTTOM and (target - 2) % 12 in SCALE:
        return target - 2
    return target + 2 if (target + 2) % 12 in SCALE else target + 1


def piano(score: Score) -> None:
    """Theme, solo, comping and the coda."""
    line(score, "piano", "A", THEME, How(70))
    line(score, "piano", "breath", BREATH, How(60))
    line(score, "piano", "solo", SOLO, How(65, legato=0.9))
    notes = None
    for bar in range(score.sections["A2"], score.sections["solo"]):
        if bar >= score.sections["B"] and bar % 4 == PHRASE_END:
            continue
        for _, tones, at, length in score.chords(bar):
            notes = voicing(tones, 53, 66, notes)
            for off in [0.5] if length == HALF_BAR else [1, 2.5] if bar % 2 else [1]:
                for note in notes:
                    score.note(
                        "piano", Stroke(bar * BEATS + at + off, 1.1, note, 40), 0.005
                    )
    left_hand(score)
    for bar, text in PIANO_ANSWERS.items():
        line(score, "piano", "A2", text, How(54, bar=bar))
    for number in range(16):
        bar = score.sections["A3"] + number
        for _, tones, at, length in score.chords(bar):
            notes = voicing(tones, 55, 68, notes)
            for beat in range(length):
                note = notes[(beat * 2 + number) % 3]
                score.note(
                    "piano",
                    Stroke(bar * BEATS + at + beat + 0.5, 0.45, note, 42),
                    0.006,
                )
    line(score, "piano", "coda", CODA, How(58))


def left_hand(score: Score) -> None:
    """The piano accompanies itself in the quiet passage, with the pedal half down."""
    for bar in range(score.sections["breath"], score.sections["breath"] + 8):
        beat = bar * BEATS
        for low, tones, _, _ in score.chords(bar):
            root = lowest(low, 36)
            fifth = next(
                (
                    note
                    for note in (root + 7, root + 8, root + 6, root + 9)
                    if note % 12 in tones
                ),
                root + 12,
            )
            third = next(
                note for note in range(fifth + 3, fifth + 13) if note % 12 in tones
            )
            score.note("piano", Stroke(beat, 3.9, root, 50), 0.008)
            score.note("piano", Stroke(beat + 1, 2.9, fifth, 42), 0.008)
            score.note("piano", Stroke(beat + 2, 1.9, third, 42), 0.008)
        score.control("piano", score.seconds(beat) + 0.06, PEDAL, 100)
        score.control("piano", score.seconds(beat + 3.95), PEDAL, 0)


def winds(score: Score) -> None:
    """Flute and clarinet, whose long notes swell."""
    line(score, "flute", "A2", THEME_FLUTE, How(74, legato=0.97))
    line(score, "clarinet", "B", MIDDLE, How(70, legato=0.97))
    for bar, text in FLUTE_ANSWERS.items():
        line(score, "flute", "B", text, How(60, legato=0.95, bar=bar))
    line(score, "flute", "A3", THEME_LAST, How(76, legato=0.97))
    line(score, "clarinet", "A3", SECOND_VOICE, How(56, legato=0.98))
    for part in ("flute", "clarinet"):  # breath: long notes swell
        for note in score.notes(part):
            if note.length > 1:
                for step in range(9):
                    swell = 98 + 20 * (1 - abs(step - 3) / 5)
                    score.control(
                        part, note.start + note.length * step / 8, EXPRESSION, swell
                    )


def strings(score: Score) -> None:
    """Held chords below the fuller sections."""
    notes = None
    for section, first, last, velocity in [
        ("B", 0, 8, 38),
        ("solo", 8, 16, 34),
        ("breath", 4, 8, 38),
        ("A3", 0, 16, 46),
        ("coda", 0, 8, 40),
    ]:
        for number, bar in enumerate(
            range(score.sections[section] + first, score.sections[section] + last)
        ):
            for _, tones, at, length in score.chords(bar):
                notes = voicing(tones, 52, 67, notes)
                for note in notes:
                    score.note(
                        "strings",
                        Stroke(
                            bar * BEATS + at,
                            length * 1.02,
                            note,
                            velocity + number * 0.3,
                        ),
                        0.012,
                    )


def brushes(score: Score) -> None:
    """Very soft, and only where the piece moves."""
    for bar in range(score.sections["B"], score.sections["coda"]):
        section, beat = score.section(bar), bar * BEATS
        if section == "breath":
            continue
        for at in (1.0, 3.0):
            score.note("brushes", Stroke(beat + at, 0.4, SNARE, 46), 0.006)
            score.note("brushes", Stroke(beat + at, 0.2, HAT, 32), 0.006)
        if section == "solo" or bar >= score.sections["A3"] + 8:
            for at in (0, 1, 1.5, 2, 3, 3.5):
                score.note(
                    "brushes",
                    Stroke(beat + at, 0.3, RIDE, 42 if at in (0, 2) else 34),
                    0.005,
                )
        if bar % 4 == 0:
            score.note("brushes", Stroke(beat, 0.4, KICK, 34), 0.008)

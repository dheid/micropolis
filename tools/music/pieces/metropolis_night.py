"""Metropolis by night: E minor and G major, 96 BPM, 104 bars, 4:28.

Electric piano, soprano saxophone and vibraphone over a relaxed backbeat, a syncopated
finger bass, a muted guitar and soft brass; the quiet passage has no rhythm. The
leitmotif G A B D opens the theme over other harmonies.
"""

import itertools
from collections.abc import Sequence

from score import (
    BEATS,
    EXPRESSION,
    HALF_BAR,
    MODULATION,
    PHRASE_END,
    Instrument,
    Score,
    Stroke,
    Touch,
    lowest,
    melody,
    pitch,
)

TITLE = "Metropolis by Night"
# General MIDI programs; the volumes fit the instruments of FluidR3 GM to each other
INSTRUMENTS = [
    Instrument("epiano", 4, 72, 56),
    Instrument("pad", 89, 81, 64),
    Instrument("bass", 33, 81, 63),
    Instrument("pulse", 88, 72, 88),
    Instrument("sax", 64, 84, 70),
    Instrument("vibraphone", 11, 127, 46),
    Instrument("guitar", 28, 86, 96),
    Instrument("brass", 61, 73, 36),
    Instrument("drums", 32, 108, 60, drums=True),
]
KICK, SNARE, HAT, OPEN_HAT = 36, 38, 42, 46

FORM = [
    ("intro", "Em9|Em9|Cmaj9|Cmaj9|Am9|Bm7|Cmaj9|B7b9"),
    (
        "A",
        "Em9|Em9|Cmaj9|Cmaj9|Am9|Bm7|Cmaj9|D9sus|Em9|Bm7|Cmaj9|A9/C#|Am9|D9|Gmaj9|B7b9",
    ),
    (
        "B",
        (
            "Gmaj9|F#m7b5 B7b9|Em9|Dm9 G9|Cmaj9|Cm69|Bm7|E7b9|Am9|D9|Bm7|Em9|Am9|Cm69|"
            "G/D|D9sus"
        ),
    ),
    (
        "solo",
        "Em9|Em9|Cmaj9|Cmaj9|Am9|Bm7|Cmaj9|D9sus|Em9|Bm7|Cmaj9|A9/C#|Am9|D9|Gmaj9|B7b9",
    ),
    ("breath", "Cmaj9|Cmaj9|Bm7|Bm7|Am9|Am9|Fmaj9|B7b9"),
    (
        "A2",
        "Em9|Em9|Cmaj9|Cmaj9|Am9|Bm7|Cmaj9|D9sus|Em9|Bm7|Cmaj9|A9/C#|Am9|D9|Gmaj9|B7b9",
    ),
    ("B2", "Gmaj9|F#m7b5 B7b9|Em9|Dm9 G9|Cmaj9|Cm69|Bm7|Em9|Am9|D9|Cmaj9|D9sus"),
    ("coda", "Em9|Cmaj9|Am9|Bm7|Cmaj9|Cmaj9|Am9|D9|Gmaj9|Cm69|G|G"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
G4 .5 A4 .5 B4 1 D5 2|B4 2.5 r 1.5
G4 .5 A4 .5 B4 1 E5 2|D5 1 B4 2 r 1
C5 1.5 B4 .5 A4 1 E4 1|F#4 1 A4 1 D5 2
B4 1.5 A4 .5 G4 2|A4 2.5 r 1.5
G4 .5 A4 .5 B4 1 D5 1.5 E5 .5|F#5 2 D5 1 r 1
E5 1.5 D5 .5 B4 2|C#5 1.5 B4 .5 A4 1 r 1
C5 .5 B4 .5 A4 1 G4 1 E4 1|F#4 1 A4 1 C5 1 E5 1
D5 3 r 1|D#5 2 r 2"""
MIDDLE = """\
r 1 D5 1 F#5 1 A5 1|A5 1 E5 1 D#5 1 B4 1
G4 .5 B4 .5 D5 1 F#5 2|F5 1.5 E5 .5 D5 1 B4 1
E5 1 D5 .5 B4 .5 G4 2|Eb5 1.5 D5 .5 C5 1 A4 1
D5 2 F#4 1 A4 1|G#4 1 B4 1 D5 1 F5 1
C5 1 E5 1 G5 1.5 E5 .5|F#5 1 E5 .5 C5 .5 A4 2
D5 1 A4 1 F#4 2|G4 .5 A4 .5 B4 1 D5 2
E5 1 C5 1 A4 1 G4 1|Eb5 1 C5 1 A4 1 G4 1
B4 3 r 1|G4 1 A4 3"""
# The improvised chorus, written out
SOLO = """\
r 1.5 B4 .5 D5 .5 E5 .5 G5 1|F#5 .5 D5 .5 B4 1 r 2
r .5 E5 .5 D5 .5 B4 .5 C5 .5 D5 .5 E5 1|G5 1.5 E5 .5 B4 1 r 1
A4 .5 C5 .5 E5 .5 G5 .5 B5 1 A5 .5 G5 .5|F#5 1 D5 .5 B4 .5 A4 1 r 1
r .5 G4 .5 B4 .5 D5 .5 E5 .5 F#5 .5 G5 1|A5 1 G5 .5 E5 .5 D5 1 r 1
G4 .5 A4 .5 B4 1 D5 .5 E5 .5 G5 1|A5 .5 F#5 .5 E5 .5 D5 .5 B4 1 r 1
E5 .5 G5 .5 B5 1.5 A5 .5 G5 .5 E5 .5|C#5 .5 E5 .5 G5 1 F#5 .5 E5 .5 C#5 1
C5 1 r .5 E5 .5 D5 .5 C5 .5 A4 1|F#4 .5 A4 .5 C5 .5 E5 .5 D5 1 C5 1
B4 .5 D5 .5 F#5 1 A5 .5 F#5 .5 D5 1|D#5 1 F#5 .5 D#5 .5 B4 2"""
BREATH = """\
r 4|r 2 E5 1 D5 1
A4 3 r 1|r 4
r 2 C5 1 B4 1|G4 3 r 1
r 2 A4 1 C5 1|B4 3 r 1"""
THEME_LAST = """\
G4 .5 A4 .5 B4 1 D5 1.5 E5 .5|D5 1 B4 2 r 1
G4 .5 A4 .5 B4 1 G5 2|E5 1 D5 .5 B4 .5 D5 1 r 1
C5 1 E5 1 D5 .5 C5 .5 A4 1|F#5 1.5 E5 .5 D5 2
E5 1 D5 1 B4 .5 A4 .5 G4 1|A4 3 r 1
B4 .5 D5 .5 E5 1 G5 2|F#5 1 D5 1 A4 2
G4 1 B4 1 E5 2|C#5 1 E5 1 A4 2
C5 1.5 B4 .5 A4 1 G4 1|F#4 1 A4 1 E5 1 D5 1
B4 1 D5 1 F#5 2|D#5 1 B4 2 r 1"""
MIDDLE_LAST = """\
D5 2 B4 1 A4 1|A4 1 C5 1 B4 2
r 1 G4 1 B4 1 D5 1|F5 2 D5 1 B4 1
E5 3 r 1|Eb5 2 C5 1 A4 1
D5 3 r 1|r 1 G4 .5 A4 .5 B4 1 D5 1
C5 2 E5 2|F#5 1 E5 1 C5 2
B4 3 r 1|A4 3 r 1"""
CODA = """\
r 2 G4 .5 A4 .5 B4 1|D5 3 r 1
r 4|r 2 A4 1 D5 1
E5 1.5 D5 .5 B4 2|r 4
C5 1 B4 1 A4 1 G4 1|F#4 2 A4 2
B4 3 r 1|r 4
G4 1 A4 1 B4 1 D5 1|G5 4"""
LEADS = {
    "A": THEME,
    "B": MIDDLE,
    "solo": SOLO,
    "breath": BREATH,
    "A2": THEME_LAST,
    "B2": MIDDLE_LAST,
    "coda": CODA,
}
# Short answers of the vibraphone in the rests of the melody: bar of the section, notes
ANSWERS = {
    ("intro", 3): "r 1 B4 1 D5 1 G5 1",
    ("intro", 5): "r 2 F#5 1 A5 1",
    ("A", 7): "r 2.5 D5 .5 E5 .5 G5 .5",
    ("A", 15): "r 2 F#5 .5 A5 .5 B5 1",
    ("A2", 1): "r 3 D5 .5 G5 .5",
    ("A2", 3): "r 3 G5 .5 B5 .5",
    ("A2", 7): "r 3 E5 .5 G5 .5",
    ("A2", 11): "r 2 E5 .5 G5 .5 B5 1",
    ("A2", 15): "r 3 F#5 .5 A5 .5",
    ("breath", 3): "r 1 F#5 1 A5 1 D5 1",
    ("breath", 5): "r 2 E5 1 B5 1",
    ("B2", 4): "r 3 G5 .5 B5 .5",
    ("B2", 6): "r 3 F#5 .5 A5 .5",
    ("B2", 10): "r 2 E5 .5 G5 .5 B5 1",
}

# Rhythms of one bar, for even and odd bars or for four bars in turn: beat, length
CHORD_HITS = [
    [(0, 0.9), (1.75, 1.6)],
    [(0, 1.4), (2.75, 0.9)],
    [(0, 0.9), (1.75, 0.5), (3.25, 0.6)],
    [(0.75, 1.2), (2.5, 1.2)],
]
GUITAR_CHOPS = [  # beat, length, velocity
    [(0.75, 0.15, 50), (1.25, 0.15, 40), (2.75, 0.15, 52), (3.5, 0.2, 44)],
    [(0.5, 0.15, 48), (1.75, 0.15, 50), (2.25, 0.15, 40), (3.25, 0.15, 46)],
]
KICKS = [
    [(0, 62), (1.75, 44), (2.5, 54)],
    [(0, 62), (0.75, 42), (2.5, 52), (3.75, 40)],
]  # beat, velocity


INTRO_BARS = 8
CHORD_TONES = 4  # a longer chord, or a voicing of three notes, leaves out the root
THREE_VOICES = 3
WIDEST_VOICING = 15  # semitones
WHOLE_STEP = 2  # semitones
LONG_HIT = 3  # beats
BASS_HIGH = 29  # from a higher bass note the lead comes from below
SCOOP_STEPS = 7
LONG_BREATH = 0.8  # seconds, from which a note of the saxophone swells
FILL = 14  # the sixteenth of the open hi-hat at the end of a phrase


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: it starts and ends slowly."""
    if bar < INTRO_BARS:
        return 92 + bar / 2
    if bar >= bars - 5:
        return 96 - 6 * (bar - (bars - 5))
    return 96


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, swing=0.035, seed=2000)
    harmony = Harmony(score)
    electric_piano(score, harmony)
    pad(score, harmony)
    bass(score, harmony)
    pulse(score, harmony)
    saxophone(score)
    vibraphone(score)
    guitar(score, harmony)
    brass(score, harmony)
    drums(score)
    return score


class Harmony:
    """The chords without the tones that rub against the melody.

    These lie a semitone below a long note of it.
    """

    def __init__(self, score: Score) -> None:
        """Notes where the melody holds long notes."""
        self._score = score
        self._long_notes: dict[int, list[tuple[float, float, int]]] = {}
        for section, text in LEADS.items():
            for number, at, name, length in melody(text):
                if name != "r" and length >= 1:
                    bar = score.sections[section] + number
                    self._long_notes.setdefault(bar, []).append(
                        (at, at + length, pitch(name))
                    )

    def __call__(self, bar: int) -> list[tuple[int, list[int], int, int]]:
        """The chords of a bar with the beat they start on and their length."""
        chords = []
        for low, tones, at, length in self._score.chords(bar):
            sounding = [
                note
                for start, end, note in self._long_notes.get(bar, [])
                if start < at + length and end > at
            ]
            avoided = {(note - 1) % 12 for note in sounding}
            chords.append(
                (
                    low,
                    tones[:1] + [tone for tone in tones[1:] if tone not in avoided],
                    at,
                    length,
                )
            )
        return chords


def voicing(
    tones: list[int], bottom: int, top: int, last: Sequence[int] | None, size: int
) -> tuple[int, ...]:
    """Notes close to the last chord, so that the voices move little."""
    needed = (
        set(tones[1:]) if len(tones) > CHORD_TONES or size < CHORD_TONES else set(tones)
    )

    def steps(notes: Sequence[int]) -> list[int]:
        return [upper - lower for lower, upper in itertools.pairwise(notes)]

    def allowed(notes: Sequence[int]) -> bool:
        return (
            notes[-1] - notes[0] <= WIDEST_VOICING
            and steps(notes)[-1] > 1
            and (size > THREE_VOICES or min(steps(notes)) > 1)
        )

    def cost(notes: Sequence[int]) -> float:
        missing = len(needed - {note % 12 for note in notes})
        close = sum(step < WHOLE_STEP for step in steps(notes))
        moved = (
            sum(abs(a - b) for a, b in zip(notes, last, strict=True))
            if last
            else abs(sum(notes) / size - (bottom + top) / 2)
        )
        return missing * 6 + close * 2 + moved

    chosen = itertools.combinations(
        [note for note in range(bottom, top) if note % 12 in tones], size
    )
    return min(filter(allowed, chosen), key=cost)


def electric_piano(score: Score, harmony: Harmony) -> None:
    """Soft chords, partly before the beat, and the lead in the solo."""
    velocities = {
        "intro": 46,
        "A": 46,
        "B": 48,
        "breath": 42,
        "A2": 47,
        "B2": 49,
        "coda": 43,
    }
    notes = None
    for bar in range(len(score.bars)):
        section = score.section(bar)
        for _, tones, at, length in harmony(bar):
            notes = voicing(tones, 52, 68, notes, 4)
            if section == "solo":
                continue
            hits = CHORD_HITS[bar % 4]
            if section in ("intro", "breath") or bar >= len(score.bars) - 4:
                hits = [(0, 3.8)]
            elif length == HALF_BAR:
                hits = [(0, 1.9)]
            for off, duration in hits:
                spread = 0.03 if duration > LONG_HIT else 0.012
                for finger, note in enumerate(notes):
                    velocity = velocities[section] - (4 if off else 0) + finger
                    ring = min(duration, length - off) * 0.97
                    score.note(
                        "epiano",
                        Stroke(
                            bar * BEATS + at + off + finger * spread,
                            ring,
                            note,
                            velocity,
                        ),
                        0.004,
                    )
    score.line("epiano", score.sections["solo"], SOLO, 68, Touch(legato=0.93))


def pad(score: Score, harmony: Harmony) -> None:
    """Held chords behind the band."""
    notes = None
    for bar in range(len(score.bars)):
        section = score.section(bar)
        if section == "A" and bar < score.sections["A"] + 8:
            continue
        for _, tones, at, length in harmony(bar):
            notes = voicing(tones, 55, 72, notes, 3)
            for note in notes:
                velocity = 52 if section in ("solo", "breath", "coda") else 46
                score.note(
                    "pad",
                    Stroke(bar * BEATS + at, length * 1.03, note, velocity),
                    0.015,
                )


def bass(score: Score, harmony: Harmony) -> None:
    """Finger bass: syncopated, with octaves and a note that leads to the next chord."""
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        if section in ("intro", "breath"):
            continue
        following = lowest(harmony(bar + 1)[0][0], 30)
        for low, tones, at, length in harmony(bar):
            root = lowest(low, 28)
            fifth = next(
                (note for note in range(root + 6, root + 9) if note % 12 in tones), root
            )
            if section == "coda" or length == HALF_BAR:
                score.note(
                    "bass", Stroke(bar * BEATS + at, length * 0.9, root, 62), 0.007
                )
                continue
            lead = following - 1 if following > BASS_HIGH else following + 2
            octave = root + 12
            if bar % 2 == 0:
                groove = [
                    (0, 0.7, root, 70),
                    (0.75, 0.2, root, 48),
                    (1.5, 0.4, fifth, 58),
                    (2, 0.65, root, 66),
                ]
                groove += [(2.75, 0.2, octave, 58), (3.5, 0.4, lead, 56)]
            else:
                groove = [
                    (0, 1.2, root, 70),
                    (1.75, 0.2, octave, 55),
                    (2.5, 0.7, fifth, 62),
                ]
                groove += [(3.25, 0.2, fifth, 46), (3.5, 0.4, lead, 56)]
            for off, duration, note, velocity in groove:
                score.note(
                    "bass", Stroke(bar * BEATS + off, duration, note, velocity), 0.004
                )


def pulse(score: Score, harmony: Harmony) -> None:
    """A soft pulse with written echoes, the electronic colour of the big city."""
    velocities = {
        "intro": 44,
        "B": 34,
        "solo": 34,
        "breath": 46,
        "A2": 38,
        "B2": 40,
        "coda": 36,
    }
    for bar in range(len(score.bars) - 4):
        section = score.section(bar)
        if section == "A" or (section == "B" and bar < score.sections["B"] + 8):
            continue
        for _, tones, at, length in harmony(bar):
            high = [note for note in range(67, 84) if note % 12 in tones[1:]][:5]
            for beat, index in enumerate(
                ([0, 2, 1, 3] if bar % 2 else [1, 3, 2, 4])[:length]
            ):
                start = bar * BEATS + at + beat + (0.5 if beat % 2 else 0)
                for echo, level in ((0, 1), (0.75, 0.55), (1.5, 0.3)):
                    velocity = velocities[section] * level + 8
                    score.note(
                        "pulse",
                        Stroke(start + echo, 0.3, high[index % len(high)], velocity),
                        0.003,
                    )


def saxophone(score: Score) -> None:
    """The theme, with scoops and a late vibrato."""
    for section, velocity, legato, late in [
        ("A", 66, 0.95, 0.02),
        ("breath", 56, 0.97, 0.03),
        ("A2", 69, 0.95, 0.02),
        ("B2", 67, 0.95, 0.02),
    ]:
        score.line(
            "sax",
            score.sections[section],
            LEADS[section],
            velocity,
            Touch(legato=legato, late=late),
        )
    for note in score.notes("sax"):
        if note.entry:  # slides into the note from a little below
            for step in range(8):
                bend = (
                    -1500 * (1 - step / SCOOP_STEPS) ** 1.5 if step < SCOOP_STEPS else 0
                )
                score.bend("sax", note.start - 0.012 + step * 0.014, bend)
        if note.length > LONG_BREATH:  # swells, then a late vibrato
            for step in range(11):
                swell = 94 + 24 * (1 - abs(step - 4) / 6)
                score.control(
                    "sax", note.start + note.length * step / 10, EXPRESSION, swell
                )
            for step in range(7):
                score.control(
                    "sax",
                    note.start + 0.45 + (note.length - 0.5) * step / 6,
                    MODULATION,
                    7 * step,
                )
            score.control("sax", note.start + note.length, MODULATION, 0, order=0)


def vibraphone(score: Score) -> None:
    """The middle part and the answers."""
    score.line("vibraphone", score.sections["B"], MIDDLE, 64, Touch(legato=1.25))
    score.line("vibraphone", score.sections["coda"], CODA, 56, Touch(legato=1.3))
    for (section, bar), text in ANSWERS.items():
        score.line(
            "vibraphone", score.sections[section] + bar, text, 50, Touch(legato=1.5)
        )


def guitar(score: Score, harmony: Harmony) -> None:
    """Muted, with short chops off the beat."""
    notes = None
    for bar in range(score.sections["A"] + 8, score.sections["coda"]):
        if score.section(bar) == "breath":
            continue
        for _, tones, at, length in harmony(bar):
            notes = voicing(tones, 60, 76, notes, 3)
            for beat, duration, velocity in GUITAR_CHOPS[bar % 2]:
                if at <= beat < at + length:
                    for note in notes[1:]:
                        score.note(
                            "guitar",
                            Stroke(bar * BEATS + beat, duration, note, velocity),
                            0.004,
                        )


def brass(score: Score, harmony: Harmony) -> None:
    """Soft answers at the ends of the phrases."""
    notes = None
    for section, first, last in (("B", 8, 16), ("A2", 0, 16), ("B2", 0, 12)):
        for bar in range(
            score.sections[section] + first, score.sections[section] + last
        ):
            for _, tones, at, length in harmony(bar):
                notes = voicing(tones, 55, 72, notes, 3)
                hits = []
                if bar % 4 == 1 and at == 0:
                    hits = [(2.75, 0.2, 52), (3.5, 0.45, 56)]
                elif bar % 4 == PHRASE_END:
                    hits = [(at + 0.05, length * 0.95, 46)]
                for beat, duration, velocity in hits:
                    if at <= beat < at + length:
                        for note in notes:
                            score.note(
                                "brass",
                                Stroke(bar * BEATS + beat, duration, note, velocity),
                                0.006,
                            )


def drums(score: Score) -> None:
    """Relaxed backbeat: soft snare on 2 and 4, ghost notes, hats in sixteenths."""
    for bar in range(score.sections["A"], score.sections["coda"] + 4):
        section, start = score.section(bar), bar * BEATS
        if section == "breath":
            continue
        softer = -7 if section == "coda" or bar < score.sections["A"] + 4 else 0
        for beat, velocity in KICKS[bar % 2]:
            score.note(
                "drums", Stroke(start + beat, 0.3, KICK, velocity + softer), 0.004
            )
        for beat, velocity in [
            (1, 50),
            (3, 52),
            (2.25 if bar % 2 else 1.75, 22),
            (3.75, 20),
        ]:
            score.note(
                "drums", Stroke(start + beat, 0.3, SNARE, velocity + softer), 0.005
            )
        for sixteenth in range(16):
            if bar % 4 == PHRASE_END and sixteenth == FILL:
                score.note(
                    "drums", Stroke(start + 3.5, 0.4, OPEN_HAT, 34 + softer), 0.004
                )
            elif bar % 4 != PHRASE_END or sixteenth != FILL + 1:
                velocity = [38, 18, 28, 20][sixteenth % 4] + softer
                score.note(
                    "drums", Stroke(start + sixteenth / 4, 0.1, HAT, velocity), 0.004
                )

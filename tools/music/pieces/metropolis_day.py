"""The metropolis by day "Forty Floors": A minor and F major, 116 BPM, 128 bars.

Orchestral motorik. An elevator between high floors: one phrase comes back a third
higher every two bars, over a dry beat that hardly ever stops. Every round gets in on
another floor. Bars from 1:

- 1-8 opening: the pulse of the piano and a horn far away, from bar 5 bass and beat
- 9-16 the theme on the horn, from A over C to E, the digital lead joins it there
- 17-24 the second round gets in on C: the lead in front, the piano between the beats
- 25-32 corridor: no piano, a dry riff of the lead, the brass has the pulse
- 33-40 lift: whole keys rise by major thirds, F, A and D flat, the piano climbs along
- 41-56 solo of the lead, the piano enters late, from bar 49 the keys move
- 57-68 between two floors, F major: horn and piano alone, no beat
- 69-76 the beat again at half speed, a long line of the lead over the horn
- 77-84 the third round gets in on E: the horn leads, the lead calls after it; in bar 84
  the elevator goes half a floor too far and comes back
- 85-92 shaft: up by minor thirds, the pulse of the piano comes back
- 93-112 the last theme through all floors, A C E G B D F A, and four bars at the top
- 113-120 way down through the same thirds, horn and lead in turn, the beat gets out
- 121-128 end: the first floor, the pulse loses one stroke after the other

The leitmotif, hidden: C D E G syncopated in the brass over D9sus in bar 16 (disguise
3), the same notes one a bar on the horn below the solo in bars 41-44 (2), and G A B D
in the bass in even half notes in bars 79-80 (1).
"""

from typing import NamedTuple

import palette
from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import sampled
from score import BEATS, PLAIN, Score, Stroke, Touch, pitch
from studio import Mix, Track
from synth import Hat, Kick, Snare

TITLE = "Forty Floors"
TEMPO = 116
SLOWEST = 88  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
GRAND_PIANO, HORN, BRASS, FINGER_BASS = 0, 60, 61, 33  # programs

FORM = [
    ("opening", "A9sus|A9sus|Em7|Gadd6|A9sus|A9sus|Em7|D9sus"),
    ("theme", "Am9|Am9|Cmaj9|Cmaj9|Em9|Em9|Gadd6|D9sus"),
    ("second floor", "Cmaj9|Cmaj9|Em9|Em9|Gmaj9|Gmaj9|Bm7|E9sus"),
    ("corridor", "Dm9|Dm9|Fmaj9|Fmaj9|Am9|Am9|Cmaj9|C9sus"),
    ("lift", "Fmaj9|Fmaj9|Amaj9|Amaj9|Dbmaj9|Dbmaj9|E9sus|E7b9"),
    ("solo", "Am9|D9|Am9|D9sus|Cmaj9|Cmaj9|Bm7|E7b9"),
    ("solo moves", "Fmaj9|Fmaj9|Abmaj9|Abmaj9|Am7|D9|Gm7|C9sus"),
    (
        "between",
        ("Fmaj9|Dm9|Bbmaj9|C9sus|Am7|Dm9|Gm9|C9sus|Dbmaj9|Abmaj9|Gm9|C9sus"),
    ),
    ("upstairs", "Fmaj9|Em7b5 A7b9|Dm9|Cm7 F9|Bbmaj9|Bbm6|Am7|B7b9"),
    ("third floor", "Em9|Em9|Gadd6 D9/A|Gadd6/B D|Bm7|Bm7|D9|Ebmaj9 E9sus"),
    ("shaft", "Fmaj9|Fmaj9|Abmaj9|Abmaj9|Bmaj9|Bmaj9|D9sus|E9sus"),
    (
        "all floors",
        ("Am9|Am9|Cmaj9|Cmaj9|Em9|Em9|Gmaj9|Gmaj9|Bm7|Bm7|D9|D9|Fmaj9|Fmaj9|Am9|Am9"),
    ),
    ("top", "Fmaj9|Cmaj9|Dm9|E9sus"),
    ("way down", "Am9|Fmaj9|Dm9|Bm7b5|Gadd6|Em7|Cadd6|Am7"),
    ("end", "A9sus|Gadd6|A9sus|Em7|A9sus|Em7|A9sus|A9sus"),
]

# Melodies, one bar between two |, see score.melody()
FAR = """\
r 4|r 4|r 2 E4 2|D4 3 r 1
r 4|r 2 E4 .5 A4 1 r .5|r 4|r 2 D4 .5 G4 1 r .5"""
THEME = """\
E4 1.5 A4 .5 B4 2|r 1 G4 .5 E4 .5 A4 2
G4 1.5 C5 .5 D5 2|r 1 B4 .5 G4 .5 E5 2
B4 1.5 E5 .5 F#5 2|r 1 D5 .5 B4 .5 G4 2
E5 1 D5 1 B4 1 G4 1|A4 2 r 2"""
JOINS = "|".join(THEME.replace("\n", "|").split("|")[4:])
MOTIF = "r .75 C4 .5 D4 .75 E4 .5 G4 1.5"
SECOND = """\
r .5 G4 1 C5 .5 D5 2|r 1 B4 .5 G4 .5 E5 2
r .5 B4 1 E5 .5 F#5 2|r 1 D5 .5 B4 .5 G5 2
r .5 D5 1 G5 .5 A5 2|r 1 F#5 .5 D5 .5 E5 2
F#5 1 E5 .5 D5 .5 r .5 B4 .5 D5 1|A4 1.5 B4 .5 r 2"""
SECOND_HORN = """\
E4 3 r 1|r 2 D4 1 E4 1|G4 3 r 1|r 2 D4 1 E4 1
D4 3 r 1|r 2 E4 1 F#4 1|A4 2 F#4 2|E4 2 r 2"""
CORRIDOR = """\
A4 .5 r .5 A4 .5 C5 .5 r .5 E5 .5 D5 .5 r .5|r 1 A4 .5 C5 .5 D5 1 r 1
C5 .5 r .5 C5 .5 E5 .5 r .5 G5 .5 E5 .5 r .5|r 1 C5 .5 E5 .5 A4 1 r 1
E5 .5 r .5 E5 .5 G5 .5 r .5 B5 .5 A5 .5 r .5|r 1 E5 .5 G5 .5 A5 1 r 1
G5 .5 r .5 E5 .5 D5 .5 r .5 B4 .5 G4 .5 r .5|r 1 G4 .5 Bb4 .5 D5 1 r 1"""
CORRIDOR_HORN = """\
r 4|r 3 F4 .5 A4 .5|r 4|r 3 A4 .5 C5 .5
r 4|r 3 C5 .5 B4 .5|r 4|r 3 G4 .5 F4 .5"""
LIFT = """\
C5 1.5 A4 .5 G4 2|r 1 A4 .5 C5 .5 E5 2
E5 1.5 C#5 .5 B4 2|r 1 C#5 .5 E5 .5 G#5 2
F5 1.5 Eb5 .5 C5 2|r 1 Eb5 .5 F5 .5 Ab5 2
r .5 D5 .5 E5 .5 F#5 .5 E5 2|D5 1 B4 1 G#4 1 r 1"""
LIFT_HORN = "A3 4|A3 3 r 1|C#4 4|C#4 3 r 1|F4 4|F4 3 r 1|A4 4|r 4"
SOLO = """\
r .5 E5 .5 G5 .5 A5 .5 r .5 C6 .5 B5 .5 G5 .5|A5 1 F#5 .5 E5 .5 r 2
r 1 A4 .5 C5 .5 E5 .75 D#5 .25 E5 .5 G5 .5|A5 1.5 G5 .5 r 2
r .5 B5 .5 G5 .5 E5 .5 D5 .5 E5 .5 G5 1|E5 .5 D5 .25 B4 .25 G4 1 r 2
F#4 .5 A4 .5 B4 .5 D5 .5 F#5 .75 E5 .25 D5 1|F5 .5 D5 .5 B4 .5 G#4 .5 r 2"""
SOLO_MOVES = """\
C5 1.5 A4 .5 r .5 C5 .5 E5 .5 G5 .5|B5 .5 A5 .5 E5 1 r 2
r .5 Eb5 .5 G5 .5 Ab5 .5 G5 .5 Eb5 .5 C5 1|Bb4 .5 C5 .5 Eb5 1 r 2
r .5 C5 .25 B4 .25 C5 .5 E5 .5 G5 1 E5 1|F#5 .5 E5 .5 C5 .5 A4 .5 r 2
Bb4 .5 D5 .5 F5 .5 A5 .5 G5 1.5 F5 .5|D5 1 C5 1 r 2"""
MOTIF_BELOW = "C4 4|D4 4|E4 4|G4 3 r 1"
BETWEEN = """\
A4 1.5 G4 .5 E4 1 C4 1|r 1 D4 .5 F4 .5 E4 2
D4 1.5 F4 .5 A4 1 C5 1|Bb4 1 G4 1 r 2
r 4|r 4
Bb4 1.5 A4 .5 F4 1 D4 1|G4 2 r 2
F4 1.5 Eb4 .5 C4 2|r 1 Eb4 .5 G4 .5 Bb4 2
A4 1 G4 1 D4 2|r 4"""
BETWEEN_PIANO = """\
r 4|r 4|r 4|r 2.5 G5 .5 F5 .5 D5 .5
E5 1.5 G5 .5 E5 .5 C5 .5 A4 1|r .5 F5 .5 A5 .5 F5 .5 E5 2
r 4|r 2 D5 .5 F5 .5 G5 1
r 4|r 4|r 4|r 1 G5 .5 F5 .5 D5 .5 Bb4 .5 G4 1"""
UPSTAIRS = """\
C5 1 A4 .5 C5 .5 E5 2|D5 1 Bb4 1 C#5 1 E5 1
F5 2 E5 .5 D5 .5 A4 1|Bb4 1 C5 1 Eb5 1 r 1
D5 1.5 C5 .5 F5 2|Db5 1.5 Bb4 .5 G4 1 r 1
C5 1 E5 1 G5 2|F#5 1 D#5 1 A4 1 r 1"""
UPSTAIRS_HORN = """\
G4 3 r 1|G4 2 G4 1 r 1|A4 3 r 1|G4 2 A4 1 r 1
F4 3 r 1|F4 2 Db4 1 r 1|E4 3 r 1|D#4 2 C4 1 r 1"""
THIRD = """\
B3 1.5 E4 .5 F#4 2|r 1 D4 .5 B3 .5 G4 2
D4 1.5 G4 .5 A4 2|r 1 G4 .5 D4 .5 F#4 2
F#4 1.5 B4 .5 C#5 2|r 1 A4 .5 F#4 .5 D5 2
A4 1.5 D5 .5 E5 2|D5 1 Bb4 1 B4 1 r 1"""
THIRD_LEAD = """\
r 2.5 B4 .5 E5 .5 F#5 .5|r 4|r 2.5 D5 .5 F#5 .5 A5 .5|r 4
r 2.5 F#5 .5 B5 .5 A5 .5|r 4|r 2.5 E5 .5 F#5 .5 A5 .5|r 3 F#5 .5 E5 .5"""
SHAFT = """\
E4 1 G4 1 C5 2|A4 1 r 1 G4 .5 A4 .5 r 1
G4 1 Bb4 1 Eb5 2|C5 1 r 1 Bb4 .5 C5 .5 r 1
A#4 1 C#5 1 F#5 2|D#5 1 r 1 C#5 .5 D#5 .5 r 1
E5 1 D5 1 C5 1 A4 1|F#4 .5 A4 .5 B4 1 r 2"""
SHAFT_LEAD = "|".join(SHAFT.replace("\n", "|").split("|")[4:])
ALL_FLOORS = """\
E4 1.5 A4 .5 B4 2|r 1 G4 .5 E4 .5 A4 2
G4 1.5 C5 .5 D5 2|r 1 B4 .5 G4 .5 E5 2
B4 1.5 E5 .5 F#5 2|r 1 D5 .5 B4 .5 G4 2
D4 1.5 G4 .5 A4 2|r 1 F#4 .5 D4 .5 B4 2
F#4 1.5 B4 .5 C#5 2|r 1 A4 .5 F#4 .5 D5 2
A4 1.5 D5 .5 E5 2|r 1 C5 .5 A4 .5 F#4 2
C4 1.5 F4 .5 G4 2|r 1 E4 .5 C4 .5 A4 2
E4 1.5 A4 .5 B4 2|r 1 G4 .5 E4 .5 A4 2"""
ALL_FLOORS_LEAD = """\
r 4|r 3 E5 .5 D5 .5|r 4|r 3 G5 .5 F#5 .5
B4 1.5 E5 .5 F#5 2|r 1 D5 .5 B4 .5 G5 2
D5 1.5 G5 .5 A5 2|r 1 F#5 .5 D5 .5 B5 2
r 2.5 B4 .5 D5 .5 F#5 .5|r 4|r 2.5 D5 .5 E5 .5 A5 .5|r 3 A5 .5 G5 .5
C5 1.5 F5 .5 G5 2|r 1 E5 .5 C5 .5 A5 2
E5 1.5 A5 .5 B5 2|r 1 G5 .5 E5 .5 A5 2"""
TOP = """\
A5 1 G5 1 E5 1 C5 1|G5 1.5 E5 .5 D5 2
F5 1 E5 1 C5 1 A4 1|D5 1 B4 1 A4 2"""
TOP_HORN = """\
C5 1 A4 1 G4 1 E4 1|E4 1.5 G4 .5 G4 2
A4 1 G4 1 E4 1 F4 1|F#4 1 D4 1 E4 2"""
DOWN_LEAD = """\
B4 1 A4 .5 E4 .5 r 2|r 4|E5 1 D5 .5 A4 .5 r 2|r 4
D5 1 B4 .5 G4 .5 r 2|r 4|E5 1 C5 .5 G4 .5 r 2|r 4"""
DOWN_HORN = """\
r 4|G4 1 F4 .5 C4 .5 r 2|r 4|A4 1 F4 .5 D4 .5 r 2
r 4|G4 1 E4 .5 B3 .5 r 2|r 4|E4 1 D4 .5 A3 .5 r 2"""
# the last time the door opens and nobody gets in
END = """\
E4 1.5 A4 .5 B4 2|r 1 D5 .5 B4 .5 G4 2|r 4|r 4
E4 1.5 A4 .5 r 2|r 4|r 4|r 4"""
LEADS = {
    "opening": FAR,
    "theme": THEME,
    "second floor": SECOND,
    "corridor": CORRIDOR,
    "lift": LIFT,
    "solo": SOLO,
    "solo moves": SOLO_MOVES,
    "between": BETWEEN,
    "upstairs": UPSTAIRS,
    "third floor": THIRD,
    "shaft": SHAFT,
    "all floors": ALL_FLOORS,
    "top": TOP,
    "end": END,
}

SUNG = Touch(1, 3, -0.1, 0.009)
HELD = Touch(0.97, 1, -0.12, 0.009)
SHORT = Touch(0.62, 3, 0, 0.004)
BRIEF = Touch(0.85, 2, 0, 0.005)
RINGING = Touch(1.1, 3, 0, 0.009)
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("horn", "opening", 0, FAR, 62, SUNG),
    ("horn", "theme", 0, THEME, 80, SUNG),
    ("lead", "theme", 4, JOINS, 70, PLAIN),
    ("brass", "theme", 7, MOTIF, 58, BRIEF),
    ("lead", "second floor", 0, SECOND, 82, PLAIN),
    ("horn", "second floor", 0, SECOND_HORN, 58, HELD),
    ("lead", "corridor", 0, CORRIDOR, 84, SHORT),
    ("horn", "corridor", 0, CORRIDOR_HORN, 72, SUNG),
    ("lead", "lift", 0, LIFT, 82, PLAIN),
    ("horn", "lift", 0, LIFT_HORN, 52, HELD),
    ("lead", "solo", 0, SOLO, 86, Touch(0.9, 4, 0, 0.008)),
    ("horn", "solo", 0, MOTIF_BELOW, 52, HELD),
    ("lead", "solo moves", 0, SOLO_MOVES, 86, Touch(0.9, 4, 0, 0.008)),
    ("horn", "between", 0, BETWEEN, 72, SUNG),
    ("piano", "between", 0, BETWEEN_PIANO, 78, RINGING),
    ("lead", "upstairs", 0, UPSTAIRS, 80, PLAIN),
    ("horn", "upstairs", 0, UPSTAIRS_HORN, 56, HELD),
    ("horn", "third floor", 0, THIRD, 80, SUNG),
    ("lead", "third floor", 0, THIRD_LEAD, 72, SHORT),
    ("bass", "third floor", 2, "G2 2 A2 2|B2 2 D3 2", 86, Touch(0.95)),
    ("horn", "shaft", 0, SHAFT, 78, SUNG),
    ("lead", "shaft", 4, SHAFT_LEAD, 68, PLAIN),
    ("horn", "all floors", 0, ALL_FLOORS, 80, SUNG),
    ("lead", "all floors", 0, ALL_FLOORS_LEAD, 76, PLAIN),
    ("lead", "top", 0, TOP, 80, PLAIN),
    ("horn", "top", 0, TOP_HORN, 72, SUNG),
    ("lead", "way down", 0, DOWN_LEAD, 74, PLAIN),
    ("horn", "way down", 0, DOWN_HORN, 74, SUNG),
    ("horn", "end", 0, END, 66, SUNG),
]


class Chords(NamedTuple):
    """The chords of a bar: their strokes, or the turns of broken ones."""

    hits: list[Hit]
    bottom: int
    broken: str = ""


def _pulse(beats: list[float], bottom: int, softer: float = 0) -> Chords:
    """Short chords, the strong ones three and three and two eighths apart."""
    hits = [Hit(at, 0.4, (82 if at in {0, 1.5, 3} else 60) - softer) for at in beats]
    return Chords(hits, bottom)


SILENT = Chords([], 57)
EIGHTHS = [number / 2 for number in range(8)]
OFF_BEATS = [0.5, 1.5, 2.5, 3.5]
THREES: list[float] = [0, 1.5, 3]
QUARTERS: list[float] = [0, 1, 2, 3]
UPWARDS, ONWARDS = "0.1.2.3.4.3.2.1.", "2.3.4.5.6.5.4.3."
PIANO: dict[str, list[Chords]] = {
    "opening": [_pulse(EIGHTHS, 57, 12)] * 4 + [_pulse(EIGHTHS, 57, 8)] * 4,
    "theme": [_pulse(EIGHTHS, 57)],
    "second floor": [_pulse(OFF_BEATS, 62), _pulse([0.5, 1.5, 3.5], 62)],
    "corridor": [SILENT],
    "lift": [Chords([], 57, UPWARDS), Chords([], 57, ONWARDS)],
    "solo": [SILENT] * 4 + [_pulse([1.5, 3.5], 60), _pulse([0.5, 3], 60)] * 2,
    "solo moves": [_pulse([0, 1.5], 60), _pulse([0.5, 2.5, 3.5], 60)],
    "between": [
        Chords([Hit(0, 2.4, 64), Hit(2.5, 1.4, 54)], 52),
        Chords([Hit(0, 3.8, 62)], 52),
    ],
    "upstairs": [Chords([Hit(0, 1.8, 62), Hit(2, 1.8, 60)], 55)],
    "third floor": [SILENT] * 4 + [_pulse(THREES, 64)] * 4,
    "shaft": [_pulse(QUARTERS, bottom) for bottom in (57, 57, 60, 60)]
    + [_pulse(EIGHTHS, bottom) for bottom in (62, 62, 64, 64)],
    "all floors": [_pulse(EIGHTHS, 57), _pulse(THREES, 57)] * 4
    + [_pulse(OFF_BEATS, 60), _pulse([0.5, 1.5, 3.5], 60)] * 2
    + [Chords([], 57, UPWARDS)] * 2
    + [_pulse(EIGHTHS, 60)] * 2,
    "top": [_pulse(QUARTERS, 60)],
    "way down": [_pulse([0, 1.5], 57, 6)],
    "end": [
        _pulse(EIGHTHS, 57, 10),
        _pulse(EIGHTHS[:7], 57, 12),
        _pulse([0, 0.5, 1.5, 2, 3], 57, 14),
        _pulse([0, 1.5, 2, 3], 57, 15),
        _pulse(THREES, 57, 16),
        Chords([Hit(0, 1.3, 62), Hit(1.5, 2.4, 58)], 57),
        Chords([Hit(0, 3.8, 60)], 57),
        SILENT,
    ],
}
ANSWER = Chords([Hit(3, 0.3, 54), Hit(3.5, 0.45, 60)], 57)
RIFF = Chords([Hit(at, 0.22, 50 + 8 * (at in {0, 1.5, 3})) for at in EIGHTHS[:7]], 55)
RIFF_ENDS = Chords([Hit(0, 0.22, 58), Hit(0.5, 0.22, 50)], 55)
LONG = Chords([Hit(0, 3.6, 34)], 55)
PUSHED = Chords([Hit(1.5, 0.3, 54), Hit(2, 0.7, 58)], 57)
HORNS: dict[str, list[Chords]] = {
    "theme": [SILENT, ANSWER, SILENT, ANSWER, SILENT, ANSWER, SILENT, SILENT],
    "second floor": [SILENT, PUSHED._replace(hits=[Hit(0, 0.4, 56)])],
    "corridor": [RIFF, RIFF_ENDS],
    "lift": [LONG],
    "solo": [SILENT] * 7 + [ANSWER],
    "solo moves": [SILENT, PUSHED],
    "upstairs": [Chords([Hit(0, 1.7, 36), Hit(2, 1.7, 36)], 55)],
    "third floor": [SILENT, ANSWER],
    "shaft": [SILENT, PUSHED] * 3 + [LONG, ANSWER],
    "all floors": [SILENT, ANSWER, SILENT, PUSHED],
    "top": [Chords([Hit(0, 1.4, 50), Hit(1.5, 0.4, 56)], 57), ANSWER],
}

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[list[Hit], list[int]]


def _figure(beats: list[float], above: list[int], length: float = 0.4) -> Figure:
    hits = [Hit(at, length, 88 if at in {0, 1.5, 3} else 72) for at in beats]
    return hits, above


NONE: Figure = ([], [])
DRIVE = [
    _figure(EIGHTHS, [0, 0, 0, 12, 0, 0, 7, 12]),
    _figure(EIGHTHS, [0, 0, 0, 12, 0, 0, 7, LEADING]),
]
JUMPS = [
    _figure(EIGHTHS, [0, 0, 12, 0, 0, 12, 0, 7]),
    _figure(EIGHTHS, [0, 0, 12, 0, 7, 0, 12, LEADING]),
]
CORNERS = [
    _figure([0, 0.75, 1.5, 2.5, 3, 3.5], [0, 0, 12, 0, 7, 12]),
    _figure([0, 0.75, 1.5, 2.5, 3.5], [0, 0, 12, 7, LEADING]),
]
LEAPS = [
    _figure([0, 1.5, 2, 3, 3.5], [0, 0, 12, 7, 0], 0.45),
    _figure([0, 1.5, 2, 3, 3.5], [0, 7, 12, 7, LEADING], 0.45),
]
STROLL = [
    _figure([0, 0.5, 1.5, 2.5, 3, 3.5], [0, 12, 0, 7, 0, 10]),
    _figure([0, 0.5, 1.5, 2.5, 3, 3.5], [0, 12, 7, 0, 7, LEADING]),
]
HALF_SPEED: list[Figure] = [
    ([Hit(0, 1.7, 88), Hit(2, 1.3, 78), Hit(3.5, 0.4, 70)], [0, 0, LEADING])
]
ONCE = _figure([0, 1.5], [0, 0], 0.9)
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [ONCE, ONCE, *DRIVE],
    "theme": DRIVE,
    "second floor": JUMPS,
    "corridor": CORNERS,
    "lift": LEAPS,
    "solo": STROLL,
    "solo moves": [*STROLL, *JUMPS] * 2,
    "between": [NONE],
    "upstairs": HALF_SPEED,
    "third floor": [*CORNERS, NONE, NONE, *DRIVE, DRIVE[0], HALF_SPEED[0]],
    "shaft": [_figure(QUARTERS, [0, 0, 0, 0])] * 4 + DRIVE * 2,
    "all floors": [*DRIVE, *JUMPS],
    "top": LEAPS,
    "way down": [*DRIVE] * 2 + [ONCE] * 3 + [_figure([0], [0], 1.8)],
    "end": [NONE],
}
LOWEST_BASS = 31

# Drums in sixteenths, see score.steps()
MOTORIK = {
    "kick": ["x.x...x.x.x.....", "x.x...x.x.x...o."],
    "snare": ["....x.......x..."],
    "hat": ["x.o.x.o.x.o.x.o."],
}
DRUMS: Patterns = {
    "theme": MOTORIK,
    "second floor": MOTORIK | {"hat": ["..x...x...x...x.", "..x...x...x.o.x."]},
    "corridor": {
        "kick": ["x..x..x...x.....", "x..x..x...x...o."],
        "rim": ["....x..o....x...", "....x..o.o..x..o"],
        "hat": ["o.o.o.o.o.o.o.o."],
    },
    "lift": {
        "kick": ["x.....x.x.x.....", "x.....x.x.....x."],
        "snare": ["....x.......x..."],
        "hat": ["x.oox.o.x.oox.o."],
    },
    "solo": {
        "kick": ["x.x...x.x.x....."],
        "rim": ["....x.......x...", "....x.......x..o"],
        "hat": ["x.o.x.o.x.o.x.o.", "x.o.x.o.x.oox.o."],
    },
    "solo moves": MOTORIK | {"hat": ["x.oox.o.x.oox.o.", "x.oox.o.x.o.x.oo"]},
    "upstairs": {
        "kick": ["x.........x.....", "x......o..x....."],
        "snare": ["........x......."],
        "hat": ["o...o...o...o...", "o...o...o...o.o."],
    },
    "third floor": MOTORIK | {"rim": [".......o.o......", ".......o.o.....o"]},
    "shaft": {
        "kick": ["x...x...x...x..."],
        "snare": ["............x..."],
        "hat": ["..o...o...o...o."],
    },
    "all floors": MOTORIK
    | {
        "hat": ["x.o.x.o.x.o.x.o.", "x.oox.o.x.oox.o."],
        "rim": ["", ".......o.o......"],
    },
    "top": MOTORIK | {"hat": ["x.oox.o.x.oox.o."]},
}
FILLS: Fills = {
    ("opening", 4): {"kick": "o.......o......."},
    ("opening", 5): {"kick": "o.......o.......", "hat": "..o...o...o...o."},
    ("opening", 6): {"kick": "x.x...x.x.x.....", "hat": "x.o.x.o.x.o.x.o."},
    ("opening", 7): {"kick": "x.x...x.x.......", "snare": "............x.oo"},
    ("theme", 7): {"snare": "....x.......x.go"},
    ("second floor", 7): {"kick": "x.x...x.........", "snare": "....x.....g.x..."},
    ("corridor", 7): {"kick": "x..x..x.........", "snare": "............x.x."},
    ("lift", 7): {"kick": "x.....x.x.......", "snare": "....x.....g.x.oo"},
    ("solo", 7): {"snare": "............x.go"},
    ("solo moves", 6): {"kick": "x.......x.......", "hat": "x.o.x.o.x.o....."},
    ("solo moves", 7): {"kick": "x...............", "snare": "", "hat": "o......."},
    ("upstairs", 7): {"kick": "x.......x.....x.", "snare": "........x...x.oo"},
    ("third floor", 7): {"kick": "x.......x.......", "snare": "....x.......x..."},
    ("shaft", 6): {"kick": "x.x.x.x.x.x.x.x.", "snare": "....x.......x..."},
    ("shaft", 7): {"kick": "x.......", "snare": "....x.....g.x.oo", "hat": "o......."},
    ("all floors", 7): {"snare": "....x.......x.go"},
    ("all floors", 15): {"snare": "....x.....g.x.oo"},
    ("top", 3): {"kick": "x.x...x.........", "snare": "....x..........."},
    ("way down", 0): {name: bars[0] for name, bars in MOTORIK.items()},
    ("way down", 1): {name: bars[0] for name, bars in MOTORIK.items()},
    ("way down", 2): {"kick": "x.x...x.x.x.....", "hat": "x.o.x.o.x.o.x.o."},
    ("way down", 3): {"kick": "x.x...x.x.......", "hat": "..o...o...o...o."},
    ("way down", 4): {"kick": "o.......o.......", "hat": "..o...o...o...o."},
    ("way down", 5): {"kick": "o.......o......."},
    ("way down", 6): {"kick": "o..............."},
}
LAST_CHORD = ("A2", "E3", "A3", "D4", "G4")


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=4040)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        for part, players in (("piano", PIANO), ("brass", HORNS)):
            bars = players.get(section, [SILENT])
            strike(band, part, bar, bars[number % len(bars)])
        rhythm, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, rhythm, above, LOWEST_BASS)
    for name in LAST_CHORD:
        stroke = Stroke((len(score.bars) - 1) * BEATS, 6, pitch(name), 64)
        score.note("piano", stroke, 0.006)
    drums(score, DRUMS, FILLS)
    return score


def strike(band: Band, part: str, bar: int, chords: Chords) -> None:
    """Plays the chords of a bar."""
    band.chords(part, bar, chords.hits, chords.bottom)
    band.gears(part, bar, chords.broken, chords.bottom, held=0.6)


MIX = Mix(
    tracks={
        "horn": Track(sampled("horn", HORN), -18.5, room=0.35, low=110, width=0.7),
        "lead": Track(
            palette.LEAD,
            -18.5,
            room=0.25,
            low=200,
            width=0.8,
            opening=((23, 1), (24, 0.7), (32, 1), (40, 1), (56, 1.3), (57, 1)),
        ),
        "brass": Track(
            sampled("brass", BRASS), -24.5, room=0.3, low=150, width=0.9, high=6000
        ),
        "piano": Track(
            sampled("piano", GRAND_PIANO),
            -22,
            room=0.18,
            duck=0.15,
            low=130,
            high=7000,
        ),
        "bass": Track(
            sampled("bass", FINGER_BASS),
            -21.5,
            duck=0.25,
            low=38,
            width=0.3,
            high=3000,
        ),
        "kick": Track(Kick(0.35, 0.13), -22.5),
        "snare": Track(Snare(1.5, 5000), -26.5, room=0.25, low=170, high=6000),
        "rim": palette.KIT["rim"]._replace(level=-30),
        "hat": Track(Hat(0.02, 9000), -36.5, low=4000, pan=0.18),
    },
    gains=(
        (0, 3),
        (3.5, 3),
        (8, 0),
        (56, 0),
        (57, 1.5),
        (67, 1.5),
        (68, 0),
        (112, 0),
        (120, 3),
        (124, 3),
        (128, 1.5),
    ),
    room=1.8,
)

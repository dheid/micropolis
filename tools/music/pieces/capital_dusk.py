"""The capital at dusk "Quorum": G major and E flat major, 120 BPM, 132 bars.

Big band swing after office hours. The hall fills, soon there are enough people for a
decision, and the decision is that nobody goes home. The theme is three notes that slip
down by semitones and then a leap. The piano says it in few words, and the sections, a
row of tenor saxophones and the brass, answer in close chords. Bars from 1:

- 1-8 opening: the piano and an empty hall, then the bass and the first saxophones
- 9-24 the theme on the piano, the saxophones in its rests
- 25-32 the saxophones among themselves, short strokes of the brass
- 33-40 the theme low on one saxophone over a bass in two, the piano answers
- 41-48 the brass goes on while the bass slips down by semitones
- 49-64 solo of the piano, from bar 57 over long notes of the saxophone
- 65-72 E flat major: a long line of one saxophone, half the beat
- 73-80 the brass takes it over, higher, and leads it back
- 81-92 only the bass walks on, the piano drops the theme in pieces
- 93-100 riffs: the saxophones begin one, the brass puts a second one on top
- 101-108 all sections together, the highest point
- 109-120 the last theme in block chords of the piano, and four bars more
- 121-132 end: one row after the other falls silent, the piano turns off the light

The leitmotif G A B D, hidden: one note in each bar of the low saxophone below the solo
in bars 57-60 (disguise 2) and backwards in the saxophone in bars 121-124 (6).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import sampled
from score import (
    BEATS,
    SHARP_NAMES,
    Instrument,
    Score,
    SoftKeys,
    Touch,
    melody,
    pitch,
)
from studio import Mix, Track

TITLE = "Quorum"
TEMPO = 120
SLOWEST = 88  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.14
PIANO, BRASS, TENOR, ACOUSTIC_BASS = 0, 61, 66, 32  # programs
JAZZ_KIT = 32
KEYS = {"kick": 35, "snare": 38, "rim": 37, "pedal": 44, "ride": 51, "cymbal": 57}

FORM = [
    ("opening", "Gadd6|Gadd6|Em7|Em7|Am7|Ab9|Gadd6 E9|Am7 D9"),
    ("theme", "Gadd6|E9|Am7|D9|Bm7|E9|Am7 D9|Gadd6 D9"),
    ("theme goes on", "Gadd6|E9|Cmaj7|Cm69|Gadd6/D|E9|A9 D9|Gadd6"),
    ("saxophones", "Cmaj7|C#m7b5|Bm7|E9|Am7|Cm69|Gadd6 E9|Am7 D9"),
    ("low theme", "Gadd6|Dm7 G9|Cmaj7|F9|Bm7|E9|Am7|D9"),
    ("brass", "Cmaj7|Cm69|Bm7|Bbmaj7|Am7|Ab9|Gadd6 Eb9|Am7 D9"),
    ("solo", "Gadd6|E9|Am7|D9|Bm7|E9|Am7 D9|Gadd6 G9"),
    ("solo goes on", "Gadd6|A9|Bm7|E9|Cadd6 C#m7b5|Gadd6/D E9|Am7 Ab9|Gadd6 Bb9"),
    ("middle", "Ebmaj7|Cm7|Fm9|Bb9|Gm7|F#maj7|Fm7|Bb9"),
    ("middle goes on", "Ebadd6|Cm7|Abmaj7|Abm6|Gm7|C9|Am7|D9"),
    ("alone", "Gadd6|Gadd6|C9|C9|Gadd6|E9|A9|A9|Cm69|Cm69|Gadd6/D|D9"),
    ("riffs", "Gadd6|G9|C9|C#m7b5|Gadd6/D|E9|Am7|D9"),
    ("together", "Gadd6|G9|Cadd6|Cm69|Bm7 E9|Am7 D9|Bm7 E9|Am7 Ab9"),
    (
        "last",
        "Gadd6|E9|Am7|D9|Bm7|E9|Am7 D9|Bm7 E9|Am7|Cm69|Bm7 E9|Am7 D9",
    ),
    (
        "end",
        ("Gadd6|Em7|Am7|Gadd6|Cmaj7|Cm69|Gadd6/D|D9sus|Gadd6|Em7|A9sus|Gadd6"),
    ),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 1 D4 .5 G4 .5 E5 1 r 1|r 2.5 B4 .5 r 1
r 1 D4 .5 A4 .5 G5 1 r 1|r 2.5 E5 .5 r 1
r 1 E4 .5 G4 .5 C5 1 r 1|r 2.5 Bb4 .5 r 1
B4 .5 D5 .5 r 1 D5 .5 B4 .5 r 1|C5 1 r 3"""
THEME = """\
E5 .5 Eb5 .5 D5 1 r .5 A4 .5 B4 1|r 1 G#4 .5 B4 .5 r 2
D5 .5 Db5 .5 C5 1 r .5 G4 .5 A4 1|r 1 F#4 .5 A4 .5 r 2
C#5 .5 C5 .5 B4 1 r .5 F#4 .5 A4 1|r 1 G#4 .5 B4 .5 D5 1 r 1
G5 .5 E5 .5 C5 .5 B4 .5 C5 .5 A4 .5 F#4 1|G4 1.5 r 2.5"""
THEME_ANSWERS = """\
r 4|r 2.5 B3 .5 D4 .5 E4 .5
r 4|r 2.5 A3 .5 C4 .5 E4 .5
r 4|r 3 D4 .5 B3 .5
r 4|r 2 E4 .5 C4 .5 A3 1"""
THEME_GOES_ON = """\
E5 .5 Eb5 .5 D5 1 r .5 A4 .5 B4 1|r 1 G#4 .5 B4 .5 D5 1 r 1
D5 .5 Db5 .5 C5 1 r .5 G4 .5 B4 1|r 1 Eb5 .5 C5 .5 A4 1 r 1
B4 .5 D5 .5 G5 1 r .5 E5 .5 D5 1|G#4 .5 B4 .5 C#5 .5 B4 .5 G#4 1 r 1
C#5 .5 B4 .5 A4 .5 G4 .5 F#4 .5 A4 .5 C5 1|B4 .5 G4 1.5 r 2"""
GOES_ON_ANSWERS = """\
r 4|r 3 E4 .5 D4 .5
r 4|r 3 D4 .5 C4 .5
r 4|r 3 C#4 .5 D4 .5
r 4|r 2 B3 .5 C4 .5 C#4 .5 D4 .5"""
SAXOPHONES = """\
E4 .5 D4 .5 B3 .5 D4 .5 E4 1 r 1|r .5 E4 .5 C#4 .5 B3 .5 G3 1 r 1
D4 .5 C#4 .5 A3 .5 C#4 .5 D4 1 r 1|r .5 D4 .5 B3 .5 G#3 .5 F#3 1 r 1
C4 .5 B3 .5 G3 .5 B3 .5 C4 1 E4 1|Eb4 1.5 C4 .5 A3 1 r 1
B3 .5 D4 .5 E4 .5 D4 .5 B3 1 G#3 1|A3 1 C4 1 r 2"""
LOW_THEME = """\
E4 .5 Eb4 .5 D4 1 r .5 A3 .5 B3 1|r 1 A3 .5 C4 .5 B3 1 r 1
E4 .5 D#4 .5 D4 1 r .5 G3 .5 B3 1|r 1 A3 .5 C4 .5 Eb4 1 r 1
C#4 .5 C4 .5 B3 1 r .5 F#3 .5 A3 1|r 1 G#3 .5 B3 .5 D4 1 r 1
C4 .5 E4 .5 D4 .5 C4 .5 B3 .5 A3 .5 G3 1|F#3 1.5 r 2.5"""
LOW_THEME_PIANO = """\
r 4|r 3 D5 .5 F5 .5
r 4|r 3 G5 .5 Eb5 .5
r 4|r 3 F#5 .5 D5 .5
r 4|r 1.5 A4 .5 C5 .5 E5 .5 F#5 1"""
BRASS_LINE = """\
B4 1.5 G4 .5 E4 1 r 1|A4 1.5 G4 .5 Eb4 1 r 1
A4 1.5 F#4 .5 D4 1 r 1|F4 .5 A4 .5 D5 1 C5 1 r 1
C5 1.5 G4 .5 E4 1 r 1|Bb4 1.5 F#4 .5 Eb4 1 r 1
D4 .5 G4 .5 B4 1 Bb4 .5 G4 .5 F4 1|E4 1 G4 .5 C5 .5 F#4 1 r 1"""
BRASS_PIANO = """\
r 3 D5 .5 B4 .5|r 3 C5 .5 G4 .5
r 3 F#5 .5 E5 .5|r 3 F5 .5 D5 .5
r 3 G5 .5 E5 .5|r 3 Eb5 .5 C5 .5
r 4|r 3 E5 .5 Eb5 .5"""
SOLO = """\
r 1 D5 .5 Bb4 .25 B4 .25 r .5 G4 .5 E4 1|r .5 B4 .5 G#4 .5 D5 .5 C#5 .5 B4 .5 r 1
C5 .5 E5 .5 r .5 B5 .5 A5 1 G5 .5 E5 .5|F#5 .5 E5 .5 C5 .5 A4 .5 r 2
r .5 F#5 .5 A5 .5 F#5 .5 E5 .25 F5 .25 F#5 .5 D5 .5 B4 .5|\
G#4 1 r 1 B4 .5 C#5 .5 D5 .5 G#5 .5
G5 1.5 E5 .5 Eb5 .5 D5 .5 C5 .5 A4 .5|B4 1 r 1 F5 .5 D5 .5 B4 1"""
SOLO_GOES_ON = """\
E5 .25 Eb5 .25 D5 .5 B4 .5 D5 .5 G5 1 r 1|r .5 C#5 .5 E5 .5 G5 .5 B5 .5 A5 .5 F#5 1
A5 .5 F#5 .5 D5 .5 C#5 .5 B4 1 r 1|r 1.5 G#4 .5 B4 .5 D5 .5 F#5 1
E5 .5 G5 .5 B5 1 E5 .5 G5 .5 C#5 1|D5 1 r 1 B4 .5 G#4 .5 F#4 .5 E4 .5
C5 .5 E5 .5 G5 .5 E5 .5 Eb5 .5 C5 .5 Bb4 .5 F#4 .5|G4 1 B4 .5 D5 .5 r 2"""
MIDDLE = """\
Bb3 1 G3 1 D4 2|C4 1.5 Bb3 .5 G3 1 r 1
Ab3 1 C4 1 Eb4 2|D4 1.5 C4 .5 Ab3 1 r 1
Bb3 1 D4 1 F4 1.5 D4 .5|C#4 1.5 Bb3 .5 F3 1 r 1
C4 1 Ab3 1 F3 2|F3 1.5 r 2.5"""
MIDDLE_GOES_ON = """\
G4 1 Bb4 1 D5 2|C5 1.5 Bb4 .5 G4 1 r 1
Ab4 1 C5 1 Eb5 2|B4 1.5 Ab4 .5 F4 1 r 1
Bb4 1 A4 .5 Bb4 .5 D5 1 F5 1|E5 1.5 D5 .5 Bb4 1 r 1
C5 1 B4 .5 C5 .5 E5 1 G5 1|F#5 1.5 E5 .5 C5 1 r 1"""
ALONE = """\
r 2 E5 .5 Eb5 .5 D5 1|r 4
r 2 D5 .5 Db5 .5 C5 1|r 3.5 G4 .5
B4 1 r 3|r 1 G#4 .5 B4 .5 r 2
r 2 C#5 .5 C5 .5 B4 1|r 1.5 G4 .5 A4 1 r 1
r 2 Eb5 .5 D5 .5 C5 1|r 1 A4 .5 G4 .5 Eb4 1 r 1
r 2 B4 .5 A4 .5 G4 1|r 1 F#4 .5 A4 .5 C5 .5 E5 .5 r 1"""
RIFF = """\
B3 .5 D4 .5 r .5 B3 1 G3 .5 r 1|B3 .5 D4 .5 r .5 D4 1 B3 .5 r 1
C4 .5 D4 .5 r .5 C4 1 Bb3 .5 r 1|B3 .5 C#4 .5 r .5 E4 1 G3 .5 r 1
B3 .5 D4 .5 r .5 B3 1 G3 .5 r 1|B3 .5 D4 .5 r .5 G#3 1 B3 .5 r 1
C4 .5 E4 .5 r .5 C4 1 A3 .5 r 1|C4 1 A3 1 F#3 1 r 1"""
SECOND_RIFF = """\
r 4|r 4
r 4|r 4
r 3 E5 .5 D5 .5|r 3 D5 .5 B4 .5
r 3 E5 .5 C5 .5|r 1 F#4 1 A4 1 C5 1"""
TOGETHER = """\
r .5 D5 .5 r .5 E5 1 D5 .5 B4 1|r .5 D5 .5 r .5 F5 1 D5 .5 B4 1
r .5 E5 .5 r .5 G5 1 E5 .5 B4 1|r .5 Eb5 .5 r .5 G5 1 Eb5 .5 C5 1
D5 1 A4 .5 B4 .5 r .5 G#4 .5 B4 1|C5 1 G4 .5 A4 .5 r .5 F#4 .5 A4 1
F#5 1 D5 .5 A4 .5 G#4 1 B4 1|C5 .5 E5 .5 G5 1 F#5 1 r 1"""
TOGETHER_LOW = """\
B3 1 G3 .5 B3 1 r 1.5|B3 1 F3 .5 B3 1 r 1.5
B3 1 E3 .5 B3 1 r 1.5|C4 1 G3 .5 C4 1 r 1.5
r .5 D4 .5 r .5 D4 1 B3 .5 r 1|r .5 C4 .5 r .5 C4 1 A3 .5 r 1
r .5 D4 .5 r .5 D4 1 B3 .5 r 1|C4 1 A3 1 C4 1 r 1"""
LAST = """\
E5 .5 Eb5 .5 D5 1 r .5 A4 .5 B4 1|r 1 G#4 .5 B4 .5 D5 .5 B4 .5 r 1
D5 .5 Db5 .5 C5 1 r .5 G4 .5 A4 1|r 1 F#4 .5 A4 .5 C5 .5 A4 .5 r 1
C#5 .5 C5 .5 B4 1 r .5 F#4 .5 A4 1|r 1 G#4 .5 B4 .5 D5 1 r 1
G5 .5 E5 .5 C5 .5 B4 .5 C5 .5 A4 .5 F#4 1|B4 .5 D5 .5 A5 1 G#5 .5 E5 .5 D5 1
C5 .5 E5 .5 G5 1 r .5 E5 .5 C5 1|Eb5 .5 G5 .5 A5 1 r .5 G5 .5 Eb5 1
D5 .5 F#5 .5 A5 .5 F#5 .5 G#5 1 E5 1|C5 .5 B4 .5 A4 .5 G4 .5 F#4 1 r 1"""
LAST_ANSWERS = """\
r 4|r 3 D4 .5 E4 .5
r 4|r 3 C4 .5 E4 .5
r 4|r 3 E4 .5 D4 .5
r 4|r 4
r 2 C4 .5 E4 .5 r 1|r 2 C4 .5 Eb4 .5 r 1
r 4|r 3 D4 .5 C4 .5"""
END = """\
E5 .5 Eb5 .5 D5 1 r 2|r 4
D5 .5 Db5 .5 C5 1 r 2|r 4
r 4|r 4
B4 .5 D5 .5 G5 1 r .5 E5 .5 D5 1|r 1 G4 .5 A4 .5 C5 1 r 1
r 1 D4 .5 G4 .5 E5 1 r 1|r 2.5 B4 .5 r 1
r 1 D4 .5 A4 .5 G5 1 r 1|D5 4"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "saxophones": SAXOPHONES,
    "low theme": LOW_THEME,
    "brass": BRASS_LINE,
    "solo": SOLO,
    "solo goes on": SOLO_GOES_ON,
    "middle": MIDDLE,
    "middle goes on": MIDDLE_GOES_ON,
    "alone": ALONE,
    "riffs": RIFF,
    "together": TOGETHER,
    "last": LAST,
    "end": END,
}

SWUNG = Touch(0.85, 4, 0, 0.006)
BLOWN = Touch(0.85, 3, 0, 0.006)
SUNG = Touch(0.98, 2, -0.05, 0.01)
# Who plays what: part, section, melody, velocity, touch, voices of a section in close
# chords
PLAYED = [
    ("piano", "opening", OPENING, 66, SWUNG, 1),
    (
        "saxophones",
        "opening",
        "r 4|r 4|r 4|r 4|r 4|r 4|r 4|r 2 A3 .5 B3 .5 C4 .5 D4 .5",
        52,
        BLOWN,
        3,
    ),
    ("piano", "theme", THEME, 80, SWUNG, 1),
    ("saxophones", "theme", THEME_ANSWERS, 62, BLOWN, 3),
    ("piano", "theme goes on", THEME_GOES_ON, 82, SWUNG, 1),
    ("saxophones", "theme goes on", GOES_ON_ANSWERS, 62, BLOWN, 3),
    ("saxophones", "saxophones", SAXOPHONES, 62, BLOWN, 4),
    ("saxophone", "low theme", LOW_THEME, 62, BLOWN, 1),
    ("piano", "low theme", LOW_THEME_PIANO, 70, SWUNG, 2),
    ("brass", "brass", BRASS_LINE, 58, SUNG, 3),
    ("piano", "brass", BRASS_PIANO, 68, SWUNG, 2),
    ("piano", "solo", SOLO, 82, SWUNG, 1),
    ("piano", "solo goes on", SOLO_GOES_ON, 86, SWUNG, 1),
    (
        "low saxophone",
        "solo goes on",
        "G3 4|A3 4|B3 4|D4 3 r 1|C4 2 B3 2|B3 2 B3 2|C4 2 C4 2|B3 1.5 r 2.5",
        58,
        SUNG,
        1,
    ),
    ("saxophone", "middle", MIDDLE, 62, SUNG, 1),
    ("brass", "middle goes on", MIDDLE_GOES_ON, 60, SUNG, 3),
    ("piano", "alone", ALONE, 70, SWUNG, 1),
    ("saxophones", "riffs", RIFF, 60, BLOWN, 3),
    ("brass", "riffs", SECOND_RIFF, 58, BLOWN, 3),
    ("brass", "together", TOGETHER, 63, BLOWN, 4),
    ("saxophones", "together", TOGETHER_LOW, 60, BLOWN, 2),
    ("piano", "last", LAST, 82, SWUNG, 4),
    ("saxophones", "last", LAST_ANSWERS, 64, BLOWN, 3),
    ("piano", "end", END, 70, SWUNG, 1),
    ("low saxophone", "end", "D4 4|B3 4|A3 4|G3 3 r 1", 60, SUNG, 1),
    (
        "brass",
        "end",
        "r 4|r 4|r 4|r 4|B4 1.5 G4 .5 E4 1 r 1|A4 1.5 G4 .5 Eb4 1 r 1",
        46,
        SUNG,
        3,
    ),
    ("left", "end", "|".join(["r 4"] * 11) + "|G2 4", 62, SUNG, 1),
    ("left", "end", "|".join(["r 4"] * 11) + "|B3 4", 60, SUNG, 1),
    ("left", "end", "|".join(["r 4"] * 11) + "|G4 4", 60, SUNG, 1),
]
# Some samples are up to 8 dB softer than their neighbors
PIANO_KEYS = (SoftKeys(63, 66, 1.25), SoftKeys(71, 74, 1.1), SoftKeys(75, 84, 1.18))
TENOR_KEYS = (SoftKeys(64, 65, 1.12), SoftKeys(66, 67, 1.2))
EVEN = {
    "piano": PIANO_KEYS,
    "left": (SoftKeys(63, 66, 1.4), SoftKeys(71, 74, 1.1)),
    "saxophone": TENOR_KEYS,
    "saxophones": TENOR_KEYS,
}

Rhythm = list[Hit]
# The left hand of the piano, by section, for bars that come in turn: few words
CHARLESTON: Rhythm = [Hit(0, 0.6, 62), Hit(1.5, 0.3, 58)]
LATE: Rhythm = [Hit(1.5, 0.3, 58), Hit(3, 0.3, 54)]
HELPING: Rhythm = [Hit(0, 0.6, 56), Hit(2.5, 0.3, 50)]
LEFT: dict[str, list[Rhythm]] = {
    "opening": [CHARLESTON, HELPING],
    "theme": [LATE, CHARLESTON],
    "theme goes on": [LATE, CHARLESTON],
    "saxophones": [[], [Hit(2.5, 0.3, 58)]],
    "low theme": [[Hit(1.5, 0.3, 54)], []],
    "solo": [CHARLESTON, LATE],
    "solo goes on": [[Hit(0, 0.4, 60), Hit(2.5, 0.4, 60)], LATE],
    "middle": [[Hit(0, 1.8, 54), Hit(2.5, 1.2, 50)], [Hit(1, 2.8, 52)]],
    "middle goes on": [[Hit(0, 1.8, 54), Hit(2.5, 1.2, 50)], [Hit(1, 2.8, 52)]],
    "alone": [[], [Hit(1.5, 0.3, 50)]],
    "riffs": [[], LATE],
    "together": [[Hit(0, 0.4, 64), Hit(2.5, 0.4, 64)]],
    "end": [CHARLESTON, LATE] * 3
    + [CHARLESTON, [Hit(0, 0.8, 56)]]
    + [CHARLESTON, HELPING, [Hit(0, 1.5, 52)], []],
}
LOWEST_CHORD = 53
# Short strokes of the brass behind the others
STROKES: dict[str, list[Rhythm]] = {
    "theme goes on": [[]] * 5 + [[Hit(3, 0.3, 52)], [], [Hit(1.5, 0.3, 56)]],
    "saxophones": [[Hit(3, 0.3, 58), Hit(3.5, 0.25, 52)], [Hit(0, 0.3, 58)]],
    "solo goes on": [[], [Hit(3, 0.3, 52)], [], [Hit(0, 0.3, 54), Hit(1, 0.3, 50)]],
    "last": [[], [Hit(0, 0.4, 56)]] * 3 + [[], [Hit(1.5, 0.3, 58)]] * 3,
}
LOWEST_STROKE = 58

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
QUARTERS = [Hit(beat, 0.9, 88 - 6 * (beat % 2)) for beat in range(BEATS)]
WALK: list[Figure] = [
    (QUARTERS, [0, 4, 7, 9]),
    (QUARTERS, [0, 7, 4, LEADING]),
    (QUARTERS, [12, 9, 7, 4]),
    (QUARTERS, [0, 4, 7, LEADING]),
]
TWO_CHORDS: Figure = (QUARTERS, [0, 7, 0, LEADING])
IN_TWO: list[Figure] = [
    ([Hit(0, 1.8, 88), Hit(2, 1.5, 80)], [0, 7]),
    ([Hit(0, 1.8, 88), Hit(2, 0.9, 80), Hit(3, 0.8, 74)], [0, 7, LEADING]),
]
SLOW: list[Figure] = [
    ([Hit(0, 2.4, 84), Hit(2.5, 1.3, 74)], [0, 7]),
    ([Hit(0, 2.4, 84), Hit(3, 0.8, 74)], [0, LEADING]),
]
NONE: Figure = ([], [])
TURN = [TWO_CHORDS, TWO_CHORDS]
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [IN_TWO[0], IN_TWO[1], *TURN],
    "theme": [*WALK, *WALK[:2], *TURN],
    "theme goes on": [*WALK, *WALK[:2], TWO_CHORDS, WALK[1]],
    "saxophones": [*WALK, *WALK[:2], *TURN],
    "low theme": [IN_TWO[0], TWO_CHORDS, *IN_TWO, *IN_TWO, *WALK[:2]],
    "brass": [*IN_TWO] * 3 + TURN,
    "solo": [*WALK, *WALK[:2], *TURN],
    "solo goes on": [*WALK, *[TWO_CHORDS] * 4],
    "middle": SLOW,
    "middle goes on": [*SLOW] * 3 + WALK[:2],
    "alone": WALK,
    "riffs": WALK,
    "together": [*WALK, *[TWO_CHORDS] * 4],
    "last": [*WALK, *WALK[:2], *TURN, *WALK[:2], *TURN],
    "end": [*WALK[:2], *IN_TWO, *IN_TWO, *IN_TWO] + [NONE] * 4,
}
LOWEST_BASS = 28

# Drums in sixteenths, see score.steps()
SWINGING = {
    "ride": ["x...x.o.x...x.o."],
    "pedal": ["....x.......x..."],
    "kick": ["o...g...o...g..."],
    "snare": ["..............g.", "......g........."],
}
FULL = SWINGING | {
    "snare": ["......g...g...o.", "..g...o.......g."],
    "kick": ["o...g...o...g.o.", "o...g.o.o...g..."],
}
LIGHT_BAR = {"ride": "o...o.g.o...o.g.", "pedal": "....o.......o..."}
LIGHT = {part: [bar] for part, bar in LIGHT_BAR.items()}
STIRRED = {
    "ride": ["o.......o.....g.", "o.......o...g..."],
    "pedal": ["....o.......o..."],
    "rim": ["........o.......", "........o.....g."],
}
DRUMS: Patterns = {
    "theme": SWINGING,
    "theme goes on": SWINGING,
    "saxophones": FULL,
    "low theme": LIGHT | {"rim": ["............o..."], "kick": ["o.......o......."]},
    "brass": SWINGING,
    "solo": SWINGING | {"snare": [""], "rim": ["............o..."]},
    "solo goes on": FULL,
    "middle": STIRRED,
    "middle goes on": STIRRED | {"kick": ["o.........g.....", "o......g........"]},
    "riffs": SWINGING,
    "together": FULL,
    "last": SWINGING,
}
FILLS: Fills = {
    ("opening", 4): {"pedal": "....o.......o..."},
    ("opening", 5): {"pedal": "....o.......o..."},
    ("opening", 6): {"pedal": "....o.......o...", "ride": "o...o.g.o...o.g."},
    ("opening", 7): {"ride": "o...o.g.o.......", "snare": "..........g.o.o."},
    ("theme goes on", 7): {"snare": "......g.o.g.o.o."},
    ("saxophones", 7): {"ride": "x...x.o.x.......", "snare": "........o.g.o..."},
    ("brass", 7): {"snare": "......g.o...o.o."},
    ("solo goes on", 7): {"ride": "x...x.o.........", "kick": "o...g..........."},
    ("middle goes on", 6): LIGHT_BAR | {"rim": ""},
    ("middle goes on", 7): LIGHT_BAR | {"rim": "", "kick": "o..............."},
    ("alone", 8): {"pedal": "....g.......g..."},
    ("alone", 9): {"pedal": "....g.......g..."},
    ("alone", 10): {"pedal": "....o.......o..."},
    ("alone", 11): {"pedal": "....o.......o...", "ride": "............o.g."},
    ("riffs", 0): LIGHT_BAR | {"kick": "", "snare": ""},
    ("riffs", 1): LIGHT_BAR | {"kick": "", "snare": ""},
    ("riffs", 7): {"snare": "....o...o...o.o.", "kick": "o...o...o......."},
    ("together", 0): {"cymbal": "o..............."},
    ("together", 7): {"snare": "o...g...o.......", "kick": "o.......o......."},
    ("last", 11): {"snare": "......g.o......."},
    ("end", 0): LIGHT_BAR,
    ("end", 1): LIGHT_BAR,
    ("end", 2): LIGHT_BAR,
    ("end", 3): LIGHT_BAR,
    ("end", 4): {"pedal": "....o.......o..."},
    ("end", 5): {"pedal": "....o.......o..."},
}

SOFTER = 8  # how much less the lower voices of a section are struck
CLOSEST = 3  # semitones from the melody to the next voice at least
APART = 2  # semitones between two lower voices at least


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1937)
    for part, keys in EVEN.items():
        score.strike_harder(part, keys)
    for part, section, text, velocity, touch, voices in PLAYED:
        bar = score.sections[section]
        score.line(part, bar, text, velocity, touch)
        for voice in range(1, voices):
            below = close_voice(score, bar, text, voice)
            score.line(part, bar, below, velocity - SOFTER, touch)
    accompany(score)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def close_voice(score: Score, first: int, text: str, voice: int) -> str:
    """A lower voice of a section: tones of the chord right below the melody.

    The first voice is the one next to the melody.
    """
    bars: list[list[str]] = [[] for _ in text.replace("\n", "|").split("|")]
    for number, at, name, length in melody(text):
        sung = name
        if name != "r":
            tones = _tones(score, first + number, at)
            below = pitch(name) - CLOSEST
            for _ in range(voice):
                while below % 12 not in tones:
                    below -= 1
                found = below
                below -= APART
            sung = SHARP_NAMES[found % 12] + str(found // 12 - 1)
        bars[number].append(f"{sung} {length:g}")
    return "|".join(" ".join(bar) for bar in bars)


def _tones(score: Score, bar: int, beat: float) -> list[int]:
    """The chord that sounds at a beat of a bar."""
    chords = score.chords(bar)
    return next(tones for _, tones, start, held in chords if beat < start + held)


def accompany(score: Score) -> None:
    """The left hand of the piano, the strokes of the brass and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in LEFT:
            rhythm = LEFT[section][number % len(LEFT[section])]
            band.chords("left", bar, rhythm, LOWEST_CHORD)
        if section in STROKES:
            rhythm = STROKES[section][number % len(STROKES[section])]
            band.chords("strokes", bar, rhythm, LOWEST_STROKE)
        line, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, line, above, LOWEST_BASS)


def winds(part: str, program: int, level: float, pan: float, high: float) -> Track:
    """A player or a section of the band."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.28, low=110, high=high, pan=pan, width=0.6)


def drum(part: str, level: float, pan: float, low: float, high: float) -> Track:
    """A drum of the jazz kit."""
    sound = Instrument(part, JAZZ_KIT, 110, 64, drums=True)
    return Track(sound, level, room=0.2, low=low, high=high, pan=pan)


MIX = Mix(
    tracks={
        "piano": Track(
            sampled("piano", PIANO), -18.5, room=0.2, low=130, high=7000, width=0.7
        ),
        "left": Track(
            sampled("left", PIANO),
            -26.5,
            room=0.2,
            low=100,
            high=5000,
            pan=-0.12,
            width=0.7,
        ),
        "saxophone": winds("saxophone", TENOR, -18.5, -0.05, 4000),
        "saxophones": winds("saxophones", TENOR, -20, -0.2, 3500),
        "low saxophone": winds("low saxophone", TENOR, -26, -0.2, 2500),
        "brass": winds("brass", BRASS, -20, 0.15, 3500),
        "strokes": winds("strokes", BRASS, -26, 0.25, 3000),
        "bass": Track(
            sampled("bass", ACOUSTIC_BASS), -21.5, room=0.08, low=35, width=0.3
        ),
        "kick": drum("kick", -28, 0, 35, 2500),
        "snare": drum("snare", -33, -0.05, 150, 5000),
        "rim": drum("rim", -35, -0.05, 200, 5000),
        "ride": drum("ride", -34, 0.25, 500, 6500),
        "pedal": drum("pedal", -39, -0.2, 1500, 7500),
        "cymbal": drum("cymbal", -37, 0.2, 500, 5500),
    },
    gains=(
        (0, 0),
        (99, 0),
        (100, 1),
        (108, 1),
        (109, -0.5),
        (120, -0.5),
        (121, 0),
        (128, 0),
        (132, -2),
    ),
    room=1.6,
)

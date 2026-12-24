"""A day in spring "Catch Basin": G major and D major, 100 BPM, 112 bars.

Latin jazz with the step of a cha-cha. Melt water runs through the pipes: a figure of
three notes stays, and the run that leads into it grows by one note each time, from two
to eight, until it spills over. Bars from 1:

- 1-8 opening: a figure of the marimba, one note in the first bar, eight in the last
- 9-16 the groove: bass and cabasa, then the conga and the montuno of the piano
- 17-32 the theme on the marimba, its runs grow, in bar 31 the water spills over
- 33-40 a riff of the piano in octaves, the marimba runs through its rests
- 41-56 solo of the piano, from bar 49 over a pattern of the marimba
- 57-64 the theme on the piano with the long runs, the marimba drips between them
- 65-72 D major: a calm line of the piano without any run, half the beat
- 73-80 the marimba plays around this line and leads it back
- 81-88 the water stands: runs that shrink, broken chords, no beat
- 89-104 the last theme: the piano falls while the marimba rises, and both together
  always fill the eight places of the bar
- 105-112 end: the figure of the beginning loses a note in each bar

The leitmotif G A B D, hidden: the first notes of the solo in bar 41, a line of quick
eighths that does not rest on them (disguise 4), and the top notes of the broken chords
of the piano in bars 85-86, one in each half bar (5).
"""

from typing import NamedTuple

from arrange import Band, Fills, Hit, Patterns, drums
from fm import Envelope, FmVoice, Operator
from palette import MARIMBA, sampled
from score import BEATS, Instrument, Score, SoftKeys, Stroke, Touch, lowest, octaves
from studio import Mix, Track

TITLE = "Catch Basin"
TEMPO = 100
SLOWEST = 75  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0
PIANO, ACOUSTIC_BASS = 0, 32  # programs
KEYS = {"high bongo": 60, "low bongo": 61, "conga": 64, "cabasa": 69, "guiro": 73}

FORM = [
    ("opening", "Gadd6|Gadd6|Em7|Gadd6|Cmaj9|Am9|D9sus|D9sus"),
    ("groove", "Gmaj9|Em9|Am9|D9|Gmaj9|Em9|Am9|D9"),
    ("theme", "Gmaj9|Em9|Am9|D9|Bm7|E7b9|Am9|D9"),
    ("theme goes on", "Gmaj9|Dm9 G9|Cmaj9|Cm69|Bm7 E9|Am9|D9|Gadd6"),
    ("riff", "Em9|A9|Em9|A9|Cmaj9|Bm7|Am9|D9"),
    ("solo", "Gmaj9|Gmaj9|Am9|D9|Bm7|E7b9|Am9|D9"),
    ("solo goes on", "Dm7|G9|Cmaj9|F9|Bm7|Bb9|Am9|D9"),
    ("piano theme", "Gmaj9|Dm9 G9|Cmaj9|Cm69|Bm7 E9|Am9|D9|G9sus A9"),
    ("middle", "Dmaj9|Bm9|Gmaj9|Gm69|F#m7|Bm9|Em9|A9"),
    ("middle goes on", "Dmaj9|F#m7|Gmaj9|G#m7b5|F#m7|B7b9|Em9|Am9 D9"),
    ("standing", "Cmaj9|Bm7|Am9|Gmaj9|Cadd6 Dadd6|Em7 Gadd6|Am7|D9sus"),
    ("last", "Gmaj9|Em9|Am9|D9|Bm7|E7b9|Am9|D9"),
    ("last goes on", "Gmaj9|Dm9 G9|Cmaj9|Cm69|Bm7 E9|Am9|D9|Gadd6"),
    ("end", "Em9|Cmaj9|Am9|D9sus|Gadd6|Em7|A9sus|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
G4 1.5 r 2.5|G4 .5 D5 1.5 r 2
G4 .5 D5 .5 B4 1.5 r 1.5|G4 .5 D5 .5 B4 .5 E5 1.5 r 1
G4 .5 D5 .5 B4 .5 E5 .5 A4 1.5 r .5|G4 .5 D5 .5 B4 .5 E5 .5 A4 .5 D5 1 r .5
G4 .5 D5 .5 B4 .5 E5 .5 A4 .5 D5 .5 G5 1|\
G4 .5 D5 .5 B4 .5 E5 .5 A4 .5 D5 .5 G5 .5 E5 .5"""
THEME = """\
B4 1.5 D5 .5 r .5 A4 1 r .5|r 3 D4 .5 F#4 .5
C5 1.5 E5 .5 r .5 B4 1 r .5|r 2.5 D4 .5 F#4 .5 A4 .5
D5 1.5 F#5 .5 r .5 A4 1 r .5|r 2 E4 .5 G#4 .5 B4 .5 D5 .5
E5 1.5 G5 .5 r .5 B4 1 r .5|r 1.5 D4 .5 F#4 .5 A4 .5 C5 .5 E5 .5"""
THEME_GOES_ON = """\
F#5 1.5 D5 .5 r .5 B4 1 r .5|r 1 A4 .5 C5 .5 B4 .5 D5 .5 F5 .5 A5 .5
G5 1.5 E5 .5 r .5 B4 1 r .5|r .5 G4 .5 A4 .5 C5 .5 D5 .5 Eb5 .5 G5 .5 A5 .5
F#5 1.5 D5 .5 r .5 G#4 1 r .5|E4 .5 G4 .5 A4 .5 B4 .5 C5 .5 E5 .5 G5 .5 B5 .5
A5 1 F#5 .5 E5 .5 C5 .5 A4 .5 F#4 .5 E4 .5|G4 1.5 B4 1 r 1.5"""
SPILLS_OVER = """\
F#5 1.5 D5 .5 r .5 B4 1 r .5|r 1 A4 .5 C5 .5 B4 .5 D5 .5 F5 .5 A5 .5
G5 1.5 E5 .5 r .5 B4 1 r .5|r .5 G4 .5 A4 .5 C5 .5 D5 .5 Eb5 .5 G5 .5 A5 .5
F#5 1.5 A5 .5 r .5 G#4 1 r .5|E4 .5 G4 .5 A4 .5 B4 .5 C5 .5 E5 .5 G5 .5 B5 .5
B5 .25 A5 .25 F#5 .25 E5 .25 D5 .25 C5 .25 A4 .25 F#4 .25 \
E4 .25 F#4 .25 A4 .25 C5 .25 E5 .5 F#5 .5|G5 1.5 D5 1 r 1.5"""
RIFF = """\
E5 .5 r .5 G5 .5 E5 .5 r .5 B4 .5 D5 .5 r .5|C#5 .5 r .5 E5 .5 C#5 .5 r 2
E5 .5 r .5 G5 .5 E5 .5 r .5 B4 .5 F#5 .5 r .5|G5 .5 r .5 E5 .5 r 2.5
E5 .5 r .5 G5 .5 E5 .5 r .5 D5 .5 B4 .5 r .5|D5 .5 r .5 F#5 .5 D5 .5 r 2
C5 .5 r .5 E5 .5 C5 .5 r .5 B4 .5 G4 .5 r .5|F#4 .5 A4 .5 C5 .5 E5 .5 D5 1 r 1"""
RIFF_ANSWERS = """\
r 4|r 2 E4 .5 G4 .5 B4 .5 C#5 .5
r 4|r 1.5 E4 .5 G4 .5 A4 .5 B4 .5 C#5 .5
r 4|r 2 F#4 .5 A4 .5 B4 .5 D5 .5
r 4|r 4"""
SOLO = """\
r .5 G4 .5 A4 .5 B4 .5 D5 .5 F#5 .5 E5 .5 A5 .5|\
F#5 .5 D5 .5 r 1 B4 .25 C5 .25 C#5 .5 D5 .5 r .5
r 1 E5 .5 G5 .5 B5 1 A5 .5 E5 .5|F#5 .5 r .5 C5 .5 E5 .5 D5 .5 A4 .5 r 1
D5 .5 F#5 .5 r .5 A5 .5 F#5 .25 G5 .25 F#5 .5 D5 .5 B4 .5|\
G#4 .5 B4 .5 D5 .5 F5 .5 E5 1 r 1
r .5 C5 .5 E5 .25 D5 .25 C5 .5 A4 1 r .5 G4 .5|A4 .5 C5 .5 E5 .5 F#5 .5 A5 .5 r 1.5"""
SOLO_GOES_ON = """\
r 1 A5 .5 F5 .5 E5 .5 C5 .5 D5 .5 E5 .5|F5 1 D5 .5 B4 .5 r 2
r .5 B5 .25 r .25 G5 .5 D5 .5 r .25 E5 .25 r .5 B4 1|\
r .5 A5 .25 r .25 G5 .5 C5 .5 r .25 Eb5 .25 r .5 A4 1
F#5 .75 A5 .75 D5 .5 B4 1 r 1|r .5 F5 .5 D5 .5 Ab4 .5 C5 1 Bb4 .5 r .5
B4 .5 C5 .5 E5 .5 G5 .5 B5 1 r .5 A5 .5|G5 .5 F#5 .5 E5 .5 C5 .5 A4 .5 F#4 .5 r 1"""
DRIPS = """\
r 2 F#5 .5 r 1.5|D5 .5 r 3.5
r 2.5 E5 .5 r 1|r 4
r 2 F#5 .5 r .5 E5 .5 r .5|r 4
r 4|r 1.5 D5 .5 r .5 G5 .5 E5 .5 C#5 .5"""
MIDDLE = """\
F#5 2 E5 1 A4 1|D5 1.5 C#5 .5 A4 1 r 1
B4 2 A4 1 D5 1|Bb4 1.5 A4 .5 G4 1 r 1
A4 1 C#5 1 E5 2|D5 1.5 C#5 .5 F#4 1 r 1
G4 1 B4 1 D5 1 F#5 1|E5 1.5 C#5 .5 B4 1 r 1"""
MIDDLE_GOES_ON = """\
F#5 1 A5 .5 F#5 .5 E5 .5 C#5 .5 A4 1|C#5 .5 E5 1 C#5 .5 A4 1 r 1
B4 .5 D5 .5 F#5 1 E5 .5 B4 .5 A4 1|B4 .5 D5 1 B4 .5 F#4 1 r 1
A4 .5 C#5 .5 E5 1 C#5 .5 E5 .5 A5 1|F#5 .5 D#5 .5 C5 1 A4 1 r 1
G4 .5 B4 .5 D5 1 F#5 .5 E5 .5 D5 1|C5 1 B4 .5 A4 .5 F#4 1 r 1"""
STANDING = """\
E4 .5 G4 .5 B4 .5 D5 .5 E5 1.5 r .5|r 1 F#4 .5 A4 .5 D5 1.5 r .5
r 1.5 G4 .5 C5 1.5 r .5|r 2 B4 1.5 r .5
r 4|r 4
r 2 C5 .5 E5 .5 G5 .5 E5 .5|D4 .5 E4 .5 G4 .5 A4 .5 C5 .5 D5 .5 E5 .5 G5 .5"""
BROKEN = """\
r 4|r 4
r 4|r 2.5 F#4 .5 D4 1
G4 .5 E4 .5 C4 .5 E4 .5 A4 .5 F#4 .5 D4 .5 F#4 .5|\
B4 .5 G4 .5 E4 .5 G4 .5 D5 .5 B4 .5 G4 .5 B4 .5
C5 .5 A4 .5 E4 .5 G4 .5 r 2|r 4"""
# While the marimba rises by one note more each time, the piano falls by one less
FALLING = """\
G4 1.5 B4 .5 r .5 F#4 1 r .5|B5 .5 G5 .5 F#5 .5 D5 .5 B4 .5 G4 .5 r 1
A4 1.5 C5 .5 r .5 G4 1 r .5|A5 .5 F#5 .5 E5 .5 C5 .5 A4 .5 r 1.5
B4 1.5 D5 .5 r .5 F#4 1 r .5|B5 .5 G#5 .5 F5 .5 D5 .5 r 2
C5 1.5 E5 .5 r .5 G4 1 r .5|A5 .5 F#5 .5 C5 .5 r 2.5"""
FALLING_GOES_ON = """\
D5 1.5 B4 .5 r .5 F#4 1 r .5|F5 .5 E5 .5 r 3
E5 1.5 C5 .5 r .5 G4 1 r .5|Eb5 .5 r 3.5
D5 1.5 B4 .5 r .5 E4 1 r .5|r 4
C5 1.5 A4 .5 C5 1 D5 1|B4 1.5 G4 1 r 1.5"""
END = """\
G4 .5 D5 .5 B4 .5 E5 .5 A4 .5 D5 .5 G5 1|G4 .5 D5 .5 B4 .5 E5 .5 A4 .5 D5 1 r .5
G4 .5 D5 .5 B4 .5 E5 .5 A4 1.5 r .5|G4 .5 D5 .5 B4 .5 E5 1.5 r 1
G4 .5 D5 .5 B4 1.5 r 1.5|G4 .5 D5 1.5 r 2
G4 1.5 r 2.5|G4 4"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "riff": RIFF,
    "solo": SOLO,
    "solo goes on": SOLO_GOES_ON,
    "piano theme": THEME_GOES_ON,
    "middle": MIDDLE,
    "middle goes on": MIDDLE_GOES_ON,
    "standing": STANDING,
    "last": THEME,
    "last goes on": SPILLS_OVER,
    "end": END,
}

STRUCK = Touch(1.2, 3, 0, 0.007)
SOLOIST = Touch(0.9, 5, 0.015, 0.009)
KEYED = Touch(0.85, 3, 0, 0.006)
SUNG = Touch(1.02, 3, 0, 0.01)
LOWER = 10  # how much softer the lower octave of the piano is
# Who plays what: part, section, melody, velocity, touch, also an octave lower
PLAYED = [
    ("marimba", "opening", OPENING, 62, STRUCK, False),
    ("marimba", "theme", THEME, 70, STRUCK, False),
    ("marimba", "theme goes on", THEME_GOES_ON, 72, STRUCK, False),
    ("piano", "riff", RIFF, 76, KEYED, True),
    ("marimba", "riff", RIFF_ANSWERS, 66, STRUCK, False),
    ("piano", "solo", SOLO, 80, SOLOIST, False),
    ("piano", "solo goes on", SOLO_GOES_ON, 84, SOLOIST, False),
    ("piano", "piano theme", THEME_GOES_ON, 78, KEYED, True),
    ("answers", "piano theme", DRIPS, 58, STRUCK, False),
    ("piano", "middle", MIDDLE, 72, SUNG, False),
    ("marimba", "middle goes on", MIDDLE_GOES_ON, 70, STRUCK, False),
    ("marimba", "standing", STANDING, 58, STRUCK, False),
    ("piano", "standing", BROKEN, 58, SUNG, False),
    ("marimba", "last", THEME, 74, STRUCK, False),
    ("second piano", "last", FALLING, 72, KEYED, False),
    ("marimba", "last goes on", SPILLS_OVER, 76, STRUCK, False),
    ("second piano", "last goes on", FALLING_GOES_ON, 76, KEYED, False),
    ("marimba", "end", END, 64, STRUCK, False),
]
# The marimba of the soundfont has no overtones, so an FM voice adds the partial two
# octaves above the note, which the bars of a real one have
BARS = {"marimba": "bars", "answers": "bars"}
# Some samples are up to 5 dB softer than their neighbors
PIANO_KEYS = (SoftKeys(63, 66, 1.25), SoftKeys(71, 74, 1.1), SoftKeys(75, 84, 1.18))

# The montuno of the piano: eighths over the notes of the chord, see Band.gears()
MONTUNO = ["3...1.2...1...3.", "..2...1...2...3."]
BUSY = ["3.1.2...1.2...3.", "..2.1...3.2...1."]
TURNED = ["2...3.1...3.2...", "..4...2.3...1.2."]
FEW = ["......2...1.....", "..2...1........."]
MONTUNOS: dict[str, list[str]] = {
    "groove": [""] * 4 + MONTUNO * 2,
    "theme": MONTUNO,
    "theme goes on": BUSY,
    "last": MONTUNO,
    "last goes on": TURNED,
}
# The marimba behind the others
DRIPPING = ["0...4.2...5.1...", "..3...5.2...4..."]
RUNNING = ["0.2.4.....1.3.5.", "....1.3.5.4.2..."]
GEARS: dict[str, list[str]] = {
    "groove": ["0.4.2.5.1.4.6.5.", "0.4.2.5.1...3..."],
    "solo goes on": DRIPPING,
    "middle": FEW,
}
LOWEST_MONTUNO, LOWEST_GEAR = 55, 60
HELD_KEY, HELD_BAR = 0.4, 0.45  # beats

# The chords of the piano, by section, for bars that come in turn
Rhythm = list[Hit]
SPARSE: list[Rhythm] = [
    [Hit(0, 0.4, 62), Hit(1.5, 0.4, 58)],
    [Hit(1, 0.4, 58), Hit(2.5, 0.8, 60)],
]
LATE: list[Rhythm] = [[Hit(1.5, 0.4, 58), Hit(3, 0.4, 54)], [Hit(0.5, 0.8, 60)]]
SOFT: list[Rhythm] = [[Hit(0, 3.6, 50)]]
CHORDS: dict[str, list[Rhythm]] = {
    "opening": SOFT,
    "solo": SPARSE,
    "solo goes on": LATE,
    "middle": [[Hit(0, 1.9, 54), Hit(2, 1.8, 48)]],
    "middle goes on": [
        [Hit(0.5, 0.9, 56), Hit(2.5, 1.2, 54)],
        [Hit(0.5, 0.4, 56), Hit(1.5, 1.2, 54)],
    ],
    "standing": [[Hit(0, 3.8, 48)]] * 4 + [[], [], [Hit(0, 3.8, 48)], [Hit(0, 3, 50)]],
    "end": [SPARSE[0], SPARSE[1], SPARSE[0], SOFT[0], SOFT[0], SOFT[0], SOFT[0], []],
}
LOWEST_CHORD = 53


class Tone(NamedTuple):
    """A stroke of the bass on a tone of the chord."""

    beat: float
    length: float  # beats
    velocity: float
    step: int  # 0 is the root, 1 the third, 2 the fifth


NEXT = -1  # instead of a step: the root of the next bar, which comes a beat early
STEPPING = [Tone(0, 0.9, 88, 0), Tone(1.5, 1.2, 82, 2), Tone(3, 0.9, 84, 0)]
PULLING = [Tone(1.5, 1.3, 86, 2), Tone(3, 1.4, 90, NEXT)]
FIRST_PULL = [Tone(0, 1.2, 90, 0), *PULLING]
CLOSING = [Tone(0, 1.2, 88, 0), Tone(1.5, 1.2, 82, 2), Tone(3, 0.9, 82, 2)]
LONG = [Tone(0, 2.4, 84, 0), Tone(2.5, 1.4, 76, 2)]
HALVES = [Tone(0, 1.4, 88, 0), Tone(1.5, 0.45, 76, 2), Tone(2, 1.8, 86, 0)]
STOPS = [Tone(0, 0.5, 90, 0), Tone(1, 0.4, 84, 2), Tone(2.5, 0.4, 80, 0)]
NO_BASS: list[Tone] = []
PULLED = [FIRST_PULL, *[PULLING] * 6, CLOSING]
THROUGH = [FIRST_PULL, HALVES, FIRST_PULL, PULLING, HALVES, FIRST_PULL, PULLING]
BASSES: dict[str, list[list[Tone]]] = {
    "groove": [STEPPING] * 6 + [CLOSING, CLOSING],
    "theme": PULLED,
    "theme goes on": [*THROUGH, CLOSING],
    "riff": [STOPS, STOPS, STOPS, STOPS, FIRST_PULL, PULLING, PULLING, CLOSING],
    "solo": PULLED,
    "solo goes on": PULLED,
    "piano theme": [*THROUGH, HALVES],
    "middle": [LONG],
    "middle goes on": [*[LONG] * 4, *[STEPPING] * 3, HALVES],
    "last": PULLED,
    "last goes on": [*[HALVES, PULLING] * 3, HALVES, CLOSING],
    "end": [STEPPING, STEPPING, LONG, [Tone(0, 3.5, 78, 0)], *[NO_BASS] * 4],
}
LOWEST_BASS = 31

# Drums in sixteenths, see score.steps()
CHA_CHA = {
    "cabasa": ["x.o.x.o.x.o.x.o.", "x.o.x.o.x.o.x.og"],
    "conga": ["g...o.g.g...x.x.", "g...o.g.g.g.x.x."],
    "high bongo": ["o.g.o.g.o.g...g."],
    "low bongo": ["............o..."],
}
FULL = CHA_CHA | {
    "cabasa": ["xgogxgogxgogxgog"],
    "guiro": ["x...o.o.x...o.o."],
    "conga": ["g..go.g.g...x.x.", "o..go.g.g.o.x.x."],
}
HALF = {
    "cabasa": ["o.......o.....g.", "o.......o...g..."],
    "conga": ["o...........o...", "o.........o....."],
}
DRUMS: Patterns = {
    "groove": {
        "cabasa": ["o...o...o...o..."] * 4 + ["x.o.x.o.x.o.x.o."] * 4,
        "conga": [""] * 4 + ["g...o...g...o.o."] * 4,
    },
    "theme": CHA_CHA,
    "theme goes on": FULL,
    "riff": {
        "cabasa": ["x...x...x...x..."],
        "conga": ["x...o.........o.", "x...o.....o.o.x."],
    },
    "solo": CHA_CHA | {"low bongo": [""], "high bongo": [""]},
    "solo goes on": FULL,
    "piano theme": CHA_CHA,
    "middle": HALF,
    "middle goes on": HALF | {"cabasa": ["o...g...o...g..."]},
    "last": FULL,
    "last goes on": FULL
    | {"guiro": ["x...o.o.x.o.o.o."], "conga": ["o..go.g.g.o.x.xg"]},
}
ROLL = {"high bongo": "o.g.o.gogogoo.o.", "low bongo": "..............x."}
FILLS: Fills = {
    ("groove", 7): {"high bongo": "........o.g.o.o.", "low bongo": "..............o."},
    ("theme", 7): ROLL,
    ("theme goes on", 7): {"cabasa": "x...............", "conga": "x...o.........x."},
    ("riff", 7): {"conga": "x...o...x.x.x.x.", "high bongo": "........o.o.o.o."},
    ("solo", 7): ROLL,
    ("solo goes on", 7): ROLL | {"conga": "g...o.....x.x.x."},
    ("piano theme", 7): {"cabasa": "x.o.x.o.x.......", "conga": "g...o...x......."},
    ("middle goes on", 6): {"cabasa": "x.o.x.o.x.o.x.o."},
    ("middle goes on", 7): {"cabasa": "x.o.x.o.x.......", "conga": "o.......o......."},
    ("standing", 7): {"cabasa": "g...g...g.g.o.o."},
    ("last", 7): ROLL,
    ("last goes on", 6): {"cabasa": "x.o.x.o.x.o.x.o."},
    ("last goes on", 7): {"cabasa": "x.......", "conga": "x...o.......o.o."},
    ("end", 0): {"cabasa": "x.o.x.o.x.o.x.o.", "conga": "g...o...g...o.o."},
    ("end", 1): {"cabasa": "o...o...o...o...", "conga": "g...o...g...o.o."},
    ("end", 2): {"cabasa": "o...o...o...o..."},
    ("end", 3): {"cabasa": "g...g..."},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=112)
    for part in ("piano", "second piano", "montuno", "chords"):
        score.strike_harder(part, PIANO_KEYS)
    for part, section, text, velocity, touch, doubled in PLAYED:
        bar = score.sections[section]
        score.line(part, bar, text, velocity, touch)
        if doubled:
            score.line(part, bar, octaves(text, -1), velocity - LOWER, touch)
        if part in BARS:
            score.line(BARS[part], bar, text, velocity, touch)
    accompany(score)
    last = len(score.bars) - 1
    for number in (43, 50, 59):  # G2 D3 B3, the only chord of the last bar
        score.note("chords", Stroke(last * BEATS, 4, number, 56), 0.01)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The montuno and the chords of the piano, the second marimba and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in MONTUNOS:
            pattern = MONTUNOS[section][number % len(MONTUNOS[section])]
            for bottom in (LOWEST_MONTUNO, LOWEST_MONTUNO - 12):
                band.gears("montuno", bar, pattern, bottom, HELD_KEY)
        if section in GEARS:
            pattern = GEARS[section][number % len(GEARS[section])]
            band.gears("gears", bar, pattern, LOWEST_GEAR, HELD_BAR)
        if section in CHORDS:
            rhythm = CHORDS[section][number % len(CHORDS[section])]
            band.chords("chords", bar, rhythm, LOWEST_CHORD, 0.02)
        if section in BASSES:
            _bass(score, bar, BASSES[section][number % len(BASSES[section])])


def _bass(score: Score, bar: int, line: list[Tone]) -> None:
    chords = score.chords(bar)
    for tone in line:
        low, tones, *_ = next(c for c in reversed(chords) if c[2] <= tone.beat)
        if tone.step == NEXT:
            note = lowest(score.chords(bar + 1)[0][0], LOWEST_BASS)
        else:
            root = lowest(low, LOWEST_BASS)
            note = lowest(tones[tone.step] if tone.step else low, root)
        stroke = Stroke(bar * BEATS + tone.beat, tone.length, note, tone.velocity)
        score.note("bass", stroke, 0.004)


def mallets(sound: Instrument | FmVoice, level: float, pan: float) -> Track:
    """The marimba, or the partial that its samples lack."""
    return Track(sound, level, room=0.28, low=120, pan=pan, width=0.6)


def keys(part: str, level: float, pan: float, high: float) -> Track:
    """The piano."""
    sound = sampled(part, PIANO)
    return Track(sound, level, room=0.2, low=110, high=high, pan=pan, width=0.7)


def skin(part: str, level: float, pan: float, low: float, high: float) -> Track:
    """A drum of the percussion player."""
    sound = Instrument(part, 0, 110, 64, drums=True)
    return Track(sound, level, room=0.22, low=low, high=high, pan=pan)


PARTIAL = FmVoice(Operator(4, 1, Envelope(0.002, 0.07, 0.02, 0.06)), Operator(1, 0))
MIX = Mix(
    tracks={
        "marimba": mallets(sampled("marimba", MARIMBA), -18.5, 0.05),
        "answers": mallets(sampled("answers", MARIMBA), -22, 0.25),
        "bars": mallets(PARTIAL, -29, 0.08),
        "gears": mallets(sampled("gears", MARIMBA), -25.5, 0.28),
        "piano": keys("piano", -18.5, -0.05, 7000),
        "second piano": keys("second piano", -22.5, -0.15, 6000),
        "montuno": keys("montuno", -25.5, -0.25, 5000),
        "chords": keys("chords", -26, -0.15, 5000),
        "bass": Track(
            sampled("bass", ACOUSTIC_BASS), -21, room=0.08, low=35, width=0.3
        ),
        "conga": skin("conga", -26.5, 0.15, 80, 5000),
        "high bongo": skin("high bongo", -32, -0.25, 150, 5000),
        "low bongo": skin("low bongo", -31, -0.25, 120, 5000),
        "cabasa": skin("cabasa", -36, 0.22, 2000, 8500),
        "guiro": skin("guiro", -38, -0.15, 800, 6500),
    },
    gains=((0, -1), (6, -1), (9, 0), (112, 0)),
    room=1.6,
)

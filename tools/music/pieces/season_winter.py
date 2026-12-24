"""A day in winter "Frost Heave": E minor and G major, 84 BPM, 96 bars.

Glitch electronica for a celesta, an FM piano, the hum of a transformer and a drum
machine, without a bass. Frost heave is how ice lifts a road. The notes are high and dry
like frost on the cables, and much air is between them: the theme is always two quick
notes, a gap and a third one. In the gaps the beat stumbles over the ice, a stroke that
sticks and lets go again. Bars from 1:

- 1-8 opening: the hum, the first crystals grow
- 9-16 the theme on the celesta, from bar 13 the beat
- 17-24 it goes on, higher, the FM piano fills the gaps
- 25-32 the frost cracks: chords in pieces, both instruments in turn
- 33-40 the theme low on the FM piano over other chords
- 41-48 the celesta goes on with it, the beat at its fullest
- 49-64 G major: a long line without gaps, first the FM piano, then the celesta
- 65-72 frozen: the hum and single notes, no beat
- 73-88 the theme for the last time, both play it as two sides of one crystal
- 89-96 end: the crystals of the beginning melt one after the other

The leitmotif G A B D, hidden: the top notes of the broken chords of the celesta in bars
25-26 (disguise 5) and divided between the FM piano and the celesta in bars 65-66 (8).
"""

from typing import NamedTuple

from arrange import Band, Fills, Hit, Patterns, drums
from palette import FM_PIANO, HUM, echo, sampled
from score import BEATS, Instrument, Score, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Frost Heave"
TEMPO = 84
SLOWEST = 63  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
CELESTA, DRUM_MACHINE = 8, 25  # programs
KEYS = {"kick": 36, "rim": 37, "snare": 38, "hat": 42}

FORM = [
    ("opening", "Gadd6|Gadd6|Em7|Gadd6|Cmaj9|Em9|Am9|D9sus"),
    ("theme", "Em9|Cmaj9|Gadd6|D9/F#|Em9|Cmaj9|Am9|Bm7"),
    ("theme goes on", "Cmaj9|D9|Em7|Gadd6/B|Am9|Cm69|Gadd6/D|D9sus"),
    ("cracks", "Em7 Dadd6|Gadd6|Cmaj9 Bm7|Am9|Em7 Dadd6/F#|Gadd6|Fmaj9|D9sus"),
    ("low theme", "Cmaj9|Gadd6/B|Am9|Bm7|Em9/G|Cmaj9/E|Fmaj9|Bm7"),
    ("low theme goes on", "Cmaj9|D9|Em7|Gadd6/B|Am9|Cm69|Gadd6/D|B7"),
    ("middle", "Gmaj9|Em7|Cmaj9|D9sus|Gmaj9/B|Cadd6|Am9|D9sus"),
    ("middle goes on", "Gadd6|D9/F#|Fmaj9|Cadd6/E|Ebmaj9|Gadd6/D|Am9/C|B7"),
    ("frozen", "Gadd6|Gadd6|Cmaj9/G|Cmaj9/G|Em7/G|Em7/G|Am9/G|D9sus"),
    ("last", "Em9|Cmaj9|Gadd6|D9/F#|Em9|Cmaj9|Am9|Bm7"),
    ("last goes on", "Cmaj9|D9|Em7|Gadd6/B|Am9|Cm69|Gadd6/D|D9sus"),
    ("end", "Gadd6|Cmaj9|Em9|Am9|Gadd6|Em7|Gadd6|Em7"),
]

# Melodies, one bar between two |, see score.melody()
CRYSTALS = """\
r 4|r 1 D5 .25 G5 .25 r 1 A5 .5 r 1
r 4|r 1 E5 .25 A5 .25 r .5 D6 .5 r 1.5
r 1 D5 .25 G5 .25 r .5 B5 1 r 1|r 1.5 B4 .25 F#5 .25 r .5 G5 .5 r 1
r 1 C5 .25 E5 .25 r .5 B5 1 r 1|r .5 G5 .25 C6 .25 r 1 A5 1 r 1"""
THEME = """\
E5 .5 B5 .5 r 1 A5 1 r 1|G5 .5 E5 .5 r 1 B4 1 r 1
D5 .5 B5 .5 r 1 A5 .5 G5 .5 r 1|F#5 1.5 r 2.5
E5 .5 B5 .5 r 1 D6 1 r 1|B5 .5 G5 .5 r 1 E5 1 r 1
C5 .5 E5 .5 r 1 B5 .5 A5 .5 r 1|F#5 1 D5 1 r 2"""
THEME_ANSWERS = """\
r 4|r 3 D4 .5 G4 .5
r 4|r 2 A4 .5 E4 .5 D4 1
r 4|r 3 B3 .5 G4 .5
r 4|r 2 A4 .25 F#4 .25 D4 .5 B3 1"""
THEME_GOES_ON = """\
E5 .5 G5 .5 r .5 B5 1.5 r 1|F#5 .5 A5 .5 r .5 D6 1.5 r 1
G5 .5 B5 .5 r .5 E6 1.5 r 1|D6 1 B5 1 r 2
C6 .5 A5 .5 r .5 E5 1.5 r 1|D5 .5 G5 .5 r .5 Eb5 1.5 r 1
B4 .5 D5 .5 G5 1 A5 1 r 1|G5 1.5 r 2.5"""
GOES_ON_ANSWERS = """\
r 3 G4 .5 D4 .5|r 3 E4 .5 F#4 .5
r 3 B4 .5 G4 .5|r 2 G4 .5 A4 .5 D5 1
r 3 C5 .5 G4 .5|r 3 A4 .5 G4 .5
r 3 D4 .5 E4 .5|r 1.5 C5 .5 A4 .5 G4 .5 E4 1"""
ANSWERS_AGAIN = """\
r 3.5 G4 .5|r 3 E4 .25 F#4 .25 A4 .5
r 3.5 B4 .5|r 2 G4 .5 A4 .5 D5 1
r 3.5 C5 .5|r 3 G4 .25 A4 .25 G4 .5
r 3 E4 .5 D4 .5|r 1.5 C#5 .5 B4 .5 A4 .5 F#4 1"""
CRACKS = """\
B4 .25 E5 .25 G5 .5 r 1 D5 .25 F#5 .25 A5 .5 r 1
D5 .25 G5 .25 B5 .5 r 1 G5 .25 B5 .25 D6 .5 r 1
r 4|r 2 E5 .25 B5 .25 r .5 C6 .5 r .5
r 4|r 2 D5 .25 A5 .25 r .5 B5 .5 r .5
r 1 C5 .25 G5 .25 r .5 E5 .25 A5 .25 r .5 C6 .5 r .5
r 1.5 E5 .25 G5 .25 r .5 C6 .5 A5 1"""
CRACKS_PIANO = """\
r 4|r 4
G4 .5 D4 .5 r 1 A4 .5 F#4 .5 r 1|C5 .5 B4 .5 r 3
B4 .5 G4 .5 r 1 A4 .5 D4 .5 r 1|E4 .5 B4 .5 r 3
r 4|r 4"""
LOW_THEME = """\
E4 .5 B4 .5 r 1 A4 .5 G4 .5 D4 1|G4 .5 E4 .5 r 1 B3 1 r 1
D4 .5 B4 .5 r 1 A4 .5 G4 .5 E4 1|F#4 1.5 r 2.5
E4 .5 B4 .5 r 1 D5 .5 B4 .5 F#4 1|B4 .5 G4 .5 r 1 E4 1 r 1
C4 .5 E4 .5 r 1 B4 .5 A4 .5 G4 1|F#4 1 D4 1 r 2"""
LOW_THEME_CELESTA = """\
r 1 D5 .5 r 2.5|r 1 D5 .5 r 1.5 G5 .5 B5 .5
r 1 C5 .5 r 2.5|r 2 A5 .5 F#5 .5 D5 1
r 1 G5 .5 r 2.5|r 1 E5 .5 r 1.5 G5 .5 D6 .5
r 1 G5 .5 r 2.5|r 2 A5 .25 B5 .25 F#5 .5 B4 1"""
LOW_GOES_ON = """\
E5 .5 B5 .5 r .5 G5 1 B5 .5 D6 1|F#5 .5 A5 .5 r .5 D6 1 C6 .5 A5 1
G5 .5 B5 .5 r .5 E6 1 B5 .5 G5 1|B5 1 D6 1 r 1 G5 .5 A5 .5
C6 .5 A5 .5 r .5 E5 1 G5 .5 B5 1|D5 .5 G5 .5 r .5 Eb5 1 D5 .5 C5 1
B4 .5 D5 .5 G5 1 A5 .5 G5 .5 D5 1|F#5 1.5 D#5 .5 r 2"""
MIDDLE = """\
D4 1 G4 1 B4 2|A4 1.5 G4 .5 E4 2
G4 1 B4 1 E5 2|D5 3 G4 1
B4 1 D5 1 F#5 2|E5 1.5 D5 .5 A4 2
B4 1 A4 1 C5 1 E5 1|D5 3 r 1"""
MIDDLE_CELESTA = """\
r 4|r 3 B5 .25 G5 .25 r .5
r 4|r 2 A5 .25 D6 .25 r .5 G5 .5 r .5
r 4|r 3 G5 .25 C6 .25 r .5
r 4|r 2 G5 .25 E5 .25 r .5 A4 .5 r .5"""
MIDDLE_GOES_ON = """\
D5 1 B5 2 A5 1|F#5 1 A5 2 D5 1
E5 1 C6 2 A5 1|G5 3 D5 1
F5 1 D6 2 Bb5 1|B5 3 r 1
C6 1 B5 1 E5 2|F#5 2 D#5 2"""
MIDDLE_BELOW = """\
G4 2 D4 2|A4 2 F#4 2
G4 2 A4 2|E4 2 C4 2
Bb4 2 F4 2|G4 2 B4 1 D5 1
C5 2 G4 2|A4 2 B4 1 A4 1"""
FROZEN = """\
r 4|r 1 B5 1 D6 2
r 1.5 E5 .25 G5 .25 r 2|r 1 B5 1 G5 2
r 4|r 1 F#5 1 B5 2
r 1.5 C5 .25 E5 .25 r 2|r 1 A5 1 G5 2"""
FROZEN_PIANO = """\
r 1 G3 1 A3 2|r 4
r 2 D4 2|r 3 E4 1
r 1 B3 1 D4 2|r 4
r 2 G4 2|r 2 C5 1 r 1"""
LAST_BELOW = """\
B4 .5 G4 .5 r 1 D4 1 r 1|E4 .5 G4 .5 r 1 D5 1 r 1
B4 .5 D4 .5 r 1 E4 .5 G4 .5 r 1|A4 1.5 C5 .5 E5 .5 r 1.5
B4 .5 G4 .5 r 1 F#4 1 r 1|E4 .5 G4 .5 r 1 B4 1 r 1
A4 .5 C5 .5 r 1 G4 .5 C5 .5 r 1|D5 1 B4 1 A4 .5 F#4 .5 D4 1"""
LAST_GOES_ON = """\
E5 .5 G5 .5 r .5 B5 1.5 E6 1|D6 .5 A5 .5 r .5 F#5 1.5 A5 1
B5 .5 E6 .5 r .5 G5 1.5 B5 1|D6 1.5 B5 .5 G5 1 r 1
C6 .5 E5 .5 r .5 A5 1.5 C6 1|D6 .5 G5 .5 r .5 Eb5 1.5 G5 1
B5 .5 D5 .5 r .5 G5 1 A5 .5 B5 1|G5 1 A5 1 r 2"""
LAST_BELOW_GOES_ON = """\
G4 .5 E4 .5 r .5 D4 1.5 r 1|F#4 .5 A4 .5 r .5 C5 1.5 r 1
B4 .5 G4 .5 r .5 G4 1.5 r 1|B4 1 D5 1 G4 .5 A4 .5 B4 1
A4 .5 C5 .5 r .5 G4 1.5 r 1|A4 .5 D5 .5 r .5 C5 1.5 r 1
G4 .5 B4 .5 E4 1 D4 1 r 1|C5 1.5 A4 .5 G4 .5 E4 .5 r 1"""
END = """\
r 1 D5 .25 G5 .25 r .5 B5 1 r 1|r 1.5 B4 .25 E5 .25 r .5 G5 .5 r 1
r 1 E5 .25 F#5 .25 r .5 B5 1 r 1|r 4
r 1 D5 .25 G5 .25 r 1 A5 .5 r 1|r 4
r 1 G5 .25 D5 .25 r 1 E5 .5 r 1|B5 4"""
LEADS = {
    "opening": CRYSTALS,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "cracks": CRACKS,
    "low theme": LOW_THEME,
    "low theme goes on": LOW_GOES_ON,
    "middle": MIDDLE,
    "middle goes on": MIDDLE_GOES_ON,
    "frozen": FROZEN,
    "last": THEME,
    "last goes on": LAST_GOES_ON,
    "end": END,
}

DRY = Touch(0.9, 3, 0, 0.004)
RINGING = Touch(1.4, 2, 0, 0.006)
SUNG = Touch(1, 2, 0, 0.006)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("celesta", "opening", CRYSTALS, 66, RINGING),
    ("celesta", "theme", THEME, 78, DRY),
    ("answers", "theme", THEME_ANSWERS, 62, DRY),
    ("celesta", "theme goes on", THEME_GOES_ON, 82, DRY),
    ("answers", "theme goes on", GOES_ON_ANSWERS, 64, DRY),
    ("celesta", "cracks", CRACKS, 78, DRY),
    ("piano", "cracks", CRACKS_PIANO, 74, DRY),
    ("piano", "low theme", LOW_THEME, 78, DRY),
    ("crystals", "low theme", LOW_THEME_CELESTA, 62, DRY),
    ("celesta", "low theme goes on", LOW_GOES_ON, 84, DRY),
    ("answers", "low theme goes on", ANSWERS_AGAIN, 60, DRY),
    ("piano", "middle", MIDDLE, 78, SUNG),
    ("crystals", "middle", MIDDLE_CELESTA, 62, DRY),
    ("celesta", "middle goes on", MIDDLE_GOES_ON, 84, SUNG),
    ("answers", "middle goes on", MIDDLE_BELOW, 66, SUNG),
    ("celesta", "frozen", FROZEN, 66, RINGING),
    ("piano", "frozen", FROZEN_PIANO, 62, RINGING),
    ("celesta", "last", THEME, 84, DRY),
    ("answers", "last", LAST_BELOW, 72, DRY),
    ("celesta", "last goes on", LAST_GOES_ON, 88, DRY),
    ("answers", "last goes on", LAST_BELOW_GOES_ON, 74, DRY),
    ("celesta", "end", END, 64, RINGING),
]

Rhythm = list[Hit]


def _struck(beats: list[float], length: float, velocity: float) -> Rhythm:
    return [Hit(at, length, velocity) for at in beats]


HELD: Rhythm = [Hit(0, 3.6, 54)]
TWICE: Rhythm = [Hit(0, 1.8, 54), Hit(2, 1.6, 50)]
CUT: Rhythm = [*_struck([0], 1.2, 56), *_struck([1.75, 2, 2.75], 0.2, 52)]
CUT_AGAIN: Rhythm = [
    *_struck([0], 0.2, 56),
    *_struck([0.75, 1.5], 0.2, 50),
    Hit(2, 1.6, 54),
]
# The chord sticks and gets softer
STUCK: Rhythm = [Hit(0, 1.4, 56), *[Hit(2 + n / 6, 0.12, 62 - 5 * n) for n in range(8)]]
# The chords of the FM piano, by section, for bars that come in turn
CHORDS: dict[str, list[Rhythm]] = {
    "opening": [[]] * 4 + [HELD],
    "theme": [HELD, HELD, HELD, TWICE],
    "theme goes on": [CUT, HELD, CUT, TWICE],
    "cracks": [CUT_AGAIN, CUT, CUT_AGAIN, STUCK],
    "low theme": [[Hit(0, 1.8, 48)]],
    "low theme goes on": [CUT, CUT_AGAIN, CUT, CUT_AGAIN, CUT, STUCK, CUT, HELD],
    "middle": [HELD],
    "middle goes on": [TWICE],
    "frozen": [HELD],
    "last": [CUT, HELD],
    "last goes on": [CUT, CUT_AGAIN, CUT, STUCK],
    "end": [HELD, HELD, HELD, HELD, [Hit(0, 3.6, 46)], [Hit(0, 3.6, 44)], HELD, HELD],
}
LOWEST_CHORD = 52

# The left hand of the FM piano: a rhythm and, for each stroke, the steps above the root
Figure = tuple[Rhythm, list[int]]
ONCE: Figure = ([Hit(0, 3.6, 76)], [0])
SPOKEN: Figure = ([Hit(0, 1.4, 78), Hit(1.75, 0.2, 60), Hit(2.5, 1.2, 70)], [0, 0, 7])
STUMBLING: Figure = (
    [Hit(0, 0.6, 78), Hit(0.75, 0.2, 58), Hit(1.5, 0.9, 72), Hit(3.25, 0.5, 64)],
    [0, 0, 7, 0],
)
HALVES: Figure = ([Hit(0, 1.8, 76), Hit(2, 1.7, 72)], [0, 0])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [ONCE] * 4,
    "theme": [ONCE],
    "theme goes on": [SPOKEN, ONCE],
    "cracks": [HALVES, STUMBLING],
    "low theme": [SPOKEN, STUMBLING],
    "low theme goes on": [STUMBLING, SPOKEN],
    "middle": [ONCE, SPOKEN],
    "middle goes on": [SPOKEN, SPOKEN, SPOKEN, STUMBLING],
    "frozen": [NONE],
    "last": [SPOKEN, STUMBLING],
    "last goes on": [STUMBLING, SPOKEN],
    "end": [ONCE, ONCE, ONCE, ONCE, NONE, NONE, NONE, NONE],
}
LOWEST_BASS = 40

# The hum, wherever G belongs to the chord: where it sounds in its bars, in beats
STEADY = ((0.0, 3.9),)
FLICKERING = ((0.0, 1.4), (1.5, 0.2), (2.0, 1.6))
HUMMING: dict[str, tuple[tuple[float, float], ...]] = {
    "opening": STEADY,
    "theme": STEADY,
    "cracks": FLICKERING,
    "low theme": FLICKERING,
    "middle": STEADY,
    "frozen": STEADY,
    "last": FLICKERING,
    "end": STEADY,
}
HUM_NOTE = "G2"
RUBBING = (pitch("A2"), pitch("F2"))  # a bass on them would beat against the hum

# Drums in sixteenths, see score.steps(): they leave holes and stumble in them
DRUMS: Patterns = {
    "theme goes on": {
        "kick": ["x......o........", "x.........o....."],
        "rim": ["........o.......", "........o.....g."],
        "hat": ["....o...g...o...", "....o.g.....o..."],
    },
    "cracks": {
        "kick": [
            "x..o............",
            "x.....o.........",
            "x..o......o.....",
            "x...............",
        ],
        "snare": ["........o.......", "...........o...."],
        "hat": ["..o.o.....o.....", "....o.o.g......."],
    },
    "low theme": {
        "kick": ["x......o..o.....", "x..o......o....."],
        "snare": ["........o.......", "........o....g.."],
        "hat": ["....o...o...o.g.", "..o.o.....o.o..."],
    },
    "low theme goes on": {
        "kick": ["x......o..o.....", "x..o...o..o....."],
        "snare": ["........o.....g.", "........o..g...."],
        "rim": ["....g........g..", ".....g......g..."],
        "hat": ["..o.o.g.o...o.g.", "..o.o...g.o.o..."],
    },
    "middle": {
        "kick": ["x...............", "x.........o....."],
        "rim": ["........o......."],
        "hat": ["", "............o..."],
    },
    "middle goes on": {
        "kick": ["x.........o.....", "x......o........"],
        "rim": ["........o.......", "........o....g.."],
        "hat": ["....o.......o..."],
    },
    "last": {
        "kick": ["x......o..o.....", "x..o......o....."],
        "snare": ["........o.......", "........o....g.."],
        "hat": ["..o.o...o...o.g.", "....o.g...o.o..."],
    },
    "last goes on": {
        "kick": ["x......o..o.....", "x..o...o..o....."],
        "snare": ["........o.....g.", "........o..g...."],
        "rim": ["....g........g..", ".....g......g..."],
        "hat": ["..o.o.g.o...o.g.", "..o.o.g.g.o.o..."],
    },
}
FILLS: Fills = {
    ("theme", 4): {"kick": "o..............."},
    ("theme", 5): {"kick": "o.........o....."},
    ("theme", 6): {"kick": "o...............", "rim": "........o......."},
    ("theme", 7): {"kick": "o.........o.....", "rim": "........o......."},
    ("middle goes on", 7): {"kick": "x...............", "rim": "", "hat": ""},
    ("last goes on", 7): {
        "kick": "x...............",
        "snare": "",
        "hat": "",
        "rim": "",
    },
    ("end", 0): {"kick": "o..............."},
    ("end", 1): {"kick": "o...............", "rim": "........g......."},
    ("end", 2): {"kick": "o..............."},
}


class Stumble(NamedTuple):
    """A stroke that sticks: quick repeats, each one softer or louder than the last."""

    part: str
    section: str
    bar: int
    beat: float
    strokes: int
    step: float  # beats between two strokes
    velocities: tuple[int, int]  # of the first and the last stroke


STUMBLES = [
    Stumble("hat", "theme", 7, 3, 6, 1 / 6, (30, 58)),
    Stumble("hat", "theme goes on", 3, 3, 8, 1 / 8, (58, 28)),
    Stumble("rim", "theme goes on", 7, 2, 6, 1 / 6, (56, 26)),
    Stumble("hat", "cracks", 1, 3, 8, 1 / 8, (28, 60)),
    Stumble("rim", "cracks", 3, 1, 5, 1 / 5, (58, 26)),
    Stumble("snare", "cracks", 5, 3, 4, 1 / 8, (50, 26)),
    Stumble("hat", "cracks", 7, 2, 12, 1 / 6, (60, 24)),
    Stumble("hat", "low theme", 3, 3, 6, 1 / 6, (30, 60)),
    Stumble("rim", "low theme", 7, 2.5, 8, 1 / 8, (56, 24)),
    Stumble("hat", "low theme goes on", 3, 2, 5, 1 / 5, (60, 30)),
    Stumble("snare", "low theme goes on", 7, 3, 6, 1 / 6, (30, 58)),
    Stumble("hat", "middle", 7, 3, 8, 1 / 8, (28, 56)),
    Stumble("hat", "middle goes on", 3, 3, 6, 1 / 6, (56, 26)),
    Stumble("hat", "last", 3, 3, 8, 1 / 8, (30, 60)),
    Stumble("rim", "last", 7, 2, 6, 1 / 6, (56, 26)),
    Stumble("hat", "last goes on", 3, 2, 10, 1 / 5, (60, 26)),
    Stumble("hat", "last goes on", 5, 3, 8, 1 / 8, (28, 60)),
]
LAST_CHORD = ("E3", "B3", "G4")


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=273)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    accompany(score)
    hum(score)
    last = (len(score.bars) - 1) * BEATS
    for name in LAST_CHORD:
        score.note("chords", Stroke(last, 3.8, pitch(name), 50), 0.008)
    drums(score, DRUMS, FILLS, KEYS)
    for stumble in STUMBLES:
        _stumble(score, stumble)
    return score


def accompany(score: Score) -> None:
    """The chords and the left hand of the FM piano."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        number = bar - score.sections[section]
        rhythm = CHORDS[section][number % len(CHORDS[section])]
        band.chords("chords", bar, rhythm, LOWEST_CHORD)
        line, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, line, above, LOWEST_BASS)


def hum(score: Score) -> None:
    """The transformer hums where its note belongs to every chord and rubs nowhere."""
    note = pitch(HUM_NOTE)
    for bar in range(len(score.bars)):
        pieces = HUMMING.get(score.section(bar), ())
        chords = score.chords(bar)
        beating = any(low in {tone % 12 for tone in RUBBING} for low, *_ in chords)
        if not beating and all(note % 12 in tones for _, tones, *_ in chords):
            for start, length in pieces:
                score.note("hum", Stroke(bar * BEATS + start, length, note, 80), 0)


def _stumble(score: Score, stumble: Stumble) -> None:
    first = (score.sections[stumble.section] + stumble.bar) * BEATS + stumble.beat
    start, end = stumble.velocities
    for number in range(stumble.strokes):
        velocity = start + (end - start) * number / (stumble.strokes - 1)
        beat = first + number * stumble.step
        stroke = Stroke(beat, stumble.step * 0.8, KEYS[stumble.part], velocity)
        score.note(stumble.part, stroke, 0)


def celesta(part: str, level: float, pan: float) -> Track:
    """The celesta, dry, with a short trace of an echo."""
    return Track(
        sampled(part, CELESTA),
        level,
        room=0.22,
        low=200,
        high=8000,
        pan=pan,
        width=0.7,
        echo=echo(TEMPO, 0.3, 0.22),
    )


def piano(part: str, level: float, pan: float, room: float = 0.2) -> Track:
    """The FM piano."""
    sound = sampled(part, FM_PIANO)
    return Track(sound, level, room=room, low=70, high=6000, pan=pan, width=0.7)


def drum(part: str, level: float, low: float, high: float) -> Track:
    """A drum of the drum machine."""
    sound = Instrument(part, DRUM_MACHINE, 110, 64, drums=True)
    return Track(sound, level, room=0.12, low=low, high=high)


MIX = Mix(
    tracks={
        "celesta": celesta("celesta", -18.5, 0.05),
        "crystals": celesta("crystals", -25, 0.28),
        "piano": piano("piano", -19.5, -0.08),
        "answers": piano("answers", -23.5, -0.15),
        "chords": piano("chords", -26, -0.2, 0.35),
        "bass": piano("bass", -23, 0, 0.08)._replace(low=40, width=0.2, high=2500),
        "hum": Track(HUM, -29, room=0.1, low=60),
        "kick": drum("kick", -23, 35, 2500),
        "snare": drum("snare", -28.5, 150, 5000),
        "rim": drum("rim", -29.5, 200, 4500),
        "hat": drum("hat", -36, 1500, 7500)._replace(pan=0.2),
    },
    gains=((0, 0), (96, 0)),
    room=1.8,
    ring=3,
)

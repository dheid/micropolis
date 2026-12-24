"""The megalopolis by day "Grade Separation": G and B flat major, 112 BPM, 128 bars.

Orchestral breakbeat. Where roads cross on different levels, nobody has to wait. So here
everything runs at once: three gears of mallets strike every third, fourth and fifth
sixteenth and all meet only after 60 of them, a little less than four bars. Above them
the strings sing in long notes, as if nothing of this were any trouble. Bars from 1:

- 1-8 opening: the gears start one after the other, of five, of four, of three
- 9-16 the theme of the strings, bass and beat enter
- 17-24 the theme goes on, on the digital lead, the trombone answers it
- 25-32 interchange: a dry riff of the trombone over gears and beat, no strings
- 33-40 the theme on the lead over minor chords, the strings answer
- 41-48 the strings climb down over a falling bass, more trombone
- 49-64 solo of the marimba, at first over bass and beat alone
- 65-72 B flat major: half the beat, a long melody of the trombone
- 73-80 the strings take over, chords change above a bass that stays
- 81-92 underpass: no beat and no bass, two gears and a distant melody
- 93-112 the last theme with strings, lead and trombone over all gears
- 113-120 way out: the gears stop one after the other, then the beat
- 121-128 end: the gear of five is left, slows down and stops on the last chord

The leitmotif G A B D, hidden: the top notes of the broken chords of the marimba in
bars 27-28 (disguise 5), syncopated on the trombone over A minor in bar 47 (3), and the
first notes of the run of the marimba into bar 93 (4).
"""

from typing import NamedTuple

import palette
from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import MARIMBA, sampled
from score import BEATS, PLAIN, Instrument, Score, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Grade Separation"
TEMPO = 112
SLOWEST = 84  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
XYLOPHONE, FAST_STRINGS, TROMBONE = 13, 48, 57  # programs
STANDARD_KIT, ROOM_KIT = 0, 8
KEYS = {"kick": 36, "snare": 38, "stick": 37, "hat": 42}

FORM = [
    ("opening", "Gadd6|Gadd6|Em7|A9sus|Cmaj9|Bm7|Am9|D9sus"),
    ("theme", "Gadd6|D/F#|Am9 D9sus|Gadd6/B|Cmaj9|Bm7 Em7|Am9 D9|Gadd6/D"),
    ("theme goes on", "Cmaj9|D9/C|Bm7|E7|Am9|Cm6|Gadd6/D Em7|A9 D9sus"),
    ("interchange", "Em9|Em9|Cmaj9|Cmaj9|Em9|Em9|Am9|D9sus"),
    ("other side", "Em9|Bm7|Fmaj9|Em7/G|Cmaj9|Gmaj9/B|Am9 D9|Bbmaj9"),
    ("stairs", "Gmaj9|Gmaj9/F#|Em9|Em9/D|Cmaj9|Bm7|Am9|D9sus"),
    ("solo", "Em9|A9|Em9|A9|Cmaj9|Bm7|Am9|D7b9"),
    ("solo goes on", "Gmaj9|Fmaj9|Ebmaj9|D9sus|Cmaj9|Cm6|Bm7 E7b9|Am9 D9"),
    ("middle", "Bbmaj9|Bbadd6|Gm7|Gm7|Ebmaj9|Dm7|Cm9|F9sus"),
    (
        "middle goes on",
        "Bbmaj9|Abmaj9/Bb|F#maj9/Bb|Abmaj9/Bb|Ebmaj9|Dm7 G7|Cm9|D9sus",
    ),
    (
        "underpass",
        "Em9|Em9|Cmaj9|Cmaj9|Am9|Am9|Ebmaj9|Ebmaj9|Em7|Cmaj9|Am9|D9sus",
    ),
    ("last", "Gadd6|D/F#|Am7 D9sus|Gadd6/B|Cmaj9|Bm7 Em7|Am7 D9|Gadd6/D"),
    ("last goes on", "Cmaj9|D9/C|Bm7|E7|Am9|Cm6|Gadd6/D Em7|A9 D9sus"),
    ("top", "Gadd6/B|Cmaj9|Am7 D9|Gadd6"),
    ("way out", "Em9|Bm7|Cmaj9|Gadd6/B|Am9|Em9|Cmaj9|D9sus"),
    ("end", "Gadd6|Em7|Cadd6|D9sus|Gadd6|Em7|A9sus|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
D5 1.5 B4 .5 G5 2|F#5 1 D5 1 A4 2|C5 1.5 A4 .5 E5 1.5 D5 .5|B4 3 r 1
D5 1.5 B4 .5 G5 1.5 A5 .5|B5 1 F#5 1 D5 2|E5 1.5 G5 .5 F#5 1 E5 1|D5 3 r 1"""
GOES_ON = """\
G5 1.5 E5 .5 D5 1 B4 1|A4 1 C5 1 F#5 2|A5 1.5 F#5 .5 D5 2|D5 1 B4 1 G#4 2
C5 1.5 E5 .5 G5 1 E5 1|Eb5 1 C5 1 A4 2|B4 1 D5 1 E5 1 G5 1|E5 1 C#5 1 D5 2"""
TROMBONE_ANSWERS = """\
r 4|r 3 D4 .5 F#4 .5|A4 2 r 2|r 2 E4 1 G#4 1
A4 2 r 2|r 3 G4 .5 A4 .5|r 4|r 3 A3 .5 C4 .5"""
RIFF = """\
r 4|r 4|r 4|r 4
E4 .5 r .5 D4 .5 B3 .5 r .5 E4 .5 G4 1|r 1.5 F#4 .5 D4 .5 B3 .5 r 1
C4 .5 r .5 E4 .5 G4 .5 r .5 E4 .5 A4 1|r 1.5 G4 .5 E4 .5 D4 .5 r 1"""
FIRST_RIFF = """\
E4 .5 r .5 D4 .5 B3 .5 r .5 E4 .5 G4 1|r 1.5 F#4 .5 D4 .5 E4 .5 r 1"""
MOTIF_BROKEN = """\
C4 .25 E4 .25 G4 .75 E4 .25 C4 .5 C4 .25 E4 .25 A4 .75 E4 .25 C4 .5
E4 .25 G4 .25 B4 .75 G4 .25 E4 .5 E4 .25 G4 .25 D5 .75 B4 .25 G4 .5"""
SIDE_ANSWERS = """\
r 4|r 2 B4 .5 D5 .5 F#5 1|r 4|r 1 E5 .5 G5 .5 D5 2
r 4|r 2 D5 .5 G5 .5 B5 1|r 4|r 1 F5 .5 A5 .5 G5 2"""
STAIRS = """\
B5 1.5 G5 .5 D5 2|A5 1 F#5 1 D5 2|G5 1.5 E5 .5 B4 2|F#5 1 E5 1 B4 2
E5 .5 G5 .5 B5 1 A5 1 G5 1|F#5 1.5 D5 .5 B4 2|C5 1 E5 1 G5 2|A5 3 r 1"""
STAIRS_BELOW = """\
D4 3 r 1|D4 2 A3 2|B3 3 r 1|D4 2 G4 2
E4 3 r 1|D4 2 F#4 2|r .75 G4 .5 A4 .75 B4 .5 D5 1.5|C5 1 A4 1 G4 1 r 1"""
SOLO = """\
r .5 B4 .25 D5 .25 G5 .5 E5 .5 r .5 F#5 .5 D5 1|E5 .5 C#5 .25 B4 .25 A4 .5 G4 .5 r 2
r 1 E4 .25 G4 .25 B4 .5 D5 .75 C#5 .25 B4 .5 G4 .5|A4 .5 r .5 C#5 .5 E5 1 r 1.5
G5 .5 E5 .5 r .5 D5 .5 B4 .25 C5 .25 D5 .5 E5 1|D5 .75 F#5 .75 A5 .5 r 2
r .5 C5 .5 B4 .25 A4 .25 E4 .5 G4 .5 A4 .5 B4 .5 C5 .5
Eb5 .75 D5 .25 C5 .5 A4 .5 F#4 .5 r 1.5"""
SOLO_GOES_ON = """\
r .5 D4 .5 F#4 .25 A4 .25 B4 .5 D5 .5 F#5 .5 A5 1|G5 .5 E5 .5 C5 .5 A4 .5 r 2
r .5 G4 .25 Bb4 .25 D5 .5 F5 .5 G5 .75 F5 .25 D5 .5 Bb4 .5|C5 .5 G4 .5 A4 1 r 2
E5 .25 G5 .25 E5 .5 r .25 D5 .25 E5 .5 D5 .5 B4 .5 r 1|Eb5 .5 C5 .5 A4 .5 G4 .5 C5 1 r 1
D5 .5 F#5 .5 A5 .5 F#5 .5 G#5 .5 F5 .5 D5 .5 B4 .5|C5 1 E5 .5 F#5 .5 r 2"""
MIDDLE = """\
F3 1.5 Bb3 .5 D4 2|C4 1 Bb3 1 F4 2|D4 1.5 Bb3 .5 G3 2|Bb3 1 C4 1 D4 2
G4 1.5 F4 .5 D4 2|F4 1 D4 1 C4 1 A3 1|Eb4 1.5 D4 .5 C4 1 G3 1|C4 3 r 1"""
MIDDLE_GOES_ON = """\
D5 1.5 F5 .5 A5 2|G5 1.5 Eb5 .5 C5 2|Db5 1.5 F5 .5 Ab5 2|G5 1 Eb5 1 Bb4 2
G5 1.5 F5 .5 D5 1 Bb4 1|A4 1 C5 1 B4 1 G4 1|G4 1 Bb4 1 D5 1 Eb5 1|D5 1 C5 1 A4 1 r 1"""
MIDDLE_BELOW = """\
F4 3 r 1|Eb4 3 r 1|F4 3 r 1|Eb4 3 r 1
Bb3 2 D4 2|F4 2 D4 2|Eb4 2 C4 2|D4 3 r 1"""
FAR = """\
r 4|r 1 B4 1 E5 2|D5 3 r 1|r 4
r 4|r 1 C5 1 E5 2|D5 1.5 Bb4 .5 G4 2|r 4
B4 1 E5 1 G5 2|E5 1.5 D5 .5 B4 2|C5 1 E5 1 A5 2|G5 2 r 2"""
RUN = """\
r 1 G4 .5 A4 .5 B4 .5 D5 .5 E5 .5 F#5 .5"""
SECOND_VOICE = """\
B4 1.5 G4 .5 D5 2|D5 1 A4 1 F#4 2|A4 1.5 E4 .5 C5 1.5 A4 .5|G4 3 r 1
B4 1.5 G4 .5 E5 1.5 E5 .5|F#5 1 D5 1 B4 2|C5 1.5 E5 .5 D5 1 C5 1|B4 3 r 1"""
LAST_TROMBONE = """\
r 4|r 4|r 4|r 1 D4 .5 E4 .5 G4 1 B4 1
G4 2 E4 2|r 4|r 4|r 1 D4 .5 G4 .5 B4 1 G4 1"""
LAST_GOES_ON = """\
G5 1.5 E5 .5 D5 1 B4 1|A4 1 C5 1 F#5 2|A5 1.5 F#5 .5 D5 2|G#5 1 E5 1 D5 2
C5 1.5 E5 .5 G5 1 A5 1|G5 1 Eb5 1 C5 2|B4 1 D5 1 G5 1 B5 1|A5 1 E5 1 G5 2"""
SECOND_GOES_ON = """\
E5 1.5 B4 .5 G4 1 G4 1|F#4 1 A4 1 D5 2|F#5 1.5 D5 .5 A4 2|B4 3 r 1
A4 1.5 C5 .5 E5 1 E5 1|Eb5 1 C5 1 G4 2|G4 1 B4 1 E5 1 G5 1|E5 1 C#5 1 D5 2"""
LAST_TROMBONE_GOES_ON = """\
r 4|r 3 D4 .5 F#4 .5|A4 2 F#4 2|E4 2 G#4 2
A4 3 r 1|r 1 G4 1 A4 2|G4 2 B4 2|C#5 1 A4 1 G4 2"""
TOP = "B5 1.5 G5 .5 D5 2|E5 1 G5 1 B5 2|A5 1 E5 1 F#5 1 A5 1|G5 3 r 1"
SECOND_TOP = "G5 1.5 D5 .5 B4 2|B4 1 E5 1 G5 2|E5 1 C5 1 C5 1 E5 1|D5 3 r 1"
TROMBONE_TOP = "D4 2 G4 2|G4 2 E4 2|E4 2 F#4 2|G4 3 r 1"
WAY_OUT = """\
D5 1.5 B4 .5 G4 2|r 4|E5 1.5 D5 .5 B4 2|r 4
C5 1.5 B4 .5 E4 2|r 4|r 4|r 4"""
WAY_OUT_BELOW = """\
r 4|F#4 1.5 D4 .5 B3 2|r 4|G4 1.5 D4 .5 B3 2
r 4|r 4|E4 1.5 D4 .5 G3 2|A3 3 r 1"""
END = """\
B4 4|G4 3 r 1|A4 2 G4 2|A4 3 r 1|D5 4|B4 3 r 1|A4 4|r 4"""
LEADS = {
    "theme": THEME,
    "theme goes on": GOES_ON,
    "interchange": RIFF,
    "other side": THEME,
    "stairs": STAIRS,
    "solo": SOLO,
    "solo goes on": SOLO_GOES_ON,
    "middle": MIDDLE,
    "middle goes on": MIDDLE_GOES_ON,
    "underpass": FAR,
    "last": THEME,
    "last goes on": LAST_GOES_ON,
    "top": TOP,
    "way out": WAY_OUT,
    "end": END,
}

BOWED = Touch(1.02, 3, -0.08, 0.009)
BLOWN = Touch(0.98, 3, -0.1, 0.008)
DRY = Touch(0.7, 4, -0.03, 0.004)
STRUCK = Touch(1.1, 4, 0, 0.006)
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("strings", "theme", 0, THEME, 78, BOWED),
    ("lead", "theme goes on", 0, GOES_ON, 82, PLAIN),
    ("trombone", "theme goes on", 0, TROMBONE_ANSWERS, 60, BLOWN),
    ("trombone", "interchange", 0, FIRST_RIFF, 82, DRY),
    ("solo", "interchange", 2, MOTIF_BROKEN, 60, STRUCK),
    ("trombone", "interchange", 0, RIFF, 84, DRY),
    ("lead", "other side", 0, THEME, 80, PLAIN),
    ("strings", "other side", 0, SIDE_ANSWERS, 64, BOWED),
    ("strings", "stairs", 0, STAIRS, 80, BOWED),
    ("trombone", "stairs", 0, STAIRS_BELOW, 55, BLOWN),
    ("solo", "solo", 0, SOLO, 84, STRUCK),
    ("solo", "solo goes on", 0, SOLO_GOES_ON, 88, STRUCK),
    ("trombone", "middle", 0, MIDDLE, 72, BLOWN),
    ("strings", "middle goes on", 0, MIDDLE_GOES_ON, 78, BOWED),
    ("trombone", "middle goes on", 0, MIDDLE_BELOW, 50, BLOWN),
    ("lead", "underpass", 0, FAR, 66, PLAIN),
    ("solo", "underpass", 11, RUN, 76, STRUCK),
    ("strings", "last", 0, THEME, 82, BOWED),
    ("lead", "last", 0, SECOND_VOICE, 72, PLAIN),
    ("trombone", "last", 0, LAST_TROMBONE, 68, BLOWN),
    ("strings", "last goes on", 0, LAST_GOES_ON, 84, BOWED),
    ("lead", "last goes on", 0, SECOND_GOES_ON, 74, PLAIN),
    ("trombone", "last goes on", 0, LAST_TROMBONE_GOES_ON, 70, BLOWN),
    ("strings", "top", 0, TOP, 88, BOWED),
    ("lead", "top", 0, SECOND_TOP, 78, PLAIN),
    ("trombone", "top", 0, TROMBONE_TOP, 72, BLOWN),
    ("strings", "way out", 0, WAY_OUT, 70, BOWED),
    ("trombone", "way out", 0, WAY_OUT_BELOW, 64, BLOWN),
    ("strings", "end", 0, END, 56, BOWED),
]


class Gear(NamedTuple):
    """A wheel with a tooth every so many sixteenths, over the notes of the chord."""

    part: str
    teeth: int  # sixteenths between two strokes
    turns: str  # the notes in turn, see Band.gears()
    bottom: int
    first: int = 0  # the bars of the section in which it runs
    end: int = 99


SIXTEENTHS = 16  # in a bar
RING = 0.6  # beats
FIVES = Gear("fives", 5, "02314", 55)
FOURS = Gear("fours", 4, "0121", 45)
THREES = Gear("threes", 3, "0213", 67)
GEARS: dict[str, list[Gear]] = {
    "opening": [FIVES, FOURS._replace(first=2), THREES._replace(first=4)],
    "theme": [FIVES, FOURS],
    "theme goes on": [
        FIVES._replace(turns="1324"),
        FOURS,
        THREES._replace(turns="102"),
    ],
    "interchange": [
        FIVES._replace(turns="4231", end=2),
        FIVES._replace(turns="4231", first=4),
        FOURS._replace(end=2),
        FOURS._replace(first=4),
        THREES,
    ],
    "other side": [FOURS._replace(turns="0213"), THREES._replace(turns="0120")],
    "stairs": [FIVES._replace(turns="43210"), FOURS._replace(turns="2101")],
    "solo goes on": [THREES._replace(turns="01202")],
    "middle": [FIVES._replace(turns="20314")],
    "middle goes on": [FIVES._replace(turns="0123"), THREES._replace(first=4)],
    "underpass": [
        FIVES._replace(turns="0241"),
        THREES._replace(turns="2101", first=4, end=11),
    ],
    "last": [FIVES, FOURS, THREES._replace(turns="1020")],
    "last goes on": [
        FIVES._replace(turns="13240"),
        FOURS._replace(turns="0212"),
        THREES,
    ],
    "top": [FIVES, FOURS, THREES],
    "way out": [FIVES, FOURS._replace(end=5), THREES._replace(end=2)],
    "end": [FIVES._replace(end=6)],
}

# Who holds the chords, and how loud
HELD: dict[str, float] = {
    "opening": 44,
    "theme": 54,
    "theme goes on": 58,
    "other side": 58,
    "stairs": 60,
    "solo": 0,
    "solo goes on": 52,
    "middle": 60,
    "middle goes on": 60,
    "underpass": 48,
    "last": 66,
    "last goes on": 70,
    "top": 74,
    "way out": 56,
    "end": 50,
}
LOWEST_CHORD, LOWEST_BASS = 53, 31

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[list[Hit], list[int]]


def _figure(beats: list[float], above: list[int], length: float = 0.4) -> Figure:
    return [Hit(at, length, 90 if at in {0, 2} else 74) for at in beats], above


BROKEN_BEAT = [
    _figure([0, 0.75, 1.5, 2.5, 3.25], [0, 0, 12, 0, 7]),
    _figure([0, 0.75, 2, 2.75, 3.5], [0, 7, 0, 12, LEADING]),
]
RUNNING = [
    _figure([0, 0.5, 1.25, 2, 2.75, 3.5], [0, 12, 0, 0, 7, 12]),
    _figure([0, 0.5, 1.25, 2, 2.75, 3.5], [0, 12, 7, 0, 0, LEADING]),
]
STEPS = [_figure([0, 1.5, 2, 3.5], [0, 0, 12, 0], 0.45)]
SOLO_BASS = [
    _figure([0, 0.75, 2.5, 3], [0, 0, 7, 10]),
    _figure([0, 0.75, 1.5, 3.5], [0, 12, 0, LEADING]),
]
WIDE: list[Figure] = [([Hit(0, 2.4, 88), Hit(2.5, 1.3, 76)], [0, 0])]
STAYS: list[Figure] = [
    ([Hit(0, 1.4, 88), Hit(1.5, 0.9, 72), Hit(2.5, 1.3, 78)], [0, 0, 0])
]
BASSES: dict[str, list[Figure]] = {
    "theme": BROKEN_BEAT,
    "theme goes on": RUNNING,
    "interchange": BROKEN_BEAT,
    "other side": RUNNING,
    "stairs": STEPS,
    "solo": SOLO_BASS,
    "solo goes on": BROKEN_BEAT,
    "middle": WIDE,
    "middle goes on": STAYS,
    "last": BROKEN_BEAT,
    "last goes on": RUNNING,
    "top": STEPS,
    "way out": [*BROKEN_BEAT, *BROKEN_BEAT, *WIDE * 3, ([], [])],
}

# Drums in sixteenths, see score.steps()
BREAK = {
    "kick": ["x.x.......x..x..", "x.x...x...x....."],
    "snare": ["....x..g.g..x..g", "....x..g.g..x.g."],
    "hat": ["x.o.x.o.x.o.x.o."],
}
DRUMS: Patterns = {
    "theme": BREAK,
    "theme goes on": BREAK | {"hat": ["..x...x...x...x.", "..x...x...x.o.x."]},
    "interchange": {
        "kick": ["x..x..x...x.....", "x..x......x..x.."],
        "snare": ["....x..g.g..x..g", "....x..g.g.gx.g."],
        "hat": ["x.oox.o.x.oox.o."],
    },
    "other side": BREAK | {"kick": ["x.....x...x..x..", "x.x.......x....."]},
    "stairs": BREAK,
    "solo": {
        "kick": ["x.x.......x....."],
        "stick": ["....x..o....x...", "....x..o..o.x..."],
        "hat": ["x.o.x.o.x.o.x.o."],
    },
    "solo goes on": {
        "kick": ["x.x.......x..x..", "x.x...x...x....."],
        "stick": ["....x..o....x..o"],
        "snare": ["....o..g.g..o..g"],
        "hat": ["x.o.x.o.x.oox.o."],
    },
    "middle": {
        "kick": ["x.........x.....", "x......o..x....."],
        "stick": ["........x......."],
        "hat": ["o...o...o...o..."],
    },
    "middle goes on": {
        "kick": ["x.........x.....", "x......o..x....."],
        "snare": ["........x......g"],
        "hat": ["o...o...o...o.o."],
    },
    "last": BREAK,
    "last goes on": BREAK | {"hat": ["x.oox.o.x.oox.o."]},
    "top": BREAK,
}
FILL = {"kick": "x.x.......x.....", "snare": "....x..g.gx.x.xo"}
FILLS: Fills = {
    ("opening", 6): {"hat": "o...o...o...o..."},
    ("opening", 7): {"hat": "o.o.o.o.o.o.....", "snare": "............o.xx"},
    ("theme", 7): FILL,
    ("theme goes on", 7): {"kick": "x.x.....x.......", "snare": "....x...x.g.x..."},
    ("interchange", 3): {"snare": "....x..g.gx.x.g."},
    ("interchange", 7): FILL,
    ("other side", 7): FILL,
    ("stairs", 6): {"kick": "x.x.......x.....", "snare": "....x.......x..."},
    ("stairs", 7): {"kick": "x...............", "snare": "", "hat": "o......."},
    ("solo", 7): {"kick": "x.x.............", "stick": "....x...x.o.x..."},
    ("solo goes on", 7): {"kick": "x.......x.......", "snare": "....o...g.o.x..."},
    ("middle goes on", 7): {"kick": "x...............", "snare": "", "hat": ""},
    ("last", 7): FILL,
    ("last goes on", 7): FILL,
    ("top", 3): {
        "kick": "x.x.............",
        "snare": "....x...........",
        "hat": "x.o.",
    },
    **{
        ("way out", bar): {name: bars[0] for name, bars in BREAK.items()}
        for bar in (0, 1)
    },
    ("way out", 2): {"kick": "x.x.......x.....", "hat": "x.o.x.o.x.o.x.o."},
    ("way out", 3): {"kick": "x.x.......x.....", "hat": "o...o...o...o..."},
    ("way out", 4): {"kick": "o.........o.....", "hat": "o...o...o...o..."},
    ("way out", 5): {"kick": "o.........o....."},
}
LAST_CHORD = ("G2", "D3", "G3", "B3", "D4")


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=345)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    accompany(score)
    for name in LAST_CHORD:
        stroke = Stroke((len(score.bars) - 1) * BEATS, 5, pitch(name), 60)
        score.note("held", stroke, 0.006)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The gears, the held chords and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        number = bar - score.sections[section]
        for gear in GEARS.get(section, []):
            if gear.first <= number < gear.end:
                band.gears(gear.part, bar, turned(gear, number), gear.bottom, RING)
        velocity = HELD.get(section, 0)
        if velocity:
            hold = [Hit(at, 3.95, velocity) for _, _, at, _ in score.chords(bar)]
            band.chords("held", bar, hold, LOWEST_CHORD, 0)
        if section in BASSES:
            rhythm, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, rhythm, above, LOWEST_BASS)


def turned(gear: Gear, bar: int) -> str:
    """The sixteenths of a bar of a gear, which turns on over the bar lines."""
    signs = []
    for step in range(bar * SIXTEENTHS, (bar + 1) * SIXTEENTHS):
        tooth, missing = divmod(step, gear.teeth)
        signs.append("-" if missing else gear.turns[tooth % len(gear.turns)])
    return "".join(signs)


def mallets(part: str, program: int, level: float, pan: float) -> Track:
    """A gear of wood."""
    return Track(sampled(part, program), level, room=0.25, low=110, pan=pan, width=0.6)


def drum(part: str, kit: int, level: float, low: float, high: float) -> Track:
    """A drum of a kit of the soundfont."""
    sound = Instrument(part, kit, 110, 64, drums=True)
    return Track(sound, level, room=0.15, low=low, high=high)


MIX = Mix(
    tracks={
        "strings": Track(
            sampled("strings", FAST_STRINGS), -18.5, room=0.3, low=180, high=6000
        ),
        "lead": Track(palette.LEAD, -19, room=0.25, low=200, width=0.8, pan=0.05),
        "trombone": Track(
            sampled("trombone", TROMBONE),
            -20.5,
            room=0.3,
            low=100,
            high=5000,
            pan=-0.12,
            width=0.6,
        ),
        "solo": mallets("solo", MARIMBA, -17.5, 0.05),
        "fives": mallets("fives", MARIMBA, -24, -0.3),
        "fours": mallets("fours", MARIMBA, -25, 0),
        "threes": mallets("threes", XYLOPHONE, -28, 0.3)._replace(high=6000),
        "held": Track(
            sampled("held", FAST_STRINGS),
            -27,
            room=0.35,
            duck=0.2,
            low=140,
            high=4000,
        ),
        "bass": Track(palette.BASS, -21.5, duck=0.35, low=35, width=0.2),
        "kick": drum("kick", ROOM_KIT, -22.5, 35, 5000),
        "snare": drum("snare", STANDARD_KIT, -27, 130, 7000),
        "stick": drum("stick", STANDARD_KIT, -31, 200, 6000),
        "hat": drum("hat", STANDARD_KIT, -37, 2000, 8500)._replace(pan=0.2),
    },
    gains=(
        (0, 1.5),
        (6, 1.5),
        (8, 0),
        (116, 0),
        (121, 2.2),
        (124, 1.6),
        (128, 0.2),
    ),
    room=1.7,
)

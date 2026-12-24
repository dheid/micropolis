"""The megalopolis at dawn "Grid Reference": A minor and C major, 98 BPM, 108 bars.

Choir and orchestra without a beat. Seen from high above, the city is a grid of lamps:
a lamp is one short note of a voice that comes back at the same place of every bar.
They light up one after the other, until four rows of voices fill the grid. Above them
goes a wide theme: a long note, a quick fall, a deep note, and a climb. At the end
the sun is up and the lamps go out in turn, because nobody needs them. Bars from 1:

- 1-8 opening: one lamp more in nearly every bar, from bar 5 the strings below
- 9-16 the theme of the sopranos over a bass that stays, two rows of lamps
- 17-24 the theme goes on and climbs, horn and timpani enter
- 25-32 crossing: one melody shared note by note between the west and the east side
- 33-48 the theme on the horn over other chords, the sopranos answer from above
- 49-64 C major: the chords rise over a bass that stays on C, choir and horn in turn
- 65-76 the grid fails: one row is left, the horn plays the theme upside down
- 77-92 the last theme in two voices, the horn between them, all rows are lit
- 93-96 the highest point
- 97-108 end: the lamps go out one after the other, the last chord is held

The leitmotif, in A minor C D E G, hidden: one note in each bar of the horn in bars
17-20 (disguise 2) and the top notes of the broken chords in bars 69-70 (5).
"""

from typing import NamedTuple

from arrange import Band, Hit
from palette import sampled
from score import BEATS, Score, Stroke, Touch, melody, pitch
from studio import Mix, Track

TITLE = "Grid Reference"
TEMPO = 98
SLOWEST = 73  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
TIMPANI, SLOW_STRINGS, CHOIR_OO, HORN = 47, 49, 53, 60  # programs

FORM = [
    ("opening", "A9sus|A9sus|A9sus|A9sus|Em7|Fmaj9|Dm9|E9sus"),
    ("theme", "Am7|Em7/A|Dm9/A|Am9|Cmaj9|Fmaj9|Dm9 E9sus|Am9"),
    ("theme goes on", "Fmaj9|Gadd6|Am9|Em7|Bbmaj9|Dm7|Fmaj9 Gadd6|A9sus"),
    ("crossing", "Am9|D9/A|Fmaj9/A|D9/A|Cmaj9/G|A9/G|Fmaj9/G|E9sus"),
    ("horn", "Fmaj9|Cadd6/E|Bbmaj9|Am9|Cmaj9|D9/F#|Fmaj9 Gadd6|Em7"),
    ("horn goes on", "Fmaj9|Gadd6|Bbmaj9|Am9|Dm9|Em7|Fmaj9 Dm9|G9sus"),
    ("middle", "Cadd6|D9/C|Ebmaj9/C|Fmaj9/C|Abmaj9/C|Bbadd6/C|Am7/C|G9sus"),
    (
        "middle goes on",
        "Cadd6/G|D9/F#|Fmaj9|Em7|Abmaj9|Bbadd6|Dm9|E9sus",
    ),
    (
        "one row",
        ("Am7|Em7|Dm9|Cadd6/E|Cadd6|Cadd6|Abmaj9|Ebmaj9/G|Fmaj9|Dm9|E9sus|E9sus"),
    ),
    (
        "last",
        ("Am7 Fmaj9|Cadd6/G|Dm7 Bbmaj9|Am7|Cmaj9 Em7|Fmaj9|Dm7 E9sus|Am7 Gadd6"),
    ),
    (
        "last goes on",
        "Fmaj9|Gadd6 Em7|Am9 Fmaj9|Em7|Bbmaj9|Dm9/A|Fmaj9 Gadd6|A9sus",
    ),
    ("top", "Fmaj9|Cadd6/E|Dm9 Gadd6|Fmaj9 Gadd6"),
    (
        "end",
        ("Am7|Em7/A|Dm7/A|Am9|Fmaj9|Cadd6/E|Am9|Gadd6|A9sus|Em7|Gadd6|A9sus"),
    ),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
E5 3 D5 .5 C5 .5|G4 3 r 1|A4 1 C5 1 D5 1 F5 1|E5 3 r 1
G5 3 E5 .5 D5 .5|A4 3 r 1|C5 1 D5 1 E5 1 B4 1|A4 3 r 1"""
GOES_ON = """\
E5 3 F5 .5 E5 .5|D5 3 r 1|C5 1 D5 1 G5 1 A5 1|G5 3 r 1
F5 3 E5 .5 D5 .5|A4 3 r 1|C5 1 A4 1 B4 1 D5 1|E5 3 r 1"""
MOTIF_BELOW = "C4 4|D4 4|E4 4|G4 3 r 1|D4 4|F4 3 r 1|r 4|r 4"
# one melody for two sides of the city, which sing its notes in turn
CROSSING = """\
A4 .5 E5 .5 r .5 C5 .5 E5 .5 r .5 B4 .5 r .5|A4 .5 F#5 .5 r .5 C5 .5 E5 .5 r 1.5
A4 .5 E5 .5 r .5 C5 .5 G5 .5 r .5 E5 .5 r .5|F#5 .5 D5 .5 r .5 C5 .5 A4 .5 r 1.5
G4 .5 E5 .5 r .5 D5 .5 G5 .5 r .5 B4 .5 r .5|A4 .5 E5 .5 r .5 C#5 .5 G5 .5 r 1.5
A4 .5 C5 .5 E5 .5 G5 .5 A5 .5 r .5 G5 .5 E5 .5|F#5 .5 E5 .5 D5 .5 B4 .5 A4 1 r 1"""
HORN_THEME = """\
E4 3 D4 .5 C4 .5|G3 3 r 1|A3 1 C4 1 D4 1 F4 1|E4 3 r 1
G4 3 E4 .5 D4 .5|A3 3 r 1|C4 1 D4 1 E4 1 A4 1|G4 3 r 1"""
HORN_GOES_ON = """\
A4 3 G4 .5 E4 .5|D4 3 r 1|F4 1 D4 1 A4 1 G4 1|E4 3 r 1
F4 1 D4 1 C4 1 A3 1|B3 3 r 1|C4 1 D4 1 F4 1 A4 1|G4 3 r 1"""
ANSWERS = """\
r 4|r 1 E5 .5 G5 .5 C5 2|r 4|r 1 C5 .5 E5 .5 B4 2
r 4|r 1 F#5 .5 A5 .5 E5 2|r 4|r 1 D5 .5 G5 .5 B4 2"""
ANSWERS_GO_ON = """\
r 4|r 1 B4 .5 D5 .5 G5 2|r 4|r 1 E5 .5 C5 .5 G4 2
r 4|r 1 G4 .5 B4 .5 E5 2|r 4|r 1 F5 .5 D5 .5 A4 2"""
MIDDLE = """\
C5 1 G4 1 C5 1 E5 1|F#5 3 E5 1|G5 2 F5 1 D5 1|C5 3 r 1
r 4|r 4|r 4|r 4"""
MIDDLE_HORN = """\
r 4|r 4|r 4|r 4
Eb4 1 C4 1 Eb4 1 G4 1|F4 3 D4 1|E4 2 D4 1 A3 1|D4 3 r 1"""
MIDDLE_GOES_ON = """\
E5 1 C5 1 E5 1 G5 1|A5 3 F#5 1|G5 1 E5 1 C5 2|B4 3 r 1
r 4|r 4|A4 1 C5 1 F5 1 E5 1|D5 2 B4 2"""
MIDDLE_HORN_GOES_ON = """\
G3 3 r 1|F#4 3 r 1|r 4|r 1 E4 1 G4 1 B4 1
C4 1 Eb4 1 G4 2|F4 2 D4 2|r 4|r 4"""
BROKEN = """\
E4 .5 G4 .5 C5 1 G4 .5 B4 .5 D5 1|G4 .5 C5 .5 E5 1 A4 .5 C5 .5 G5 1"""
UPSIDE_DOWN = """\
A3 3 B3 .5 C4 .5|E4 3 r 1|D4 1 C4 1 A3 1 F3 1|G3 3 r 1
r 4|r 4|Eb4 3 D4 .5 C4 .5|G3 3 r 1
A3 1 C4 1 E4 1 G4 1|F4 3 r 1|E4 2 F#4 1 A4 1|B4 3 r 1"""
LAST_BELOW = """\
C5 3 A4 .5 F4 .5|E4 3 r 1|F4 1 A4 1 A4 1 D5 1|C5 3 r 1
E5 3 B4 .5 G4 .5|E4 3 r 1|A4 1 F4 1 A4 1 F#4 1|E4 3 r 1"""
LAST_HORN = """\
r 4|r 1 C4 1 E4 1 G4 1|r 4|r 1 A3 1 C4 1 E4 1
r 4|r 1 A3 1 C4 1 G4 1|r 4|r 1 C4 1 D4 1 B3 1"""
LAST_GOES_ON = """\
E5 3 F5 .5 E5 .5|D5 3 r 1|C5 1 D5 1 G5 1 A5 1|B5 3 r 1
A5 3 F5 .5 D5 .5|E5 3 r 1|C5 1 A4 1 B4 1 D5 1|E5 3 r 1"""
LAST_GOES_ON_BELOW = """\
C5 3 A4 .5 C5 .5|B4 3 r 1|A4 1 C5 1 E5 1 E5 1|G5 3 r 1
F5 3 D5 .5 Bb4 .5|A4 3 r 1|A4 1 E4 1 G4 1 B4 1|A4 3 r 1"""
LAST_HORN_GOES_ON = """\
A3 4|r 1 B3 1 D4 1 G4 1|r 4|r 1 E4 1 G4 1 B4 1
r 4|r 1 D4 1 F4 1 A4 1|r 4|r 1 A3 1 D4 1 E4 1"""
TOP = "A5 2 G5 1 E5 1|G5 3 E5 1|F5 1 E5 1 D5 1 B4 1|C5 2 D5 2"
TOP_BELOW = "C5 2 C5 1 A4 1|C5 3 G4 1|A4 1 F4 1 G4 2|A4 2 B4 2"
TOP_HORN = "C4 2 E4 1 C4 1|E4 3 G4 1|D4 2 D4 2|E4 2 D4 2"
END = """\
E5 3 D5 .5 C5 .5|G4 3 r 1|r 4|r 4
G4 3 A4 .5 C5 .5|E5 3 r 1|r 4|r 4|r 4|r 4|r 4|r 4"""
END_HORN = """\
r 4|r 4|A3 1 C4 1 D4 1 F4 1|E4 3 r 1
r 4|r 4|G4 3 E4 .5 D4 .5|B3 3 r 1
r 4|E4 3 D4 1|B3 3 r 1|r 4"""
LEADS = {
    "theme": THEME,
    "theme goes on": GOES_ON,
    "crossing": CROSSING,
    "horn": HORN_THEME,
    "horn goes on": HORN_GOES_ON,
    "middle": "|".join(
        MIDDLE.replace("\n", "|").split("|")[:4]
        + MIDDLE_HORN.replace("\n", "|").split("|")[4:]
    ),
    "middle goes on": MIDDLE_GOES_ON,
    "one row": UPSIDE_DOWN,
    "last": THEME,
    "last goes on": LAST_GOES_ON,
    "top": TOP,
    "end": END,
}

SUNG = Touch(1.02, 3, -0.08, 0.012)
BLOWN = Touch(1, 3, -0.15, 0.01)
BRIEF = Touch(1.1, 3, -0.03, 0.01)
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("sopranos", "theme", 0, THEME, 70, SUNG),
    ("sopranos", "theme goes on", 0, GOES_ON, 76, SUNG),
    ("horn", "theme goes on", 0, MOTIF_BELOW, 56, BLOWN),
    ("horn", "horn", 0, HORN_THEME, 76, BLOWN),
    ("sopranos", "horn", 0, ANSWERS, 58, SUNG),
    ("horn", "horn goes on", 0, HORN_GOES_ON, 80, BLOWN),
    ("sopranos", "horn goes on", 0, ANSWERS_GO_ON, 60, SUNG),
    ("sopranos", "middle", 0, MIDDLE, 74, SUNG),
    ("horn", "middle", 0, MIDDLE_HORN, 78, BLOWN),
    ("sopranos", "middle goes on", 0, MIDDLE_GOES_ON, 78, SUNG),
    ("horn", "middle goes on", 0, MIDDLE_HORN_GOES_ON, 70, BLOWN),
    ("horn", "one row", 0, UPSIDE_DOWN, 64, BLOWN),
    ("east", "one row", 4, BROKEN, 66, BRIEF),
    ("sopranos", "last", 0, THEME, 80, SUNG),
    ("altos", "last", 0, LAST_BELOW, 70, SUNG),
    ("horn", "last", 0, LAST_HORN, 76, BLOWN),
    ("sopranos", "last goes on", 0, LAST_GOES_ON, 84, SUNG),
    ("altos", "last goes on", 0, LAST_GOES_ON_BELOW, 74, SUNG),
    ("horn", "last goes on", 0, LAST_HORN_GOES_ON, 78, BLOWN),
    ("sopranos", "top", 0, TOP, 88, SUNG),
    ("altos", "top", 0, TOP_BELOW, 78, SUNG),
    ("horn", "top", 0, TOP_HORN, 80, BLOWN),
    ("sopranos", "end", 0, END, 66, SUNG),
    ("horn", "end", 0, END_HORN, 64, BLOWN),
]


class Row(NamedTuple):
    """The lamps of one group of voices, see Band.gears()."""

    part: str
    bottom: int
    bars: list[str]  # patterns that come in turn
    held: float = 0.42  # beats


LONGER = 0.85  # beats
SOUTH, WEST, EAST, NORTH = 50, 55, 60, 65  # the lowest notes of the rows
# In the opening every lamp that is lit stays lit, at the end they go out again.
LIGHT_UP = [
    Row(
        "west",
        WEST,
        [
            "2-----------0---",
            "2-----------0---",
            "2-----1-----0---",
            "2-----1-----0---",
            "2-----1-----0---",
            "2-----1---2-0---",
            "2-----1---2-0---",
            "2-----1---2-0-1-",
        ],
        LONGER,
    ),
    Row(
        "east",
        EAST,
        [
            "",
            "--------2-------",
            "--------2-------",
            "----0---2-------",
            "----0---2-----1-",
            "----0---2-----1-",
            "--2-0---2-----1-",
            "--2-0---2-----1-",
        ],
        LONGER,
    ),
    Row("south", SOUTH, ["", "", "", "", "", "", "0---------1-----"], LONGER),
]
GO_OUT = [
    Row(
        "west",
        WEST,
        [
            "2-----1---2-0-1-",
            "2-----1---2-0---",
            "2-----1---2-0---",
            "2-----1---2-0---",
            "2-----1-----0---",
            "2-----1-----0---",
            "2-----1-----0---",
            "2-----------0---",
            "2-----------0---",
            "2-----------0---",
            "2---------------",
            "",
        ],
        LONGER,
    ),
    Row(
        "east",
        EAST,
        [
            "--2-0---2-----1-",
            "--2-0---2-----1-",
            "--2-0---2-------",
            "----0---2-------",
            "----0---2-------",
            "----0---2-------",
            "----0-----------",
            "----0-----------",
            "--------1-------",
            "",
            "",
            "",
        ],
        LONGER,
    ),
    Row("south", SOUTH, ["0---------1-----"] * 3 + ["0---------------", *[""] * 8]),
]
GRID: dict[str, list[Row]] = {
    "opening": LIGHT_UP,
    "theme": [
        Row("west", WEST, ["2-----1---2-0---", "2-----1-----0-1-"]),
        Row("east", EAST - 2, ["----0---1-----0-", "----0---1-------"]),
    ],
    "theme goes on": [
        Row("west", WEST, ["2-----1---2-0---", "2---1-----2---0-"]),
        Row("east", EAST - 2, ["----0---1-----0-", "--0---1-----1---"]),
        Row("south", SOUTH, ["0-------1-------"]),
    ],
    # the lowest row counts to three, the others to four
    "crossing": [
        Row(
            "south",
            SOUTH,
            ["0-----1-----2---", "--1-----0-----1-", "----2-----1-----"],
        ),
    ],
    "horn": [
        Row("east", EAST + 4, ["0---1---2---1---", "0---1-----------"]),
        Row("north", NORTH + 3, ["--1---0---1---2-", "--1-------------"]),
    ],
    "horn goes on": [
        Row("east", EAST + 4, ["0---2---1---2---", "0---1-----------"]),
        Row("north", NORTH + 3, ["--1-0---2---1-0-", "--1-------------"]),
        Row("west", WEST, ["----------0-1---", "0-----1-----0---"]),
    ],
    "middle": [
        Row("west", WEST, ["", "", "", "----0---1---2---"]),
        Row(
            "east",
            EAST,
            [*[""] * 4, *["2---1---0---1---"] * 4],
        ),
    ],
    "middle goes on": [
        Row("west", WEST, ["0-----1-----2---", "--2-----1-----0-"]),
        Row("south", SOUTH, ["----0-----1-----", "0-----1-----0---"]),
    ],
    # one lamp in the middle of nowhere, then the grid comes back
    "one row": [
        Row(
            "west",
            WEST,
            [
                "2-----------1---",
                "2---------------",
                "2-----------1---",
                "2-----1---------",
                "",
                "",
                "2-----------1---",
                "2-----1-----0---",
                "2-----1-----0---",
                "2-----1---2-0---",
                "2-----1---2-0-1-",
                "2---1---2---0-1-",
            ],
            LONGER,
        ),
        Row(
            "east",
            EAST,
            [""] * 8
            + [
                "--------2-------",
                "----0---2-------",
                "----0---2-----1-",
                "--2---0---2---1-",
            ],
            LONGER,
        ),
        Row("south", SOUTH, [""] * 10 + ["0---------1-----", "0---1---0---1---"]),
    ],
    "last": [
        Row("west", WEST, ["2-----1---2-0---", "2---1-----2---0-"]),
        Row("east", EAST - 2, ["----0---1-----0-", "--0---1-----1---"]),
        Row("south", SOUTH, ["0-----1---0-----", "0---1-----0---1-"]),
    ],
    "last goes on": [
        Row("west", WEST, ["2---1---2---0---", "2-0---1---2---0-"]),
        Row("east", EAST - 2, ["--0---1---0---1-", "----1---0---1---"]),
        Row("south", SOUTH, ["0---1---0---1---", "0-----1---0---1-"]),
    ],
    "top": [
        Row("west", WEST, ["2-1-0-1-2-1-0-1-"]),
        Row("east", EAST - 2, ["0---1---0---1---"]),
        Row("south", SOUTH, ["0---1---0---1---"]),
    ],
    "end": GO_OUT,
}

# How loud the strings and their basses hold the chords
STRINGS = {
    "theme": 52,
    "theme goes on": 60,
    "crossing": 44,
    "horn": 60,
    "horn goes on": 64,
    "middle": 60,
    "middle goes on": 68,
    "last": 72,
    "last goes on": 78,
    "top": 82,
    "end": 56,
}
STRINGS_ENTER = 4  # bar of the opening and of the bars with one row, as their basses
FEW = {"opening", "one row"}
LOWEST_CHORD, LOWEST_BASS = 53, 33
BASS_LEAVES = 4  # bars before the end


class Drum(NamedTuple):
    """A stroke of the timpani, or a roll that swells."""

    section: str
    bar: int
    beat: float
    note: str
    velocity: float
    roll: float = 0  # beats


ROLL_STEP = 0.125  # beats between two strokes of a roll
SOFTEST = 0.35  # of its velocity, where a roll begins
DRUMS = [
    Drum("theme goes on", 0, 0, "F2", 62),
    Drum("theme goes on", 2, 0, "A2", 60),
    Drum("theme goes on", 4, 0, "Bb2", 64),
    Drum("theme goes on", 4, 1.5, "Bb2", 46),
    Drum("theme goes on", 6, 0, "F2", 60),
    Drum("theme goes on", 6, 2, "G2", 60),
    Drum("theme goes on", 7, 0, "A2", 66),
    Drum("crossing", 7, 2, "E2", 50, 1.9),
    Drum("horn", 0, 0, "F2", 70),
    Drum("horn", 2, 0, "Bb2", 62),
    Drum("horn", 4, 0, "C3", 64),
    Drum("horn", 6, 0, "F2", 62),
    Drum("horn", 6, 2, "G2", 62),
    Drum("horn goes on", 0, 0, "F2", 66),
    Drum("horn goes on", 2, 0, "Bb2", 66),
    Drum("horn goes on", 4, 0, "D3", 62),
    Drum("horn goes on", 6, 0, "F2", 62),
    Drum("horn goes on", 7, 0, "G2", 58, 3.9),
    Drum("middle", 0, 0, "C3", 74),
    Drum("middle", 1, 2, "C3", 50),
    Drum("middle", 2, 0, "C3", 62),
    Drum("middle", 4, 0, "C3", 62),
    Drum("middle", 5, 2, "C3", 50),
    Drum("middle", 7, 2, "G2", 54, 1.9),
    Drum("middle goes on", 0, 0, "G2", 74),
    Drum("middle goes on", 2, 0, "F2", 64),
    Drum("middle goes on", 4, 0, "Ab2", 64),
    Drum("middle goes on", 5, 0, "Bb2", 60),
    Drum("one row", 10, 0, "E2", 40, 4),
    Drum("one row", 11, 0, "E2", 66, 3.9),
    Drum("last", 0, 0, "A2", 84),
    Drum("last", 0, 2, "F2", 60),
    Drum("last", 2, 0, "D3", 66),
    Drum("last", 2, 2, "Bb2", 62),
    Drum("last", 4, 0, "C3", 72),
    Drum("last", 6, 0, "D3", 64),
    Drum("last", 6, 2, "E2", 68),
    Drum("last", 7, 2, "G2", 56, 1.9),
    Drum("last goes on", 0, 0, "F2", 80),
    Drum("last goes on", 2, 0, "A2", 68),
    Drum("last goes on", 2, 2, "F2", 62),
    Drum("last goes on", 4, 0, "Bb2", 74),
    Drum("last goes on", 6, 0, "F2", 66),
    Drum("last goes on", 6, 2, "G2", 66),
    Drum("last goes on", 7, 0, "A2", 64, 3.9),
    Drum("top", 0, 0, "F2", 88),
    Drum("top", 1, 0, "E2", 70),
    Drum("top", 2, 0, "D3", 66),
    Drum("top", 2, 2, "G2", 66),
    Drum("top", 3, 0, "F2", 66),
    Drum("top", 3, 2, "G2", 70),
    Drum("end", 0, 0, "A2", 78),
    Drum("end", 1, 2, "A2", 52),
    Drum("end", 3, 0, "A2", 54),
    Drum("end", 4, 0, "F2", 48),
]
LAST_CHORD = {
    "strings": ("A2", "E3", "A3", "D4"),
    "west": ("G4", "A4"),
    "east": ("D5",),
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=1200)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    _cross(score, score.sections["crossing"], CROSSING)
    accompany(score)
    for drum in DRUMS:
        _beat(score, drum)
    for part, names in LAST_CHORD.items():
        for name in names:
            stroke = Stroke((len(score.bars) - 1) * BEATS, 5, pitch(name), 58)
            score.note(part, stroke, 0.01)
    return score


def _cross(score: Score, first: int, text: str) -> None:
    """A melody whose notes go to the west and to the east side in turn."""
    sung = [note for note in melody(text) if note[2] != "r"]
    for number, (bar, at, name, length) in enumerate(sung):
        side = ("west", "east")[number % 2]
        beat = (first + bar) * BEATS + at
        score.note(side, Stroke(beat, length * 1.3, pitch(name), 82), 0.008)


def accompany(score: Score) -> None:
    """The lamps of the choir and the strings that hold the chords."""
    band = Band(score, LEADS)
    end = len(score.bars) - 1
    for bar in range(end):
        section = score.section(bar)
        number = bar - score.sections[section]
        for part, bottom, bars, held in GRID.get(section, []):
            band.gears(part, bar, bars[number % len(bars)], bottom, held)
        if section in FEW and number < STRINGS_ENTER:
            continue
        velocity = STRINGS.get(section, 46)
        # a stroke for each chord of the bar
        hold = [Hit(at, 3.95, velocity) for _, _, at, _ in score.chords(bar)]
        band.chords("strings", bar, hold, LOWEST_CHORD, 0)
        if bar < end + 1 - BASS_LEAVES:
            lengths = [length - 0.05 for *_, length in score.chords(bar)]
            bows = [
                hit._replace(length=length)
                for hit, length in zip(hold, lengths, strict=True)
            ]
            band.bass(bar, bows, [0] * len(bows), LOWEST_BASS)


def _beat(score: Score, drum: Drum) -> None:
    first = (score.sections[drum.section] + drum.bar) * BEATS + drum.beat
    strokes = max(1, round(drum.roll / ROLL_STEP))
    for number in range(strokes):
        swelling = SOFTEST + (1 - SOFTEST) * number / strokes if drum.roll else 1
        length = 2 * ROLL_STEP if drum.roll else 1.9
        stroke = Stroke(
            first + number * ROLL_STEP,
            length,
            pitch(drum.note),
            drum.velocity * swelling,
        )
        score.note("timpani", stroke, 0.004)


def voices(part: str, level: float, pan: float = 0) -> Track:
    """A group of the choir."""
    sound = sampled(part, CHOIR_OO)
    return Track(sound, level, room=0.4, low=90, high=6000, pan=pan, width=0.7)


MIX = Mix(
    tracks={
        "sopranos": voices("sopranos", -18.5),
        "altos": voices("altos", -22, -0.1),
        "west": voices("west", -21.5, -0.3),
        "east": voices("east", -21.5, 0.3),
        "north": voices("north", -25, 0.1),
        "south": voices("south", -23, -0.05),
        "horn": Track(
            sampled("horn", HORN), -18.5, room=0.45, low=80, pan=0.1, width=0.6
        ),
        "strings": Track(
            sampled("strings", SLOW_STRINGS), -25, room=0.4, low=130, high=5000
        ),
        "bass": Track(
            sampled("bass", SLOW_STRINGS),
            -25,
            room=0.25,
            low=40,
            high=1800,
            width=0.4,
        ),
        "timpani": Track(
            sampled("timpani", TIMPANI), -25, room=0.4, low=45, high=3000, width=0.5
        ),
    },
    gains=((0, 0), (96, 0), (104, -1), (108, -3)),
    room=2.8,
    ring=3,
)

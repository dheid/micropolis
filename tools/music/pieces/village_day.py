"""The village by day "Blueprint": G major with a middle in E flat, 92 BPM, 104 bars.

Downtempo electronica: the first plan on the drawing board becomes streets. Bell, FM
piano and pads draw the lines; marimba and pluck turn like two gears, with a few relays.
Bars from 1:

- 1-4 opening: pad, a transformer, two low notes and two bells
- 5-12 the theme on the bell, over a soft broken beat
- 13-20 its second half climbs higher, the vibraphone joins, first relays
- 21-28 the gears come forward: marimba and pluck interlock, the digital lead plays
  short calls between them
- 29-36 theme again on the vibraphone, half the beat, the bass walks up in half notes
- 37-44 vibraphone and bell in turns, the beat returns
- 45-60 middle part in E flat major: long lines of the digital lead; an arpeggio joins
- 61-68 quiet passage: the FM piano alone over the pad
- 69-72 the machines start again one after the other
- 73-88 the last theme, everybody, with a second voice below
- 89-92 its highest point
- 93-104 way out: the players leave, the bell keeps the beginning of the theme

The leitmotif G A B D, hidden: divided between a low mallet and a bell in bar 2
(disguise 8), in the bass in half notes in bars 29-30 (1), in a middle voice, one note
in each bar, in bars 61-64 (2) and divided again in bar 100 (8).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import (
    BASS,
    BELL,
    FM_PIANO,
    GLASS,
    HUM,
    KIT,
    LEAD,
    MARIMBA,
    PAD,
    PLUCK,
    VIBRAPHONE,
    VOICE,
    echo,
    sampled,
)
from score import BEATS, Score, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Blueprint"
TEMPO = 92
SLOWEST = 70  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls

THEME = "Gmaj9|Bbmaj7|Cmaj9|Am9|Gmaj9/B|Em9|A9|D9sus"
THEME_HIGHER = "Gmaj9|Bbmaj7|Cmaj9|Bm7|Em9|A9|Cmaj9|D9sus"
FORM = [
    ("opening", "Em7|Gadd6|Em7|G"),
    ("theme", THEME),
    ("theme higher", THEME_HIGHER),
    ("gears", "Cmaj9|Gadd6/B|Am9|Em9|Cmaj9|A9/C#|Gadd6/D|D9sus"),
    ("again", "Gmaj9 Am9|Gmaj7/B D9sus|Cmaj9|Am9|Gmaj9/B|Em9|A9|D9sus"),
    ("turns", "Gmaj9|Bbmaj7|Cmaj9|Bm7|Em9|A9|Am9|D9sus"),
    ("middle", "Ebmaj9|Fm9|Gm7|Abmaj9|Cm9|Fadd6/A|Abmaj9|Bb9sus"),
    ("middle higher", "Ebmaj9|Fm9|Gm7|Abmaj9|Cm9|Abmaj7|Am9|D9sus"),
    ("quiet", "Cmaj9|Am9|Em9|Bm7|Cmaj9|Gadd6/B|Am9|D9sus"),
    ("start-up", "Em9|Gadd6/D|Cmaj9|D9sus"),
    ("last", THEME),
    ("last higher", THEME_HIGHER),
    ("top", "Cmaj9|Gmaj9/B|A9|D9sus"),
    ("out", "Gmaj9|Cmaj9|Gadd6/B|Am9|Cmaj9|Gadd6/D"),
    ("end", "Em7|Gadd6|Em7|G|Gadd6|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
MELODY = """\
r .5 B4 .5 D5 .5 F#5 1.5 D5 1|F5 1 D5 1.5 r 1.5
r .5 E5 .5 G5 .5 B5 1.5 G5 1|E5 1.5 C5 .5 A4 1 r 1
r .5 D5 .5 B4 .5 A5 1.5 F#5 1|G5 1 F#5 .5 E5 .5 B4 1 r 1
r .5 C#5 .5 E5 .5 G5 1.5 E5 1|D5 1 E5 .5 A4 1.5 r 1"""
MELODY_HIGHER = """\
r .5 B4 .5 D5 .5 F#5 1.5 A5 1|F5 1 D5 1 r .5 F5 .5 A5 1
G5 1.5 E5 .5 B5 1 G5 1|F#5 1.5 D5 .5 B4 1 r 1
r .5 B4 .5 E5 .5 G5 1.5 F#5 1|E5 1 C#5 1.5 r 1.5
r .5 E5 .5 G5 .5 D5 1.5 B4 1|A4 2.5 r 1.5"""
CALLS = """\
E5 .5 D5 .5 r .5 E5 .5 G5 1 r 1|D5 .5 B4 .5 r .5 D5 .5 E5 1 r 1
E5 .5 C5 .5 r .5 E5 .5 G5 .5 E5 .5 A4 1|B4 1.5 D5 .5 E5 1 r 1
E5 .5 D5 .5 r .5 E5 .5 B5 1 r 1|A5 .5 E5 .5 r .5 C#5 .5 E5 1 r 1
D5 .5 E5 .5 r .5 G5 .5 B5 .5 A5 .5 G5 1|A5 2 r 2"""
AGAIN = """\
D5 1.5 B4 .5 C5 .5 E5 1.5|F#5 1 D5 1 E5 .5 G5 1.5
r .5 E5 .5 G5 .5 B5 1.5 G5 1|E5 1.5 C5 .5 A4 1 r 1
r .5 B4 .5 D5 .5 A5 1.5 G5 1|F#5 1 E5 .5 D5 .5 B4 1 r 1
C#5 1 E5 .5 G5 1.5 B5 1|A5 1.5 G5 .5 E5 1 r 1"""
TURNS_FIRST = """\
B4 .5 D5 .5 F#5 1 A5 .5 F#5 .5 D5 1|F5 1.5 D5 .5 C5 1 r 1
r 4|r 4
E5 .5 G5 .5 B5 1 G5 .5 E5 .5 B4 1|C#5 1.5 E5 .5 A5 1 r 1
r 4|r 4"""
TURNS_SECOND = """\
r 4|r 4
r .5 G5 .5 E5 .5 G5 .5 B5 1 G5 1|F#5 1 D5 1 r 2
r 4|r 4
r .5 C5 .5 E5 .5 G5 .5 B5 1 G5 1|E5 1.5 D5 .5 A4 1 r 1"""
MIDDLE = """\
G4 1 Bb4 1 F5 1.5 Eb5 .5|C5 2 Ab4 1 r 1
Bb4 1 D5 1 F5 1.5 D5 .5|Eb5 2 C5 1 r 1
r 1 Eb5 1 G5 1.5 F5 .5|C5 1 F5 1 A5 1.5 r .5
G5 1 Eb5 1 C5 1 Eb5 1|F5 3 r 1"""
MIDDLE_HIGHER = """\
G4 .5 Bb4 .5 Eb5 1 G5 1.5 F5 .5|Eb5 1 C5 1.5 r 1.5
Bb4 .5 D5 .5 G5 1 Bb5 1.5 G5 .5|G5 1 Eb5 1.5 r 1.5
Eb5 1 G5 1 Bb5 1 G5 1|C5 1 Eb5 1 G5 2
G5 1 E5 1 C5 1 E5 1|A4 2.5 r 1.5"""
QUIET = """\
r 2 B5 1 G5 1|E5 3 r 1
r 2 G5 1 F#5 1|D5 3 r 1
r 2 E5 1 G5 1|D5 2 B4 1 r 1
r 1 C5 1 E5 1 G5 1|A5 2 r 2"""
START_UP = "r 4|r 4|r 2.5 G5 .5 E5 .5 G5 .5|A5 1 G5 .5 E5 .5 D5 1 r 1"
SECOND_VOICE = """\
r 1 B3 1 D4 2|F4 3 D4 1|E4 3 D4 1|C4 2 E4 2
D4 3 B3 1|E4 2 G4 2|E4 2 C#4 2|D4 2 E4 1 r 1"""
SECOND_VOICE_HIGHER = """\
r 1 B3 1 D4 2|F4 3 A4 1|G4 2 E4 2|F#4 3 D4 1
E4 2 G4 2|E4 2 C#4 2|E4 2 G4 2|A4 2 E4 1 r 1"""
TOP = """\
E5 .5 G5 .5 B5 1.5 G5 .5 E5 1|D5 .5 F#5 .5 A5 1.5 F#5 .5 D5 1
C#5 .5 E5 .5 G5 1.5 B5 .5 A5 1|G5 1 E5 1 D5 1 r 1"""
OUT = """\
r .5 B4 .5 D5 .5 F#5 1.5 D5 1|E5 1.5 D5 .5 B4 1 r 1
r .5 D5 .5 B4 .5 G5 1.5 E5 1|E5 1.5 C5 .5 A4 1 r 1
r 1 G5 1 E5 1 D5 1|B4 2.5 r 1.5"""
END = "r 4|r 4|r .5 B4 .5 D5 .5 E5 1.5 D5 1|B4 1.5 A4 .5 D5 1 r 1|E5 2 D5 2|G5 4"
LEADS = {
    "theme": MELODY,
    "theme higher": MELODY_HIGHER,
    "gears": CALLS,
    "again": AGAIN,
    "turns": TURNS_FIRST,
    "middle": MIDDLE,
    "middle higher": MIDDLE_HIGHER,
    "quiet": QUIET,
    "start-up": START_UP,
    "last": MELODY,
    "last higher": MELODY_HIGHER,
    "top": TOP,
    "out": OUT,
    "end": END,
}
# Who sings what: part, section, melody, velocity
SINGING = [
    ("bell", "theme", MELODY, 80),
    ("bell", "theme higher", MELODY_HIGHER, 80),
    ("vibraphone", "theme higher", MELODY_HIGHER, 56),
    ("lead", "gears", CALLS, 80),
    # the bell gives the vibraphone the overtones that small speakers need
    ("vibraphone", "again", AGAIN, 72),
    ("bell", "again", AGAIN, 50),
    ("vibraphone", "turns", TURNS_FIRST, 72),
    ("bell", "turns", TURNS_FIRST, 50),
    ("bell", "turns", TURNS_SECOND, 80),
    ("lead", "middle", MIDDLE, 80),
    ("lead", "middle higher", MIDDLE_HIGHER, 82),
    ("keys", "quiet", QUIET, 78),
    ("vibraphone", "start-up", START_UP, 68),
    ("bell", "start-up", START_UP, 50),
    ("bell", "last", MELODY, 84),
    ("lead", "last", MELODY, 66),
    ("bell", "last higher", MELODY_HIGHER, 84),
    ("lead", "last higher", MELODY_HIGHER, 66),
    ("voice", "last", SECOND_VOICE, 80),
    ("voice", "last higher", SECOND_VOICE_HIGHER, 80),
    ("bell", "top", TOP, 86),
    ("lead", "top", TOP, 72),
    ("vibraphone", "top", TOP, 66),
    ("bell", "out", OUT, 74),
    ("bell", "end", END, 66),
]
# Short answers in the rests of the melody, and the hidden leitmotif
ANSWERS = [
    ("mallet", "opening", 1, "G3 1 A3 1 r 2"),
    ("bell", "opening", 1, "r 2 B5 1 D6 1"),
    ("glass", "opening", 3, "r 2 G5 .5 D6 1.5"),
    ("glass", "theme", 1, "r 3 A5 .5 F5 .5"),
    ("glass", "theme", 3, "r 3 E5 .5 G5 .5"),
    ("glass", "theme", 5, "r 3 G5 .5 B5 .5"),
    ("vibraphone", "theme", 7, "r 3 G5 .5 A5 .5"),
    ("vibraphone", "gears", 1, "r 3 G5 .5 B5 .5"),
    ("vibraphone", "gears", 4, "r 3 G5 .5 E5 .5"),
    ("vibraphone", "gears", 7, "r 2 G5 .5 E5 .5 D5 1"),
    ("glass", "again", 3, "r 3 G5 .5 C6 .5"),
    ("bell", "again", 5, "r 3 E5 .5 G5 .5"),
    ("glass", "middle", 1, "r 3 Eb5 .5 G5 .5"),
    ("glass", "middle", 3, "r 3 G5 .5 Bb5 .5"),
    ("vibraphone", "middle", 7, "r 3 C5 .5 Eb5 .5"),
    ("voice", "quiet", 0, "G3 4|A3 4|B3 4|D4 4"),
    ("glass", "quiet", 5, "r 3 D6 1"),
    ("vibraphone", "last", 1, "r 2.5 D5 .5 F5 .5 A5 .5"),
    ("vibraphone", "last", 3, "r 3 G5 .5 E5 .5"),
    ("vibraphone", "last", 5, "r 3 E5 .5 G5 .5"),
    ("vibraphone", "last", 7, "r 3 G5 .5 A5 .5"),
    ("vibraphone", "last higher", 3, "r 3 F#5 .5 A5 .5"),
    ("vibraphone", "last higher", 5, "r 2.5 E5 .5 G5 .5 A5 .5"),
    ("vibraphone", "last higher", 7, "r 2.5 G5 .5 E5 .5 D5 .5"),
    ("vibraphone", "out", 1, "r 3 G5 .5 B5 .5"),
    ("vibraphone", "out", 3, "r 3 E5 .5 G5 .5"),
    ("mallet", "end", 1, "G3 1 A3 1 r 2"),
    ("bell", "end", 1, "r 2 B5 1 D6 1"),
]

# The chords, by section, for bars that come in turn
Rhythm = list[Hit]
HELD = [Hit(0, 4, 60)]
HELD_TWICE = [Hit(0, 2, 60), Hit(2, 2, 60)]
FLOATING: list[Rhythm] = [
    [Hit(0, 0.8, 62), Hit(1.75, 1.6, 66)],
    [Hit(0, 1.3, 62), Hit(2.75, 0.9, 64)],
]
PUSHING: list[Rhythm] = [
    [Hit(0, 0.6, 64), Hit(0.75, 0.4, 56), Hit(1.75, 1.2, 68), Hit(3.5, 0.4, 60)],
    [Hit(0, 0.9, 64), Hit(1.5, 0.4, 58), Hit(2.75, 0.9, 68)],
]
SHORT: list[Rhythm] = [
    [Hit(0.5, 0.25, 62), Hit(1.5, 0.25, 66), Hit(2.75, 0.7, 62)],
    [Hit(0.5, 0.25, 62), Hit(2, 0.25, 60), Hit(2.75, 0.25, 66), Hit(3.5, 0.3, 60)],
]
KEYS: dict[str, list[Rhythm]] = {
    "opening": [[Hit(0, 3.8, 54)]],
    "theme": FLOATING,
    "theme higher": PUSHING,
    "gears": SHORT,
    "again": [[Hit(0, 1.7, 60), Hit(2, 1.7, 60)]],
    "turns": FLOATING[::-1],
    "middle": [[Hit(0, 2.6, 60), Hit(3, 0.8, 52)]],
    "middle higher": [[Hit(0, 1.4, 60), Hit(1.5, 2.2, 64)]],
    "quiet": [[Hit(0, 3.9, 46)]],
    "start-up": [[Hit(0, 3.8, 56)], [Hit(0, 3.8, 56)], *SHORT],
    "last": PUSHING[::-1],
    "last higher": PUSHING,
    "top": [[Hit(0, 0.4, 68), Hit(0.75, 0.4, 62), Hit(1.5, 1.4, 70), Hit(3, 0.8, 64)]],
    "out": FLOATING,
    "end": [[Hit(0, 3.9, 50)]],
}
WITHOUT_PAD = ("gears",)

# The gears: which note of the chord in each sixteenth, see Band.gears()
SLOW_GEAR = ["0-----2-----1---", "0-----1-----3---"]
LARGE_GEAR = ["0--1--2--1--0-1-", "0--2--1--3--1-2-"]
SMALL_GEAR = [".0.21..2.31..0.2", ".1.02..1.42..3.1"]
ARPEGGIO = ["0-2-1-3-2-4-3-1-", "1-3-2-4-3-5-4-2-"]
SPARKS = ["------0---2---1-", "--3---1-----2---"]
GEARS: dict[str, list[tuple[str, int, list[str]]]] = {
    "theme": [("marimba", 60, ["", "", "", "", *SLOW_GEAR * 2])],
    "theme higher": [("marimba", 60, ["0--1----2-----1-", "0-----1---3--2--"])],
    "gears": [("marimba", 60, LARGE_GEAR), ("pluck", 67, SMALL_GEAR)],
    "again": [("marimba", 60, ["0-2-1-3-0-2-1-3-", "0-21-3-20-21-3-4"])],
    "turns": [("pluck", 67, SPARKS)],
    "middle higher": [("pluck", 67, ARPEGGIO)],
    "start-up": [
        ("marimba", 60, LARGE_GEAR),
        ("pluck", 67, ["", *SMALL_GEAR, SMALL_GEAR[0]]),
    ],
    "last": [("marimba", 60, LARGE_GEAR[::-1]), ("pluck", 67, SMALL_GEAR)],
    "last higher": [
        ("marimba", 60, ["0-1--2-1-3--2-1-", "0-2--1-3-1--2-3-"]),
        ("pluck", 67, [".2.1.0.2.1.3.2.1", ".3.1.2.0.4.2.3.1"]),
    ],
    "top": [
        ("marimba", 60, ["0-1-2-3-4-3-2-1-"]),
        ("pluck", 67, [".1.2.3.4.5.4.3.2"]),
    ],
    "out": [("marimba", 60, [*LARGE_GEAR, *SLOW_GEAR, SLOW_GEAR[0], ""])],
}

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
RESTING: list[Figure] = [
    ([Hit(0, 1.2, 86), Hit(1.75, 0.3, 66), Hit(2.5, 0.8, 76)], [0, 0, 7]),
    (
        [Hit(0, 0.8, 86), Hit(1.5, 0.3, 62), Hit(2.5, 0.6, 78), Hit(3.5, 0.4, 68)],
        [0, 12, 0, LEADING],
    ),
]
WALKING: list[Figure] = [
    (
        [
            Hit(0, 0.7, 88),
            Hit(0.75, 0.2, 62),
            Hit(1.5, 0.4, 76),
            Hit(2.5, 0.6, 82),
            Hit(3.25, 0.2, 64),
            Hit(3.5, 0.35, 70),
        ],
        [0, 0, 12, 0, 7, 10],
    ),
    (
        [
            Hit(0, 0.7, 88),
            Hit(1.25, 0.2, 60),
            Hit(1.5, 0.4, 76),
            Hit(2.25, 0.2, 62),
            Hit(2.5, 0.6, 82),
            Hit(3.5, 0.4, 74),
        ],
        [0, 12, 7, 0, 0, LEADING],
    ),
]
TICKING: list[Figure] = [
    (
        [Hit(n, 0.3, v) for n, v in ((0, 88), (0.75, 72), (1.5, 78), (2.5, 82))],
        [0, 0, 7, 0],
    ),
    (
        [
            Hit(0, 0.3, 88),
            Hit(0.75, 0.3, 72),
            Hit(1.5, 0.3, 78),
            Hit(2.25, 0.3, 70),
            Hit(3, 0.3, 76),
            Hit(3.5, 0.4, 76),
        ],
        [0, 0, 7, 12, 7, LEADING],
    ),
]
HALVES: Figure = ([Hit(0, 1.9, 74), Hit(2, 1.9, 70)], [0, 0])
BASSES: dict[str, list[Figure]] = {
    "theme": RESTING,
    "theme higher": WALKING,
    "gears": TICKING,
    "again": [HALVES, HALVES, *RESTING * 3],
    "turns": WALKING[::-1],
    "middle": [([Hit(0, 2.6, 80), Hit(3, 0.8, 66)], [0, 7])],
    "middle higher": RESTING[::-1],
    "start-up": [([], []), ([], []), ([Hit(0, 3.6, 76)], [0]), TICKING[1]],
    "last": WALKING,
    "last higher": WALKING[::-1],
    "top": [TICKING[0], WALKING[1]],
    "out": [*RESTING, *RESTING, ([Hit(0, 3.6, 74)], [0])],
}
LOWEST_BASS = 31

# Drums in sixteenths, see score.steps()
BROKEN = {
    "kick": ["x.....g...o.....", "x..g......o..g.."],
    "rim": ["....o.......o...", "....o..g....o.g."],
    "hat": ["o.g.o.gg..g.o.g.", "o.g...g.o.gg..g."],
}
FULLER = {
    "kick": ["x.....o...o....g", "x..g..o...o..g.."],
    "rim": ["....x..g....x...", "....x..g.g..x.g."],
    "hat": ["o.g.o.ggo.g.o.gg", "o.ggo.g.o.ggo.g."],
}
DRUMS: Patterns = {
    "theme": BROKEN,
    "theme higher": BROKEN | {"relay": ["", "..........g..g.."]},
    "gears": {
        "kick": ["x.....o...x.....", "x.....o...x..g.."],
        "rim": ["............o...", "....g.......o..g"],
        "relay": ["..g.o..g....o...", "..g...g...g.o..."],
        "steam": ["", "....o..........."],
    },
    "again": {"kick": ["x.......o......."], "hat": ["..g...g...g...g."]},
    "turns": FULLER,
    "middle": {
        "kick": ["x.........o.....", "x.........o..g.."],
        "rim": ["........o......."],
        "hat": ["g...g...g...g.g."],
    },
    "middle higher": {
        "kick": ["x......g..o.....", "x.....g...o....."],
        "rim": ["........o.......", "........o.....g."],
        "hat": ["g.g.o.g.g.g.o.g."],
    },
    "last": FULLER | {"relay": ["..g....g..g.....", "..g.......g..g.."]},
    "last higher": FULLER
    | {
        "relay": ["..g....g..g..g..", "..g..g....g....g"],
        "steam": ["", "........o......."],
    },
    "top": FULLER | {"kick": ["x...o...x...o..g"]},
    "out": BROKEN,
}
OFF = ""  # a drum that rests in a bar
FILLS: Fills = {
    ("opening", 3): {"hat": "........g.g.o.gg"},
    ("theme", 0): {"rim": "............o..."},
    ("theme", 7): {"rim": "....o.....g.o.gg"},
    ("theme higher", 3): {"hat": "o.g.o.g.o.gggogg"},
    ("theme higher", 7): {"kick": "x.....g...o..o..", "rim": "....o..g..o.g.oo"},
    ("gears", 7): {"rim": "....o..g..o.o.oo", "relay": "..g.o.g......", "thud": "o"},
    ("again", 6): {"rim": "............o..."},
    ("again", 7): {"kick": "x.....o...o.....", "rim": "....o...g.o.ggoo"},
    ("turns", 3): {"rim": "....x..g..o.x.o."},
    ("turns", 7): {"kick": "x...............", "rim": "....x...", "hat": "o.g.o.g."},
    ("middle", 7): {"rim": "........o...g.oo"},
    ("middle higher", 6): {"hat": "g.g.g.g."},
    ("middle higher", 7): {"kick": "x...............", "rim": OFF, "hat": OFF},
    ("start-up", 1): {"relay": "....g.......g..."},
    ("start-up", 2): {"relay": "..g.g.....g.g...", "kick": "x.......x......."},
    ("start-up", 3): {
        "kick": "x...x...x.x.....",
        "relay": "..g.g..g....",
        "rim": "........g.g.oooo",
        "hat": "o.g.o.g.o.g.",
    },
    ("last", 0): {"thud": "o..............."},
    ("last", 3): {"rim": "....x..g..o.x.oo"},
    ("last", 7): {"rim": "....x..g.go.xoxo", "hat": "o.ggo.g.o.gg"},
    ("last higher", 0): {"thud": "o..............."},
    ("last higher", 3): {"rim": "....x..g.go.x..g"},
    ("last higher", 7): {"rim": "....x...x.o.xoxx"},
    ("top", 0): {"thud": "o..............."},
    ("top", 3): {"kick": "x.........o.....", "rim": "....x...", "relay": OFF},
    ("out", 4): {"kick": "x.......o.......", "rim": "............g..."},
    ("out", 5): {"kick": "x...............", "rim": OFF, "hat": "o.g.g..."},
}
HUMMING = [("opening", 0, 4), ("start-up", 0, 2), ("end", 0, 5)]
HUM_NOTE = "G2"

SUNG = Touch(legato=0.95, accent=3, jitter=0.006)


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, swing=0.07, seed=1989)
    for part, section, text, velocity in SINGING:
        score.line(part, score.sections[section], text, velocity, SUNG)
    for part, section, bar, text in ANSWERS:
        score.line(part, score.sections[section] + bar, text, 72, SUNG)
    for section, bar, bars in HUMMING:
        beat = (score.sections[section] + bar) * BEATS
        score.note("hum", Stroke(beat, bars * BEATS, pitch(HUM_NOTE), 90), 0)
    accompany(score)
    drums(score, DRUMS, FILLS)
    return score


def accompany(score: Score) -> None:
    """Piano, pad, gears and bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        rhythms = KEYS[section]
        band.chords("keys", bar, rhythms[number % len(rhythms)])
        if section not in WITHOUT_PAD:
            band.chords("pad", bar, HELD if len(score.chords(bar)) == 1 else HELD_TWICE)
        for part, bottom, patterns in GEARS.get(section, []):
            band.gears(part, bar, patterns[number % len(patterns)], bottom)
        if section in BASSES:
            rhythm, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, rhythm, above, LOWEST_BASS)


# bar, counted from 0: how far the filters of pad and pluck are open
OPENING = (
    (0, 0.7),
    (4, 0.9),
    (12, 1),
    (20, 1.1),
    (44, 0.8),
    (60, 1.1),
    (61, 0.7),
    (68, 0.7),
    (72, 1.4),
    (92, 1.5),
    (100, 0.7),
)
MIX = Mix(
    tracks=KIT
    | {
        "bass": Track(BASS, -23.5, duck=0.2, low=35, width=0.2),
        "bell": Track(
            BELL,
            -18.5,
            room=0.3,
            low=200,
            echo=echo(TEMPO, 0.42, 0.32),
            opening=((0, 0.5), (4, 0.5), (4, 1), (92, 1), (98, 0.6)),
        ),
        "vibraphone": Track(
            sampled("vibraphone", VIBRAPHONE),
            -20,
            room=0.28,
            low=180,
            pan=0.08,
            echo=echo(TEMPO, 0.35, 0.22),
        ),
        "lead": Track(
            LEAD,
            -19,
            room=0.24,
            low=180,
            pan=-0.05,
            echo=echo(TEMPO, 0.38, 0.28),
            chorus=0.002,
        ),
        "voice": Track(VOICE, -28, room=0.3, low=120),
        "glass": Track(
            GLASS, -28, room=0.4, low=300, pan=0.3, echo=echo(TEMPO, 0.5, 0.45)
        ),
        "mallet": Track(
            sampled("mallet", MARIMBA),
            -26,
            room=0.3,
            low=120,
            echo=echo(TEMPO, 0.4, 0.3),
        ),
        "marimba": Track(
            sampled("marimba", MARIMBA), -26.5, room=0.18, low=150, pan=-0.28
        ),
        "pluck": Track(
            PLUCK,
            -27,
            room=0.2,
            duck=0.15,
            low=250,
            pan=0.28,
            opening=OPENING,
            echo=echo(TEMPO, 0.35, 0.2),
        ),
        "keys": Track(
            sampled("keys", FM_PIANO), -25.5, room=0.2, low=150, chorus=0.003
        ),
        "pad": Track(
            PAD, -28, room=0.35, duck=0.2, low=170, width=1.4, opening=OPENING
        ),
        "hum": Track(HUM, -30, room=0.1, low=60),
    },
    gains=(
        (0, 1.5),
        (4, 0.5),
        (12, 0),
        (28, 0),
        (36, 0),
        (44, -0.5),
        (52, 0),
        (60, 0),
        (60, 3),
        (68, 2),
        (72, 0),
        (88, -0.3),
        (92, 0),
        (98, 1.2),
        (104, 0.5),
    ),
    room=2.2,
)

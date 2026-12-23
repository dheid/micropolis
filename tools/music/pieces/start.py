"""The start music "Skyline": G major with a middle in E flat, 122 BPM, 84 bars, 2:50.

Nu-disco for the moment before the first road: a city that wants to be built. Digital
sounds of our own (synth.py) with vibraphone, piano, horn and brass. Bars from 1:

- 1-2 the hook at once, over the beat and an arpeggio that opens up
- 3-10 the hook with the whole band
- 11-18 verse: a melody of its own on a digital bell, thinner beat
- 19-22 lift: the harmony climbs, the kick gives way
- 23-30 chorus with strings and the lead an octave higher
- 31-32 break: the hook cut into sixteenths
- 33-40 second verse: another bass, the vibraphone answers
- 41-44 lift, by another way
- 45-52 second chorus with a horn as counter-melody and brass
- 53-64 middle part in E flat major: half the beat, the vibraphone sings
- 65-68 build-up over the bass note D
- 69-78 last chorus, everybody
- 79-84 way out: the band leaves, the vibraphone plays the hook once more

The leitmotif G A B D is the hook, in this order and always in the rhythm of three
eighths and a long note that comes early: openly in bars 1, 3, 7, 9, 23, 27, 29, 45, 49,
51, 69, 73, 75, 77, as the way into bar 81 and at the end in bar 83; in bar 61 in E flat
major, as a surprise. Below it the bass climbs, C D D# E and C C# D.
"""

import itertools
from collections.abc import Sequence

from score import (
    BEATS,
    DRUM,
    PHRASE_END,
    Harmony,
    Instrument,
    Score,
    Stroke,
    Touch,
    closest,
    lowest,
    octaves,
    steps,
)
from studio import Echo, Mix, Track
from synth import Chime, Clap, Crash, Hat, Kick, Riser, Snare, Timbre, Tom

TITLE = "Skyline"
SECONDS = (150, 180)
TEMPO = 122
SLOWEST = 88  # beats per minute at the very end
SLOWING = 3  # bars at the end, in which the tempo falls

CLIMB = "Cmaj7|Dadd6|B7/D#|Em9|Cmaj7|A9/C#|G/D|D9sus"
FORM = [
    ("intro", "Cmaj9|D"),
    ("hook", CLIMB),
    ("verse", "Em9|Bm7|Cmaj9|Fmaj7|Em9|Bm7|Fmaj7|E7b9"),
    ("lift", "Am7|Bm7|Cmaj7|Dsus"),
    ("chorus", CLIMB),
    ("break", "Em9|B7b9"),
    ("verse 2", "Em9|Bm7|Cmaj9|Fmaj7|Em9|Bm7|Fmaj7|E7b9"),
    ("lift 2", "Am7|Bm7|C#m7b5|D9sus"),
    ("chorus 2", CLIMB),
    (
        "middle",
        "Ebmaj9|Bb/D|Cm9|Gm7|Abmaj7|Eb/G|Fm9|Bb9sus|Eb|Cm9|Am7b5|D7b9",
    ),
    ("build", "C/D|D|Em7/D|D9sus"),
    ("last", f"{CLIMB}|Cmaj7|D"),
    ("out", "Em9|Cmaj7|Dsus|Em7|Gadd6|G"),
]

# Melodies, one bar between two |, see score.melody()
HOOK = "G4 .5 A4 .5 B4 .5 D5 1.5"  # and one beat more
LEAD = {
    "intro": "G4 .5 A4 .5 B4 .5 D5 2 r .5|r 4",
    "hook": f"""\
{HOOK} E5 .5 D5 .5|B4 .5 A4 1.5 r .5 D5 .5 B4 .5 A4 .5
A4 .5 B4 .5 D#5 .5 F#5 1.5 A5 .5 F#5 .5|G5 1 E5 .5 B4 1 r 1.5
{HOOK} G5 .5 E5 .5|C#5 .5 E5 1.5 r .5 B4 .5 C#5 .5 E5 .5
{HOOK} B5 .5 A5 .5|G5 .5 E5 .5 D5 .5 A4 1 r 1.5""",
    "lift": """\
C5 1.5 B4 .5 A4 1 E5 1|D5 1.5 B4 .5 F#5 2
E5 1.5 D5 .5 G5 1 B5 1|A5 3 r 1""",
    "chorus": f"""\
{HOOK} E5 .5 D5 .5|B4 .5 A4 1.5 r .5 D5 .5 E5 .5 F#5 .5
A4 .5 B4 .5 D#5 .5 F#5 1.5 A5 .5 F#5 .5|G5 1.5 B5 .5 G5 .5 E5 .5 r 1
{HOOK} G5 .5 E5 .5|C#5 .5 E5 1.5 r .5 E5 .5 G5 .5 A5 .5
{HOOK} B5 .5 A5 .5|G5 .5 E5 .5 D5 .5 E5 1 r 1.5""",
    "break": """\
G4 .25 r .25 G4 .25 A4 .25 r .25 A4 .25 B4 .25 r .25 \
B4 .25 D5 .25 r .25 D5 .25 r 1|r 1 D5 .25 B4 .25 A4 .25 G4 .25 r 2""",
    "lift 2": """\
C5 1 E5 .5 C5 .5 A4 1 E5 1|D5 1 F#5 .5 D5 .5 B4 1 F#5 1
E5 1 G5 .5 E5 .5 C#5 1 B5 1|A5 1.5 G5 .5 E5 1 r 1""",
    "chorus 2": f"""\
{HOOK} E5 .5 D5 .5|B4 .5 A4 2 r .5 B4 .5 A4 .5
A4 .5 B4 .5 D#5 .5 F#5 1.5 B5 .5 A5 .5|G5 .5 F#5 .5 G5 .5 E5 1 r 1.5
{HOOK} G5 .5 E5 .5|C#5 .5 E5 1.5 r .5 G5 .5 E5 .5 C#5 .5
{HOOK} B5 .5 A5 .5|G5 1 E5 .5 D5 1 r 1.5""",
    "build": """\
G4 .5 A4 .5 B4 .5 r 2.5|A4 .5 B4 .5 D5 .5 r 2.5
B4 .5 D5 .5 E5 .5 r .5 B4 .5 D5 .5 E5 .5 r .5|D5 .5 E5 .5 G5 .5 A5 1.5 r 1""",
    "last": f"""\
{HOOK} E5 .5 D5 .5|B4 .5 A4 1 D5 .5 E5 .5 F#5 .5 A5 .5 r .5
A4 .5 B4 .5 D#5 .5 F#5 1.5 A5 .5 F#5 .5|G5 1 B5 .5 A5 .5 G5 .5 E5 .5 r 1
{HOOK} G5 .5 B5 .5|A5 1 G5 .5 E5 .5 C#5 1 r 1
{HOOK} B5 .5 A5 .5|G5 .5 E5 .5 D5 1 r .5 E5 .5 G5 .5 A5 .5
{HOOK} E5 .5 G5 .5|B5 .5 A5 1.5 r .5 D5 .5 E5 .5 F#5 .5""",
    "out": "D5 2 r 2|r 2.5 G4 .5 A4 .5 B4 .5|D5 2 r 2|r 4|r 4|r 4",
}
BELL = {
    "verse": """\
r .5 B4 .5 B4 .5 D5 .5 B4 .5 G4 1 r .5|r .5 A4 .5 A4 .5 B4 .5 F#4 1.5 r .5
r .5 G4 .5 G4 .5 B4 .5 E5 1 D5 .5 B4 .5|C5 1.5 B4 .5 A4 1.5 r .5
r .5 B4 .5 B4 .5 D5 .5 G5 1 F#5 .5 D5 .5|F#5 .5 D5 1 B4 1 r 1.5
r .5 A4 .5 C5 .5 E5 .5 G5 1 E5 .5 C5 .5|D5 .5 B4 .5 G#4 1 r 2""",
    "verse 2": """\
r .5 B4 .5 B4 .5 D5 .5 E5 .5 B4 1 r .5|r .5 A4 .5 A4 .5 B4 .5 D5 1 B4 .5 F#4 .5
G4 .5 r .5 G4 .5 B4 .5 E5 1 G5 .5 E5 .5|C5 .5 A4 .5 E5 1.5 r 1.5
r .5 B4 .5 B4 .5 D5 .5 G5 1 F#5 .5 D5 .5|A5 .5 F#5 1 D5 1 B4 .5 r 1
C5 .5 E5 .5 A5 .5 G5 1 E5 .5 C5 1|D5 .5 B4 .5 G#4 .5 B4 .5 D5 .5 F5 1 r .5""",
}
MIDDLE = """\
r 1 G4 1 Bb4 1.5 D5 .5|F5 2 D5 1 Bb4 1
r 1 Eb5 1 D5 .5 C5 .5 G4 1|Bb4 3 r 1
r 1 C5 1 Eb5 1.5 G5 .5|Bb5 2 G5 1 Eb5 1
r 1 Ab5 1 G5 .5 F5 .5 C5 1|Eb5 2 F5 1 r 1
Eb5 .5 F5 .5 G5 .5 Bb5 2.5|r .5 G5 .5 F5 .5 Eb5 .5 D5 2
C5 .5 Eb5 .5 G5 .5 A5 2.5|F#5 2 r 2"""
LAST_HOOK = "G4 .5 A4 .5 B4 .5 D5 2.5|G5 4"
HORN = """\
r 2 E4 .5 D4 .5 C4 1|B3 1 A3 1 r 2
r 2 B3 .5 C#4 .5 D#4 1|E4 1.5 D4 .5 B3 1 G3 1
r 2 E4 .5 F#4 .5 G4 1|E4 1 C#4 1 r 2
r 2 B3 .5 D4 .5 G4 1|E4 1 D4 1 C4 1 A3 1"""
STRINGS = {
    "chorus": "E5 4|F#5 4|F#5 2 A5 2|G5 4|E5 2 G5 2|E5 2 C#5 2|D5 2 G5 2|A5 1.5 G5 2.5",
    "last": """\
E5 2 G5 2|F#5 4|F#5 2 A5 2|B5 2 G5 2|E5 2 G5 2|A5 2 G5 2|D5 2 G5 2|A5 1.5 G5 2.5
E5 2 G5 2|F#5 2 A5 1 r 1""",
}
ANSWERS = {  # of the vibraphone: section, bar of the section
    ("verse 2", 0): "r 3 G5 .5 D5 .5",
    ("verse 2", 3): "r 2.5 A5 .5 G5 .5 E5 .5",
    ("verse 2", 5): "r 3 F#5 .5 A5 .5",
    ("verse 2", 7): "r 3.5 G#5 .5",
}

# Drums in sixteenths, see score.steps(); the bars of a list come in turn
KICK_FOUR = ["X...X...X...X...", "X...X...X...X..o"]
BACKBEAT = ["....X.......X..."]
OFF_HATS = ["..x...x...x...x."]
SHIMMER = ["oggxoggxoggxoggo", "o.gxo.gxo.gxo.gx"]
DRUMS = {
    "intro": {"kick": KICK_FOUR[:1], "clap": BACKBEAT, "hat": SHIMMER},
    "hook": {
        "kick": KICK_FOUR[:1],
        "clap": BACKBEAT,
        "hat": SHIMMER,
        "open": OFF_HATS,
        "snare": ["", ".......g.g.....g"],
    },
    "verse": {
        "kick": ["X...X...X...X...", "X...X...X..xX..."],
        "snare": ["....x..g....x...", "....x.......x..g"],
        "hat": ["x.o.x.o.x.o.x.og", "x.o.x.ogx.o.x.o."],
    },
    "lift": {"kick": ["X.......X..."], "clap": BACKBEAT, "hat": SHIMMER},
    "chorus": {
        "kick": KICK_FOUR,
        "clap": BACKBEAT,
        "hat": SHIMMER[::-1],
        "open": OFF_HATS,
        "snare": [".......g.g.....g", ".g.....g.g..g..g"],
    },
    "break": {"kick": ["X..X..X..X..X...", "X..."]},
    "verse 2": {
        "kick": ["X...X..xX...X...", "X...X...X..xX.x."],
        "snare": ["....x..g.g..x...", "....x..g..g.x..g"],
        "hat": ["x.ogx.o.x.ogx.o.", "xgo.x.ogxgo.x.og"],
        "open": ["..............o.", "......o........."],
    },
    "lift 2": {
        "kick": ["X.......X.....x."],
        "clap": BACKBEAT,
        "hat": SHIMMER,
        "snare": ["", ".......g.g..g.gg"],
    },
    "chorus 2": {
        "kick": ["X...X...X...X..o", "X...X...X..oX..."],
        "clap": ["....X.......X..g", "....X..g....X..."],
        "hat": SHIMMER,
        "open": OFF_HATS,
        "snare": [".g.....g.g.....g", ".......g.gg....g"],
    },
    "middle": {
        "kick": ["X.........x.....", "X.....x...x....."],
        "snare": ["........X.......", "........X.....g."],
        "hat": ["x...o...x...o.o.", "x...o.o.x...o..."],
    },
    "build": {"kick": KICK_FOUR[:1]},
    "last": {
        "kick": KICK_FOUR,
        "clap": BACKBEAT,
        "hat": ["xgoxxgoxxgoxxgox", "xgoxogoxxgoxogoo"],
        "open": OFF_HATS,
        "snare": [".g.....g.g..g..g", ".......g.gg....g"],
    },
    "out": {"kick": KICK_FOUR[:1], "clap": BACKBEAT, "hat": SHIMMER},
}
QUIET = ""  # a drum that rests in a bar
FILLS = {  # section, bar of the section: what differs from the pattern
    ("intro", 1): {"snare": "..........o.xoxX"},
    ("hook", 3): {"snare": "............o.xx", "open": "..x...x...x....."},
    ("hook", 7): {
        "kick": "X...X...X..X..X.",
        "snare": "........o.xoxxXX",
        "open": QUIET,
    },
    ("verse", 3): {"tom": "..........x..x.."},
    ("verse", 7): {"kick": "X...X...X.......", "snare": "....x.....xoxoXX"},
    ("lift", 3): {"kick": "X...X...", "snare": "o.o.o.o.xoxoX...", "clap": QUIET},
    ("chorus", 3): {"tom": "............x.xx"},
    ("chorus", 7): {"snare": "........xgxgxxXX", "open": "..x...x........."},
    ("break", 0): {"clap": "...x..x..x..X..."},
    ("break", 1): {"tom": "....x.x.xx.xx.xx", "snare": "..............XX"},
    ("verse 2", 3): {"snare": "....x..g..x.x.xx"},
    ("verse 2", 7): {
        "kick": "X...X...X.......",
        "tom": "........x..x..x.",
        "hat": QUIET,
    },
    ("lift 2", 3): {"kick": "X..X..X.", "snare": "g.o.o.x.xxxxX...", "clap": QUIET},
    ("chorus 2", 3): {"snare": "..........xoxxXo"},
    ("chorus 2", 7): {
        "kick": "X...X...X.......",
        "snare": QUIET,
        "tom": "......x.x..x..x.",
    },
    ("middle", 3): {"tom": "............x..x"},
    ("middle", 7): {"tom": "..........x..x.x"},
    ("middle", 8): {"kick": "X...............", "snare": QUIET},
    ("middle", 9): {"kick": QUIET, "snare": QUIET},
    ("middle", 10): {"kick": QUIET, "snare": QUIET, "hat": QUIET},
    ("middle", 11): {"kick": QUIET, "snare": QUIET, "hat": QUIET},
    ("build", 0): {"snare": "o...o...o...o..."},
    ("build", 1): {"snare": "o.o.o.o.o.o.o.o.", "clap": "....x.......x..."},
    ("build", 2): {"snare": "ogogogogxoxoxoxo", "clap": "....x...x...x.x."},
    ("build", 3): {"kick": "X..X..X.....", "snare": "xxxxxxxxX.X.X..."},
    ("last", 3): {"snare": "........o.xoxxXo"},
    ("last", 7): {"tom": "........x.xx.xx.", "snare": "..............XX"},
    ("last", 9): {"kick": "X...X...X..X..X.", "snare": "........xoxoxxXX"},
    ("out", 1): {"clap": "....x.......x...", "snare": "............o.o."},
    ("out", 2): {"kick": "X...x...o.......", "clap": "....o...", "hat": "o.g.o.g.g."},
    ("out", 3): {"kick": QUIET, "clap": QUIET, "hat": QUIET},
    ("out", 4): {"kick": QUIET, "clap": QUIET, "hat": QUIET},
    ("out", 5): {"kick": QUIET, "clap": QUIET, "hat": QUIET},
}
CRASHES = [name for name, _ in FORM if name not in {"verse", "break", "build"}]
RISERS = [("intro", 1, 1), ("lift", 2, 2), ("lift 2", 2, 2), ("build", 1, 3)]

# The bass, as (beat, length, semitones above the root, velocity); LEADING is the note
# that leads to the next root. It is written for bars that come in turn.
Figure = list[tuple[float, float, int, float]]
LEADING = -1
BETWEEN: list[Figure] = [  # the kicks, as in the first bars
    [
        (0.5, 0.35, 0, 92),
        (0.75, 0.2, 12, 60),
        (1.5, 0.4, 0, 94),
        (2.5, 0.35, 0, 92),
        (2.75, 0.2, 12, 64),
        (3.25, 0.2, 7, 66),
        (3.5, 0.4, 0, 90),
    ],
    [
        (0.5, 0.35, 0, 92),
        (1, 0.2, 12, 58),
        (1.5, 0.35, 0, 94),
        (1.75, 0.2, 12, 64),
        (2.5, 0.4, 0, 92),
        (3.25, 0.2, 12, 68),
        (3.5, 0.2, 7, 84),
        (3.75, 0.2, LEADING, 80),
    ],
]
RUN: Figure = [  # at the end of a phrase
    (0.5, 0.35, 0, 92),
    (1.5, 0.35, 0, 94),
    (2.25, 0.2, 7, 74),
    (2.5, 0.2, 12, 84),
    (3, 0.2, 7, 80),
    (3.25, 0.2, 12, 70),
    (3.5, 0.2, 7, 84),
    (3.75, 0.2, LEADING, 86),
]
EIGHTHS: Figure = [(n / 2, 0.35, 0, 76 + 2 * n) for n in range(8)]
WITH_DOWNBEATS: list[Figure] = [[(0, 0.3, 0, 86), *figure] for figure in BETWEEN]
BASS: dict[str, list[Figure]] = {
    "intro": [[], BETWEEN[1]],
    "hook": [*BETWEEN, BETWEEN[0], RUN],
    "verse": [
        [(0, 0.8, 0, 92), (1.5, 0.35, 0, 84), (2.5, 0.8, 0, 90), (3.5, 0.2, 7, 70)],
        [
            (0, 0.8, 0, 92),
            (1.25, 0.2, 12, 60),
            (1.5, 0.35, 0, 84),
            (2.5, 0.4, 7, 82),
            (3.25, 0.2, 0, 74),
            (3.5, 0.35, LEADING, 82),
        ],
    ],
    "lift": [EIGHTHS, EIGHTHS, EIGHTHS, EIGHTHS[:6]],
    "chorus": [*WITH_DOWNBEATS, WITH_DOWNBEATS[0], RUN],
    "break": [[(n * 0.75, 0.3, 0, 94) for n in range(5)], [(0, 0.4, 0, 96)]],
    "verse 2": [
        [
            (0, 0.45, 0, 94),
            (0.75, 0.2, 0, 70),
            (1.5, 0.3, 12, 82),
            (2.25, 0.2, 0, 70),
            (2.5, 0.5, 0, 92),
            (3.25, 0.2, 10, 70),
            (3.5, 0.3, 12, 80),
        ],
        [
            (0, 0.45, 0, 94),
            (0.75, 0.4, 7, 80),
            (1.75, 0.2, 12, 72),
            (2, 0.4, 0, 86),
            (2.75, 0.2, 7, 74),
            (3, 0.35, 12, 80),
            (3.5, 0.2, 7, 78),
            (3.75, 0.2, LEADING, 84),
        ],
    ],
    "lift 2": [
        EIGHTHS,
        [(beat, held, 12 if beat % 1 else 0, v) for beat, held, _, v in EIGHTHS],
        EIGHTHS,
        [(0, 0.5, 0, 92), (0.75, 0.5, 0, 88), (1.5, 0.5, 0, 92), (2, 0.9, 0, 94)],
    ],
    "chorus 2": [WITH_DOWNBEATS[1], BETWEEN[0], WITH_DOWNBEATS[0], RUN],
    "middle": [
        [(0, 1.9, 0, 84), (2.5, 1.2, 7, 70)],
        [(0, 1.7, 0, 84), (2, 1.2, 0, 72), (3.5, 0.4, LEADING, 70)],
    ],
    "build": [
        [(n, 0.4, 0, 80) for n in range(4)],
        EIGHTHS,
        [(n / 4, 0.18, 0, 66 + n + 8 * (n % 4 == 0)) for n in range(16)],
        [(0, 0.5, 0, 96), (0.75, 0.5, 0, 96), (1.5, 0.5, 0, 98), (2, 0.8, 12, 90)],
    ],
    "last": [*WITH_DOWNBEATS, WITH_DOWNBEATS[0], RUN],
    "out": [BETWEEN[0], BETWEEN[1], [(0, 1.4, 0, 84), (2, 1.6, 0, 70)], [], [], []],
}
LOW = ("verse", "verse 2")  # these go down to the lowest E

# The chords: part, then (beat, length, velocity) for bars that come in turn
Rhythm = list[tuple[float, float, float]]
PUSHED: list[Rhythm] = [
    [(0, 0.4, 72), (0.75, 0.3, 62), (1.5, 0.5, 70), (2.5, 0.4, 66)],
    [(0, 0.4, 72), (0.75, 0.3, 62), (1.5, 0.5, 70), (2.5, 0.4, 66), (3.25, 0.5, 70)],
]
HELD: list[Rhythm] = [[(0, 3.9, 58)]]
CHORDS: dict[str, list[tuple[str, list[Rhythm]]]] = {
    "hook": [("piano", PUSHED)],
    "verse": [
        ("epiano", [[(0, 1.2, 60), (1.75, 0.4, 66), (3, 0.6, 58)], [(0.5, 1.6, 64)]])
    ],
    "lift": [("piano", PUSHED), ("pad", HELD)],
    "chorus": [("piano", PUSHED[::-1]), ("pad", HELD)],
    "break": [("piano", [[(n * 0.75, 0.3, 78) for n in range(5)], [(0, 0.4, 84)]])],
    "verse 2": [
        (
            "epiano",
            [
                [(0.5, 0.3, 62), (1.25, 0.8, 68), (2.75, 0.3, 60), (3.5, 0.4, 66)],
                [(0, 0.5, 64), (0.75, 0.4, 58), (1.75, 1.2, 68)],
            ],
        ),
        ("pad", HELD),
    ],
    "lift 2": [("piano", [[(0, 0.6, 72), (0.75, 0.6, 70), (1.5, 1.4, 74)]])],
    "chorus 2": [("piano", PUSHED), ("pad", HELD)],
    "middle": [("epiano", [[(0, 2.4, 60), (2.5, 1.3, 52)]]), ("pad", HELD)],
    "build": [("pad", HELD), ("piano", [[], [], PUSHED[0], [(0, 0.6, 80)]])],
    "last": [("piano", PUSHED), ("pad", HELD)],
    "out": [("piano", [*PUSHED, [(0, 1.5, 64)], [(0, 3, 50)], [], []]), ("pad", HELD)],
}
CHOPS: Rhythm = [  # of the muted guitar, off the beat
    (0.25, 0.1, 52),
    (0.5, 0.12, 66),
    (1.25, 0.1, 50),
    (1.75, 0.12, 64),
    (2.25, 0.1, 50),
    (2.5, 0.12, 62),
    (3, 0.1, 46),
    (3.75, 0.12, 66),
]
CHOPPED = {"hook": 4, "chorus": 0, "verse 2": 0, "chorus 2": 0, "last": 0}  # from bar
BRASS: dict[str, list[Rhythm]] = {
    "chorus 2": [
        [],
        [(2.5, 0.2, 60), (3, 0.4, 70)],
        [],
        [(2.5, 0.2, 62), (3.25, 0.5, 72)],
    ],
    "last": [[(0, 0.3, 66)], [(3, 0.2, 60), (3.5, 0.3, 70)], [], [(2.75, 0.8, 72)]],
}

# The arpeggio: which note of the ladder in each sixteenth, - is a rest
ARPEGGIOS = {
    "intro": ["0132435601324356", "0213243546354657"],
    "verse": ["0--2--4-0--3--5-", "1--3--5-2--4--6-"],
    "lift": ["0123123423453456"],
    "chorus": ["0213243502132435", "6543543243213210"],
    "break": ["0--3--5--3--6---", "----------------"],
    "verse 2": ["0-23-4-20-35-4-3", "1-34-5-31-46-5-4"],
    "lift 2": ["0246135702461357"],
    "chorus 2": ["0415263704152637", "0132435601324356"],
    "middle": ["6-4-3-1-5-3-2-0-", "5-3-4-2-6-4-5-3-"],
    "build": [
        "0-1-2-3-0-1-2-3-",
        "0-2-1-3-2-4-3-5-",
        "0123234534564567",
        "4567456745670---",
    ],
    "last": ["0213243502132435", "4657354624351324", "0123123423453456"],
    "out": ["0213243502132435", "0-2-1-3-2-4-3-5-", "0---2---4---5---", "", "", ""],
}
ARPEGGIOS["hook"] = ["0132435601324356", "0213243502132435"]

GUIDE = 0.75 * 60 / TEMPO  # seconds of three sixteenths
CRISP = Touch(legato=0.86, accent=3, jitter=0.002)
SUNG = Touch(legato=0.96, accent=3, jitter=0.006)
WIDEST_VOICING = 15  # semitones
RUBS = (1, 13)  # semitones between two voices of a chord


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, swing=0.02, seed=2050)
    melodies(score)
    drums(score)
    chords(score)
    for bar in range(len(score.bars)):
        section, number = place(score, bar)
        figures = BASS[section]
        riff(score, bar, figures[number % len(figures)], 28 if section in LOW else 31)
    ending(score)
    return score


def place(score: Score, bar: int) -> tuple[str, int]:
    """The section of a bar and which one of the section it is."""
    section = score.section(bar)
    return section, bar - score.sections[section]


def melodies(score: Score) -> None:
    """The lead with its vibraphone, the bell, the horn and the strings."""
    for section, text in LEAD.items():
        score.line("lead", score.sections[section], text, 88, CRISP)
        if section != "break":
            score.line("vibraphone", score.sections[section], text, 76, CRISP)
    for section in ("chorus", "last"):
        score.line(
            "high", score.sections[section], octaves(LEAD[section], 1), 80, CRISP
        )
    for section, text in BELL.items():
        score.line("bell", score.sections[section], text, 84, CRISP)
    score.line("vibraphone", score.sections["middle"], MIDDLE, 74, SUNG)
    score.line("soft lead", score.sections["middle"], MIDDLE, 80, SUNG)
    score.line("vibraphone", score.sections["out"] + 4, LAST_HOOK, 60, SUNG)
    score.line("bell", score.sections["out"] + 4, LAST_HOOK, 60, SUNG)
    for (section, bar), text in ANSWERS.items():
        score.line("vibraphone", score.sections[section] + bar, text, 70, CRISP)
    for section in ("chorus 2", "last"):
        score.line("horn", score.sections[section], HORN, 66, SUNG)
    for section, text in STRINGS.items():
        score.line("strings", score.sections[section], text, 62, SUNG)


def drums(score: Score) -> None:
    """The patterns with their fills, cymbals and risers."""
    for bar in range(len(score.bars)):
        section, number = place(score, bar)
        patterns = {
            part: bars[number % len(bars)] for part, bars in DRUMS[section].items()
        }
        for part, pattern in (patterns | FILLS.get((section, number), {})).items():
            steps(score, part, bar, pattern)
    for section in CRASHES:
        steps(score, "crash", score.sections[section], "X")
    for section, bar, bars in RISERS:
        beat = (score.sections[section] + bar) * BEATS
        score.note("riser", Stroke(beat, bars * BEATS, DRUM, 100), 0)


def chords(score: Score) -> None:
    """Piano, electric piano, pad, guitar, brass and the arpeggio."""
    harmony = Harmony(score, LEAD | BELL | {"middle": MIDDLE})
    notes = high = None
    for bar in range(len(score.bars)):
        section, number = place(score, bar)
        ((_, tones, _, _),) = harmony(bar)
        notes, high = voicing(tones, 55, notes), voicing(tones, 64, high)
        for part, rhythms in CHORDS.get(section, []):
            stab(score, part, bar, notes, rhythms[number % len(rhythms)])
        if number >= CHOPPED.get(section, len(score.bars)):
            stab(score, "chops", bar, high[1:], CHOPS)
        if section in BRASS:
            rhythms = BRASS[section]
            stab(score, "brass", bar, notes, rhythms[number % len(rhythms)])
        patterns = ARPEGGIOS[section]
        arpeggio(score, bar, notes, patterns[number % len(patterns)])


def voicing(
    tones: Sequence[int], bottom: int, last: Sequence[int] | None
) -> tuple[int, ...]:
    """Three notes close to the last chord; the root is left to the bass."""

    def penalty(notes: Sequence[int]) -> float:
        rubs = sum(b - a in RUBS for a, b in itertools.combinations(notes, 2))
        return rubs * 5 + (notes[-1] - notes[0] > WIDEST_VOICING) * 20

    choices = [note for note in range(bottom, bottom + 17) if note % 12 in tones]
    needed = set(tones[1:] if len(tones) > PHRASE_END else tones)
    chosen = itertools.combinations(choices, 3)
    return closest(chosen, needed, last, bottom + 8, penalty)


def stab(
    score: Score, part: str, bar: int, notes: Sequence[int], rhythm: Rhythm
) -> None:
    """The chord of a bar in a rhythm."""
    for beat, held, velocity in rhythm:
        for finger, note in enumerate(notes):
            start = bar * BEATS + beat + finger * 0.004
            score.note(part, Stroke(start, held, note, velocity), 0.003)


def arpeggio(score: Score, bar: int, notes: Sequence[int], pattern: str) -> None:
    """The notes of the chord in sixteenths, over two octaves and a half."""
    ladder = [note + octave for octave in (0, 12, 24) for note in notes]
    for step, sign in enumerate(pattern):
        if sign != "-":
            accent = (84, 60, 66, 74)[step % 4]
            stroke = Stroke(bar * BEATS + step / 4, 0.2, ladder[int(sign)], accent)
            score.note("arpeggio", stroke, 0.0015)


def riff(score: Score, bar: int, figure: Figure, bottom: int) -> None:
    """The bass figure of a bar on the root of its chord."""
    ((low, tones, _, _),) = score.chords(bar)
    root = lowest(low, bottom)
    for beat, held, above, velocity in figure:
        note = root + above
        if above == LEADING:
            target = lowest(score.chords(bar + 1)[0][0], bottom)
            note = target - 1 if target > bottom else target + 2
        elif above % 12 and note % 12 not in tones:  # keeps to the chord
            near = [n for n in range(note - 3, note + 4) if n % 12 in tones]
            note = min(near, key=lambda n: abs(n - root - above))
        score.note("bass", Stroke(bar * BEATS + beat, held, note, velocity), 0.003)


def ending(score: Score) -> None:
    """The last chord, struck once, below the last note of the hook."""
    beat = (len(score.bars) - 1) * BEATS
    for part, notes in (("piano", (43, 55, 62)), ("epiano", (59, 62, 64))):
        for finger, note in enumerate(notes):
            late = finger * 0.03
            score.note(part, Stroke(beat + late, 4 - late, note, 52), 0.003)


# The sound. The levels are dB as the ear weights them, see studio.loud()

SYNTH_LEAD = Timbre(
    width=0.32,
    voices=(-9, 0, 9),
    spread=0.5,
    cutoff=2600,
    sweep=1.6,
    fall=0.12,
    resonance=0.5,
    sustain=0.75,
    release=0.1,
    vibrato=14,
    body=0.45,
)
SOFT_LEAD = Timbre(
    width=0.5,
    voices=(-5, 5),
    spread=0.4,
    cutoff=1300,
    sweep=1,
    attack=0.03,
    sustain=0.8,
    release=0.2,
    vibrato=16,
    body=0.6,
)
PLUCK = Timbre(
    voices=(-6, 6),
    spread=0.7,
    cutoff=900,
    sweep=3,
    fall=0.05,
    resonance=1.1,
    attack=0.002,
    decay=0.09,
    sustain=0.12,
    release=0.09,
)
SYNTH_BASS = Timbre(
    voices=(0, 7),
    cutoff=420,
    sweep=4,
    fall=0.06,
    resonance=0.9,
    attack=0.003,
    decay=0.16,
    sustain=0.55,
    release=0.04,
    body=1.1,
)
PAD = Timbre(
    voices=(-14, -6, 5, 13),
    spread=1,
    cutoff=1300,
    sustain=0.9,
    attack=0.05,
    release=0.3,
)
# bar, counted from 0: how far the filters of arpeggio and pad are open
OPENING = (
    (0, 0.5),
    (2, 1.2),
    (10, 1.2),
    (11, 0.8),
    (18, 0.9),
    (22, 2.2),
    (23, 1.6),
    (30, 1.6),
    (32, 0.8),
    (40, 1),
    (44, 2.3),
    (45, 1.7),
    (52, 1.7),
    (53, 0.8),
    (62, 0.7),
    (68, 2.6),
    (69, 1.9),
    (78, 1.8),
    (84, 0.5),
)
MIX = Mix(
    tracks={
        "kick": Track(Kick(), -20.5),
        "bass": Track(SYNTH_BASS, -21, duck=0.5, low=35, width=0.2),
        "clap": Track(Clap(highest=4200), -25.5, room=0.25, low=300),
        "snare": Track(Snare(highest=6000), -28.5, room=0.2, low=140),
        "hat": Track(Hat(0.022, 9500), -36.5, low=4000, pan=0.18),
        "open": Track(Hat(0.075, 9000), -34.5, low=4000, pan=-0.12),
        "crash": Track(Crash(highest=8000), -32.5, room=0.3, low=900),
        "tom": Track(Tom(), -26, room=0.2, low=70, pan=-0.2),
        "riser": Track(Riser(highest=7000), -30, room=0.3, low=400),
        "lead": Track(
            SYNTH_LEAD,
            -17.8,
            room=0.16,
            low=180,
            echo=Echo(GUIDE, 0.42, 0.34),
            chorus=0.0022,
        ),
        "high": Track(SYNTH_LEAD, -26, room=0.25, low=400),
        "vibraphone": Track(
            Instrument("vibraphone", 11, 120, 64), -23, room=0.2, low=180
        ),
        "bell": Track(Chime(), -19, room=0.2, low=200, echo=Echo(GUIDE, 0.45, 0.34)),
        "soft lead": Track(
            SOFT_LEAD, -22, room=0.3, low=200, echo=Echo(GUIDE, 0.4, 0.3)
        ),
        "horn": Track(Instrument("horn", 60, 100, 64), -25, room=0.25, low=150),
        "strings": Track(
            Instrument("strings", 48, 100, 64), -28, room=0.3, duck=0.3, low=300
        ),
        "brass": Track(
            Instrument("brass", 61, 100, 64), -28, room=0.2, low=180, pan=0.2
        ),
        "piano": Track(
            Instrument("piano", 0, 100, 64),
            -26.5,
            room=0.12,
            duck=0.35,
            low=170,
            pan=-0.1,
        ),
        "epiano": Track(
            Instrument("epiano", 4, 100, 64),
            -25,
            room=0.15,
            duck=0.25,
            low=170,
            chorus=0.003,
        ),
        "chops": Track(
            Instrument("chops", 28, 100, 64), -31.5, room=0.1, low=350, pan=0.35
        ),
        "arpeggio": Track(
            PLUCK,
            -28.5,
            room=0.2,
            duck=0.45,
            low=250,
            opening=OPENING,
            echo=Echo(GUIDE, 0.5, 0.4),
        ),
        "pad": Track(
            PAD,
            -28.5,
            room=0.25,
            duck=0.6,
            low=200,
            width=1.3,
            opening=OPENING,
            chorus=0.0022,
        ),
    },
    # bar, counted from 0, and dB: the verses step back, the last chorus is the loudest
    gains=(
        (0, -1),
        (10, -1),
        (10, -2.5),
        (18, -2.5),
        (18, -3),
        (22, -1.5),
        (22, -0.5),
        (32, -0.5),
        (32, -2),
        (40, -2),
        (40, -2.5),
        (44, -1),
        (44, 0),
        (52, 0),
        (52, -3),
        (60, -2.5),
        (64, -4),
        (68, -0.5),
        (68, 0.8),
        (78, 0.8),
        (81, -1.5),
        (83, -3),
        (84, -3),
    ),
)

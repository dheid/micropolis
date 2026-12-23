"""The village by day "Mast to Mast": E minor and C major, 100 BPM, 112 bars.

A power line is laid across the country. A call of three notes, three, three and two
sixteenths long, runs along it and comes back as its own echo: first to one mast, later
to four. Between its runs it rests. A bass in pulsing eighths drives the piece.
Bars from 1:

- 1-8 opening: broken chords of the FM piano; the call is heard far away
- 9-24 the theme on the digital lead, the glass echoes its first bars
- 25-32 C major: a song of the FM piano and the glass, without the call
- 33-40 solo of the marimba
- 41-48 the valley: quiet, long notes over the broken chords, no beat
- 49-64 the line: the bass stays on E, the call runs over four masts, then faster, then
  back from the last one; the beat grows
- 65-72 the theme on the glass, the bass walks in half notes
- 73-88 C major again: the song on the digital lead, its second half higher
- 89-104 the last theme with a second voice, up to its highest point
- 105-112 end: the players leave, the call fades in the distance

The leitmotif G A B D, hidden: the top notes of the broken chords in bars 1-2 (disguise
5), the bass in half notes in bars 65-66 (1) and backwards in bars 109-110 (6).
"""

from typing import NamedTuple

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import (
    BASS,
    FM_PIANO,
    GLASS,
    KIT,
    LEAD,
    MARIMBA,
    PAD,
    PLUCK,
    VOICE,
    echo,
    sampled,
)
from score import BEATS, Score, Touch, octaves
from studio import Mix, Track

TITLE = "Mast to Mast"
TEMPO = 100
SLOWEST = 76  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.03  # less than in "Blueprint", so that three, three and two stay clear

FORM = [
    ("opening", "Em7|G|Em7|Gadd6|Cadd6|Gadd6/B|Am7|D9sus"),
    ("theme", "Em9|Gadd6/D|Cmaj9|A9/C#|Dadd6|Bm7|Cmaj9|D9sus"),
    ("theme higher", "Em9|Gadd6/D|Cmaj9|A9/C#|Cmaj9|Bm7|Am9|D9sus"),
    ("song", "Cmaj9|Em7|Fmaj9|Dm9|Cadd6/E|Fmaj9|Dm9|G9sus"),
    ("solo", "Em9|Em9|A9|A9|Cmaj9|Gadd6/B|Am9|D9sus"),
    ("valley", "Cadd6|Gadd6/B|Am9|Em7|Cadd6|Gadd6/B|A9|D9sus"),
    ("line", "Em9|Em9|A9/E|A9/E|Cmaj9/E|Cmaj9/E|Dadd6/E|Dadd6/E"),
    ("line faster", "Cmaj9|Cmaj9|Dadd6|Dadd6|Em9|Gadd6/D|A9/C#|D9sus"),
    ("again", "Gadd6 Am7|Gadd6/B D9sus|Cmaj9|A9/C#|Dadd6|Bm7|Cmaj9|G9sus"),
    ("song again", "Cmaj9|Em7|Fmaj9|Dm9|Am9|D9/F#|Fmaj9|G9sus"),
    ("song higher", "Cmaj9|Em7|Fmaj9|Dm9|Cadd6/E|Am9|Cmaj9|D9sus"),
    ("last", "Em9|Gadd6/D|Cmaj9|A9/C#|Dadd6|Bm7|Cmaj9|D9sus"),
    ("last higher", "Em9|Gadd6/D|Cmaj9|A9/C#|Cmaj9|Dadd6|Em7|D9sus"),
    ("end", "Cmaj9|Gadd6/B|Am9|D9sus|Em7|G|Em7|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
E5 .75 B5 .75 A5 .5 r 2|G5 .75 E5 .75 D5 1.5 r 1
E5 .75 B5 .75 A5 .5 G5 1 E5 1|A5 1.5 E5 .5 C#5 1 r 1
F#5 .75 A5 .75 B5 .5 r 2|A5 .75 F#5 .75 D5 1.5 r 1
E5 .75 G5 .75 B5 .5 A5 1 G5 1|A5 2.5 r 1.5"""
THEME_HIGHER = """\
E5 .75 B5 .75 A5 .5 r 2|B5 .75 A5 .75 G5 .5 D5 1 r 1
E5 .75 G5 .75 A5 .5 B5 1 G5 1|E5 1.5 C#5 .5 A4 1 r 1
G5 .75 E5 .75 D5 .5 G5 1 B5 1|A5 1.5 F#5 .5 D5 1 r 1
E5 .75 C5 .75 B4 .5 C5 1 E5 1|G5 1 A5 1.5 r 1.5"""
SONG = """\
r 1 G5 1 E5 1.5 D5 .5|B4 2 D5 1 r 1
r 1 A5 1 G5 1.5 E5 .5|F5 1 E5 1 C5 1 r 1
r 1 E5 1 G5 1.5 C6 .5|A5 2 G5 1 r 1
F5 1 A5 1 E5 1 F5 1|D5 2.5 r 1.5"""
SOLO = """\
r .5 E5 .25 G5 .25 A5 .5 B5 .25 G5 .25 r .5 E5 .5 D5 .25 E5 .25 r .5
B4 .25 D5 .25 E5 .5 r .25 G5 .75 A#5 .25 B5 .75 r 1
C#5 .5 E5 .25 G5 .25 A5 .5 B5 .5 G5 .25 A5 .25 E5 .5 r .25 C#5 .25 E5 .5
G5 .75 F#5 .25 E5 .5 A4 .5 r 2
E5 .25 G5 .25 B5 .5 r .25 B5 .25 A5 .25 G5 .25 E5 .5 G5 .5 r .25 D5 .25 E5 .5
G5 .5 D5 .25 B4 .25 r .5 D5 .25 E5 .25 G5 .5 A5 .5 B5 1
C6 .75 B5 .25 A5 .25 G5 .25 E5 .5 r .5 C5 .25 D5 .25 E5 .5 G5 .5
A5 .75 G5 .25 E5 .5 D5 1 r 1.5"""
VALLEY = """\
r 1 B4 1 E5 2|D5 3 r 1
r 1 C5 1 G5 2|D5 2 E5 1 r 1
r 1 E5 1 B5 2|A5 1 G5 2 r 1
E5 1.5 C#5 .5 B4 2|A4 2.5 r 1.5"""
# what the lead sings between the calls, which are in CALLS
LINE = """\
r 4|r 4
r 4|r 2 E5 1 F#5 1
r 4|r 4
r 4|r 1 F#5 1 A5 1 B5 1"""
LINE_FASTER = """\
r 4|r 2 G5 1 E5 1
r 4|r 2 A5 1 F#5 1
r .5 B5 .5 G5 .5 E5 .5 B5 1.5 r .5|A5 1 G5 .5 D5 1.5 r 1
r .5 C#5 .5 E5 .5 G5 .5 B5 1.5 r .5|A5 1 G5 1 D5 1 r 1"""
AGAIN = """\
E5 .75 B5 .75 A5 .5 G5 1 E5 1|D5 .75 G5 .75 B5 .5 A5 1 r 1
r .5 B5 .5 A5 .5 G5 .5 E5 1 D5 1|E5 .75 G5 .75 C#5 1.5 r 1
F#5 .75 A5 .75 B5 .5 A5 1 F#5 1|D5 1.5 E5 .5 F#5 1 r 1
G5 .75 E5 .75 C5 .5 D5 1 E5 1|A4 1 D5 1.5 r 1.5"""
SONG_AGAIN = """\
r 1 G5 1 E5 1 D5 .5 E5 .5|B4 1.5 D5 .5 G5 1 r 1
r 1 A5 1 G5 1 E5 .5 G5 .5|F5 1.5 E5 .5 C5 1 r 1
r 1 C5 1 E5 1 B5 1|A5 1.5 F#5 .5 E5 1 r 1
A5 1 G5 1 E5 1 C5 1|D5 3 r 1"""
SONG_HIGHER = """\
r 1 G5 1 C6 1 B5 .5 A5 .5|G5 1.5 E5 .5 D5 1 r 1
r 1 A5 1 C6 1 A5 .5 G5 .5|A5 1.5 F5 .5 D5 1 r 1
E5 1 G5 1 A5 1 C6 1|B5 2 G5 1 E5 1
D5 1 E5 1 G5 1 B5 1|A5 2.5 r 1.5"""
LAST = """\
E5 .75 B5 .75 A5 .5 r 2|G5 .75 E5 .75 D5 1.5 r 1
B5 .75 G5 .75 A5 .5 G5 1 E5 1|C#5 1 E5 .5 A5 1.5 r 1
F#5 .75 A5 .75 B5 .5 r 2|A5 .75 B5 .75 F#5 1.5 r 1
G5 .75 E5 .75 G5 .5 A5 1 B5 1|A5 1 G5 .5 D5 1 r 1.5"""
LAST_HIGHER = """\
E5 .75 B5 .75 A5 .5 B5 1 D6 1|B5 .75 A5 .75 G5 .5 D5 1 r 1
E5 .75 G5 .75 A5 .5 B5 1 G5 1|A5 1.5 G5 .5 E5 1 r 1
G5 .75 B5 .75 D6 .5 B5 1 G5 1|F#5 .75 A5 .75 D6 .5 B5 1 A5 1
B5 1.5 G5 .5 E5 1 r 1|G5 1 A5 1 E5 1 r 1"""
SECOND_VOICE = """\
r 2 B3 1 D4 1|B3 3 r 1|G4 2 E4 2|E4 3 C#4 1
D4 2 F#4 2|F#4 3 D4 1|E4 2 G4 2|G4 2 E4 1 r 1"""
SECOND_VOICE_HIGHER = """\
r 2 G4 1 B4 1|G4 3 D4 1|G4 2 E4 2|E4 2 C#4 2
E4 2 G4 2|A4 2 F#4 2|G4 3 E4 1|D4 2 E4 1 r 1"""
END = """\
r 1 B5 1 G5 1 E5 1|D5 1.5 E5 .5 G5 1 r 1
r 1 E5 1 C5 1 B4 1|A4 2.5 r 1.5
D5 2 B4 2|A4 2 G4 2|r 4|r 4"""
LEADS = {
    "theme": THEME,
    "theme higher": THEME_HIGHER,
    "song": SONG,
    "solo": SOLO,
    "valley": VALLEY,
    "line": LINE,
    "line faster": LINE_FASTER,
    "again": AGAIN,
    "song again": SONG_AGAIN,
    "song higher": SONG_HIGHER,
    "last": LAST,
    "last higher": LAST_HIGHER,
    "end": END,
}
# Who sings what: part, section, melody, velocity
SINGING = [
    ("lead", "theme", THEME, 80),
    ("lead", "theme higher", THEME_HIGHER, 80),
    ("piano", "song", SONG, 80),
    ("glass", "song", SONG, 58),
    ("solo", "solo", SOLO, 80),
    # gives the marimba the overtones that small speakers need
    ("glass", "solo", SOLO, 38),
    ("glass", "valley", VALLEY, 68),
    ("far", "valley", octaves(VALLEY, -1), 78),
    ("lead", "line", LINE, 74),
    ("lead", "line faster", LINE_FASTER, 80),
    ("glass", "again", AGAIN, 76),
    ("piano", "again", AGAIN, 70),
    ("lead", "song again", SONG_AGAIN, 80),
    ("lead", "song higher", SONG_HIGHER, 82),
    ("piano", "song higher", SONG_HIGHER, 60),
    ("lead", "last", LAST, 82),
    ("glass", "last", LAST, 54),
    ("lead", "last higher", LAST_HIGHER, 84),
    ("glass", "last higher", LAST_HIGHER, 60),
    ("voice", "last", SECOND_VOICE, 80),
    ("voice", "last higher", SECOND_VOICE_HIGHER, 80),
    ("piano", "end", END, 70),
    ("glass", "end", END, 50),
]
# The broken chords of the FM piano; the first two bars have the leitmotif on top
BROKEN_CHORDS = {
    "opening": """\
E4 .5 B4 .5 D5 .5 G5 .5 G4 .5 B4 .5 E5 .5 A5 .5
D4 .5 G4 .5 D5 .5 B5 .5 G4 .5 B4 .5 E5 .5 D6 .5
E4 .5 B4 .5 D5 .5 B5 .5 G4 .5 D5 .5 E5 .5 G5 .5
D4 .5 G4 .5 B4 .5 E5 .5 G4 .5 D5 .5 B4 .5 G4 .5
C4 .5 G4 .5 B4 .5 E5 .5 G4 .5 D5 .5 B4 .5 G4 .5
B3 .5 G4 .5 D5 .5 E5 .5 G4 .5 B4 .5 D5 .5 G4 .5
C4 .5 G4 .5 A4 .5 E5 .5 G4 .5 C5 .5 A4 .5 G4 .5
C4 .5 G4 .5 A4 .5 E5 .5 G4 .5 A4 .5 D5 1""",
    "valley": """\
C4 .5 G4 .5 D5 .5 G4 .5 B4 .5 G4 .5 D4 .5 G4 .5
B3 .5 G4 .5 B4 .5 G4 .5 E4 .5 G4 .5 D4 .5 G4 .5
A3 .5 E4 .5 G4 .5 B4 .5 E4 .5 C4 .5 G4 .5 E4 .5
E4 .5 G4 .5 B4 .5 G4 .5 D4 .5 G4 .5 B4 .5 G4 .5
C4 .5 G4 .5 D5 .5 G4 .5 B4 .5 G4 .5 E4 .5 G4 .5
B3 .5 G4 .5 D5 .5 B4 .5 E4 .5 G4 .5 D4 .5 G4 .5
A3 .5 G4 .5 B4 .5 G4 .5 E4 .5 G4 .5 C#4 .5 E4 .5
C4 .5 G4 .5 A4 .5 D4 .5 G4 .5 E4 .5 D4 1""",
}


class Mast(NamedTuple):
    """Who repeats a call: how many beats later, octaves higher and how loud."""

    part: str
    later: float
    octave: int
    velocity: float


GLASS_MAST = Mast("glass", 2, 0, 46)
# the call arrives at the next mast after two beats, or already after one
FOUR_MASTS = (
    Mast("lead", 0, 0, 80),
    Mast("glass", 2, 0, 62),
    Mast("far", 4, 0, 74),
    Mast("glass", 6, 0, 44),
)
FASTER = (
    Mast("lead", 0, 0, 80),
    Mast("glass", 1, 0, 58),
    Mast("far", 2, 0, 74),
    Mast("mallet", 3, 0, 70),
)
# from the last mast to the first one
BACK = (
    Mast("far", 0, 0, 70),
    Mast("mallet", 1, 0, 66),
    Mast("glass", 2, 0, 58),
    Mast("lead", 3, 0, 78),
)
# no glass or marimba, which would sound like the signal of a phone when they are alone
FAR_AWAY = (Mast("far", 0, 0, 78), Mast("lead", 2, 0, 46))
# section, bar of the section, the three notes, who plays them
CALLS: list[tuple[str, int, str, tuple[Mast, ...]]] = [
    ("opening", 4, "E5 B5 G5", FAR_AWAY),
    ("opening", 6, "E5 C5 A4", FAR_AWAY),
    ("theme", 0, "E5 B5 A5", (GLASS_MAST,)),
    ("theme", 4, "F#5 A5 B5", (GLASS_MAST,)),
    ("theme higher", 0, "E5 B5 G5", (GLASS_MAST,)),
    ("line", 0, "E5 B5 A5", FOUR_MASTS),
    ("line", 2, "C#5 E5 G5", FOUR_MASTS[:2]),
    ("line", 4, "G5 E5 D5", FOUR_MASTS),
    ("line", 6, "A5 F#5 D5", FOUR_MASTS[:2]),
    ("line faster", 0, "E5 G5 B5", FASTER),
    ("line faster", 2, "F#5 A5 B5", BACK),
    ("last", 0, "E5 B5 G5", (Mast("far", 2, 0, 76),)),
    ("last", 4, "F#5 A5 B5", (Mast("far", 2, 0, 76),)),
    ("end", 6, "E5 B5 A5", FAR_AWAY),
]
CALL_RHYTHM = (0.75, 0.75, 0.5)  # beats
# Short answers in the rests of the melody
ANSWERS = [
    ("mallet", "theme", 1, "r 3 G4 .5 B4 .5"),
    ("mallet", "theme", 3, "r 3 E4 .5 G4 .5"),
    ("mallet", "theme", 5, "r 3 F#4 .5 A4 .5"),
    ("mallet", "theme higher", 1, "r 3 B4 .5 G4 .5"),
    ("mallet", "theme higher", 5, "r 3 D5 .5 A4 .5"),
    ("glass", "theme higher", 7, "r 2.5 E5 .5 G5 1"),
    ("mallet", "song", 1, "r 3 G4 .5 D5 .5"),
    ("mallet", "song", 3, "r 3 A4 .5 C5 .5"),
    ("mallet", "song", 5, "r 3 C5 .5 E5 .5"),
    ("glass", "solo", 3, "r 2 E5 .75 G5 .75 B5 .5"),
    ("glass", "solo", 7, "r 3 G5 1"),
    ("mallet", "again", 1, "r 3 E4 .5 G4 .5"),
    ("mallet", "again", 5, "r 3 A4 .5 B4 .5"),
    ("glass", "song again", 1, "r 3 B5 .5 G5 .5"),
    ("glass", "song again", 3, "r 3 A5 .5 F5 .5"),
    ("glass", "song again", 7, "r 3 G5 .5 A5 .5"),
    ("mallet", "last", 1, "r 3 G4 .5 B4 .5"),
    ("mallet", "last", 5, "r 3 F#4 .5 A4 .5"),
    ("glass", "last", 7, "r 2.5 E5 .5 G5 1"),
    ("mallet", "last higher", 1, "r 3 G4 .5 B4 .5"),
    ("mallet", "last higher", 3, "r 3 C#5 .5 E5 .5"),
]

# The chords, by section, for bars that come in turn
Rhythm = list[Hit]
HELD = [Hit(0, 4, 60)]
HELD_TWICE = [Hit(0, 2, 60), Hit(2, 2, 60)]
LEANING: list[Rhythm] = [
    [Hit(0, 0.4, 58), Hit(1.5, 1.2, 66), Hit(3.5, 0.45, 60)],
    [Hit(1.5, 0.45, 64), Hit(2.75, 1, 64)],
]
SWAYING: list[Rhythm] = [[Hit(0, 0.9, 60), Hit(2.5, 1.2, 62)]]
STABS: list[Rhythm] = [
    [Hit(0.75, 0.25, 62), Hit(2.5, 0.25, 64)],
    [Hit(0.75, 0.25, 62), Hit(2.5, 0.25, 64), Hit(3.25, 0.25, 58)],
]
KEYS: dict[str, list[Rhythm]] = {
    "theme": LEANING,
    "theme higher": LEANING[::-1],
    "song": SWAYING,
    "solo": STABS,
    "line": [[], [Hit(2.5, 0.25, 60), Hit(3.25, 0.25, 56)]],
    "line faster": STABS,
    "again": [[Hit(0, 1.8, 58), Hit(2, 1.8, 58)], *LEANING],
    "song again": SWAYING,
    "song higher": [[Hit(0, 0.9, 62), Hit(1.5, 0.9, 58), Hit(2.5, 1.2, 64)]],
    "last": LEANING,
    "last higher": [
        [Hit(0, 0.6, 64), Hit(0.75, 0.6, 60), Hit(1.5, 1.2, 68), Hit(3.5, 0.45, 62)]
    ],
    "end": [[Hit(0, 3.8, 54)]],
}
WITHOUT_PAD = ("solo",)
LATE_PAD = 2  # bars of the opening that the piano has for itself

# Current in the wire: which note of the chord in each sixteenth, see Band.gears()
WIRE = ["0--1--2-0--1--3-", "0--2--1-0--3--2-"]
FULL_WIRE = ["0-12-13-0-12-14-", "0-21-31-0-23-42-"]
RISING = ["0-1-2-3-1-2-3-4-", "1-2-3-4-2-3-4-5-"]
LOW_GEAR = ["0---1-0---2-1---", "0---2-1---0-1---"]
GEARS: dict[str, list[tuple[str, int, list[str]]]] = {
    "opening": [("pluck", 67, ["", "", "", "", "", "", *WIRE])],
    "theme": [("pluck", 67, WIRE)],
    "theme higher": [("pluck", 67, WIRE), ("marimba", 55, LOW_GEAR)],
    "solo": [("pluck", 67, ["0-----1---------", "----0-----2-----"])],
    "line": [("marimba", 55, FULL_WIRE), ("pluck", 67, ["", "", "", "", *WIRE * 2])],
    "line faster": [("marimba", 55, FULL_WIRE), ("pluck", 67, RISING)],
    "again": [("marimba", 55, LOW_GEAR)],
    "song higher": [("pluck", 67, RISING)],
    "last": [("pluck", 67, FULL_WIRE), ("marimba", 55, LOW_GEAR)],
    "last higher": [("pluck", 67, FULL_WIRE[::-1]), ("marimba", 55, RISING)],
    "end": [("pluck", 67, [*WIRE, WIRE[0], "0--1--2---------", ""])],
}

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
PULSE: list[Figure] = [
    (
        [
            Hit(0, 0.4, 88),
            Hit(0.5, 0.3, 64),
            Hit(1, 0.3, 68),
            Hit(1.5, 0.4, 82),
            Hit(2.5, 0.3, 66),
            Hit(3, 0.4, 80),
            Hit(3.5, 0.3, 66),
        ],
        [0, 0, 0, 0, 0, 7, 0],
    ),
    (
        [
            Hit(0, 0.4, 88),
            Hit(0.5, 0.3, 64),
            Hit(1.5, 0.4, 82),
            Hit(2, 0.3, 66),
            Hit(2.5, 0.3, 70),
            Hit(3, 0.4, 80),
            Hit(3.5, 0.4, 72),
        ],
        [0, 0, 12, 0, 0, 7, LEADING],
    ),
]
LONG: list[Figure] = [([Hit(0, 2.3, 80), Hit(2.5, 1.3, 72)], [0, 7])]
SPRINGING: list[Figure] = [
    ([Hit(0, 0.5, 86), Hit(1.5, 0.4, 72), Hit(3, 0.7, 78)], [0, 12, 7]),
    ([Hit(0, 0.5, 86), Hit(1.5, 0.4, 72), Hit(3.5, 0.4, 74)], [0, 7, LEADING]),
]
HALVES: Figure = ([Hit(0, 1.9, 80), Hit(2, 1.9, 76)], [0, 0])
NO_BASS: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NO_BASS, NO_BASS, NO_BASS, NO_BASS, *LONG * 4],
    "theme": PULSE,
    "theme higher": PULSE[::-1],
    "song": LONG,
    "solo": SPRINGING,
    "line": [PULSE[0]],
    "line faster": PULSE,
    "again": [HALVES, HALVES, *SPRINGING * 3],
    "song again": LONG,
    "song higher": SPRINGING,
    "last": PULSE,
    "last higher": PULSE[::-1],
    "end": [SPRINGING[0], SPRINGING[1], *LONG * 2, *[NO_BASS] * 4],
}
LOWEST_BASS = 31

# Drums in sixteenths, see score.steps()
RUNNING = {
    "kick": ["x.....x...o.....", "x.....x..g..o..."],
    "rim": ["....o.......o...", "....o.......o..g"],
    "hat": ["..o...o...o...o.", "..o...o.g.o...og"],
}
FULLER = {
    "kick": ["x.....x...x.....", "x..g..x...o.x..."],
    "rim": ["....x.......x..g", "....x..g....x.g."],
    "hat": ["g.o.g.o.g.o.g.o.", "g.o.g.o.gg..g.oo"],
}
LIGHT = {
    "kick": ["x.......o.......", "x.......o.....g."],
    "rim": ["............o..."],
    "hat": ["..g...g...g...g."],
}
DRUMS: Patterns = {
    "theme": RUNNING,
    "theme higher": RUNNING | {"relay": ["", "...g..g........."]},
    "song": LIGHT,
    "solo": {
        "kick": ["x.....x.........", "x.........x....."],
        "rim": ["....g.......o...", "....o.......g.g."],
        "hat": ["..o...o...o...o."],
    },
    "line": {
        "kick": ["x.......o.......", "x.......o..g...."],
        "hat": ["..g...g...g...g."],
        "relay": ["", "...g..g...g....."],
    },
    "line faster": RUNNING | {"relay": ["...g..g...g.....", "...g..g....g..g."]},
    "again": LIGHT | {"rim": ["....g.......o..."]},
    "song again": LIGHT | {"rim": ["........o.......", "........o.....g."]},
    "song higher": RUNNING,
    "last": FULLER,
    "last higher": FULLER
    | {"relay": ["...g..g...g.....", "...g..g......g.."], "steam": ["", "........o"]},
    "end": LIGHT,
}
OFF = ""  # a drum that rests in a bar
FILLS: Fills = {
    ("opening", 6): {"hat": "..g...g...g...g."},
    ("opening", 7): {"hat": "..g...g.g.o.g.oo", "kick": "............o.g."},
    ("theme", 7): {"rim": "....o.....g.o.go"},
    ("theme higher", 7): {"kick": "x.....x.........", "rim": "....o..g..o.g..."},
    ("song", 7): {"rim": "........g.g.o.oo"},
    ("solo", 3): {"rim": "....o..g.go.o..."},
    ("solo", 7): {"kick": "x...............", "rim": OFF, "hat": "..o...g."},
    ("line", 0): {"kick": "x..............."},
    ("line", 6): {"rim": "............g..."},
    ("line", 7): {"rim": "........g.g.o.oo", "hat": "..o...o.g.o.g.oo"},
    ("line faster", 0): {"thud": "o"},
    ("line faster", 7): {"kick": "x.....x.........", "rim": "....o...", "relay": OFF},
    ("again", 0): {"kick": "x...............", "rim": OFF},
    ("song again", 7): {"rim": "........o...g.oo"},
    ("song higher", 7): {"kick": "x.....x...o.o.o.", "rim": "....o..g..o.x.oo"},
    ("last", 0): {"thud": "o"},
    ("last", 3): {"rim": "....x..g..o.x..g"},
    ("last", 7): {"rim": "....x..g.go.xoxo"},
    ("last higher", 0): {"thud": "o"},
    ("last higher", 7): {"kick": "x.....x...o.....", "relay": OFF, "steam": OFF},
    ("end", 3): {"kick": "x...............", "rim": OFF, "hat": "..g...g."},
    ("end", 4): {"kick": OFF, "rim": OFF, "hat": OFF},
    ("end", 5): {"kick": OFF, "rim": OFF, "hat": OFF},
    ("end", 6): {"kick": OFF, "rim": OFF, "hat": OFF},
    ("end", 7): {"kick": OFF, "rim": OFF, "hat": OFF},
}

SUNG = Touch(legato=0.95, accent=3, jitter=0.006)


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, swing=SWING, seed=1990)
    for part, section, text, velocity in SINGING:
        score.line(part, score.sections[section], text, velocity, SUNG)
    for section, text in BROKEN_CHORDS.items():
        score.line("keys", score.sections[section], text, 60, Touch(legato=2.5))
    for part, section, bar, text in ANSWERS:
        score.line(part, score.sections[section] + bar, text, 56, SUNG)
    for section, bar, names, masts in CALLS:
        for mast in masts:
            run(score, score.sections[section] + bar, names, mast)
    accompany(score)
    drums(score, DRUMS, FILLS)
    return score


def run(score: Score, bar: int, names: str, mast: Mast) -> None:
    """The call as it arrives at one mast."""
    text = " ".join(
        f"{name} {length}"
        for name, length in zip(names.split(), CALL_RHYTHM, strict=True)
    )
    whole = octaves(f"{text} r {BEATS - sum(CALL_RHYTHM)}", mast.octave)
    later = SUNG._replace(late=mast.later)
    score.line(mast.part, bar, whole, mast.velocity, later)


def accompany(score: Score) -> None:
    """Piano, pad, gears and bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in KEYS:
            band.chords("keys", bar, KEYS[section][number % len(KEYS[section])])
        if section not in WITHOUT_PAD and bar >= LATE_PAD:
            band.chords("pad", bar, HELD if len(score.chords(bar)) == 1 else HELD_TWICE)
        for part, bottom, patterns in GEARS.get(section, []):
            if number < len(patterns) or section != "end":
                band.gears(part, bar, patterns[number % len(patterns)], bottom)
        if section in BASSES:
            rhythm, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, rhythm, above, LOWEST_BASS)


# bar, counted from 0: how far the filters of pad and pluck are open
OPENING = (
    (0, 0.7),
    (8, 1),
    (24, 1.1),
    (40, 0.8),
    (48, 0.6),
    (64, 1.4),
    (72, 1),
    (88, 1.4),
    (104, 1.4),
    (110, 0.7),
)
MIX = Mix(
    tracks=KIT
    | {
        "bass": Track(BASS, -23.5, duck=0.2, low=35, width=0.2),
        "lead": Track(
            LEAD,
            -19,
            room=0.24,
            low=180,
            pan=-0.08,
            echo=echo(TEMPO, 0.25, 0.14),
            chorus=0.002,
        ),
        "glass": Track(
            GLASS, -22, room=0.4, low=250, pan=0.15, echo=echo(TEMPO, 0.35, 0.25)
        ),
        "far": Track(
            VOICE._replace(cutoff=1100, attack=0.03),
            -25,
            room=0.55,
            low=200,
            pan=-0.35,
        ),
        "voice": Track(VOICE, -28, room=0.3, low=120),
        "piano": Track(
            sampled("piano", FM_PIANO),
            -20,
            room=0.26,
            low=180,
            pan=0.05,
            echo=echo(TEMPO, 0.3, 0.16),
        ),
        "solo": Track(
            sampled("solo", MARIMBA),
            -19.5,
            room=0.24,
            low=150,
            echo=echo(TEMPO, 0.3, 0.18),
        ),
        "mallet": Track(sampled("mallet", MARIMBA), -26, room=0.35, low=150, pan=0.25),
        "marimba": Track(
            sampled("marimba", MARIMBA), -28.5, room=0.18, low=150, pan=-0.28
        ),
        "pluck": Track(
            PLUCK,
            -28,
            room=0.2,
            duck=0.15,
            low=250,
            pan=0.28,
            opening=OPENING,
            echo=echo(TEMPO, 0.3, 0.16),
        ),
        "keys": Track(
            sampled("keys", FM_PIANO), -25.5, room=0.22, low=150, chorus=0.003
        ),
        "pad": Track(
            PAD, -28, room=0.35, duck=0.2, low=170, width=1.4, opening=OPENING
        ),
    },
    gains=(
        (0, 1),
        (8, 0),
        (64, 0),
        (64, -0.8),
        (72, -0.8),
        (72, 0.5),
        (80, 0),
        (112, 0),
    ),
    room=2.2,
)

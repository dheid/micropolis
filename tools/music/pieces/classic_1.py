"""The first piece of the classic mode "Floor Plan": D major and F major, 100 BPM.

Smooth jazz and fusion, 108 bars. A plan is drawn room by room: a short theme of the
alto saxophone, which the electric piano answers and then carries on by itself.
Bars from 1:

- 1-8 opening: the electric piano over held chords, from bar 5 bass and a light hat
- 9-16 the theme on the saxophone, the electric piano in its rests
- 17-24 a second strain on the electric piano, side stick and conga
- 25-32 the theme with a new second half and the electric piano as second voice
- 33-40 F major: the electric piano leads, the saxophone answers
- 41-48 half time: four low bars of the saxophone, four of the electric piano
- 49-56 solo of the saxophone in short phrases, a chord lasts two bars
- 57-64 solo of the electric piano
- 65-72 no drums: a slow figure of the FM piano, few notes over it
- 73-80 the theme on the electric piano over other chords, now the saxophone answers
- 81-88 the last theme with both, over a busier bass
- 89-96 the second strain, shared bar by bar and then together
- 97-108 end: short calls, the players leave, the opening comes back

The leitmotif, in D major D E F# A, hidden: one note in each bar of the inner voice in
bars 9-12 (disguise 2), the first notes of a longer line of the solo in bar 57 (4) and
backwards, A F# E D, one in each bar of the inner voice in bars 97-100 (6).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from bending import Saxophone, slide_bass
from fm import Envelope, FmVoice, Operator
from palette import PAD, echo, sampled
from score import BEATS, Instrument, Score, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Floor Plan"
SOFT_PAD = PAD._replace(cutoff=1100)
TEMPO = 100
SLOWEST = 75  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.025
ELECTRIC_PIANO, FM_PIANO, FRETLESS_BASS, ALTO = 4, 5, 35, 65
STANDARD_KIT, ROOM_KIT = 0, 8
KEYS = {
    "kick": 36,
    "rim": 37,
    "snare": 38,
    "hat": 42,
    "open": 46,
    "conga": 63,
    "cabasa": 69,
}

FORM = [
    ("opening", "Em7|A9sus|Em7|A9sus|Gmaj7|F#m7|Em7|A9sus"),
    ("theme", "Dadd6|Cmaj9|Bm9|Bbmaj9|Gmaj9|F#m7 Bm9|Em7|A9sus"),
    ("strain", "Gmaj9|F#m7|Em9|C9|D/F#|Fmaj9|Em7|A9sus"),
    ("theme again", "Dadd6|Cmaj9|Bm9|Bbmaj9|Gmaj9|F#m7 B7b9|Em7|Gm6 A9sus"),
    ("change", "Bbmaj9|C9sus|Am7|Dm9|Gm9|C9sus|Fmaj9|A9sus"),
    ("half time", "Bbmaj9|C9sus|Am7|Dm7|Gm9|Bbm6|F/C Dm7|Em7 A9sus"),
    ("solo", "Dadd6|Dadd6|Cmaj9|Cmaj9|Bm9|Bbmaj9|Em7|A9sus"),
    ("piano solo", "Gmaj9|F#m7|Em9|A9sus|Dadd6|Cmaj9|Bbmaj9|A9sus"),
    ("quiet", "Gmaj9|Gmaj9|Em9|Em9|Cmaj9|Cmaj9|Gm6|A9sus"),
    ("other hands", "Gmaj9|Em9|Bm9|Dm9|Em9|F#m7 Bm9|Gmaj9|A9sus"),
    ("last", "Dadd6|Cmaj9|Bm9|Bbmaj9|Gmaj9|F#m7 B7b9|Em7|A9sus"),
    ("shared", "Gmaj9|F#m7|Em9|C9|D/F#|Fmaj9|Em7|A9sus"),
    ("end", "Gmaj9|F#m7|Em7|A9sus|Gmaj9|F#m7|Em7|A9sus|G|Em7|A9sus|Dsus"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 1 B4 .5 D5 .5 E5 1.5 r .5|r .5 D5 .5 B4 .5 A4 1.5 r 1
r 1 B4 .5 D5 .5 G5 1 E5 .5 r .5|r .5 E5 .5 D5 .5 B4 1.5 r 1
r 1 D5 .5 F#5 .5 A5 1 F#5 .5 r .5|r .5 E5 .5 C#5 .5 A4 1.5 r 1
r 1 B4 .5 D5 .5 E5 .5 G5 .5 r 1|r 1 E5 .5 D5 .5 r 2"""
THEME = """\
r .5 F#4 .25 A4 .25 C#5 1.25 B4 .25 A4 1 r .5
r .5 E4 .25 G4 .25 B4 1 r 2
r .5 D4 .25 F#4 .25 A4 1.25 B4 .25 C#5 1 r .5
A4 .75 F4 .25 D4 1 r 2
r .5 B3 .25 D4 .25 F#4 .75 A4 .25 B4 1.5 r .5
C#5 .75 A4 .25 E4 .5 F#4 1.5 r 1
r .5 G4 .25 F#4 .25 E4 .5 G4 .5 B4 1.5 r .5
A4 .75 G4 .25 E4 .5 D4 1.5 r 1"""
RESPONSE = """\
r 4|r 2 D5 .25 E5 .25 G5 .5 E5 .5 r .5
r 4|r 2 C5 .25 D5 .25 F5 .5 A5 .5 r .5
r 4|r 3.25 D5 .25 E5 .25 F#5 .25
r 4|r 3 D5 .25 E5 .25 G5 .5"""
STRAIN = """\
D5 .75 B4 .25 r .5 A4 .5 B4 .5 D5 .5 F#5 1
E5 .75 C#5 .25 r .5 A4 .5 E5 1 r 1
r .5 G5 .25 F#5 .25 E5 .5 D5 .5 B4 1 G4 .5 r .5
D5 .5 E5 .25 G5 .25 r .5 E5 .5 Bb4 1 r 1
A5 .75 F#5 .25 r .5 E5 .5 F#5 .5 E5 .5 D5 1
C5 .75 E5 .25 G5 .5 E5 .5 C5 1 r 1
r .5 B4 .25 D5 .25 E5 .5 G5 .5 B5 .75 G5 .25 E5 .5 r .5
D5 .75 E5 .25 B4 .5 A4 1.5 r 1"""
THEME_AGAIN = """\
r .5 F#4 .25 A4 .25 C#5 1.25 B4 .25 A4 .5 F#4 .5 r .5
r .5 E4 .25 G4 .25 B4 .75 C5 .25 B4 .5 G4 .5 r 1
r .5 D4 .25 F#4 .25 A4 .75 B4 .25 C#5 .5 B4 .5 F#4 .5 r .5
A4 .5 F4 .5 D4 1 r 2
r .5 B3 .25 D4 .25 F#4 .75 A4 .25 B4 .5 C#5 .5 B4 .5 r .5
C#5 .75 A4 .25 E4 .5 F#4 .5 A4 .5 F#4 .5 r 1
r .5 G4 .25 F#4 .25 E4 .5 G4 .5 B4 1 A4 .5 r .5
Bb4 .75 G4 .25 E4 .5 D4 1.5 r 1"""
SECOND_VOICE = """\
r 1 F#4 1.25 D4 .25 F#4 1 r .5
r 1 G4 .75 A4 .25 G4 .5 E4 .5 r 1
r 1 F#4 .75 F#4 .25 A4 .5 F#4 .5 F#4 .5 r .5
r 2 D5 .25 F5 .25 A5 .5 F5 .5 r .5
r 1 D4 .75 E4 .25 F#4 .5 A4 .5 F#4 .5 r .5
A4 .75 F#4 .25 C#4 1 F#4 .5 D#4 .5 r 1
r 1.5 E4 .5 G4 1 F#4 .5 r .5
G4 .75 E4 .25 Bb3 .5 r .5 B3 1 r 1"""
CHANGE = """\
D5 .5 F5 .25 A5 .25 r .5 G5 .5 F5 .5 D5 .5 C5 1
r 1 D5 .5 F5 .25 G5 .25 r 2
C5 .5 E5 .25 G5 .25 r .5 E5 .5 D5 .5 C5 .5 A4 1
r 1 C5 .5 E5 .25 F5 .25 r 2
D5 .5 F5 .25 A5 .25 r .5 A5 .5 G5 .5 F5 .5 D5 1
r 1 Bb4 .5 D5 .25 F5 .25 G5 1 r 1
A5 .75 G5 .25 E5 .5 C5 .5 D5 .5 C5 .5 A4 1
r 4"""
CHANGE_ANSWERS = """\
r 4|r 2.5 G4 .25 A4 .25 Bb4 .75 r .25
r 4|r 2.5 F4 .25 A4 .25 C5 .75 r .25
r 4|r 4
r 4|r .5 A3 .25 B3 .25 D4 .5 E4 .5 G4 .5 A4 .5 B4 .75 r .25"""
HALF_TIME = """\
C5 1.5 A4 .5 F4 .5 G4 1 r .5|r 1 F4 .5 G4 .5 Bb4 1 G4 .5 r .5
C5 1 B4 .5 G4 .5 E4 1 r 1|r .5 D4 .25 E4 .25 F4 .5 A4 .5 C5 1 r 1"""
HALF_TIME_PIANO = """\
D5 .75 F5 .25 A5 .5 G5 .5 F5 .5 D5 .5 r 1
F5 .75 G5 .25 r .5 F5 .5 Db5 1 r 1
C5 .5 E5 .5 G5 .5 E5 .5 F5 .5 D5 .5 A4 .5 r .5
B4 .5 D5 .5 E5 .5 G5 .5 A5 .75 G5 .25 E5 .5 r .5"""
SOLO = """\
r .5 F#4 .5 A4 .25 B4 .25 A4 .5 F#4 .5 E4 .5 r 1
r 1 D4 .25 E4 .25 F#4 .5 r 2
B4 .5 G4 .25 E4 .25 G4 .5 B4 .5 r 2
r .5 D4 .25 E4 .25 G4 .5 B4 .5 C5 .5 B4 .5 r 1
C#5 .75 B4 .25 F#4 .5 A4 .5 F#4 1 r 1
r 1 C5 .5 A4 .5 F4 .5 D4 .5 r 1
E4 .25 F#4 .25 G4 .5 B4 .75 A4 .25 G4 .5 E4 .5 r 1
r .5 A3 .5 D4 .5 E4 .5 B4 1 r 1"""
PIANO_SOLO = """\
D5 .25 E5 .25 F#5 .25 A5 .25 B5 .5 A5 .25 F#5 .25 D5 .5 B4 .5 r 1
r .5 C#5 .25 E5 .25 A5 .5 F#5 .25 E5 .25 C#5 .5 A4 .5 r 1
G5 .5 r .25 F#5 .25 E5 .5 B4 .5 D5 .5 E5 .25 D5 .25 B4 .5 r .5
r 1 B4 .25 D5 .25 E5 .5 G5 .75 E5 .25 r 1
F#5 .5 A5 .25 B5 .25 r .5 A5 .25 F#5 .25 E5 .5 D5 .5 r 1
r .5 E5 .5 G5 .5 B5 .75 G5 .25 E5 .5 D5 .5 r .5
C5 .25 D5 .25 F5 .5 A5 .75 F5 .25 D5 .5 C5 .5 r 1
B4 .5 D5 .5 E5 .5 G5 .5 E5 1.5 r .5"""
QUIET = """\
r 1 D5 1 B4 .5 A4 .5 B4 1|r 2 F#5 1 D5 1
r 1 B4 .5 D5 .5 G5 1.5 F#5 .5|D5 2 r 2
r 4|r 4
r 1 D5 .5 E5 .5 Bb4 1.5 r .5|r 1 E5 .5 D5 .5 B4 .5 A4 1 r .5"""
QUIET_CALL = "r 1 G4 .5 B4 .5 E4 1.5 r .5|r .5 D4 .5 E4 .5 G4 .5 B4 1 r 1"
OTHER_ANSWERS = """\
r 4|r 2.25 G4 .25 A4 .5 B4 .5 r .5
r 4|r 2.25 F4 .25 A4 .5 C5 .5 r .5"""
LAST = """\
r .5 F#4 .25 A4 .25 C#5 1 B4 .25 C#5 .25 A4 .5 F#4 .5 r .5
r .5 E4 .25 G4 .25 B4 1 r 2
r .5 D4 .25 F#4 .25 A4 .5 B4 .5 C#5 1 B4 .5 r .5
C5 .75 A4 .25 F4 .5 D4 1 r 1.5
r .5 B3 .25 D4 .25 F#4 .5 A4 .25 B4 .25 C#5 .5 B4 1 r .5
C#5 .75 A4 .25 E4 .5 F#4 1.5 r 1
r .5 G4 .25 F#4 .25 E4 .5 G4 .5 B4 1.5 r .5
A4 .5 G4 .25 F#4 .25 E4 .5 D4 1 r 1.5"""
LAST_VOICE = """\
r 1 F#4 1 D4 .25 E4 .25 F#4 .5 D4 .5 r .5
r 1 G4 1 D5 .25 E5 .25 G5 .5 E5 .5 r .5
r 1 F#4 .5 F#4 .5 A4 1 F#4 .5 r .5
r 2.5 C5 .25 D5 .25 F5 .5 A5 .5
r 1 D4 .5 F#4 .5 A4 .5 F#4 1 r .5
A4 .75 F#4 .25 C#4 .5 r .5 D#4 1 r 1
r 1.5 E4 .5 G4 1 r 1
r 3 D5 .25 E5 .25 G5 .5"""
SHARED_PIANO = """\
D5 .75 B4 .25 r .5 A4 .5 B4 .5 D5 .5 F#5 1|r 4
r .5 G5 .25 F#5 .25 E5 .5 D5 .5 B4 1 r 1|r 4
A5 .75 F#5 .25 r .5 E5 .5 F#5 .5 E5 .5 D5 1
C5 .75 E5 .25 G5 .5 E5 .5 C5 1 r 1
r .5 B4 .25 D5 .25 E5 .5 G5 .5 B5 .75 G5 .25 E5 .5 r .5
r 3 D5 .25 E5 .25 G5 .5"""
SHARED = """\
r 4|E4 .75 C#4 .25 r .5 A3 .5 C#4 .5 E4 1 r .5
r 4|D4 .5 E4 .25 G4 .25 r .5 Bb4 1 G4 .5 r 1
A4 .75 F#4 .25 r .5 E4 .5 F#4 .5 E4 .5 D4 1
C4 .75 E4 .25 G4 .5 E4 .5 C4 1 r 1
r 4|A4 .75 G4 .25 E4 .5 D4 1.5 r 1"""
END_PIANO = """\
D5 .75 B4 .25 r .5 A4 .5 D5 1 r 1|r 4
r .5 G5 .25 F#5 .25 E5 .5 D5 .5 B4 1 r 1|r 4
r 1 B4 .5 D5 .5 F#5 1 r 1|r .5 E5 .5 C#5 .5 A4 1 r 1.5
r 4|r 1 E5 .5 D5 .5 B4 .5 A4 1 r .5
r 1 B4 .5 D5 .5 E5 1.5 r .5|r .5 D5 .5 B4 .5 G4 1.5 r 1
r 1 B4 .5 D5 .5 A4 1.5 r .5|r 4"""
END = """\
r 4|r .5 E4 .5 F#4 .5 A4 .5 C#5 1 r 1
r 4|A4 .75 G4 .25 E4 .5 D4 1.5 r 1
r 4|r 4|r .5 E4 .25 G4 .25 B4 1.5 r 1.5"""
# The long notes that the chords make way for
LEADS = {
    "theme": THEME,
    "strain": STRAIN,
    "theme again": THEME_AGAIN,
    "change": CHANGE,
    "half time": f"{HALF_TIME}|{HALF_TIME_PIANO}",
    "solo": SOLO,
    "piano solo": PIANO_SOLO,
    "quiet": QUIET,
    "other hands": THEME,
    "last": LAST,
    "shared": SHARED_PIANO,
    "end": END_PIANO,
}

# The saxophone: section, bar of the section, melody, velocity, phrases that fall
SUNG: list[tuple[str, int, str, float, tuple[int, ...]]] = [
    ("theme", 0, THEME, 56, ()),
    ("theme again", 0, THEME_AGAIN, 56, ()),
    ("change", 0, CHANGE_ANSWERS, 55, ()),
    ("half time", 0, HALF_TIME, 53, ()),
    ("solo", 0, SOLO, 57, (2,)),
    ("quiet", 4, QUIET_CALL, 50, ()),
    ("other hands", 0, OTHER_ANSWERS, 54, ()),
    ("last", 0, LAST, 58, ()),
    ("shared", 0, SHARED, 57, ()),
    ("end", 0, END, 51, ()),
]
# The electric piano: section, bar of the section, melody, velocity
STRUCK = [
    ("opening", 0, OPENING, 58),
    ("theme", 0, RESPONSE, 60),
    ("strain", 0, STRAIN, 64),
    ("theme again", 0, SECOND_VOICE, 55),
    ("change", 0, CHANGE, 64),
    ("half time", 1, "r 3.25 D5 .25 F5 .5", 56),
    ("half time", 3, "r 3 A4 .25 C5 .25 D5 .5", 56),
    ("half time", 4, HALF_TIME_PIANO, 63),
    ("piano solo", 0, PIANO_SOLO, 65),
    ("quiet", 0, QUIET, 57),
    ("other hands", 0, THEME, 66),
    ("last", 0, LAST_VOICE, 58),
    ("shared", 0, SHARED_PIANO, 65),
    ("end", 0, END_PIANO, 57),
]
# Sections in which it leads. The soundfont plays it without overtones, so a soft FM
# voice adds the tines that a small speaker needs.
RINGING = {"strain", "change", "half time", "piano solo", "other hands", "shared"}
SHADOW = Touch(legato=1, late=0.02)  # struck with the saxophone, whose tone it carries

# The FM piano strikes the chords, by section, for bars that come in turn
Rhythm = list[Hit]
FLOATING: list[Rhythm] = [
    [Hit(0, 0.7, 62), Hit(1.75, 1.5, 66)],
    [Hit(0, 1.2, 62), Hit(1.75, 0.2, 54), Hit(2.75, 0.9, 64)],
    [Hit(0, 0.7, 62), Hit(1.75, 0.5, 64), Hit(2.5, 0.2, 54), Hit(3.25, 0.6, 62)],
    [Hit(0.75, 1, 64), Hit(2.5, 1.2, 62)],
]
SHORT: list[Rhythm] = [
    [Hit(0, 0.3, 60), Hit(0.75, 0.2, 54), Hit(2.5, 0.25, 62), Hit(3.25, 0.5, 58)],
    [Hit(0, 0.3, 60), Hit(1.75, 0.25, 60), Hit(2.25, 0.2, 52), Hit(3.5, 0.4, 62)],
]
OFF: list[Rhythm] = [
    [Hit(0.5, 0.25, 60), Hit(1.75, 0.9, 63)],
    [Hit(0.5, 0.25, 58), Hit(2.25, 0.25, 60), Hit(2.75, 0.9, 62)],
]
FEW: list[Rhythm] = [[Hit(1.75, 1.6, 60)], [Hit(0.75, 0.3, 58), Hit(2.5, 0.9, 60)]]
HELD: list[Rhythm] = [[Hit(0, 1.9, 56), Hit(2, 1.8, 54)]]
CHORDS: dict[str, list[Rhythm]] = {
    "opening": [[Hit(0, 3.9, 54)]] * 4 + FLOATING,
    "theme": FLOATING,
    "strain": OFF,
    "theme again": FLOATING[::-1],
    "change": SHORT,
    "half time": HELD,
    "solo": FEW,
    "piano solo": [*OFF, *SHORT],
    "other hands": SHORT[::-1],
    "last": FLOATING,
    "shared": [*OFF, FLOATING[2], FLOATING[1]],
    "end": [*FLOATING, *FEW, *FEW, [Hit(0, 3.8, 52)], [Hit(0, 3.8, 50)]] + [[]] * 2,
}
FIGURE = ["0---1---2---1---", "0---2---3---2---"]  # see Band.gears()
# from this bar of a section on the pad holds the chords
HELD_FROM = {
    "opening": 0,
    "theme": 4,
    "theme again": 4,
    "change": 0,
    "half time": 0,
    "piano solo": 4,
    "quiet": 0,
    "last": 0,
    "shared": 4,
    "end": 4,
}
KEYS_LOWEST, PAD_LOWEST, FIGURE_LOWEST = 52, 55, 57
# The leitmotif in the inner voice: section, the note of each bar
HIDDEN = {"theme": ("D4", "E4", "F#4", "A4"), "end": ("A4", "F#4", "E4", "D4")}

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
ROLL: list[Figure] = [
    (
        [
            Hit(0, 0.7, 84),
            Hit(0.75, 0.2, 60),
            Hit(1.5, 0.45, 74),
            Hit(2.5, 0.7, 80),
            Hit(3.5, 0.45, 70),
        ],
        [0, 0, 7, 0, LEADING],
    ),
    (
        [
            Hit(0, 1.2, 84),
            Hit(1.75, 0.2, 62),
            Hit(2, 0.7, 76),
            Hit(2.75, 0.2, 60),
            Hit(3.25, 0.7, 72),
        ],
        [0, 12, 10, 7, LEADING],
    ),
]
LINE: Figure = (
    [
        Hit(0, 0.4, 82),
        Hit(0.75, 0.6, 72),
        Hit(1.75, 0.2, 60),
        Hit(2, 0.4, 78),
        Hit(2.75, 0.5, 70),
        Hit(3.5, 0.45, 72),
    ],
    [0, 7, 0, 12, 7, LEADING],
)
TWO_CHORDS: Figure = (
    [
        Hit(0, 0.7, 84),
        Hit(0.75, 0.2, 62),
        Hit(1.5, 0.45, 72),
        Hit(2, 0.7, 80),
        Hit(2.75, 0.2, 62),
        Hit(3.5, 0.45, 72),
    ],
    [0, 0, 7, 0, 0, LEADING],
)
BUSY: list[Figure] = [
    (
        [
            Hit(0, 0.45, 86),
            Hit(0.75, 0.2, 64),
            Hit(1.25, 0.2, 60),
            Hit(1.5, 0.45, 76),
            Hit(2, 0.45, 82),
            Hit(2.75, 0.2, 64),
            Hit(3.25, 0.2, 62),
            Hit(3.5, 0.45, 74),
        ],
        [0, 12, 10, 7, 0, 7, 12, LEADING],
    ),
    (
        [
            Hit(0, 0.7, 86),
            Hit(1, 0.2, 64),
            Hit(1.5, 0.45, 76),
            Hit(2.25, 0.2, 62),
            Hit(2.5, 0.45, 80),
            Hit(3, 0.2, 64),
            Hit(3.5, 0.45, 74),
        ],
        [0, 7, 12, 10, 7, 0, LEADING],
    ),
]
WIDE: list[Figure] = [
    ([Hit(0, 1.4, 82), Hit(1.5, 0.45, 66), Hit(2, 1.7, 76)], [0, 7, 12]),
    ([Hit(0, 1.9, 82), Hit(2.5, 0.9, 72), Hit(3.5, 0.45, 70)], [0, 7, LEADING]),
]
SPARSE: list[Figure] = [
    ([Hit(0, 0.4, 82), Hit(0.75, 0.9, 72), Hit(2.5, 0.45, 74)], [0, 0, 7]),
    ([Hit(0, 0.4, 82), Hit(1.75, 0.2, 62), Hit(2, 0.9, 74)], [0, 7, 12]),
]
LONG: Figure = ([Hit(0, 3.6, 70)], [0])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [WIDE[1], WIDE[1], ROLL[1], ROLL[0]],
    "theme": [*ROLL, *ROLL, ROLL[0], TWO_CHORDS, *ROLL],
    "strain": [LINE, ROLL[1]],
    "theme again": [*ROLL[::-1], *ROLL[::-1], LINE, TWO_CHORDS, ROLL[1], TWO_CHORDS],
    "change": [LINE, ROLL[0]],
    "half time": [*WIDE, *WIDE, *WIDE, TWO_CHORDS, TWO_CHORDS],
    "solo": SPARSE,
    "piano solo": [ROLL[0], LINE, ROLL[1], LINE],
    "quiet": [LONG],
    "other hands": [*SPARSE, *SPARSE, ROLL[0], TWO_CHORDS, *ROLL],
    "last": [*BUSY, *BUSY, BUSY[0], TWO_CHORDS, *BUSY],
    "shared": BUSY[::-1],
    "end": [*ROLL, *ROLL, *SPARSE, WIDE[1], LONG] + [NONE] * 4,
}
LOWEST_BASS = 31
LAST_BAR = 107
SLIDES = 3  # every third note of the bass slides, if it is long

# Drums in sixteenths, see score.steps()
POCKET = {
    "kick": ["x.....g...x.....", "x......g..x..g.."],
    "snare": ["....x..g.g..x...", "....x..g....x..g"],
    "hat": ["o.g.o.gog.o.o.g.", "o.gog.g.o.g.o.g."],
    "cabasa": ["..g...g...g...g."],
}
STICK = {
    "kick": ["x..g......x.....", "x.........x..g.."],
    "rim": ["....o.......o..g", "....o..g....o..."],
    "hat": ["o.g.o.g.o.g.o.g."],
    "conga": ["......o...g...o.", "...g..o.......oo"],
}
SILENT = [""] * 6  # bars
LEAVING = {
    "kick": [*STICK["kick"], *STICK["kick"], "x.........g.....", "x.......", *SILENT],
    "rim": [*STICK["rim"], *STICK["rim"], *["....o.......o..."] * 2, *SILENT],
    "hat": [*["o.g.o.g.o.g.o.g."] * 4, *["o...g...o...g..."] * 2, *SILENT],
    "conga": [*STICK["conga"], *STICK["conga"], *["......g.......g."] * 2, *SILENT],
    "cabasa": [*[""] * 4, *["..g...g...g...g."] * 2, *SILENT],
}
DRUMS: Patterns = {
    "opening": {},
    "theme": POCKET,
    "strain": STICK,
    "theme again": POCKET | {"kick": ["x..g..g...x..g..", "x.........x..g.."]},
    "change": STICK | {"hat": ["oggooggoogoogggo", "ogogoggoogogoggo"]},
    "half time": {
        "kick": ["x.....g.......g.", "x.........g....."],
        "snare": ["........x......."],
        "hat": ["o...g...o...g..."],
        "conga": ["......g...o...g.", "..g...o.......oo"],
        "cabasa": ["g.g.g.g.g.g.g.g."],
    },
    "solo": POCKET
    | {"hat": ["o.g.o.g.o.g.o.g."], "cabasa": [""], "kick": ["x.........x..g.."]},
    "piano solo": POCKET | {"conga": ["......g.......o.", "..............oo"]},
    "other hands": STICK | {"cabasa": ["..g...g...g...g."]},
    "last": POCKET
    | {"conga": ["......o...g...o.", "...g..o.......oo"]}
    | {"kick": ["x.....g...x..g..", "x..g...g..x....."]},
    "end": LEAVING,
    "shared": POCKET | {"open": ["......o.........", ""]},
}
FILLS: Fills = {
    ("opening", 4): {"hat": "o...o...o...o...", "cabasa": "..g...g...g...g."},
    ("opening", 5): {"hat": "o...o...o...o.g.", "cabasa": "..g...g...g...g."},
    ("opening", 6): {
        "hat": "o.g.o.g.o.g.o.g.",
        "cabasa": "..g...g...g...g.",
        "conga": "......o...g...o.",
    },
    ("opening", 7): {
        "hat": "o.g.o.g.o.g.g.o.",
        "conga": "...g..o.........",
        "snare": ".............g.o",
    },
    ("theme", 3): {"open": "..............o.", "hat": "o.gog.g.o.g.o..."},
    ("theme", 7): {"snare": "....x..g..g.o.oo", "open": "......o........."},
    ("strain", 7): {"rim": "....o..g..o.o..o", "conga": "...g..o...o.g.oo"},
    ("theme again", 3): {"open": "..............o.", "hat": "o.gog.g.o.g.o..."},
    ("theme again", 7): {"snare": "....x..g....x.oo", "kick": "x.....g...x....."},
    ("change", 7): {
        "rim": "....o...........",
        "snare": "........g.g.oooo",
        "kick": "x.....o...x.....",
    },
    ("half time", 7): {"snare": "........x..g.o.o"},
    ("solo", 3): {"snare": "....x..g....x.go"},
    ("solo", 7): {"snare": "....x..g..g.o.oo", "open": "......o........."},
    ("piano solo", 7): {
        "kick": "x.....g.........",
        "snare": "....x...........",
        "hat": "",
    },
    ("other hands", 7): {
        "rim": "....o...........",
        "snare": "........g.g.oooo",
        "conga": "",
    },
    ("last", 3): {"open": "..............o.", "hat": "o.gog.g.o.g.o..."},
    ("last", 7): {"snare": "....x..g..g.o.oo", "open": "......o........."},
    ("shared", 5): {"snare": "....x..g....x.go"},
    ("shared", 7): {"snare": "....x..g..g.x...", "open": ""},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1994)
    saxophone = Saxophone(score, "sax")
    for section, bar, text, velocity, falls in SUNG:
        start = score.sections[section] + bar
        saxophone.play(start, text, velocity, falls)
        score.line("shadow", start, text, velocity - 6, SHADOW)
    for section, bar, text, strength in STRUCK:
        score.line("electric piano", score.sections[section] + bar, text, strength)
        if section in RINGING:
            score.line("tines", score.sections[section] + bar, text, strength)
    for section, names in HIDDEN.items():
        for number, name in enumerate(names):
            beat = (score.sections[section] + number) * BEATS
            score.note("inner", Stroke(beat, 3.9, pitch(name), 80), 0)
    accompany(score)
    finish(score)
    slide_bass(score, "bass", SLIDES)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The chords of the FM piano and the pad, the figure and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in CHORDS:
            rhythm = CHORDS[section][number % len(CHORDS[section])]
            band.chords("keys", bar, rhythm, KEYS_LOWEST)
        if number >= HELD_FROM.get(section, len(score.bars)) and bar < LAST_BAR:
            held = [Hit(at, length, 60) for _, _, at, length in score.chords(bar)]
            band.chords("pad", bar, held, PAD_LOWEST)
        if section == "quiet":
            pattern = FIGURE[number % len(FIGURE)]
            band.gears("figure", bar, pattern, FIGURE_LOWEST, held=1.4)
        if section in BASSES:
            line, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, line, above, LOWEST_BASS)


def finish(score: Score) -> None:
    """The last chord, D without its third, and the bass on the way to it."""
    end = LAST_BAR * BEATS
    for finger, name in enumerate(("D4", "A3", "B3", "E4")):
        score.note("keys", Stroke(end + finger * 0.04, 3.8, pitch(name), 52), 0)
        score.note("pad", Stroke(end, 3.8, pitch(name), 56), 0)
    last = "G2 3.5 r .5|E3 3.5 r .5|A2 3.5 r .5|D3 3.6 r .4"
    score.line("bass", LAST_BAR - 3, last, 66)


def drum(part: str, kit: int = STANDARD_KIT) -> Instrument:
    """A drum of a kit of the soundfont."""
    return Instrument(part, kit, 110, 64, drums=True)


TINES = FmVoice(
    Operator(1, 1, Envelope(0.003, 0.5, 0.2, 0.12)),
    Operator(3, 1.4, Envelope(0.002, 0.3, 0.3, 0.12)),
)
MIX = Mix(
    tracks={
        "sax": Track(
            sampled("sax", ALTO),
            -18.5,
            room=0.3,
            low=120,
            high=3800,
            pan=0.05,
            width=0.5,
            echo=echo(TEMPO, 0.25, 0.12),
        ),
        "shadow": Track(
            sampled("shadow", ELECTRIC_PIANO),
            -28,
            room=0.2,
            low=150,
            pan=0.05,
            width=0.5,
        ),
        "electric piano": Track(
            sampled("electric piano", ELECTRIC_PIANO),
            -20.5,
            room=0.22,
            low=150,
            pan=-0.12,
            chorus=0.003,
            echo=echo(TEMPO, 0.3, 0.18),
        ),
        "tines": Track(TINES, -24.5, room=0.22, low=300, high=5000, pan=-0.12),
        "keys": Track(
            sampled("keys", FM_PIANO),
            -24.5,
            room=0.18,
            low=140,
            high=5000,
            pan=-0.18,
            chorus=0.003,
        ),
        "figure": Track(
            sampled("figure", FM_PIANO),
            -23,
            room=0.3,
            low=140,
            high=5000,
            pan=0.15,
            chorus=0.003,
        ),
        "inner": Track(SOFT_PAD, -26, room=0.35, low=150, width=0.8),
        "pad": Track(SOFT_PAD, -29, room=0.35, low=180, width=1.3),
        "bass": Track(sampled("bass", FRETLESS_BASS), -21.5, low=45, width=0.2),
        "kick": Track(drum("kick", ROOM_KIT), -24.5, low=45, high=6000),
        "snare": Track(drum("snare"), -27.5, room=0.1, low=150, high=7000, pan=-0.04),
        "rim": Track(drum("rim"), -30, room=0.15, low=250, high=6000, pan=-0.1),
        "hat": Track(drum("hat"), -37, low=2500, high=9000, pan=0.2),
        "open": Track(drum("open"), -40, low=2500, high=8500, pan=0.2),
        "cabasa": Track(drum("cabasa"), -40, low=2000, high=8000, pan=-0.25),
        "conga": Track(drum("conga"), -31, room=0.15, low=150, high=6000, pan=-0.22),
    },
    gains=(
        (0, -3),
        (4, -2.5),
        (6, 0),
        (64, 0),
        (64, 0.5),
        (72, 0),
        (96, 0),
        (102, -1.5),
        (108, -4),
    ),
    room=1.3,
    ring=2.8,
)

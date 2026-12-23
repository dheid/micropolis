"""The third piece of the classic mode "Tracing Paper": G major and E flat, 88 BPM.

Lounge with a minimal side, 96 bars. A plan is traced on paper: a figure of the piano
begins with two notes, gets more by unequal steps, and loses them again at the end.
Bars from 1:

- 1-8 opening: two notes of the piano over a pad, single notes of the vibraphone
- 9-16 the theme on the vibraphone, soft percussion comes in
- 17-24 a second strain on the electric piano, which also takes notes of the figure
- 25-32 the theme over a falling bass, the electric piano fills its rests
- 33-40 the figure is whole; first visit of the saxophone, the vibraphone answers
- 41-48 no beat and no figure: the piano sings, then the vibraphone
- 49-56 E flat major: a new melody of the electric piano, the figure starts again, low
  and in groups of three
- 57-64 second visit of the saxophone, the vibraphone leads back
- 65-72 the last theme, the figure on piano and electric piano together
- 73-80 the second strain, shared with the third visit of the saxophone
- 81-88 notes are taken away, the vibraphone remembers the theme
- 89-96 end: the players leave until the first two notes remain

The leitmotif G A B D, hidden: the top notes of the broken chords of the piano, one in
each half bar, in bars 15-16 (disguise 5), the bass in even half notes in bars 71-72 (1)
and backwards, one note in each bar of the inner voice, in bars 89-92 (6).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from bending import Saxophone, slide_bass
from fm import Envelope, FmVoice, Operator
from palette import PAD, VIBRAPHONE, echo, sampled
from score import BEATS, Instrument, Score, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Tracing Paper"
TEMPO = 88
SLOWEST = 66  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.03
PIANO, ELECTRIC_PIANO, FRETLESS_BASS, ALTO = 0, 4, 35, 65
STANDARD_KIT, ROOM_KIT = 0, 8
KEYS = {"kick": 36, "rim": 37, "ride": 51, "conga": 63, "shaker": 70}

FORM = [
    ("opening", "Em7|Gadd6|Em7|Gadd6|Cmaj9|Bm7|Am7|D9sus"),
    ("theme", "Gmaj9|Fmaj9|Cmaj9|Cm6|Gadd6/B|Bbmaj9|Am7|Gadd6/B D9sus"),
    ("strain", "Em7|A9sus|Cmaj9|Gadd6/B|Am7|Bm7|Cmaj9|D9sus"),
    (
        "theme again",
        "Gmaj9|Fmaj9|Cmaj9/E|Cm6/Eb|Gadd6/D|Bbmaj9|Am7 D9|Gadd6",
    ),
    ("visit", "Ebmaj9|Dm7|Cmaj9|D9sus|Ebmaj9|Dm7|Cm6|D9sus"),
    ("quiet", "Em7|Cmaj9|Am7|Bm7|Em7|Cmaj9|Am7|Bb9sus"),
    ("middle", "Ebmaj9|Cm7|Abmaj9|Bb9sus|Gm7|Cm7|Fm7|Bb9sus"),
    ("way back", "Ebmaj9|Abmaj9|Fm7|Gm7|Cm7|Abmaj9|Am7|D9sus"),
    ("last", "Gmaj9|Fmaj9|Cmaj9|Cm6|Gadd6/B|Bbmaj9|Gmaj9 Am7|Gadd6/B D9sus"),
    ("shared", "Em7|A9sus|Cmaj9|Gadd6/B|Am7|Bm7|Cmaj9|D9sus"),
    ("erased", "Cmaj9|Bm7|Am7|Gadd6|Ebmaj9|Dm7|Cmaj9|D9sus"),
    ("end", "Gadd6|Em7|A9sus|Cmaj9|Em7|A9sus|Em7|G"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 4|r 2 D5 .5 B4 1.5|r 4|r 2 E5 .5 D5 1.5
r 1 G4 .5 B4 .5 E5 2|r 2 D5 .5 A4 1.5
r 1 C5 .5 E5 .5 G5 1.5 r .5|r 1 E5 .5 D5 .5 A4 1 r 1"""
THEME = """\
r 1 D5 1 B4 .5 A4 .5 F#4 1|G4 2.5 r 1.5
r 1 E5 1 D5 .5 B4 .5 G4 1|A4 2.5 r 1.5
r 1 D5 1 G5 .5 F#5 .5 D5 1|F5 2 C5 1 r 1
r 1 B4 .5 C5 .5 E5 1 G5 1|E5 1 D5 .5 B4 .5 A4 1 r 1"""
BROKEN = """\
A3 .5 C4 .5 E4 .5 G4 .5 A3 .5 C4 .5 E4 .5 A4 .5
B3 .5 D4 .5 G4 .5 B4 .5 A3 .5 C4 .5 G4 .5 D5 .5"""
STRAIN = """\
r .5 G4 .5 B4 .5 D5 .5 F#5 1.5 r .5|E5 1 D5 .5 B4 .5 A4 1.5 r .5
r .5 E4 .5 G4 .5 B4 .5 D5 1 B4 .5 r .5|D5 .75 B4 .25 A4 .5 G4 1.5 r 1
r .5 C5 .5 E5 .5 G5 .5 B5 1 G5 .5 r .5|F#5 1 D5 .5 B4 .5 A4 1 r 1
E5 1 G5 .5 E5 .5 D5 1 B4 1|A4 1.5 G4 .5 E4 1 r 1"""
THEME_AGAIN = """\
r 1 D5 .5 E5 .5 D5 .5 B4 .5 F#4 1|G4 1.5 A4 .5 C5 1 r 1
r 1 E5 .5 F#5 .5 G5 .5 D5 .5 B4 1|A4 1.5 G4 .5 C5 1 r 1
r 1 B4 .5 D5 .5 G5 1 E5 .5 D5 .5|F5 1.5 D5 .5 C5 1 A4 1
C5 .5 E5 .5 G5 1 F#5 .5 E5 .5 A4 1|B4 2 r 2"""
FILLED = """\
r 4|r 2.5 E4 .5 G4 .5 A4 .5
r 4|r 2.5 Eb4 .5 G4 .5 A4 .5
r 4|r 4
r 4|r 1.5 E4 .5 G4 .5 A4 .5 D5 1"""
VISIT = """\
r .5 G4 .5 Bb4 .5 C5 .25 D5 1.25 r 1|C5 .5 A4 .5 G4 .25 F4 1.25 r 1.5
r .5 E4 .5 G4 .5 A4 .25 B4 1.25 r 1|E4 .5 G4 .5 A4 .25 G4 .25 E4 1 r 1.5
r 4|r 4
r .5 Eb4 .5 G4 .5 A4 .25 G4 1.25 r 1|A4 .5 G4 .5 E4 .5 D4 1 r 1.5"""
VISIT_ANSWERS = """\
r 3 D5 .5 G5 .5|r 3 A4 .5 C5 .5
r 3 D5 .5 G5 .5|r 3 G5 .5 E5 .5
r .5 G4 .5 Bb4 .5 D5 .5 F5 1.5 r .5|F5 1 D5 .5 C5 .5 A4 1.5 r .5
r 3 C5 .5 G5 .5|r 2.5 D5 .5 E5 .5 G5 .5"""
QUIET_PIANO = """\
r 1 B4 1 D5 .5 F#5 1.5|E5 1.5 D5 .5 B4 1 r 1
r 1 C5 1 E5 .5 G5 1.5|F#5 1 D5 1 A4 1 r 1"""
QUIET_VIBRAPHONE = """\
r 1 G4 .5 B4 .5 F#5 1 E5 1|D5 1 B4 1 G4 1 r 1
r 1 C5 .5 E5 .5 B4 1 A4 1|C5 1 Bb4 .5 F4 1.5 r 1"""
MIDDLE = """\
r .5 Bb4 .5 D5 .5 F5 .5 G5 1 r 1|Eb5 1 D5 .5 Bb4 .5 G4 1 r 1
r .5 C5 .5 Eb5 .5 G5 .5 Bb5 1 G5 1|F5 1.5 Eb5 .5 C5 1 r 1
D5 1 F5 .5 D5 .5 Bb4 1 r 1|r .5 G4 .5 Bb4 .5 D5 .5 Eb5 1 D5 .5 r .5
C5 1 Eb5 .5 G5 .5 Ab5 .5 G5 .5 Eb5 1|F5 1 C5 .5 Eb5 .5 Bb4 1 r 1"""
WAY_BACK = """\
r .5 G4 .5 F4 .5 D4 .5 Bb3 1 r 1|r .5 C4 .5 Eb4 .5 F4 .25 G4 1.25 r 1
Ab4 .5 F4 .5 Eb4 .5 C4 .5 Eb4 1 r 1|r .5 D4 .5 F4 .5 G4 .25 Bb4 .75 r 1.5"""
WAY_BACK_VIBRAPHONE = """\
r .5 Eb5 .5 G5 .5 Eb5 1 C5 .5 r 1|C5 1 Eb5 .5 G5 .5 C5 1 r 1
r .5 C5 .5 E5 .5 G5 .5 B5 1 G5 1|E5 1 C5 .5 A4 .5 D5 1 r 1"""
LAST = """\
r 1 D5 1 B4 .5 A4 .5 F#4 .5 A4 .5|G4 1.5 A4 .5 E5 1 r 1
r 1 E5 1 D5 .5 B4 .5 G4 .5 B4 .5|A4 1.5 G4 .5 C5 1 r 1
r 1 D5 1 G5 .5 F#5 .5 D5 1|F5 1.5 D5 .5 C5 1 r 1
r 1 B4 .5 D5 .5 E5 1 G5 1|E5 1 D5 .5 B4 .5 A4 1 r 1"""
LAST_FILLED = """\
r 4|r 3 C5 .5 G4 .5|r 4|r 3 Eb5 .5 G5 .5|r 4|r 3 D5 .5 F5 .5|r 4|r 4"""
SHARED = """\
r 4|r 4
r .5 B3 .5 D4 .5 E4 .25 G4 .75 B4 .5 r 1|B4 .5 A4 .5 G4 .5 E4 .5 D4 1 r 1
r 4|r 4
r .5 G4 .5 A4 .5 B4 .5 A4 .5 G4 .5 r 1|A4 .5 G4 .5 E4 .5 D4 1.5 r 1"""
SHARED_PIANO = """\
r .5 G4 .5 B4 .5 D5 .5 F#5 1.5 r .5|E5 1 D5 .5 B4 .5 A4 1.5 r .5
r 4|r 4
r .5 C5 .5 E5 .5 G5 .5 B5 1 G5 .5 r .5|F#5 1 D5 .5 B4 .5 A4 1 r 1
r 4|r 4"""
ERASED = """\
r 1 E5 1 D5 .5 B4 .5 G4 1|r 2 A4 .5 F#4 1.5
r 1 C5 .5 E5 .5 G5 1 r 1|E5 1 D5 .5 B4 1.5 r 1
r 1 G4 .5 Bb4 .5 D5 1 r 1|C5 1 A4 .5 F4 1.5 r 1
r 1 E5 1 D5 .5 B4 .5 G4 1|A4 2 r 2"""
END = """\
r 2 D5 .5 B4 1.5|r 4|r 2 E5 .5 D5 1.5|r 4
r 1 B4 .5 D5 .5 E5 1 r 1|r 4|r 2 D5 .5 B4 1.5|r 4"""
# The long notes that the chords make way for
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "strain": STRAIN,
    "theme again": THEME_AGAIN,
    "visit": VISIT,
    "quiet": f"{QUIET_PIANO}|{QUIET_VIBRAPHONE}",
    "middle": MIDDLE,
    "way back": f"{WAY_BACK}|{WAY_BACK_VIBRAPHONE}",
    "last": LAST,
    "shared": SHARED_PIANO,
    "erased": ERASED,
    "end": END,
}

# The saxophone: section, melody, velocity; the electric piano shadows it
SUNG = [
    ("visit", 0, VISIT, 54, ()),
    ("way back", 0, WAY_BACK, 53, ()),
    ("shared", 0, SHARED, 55, ()),
]
LATE = 0.03  # beats
RINGING = Touch(legato=1.25, late=0.01)
SINGING = Touch(legato=1)
SHADOW = Touch(legato=1, late=LATE)
# Everybody else: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("vibraphone", "opening", 0, OPENING, 50, RINGING),
    ("vibraphone", "theme", 0, THEME, 55, RINGING),
    ("piano", "theme", 6, BROKEN, 66, Touch(legato=1.6)),
    ("electric piano", "strain", 0, STRAIN, 60, SINGING),
    ("vibraphone", "strain", 3, "r 3 D5 .5 G5 .5", 50, RINGING),
    ("vibraphone", "strain", 7, "r 3 D5 .5 E5 .5", 50, RINGING),
    ("vibraphone", "theme again", 0, THEME_AGAIN, 56, RINGING),
    ("electric piano", "theme again", 0, FILLED, 54, SINGING),
    ("vibraphone", "visit", 0, VISIT_ANSWERS, 53, RINGING),
    ("song", "quiet", 0, QUIET_PIANO, 58, Touch(legato=1.1)),
    ("vibraphone", "quiet", 4, QUIET_VIBRAPHONE, 52, RINGING),
    ("electric piano", "middle", 0, MIDDLE, 60, SINGING),
    ("vibraphone", "middle", 1, "r 3 D5 .5 G5 .5", 50, RINGING),
    ("vibraphone", "middle", 4, "r 3 F5 .5 Bb5 .5", 50, RINGING),
    ("vibraphone", "way back", 4, WAY_BACK_VIBRAPHONE, 55, RINGING),
    ("vibraphone", "last", 0, LAST, 58, RINGING),
    ("electric piano", "last", 0, LAST_FILLED, 56, SINGING),
    ("electric piano", "shared", 0, SHARED_PIANO, 61, SINGING),
    ("vibraphone", "shared", 3, "r 3 D5 .5 G5 .5", 52, RINGING),
    ("vibraphone", "shared", 7, "r 3 D5 .5 G5 .5", 52, RINGING),
    ("vibraphone", "erased", 0, ERASED, 52, RINGING),
    ("vibraphone", "end", 0, END, 48, RINGING),
]

# The soundfont plays both nearly without the overtones that a small speaker needs.
# A soft FM voice adds them: to the bars of the vibraphone the partial two octaves above
# the note, which real ones have, and to the electric piano its tines.
OVERTONES = {"vibraphone": "bars", "electric piano": "tines"}

# The figure, see Band.gears(): what the piano plays in each bar of a section, and which
# notes the electric piano takes over
TWO, TWO_LATE = "0-------2-------", "0-------------1-"
THREE, THREE_EARLY = "0-------2---1---", "0---2---1-------"
FOUR, FOUR_HIGH = "0---2---1---2---", "0---2---1---3---"
FIVE, SIX = "0---2-1---3-2---", "0---2-1---3-2-1-"
WHOLE, WHOLE_TURNED = "0-2-1-3-2-4-3-1-", "0-3-1-2-4-3-1-2-"
FIGURES = {
    "opening": [TWO_LATE, TWO, TWO_LATE, TWO, TWO, TWO, THREE, THREE],
    "theme": [THREE, THREE, THREE_EARLY, FOUR, FOUR, "0---2-1-----2---"],
    "strain": [
        "0-----2-----1---",
        "0-----2-----1---",
        "0-----2-----1-3-",
        "0---1-2-----1---",
        "0---1-2-----1-3-",
        "0-----2-1---3---",
        "0---1-2-3---1---",
        "0---1-2-3-----1-",
    ],
    "theme again": [
        FIVE,
        FIVE,
        FOUR_HIGH,
        FIVE,
        SIX,
        SIX,
        "0-2-1---3-2-1---",
        "0-2-1-3---2-----",
    ],
    "visit": [
        WHOLE,
        WHOLE_TURNED,
        WHOLE,
        "0-3-1-2-4---1-2-",
        WHOLE,
        WHOLE_TURNED,
        "0-2-1-3-2---3-1-",
        "0---2-1---------",
    ],
    "middle": [
        "0-----2---------",
        "0-----2---------",
        "0-----2-----1---",
        "0--2--1---------",
        "0-----2-----1---",
        "0--2--1-----2---",
        "0--2--1-----2---",
        "0--2--1--3------",
    ],
    "way back": [
        "0--2--1--3--2---",
        "0--2--1--3--2---",
        "0--2--1-----2-1-",
        "0--2--1--3--2-1-",
        "0--2--1--3--2-1-",
        "0--2--1--3--2---",
        "0--2--1-3-2-1---",
        "0-2-1-3-2-------",
    ],
    "last": [
        WHOLE,
        "0-2-1-3-2---1-2-",
        WHOLE_TURNED,
        "0-3-1-2---3-1-2-",
        WHOLE,
        WHOLE_TURNED,
        "0-2-1-3-0-2-1-3-",
        "0-2-1-3-0---2---",
    ],
    "shared": [
        "0-2-1-3-2-1-3-1-",
        "0-3-1-2-4---1---",
        WHOLE,
        WHOLE_TURNED,
        "0-2-1-3-2---3-1-",
        WHOLE,
        WHOLE_TURNED,
        "0-2-1-3-2---1---",
    ],
    "erased": [SIX, FIVE, FIVE, FOUR_HIGH, FOUR, THREE_EARLY, THREE, THREE],
    "end": [THREE, TWO, TWO, TWO_LATE, TWO, TWO_LATE, TWO],
}
TAKEN_OVER = {
    "strain": [
        "---------3------",
        "---------------4",
        "----------------",
        "--------3-------",
    ],
    "visit": [
        "-----------5----",
        "----------------",
        "---5------------",
        "----------4-----",
    ],
    "way back": ["-------4--------", "----------------"],
    "last": ["---4-------5----", "-------5--------", "-----4-------4--"],
    "shared": ["-------5-----4--", "---4------------", "-----------5----"],
    "erased": ["-----------4----", "----------------", "-------3--------", *[""] * 5],
}
RINGS = {"opening": 1.5, "end": 1.5, "visit": 0.45, "last": 0.45, "shared": 0.45}
RING = 0.9  # beats, elsewhere
FIGURE_LOWEST, FIGURE_LOW = 60, 53
KEYS_LOWEST, PAD_LOWEST = 52, 55

# The electric piano holds or strikes the chords, by section, for bars that come in turn
Rhythm = list[Hit]
SWAYING: Rhythm = [Hit(0, 1.4, 58), Hit(2.5, 1.2, 54)]
HELD: Rhythm = [Hit(0, 1.95, 56), Hit(2, 1.9, 54)]
LONG_CHORD: Rhythm = [Hit(0, 3.8, 56)]
CHORDS: dict[str, list[Rhythm]] = {
    "opening": [[]] * 4 + [LONG_CHORD],
    "theme": [SWAYING, LONG_CHORD] * 3 + [SWAYING, HELD],
    "strain": [LONG_CHORD, [Hit(1.5, 2.3, 54)]],
    "theme again": [SWAYING, [Hit(0.5, 1.4, 56)]] * 3 + [HELD, [Hit(0, 1.4, 56)]],
    "visit": [SWAYING],
    "quiet": [LONG_CHORD],
    "middle": [[Hit(1.5, 2.3, 54)], LONG_CHORD],
    "way back": [SWAYING, [Hit(0, 1.4, 58), Hit(1.5, 2.3, 54)]],
    "last": [SWAYING] * 6 + [HELD, HELD],
    "shared": [SWAYING, [Hit(0, 1.4, 58), Hit(1.5, 2.3, 54)]],
    "erased": [LONG_CHORD],
    "end": [LONG_CHORD],
}
# The leitmotif backwards in the inner voice from the first bar of a section on
HIDDEN = ("end", ("D4", "B3", "A3", "G3"))

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
LAZY: Figure = ([Hit(0, 1.3, 80), Hit(1.5, 0.4, 62), Hit(2.5, 1.3, 72)], [0, 0, 7])
LEAD_ON: Figure = (
    [Hit(0, 1.3, 80), Hit(1.5, 0.9, 66), Hit(3, 0.9, 70)],
    [0, 7, LEADING],
)
HALVES: Figure = (
    [Hit(0, 1.8, 78), Hit(2, 1.4, 74), Hit(3.5, 0.45, 66)],
    [0, 0, LEADING],
)
MOVING: Figure = (
    [
        Hit(0, 0.9, 82),
        Hit(1, 0.4, 66),
        Hit(1.5, 0.9, 74),
        Hit(2.5, 0.7, 76),
        Hit(3.5, 0.45, 68),
    ],
    [0, 7, 12, 0, LEADING],
)
TURNING: Figure = (
    [
        Hit(0, 0.7, 82),
        Hit(0.75, 0.2, 62),
        Hit(1.5, 0.9, 74),
        Hit(2.5, 0.4, 72),
        Hit(3, 0.9, 74),
    ],
    [0, 0, 7, 12, 7],
)
MOTIF: Figure = ([Hit(0, 1.8, 80), Hit(2, 1.8, 78)], [12, 12])
LONG: Figure = ([Hit(0, 3.6, 70)], [0])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [LONG, LONG, LONG, LEAD_ON],
    "theme": [LAZY, LEAD_ON, LAZY, LEAD_ON, LAZY, LEAD_ON, LEAD_ON, HALVES],
    "strain": [TURNING, LEAD_ON],
    "theme again": [HALVES] * 6 + [HALVES, LAZY],
    "visit": [MOVING],
    "quiet": [NONE] * 4 + [LONG] * 4,
    "middle": [LAZY, LAZY, LEAD_ON, LAZY],
    "way back": [TURNING, TURNING, MOVING, MOVING],
    "last": [MOVING, TURNING, MOVING, TURNING, MOVING, MOVING, MOTIF, MOTIF],
    "shared": [MOVING, TURNING],
    "erased": [LAZY, LEAD_ON, LAZY, LEAD_ON, LONG, LONG, LONG, LONG],
    "end": [LONG] * 4 + [NONE] * 4,
}
LOWEST_BASS = 31
SLIDES = 4  # every fourth note of the bass slides, if it is long

# Drums in sixteenths, see score.steps()
PULSE = {
    "kick": ["x.....g...o.....", "x......g..o....."],
    "rim": ["....o.......o..g", "....o..g....o..."],
    "shaker": ["gog.gogogog.gogo"],
    "conga": ["......o...g...o.", "...g..o.......oo"],
}
RIDE = {"ride": ["o...g.o.o...g.o."]}
SPARE = {
    "kick": ["o.........g.....", "o.........g..g.."],
    "rim": ["............o...", "....g.......o..."],
    "shaker": ["g.o.g.o.g.o.g.o.", "g.o.g.o.g.ogg.o."],
    "conga": ["", "..........g...o.", "", "......g...g...o."],
}
DRUMS: Patterns = {
    "opening": {"shaker": [*[""] * 4, *["g...g...g...g..."] * 4]},
    "theme": SPARE
    | {"kick": ["", "", *SPARE["kick"] * 3], "rim": ["", "", *SPARE["rim"] * 3]},
    "strain": SPARE | {"kick": ["o.....g...o.....", "o.........g..g.."]},
    "theme again": SPARE | {"rim": ["....o.......o...", "....o.......o..g"]},
    "visit": PULSE | RIDE,
    "middle": SPARE | {"shaker": ["g..og..og..og.o."], "conga": ["......o.....g..."]},
    "way back": PULSE | {"shaker": ["g..og..og..og.o."]},
    "last": PULSE | RIDE,
    "shared": PULSE | {"ride": ["o...o...o...o.g."]},
    "erased": {
        "kick": [*SPARE["kick"], *["o..............."] * 4, "", ""],
        "rim": [*SPARE["rim"] * 2, *["............g..."] * 2, "", ""],
        "shaker": ["g.o.g.o.g.o.g.o."] * 4 + ["g...o...g...o..."] * 4,
    },
    "end": {"shaker": ["g...g...g...g..."] * 3 + ["g..............."] + [""] * 4},
}
FILLS: Fills = {
    ("theme", 7): {"conga": "......g.g.o.o.oo"},
    ("theme again", 7): {"conga": "......g.g.g.o.oo", "rim": "....o..........."},
    ("visit", 7): {
        "rim": "....o...........",
        "kick": "x.....g.........",
        "conga": "......o...g.....",
        "shaker": "g.g.g.g.........",
        "ride": "o...............",
    },
    ("middle", 7): {"conga": "......o...g.o.oo"},
    ("way back", 7): {"conga": "......g.g.o.o.oo", "kick": "x.....g........."},
    ("last", 7): {"conga": "......o.g.o.g.oo"},
    ("shared", 7): {"rim": "....o...........", "conga": "......o...g.g..."},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1995)
    saxophone = Saxophone(score, "sax", LATE)
    for section, bar, text, velocity, falls in SUNG:
        saxophone.play(score.sections[section] + bar, text, velocity, falls)
        score.line("shadow", score.sections[section] + bar, text, velocity - 4, SHADOW)
    for part, section, bar, text, strength, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, strength, touch)
        if part in OVERTONES:
            start = score.sections[section] + bar
            score.line(OVERTONES[part], start, text, strength, touch)
    section, names = HIDDEN
    for number, name in enumerate(names):
        beat = (score.sections[section] + number) * BEATS
        score.note("inner", Stroke(beat, 3.9, pitch(name), 80), 0)
    band = Band(score, LEADS)
    for bar in range(len(score.bars) - 1):
        accompany(score, band, bar)
    finish(score)
    slide_bass(score, "bass", SLIDES)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score, band: Band, bar: int) -> None:
    """The figure, the chords of the electric piano and the pad, and the bass."""
    section = score.section(bar)
    number = bar - score.sections[section]
    held = [Hit(at, length * 0.98, 56) for _, _, at, length in score.chords(bar)]
    band.chords("pad", bar, held, PAD_LOWEST)
    rhythm = CHORDS[section][number % len(CHORDS[section])]
    band.chords("keys", bar, rhythm, KEYS_LOWEST)
    bottom = FIGURE_LOW if section in ("middle", "way back") else FIGURE_LOWEST
    ring = RINGS.get(section, RING)
    for part, figures in (("piano", FIGURES), ("dots", TAKEN_OVER)):
        patterns = figures.get(section, [])
        if number < len(patterns) or (patterns and part == "dots"):
            band.gears(part, bar, patterns[number % len(patterns)], bottom, ring)
    line, above = BASSES[section][number % len(BASSES[section])]
    band.bass(bar, line, above, LOWEST_BASS)


def finish(score: Score) -> None:
    """The last chord, and the second note of the figure as the last one."""
    end = (len(score.bars) - 1) * BEATS
    for finger, name in enumerate(("G3", "D4", "G4", "B4")):
        score.note("keys", Stroke(end + finger * 0.05, 3.8, pitch(name), 50), 0)
        score.note("pad", Stroke(end, 3.8, pitch(name), 52), 0)
    score.note("piano", Stroke(end + 1, 2.9, pitch("D5"), 50), 0)
    score.line("bass", len(score.bars) - 3, "A2 3.6 r .4|E3 3.6 r .4|G2 3.8 r .2", 62)


def drum(part: str, kit: int = STANDARD_KIT) -> Instrument:
    """A drum of a kit of the soundfont."""
    return Instrument(part, kit, 110, 64, drums=True)


BARS = FmVoice(Operator(4, 1, Envelope(0.003, 0.18, 0.12, 0.2)), Operator(1, 0))
TINES = FmVoice(
    Operator(1, 1, Envelope(0.003, 0.5, 0.2, 0.12)),
    Operator(3, 1.4, Envelope(0.002, 0.3, 0.3, 0.12)),
)
SOFT_PAD = PAD._replace(cutoff=1000)
MIX = Mix(
    tracks={
        "vibraphone": Track(
            sampled("vibraphone", VIBRAPHONE),
            -18.5,
            room=0.35,
            low=180,
            pan=0.08,
            width=0.6,
            echo=echo(TEMPO, 0.3, 0.2),
        ),
        "sax": Track(
            sampled("sax", ALTO),
            -17.5,
            room=0.35,
            low=120,
            high=3500,
            pan=-0.05,
            width=0.5,
        ),
        "shadow": Track(
            sampled("shadow", ELECTRIC_PIANO),
            -26,
            room=0.3,
            low=150,
            pan=-0.05,
            width=0.5,
        ),
        "piano": Track(
            sampled("piano", PIANO),
            -23,
            room=0.28,
            low=150,
            high=6000,
            pan=-0.2,
            width=0.6,
        ),
        "song": Track(
            sampled("song", PIANO),
            -19.5,
            room=0.35,
            low=150,
            high=6000,
            pan=-0.08,
            width=0.6,
        ),
        "electric piano": Track(
            sampled("electric piano", ELECTRIC_PIANO),
            -19.5,
            room=0.28,
            low=150,
            pan=-0.05,
            chorus=0.003,
            echo=echo(TEMPO, 0.3, 0.15),
        ),
        "bars": Track(BARS, -30.5, room=0.35, low=600, high=6000, pan=0.08),
        "tines": Track(TINES, -25, room=0.28, low=300, high=5000, pan=-0.05),
        "dots": Track(
            sampled("dots", ELECTRIC_PIANO), -25, room=0.35, low=200, pan=0.3
        ),
        "keys": Track(
            sampled("keys", ELECTRIC_PIANO),
            -26,
            room=0.22,
            low=130,
            pan=0.18,
            chorus=0.003,
        ),
        "inner": Track(SOFT_PAD, -26, room=0.4, low=150, width=0.8),
        "pad": Track(SOFT_PAD, -27.5, room=0.4, low=170, width=1.4),
        "bass": Track(sampled("bass", FRETLESS_BASS), -22.5, low=45, width=0.2),
        "kick": Track(drum("kick", ROOM_KIT), -27.5, low=45, high=4000),
        "rim": Track(drum("rim"), -32, room=0.25, low=250, high=5500, pan=-0.08),
        "shaker": Track(drum("shaker"), -40, low=2000, high=8000, pan=0.28),
        "ride": Track(drum("ride"), -40, room=0.2, low=1500, high=7500, pan=0.2),
        "conga": Track(drum("conga"), -31, room=0.25, low=150, high=5000, pan=-0.25),
    },
    gains=((0, -1.5), (4, -1), (8, 0), (88, 0), (92, -1.2), (96, -2.5)),
    room=1.9,
    ring=3.2,
)

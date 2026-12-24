"""A day in summer "Cross Ventilation": D major and F major, 108 BPM, 120 bars.

Philadelphia soul. All windows are open and a fan turns: the electric piano goes around
its chord in steps of three sixteenths, so that it never meets the beat in four at the
same place. Above it lie long lines of the vibraphone and the strings. Bars from 1:

- 1-8 opening: the fan gets going, from two strokes in a bar to more than five
- 9-24 the theme on the vibraphone, the strings only hold
- 25-32 a riff over stops of the bass, the strings open one window after the other
- 33-48 the theme in the strings, the vibraphone answers
- 49-64 solo of the electric piano, from bar 57 over the strings
- 65-72 F major: a long melody of the strings, half the beat
- 73-80 the vibraphone takes it over and leads it back
- 81-88 the power fails: no beat, the fan nearly stops and starts again
- 89-104 the last theme on the vibraphone, the strings as second voice, then in octaves
- 105-112 the strings go up once more, over a bass in eighths
- 113-120 end: the fan runs down

The leitmotif, in D major D E F# A, hidden: the bass in even half notes under the theme
of the strings in bars 33-34 (disguise 1) and syncopated over the E minor chord that
opens the solo in bar 49, where it is the seventh, root, ninth and eleventh (3).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from fm import Envelope, FmVoice, Operator
from palette import VIBRAPHONE, echo, sampled
from score import BEATS, Instrument, Score, SoftKeys, Stroke, Touch, octaves
from studio import Mix, Track

TITLE = "Cross Ventilation"
TEMPO = 108
SLOWEST = 81  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.02
ELECTRIC_PIANO, FAST_STRINGS, SLOW_STRINGS, FINGER_BASS = 4, 48, 49, 33  # programs
KEYS = {"kick": 36, "snare": 38, "hat": 42, "open": 46, "tambourine": 54}

FORM = [
    ("opening", "A9sus/D|A9sus/D|A9sus/D|A9sus/D|Gmaj9|Gmaj9|Em9|A9sus"),
    ("theme", "Dmaj9|Bm9|Gmaj9|Gm6|F#m7|B7b9|Em9|A9sus"),
    ("theme goes on", "Dmaj9|D9sus D9|Gmaj9|C9|F#m7 Bm7|Em7 A9sus|Dmaj9|Em7/A"),
    ("windows", "Bm9|E9|Bm9|E9|Gmaj9|F#m7|Em9|A9sus"),
    ("strings", "Dmaj9 Em7|Dmaj9/F# Bm7/A|Gmaj9|Gm6|F#m7|B7b9|Em9|A9sus"),
    (
        "strings go on",
        "Dmaj9|D9sus D9|Gmaj9|C9|F#m7 Bm7|Em7 A9sus|Dmaj9|Dmaj9",
    ),
    ("solo", "Em9|A9sus|Dmaj9|Bm9|Em9|A9sus|F#m7|B7b9"),
    ("solo goes on", "Gmaj9|Gm6|F#m7|Fmaj9|Em9|A9sus|Dmaj9|Gm7 C9"),
    ("middle", "Fmaj9|Dm9|Bbmaj9|C9sus|Am7|Dm9|Gm9|C9"),
    ("middle goes on", "Fmaj9|F9|Bbmaj9|Bbm6|Am7 D7b9|Gm9 C9|Bbmaj9|A9sus"),
    ("power cut", "Gmaj9|Gmaj9|F#m7|F#m7|Em7|Em7|A9sus|A9sus"),
    ("last", "Dmaj9|Bm7|Gmaj9|Gm6|F#m7|B7b9|Em9|A9sus"),
    ("last goes on", "Dmaj9|D9sus D9|Gmaj9|C9|F#m7 Bm7|Em7 A9sus|Dmaj9|D9sus D9"),
    ("top", "Gmaj9|A9sus|F#m7|Bm9|Gmaj9|A9sus|Dmaj9|Em7/A"),
    ("end", "Dmaj9|Gmaj9|Em7|A9sus|Gadd6|Em7|A9sus/D|Asus/D"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 4|r 4
r 4|r 4
r 4|r 2 F#5 1.5 r .5
r 4|r 1 D5 1 B4 1 r 1"""
BREEZE = "r 4|r 4|D4 4|E4 4|D4 4|F#4 4|E4 4|E4 3 r 1"
THEME = """\
r .5 A4 .5 C#5 .5 E5 2 D5 .5|C#5 1.5 A4 .5 F#4 1.5 r .5
r .5 B4 .5 D5 .5 F#5 2 E5 .5|D5 1.5 Bb4 .5 G4 1.5 r .5
r .5 A4 .5 C#5 .5 E5 1 C#5 .5 A4 1|D#5 1.5 F#5 .5 A4 1.5 r .5
r .5 B4 .5 D5 .5 G4 1 D5 .5 F#5 .5 E5 .5|B4 1 D5 1 A4 1 r 1"""
THEME_GOES_ON = """\
r .5 A4 .5 C#5 .5 E5 1.5 F#5 1|E5 1 C5 1 A4 1 r 1
D5 .5 B4 .5 F#5 1.5 D5 .5 A4 1|E5 1.5 D5 .5 Bb4 1 r 1
A4 .5 C#5 .5 E5 1 D5 .5 C#5 .5 F#4 1|G4 .5 D5 .5 B4 1 D5 .5 A4 .5 G4 1
F#4 1.5 A4 .5 E5 2|D5 1 r 3"""
WINDOWS = """\
D5 .5 r .5 F#5 .5 D5 .5 r .5 C#5 .5 A4 .5 r .5|B4 .5 G#4 .5 r 3
D5 .5 r .5 F#5 .5 D5 .5 r .5 E5 .5 C#5 .5 r .5|D5 .5 B4 .5 r 3
B4 .5 r .5 D5 .5 F#5 .5 r .5 E5 .5 D5 .5 r .5|C#5 .5 A4 .5 r 3
B4 .5 r .5 G4 .5 D5 .5 r .5 E5 .5 B4 .5 r .5|D5 1 E5 1 r 2"""
OPENED = """\
r 4|r 1 G#4 3
r 4|r 1 B4 3
r 4|r 1 E5 3
r 4|r 2 D5 1 E5 1"""
STRINGS = """\
A4 1 C#5 1 E5 2|D5 1 C#5 1 F#4 1.5 r .5
B4 1 D5 1 F#5 2|E5 1 D5 1 Bb4 1.5 r .5
A4 1 C#5 1 E5 2|D#5 2 C5 1 A4 1
G4 1 B4 1 D5 1 F#5 1|E5 2.5 r 1.5"""
STRINGS_GO_ON = """\
A4 1 C#5 1 F#5 2|E5 1.5 C5 .5 A4 1.5 r .5
B4 1 D5 1 F#5 1 E5 1|D5 1.5 C5 .5 G4 1.5 r .5
A4 1 E5 1 D5 1 C#5 1|B4 1 G4 1 D5 1 B4 1
A4 2 F#4 1 E4 1|F#4 2.5 r 1.5"""
ANSWERS = """\
r 4|r 2.5 A4 .5 D5 .5 r .5
r 4|r 2.5 G4 .5 D5 .5 r .5
r 4|r 4
r 4|r 2.5 B4 .5 D5 .5 E5 .5"""
MORE_ANSWERS = """\
r 4|r 2.5 F#4 .5 A4 .5 r .5
r 4|r 2.5 Bb4 .5 D5 .5 r .5
r 4|r 4
r 4|r 2.5 C#5 .5 E5 .5 F#5 .5"""
SOLO = """\
r .5 D4 1 E4 .5 r .5 F#4 .5 r .5 A4 .5|B4 .5 D5 .5 r .5 E5 .5 D5 .5 B4 .5 G4 1
r 1 F#5 .5 E5 .25 D5 .25 C#5 .5 A4 .5 r .5 F#4 .5|B4 .5 C#5 .5 A4 .5 D5 .5 F#5 1 r 1
G5 .75 F#5 .25 D5 .5 B4 .5 r .5 G4 .5 B4 .5 D5 .5|E5 .5 D5 .5 r 1 B4 .5 D5 .5 E5 .5 r .5
A5 1 E5 .5 C#5 .5 r .5 A4 .5 B4 .5 C#5 .5|D#5 .5 F#5 .5 A5 .5 F#5 .5 C5 1 r 1"""
SOLO_GOES_ON = """\
B4 .5 D5 .5 F#5 .5 A5 .5 r .5 F#5 .25 E5 .25 D5 .5 B4 .5|Bb4 1 D5 .5 E5 .5 r 2
r .5 E5 .5 C#5 .75 A4 .75 C#5 .5 E5 1|G5 .5 E5 .5 C5 .5 A4 .5 G4 1 r 1
F#5 .75 D5 .75 B4 .5 G4 .75 B4 .75 D5 .5|E5 .5 G5 .5 r .5 D5 .5 E5 .5 B4 .5 G4 .5 r .5
A4 .5 C#5 .5 E5 .5 F#5 .5 A5 1.5 r .5|G5 .5 F5 .5 D5 .5 Bb4 .5 E4 1 r 1"""
MIDDLE = """\
A4 1 C5 3|E5 1.5 D5 .5 A4 2
F4 1 A4 1 D5 2|C5 1.5 Bb4 .5 G4 1 r 1
C5 1 E5 3|F5 1.5 E5 .5 C5 2
D5 1 Bb4 1 F5 2|E5 1.5 D5 .5 Bb4 1 r 1"""
MIDDLE_GOES_ON = """\
r .5 A4 .5 C5 .5 E5 1.5 C5 1|Eb5 1 C5 .5 A4 .5 G4 1 r 1
r .5 F4 .5 A4 .5 D5 1.5 C5 1|Db5 1 Bb4 .5 G4 .5 F4 1 r 1
E5 1 C5 1 Eb5 1 C5 1|D5 1 Bb4 1 E5 1 D5 1
F5 1.5 D5 .5 C5 1 A4 1|B4 1 D5 1 E5 1 r 1"""
POWER_CUT = """\
r 4|r 2 F#5 2
r 4|r 2 E5 2
r 4|r 2 B4 1 G4 1
r 4|A4 .5 D5 .5 B4 .5 E5 .5 r 2"""
SECOND_VOICE = """\
F#4 3 E4 1|D4 2 F#4 1.5 r .5
A4 4|E4 2 G4 1.5 r .5
A4 2 E4 2|F#4 2 D#4 1.5 r .5
G4 2 B4 2|G4 3 r 1"""
TOP = """\
B4 1 D5 1 F#5 2|E5 1.5 B4 .5 D5 1 r 1
A4 1 C#5 1 E5 2|D5 1.5 C#5 .5 A4 1 r 1
B4 1 D5 1 F#5 1 A5 1|G5 2 E5 1 D5 1
F#5 3 r 1|r 4"""
TOP_ANSWERS = """\
r 4|r 2.5 G4 .5 A4 .5 D5 .5
r 4|r 2.5 F#4 .5 A4 .5 C#5 .5
r 4|r 4
r 1 A4 .5 C#5 .5 E5 .5 F#5 1 r .5|r 1 E5 .5 D5 .5 B4 1 r 1"""
END = """\
r .5 A4 .5 C#5 .5 E5 2 r .5|r 4
r .5 G4 .5 B4 .5 D5 2 r .5|r 4
r .5 G4 .5 B4 .5 D5 2 r .5|r 4
r 2 B4 2|A4 4"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "windows": WINDOWS,
    "strings": STRINGS,
    "strings go on": STRINGS_GO_ON,
    "solo": SOLO,
    "solo goes on": SOLO_GOES_ON,
    "middle": MIDDLE,
    "middle goes on": MIDDLE_GOES_ON,
    "power cut": POWER_CUT,
    "last": THEME,
    "last goes on": THEME_GOES_ON,
    "top": TOP,
    "end": END,
}

STRUCK = Touch(1.15, 3, 0.01, 0.008)
SOLOIST = Touch(0.95, 4, 0.02, 0.009)
# the strings speak late, so they begin early
BOWED = Touch(1.03, 2, -0.15, 0.01)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("vibraphone", "opening", OPENING, 54, STRUCK),
    ("held strings", "opening", BREEZE, 56, BOWED),
    ("vibraphone", "theme", THEME, 60, STRUCK),
    ("vibraphone", "theme goes on", THEME_GOES_ON, 61, STRUCK),
    ("vibraphone", "windows", WINDOWS, 61, STRUCK),
    ("strings", "windows", OPENED, 74, BOWED),
    ("strings", "strings", STRINGS, 66, BOWED),
    ("answers", "strings", ANSWERS, 58, STRUCK),
    ("strings", "strings go on", STRINGS_GO_ON, 67, BOWED),
    ("answers", "strings go on", MORE_ANSWERS, 58, STRUCK),
    ("electric piano", "solo", SOLO, 70, SOLOIST),
    ("electric piano", "solo goes on", SOLO_GOES_ON, 73, SOLOIST),
    ("strings", "middle", MIDDLE, 66, BOWED),
    ("vibraphone", "middle goes on", MIDDLE_GOES_ON, 60, STRUCK),
    ("vibraphone", "power cut", POWER_CUT, 53, STRUCK),
    ("vibraphone", "last", THEME, 62, STRUCK),
    ("second strings", "last", SECOND_VOICE, 64, BOWED),
    ("vibraphone", "last goes on", THEME_GOES_ON, 63, STRUCK),
    ("second strings", "last goes on", octaves(THEME_GOES_ON, -1), 66, BOWED),
    ("strings", "top", TOP, 69, BOWED),
    ("answers", "top", TOP_ANSWERS, 60, STRUCK),
    ("vibraphone", "end", END, 57, STRUCK),
]
# The vibraphone and the electric piano of the soundfont have no overtones, so FM voices
# add a quiet partial
BARS = {"vibraphone": "bars", "answers": "bars", "electric piano": "tines"}
SOFT_KEYS = (SoftKeys(64, 66, 1.25), SoftKeys(75, 78, 1.12))

# The fan: how many sixteenths lie between two strokes, bar by bar
SIXTEENTHS = 16  # per bar
TURNING = 3
FAN = {
    "opening": [8, 6, 4, 4, TURNING, TURNING, TURNING, TURNING],
    "theme": [TURNING] * 8,
    "theme goes on": [TURNING] * 8,
    "strings": [TURNING] * 8,
    "middle": [6] * 8,
    "middle goes on": [6] * 6 + [4, 4],
    "power cut": [TURNING, TURNING, 4, 4, 6, 8, 4, TURNING],
    "last": [TURNING] * 8,
    "last goes on": [TURNING] * 8,
    "end": [TURNING, TURNING, 4, 4, 6, 6, 8],
}
BLADES = "01234321"  # the notes of the chord from the lowest one, see Band.gears()
LOWEST_BLADE = 55
FAN_HELD = 0.7  # beats

# The chords of the electric piano, by section, for bars that come in turn
Rhythm = list[Hit]
OFF_BEAT: list[Rhythm] = [
    [Hit(0, 0.3, 64), Hit(1.5, 0.3, 58), Hit(2.75, 0.5, 62)],
    [Hit(0.5, 0.3, 60), Hit(1.5, 0.3, 56), Hit(2, 0.3, 60), Hit(3.5, 0.3, 58)],
]
STOPPED: list[Rhythm] = [
    [Hit(0, 0.3, 66), Hit(1, 0.3, 62), Hit(2.5, 0.3, 62)],
    [Hit(0, 0.3, 66), Hit(2.5, 0.3, 54), Hit(3.5, 0.3, 58)],
]
CHORDS: dict[str, list[Rhythm]] = {
    "windows": STOPPED,
    "strings go on": OFF_BEAT,
    "last goes on": OFF_BEAT,
    "top": OFF_BEAT,
}
# The strings hold every chord: velocities by section
HELD = {
    "theme": 50,
    "theme goes on": 56,
    "solo goes on": 58,
    "middle": 50,
    "middle goes on": 56,
    "power cut": 56,
    "last goes on": 54,
    "top": 56,
    "end": 50,
}
# short strokes of the strings behind the solo
STABS: dict[str, list[Rhythm]] = {
    "solo": [[], [Hit(3, 0.35, 58), Hit(3.5, 0.4, 62)]],
    "last": [[Hit(3.5, 0.4, 56)], [Hit(2.5, 0.35, 54), Hit(3, 0.35, 58)]],
}
LOWEST_CHORD, LOWEST_HELD = 55, 53

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
ROLLING: list[Figure] = [
    (
        [
            Hit(0, 0.7, 92),
            Hit(0.75, 0.2, 70),
            Hit(1.5, 0.45, 84),
            Hit(2, 0.7, 88),
            Hit(3, 0.45, 80),
            Hit(3.5, 0.45, 84),
        ],
        [0, 0, 7, 12, 7, LEADING],
    ),
    (
        [
            Hit(0, 0.7, 92),
            Hit(1, 0.45, 80),
            Hit(1.75, 0.2, 74),
            Hit(2, 0.7, 88),
            Hit(3, 0.2, 76),
            Hit(3.5, 0.45, 84),
        ],
        [0, 7, 0, 0, 12, LEADING],
    ),
]
WALKING: list[Figure] = [
    (
        [Hit(beat / 2, 0.42, 90 - 10 * (beat % 2)) for beat in range(8)],
        [0, 12, 7, 12, 0, 7, 10, LEADING],
    ),
    (
        [Hit(beat / 2, 0.42, 90 - 10 * (beat % 2)) for beat in range(8)],
        [0, 0, 12, 7, 0, 12, 7, LEADING],
    ),
]
TWO_CHORDS: Figure = (
    [
        Hit(0, 0.7, 92),
        Hit(0.75, 0.2, 72),
        Hit(1.5, 0.4, 82),
        Hit(2, 0.7, 90),
        Hit(3, 0.4, 80),
        Hit(3.5, 0.45, 84),
    ],
    [0, 0, 7, 0, 7, LEADING],
)
LEITMOTIF: Figure = ([Hit(0, 1.9, 88), Hit(2, 1.9, 86)], [0, 0])
STOPS: list[Figure] = [
    ([Hit(0, 0.4, 92), Hit(1, 0.4, 86), Hit(2.5, 0.4, 86)], [0, 0, 7]),
    ([Hit(0, 0.4, 92), Hit(2.5, 0.4, 78), Hit(3.5, 0.4, 84)], [0, 7, LEADING]),
]
SLOW: list[Figure] = [
    ([Hit(0, 1.4, 86), Hit(1.5, 0.45, 74), Hit(2, 1.8, 82)], [0, 7, 0]),
    (
        [Hit(0, 1.4, 86), Hit(1.5, 0.45, 74), Hit(2, 1.3, 82), Hit(3.5, 0.45, 78)],
        [0, 7, 0, LEADING],
    ),
]
LONG: Figure = ([Hit(0, 3.6, 80)], [0])
NONE: Figure = ([], [])
IN_THEME = [*ROLLING] * 4
WITH_CHANGES = [ROLLING[0], TWO_CHORDS, *ROLLING, TWO_CHORDS, TWO_CHORDS, *ROLLING]
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 6 + [LONG, SLOW[1]],
    "theme": IN_THEME,
    "theme goes on": WITH_CHANGES,
    "windows": STOPS,
    "strings": [LEITMOTIF, LEITMOTIF, *ROLLING * 3],
    "strings go on": WITH_CHANGES,
    "solo": WALKING,
    "solo goes on": [*WALKING] * 3 + [WALKING[0], TWO_CHORDS],
    "middle": SLOW,
    "middle goes on": [*SLOW, *SLOW, TWO_CHORDS, TWO_CHORDS, *SLOW],
    "power cut": [NONE] * 7 + [SLOW[1]],
    "last": IN_THEME,
    "last goes on": [*WITH_CHANGES[:7], TWO_CHORDS],
    "top": WALKING,
    "end": [*ROLLING, *SLOW, *[NONE] * 4],
}
LOWEST_BASS = 28

# Drums in sixteenths, see score.steps()
GROOVE = {
    "kick": ["x...o...x...o...", "x...o...x..go..."],
    "snare": ["....o.......o...", "....o..g....o..."],
    "hat": ["o.g.o.g.o.g.o.gg"],
}
LIGHT = GROOVE | {"open": ["..o...o...o...o."], "hat": ["o.......o......."]}
FULL = GROOVE | {
    "open": ["..o...o...o...o."],
    "hat": ["o..go..go..go..g"],
    "tambourine": ["....o.......o..."],
}
HALF = {
    "kick": ["x.........o.....", "x......o..o....."],
    "snare": ["........o......."],
    "hat": ["o...g...o...g.g."],
}
DRUMS: Patterns = {
    "theme": GROOVE,
    "theme goes on": LIGHT,
    "windows": {
        "kick": ["x...o.....o.....", "x.........o...o."],
        "hat": ["....o.......o..."],
    },
    "strings": GROOVE,
    "strings go on": LIGHT,
    "solo": GROOVE | {"snare": [""], "tambourine": ["....o.......o..."]},
    "solo goes on": FULL,
    "middle": HALF,
    "middle goes on": HALF | {"kick": ["x...o...x...o..."]},
    "last": LIGHT,
    "last goes on": FULL,
    "top": FULL,
}
ROLL = {"snare": "....o...g.g.o.oo", "open": ""}
FILLS: Fills = {
    ("opening", 7): {"hat": "o.g.o.g.o.g.o.o.", "kick": "o...o...o......."},
    ("theme", 7): {"kick": "x...o...x.......", "snare": "....o.....g.o.o."},
    ("theme goes on", 7): ROLL,
    ("windows", 7): {"snare": "........o.g.o.oo", "kick": "x...o..........."},
    ("strings", 0): {"kick": "x.......x.......", "snare": "............o..."},
    ("strings", 1): {"kick": "x.......x.......", "snare": "............o..."},
    ("strings go on", 7): {"kick": "x...............", "open": "", "snare": ""},
    ("solo", 7): {"snare": "............o.oo"},
    ("solo goes on", 7): ROLL | {"kick": "x...o...x......."},
    ("middle goes on", 7): {"kick": "x.......o.......", "snare": "", "hat": "o......."},
    ("power cut", 7): {"hat": "o.g.o.g.o.g.o.o.", "snare": "............g.oo"},
    ("last", 7): {"snare": "....o.....g.o.o."},
    ("last goes on", 7): ROLL,
    ("top", 7): {"kick": "x...o...x.......", "tambourine": "", "open": ""},
    ("end", 0): {"kick": "x...o...x...o...", "hat": "o.g.o.g.o.g.o.g."},
    ("end", 1): {"kick": "x...o...x...o...", "hat": "o.g.o.g.o.g.o.g."},
    ("end", 2): {"kick": "o.......o.......", "hat": "g...g...g...g..."},
    ("end", 3): {"hat": "g...g..."},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=108)
    for part in ("vibraphone", "answers"):
        score.strike_harder(part, SOFT_KEYS)
    for part, section, text, velocity, touch in PLAYED:
        bar = score.sections[section]
        score.line(part, bar, text, velocity, touch)
        if part in BARS:
            score.line(BARS[part], bar, text, velocity, touch)
    band = Band(score, LEADS)
    for section, distances in FAN.items():
        for bar, blades in enumerate(fan(distances), score.sections[section]):
            band.gears("fan", bar, blades, LOWEST_BLADE, FAN_HELD)
    accompany(score, band)
    last = (len(score.bars) - 1) * BEATS
    for number in (50, 57, 64):  # D3 A3 E4 under the last note of the vibraphone
        score.note("fan", Stroke(last, 4, number, 62), 0.01)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def fan(distances: list[int]) -> list[str]:
    """The strokes of the fan in sixteenths, on through all bars."""
    patterns = []
    at = stroke = 0
    for distance in distances:
        pattern = ["."] * SIXTEENTHS
        while at < SIXTEENTHS:
            pattern[at] = BLADES[stroke % len(BLADES)]
            stroke += 1
            at += distance
        at -= SIXTEENTHS
        patterns.append("".join(pattern))
    return patterns


def accompany(score: Score, band: Band) -> None:
    """The chords of the electric piano and the strings, and the bass."""
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in CHORDS:
            rhythm = CHORDS[section][number % len(CHORDS[section])]
            band.chords("chords", bar, rhythm, LOWEST_CHORD)
        if section in HELD:
            whole = len(score.chords(bar)) == 1
            held = [Hit(0, 3.9, HELD[section]), Hit(2, 1.9, HELD[section])]
            rhythm = held[:1] if whole else held
            band.chords("held strings", bar, rhythm, LOWEST_HELD, 0)
        if section in STABS:
            rhythm = STABS[section][number % len(STABS[section])]
            band.chords("stabs", bar, rhythm, LOWEST_CHORD, 0)
        line, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, line, above, LOWEST_BASS)


def bars(sound: Instrument | FmVoice, level: float, pan: float) -> Track:
    """The vibraphone, or the partial that its samples lack."""
    ringing = echo(TEMPO, 0.3, 0.15)
    return Track(sound, level, room=0.3, low=170, pan=pan, width=0.6, echo=ringing)


def bowed(part: str, program: int, level: float, pan: float, high: float) -> Track:
    """The strings, which make way for the kick a little."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.4, duck=0.15, low=170, high=high, pan=pan)


def keys(sound: Instrument | FmVoice, level: float, pan: float) -> Track:
    """The electric piano, whose sound wanders."""
    return Track(sound, level, room=0.2, low=120, pan=pan, width=0.7, chorus=0.002)


def drum(part: str, level: float, pan: float, low: float, high: float) -> Track:
    """A drum of the kit."""
    sound = Instrument(part, 0, 110, 64, drums=True)
    return Track(sound, level, room=0.18, low=low, high=high, pan=pan)


PARTIAL = FmVoice(Operator(4, 1, Envelope(0.003, 0.18, 0.12, 0.2)), Operator(1, 0))
TINES = FmVoice(
    Operator(1, 1, Envelope(0.002, 0.4, 0.2, 0.12)),
    Operator(5, 0.8, Envelope(0.001, 0.12, 0.1, 0.1)),
)
MIX = Mix(
    tracks={
        "vibraphone": bars(sampled("vibraphone", VIBRAPHONE), -18.5, 0.05),
        "answers": bars(sampled("answers", VIBRAPHONE), -21.5, 0.25),
        "bars": bars(PARTIAL, -27, 0.08),
        "strings": bowed("strings", FAST_STRINGS, -19, -0.08, 5000),
        "second strings": bowed("second strings", FAST_STRINGS, -21.5, -0.15, 4000),
        "held strings": bowed("held strings", SLOW_STRINGS, -26.5, 0.1, 3500),
        "stabs": bowed("stabs", FAST_STRINGS, -26.5, 0.15, 3500),
        "electric piano": keys(sampled("electric piano", ELECTRIC_PIANO), -19, 0.05),
        "tines": keys(TINES, -26, 0.05),
        "fan": keys(sampled("fan", ELECTRIC_PIANO), -25.5, -0.25),
        "chords": keys(sampled("chords", ELECTRIC_PIANO), -25.5, -0.2),
        "bass": Track(sampled("bass", FINGER_BASS), -21, room=0.05, low=35, width=0.2),
        "kick": drum("kick", -24, 0, 35, 2500),
        "snare": drum("snare", -31, -0.05, 150, 5000),
        "hat": drum("hat", -35.5, 0.2, 2000, 9000),
        "open": drum("open", -36.5, 0.2, 2000, 8000),
        "tambourine": drum("tambourine", -37.5, -0.2, 2000, 8000),
    },
    gains=(
        (0, 4),
        (4, 3),
        (8, 0),
        (81, 0),
        (82, 1),
        (87, 1),
        (88, 0),
        (114, 0),
        (118, -1.5),
        (120, -3),
    ),
    room=1.7,
)

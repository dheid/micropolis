"""The capital by day "Ribbon Cutting": D major and B flat major, 100 BPM, 112 bars.

A brass band on a street parade. A new machine hall is opened: the band arrives with a
tune that keeps stepping back before it jumps, and inside a machine is running, made of
the same instruments, in sixteenths that always come a little too early. First they
take turns, and at the end the band plays its tune on top of the machine. The drums
roll and swing, and nobody marches. Bars from 1:

- 1-8 opening: the trombone far away, the saxophone answers, then tuba and drums
- 9-16 the theme on the trombone, the saxophone in its rests
- 17-24 the brass calls, the trombone answers, the bass climbs by semitones
- 25-32 the machine hall: saxophone and tuba interlock, the brass strokes against them
- 33-40 the theme of the brass, the tuba in half notes at first
- 41-56 solo of the trombone
- 57-64 B flat major: a long melody of the brass, half the beat
- 65-72 the trombone takes it over and leads it back, the machine hums along
- 73-80 the ribbon: trombone and saxophone nearly alone, everybody waits, a drum roll
- 81-88 it is cut: the theme again, thin at first
- 89-96 the theme of brass and trombone in two voices on top of the machine
- 97-104 both go on, higher, the fullest passage
- 105-112 end: the band walks away, scraps of the tune from corner to corner

The leitmotif, in D major D E F# A, hidden: the tuba in even half notes in bars 33-34
(disguise 1), syncopated over E minor in bar 41 (3) and one note in each bar of the low
trombone in bars 97-100 (2).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from bending import Saxophone
from palette import sampled
from score import Instrument, Score, SoftKeys, Touch
from studio import Mix, Track

TITLE = "Ribbon Cutting"
TEMPO = 100
SLOWEST = 76  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.08
TROMBONE, TUBA, BRASS, BARITONE = 57, 58, 61, 67  # programs
STANDARD_KIT, ROOM_KIT = 0, 8
KEYS = {"bass drum": 35, "snare": 38, "rim": 37, "pedal": 44, "cymbal": 57}

FORM = [
    ("opening", "A9sus|A9sus|Gadd6|A9sus|Em7|Eb9|D9|A9"),
    ("theme", "Dadd6|B9|Em7|A9|Dadd6|D9/F#|Gadd6 Gm6|Dadd6/A A9"),
    ("calls", "Gadd6|G#m7b5|Dadd6/A|B9|Em7|Eb9|Dadd6|A9sus A9"),
    ("machine", "D9|D9|D9|Eb9|D9|D9|Bb9|A9"),
    (
        "brass theme",
        "D Em7|D/F# A9|Gadd6|G#m7b5|Dadd6/A|B9|Em7 A9|Dadd6",
    ),
    ("solo", "Em7|A9|Dadd6|B9|Em7|Eb9|Dadd6|D9"),
    ("solo goes on", "Gadd6|G#m7b5|Dadd6/A|B9|Em7 Eb9|Dadd6|B9 Bb9|A9"),
    ("middle", "Bbmaj7|Gm7|Ebmaj7|F9sus|Dm7|Db9|Cm7|F9"),
    ("middle goes on", "Ebmaj7|Ab9|Dm7|Gm7|Cm7|F9|Em7|A9sus A9"),
    ("ribbon", "Gadd6|Gm6|Dadd6|B9|Em7|Eb9|Dadd6|A9sus"),
    ("cut", "Dadd6|B9|Em7|A9|Dadd6|D9/F#|Gadd6 Gm6|A9sus A9"),
    ("together", "Dadd6|B9|Em7|A9|Dadd6|D9/F#|Gadd6 Gm6|Dadd6/A B9"),
    ("higher", "Gadd6|A9|Bm7|D9|Gadd6 Gm6|Dadd6/A B9|Em7 Eb9|Dadd6 A9sus"),
    ("end", "Dadd6|B9|Em7|A9|Gadd6|Em7|A9sus|A9sus/D"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
F#4 .5 E4 .5 F#4 .5 A4 1 B4 .5 r 1|r .5 A4 .5 F#4 .5 D#4 1 F#4 .5 r 1
E4 .5 D4 .5 E4 .5 G4 1 B4 .5 r 1|r .5 A4 .5 G4 .5 E4 .5 C#4 .5 E4 .5 r 1
F#4 .5 E4 .5 F#4 .5 A4 1 B4 .5 r .5 C5 .5|B4 .5 A4 .5 F#4 .5 D4 1 C4 .5 r 1
B3 .5 D4 .5 G4 .5 B4 .5 Bb4 1 G4 .5 E4 .5|A4 .5 F#4 .5 E4 .5 D4 1 r 1.5"""
CALLS = """\
B4 .5 A4 .5 B4 .5 D5 1 E5 .5 r 1|r 4
D5 .5 B4 .5 A4 .5 F#4 1 A4 .5 r 1|r 4
G4 .5 F#4 .5 G4 .5 B4 1 D5 .5 r 1|r 4
A4 .5 F#4 .5 A4 .5 B4 1 D5 .5 B4 .5 F#4 .5|E4 1 G4 .5 E4 .5 C#5 .5 A4 .5 r 1"""
REPLIES = """\
r 4|r .5 D4 .5 F#4 .5 B3 .5 D4 1 r 1
r 4|r .5 D#4 .5 F#4 .5 A4 .5 B4 1 r 1
r 4|r .5 F4 .5 G4 .5 Db4 .5 Bb3 1 r 1
r 4|r 4"""
BRASS_THEME = """\
F#4 .5 E4 .5 F#4 .5 A4 1 B4 .5 r 1|r .5 A4 .5 F#4 .5 A4 .5 G4 .5 E4 .5 r 1
B4 .5 A4 .5 B4 .5 D5 1 E5 .5 r 1|r .5 D5 .5 B4 .5 G#4 1 B4 .5 r 1
A4 .5 B4 .5 A4 .5 F#4 1 D5 .5 r 1|r .5 C#5 .5 A4 .5 F#4 .5 D#4 .5 A4 .5 r 1
G4 .5 B4 .5 D5 .5 E5 .5 C#5 1 B4 .5 G4 .5|A4 .5 F#4 .5 D4 1 r 2"""
SOLO = """\
D4 .75 E4 .75 F#4 1 A4 1.5|r 1 C#5 .5 B4 .25 A4 .25 G4 .5 E4 .5 r 1
F#4 .5 F4 .25 F#4 .25 A4 1 B3 .5 D4 .5 r 1|r .5 D#4 .5 F#4 .5 A4 .5 G#4 .5 A4 1 r .5
B4 1.5 A4 .25 G4 .25 F#4 .5 D4 .5 r 1|r .5 Db4 .5 F4 .5 G4 .5 Bb4 1 G4 .5 F4 .5
F#4 1 r 1 A3 .25 B3 .25 D4 .25 E4 .25 F#4 .5 A4 .5|C5 1 A4 .5 F#4 .5 r 2"""
SOLO_GOES_ON = """\
B4 .5 r .5 B4 .5 A4 .25 G4 .25 E4 .5 D4 .5 r 1|r .5 D4 .5 F#4 .5 G#4 .5 B4 1.5 r .5
A4 .75 F#4 .25 D4 .5 A3 .5 r 1 D4 .5 F#4 .5|A4 .5 G4 .25 F#4 .25 D#4 1 r 2
E4 .5 G4 .5 B4 .5 D5 .5 Db5 1 Bb4 .5 G4 .5|A4 1.5 F#4 .5 r 2
r .5 F#4 .5 A4 .5 B4 .5 Ab4 .5 F4 .5 D4 1|C#4 .5 E4 .5 G4 .5 F#4 .5 E4 1 r 1"""
MIDDLE = """\
D5 2 C5 .5 Bb4 .5 F4 1|G4 2.5 r 1.5
Bb4 1 C5 1 D5 1 G4 1|C5 2.5 r 1.5
F5 2 D5 .5 C5 .5 A4 1|Eb5 1.5 Db5 .5 B4 1 r 1
G4 1 Bb4 1 Eb5 1 D5 1|C5 1.5 A4 .5 G4 1 r 1"""
MIDDLE_GOES_ON = """\
G4 2 F4 .5 Eb4 .5 D4 1|C4 1.5 Bb3 .5 F#4 1 r 1
F4 1 A4 2 F4 .5 D4 .5|Bb4 1.5 G4 .5 D4 1 r 1
Eb4 1 C4 1 Bb4 1.5 G4 .5|F4 1 A4 1 Eb4 1 r 1
B3 1 D4 1 G4 1.5 F#4 .5|E4 1.5 D4 .5 C#4 1 r 1"""
RIBBON = """\
B3 1 A3 1 B3 1 D4 1|E4 1.5 D4 .5 Bb3 1 r 1
r 4|r 2 D#4 1 F#4 1
G4 2 E4 1 B3 1|r 4
A3 1 B3 1 D4 1.5 r .5|r 2 r .5 D4 .5 D#4 .5 E4 .5"""
RIBBON_LOW = """\
r 4|r 4
r 1 F#3 .5 E3 .5 F#3 .5 A3 1 r .5|B2 1.5 r 2.5
r 4|r 1 F3 .5 Eb3 .5 Db3 .5 G3 1 r .5
r 4|A2 1 r 3"""
CUT = """\
F#4 .5 E4 .5 F#4 .5 A4 1 B4 .5 r 1|r .5 A4 .5 F#4 .5 D#4 1 A4 .5 r 1
E4 .5 D4 .5 E4 .5 G4 1 B4 .5 r 1|r .5 C#5 .5 A4 .5 G4 .5 E4 .5 C#4 .5 r 1
F#4 .5 E4 .5 F#4 .5 A4 1 B4 .5 r .5 C5 .5|B4 .5 A4 .5 F#4 .5 D4 1 F#4 .5 r 1
G4 .5 B4 .5 D5 .5 B4 .5 Bb4 1 G4 .5 E4 .5|D4 1 E4 .5 G4 .5 C#4 1 r 1"""
TOGETHER = """\
F#4 .5 E4 .5 F#4 .5 A4 1 B4 .5 r 1|r .5 A4 .5 F#4 .5 D#4 1 F#4 .5 r 1
E4 .5 D4 .5 E4 .5 G4 1 B4 .5 r 1|r .5 A4 .5 G4 .5 E4 .5 C#4 .5 E4 .5 r 1
F#4 .5 E4 .5 F#4 .5 A4 1 D5 .5 r .5 C5 .5|B4 .5 A4 .5 F#4 .5 D4 1 C4 .5 r 1
B3 .5 D4 .5 G4 .5 B4 .5 Bb4 1 G4 .5 E4 .5|A4 .5 F#4 .5 E4 .5 D#4 1 r 1.5"""
TOGETHER_LOW = """\
D4 .5 B3 .5 D4 .5 F#4 1 D4 .5 r 1|r .5 F#4 .5 D#4 .5 A3 1 D#4 .5 r 1
B3 .5 B3 .5 B3 .5 E4 1 G4 .5 r 1|r .5 E4 .5 C#4 .5 C#4 .5 G3 .5 C#4 .5 r 1
D4 .5 B3 .5 D4 .5 F#4 1 B4 .5 r .5 F#4 .5|F#4 .5 F#4 .5 D4 .5 A3 1 F#3 .5 r 1
G3 .5 B3 .5 D4 .5 G4 .5 E4 1 Bb3 .5 G3 .5|F#4 .5 D4 .5 B3 .5 A3 1 r 1.5"""
HIGHER = """\
B4 .5 A4 .5 B4 .5 D5 1 E5 .5 r 1|r .5 E5 .5 C#5 .5 A4 1 C#5 .5 r 1
D5 .5 C#5 .5 D5 .5 F#5 1 E5 .5 r 1|r .5 F#5 .5 D5 .5 C5 1 A4 .5 r 1
B4 .5 D5 .5 G5 .5 E5 .5 Bb4 1 G4 1|A4 .5 F#4 .5 A4 .5 D5 .5 D#5 1 B4 1
E5 .5 D5 .5 B4 .5 G4 .5 Bb4 1 G4 1|F#4 .5 A4 .5 B4 .5 D5 1 r 1.5"""
HIGHER_LOW = """\
G4 .5 D4 .5 G4 .5 B4 1 B4 .5 r 1|r .5 G4 .5 E4 .5 E4 1 G4 .5 r 1
B4 .5 A4 .5 B4 .5 D5 1 B4 .5 r 1|r .5 A4 .5 F#4 .5 F#4 1 D4 .5 r 1
G4 .5 B4 .5 B4 .5 B4 .5 E4 1 E4 1|F#4 .5 D4 .5 F#4 .5 A4 .5 A4 1 F#4 1
G4 .5 G4 .5 G4 .5 E4 .5 G4 1 Db4 1|D4 .5 F#4 .5 F#4 .5 A4 1 r 1.5"""
# the saxophone speaks in the rests of the theme
FILLED = """\
r 3 D3 .25 E3 .25 F#3 .5|r 3 B2 .5 D#3 .5
r 3 E3 .25 F#3 .25 G3 .5|r 3 C#3 .5 A2 .5
r 4|r 3 A2 .25 C3 .25 D3 .5
r 4|r 2.5 A2 .5 C#3 .5 E3 .5"""
LEADS = {
    "theme": THEME,
    "calls": CALLS,
    "brass theme": BRASS_THEME,
    "solo": SOLO,
    "solo goes on": SOLO_GOES_ON,
    "middle": MIDDLE,
    "middle goes on": MIDDLE_GOES_ON,
    "ribbon": RIBBON,
    "cut": CUT,
    "together": TOGETHER,
    "higher": HIGHER,
}

SWUNG = Touch(0.85, 4, -0.04, 0.007)
STRUCK = Touch(0.8, 3, 0, 0.006)
SUNG = Touch(0.98, 3, -0.1, 0.01)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    (
        "trombone",
        "opening",
        (
            "E4 .5 D4 .5 E4 .5 G4 1 A4 .5 r 1|r 4|D4 .5 B3 .5 D4 .5 E4 1 G4 .5 r 1|"
            "r 4|r 2 G4 .5 E4 .5 B3 1|r 2 G4 .5 F4 .5 Db4 1|"
            "r 1 A4 .5 F#4 .5 C4 1 r 1|r 2 C#4 .5 D4 .5 D#4 .5 E4 .5"
        ),
        72,
        SWUNG,
    ),
    ("trombone", "theme", THEME, 84, SWUNG),
    ("brass", "calls", CALLS, 60, STRUCK),
    ("trombone", "calls", REPLIES, 82, SWUNG),
    (
        "trombone",
        "machine",
        (
            "r 4|r 4|r 2 A3 .5 C4 .5 D4 1|r 2 G4 .5 F4 .5 Db4 1|"
            "r 4|r 2 D4 .5 F#4 .5 A4 1|r 2 Ab4 .5 F4 .5 D4 1|r 2 C#4 .5 E4 .5 G4 1"
        ),
        80,
        SWUNG,
    ),
    ("brass", "brass theme", BRASS_THEME, 61, STRUCK),
    ("bass", "brass theme", "D2 2 E2 2|F#2 2 A2 2", 88, SUNG),
    ("brass", "middle", MIDDLE, 58, SUNG),
    (
        "low trombone",
        "middle",
        (
            "F3 4|Bb3 3 r 1|G3 4|F3 2 Eb3 1 r 1|"
            "A3 4|F3 2.5 r 1.5|Bb3 2 G3 2|A3 2 Eb3 1 r 1"
        ),
        66,
        SUNG,
    ),
    ("trombone", "middle goes on", MIDDLE_GOES_ON, 80, SUNG),
    ("trombone", "ribbon", RIBBON, 74, SUNG),
    ("trombone", "cut", CUT, 84, SWUNG),
    ("brass", "together", TOGETHER, 62, STRUCK),
    ("trombone", "together", TOGETHER_LOW, 72, SWUNG),
    ("brass", "higher", HIGHER, 63, STRUCK),
    ("trombone", "higher", HIGHER_LOW, 74, SWUNG),
    (
        "low trombone",
        "higher",
        "D3 4|E3 4|F#3 4|A3 4|B3 2 Bb3 2|A3 2 A3 2|G3 2 G3 2|F#3 2 r 2",
        74,
        SUNG,
    ),
    (
        "trombone",
        "end",
        (
            "F#4 .5 E4 .5 F#4 .5 A4 1 B4 .5 r 1|r 4|r 4|r 4|"
            "B3 .5 A3 .5 B3 .5 D4 1 G4 .5 r 1|r 4|A3 .5 G3 .5 A3 .5 B3 1 E4 1.5|r 4"
        ),
        70,
        SWUNG,
    ),
    (
        "brass",
        "end",
        "r 4|r 4|E4 .5 D4 .5 E4 .5 G4 1 B4 .5 r 1|r 4|r 4|r 4|r 4|r 4",
        50,
        STRUCK,
    ),
    ("low trombone", "end", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|A3 4", 58, SUNG),
    ("held", "end", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|E4 4", 50, SUNG),
    ("trombone", "end", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|B3 4", 60, SUNG),
    ("bass", "end", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|r 2 D3 2", 76, SUNG),
]
# Lines that are breathed and slide from note to note, with the phrases that fall off:
# part, section, melody, velocity, falls
BREATHED = [
    (
        "saxophone",
        "opening",
        (
            "r 4|r 1 G3 .5 E3 .5 D3 .5 A2 1 r .5|r 4|r 1 D3 .5 B2 .5 A2 1.5 r .5|"
            "r 4|r 4|r 4|r 1 A2 .5 r 2.5"
        ),
        70,
        (),
    ),
    ("saxophone", "theme", FILLED, 74, ()),
    ("solo", "solo", SOLO, 84, (1, 5)),
    ("solo", "solo goes on", SOLO_GOES_ON, 86, (4,)),
    ("saxophone", "ribbon", RIBBON_LOW, 72, ()),
    ("saxophone", "cut", FILLED, 76, ()),
    (
        "saxophone",
        "end",
        (
            "r 4|r .5 A3 .5 F#3 .5 D#3 1 F#3 .5 r 1|r 4|r 1 G3 .5 E3 .5 C#3 1 r 1|"
            "r 4|r 1 B2 .5 D3 .5 G3 1 r 1|r 4|r 4"
        ),
        66,
        (),
    ),
]
# The samples jump by up to 5 dB between neighboring keys
EVEN = {
    "trombone": (SoftKeys(59, 60, 0.88),),
    "solo": (SoftKeys(59, 60, 0.88),),
    "bass": (SoftKeys(45, 49, 0.85), SoftKeys(33, 34, 1.12)),
    "saxophone": (SoftKeys(43, 49, 1.1), SoftKeys(53, 56, 0.93)),
}

Rhythm = list[Hit]
# The strokes of the brass, by section, for bars that come in turn
SYNCOPES: list[Rhythm] = [
    [Hit(1.5, 0.3, 56), Hit(3, 0.35, 60)],
    [Hit(0.5, 0.3, 54), Hit(2.5, 0.3, 58)],
]
ANSWERED: list[Rhythm] = [[], [Hit(1.5, 0.3, 56), Hit(3, 0.35, 60)]]
# three sixteenths after each other against the four beats
PISTONS: list[Rhythm] = [
    [Hit(0.75, 0.2, 60), Hit(1.5, 0.2, 54), Hit(2.25, 0.2, 60), Hit(3, 0.2, 54)],
    [Hit(0.75, 0.2, 60), Hit(1.5, 0.2, 54), Hit(3.75, 0.2, 62)],
]
STROKES: dict[str, list[Rhythm]] = {
    "opening": [[]] * 6 + [SYNCOPES[0], [Hit(0, 0.4, 60)]],
    "theme": SYNCOPES,
    "machine": PISTONS,
    "solo": [[]] * 4 + ANSWERED * 2,
    "solo goes on": SYNCOPES[::-1],
    "middle goes on": [[Hit(1, 0.4, 50), Hit(2.5, 0.3, 48)]],
    "cut": [[]] * 2 + ANSWERED * 3,
    "end": [SYNCOPES[1], [], [], SYNCOPES[1], [], [], [], []],
}
HELD = {"opening": 50, "middle": 48, "ribbon": 46}
HELD_BARS = {"opening": 4}  # the first ones only
LOWEST_STROKE, LOWEST_HELD = 57, 52

# The machine, see Band.gears(): the saxophone in sixteenths, which the tuba completes
TURNING = ["0--1--0-2--1--0-", "0--1--2-1--0-1--"]
IDLING = ["0-----1---0-----", "0-----1---2-----"]
GEARS = {
    "machine": TURNING,
    "brass theme": ["0--1--0-2--1----", "----1--2-1--0---"],
    "middle goes on": IDLING,
    "together": TURNING,
    "higher": TURNING[::-1],
}
LOWEST_GEAR, TURN = 45, 0.2

# The tuba: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
ROLLING = [Hit(0, 0.8, 92), Hit(1.5, 0.4, 76), Hit(2, 0.8, 86), Hit(3.5, 0.35, 76)]
PARADE: list[Figure] = [(ROLLING, [0, 0, 7, 4]), (ROLLING, [0, 7, 0, LEADING])]
TWO_CHORDS: Figure = (ROLLING, [0, 7, 0, LEADING])
WALK: list[Figure] = [
    ([Hit(beat, 0.7, 88 - 8 * (beat % 2)) for beat in range(4)], [0, 4, 7, 9]),
    ([Hit(beat, 0.7, 88 - 8 * (beat % 2)) for beat in range(4)], [0, 7, 4, LEADING]),
]
PUMP: list[Figure] = [
    (
        [Hit(0.5, 0.2, 80), Hit(1.25, 0.2, 76), Hit(2, 0.3, 90), Hit(3, 0.2, 80)],
        [0] * 4,
    ),
    ([Hit(0.5, 0.2, 80), Hit(1, 0.2, 76), Hit(2.5, 0.3, 90)], [0, 0, 7]),
]
SLOW: list[Figure] = [
    ([Hit(0, 2.3, 84), Hit(3, 0.8, 72)], [0, 7]),
    ([Hit(0, 2.3, 84), Hit(3, 0.8, 72)], [0, LEADING]),
]
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [([Hit(0, 0.8, 84), Hit(2, 0.8, 76)], [0, 7])] * 3 + [NONE],
    "theme": [*PARADE] * 3 + [TWO_CHORDS] * 2,
    "calls": PARADE,
    "machine": PUMP,
    "brass theme": [NONE, NONE, *PARADE, *PARADE, TWO_CHORDS, PARADE[1]],
    "solo": WALK,
    "solo goes on": [PARADE[0]] * 4 + [TWO_CHORDS, *PARADE, TWO_CHORDS],
    "middle": SLOW,
    "middle goes on": [*SLOW] * 3
    + [SLOW[0], ([Hit(0, 1.8, 84), Hit(2, 1.5, 76)], [0, 0])],
    "ribbon": [([Hit(0, 1.5, 66)], [0])] * 2 + [NONE] * 6,
    "cut": [NONE] * 2
    + [([Hit(0, 0.8, 84), Hit(2, 0.8, 78)], [0, 7])] * 2
    + [*PARADE, TWO_CHORDS, TWO_CHORDS],
    "together": [*PARADE] * 3 + [TWO_CHORDS] * 2,
    "higher": [*PARADE] * 2 + [TWO_CHORDS] * 4,
    "end": [
        *PARADE,
        ([Hit(0, 0.8, 80), Hit(2, 0.8, 74)], [0, 7]),
        ([Hit(0, 1, 78)], [0]),
    ]
    + [NONE] * 4,
}
LOWEST_TUBA = 33

# Drums in sixteenths, see score.steps(). The snare rolls around the accents of a clave.
SECOND_LINE = {
    "bass drum": ["x.....x...x.....", "x..o......x..o.."],
    "snare": ["o.go.go.g.x.o.g.", "o.go.go.g.x.oggg"],
    "pedal": ["....o.......o..."],
}
FULL_LINE = SECOND_LINE | {
    "bass drum": ["x.....x...x...o.", "x..o..x...x..o.."],
    "snare": ["xggxggxg.gxgxggg", "xggxggxg.gxgxgxx"],
    "pedal": ["....o...o...o..."],
}
HALL = {
    "bass drum": ["x.......x.......", "x.......x.....o."],
    "rim": ["o.g.o.g.o.g.o.g.", "o.g.o.g.o.ggo.g."],
    "snare": ["......g.....g...", "......g...g.g..."],
}
STROLL = {
    "bass drum": ["x.........o.....", "x......o........"],
    "snare": ["....g...o....g..", "....g...o..g.g.."],
    "pedal": ["....o.......o..."],
}
DRUMS: Patterns = {
    "theme": SECOND_LINE,
    "calls": SECOND_LINE | {"snare": ["x.gx.gx.g.x.x.g.", "x.gx.gx.g.x.xggg"]},
    "machine": HALL,
    "brass theme": FULL_LINE,
    "solo": {
        "bass drum": ["x.......o......."],
        "rim": ["....o.......o..g", "....o..g....o..."],
        "pedal": ["....o.......o..."],
    },
    "solo goes on": SECOND_LINE,
    "middle": STROLL,
    "middle goes on": STROLL | {"rim": ["..g...g...g...g."]},
    "cut": SECOND_LINE,
    "together": FULL_LINE,
    "higher": FULL_LINE,
}
ROLL_IN = {"snare": "x.gx.gx.gggooxxx"}
FILLS: Fills = {
    ("opening", 4): {"snare": "..g..g..g...g..."},
    ("opening", 5): {"snare": "..g..g..g...g.gg", "bass drum": "o.......o......."},
    ("opening", 6): {"snare": "o.go.go.g.o.o.g.", "bass drum": "x.....x...x....."},
    ("opening", 7): {"snare": "o...ggggggggoooo", "bass drum": "x..............."},
    ("theme", 7): ROLL_IN,
    ("calls", 0): {"cymbal": "o..............."},
    ("calls", 7): {"snare": "x.gx.gx.x.......", "bass drum": "x.....x.x......."},
    ("machine", 7): {"snare": "......g.ggggooxx"},
    ("brass theme", 0): {"cymbal": "o..............."},
    ("brass theme", 7): {"snare": "xggxggx.........", "bass drum": "x.....x........."},
    ("solo", 7): {"rim": "....o.......o.oo"},
    ("solo goes on", 7): {"snare": "o.go.go.g.o.....", "bass drum": "x.....x........."},
    ("middle goes on", 7): {"snare": "....g...o.......", "rim": ""},
    ("ribbon", 7): {"snare": "ggggggggoooo...."},
    ("cut", 0): {"cymbal": "o...............", "snare": "o.....g...g.o..."},
    ("cut", 1): {"snare": "o.....g...g.o.g."},
    ("cut", 7): ROLL_IN,
    ("together", 0): {"cymbal": "o..............."},
    ("together", 7): ROLL_IN,
    ("higher", 0): {"cymbal": "o..............."},
    ("higher", 7): {"snare": "xggxggx.........", "bass drum": "x.....x........."},
    ("end", 0): {"snare": "o.go.go.g.o.o.g.", "bass drum": "x.....x...x....."},
    ("end", 1): {"snare": "o.go.go.g.o.o...", "bass drum": "x.....o...o....."},
    ("end", 2): {"snare": "g..g..g...g.g...", "bass drum": "o.........o....."},
    ("end", 3): {"snare": "g..g..g...g.....", "bass drum": "o..............."},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1861)
    for part, keys in EVEN.items():
        score.strike_harder(part, keys)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    for part, section, text, velocity, falls in BREATHED:
        player = Saxophone(score, part)
        player.play(score.sections[section], text, velocity, falls)
    accompany(score)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The strokes and held chords of the brass, the machine and the tuba."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in STROKES:
            rhythm = STROKES[section][number % len(STROKES[section])]
            band.chords("strokes", bar, rhythm, LOWEST_STROKE)
        if section in HELD and number < HELD_BARS.get(section, len(score.bars)):
            band.chords("held", bar, [Hit(0, 3.9, HELD[section])], LOWEST_HELD)
        if section in GEARS:
            pattern = GEARS[section][number % len(GEARS[section])]
            band.gears("machine", bar, pattern, LOWEST_GEAR, TURN)
        line, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, line, above, LOWEST_TUBA)


def winds(part: str, program: int, level: float, pan: float, high: float) -> Track:
    """A player or a section of the band."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.22, low=100, high=high, pan=pan, width=0.6)


def drum(part: str, kit: int, level: float, pan: float, high: float) -> Track:
    """A drum of the soundfont."""
    sound = Instrument(part, kit, 110, 64, drums=True)
    return Track(sound, level, room=0.2, low=150, high=high, pan=pan)


MIX = Mix(
    tracks={
        "trombone": winds("trombone", TROMBONE, -18.5, 0, 5000),
        "solo": winds("solo", TROMBONE, -18.5, 0, 5000),
        "low trombone": winds("low trombone", TROMBONE, -26, 0.25, 3000),
        "brass": winds("brass", BRASS, -19.5, 0.1, 4500),
        "strokes": winds("strokes", BRASS, -25, -0.25, 4000),
        "held": winds("held", BRASS, -31, 0.2, 2500),
        "saxophone": winds("saxophone", BARITONE, -21.5, -0.15, 3500),
        "machine": winds("machine", BARITONE, -23.5, -0.3, 3000),
        "bass": Track(
            sampled("bass", TUBA), -21.5, room=0.1, low=35, high=3000, width=0.2
        ),
        "bass drum": drum("bass drum", ROOM_KIT, -24, 0, 3000)._replace(
            low=38, room=0.12
        ),
        "snare": drum("snare", STANDARD_KIT, -28, 0.08, 6500),
        "rim": drum("rim", STANDARD_KIT, -34, -0.15, 5000),
        "pedal": drum("pedal", STANDARD_KIT, -40, 0.2, 8500)._replace(low=2000),
        "cymbal": drum("cymbal", STANDARD_KIT, -37, -0.2, 6500)._replace(low=600),
    },
    gains=((0, 0.5), (8, 0), (104, 0), (108, -0.5), (110, -3.5), (112, -4)),
    room=1.3,
)

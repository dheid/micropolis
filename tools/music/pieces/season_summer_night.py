"""A night in summer "Heat Island": D major and F major, 86 BPM, 96 bars.

A slow bossa nova. The stones give back the heat of the day and nobody sleeps, so the
fan of "Cross Ventilation" runs on the lowest speed: the electric piano strikes one note
of its chord every six sixteenths, which is also the step of a bossa nova. The melodies
are those of the day, later in the bar and lower. Bars from 1:

- 1-8 opening: the fan alone, then the bass and a shaker
- 9-24 the theme, eight bars on the electric piano and eight low on the muted trumpet
- 25-32 the riff of the day as a slow talk of the two
- 33-40 the theme on the trumpet, the electric piano in its rests
- 41-56 F major: the long melody on the trumpet, then on the electric piano
- 57-64 a warm wind stops: no beat, a far trumpet, the fan turns still slower
- 65-80 the last theme on the electric piano over a long line of the trumpet, then the
  trumpet with the electric piano as second voice: the warmest part
- 81-88 both once more, one after the other, the percussion gets thin
- 89-96 end: the fan runs down

The leitmotif, in D major D E F# A, hidden: divided in bar 58, two notes low on the
electric piano and two like a bell far above, while the trumpet rests (disguise 8), and
one note in each bar of the trumpet in bars 65-68, under the theme (2).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from bending import slide_bass
from fm import Envelope, FmVoice, Operator
from palette import echo, sampled
from pieces.season_summer import MIDDLE, MIDDLE_GOES_ON, fan
from score import BEATS, Instrument, Score, Stroke, Touch, octaves
from studio import Mix, Track

TITLE = "Heat Island"
TEMPO = 86
SLOWEST = 65  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0
ELECTRIC_PIANO, MUTED_TRUMPET, FRETLESS_BASS = 4, 59, 35  # programs
KEYS = {"bongo": 61, "conga": 64, "shaker": 82}

FORM = [
    ("opening", "A9sus/D|A9sus/D|A9sus/D|Gmaj9|Gmaj9|F#m7|Em7|A9sus"),
    ("theme", "Dmaj9|Bm9|Gmaj9|Gm6|F#m7|B7b9|Em7|A9sus"),
    ("theme goes on", "Dmaj9|D9sus D9|Gmaj9|C9|F#m7 Bm7|Em7 A9sus|Dmaj9|A9sus"),
    ("talk", "Bm9|E9|Bm9|E9|Gmaj9|F#m7|Em7|A9sus"),
    ("trumpet theme", "Dmaj9|Bm7|Gmaj9|Gm6|F#m7|B7b9|Em7|A9sus"),
    ("middle", "Fmaj9|Am7/D|Bbmaj9|C9sus|Am7|Dm9|Gm9|C9"),
    ("middle goes on", "Fmaj9|F9|Bbmaj9|Bbm6|Am7 D7b9|Gm9 C9|Bbmaj9|A9sus"),
    ("no wind", "Gmaj9|Gmaj9|F#m7|F#m7|Em7|Em7|A9sus|A9sus"),
    ("last", "Dadd6|Bm9|Gmaj9|Gm6|F#m7|B7b9|Em7|A9sus"),
    ("last goes on", "Dmaj9|D9sus D9|Gmaj9|C9|F#m7 Bm7|Em7 A9sus|Dmaj9|D9"),
    ("once more", "Gmaj9|A9sus|F#m7|Bm9|Gmaj9|A9sus|Dmaj9|Em7/A"),
    ("end", "Dmaj9|Gmaj9|Em7|A9sus|Gadd6|Em7|A9sus/D|Asus/D"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 4|r 4
r 4|r 4
r 4|r 2 E5 1.5 r .5
r 4|r 2 D5 1 E5 .5 r .5"""
THEME = """\
r 1 A4 .5 C#5 .5 E5 2|r .5 D5 .5 C#5 1 A4 .5 F#4 1 r .5
r 1 B4 .5 D5 .5 F#5 2|r .5 E5 .5 D5 1 Bb4 .5 G4 1 r .5
r 1 A4 .5 C#5 .5 E5 1 C#5 1|D#5 1.5 F#5 .5 A4 1.5 r .5
r .5 B4 .5 D5 .5 G4 1 D5 .5 E5 1|B4 1.5 A4 1.5 r 1"""
THEME_GOES_ON = """\
r 1 A3 .5 C#4 .5 E4 1 F#4 1|E4 1.5 C4 .5 A3 1 r 1
r .5 D4 .5 B3 .5 F#4 1.5 A3 1|E4 1.5 D4 .5 Bb3 1 r 1
r .5 A3 .5 C#4 .5 E4 .5 D4 .5 C#4 .5 F#3 1|G3 .5 D4 .5 B3 1 D4 .5 A3 .5 G3 1
F#3 1.5 A3 .5 E4 2|D4 1.5 r 2.5"""
LAST_THEME = """\
r 1 A4 .5 C#5 .5 E5 1.5 D5 .5|C#5 1 D5 .5 C#5 .5 A4 .5 F#4 1 r .5
r 1 B4 .5 D5 .5 F#5 1.5 E5 .5|D5 .5 E5 .5 D5 1 E5 .5 G4 1 r .5
r .5 F#4 .5 A4 .5 C#5 .5 E5 1 C#5 1|D#5 .5 F#5 .5 D#5 .5 C5 .5 A4 1.5 r .5
r .5 B4 .5 D5 .5 G4 .5 F#5 .5 D5 .5 B4 1|D5 1.5 A4 1.5 r 1"""
CALLS = """\
r .5 D5 .5 F#5 .5 D5 1 C#5 .5 A4 1|B4 .5 G#4 1.5 r 2
r .5 D5 .5 F#5 .5 D5 1 E5 .5 C#5 1|D5 .5 B4 1.5 r 2
r .5 B4 .5 D5 .5 F#5 1 E5 .5 D5 1|C#5 .5 A4 1.5 r 2
r .5 B4 .5 G4 .5 D5 1 E5 .5 B4 1|D5 2 r 2"""
REPLIES = """\
r 4|r 2 G#3 .5 B3 1 r .5
r 4|r 2 B3 .5 E4 1 r .5
r 4|r 2 A3 .5 E4 1 r .5
r 4|r 2 D4 .5 E4 1 r .5"""
IN_ITS_RESTS = """\
r 4|r 4
F#5 .5 D5 .5 r 3|r 4
E5 .5 C#5 .5 r 3|r 4
r 4|r 3 D5 .5 E5 .5"""
FAR = """\
F#4 3 r 1|r 4
E4 3 r 1|r 4
D4 2 B3 1.5 r .5|r 4
r 1 A3 1 D4 1.5 r .5|r 4"""
LEITMOTIF_LOW = "r 4|D3 1 E3 1 r 2"
LEITMOTIF_HIGH = "r 4|r 2 F#5 1 A5 1"
LONG_LINE = "D4 3.5 r .5|E4 3.5 r .5|F#4 3.5 r .5|A4 3.5 r .5|E4 4|D#4 4|D4 4|D4 3 r 1"
SECOND_VOICE = """\
r 1 F#4 .5 A4 .5 C#5 2|C5 1.5 A4 .5 F#4 1 r 1
r .5 G4 .5 B4 .5 D5 1.5 B4 1|C5 1.5 Bb4 .5 G4 1 r 1
r .5 F#4 .5 A4 .5 C#5 .5 B4 .5 A4 .5 D4 1|E4 .5 G4 .5 B4 1 G4 .5 E4 .5 D4 1
A4 1.5 F#4 .5 C#5 2|A4 1.5 r 2.5"""
ONCE_MORE = """\
r 1 B4 .5 D5 .5 F#5 2|r .5 E5 1 B4 .5 D5 1 r 1
r 1 A4 .5 C#5 .5 E5 2|r .5 D5 .5 C#5 .5 A4 1.5 r 1
r 4|r 4
r 4|r 1.5 D5 .5 B4 1 r 1"""
AFTER_IT = """\
r 4|r 4
r 4|r 4
D4 1 B3 1 F#4 2|E4 2 D4 1 r 1
F#4 3 r 1|r 4"""
END = """\
r 1 A4 .5 C#5 .5 E5 1.5 r .5|r 4
r 1 G4 .5 B4 .5 D5 1.5 r .5|r 4
r 4|r 1 G4 .5 B4 .5 E5 1.5 r .5
r 4|r 4"""
LAST_CALL = """\
r 4|r 1 D4 1 B3 1.5 r .5
r 4|r 1 D4 1 E4 1.5 r .5
r 1 B3 1 D4 1.5 r .5|r 4
r 1 B3 1 A3 1.5 r .5|r 4"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "talk": CALLS,
    "trumpet theme": octaves(THEME, -1),
    "middle": octaves(MIDDLE, -1),
    "middle goes on": MIDDLE_GOES_ON,
    "no wind": FAR,
    "last": LAST_THEME,
    "last goes on": THEME_GOES_ON,
    "once more": ONCE_MORE,
    "end": END,
}

LAZY = Touch(1.05, 3, 0.04, 0.012)
BLOWN = Touch(0.97, 2, 0.03, 0.012)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("electric piano", "opening", OPENING, 52, LAZY),
    ("electric piano", "theme", THEME, 60, LAZY),
    ("trumpet", "theme goes on", THEME_GOES_ON, 56, BLOWN),
    ("electric piano", "talk", CALLS, 60, LAZY),
    ("trumpet", "talk", REPLIES, 54, BLOWN),
    ("trumpet", "trumpet theme", octaves(THEME, -1), 57, BLOWN),
    ("answers", "trumpet theme", IN_ITS_RESTS, 52, LAZY),
    ("trumpet", "middle", octaves(MIDDLE, -1), 57, BLOWN),
    ("electric piano", "middle goes on", MIDDLE_GOES_ON, 60, LAZY),
    ("far trumpet", "no wind", FAR, 52, BLOWN),
    ("answers", "no wind", LEITMOTIF_LOW, 58, LAZY),
    ("answers", "no wind", LEITMOTIF_HIGH, 48, LAZY),
    ("electric piano", "last", LAST_THEME, 62, LAZY),
    ("second trumpet", "last", LONG_LINE, 54, BLOWN),
    ("trumpet", "last goes on", THEME_GOES_ON, 59, BLOWN),
    ("answers", "last goes on", SECOND_VOICE, 58, LAZY),
    ("electric piano", "once more", ONCE_MORE, 58, LAZY),
    ("trumpet", "once more", AFTER_IT, 54, BLOWN),
    ("electric piano", "end", END, 54, LAZY),
    ("far trumpet", "end", LAST_CALL, 50, BLOWN),
]
# The electric piano of the soundfont has no overtones, so an FM voice adds a quiet one
TINED = {"electric piano", "answers"}

# The fan: how many sixteenths lie between two strokes, bar by bar
LOWEST_SPEED = 6
NEARLY_STILL = 12
FAN = {
    "opening": [8, 8, *[LOWEST_SPEED] * 6],
    "theme": [LOWEST_SPEED] * 8,
    "theme goes on": [LOWEST_SPEED] * 8,
    "talk": [LOWEST_SPEED] * 8,
    "trumpet theme": [LOWEST_SPEED] * 8,
    "middle": [LOWEST_SPEED] * 8,
    "middle goes on": [LOWEST_SPEED] * 8,
    "no wind": [8, 8, 8, 8, NEARLY_STILL, NEARLY_STILL, 8, LOWEST_SPEED],
    "last": [LOWEST_SPEED] * 8,
    "last goes on": [LOWEST_SPEED] * 8,
    "once more": [LOWEST_SPEED] * 8,
    "end": [LOWEST_SPEED, LOWEST_SPEED, 8, 8, 8, 8, NEARLY_STILL],
}
LOWEST_BLADE = 53
FAN_HELD = 1.3  # beats

# The chords of the electric piano in the steps of a bossa nova, by section
Rhythm = list[Hit]
BOSSA: list[Rhythm] = [
    [Hit(0, 0.6, 54), Hit(1.5, 0.4, 50), Hit(3, 0.6, 52)],
    [Hit(0.5, 0.6, 52), Hit(2, 0.4, 50), Hit(3.5, 0.4, 52)],
]
HELD: list[Rhythm] = [[Hit(0, 3.6, 48)]]
CHORDS: dict[str, list[Rhythm]] = {
    "trumpet theme": BOSSA,
    "middle": [[Hit(0, 1.9, 52), Hit(2, 1.8, 46)]],
    "no wind": HELD,
    "last goes on": BOSSA,
    "once more": [[], [], [], [], *BOSSA, *HELD, []],
}
LOWEST_CHORD = 53

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
SWAYING: list[Figure] = [
    ([Hit(0, 1.4, 86), Hit(1.5, 0.45, 72), Hit(2, 1.8, 82)], [0, 7, 7]),
    (
        [Hit(0, 1.4, 86), Hit(1.5, 0.45, 72), Hit(2, 1.3, 82), Hit(3.5, 0.45, 74)],
        [0, 7, 7, LEADING],
    ),
]
TWO_CHORDS: Figure = (
    [Hit(0, 1.4, 86), Hit(1.5, 0.45, 72), Hit(2, 1.3, 84), Hit(3.5, 0.45, 74)],
    [0, 7, 0, LEADING],
)
CARRYING: list[Figure] = [
    (
        [
            Hit(0, 0.9, 86),
            Hit(1.5, 0.45, 74),
            Hit(2, 0.9, 82),
            Hit(3, 0.45, 72),
            Hit(3.5, 0.45, 76),
        ],
        [0, 7, 12, 7, LEADING],
    ),
]
LONG: list[Figure] = [
    ([Hit(0, 2.8, 82), Hit(3, 0.9, 70)], [0, 7]),
    ([Hit(0, 3.6, 82)], [0]),
]
NONE: Figure = ([], [])
WITH_CHANGES = [SWAYING[0], TWO_CHORDS, *SWAYING, TWO_CHORDS, TWO_CHORDS, *SWAYING]
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [LONG[1], LONG[1], *SWAYING],
    "theme": SWAYING,
    "theme goes on": WITH_CHANGES,
    "talk": LONG,
    "trumpet theme": SWAYING,
    "middle": LONG,
    "middle goes on": [*SWAYING, *SWAYING, TWO_CHORDS, TWO_CHORDS, *SWAYING],
    "no wind": [NONE] * 4 + [LONG[1], NONE, LONG[1], SWAYING[1]],
    "last": CARRYING,
    "last goes on": WITH_CHANGES,
    "once more": [*SWAYING, *SWAYING, *LONG, *LONG],
    "end": [*LONG, *LONG, *[NONE] * 4],
}
LOWEST_BASS = 28
SLIDES = 5  # every so many notes, if they are long

# Drums in sixteenths, see score.steps()
SHAKEN = {"shaker": ["o.g.o.g.o.g.o.g."]}
BEAT = SHAKEN | {
    "bongo": ["g.....g.....g...", "....g.....g....."],
    "conga": ["........o.....g."],
}
FULL = {
    "shaker": ["oggogggoogggoggo"],
    "bongo": ["o.....o.....o...", "....o.....o....."],
    "conga": ["....g...o.....o.", "g.......o.....o."],
}
DRUMS: Patterns = {
    "theme": BEAT,
    "theme goes on": FULL,
    "talk": SHAKEN | {"conga": ["o...............", "........o.....g."]},
    "trumpet theme": BEAT,
    "middle": {"shaker": ["o...g...o...g..."], "conga": ["o.........g....."]},
    "middle goes on": BEAT,
    "last": FULL | {"conga": ["g.......o...g.o."]},
    "last goes on": FULL | {"bongo": ["o..g..o.....o..g"]},
    "once more": SHAKEN,
}
FILLS: Fills = {
    ("opening", 5): {"shaker": "g...g...g...g..."},
    ("opening", 6): {"shaker": "o.g.o.g.o.g.o.g."},
    ("opening", 7): {"shaker": "o.g.o.g.o.g.o.g.", "conga": "............g.o."},
    ("theme", 7): {"conga": "........o...g.o."},
    ("theme goes on", 7): {"bongo": "", "conga": "o..............."},
    ("trumpet theme", 7): {"shaker": "o.g.o.g.o.......", "bongo": ""},
    ("middle goes on", 7): {"shaker": "o.g.o...", "bongo": "", "conga": "o......."},
    ("no wind", 7): {"shaker": "g.g.g.g.o.g.o.g."},
    ("last", 7): {"conga": "........o...g.o."},
    ("last goes on", 7): {"bongo": "o.....o........."},
    ("once more", 6): {"shaker": "o...g...o...g..."},
    ("once more", 7): {"shaker": "g...g..."},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=86)
    for part, section, text, velocity, touch in PLAYED:
        bar = score.sections[section]
        score.line(part, bar, text, velocity, touch)
        if part in TINED:
            score.line("tines", bar, text, velocity, touch)
    band = Band(score, LEADS)
    for section, distances in FAN.items():
        for bar, blades in enumerate(fan(distances), score.sections[section]):
            band.gears("fan", bar, blades, LOWEST_BLADE, FAN_HELD)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in CHORDS:
            rhythm = CHORDS[section][number % len(CHORDS[section])]
            band.chords("chords", bar, rhythm, LOWEST_CHORD, 0.02)
        line, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, line, above, LOWEST_BASS)
    last = (len(score.bars) - 1) * BEATS
    for number in (50, 57, 64, 69):  # D3 A3 E4 A4, the only chord of the last bar
        score.note("chords", Stroke(last, 4, number, 48), 0.01)
    slide_bass(score, "bass", SLIDES)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def keys(sound: Instrument | FmVoice, level: float, pan: float) -> Track:
    """The electric piano, whose sound wanders."""
    return Track(sound, level, room=0.35, low=100, pan=pan, width=0.7, chorus=0.002)


def trumpet(part: str, level: float, room: float, high: float, pan: float) -> Track:
    """The muted trumpet, darker the farther away it is."""
    sound = sampled(part, MUTED_TRUMPET)
    ringing = echo(TEMPO, 0.3, 0.12)
    return Track(sound, level, room=room, low=150, high=high, pan=pan, echo=ringing)


def skin(part: str, level: float, pan: float, low: float, high: float) -> Track:
    """A drum of the percussion player."""
    sound = Instrument(part, 0, 110, 64, drums=True)
    return Track(sound, level, room=0.3, low=low, high=high, pan=pan)


TINES = FmVoice(
    Operator(1, 1, Envelope(0.002, 0.4, 0.2, 0.12)),
    Operator(5, 0.7, Envelope(0.001, 0.12, 0.1, 0.1)),
)
MIX = Mix(
    tracks={
        "electric piano": keys(sampled("electric piano", ELECTRIC_PIANO), -18.5, 0.05),
        "answers": keys(sampled("answers", ELECTRIC_PIANO), -23.5, 0.2),
        "tines": keys(TINES, -28, 0.08),
        "fan": keys(sampled("fan", ELECTRIC_PIANO), -27, -0.25),
        "chords": keys(sampled("chords", ELECTRIC_PIANO), -26.5, 0.2),
        "trumpet": trumpet("trumpet", -18, 0.35, 4500, -0.05),
        "second trumpet": trumpet("second trumpet", -24, 0.5, 3000, -0.2),
        "far trumpet": trumpet("far trumpet", -21.5, 0.8, 2800, -0.2),
        "bass": Track(
            sampled("bass", FRETLESS_BASS), -21, room=0.08, low=35, width=0.2
        ),
        "bongo": skin("bongo", -33, -0.25, 120, 4000),
        "conga": skin("conga", -29, 0.12, 60, 3500),
        "shaker": skin("shaker", -40, 0.22, 2000, 8000),
    },
    gains=((0, 3), (5, 1), (8, 0), (90, 0), (96, -2)),
    room=2.2,
    ring=3,
)

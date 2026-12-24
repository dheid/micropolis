"""The music for flood, tornado and quake "Return Period": A minor, 144 BPM, 84 bars.

A storm for orchestra. The return period is the number of years after which a flood
comes again; here it is over in two minutes and never lets go. Everything gallops in
triplets: the drums and the low piano run, the strings whirl up and down by semitones as
the wind does, and over them the low brass has a tune in long, heavy notes that falls
where one hopes that it rises. Bars from 1:

- 1-4 the first gust: A and E alone, already in triplets, the drums roll in
- 5-20 the storm: the theme of trombones and tuba, then with the horns above it
- 21-28 the water rises: a semitone in each bar, the trumpets call
- 29-44 the theme a fourth higher, the wind in contrary motion
- 45-52 the eye: the wind holds its breath, far strokes, the triplets go on underneath
- 53-60 the wall of the storm comes back, step by step, each stroke nearer
- 61-76 the last theme, all brass, trumpets that answer, the fullest passage
- 77-84 out: the last lightning, the wind falls, and the water stands still

The leitmotif, in A minor A B C E: low and short on the tuba in bar 47 (disguise 7), and
bright in G major, G A B D, on the horn in bars 81-82.
"""

from arrange import Fills, Motor, Patterns, motors, swell
from palette import sampled
from score import BEATS, Score, Stroke, Touch, octaves, pitch
from studio import Mix, Track
from synth import Boom, Crash, Riser, Snare, Sound, Timbre

TITLE = "Return Period"
SECONDS = (120, 180)
TEMPO = 144
SLOWEST = 96  # beats per minute at the very end
PIANO, TREMOLO, FAST_STRINGS, TROMBONE, TUBA, HORN, BRASS = 0, 44, 48, 57, 58, 60, 61
TIMPANI, TAIKO = 47, 116

THEME_ROOTS = "Am|Am|G#m|G|F#|F|E|E"
HIGHER_ROOTS = "Dm|Dm|C#m|C|B|Bb|A|A"
FORM = [
    ("gust", "Am|Am|Am|Am"),
    ("storm", f"{THEME_ROOTS}|{THEME_ROOTS}"),
    ("rising", "Am|Bbm|Bm|Cm|C#m|Dm|D#m|E"),
    ("higher", f"{HIGHER_ROOTS}|{HIGHER_ROOTS}"),
    ("eye", "Am|Am|Am|Am|Bbm|Bbm|Am|Am"),
    ("wall", "Am|Am|Bbm|Bbm|Cm|C#m|D#m|E"),
    ("last", f"{THEME_ROOTS}|{THEME_ROOTS}"),
    ("out", "Am|G#m|Am|Am|Am|Gadd6|Em7|Gadd6"),
]

# Melodies, one bar between two |, see score.melody(): heavy notes that fall
THEME = """\
A3 2 E4 1 F4 1|E4 2 C4 1 A3 1|G#3 2 D#4 1 E4 1|D4 2 B3 1 Bb3 1
A#3 2 C#4 1 E4 1|F4 2 C4 1 A3 1|G#3 2 B3 1 D4 1|F4 2 E4 2"""
HORNS = """\
C5 2 B4 1 A4 1|C5 3 r 1|B4 2 G#4 1 D#4 1|F4 3 r 1
E5 2 C#5 1 A#4 1|C5 3 r 1|B4 1 D5 1 F5 2|D5 1 B4 1 G#4 2"""
HIGHER = """\
D4 2 A4 1 Bb4 1|A4 2 F4 1 D4 1|C#4 2 G#4 1 A4 1|G4 2 E4 1 Eb4 1
D#4 2 F#4 1 A4 1|Bb4 2 F4 1 D4 1|C#4 2 E4 1 G4 1|Bb4 2 A4 2"""
HIGHER_AGAIN = """\
D4 1 A4 1 D5 1 C#5 1|D5 2 A4 1 F4 1|G#4 1 C#5 1 E5 1 D#5 1|E5 2 C5 1 G4 1
F#4 1 A4 1 D#5 1 C5 1|D5 2 Bb4 1 F4 1|E4 1 G4 1 Bb4 1 C#5 1|E5 2 C#5 2"""
LAST_WORDS = "A3 1 r 3|G#3 1 r 3|A3 1 r 1 A3 1 r 1|A3 1 r 3"
MOTIF = "A2 .5 B2 .5 C3 .5 E3 .5 r 2"
BRIGHT = "G3 1 A3 1 B3 2|D4 3.5 r .5"

HEAVY = Touch(0.96, 6, -0.04, 0.005)
SUNG = Touch(1, 3, -0.1, 0.01)
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("trombone", "storm", 0, THEME, 108, HEAVY),
    ("tuba", "storm", 0, octaves(THEME, -1), 110, HEAVY),
    ("trombone", "storm", 8, THEME, 110, HEAVY),
    ("tuba", "storm", 8, octaves(THEME, -1), 112, HEAVY),
    ("horn", "storm", 8, HORNS, 104, HEAVY),
    ("trombone", "higher", 0, HIGHER, 110, HEAVY),
    ("tuba", "higher", 0, octaves(HIGHER, -1), 112, HEAVY),
    ("brass", "higher", 0, HIGHER, 100, HEAVY),
    ("trombone", "higher", 8, octaves(HIGHER_AGAIN, -1), 110, HEAVY),
    ("tuba", "higher", 8, octaves(HIGHER, -1), 112, HEAVY),
    ("brass", "higher", 8, HIGHER_AGAIN, 106, HEAVY),
    ("horn", "higher", 8, HIGHER_AGAIN, 104, HEAVY),
    ("tuba", "eye", 2, MOTIF, 104, HEAVY),
    ("trombone", "last", 0, THEME, 112, HEAVY),
    ("tuba", "last", 0, octaves(THEME, -1), 112, HEAVY),
    ("brass", "last", 0, octaves(THEME, 1), 106, HEAVY),
    ("horn", "last", 0, HORNS, 106, HEAVY),
    ("trombone", "last", 8, THEME, 114, HEAVY),
    ("tuba", "last", 8, octaves(THEME, -1), 114, HEAVY),
    ("brass", "last", 8, HORNS, 110, HEAVY),
    ("horn", "last", 8, HORNS, 108, HEAVY),
    ("trombone", "out", 0, LAST_WORDS, 112, HEAVY),
    ("tuba", "out", 0, octaves(LAST_WORDS, -1), 112, HEAVY),
    ("horn", "out", 4, BRIGHT, 72, SUNG),
]

PLAYERS = {
    "gallop": Motor(33, (0, 12), soft=80, hard=116, held=0.75),
    "bass": Motor(33, soft=86, hard=112, held=0.8),
    "wind": Motor(57, soft=78, hard=104, held=0.95),
    "gusts": Motor(62, soft=78, hard=104, held=0.95),
    "scream": Motor(69, (0, 1, 6), soft=94, hard=106, held=1),
    "calls": Motor(64, (0, 6), soft=88, hard=110, held=0.7),
    "timpani": Motor(40, soft=84, hard=118, held=1.5),
    "taiko": Motor(38, soft=78, hard=120, drum=True),
    "boom": Motor(60, soft=88, hard=112, drum=True),
    "snare": Motor(60, soft=46, hard=104, drum=True),
    "crash": Motor(60, soft=72, hard=102, drum=True),
    "riser": Motor(60, soft=80, hard=104, held=1, drum=True),
}

# Twelve cells are triplets, twenty-four the notes of the wind, two in each of them
GALLOP = ["0! . 0 0 . 0 0! . 0 0 0 0", "0! . 0 0 . 0 0! . 0 1! 0 1"]
FIFTHS = ["0! . 0 7 . 7 0! . 0 7 . 7", "0! . 0 7 . 7 0! . 7 0! 7 0"]
STUMBLING = ["0! . 0 0 . 0 6! . 6 6 . 6", "0! . 0 0 . 0 1! . 1 6! 1 0"]
UP_AND_DOWN = [
    "0! 1 2 3 4 5 6! 7 8 9 10 11 12! 11 10 9 8 7 6! 5 4 3 2 1",
    "0! 1 3 4 6 7 9! 10 12 13 15 16 18! 16 15 13 12 10 9! 7 6 4 3 1",
]
DOWN_AND_UP = [
    "12! 11 10 9 8 7 6! 5 4 3 2 1 0! 1 2 3 4 5 6! 7 8 9 10 11",
    "18! 16 15 13 12 10 9! 7 6 4 3 1 0! 1 3 4 6 7 9! 10 12 13 15 16",
]
TURNING = ["0! 1 2 3 2 1 0! 1 2 3 2 1 3! 4 5 6 5 4 6! 7 8 9 8 7"]
SOFT_TURNING = ["0 1 2 1 0 1 2 3 2 1 2 1 0 1 2 1 0 1 3 2 1 2 1 0"]
TAIKO_RUN = [
    "0! . 0 5 . 0 0! . 0 5! 0 5",
    "0! . 0 5 . 0 0! 5 0 7! 5 0",
]
SNARE = [". . . 0! . 0 . . . 0! . 0", ". . . 0! . 0 . . 0 0! 0 0!"]
TIMPANI_RUN = ["0! . . . . . 0! . 0 0! . .", "0! . . . . . 0! . . 7! . 7"]
ROLL = " ".join(["0"] * 12 + ["0!"] * 12)
HOLD = "0:12" + " ." * 11
CUT = "0!" + " ." * 11
CALLS = ["", ". . . . . . . . . 0! 0 0!", "", "0! . . . . . . . . 0! 0 0!"]
FULL = {
    "bass": GALLOP,
    "timpani": TIMPANI_RUN,
    "taiko": TAIKO_RUN,
    "snare": SNARE,
}
PATTERNS: Patterns = {
    "gust": {"gallop": FIFTHS, "wind": ["", "", "", ""]},
    "storm": FULL | {"gallop": GALLOP, "wind": UP_AND_DOWN},
    "rising": FULL
    | {
        "gallop": STUMBLING,
        "wind": TURNING,
        "gusts": UP_AND_DOWN[1:],
        "calls": ["0! . . 0! 0 0 0! . . 3! . 6", "0! . . 0! 0 0 6! . . 3! . 0"],
    },
    "higher": FULL | {"gallop": GALLOP, "wind": UP_AND_DOWN, "gusts": DOWN_AND_UP},
    "eye": {
        "gallop": ["0 . . 0 . . 0 . . 0 . .", "0 . . 0 . . 0 . . 0 . 1"],
        "wind": SOFT_TURNING,
        "scream": [HOLD],
        "boom": ["0!", "", ". . 0! .", ""],
        "timpani": ["", ". . . . . . . . . 0 0 0"],
    },
    "wall": {
        "gallop": STUMBLING,
        "bass": GALLOP,
        "wind": TURNING,
        "gusts": ["", "", *DOWN_AND_UP * 3],
        "timpani": TIMPANI_RUN,
        "taiko": [
            "0! . . . . . 0! . . . . .",
            "0! . . 0! . . 0! . . 0! . .",
            *TAIKO_RUN * 3,
        ],
        "boom": ["0!", "0! . 0! .", "0! . 0! .", "0! . 0! ."],
        "calls": ["", "", "0! . . . . . 0! . . . . .", "0! . . . . . 0! . . 0! . ."],
    },
    "last": FULL
    | {
        "gallop": STUMBLING,
        "wind": UP_AND_DOWN,
        "gusts": DOWN_AND_UP,
        "calls": CALLS,
        "boom": ["0!", ""],
    },
    "out": {
        "gallop": [GALLOP[0], GALLOP[0], FIFTHS[0], FIFTHS[0], *[""] * 4],
        "wind": [
            DOWN_AND_UP[0],
            DOWN_AND_UP[0],
            "12! 11 10 9 8 7 6! 5 4 3 2 1 0! 1 2 1 0 1 0 1 2 1 0 1",
            "0 1 2 1 0 1 0 1 2 1 0 1 0 . . . . . . . . . . .",
            *[""] * 4,
        ],
        "taiko": [
            "0! . . . . . 0 0 0 0! 0 0",
            "0! . . . . . 0 0 0 0! 0 0",
            "0! . . . . . 0! . . . . .",
            "0! . . . . . . . . . . .",
            *[""] * 4,
        ],
        "boom": ["0!", "0!", "0! . 0! .", "0!", *[""] * 4],
    },
}
STRIKE = {"crash": "0!", "boom": "0!"}
FILLS: Fills = {
    ("gust", 0): {"riser": "0:16" + " ." * 15},
    ("gust", 2): {"taiko": ". . . . . . 0 . . 0 . 0", "wind": SOFT_TURNING[0]},
    ("gust", 3): {
        "taiko": "0 . 0 0 . 0 0! 0 0 0! 0! 0!",
        "snare": ROLL,
        "wind": UP_AND_DOWN[0],
        "riser": "0!:16" + " ." * 15,
    },
    ("storm", 0): STRIKE,
    ("storm", 4): STRIKE,
    ("storm", 7): {"snare": ROLL, "riser": "0!:4 . . ."},
    ("storm", 8): STRIKE,
    ("storm", 12): STRIKE,
    ("storm", 15): {"snare": ROLL, "riser": "0!:4 . . ."},
    ("rising", 0): STRIKE,
    ("rising", 4): STRIKE,
    ("rising", 6): {"snare": ROLL},
    ("rising", 7): {"snare": ROLL, "riser": "0!:4 . . ."},
    ("higher", 0): STRIKE,
    ("higher", 4): STRIKE,
    ("higher", 8): STRIKE,
    ("higher", 12): STRIKE,
    # everything is blown away at once before the eye
    ("higher", 15): {
        "gallop": GALLOP[1],
        "snare": ROLL,
        "taiko": "0! 0 0 0! 0 0 0! 0 0 0! 0! 0!",
    },
    ("eye", 0): STRIKE,
    ("eye", 6): {"timpani": "0 0 0 0 0 0 0 0 0 0 0 0", "riser": "0:4 . . ."},
    ("eye", 7): {"timpani": "0! 0 0 0! 0 0 0! 0 0 0! 0 0", "riser": "0!:4 . . ."},
    ("wall", 0): STRIKE,
    ("wall", 4): STRIKE,
    ("wall", 6): {"snare": ROLL, "calls": "0! . . 0! . . 0! . . 0! . 0!"},
    ("wall", 7): {
        "snare": ROLL,
        "taiko": "0! 0 0 0! 0 0 0! 0! 0! 0! 0! 0!",
        "calls": "0! . 0! 0! . 0! 0! . 0! 0! 0! 0!",
        "riser": "0!:4 . . .",
    },
    ("last", 0): STRIKE,
    ("last", 4): STRIKE,
    ("last", 7): {"snare": ROLL, "riser": "0!:4 . . ."},
    ("last", 8): STRIKE,
    ("last", 12): STRIKE,
    ("last", 15): {"snare": ROLL, "calls": "0! . 0! 0! . 0! 0! 0! 0! 0! 0! 0!"},
    ("out", 0): {"crash": "0!"},
    ("out", 2): {"crash": "0"},
}
HOWLING = {  # the lowest and the highest expression of the wind, by section
    "gust": (50, 100),
    "storm": (76, 118),
    "rising": (90, 124),
    "higher": (84, 122),
    "eye": (56, 84),
    "wall": (76, 124),
    "last": (92, 126),
    "out": (30, 96),
}
LAST_CHORD = ("G2", "D3", "G3", "B3", "D4")


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    return TEMPO - (TEMPO - SLOWEST) * max(0, min(1, (bar - bars + 5) / 4))


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=100)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    motors(score, PLAYERS, PATTERNS, FILLS)
    for name in LAST_CHORD:
        start = (len(score.bars) - 3) * BEATS
        score.note("held", Stroke(start, 12.5, pitch(name), 70), 0.01)
    eye = score.sections["eye"]
    swell(score, "scream", ((eye, 36), (eye + 4, 84), (eye + 4.2, 50), (eye + 8, 124)))
    return score


def howl() -> tuple[tuple[float, float], ...]:
    """The filter of the wind: it opens and closes with every two bars."""
    points = []
    bar = 0
    for section, chords in FORM:
        low, high = HOWLING[section]
        for first in range(bar, bar + len(chords.split("|")), 2):
            points += [(float(first), low / 90), (first + 1.3, high / 70)]
        bar += len(chords.split("|"))
    return tuple(points)


WIND = Timbre(  # strings that slur so fast that no single note is heard
    voices=(-14, -5, 5, 14),
    spread=1,
    cutoff=2100,
    sweep=1.2,
    fall=0.04,
    resonance=0.7,
    attack=0.003,
    decay=0.06,
    sustain=0.6,
    release=0.05,
)
GROWL = Timbre(
    voices=(-8, 0, 8),
    cutoff=360,
    sweep=3,
    fall=0.08,
    resonance=0.5,
    attack=0.003,
    decay=0.16,
    sustain=0.5,
    release=0.05,
    body=0.9,
)


def winds(part: str, program: int, level: float, pan: float, high: float) -> Track:
    """A section of the brass."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.3, low=40, high=high, pan=pan, width=0.6)


def drum(part: str, sound: Sound | None, level: float, program: int = 0) -> Track:
    """A drum in the middle, one of the soundfont if it has no sound."""
    found = sound or sampled(part, program)
    return Track(found, level, room=0.2, low=32, high=7500, width=0.5)


MIX = Mix(
    tracks={
        "trombone": winds("trombone", TROMBONE, -18.5, 0.05, 6000),
        "tuba": winds("tuba", TUBA, -20, -0.05, 4000),
        "horn": winds("horn", HORN, -20, 0.12, 6000),
        "brass": winds("brass", BRASS, -20.5, -0.1, 6000),
        "calls": winds("calls", BRASS, -23, 0.25, 6000),
        "wind": Track(
            WIND, -19.5, room=0.25, low=150, high=6000, pan=-0.22, opening=howl()
        ),
        "gusts": Track(
            WIND, -21.5, room=0.3, low=250, high=6000, pan=0.28, opening=howl()
        ),
        "scream": Track(sampled("scream", TREMOLO), -23, room=0.35, low=250, high=5500),
        "held": Track(sampled("held", FAST_STRINGS), -26, room=0.3, low=90, high=3000),
        "gallop": Track(
            sampled("gallop", PIANO), -19.5, room=0.12, low=35, high=6000, width=0.4
        ),
        "bass": Track(GROWL, -21.5, low=32, high=4000, width=0.2),
        "timpani": drum("timpani", None, -21, TIMPANI),
        "taiko": drum("taiko", None, -20, TAIKO),
        "boom": drum("boom", Boom(), -20.5),
        "snare": drum("snare", Snare(1.2, 7500), -24.5),
        "crash": Track(Crash(3, 8000), -32, room=0.4, low=300, high=8000),
        "riser": Track(Riser(6000), -29, room=0.3, low=200, high=6000),
    },
    gains=(
        (0, 1),
        (4, 0),
        (44, 0),
        (44.5, 3),
        (51.5, 2),
        (52, 0),
        (76, 0),
        (80, 2),
        (84, 2),
    ),
    room=2,
    ring=3,
)

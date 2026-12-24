"""The music for a fire "Response Time": E minor, 156 BPM and faster, 84 bars.

An action thriller. A figure of sixteenths never stops, its accents fall three, three
and two eighths apart, and its harsh semitones and tritones do not resolve until the
fire is out. The brass calls over it, drums drive it, and whatever is there climbs. Most
fires are heard for less than a minute, so the full force is there after six seconds.
Bars from 1:

- 1-4 the fuse: E and B alone, already in sixteenths, the drums run in
- 5-20 the chase: the theme of the brass twice, the second time over a denser figure
- 21-28 it spreads: everything climbs by a semitone in each bar
- 29-44 the theme a fourth higher, with screaming strings above it
- 45-52 smoke: no melody, a heartbeat, the figure muffled, strings that creep upwards
- 53-60 flashover: strokes that come closer and closer, faster and faster
- 61-76 the last theme in canon, the fullest and fastest passage
- 77-84 out: four last blows, then the figure burns down to one held chord

The leitmotif, in E minor E F# G B: low and short on the trombone in bar 47 (disguise
7), and bright in G major, G A B D, on the horn in bars 81-82.
"""

from arrange import Fills, Motor, Patterns, motors, swell
from palette import sampled
from score import BEATS, Instrument, Score, Stroke, Touch, octaves, pitch
from studio import Mix, Track
from synth import Boom, Crash, Hat, Kick, Riser, Snare, Sound, Timbre

TITLE = "Response Time"
SECONDS = (120, 180)
TEMPO = 156
FASTEST = 166  # beats per minute of the last theme
FASTER_FROM = 52  # bars before it hurries
SLOWEST = 104  # at the very end
PIANO, TREMOLO, FAST_STRINGS, TROMBONE, HORN, BRASS = 0, 44, 48, 57, 60, 61  # programs
TAIKO = 116

THEME_ROOTS = "Em|Em|F|B|G|F#|F|B"
HIGHER_ROOTS = "Am|Am|Bb|E|C|B|Bb|E"
FORM = [
    ("fuse", "Em|Em|Em|Em"),
    ("chase", f"{THEME_ROOTS}|{THEME_ROOTS}"),
    ("spreading", "Em|Fm|F#m|Gm|G#m|Am|A#m|Bm"),
    ("higher", f"{HIGHER_ROOTS}|{HIGHER_ROOTS}"),
    ("smoke", "Em|Em|Em|Em|Fm|Fm|F#m|F#m"),
    ("flashover", "Gm|Gm|G#m|G#m|Am|A#m|Bm|Bm"),
    ("last", f"{THEME_ROOTS}|Em|Em|F|B|G|F#|F|B"),
    ("out", "Em|F|Em|Em|Em|Gadd6|Em7|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
E4 .75 E4 .25 F4 1 E4 .5 r .5 B4 1|Bb4 1.5 A4 .25 G4 .25 F4 .5 E4 .5 r 1
F4 .75 F4 .25 G4 1 F4 .5 r .5 C5 1|B4 1.5 A4 .25 F#4 .25 D#4 1 r 1
G4 .75 G4 .25 Bb4 1 G4 .5 r .5 C#5 1|C5 1.5 Bb4 .25 A4 .25 F#4 .5 A4 .5 r 1
F4 .5 A4 .5 C5 .5 B4 .5 C5 .5 B4 .5 A4 .5 F4 .5|D#4 .5 F#4 .5 A4 .5 C5 .5 B4 1 r 1"""
THEME_AGAIN = """\
E4 .75 E4 .25 F4 1 E4 .5 r .5 B4 1|Bb4 .5 B4 .5 Bb4 .5 G4 .5 E4 1 r 1
F4 .75 F4 .25 G4 1 F4 .5 r .5 C5 1|D#5 1.5 C5 .25 B4 .25 A4 .5 F#4 .5 r 1
G4 .75 G4 .25 Bb4 1 G4 .5 r .5 D5 1|C#5 1.5 C5 .25 Bb4 .25 A4 .5 F#4 .5 r 1
C5 .5 r .25 C5 .25 B4 .5 r .25 B4 .25 A4 .5 r .25 A4 .25 G#4 .5 A4 .5|B4 2.5 r 1.5"""
HIGHER = """\
A4 .75 A4 .25 Bb4 1 A4 .5 r .5 E5 1|Eb5 1.5 D5 .25 C5 .25 Bb4 .5 A4 .5 r 1
Bb4 .75 Bb4 .25 C5 1 Bb4 .5 r .5 F5 1|E5 1.5 D5 .25 B4 .25 G#4 1 r 1
C5 .75 C5 .25 Eb5 1 C5 .5 r .5 F#5 1|F5 1.5 Eb5 .25 D5 .25 B4 .5 D5 .5 r 1
Bb4 .5 D5 .5 F5 .5 E5 .5 F5 .5 E5 .5 D5 .5 Bb4 .5|G#4 .5 B4 .5 D5 .5 F5 .5 E5 1 r 1"""
HIGHER_AGAIN = """\
A4 .75 A4 .25 Bb4 1 A4 .5 r .5 E5 1|Eb5 .5 E5 .5 Eb5 .5 C5 .5 A4 1 r 1
Bb4 .75 Bb4 .25 C5 1 Bb4 .5 r .5 F5 1|G#5 1.5 F5 .25 E5 .25 D5 .5 B4 .5 r 1
C5 .75 C5 .25 Eb5 1 C5 .5 r .5 G5 1|F#5 1.5 F5 .25 Eb5 .25 D5 .5 B4 .5 r 1
F5 .5 r .25 F5 .25 E5 .5 r .25 E5 .25 D5 .5 r .25 D5 .25 C#5 .5 D5 .5|E5 2.5 r 1.5"""
# the second voice of the last theme, half a bar later
CANON = """\
r 2 E5 .75 E5 .25 F5 1|E5 .5 r .5 B5 1 Bb5 1 G5 1
r 2 F5 .75 F5 .25 G5 1|F5 .5 r .5 C6 1 B5 1 F#5 1
r 2 G5 .75 G5 .25 Bb5 1|G5 .5 r .5 C#6 1 C6 1 A5 1
C6 .5 r .5 B5 .5 r .5 A5 .5 r .5 F5 .5 r .5|F#5 1 A5 1 B5 1 r 1"""
CANON_AGAIN = """\
r 2 E5 .75 E5 .25 F5 1|E5 .5 G5 .5 Bb5 1 B5 1 E5 1
r 2 F5 .75 F5 .25 G5 1|A5 .5 B5 .5 C6 1 B5 1 A5 1
r 2 G5 .75 G5 .25 Bb5 1|A5 .5 Bb5 .5 C#6 1 C6 1 A5 1
A5 .5 r .5 B5 .5 r .5 C6 .5 r .5 A5 .5 r .5|B5 2.5 r 1.5"""
LAST_WORDS = "E4 .5 r 3.5|F4 .5 r 3.5|E4 .5 r .5 E4 .5 r 2.5|E4 .5 r 3.5"
MOTIF = "E3 .5 F#3 .5 G3 .5 B3 .5 r 2"
BRIGHT = "G3 1 A3 1 B3 2|D4 3.5 r .5"

HIT = Touch(0.85, 6, 0, 0.004)
SCREAMED = Touch(1, 5, -0.05, 0.006)
SUNG = Touch(1, 3, -0.1, 0.01)
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("brass", "chase", 0, THEME, 98, HIT),
    ("trombone", "chase", 0, octaves(THEME, -1), 100, HIT),
    ("brass", "chase", 8, THEME_AGAIN, 102, HIT),
    ("trombone", "chase", 8, octaves(THEME_AGAIN, -1), 104, HIT),
    ("brass", "higher", 0, HIGHER, 104, HIT),
    ("trombone", "higher", 0, octaves(HIGHER, -1), 106, HIT),
    ("brass", "higher", 8, HIGHER_AGAIN, 106, HIT),
    ("trombone", "higher", 8, octaves(HIGHER_AGAIN, -1), 108, HIT),
    ("trombone", "smoke", 2, MOTIF, 96, HIT),
    ("brass", "last", 0, THEME, 106, HIT),
    ("trombone", "last", 0, octaves(THEME, -1), 108, HIT),
    ("strings", "last", 0, CANON, 108, SCREAMED),
    ("brass", "last", 8, THEME_AGAIN, 108, HIT),
    ("trombone", "last", 8, octaves(THEME_AGAIN, -1), 110, HIT),
    ("strings", "last", 8, CANON_AGAIN, 110, SCREAMED),
    ("brass", "out", 0, LAST_WORDS, 108, HIT),
    ("trombone", "out", 0, octaves(LAST_WORDS, -1), 110, HIT),
    ("horn", "out", 4, BRIGHT, 72, SUNG),
]

PLAYERS = {
    "figure": Motor(40, soft=76, hard=112, held=0.7),
    "piano": Motor(28, (0, 12), soft=78, hard=116, held=0.7),
    "bass": Motor(28, soft=88, hard=112, held=0.75),
    "stabs": Motor(52, (0, 1, 6), soft=88, hard=112, held=0.6),
    "climb": Motor(64, (0, 6), soft=88, hard=108, held=0.9),
    "scream": Motor(76, (0, 1), soft=92, hard=104, held=1),
    "see-saw": Motor(64, soft=84, hard=110, held=0.8),
    "taiko": Motor(40, soft=78, hard=118, drum=True),
    "kick": Motor(60, soft=80, hard=104, drum=True),
    "boom": Motor(60, soft=90, hard=108, drum=True),
    "snare": Motor(60, soft=44, hard=104, drum=True),
    "hat": Motor(60, soft=64, hard=100, drum=True),
    "crash": Motor(60, soft=70, hard=100, drum=True),
    "riser": Motor(60, soft=84, hard=104, held=1, drum=True),
}

# The figure in sixteenths, whose accents fall 3, 3 and 2 eighths apart
FUSE = "0! 0 0 7 0 0 0! 0 7 0 0 0 0! 0 7 0"
BURNING = [
    "0! 0 1 0 0 0 0! 0 3 0 1 0 0! 0 1 0",
    "0! 0 1 0 0 0 0! 0 6 0 5 0 3! 0 1 0",
]
DENSER = [
    "0! 12 0 1 0 12 0! 12 1 0 12 0 0! 13 0 1",
    "0! 12 0 1 0 12 0! 12 6 0 12 5 3! 12 1 0",
]
CLIMBING = [
    "0! 1 3 6 7 6 0! 1 3 6 7 9 0! 3 6 9",
    "0! 3 6 9 12 9 0! 3 6 9 12 9 0! 6 9 12",
]
MUFFLED = ["0 0 0 1 0 0 0 0 3 0 0 0 0 0 1 0", "0 0 0 1 0 0 0 0 6 0 0 0 5 0 1 0"]
BASS = ["0! . 0 . 0 . 0! . 0 . 0 . 0! . 0 0", "0! . 0 . 0 . 0! . 0 . 0 . 1! . 0 ."]
DOUBLED = ["0! . . . . . 0! . . . . . 0! . . ."]
RUNNING_TAIKO = [
    "0! . 0 5 . 0 0! . 5 0 . 0 0! . 5 5",
    "0! . 0 5 . 0 0! . 5 0 0 0 0! 5 7! 5",
]
KICKS = ["0! . . . 0! . . . 0! . . . 0! . . ."]
SNARE = [". . 0 . 0! . . 0 . 0 . . 0! . 0 0", ". . 0 . 0! . . 0 . 0 . 0 0! . 0! 0!"]
ROLL = "0 0 0 0 0 0 0 0 0! 0 0 0 0! 0 0! 0!"
FAST = "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0! 0 0 0 0! 0 0 0 0! 0 0! 0 0! 0! 0! 0!"
HATS = ["0! 0 0 0 0 0 0! 0 0 0 0 0 0! 0 0 0"]
# a semitone up and down over the second half of a theme, as insistent as an alarm
SEE_SAW = ["12! . 13 12 . 13 12! . 13 12 . 13 12! . 13 ."]
NOTHING = [""] * 8
AFTER = ["", ". . . . . . . . . . . . 0! . 0! ."]  # the stabs in the rest of the theme
LONG = "0:16 . . . . . . . . . . . . . . ."
FULL = {
    "bass": BASS,
    "taiko": RUNNING_TAIKO,
    "kick": KICKS,
    "snare": SNARE,
    "stabs": AFTER,
    "hat": HATS,
}
PATTERNS: Patterns = {
    "fuse": {"figure": [FUSE], "piano": ["", "", *DOUBLED * 2]},
    "chase": FULL
    | {"figure": BURNING, "piano": DOUBLED, "see-saw": NOTHING + SEE_SAW * 8},
    "spreading": FULL
    | {
        "figure": CLIMBING,
        "piano": DOUBLED,
        "stabs": ["0! . . . . . 0! . . . . . 0! . . ."],
        "climb": ["0! . 3 . 6 . 9! . 12 . 9 . 6! . 9 ."],
    },
    "higher": FULL
    | {"figure": DENSER, "piano": DOUBLED, "scream": ["0:16", "-1:16", "0:16", ""]},
    "smoke": {
        "figure": MUFFLED,
        "boom": ["0 . . 0! . . . . . . . . . . . ."],
        "scream": ["0:16", "0:16", "1:16", "1:16", "1:16", "2:16", "2:16", "3:16"],
        "piano": ["", "", "", "", *DOUBLED * 4],
    },
    "flashover": {
        "figure": CLIMBING[::-1],
        "piano": DOUBLED,
        "stabs": [
            "0! . . . . . . . . . . . . . . .",
            "0! . . . . . . . 0! . . . . . . .",
            "0! . . . . . 0! . . . . . 0! . . .",
            "0! . . . 0! . . . 0! . . . 0! . . .",
            "0! . . 0! . . 0! . . 0! . . 0! . 0! .",
            "0! . 0! . 0! . 0! . 0! . 0! . 0! . 0! .",
            "0! . 0! . 0! . 0! . 0! . 0! . 0! . 0! .",
            "0! . . . . . . . . . . . . . . .",
        ],
        "bass": BASS,
        "kick": KICKS,
        "taiko": RUNNING_TAIKO,
        "climb": ["0:8 . . . . . . . 1:8 . . . . . . ."],
        "snare": ["", "", "", ROLL, ROLL, FAST, FAST, ""],
    },
    "last": FULL
    | {"figure": DENSER, "piano": DOUBLED, "see-saw": NOTHING + SEE_SAW * 8},
    "out": {
        "figure": [
            FUSE,
            FUSE,
            FUSE,
            FUSE.replace("!", ""),
            "12 12 12 19 12 12 12 12 19 12 12 12 12 . . .",
        ],
        "piano": ["0! " + ". " * 15] * 4 + [""] * 4,
        "boom": ["0!", "0!", "0! . . . 0! . . .", "0!", "", "", "", ""],
        "taiko": [
            "0! . . . . . 0 0 0! . . . 0 0 0! .",
            "0! . . . . . 0 0 0! . . . 0 0 0! .",
            "0! . . . 0! . . .",
            "0! . . . . . . .",
            *[""] * 4,
        ],
    },
}
CUT = "0! . . . . . . . . . . . . . . ."
FILLS: Fills = {
    ("fuse", 1): {"riser": "0:12 . . . . . . . . . . ."},
    ("fuse", 2): {"taiko": ". . . . . . . . 0 . 0 . 0! . 0 0", "riser": ""},
    ("fuse", 3): {"taiko": ROLL, "snare": ROLL, "riser": "0!:16" + " ." * 15},
    ("chase", 0): {"crash": "0!", "boom": "0!"},
    ("chase", 7): {"snare": ROLL},
    ("chase", 8): {"crash": "0!", "boom": "0!"},
    ("chase", 15): {"snare": ROLL, "taiko": ROLL, "stabs": "", "riser": "0!:4 . . ."},
    ("spreading", 0): {"crash": "0!", "boom": "0!"},
    ("spreading", 4): {"crash": "0", "boom": "0!"},
    ("spreading", 7): {"snare": FAST, "riser": "0!:4 . . ."},
    ("higher", 0): {"crash": "0!", "boom": "0!"},
    ("higher", 7): {"snare": ROLL},
    ("higher", 8): {"crash": "0!", "boom": "0!"},
    ("higher", 15): {
        "snare": CUT,
        "taiko": CUT,
        "kick": CUT,
        "bass": CUT,
        "stabs": CUT,
    },
    ("smoke", 0): {"crash": "0!", "boom": "0!"},
    ("smoke", 6): {"boom": "0! . . 0! . . . . 0! . . 0! . . . ."},
    ("smoke", 7): {
        "boom": "0! . . 0! . . 0! . . 0! . . 0! . 0! .",
        "riser": "0!:4 . . .",
    },
    ("flashover", 0): {"crash": "0!", "boom": "0!"},
    ("flashover", 6): {"riser": "0!:4 . . ."},
    # everything stops for a moment before the last theme
    ("flashover", 7): {
        "figure": CUT,
        "piano": CUT,
        "bass": CUT,
        "kick": CUT,
        "climb": "",
        "boom": "0!",
        "taiko": "0! . . . . . . . 0! . 0! . 0! 0! 0! 0!",
        "snare": ". . . . . . . . 0! . 0! . 0! 0! 0! 0!",
    },
    ("last", 0): {"crash": "0!", "boom": "0!"},
    ("last", 4): {"crash": "0", "boom": "0!"},
    ("last", 7): {"snare": ROLL},
    ("last", 8): {"crash": "0!", "boom": "0!"},
    ("last", 12): {"crash": "0", "boom": "0!"},
    ("last", 15): {"snare": FAST, "taiko": ROLL, "stabs": ""},
    ("out", 0): {"crash": "0!"},
}
SWELLS = {  # expression at the start and the end of each two bars
    "higher": (96, 122),
    "flashover": (80, 124),
    "last": (118, 124),
}
CREEPING = (40, 118)  # the same for the whole of the smoke
LAST_CHORD = ("G2", "D3", "G3", "B3", "D4")


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: it hurries before the last theme."""
    if bar < FASTER_FROM:
        return TEMPO
    if bar < bars - 5:
        return min(FASTEST, TEMPO + (FASTEST - TEMPO) * (bar - FASTER_FROM) / 8)
    return FASTEST - (FASTEST - SLOWEST) * min(1, (bar - bars + 5) / 4)


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=112)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    motors(score, PLAYERS, PATTERNS, FILLS)
    for name in LAST_CHORD:
        start = (len(score.bars) - 3) * BEATS
        score.note("held", Stroke(start, 12.5, pitch(name), 70), 0.01)
    for section, (low, high) in SWELLS.items():
        first = score.sections[section]
        for bar in range(first, first + 8 * (1 + (section != "flashover")), 2):
            swell(score, "scream", ((bar, low), (bar + 1.9, high)))
            swell(score, "climb", ((bar, low), (bar + 1.9, high)))
    smoke = score.sections["smoke"]
    swell(score, "scream", ((smoke, CREEPING[0]), (smoke + 7.9, CREEPING[1])))
    return score


STRINGS = Timbre(  # a section that bows hard, with the attack the sampled one lacks
    voices=(-11, -4, 4, 11),
    spread=0.7,
    cutoff=2000,
    sweep=2.2,
    fall=0.05,
    resonance=0.3,
    attack=0.003,
    decay=0.09,
    sustain=0.35,
    release=0.05,
)
GROWL = Timbre(
    voices=(-8, 0, 8),
    cutoff=420,
    sweep=3.5,
    fall=0.07,
    resonance=0.6,
    attack=0.003,
    decay=0.16,
    sustain=0.5,
    release=0.05,
    body=0.9,
)
MUFFLE = (  # the filter of the figure: open, closed by the smoke, torn open again
    (0, 0.5),
    (4, 1),
    (20, 1.1),
    (28, 1.5),
    (44, 1.4),
    (44.1, 0.3),
    (52, 0.7),
    (60, 1.6),
    (76, 1.5),
    (81, 0.3),
)


def winds(part: str, program: int, level: float, pan: float, high: float) -> Track:
    """A section of the brass."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.2, low=80, high=high, pan=pan, width=0.6)


def drum(sound: Instrument | Sound, level: float, high: float) -> Track:
    """A drum in the middle."""
    return Track(sound, level, room=0.16, low=32, high=high, width=0.5)


MIX = Mix(
    tracks={
        "brass": winds("brass", BRASS, -18, 0.08, 6500),
        "trombone": winds("trombone", TROMBONE, -19.5, -0.08, 5000),
        "horn": winds("horn", HORN, -21, 0, 4000),
        "strings": Track(
            sampled("strings", FAST_STRINGS), -21.5, room=0.25, low=200, high=6000
        ),
        "scream": Track(
            sampled("scream", TREMOLO), -24.5, room=0.3, low=250, high=6000
        ),
        "climb": Track(sampled("climb", TREMOLO), -23, room=0.25, low=200, high=6000),
        "held": Track(sampled("held", FAST_STRINGS), -26, room=0.3, low=90, high=3000),
        "stabs": winds("stabs", BRASS, -22, 0.22, 5000),
        "figure": Track(
            STRINGS, -18.5, room=0.1, low=70, pan=-0.1, high=8000, opening=MUFFLE
        ),
        "see-saw": Track(STRINGS, -23, room=0.2, low=300, high=7000, pan=0.25),
        "piano": Track(
            sampled("piano", PIANO), -22.5, room=0.1, low=35, high=6000, width=0.4
        ),
        "bass": Track(GROWL, -21.5, duck=0.35, low=32, high=4000, width=0.2),
        "taiko": drum(sampled("taiko", TAIKO), -20.5, 6000),
        "kick": drum(Kick(0.8, 0.14), -23, 7000),
        "boom": drum(Boom(), -21, 4000),
        "snare": drum(Snare(1.3, 8000), -24.5, 8000),
        "hat": Track(Hat(0.02, 10_000), -35, low=3000, high=10_000, pan=0.15),
        "crash": Track(Crash(2.4, 8000), -33, room=0.3, low=400, high=8000),
        "riser": Track(Riser(6000), -31, room=0.2, low=300, high=6000),
    },
    gains=((0, 1), (4, 0), (44, 0), (44.5, 2.5), (52, 0), (76, 0), (80, 2), (84, 2)),
    room=1.4,
    return_after=0.2,
)

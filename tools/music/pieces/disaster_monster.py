"""The music for the monster "Nonconforming Use": G minor, 150 BPM and faster, 76 bars.

A monster film without the wink. Something very large tramples through the city: one
harsh chord is struck again and again in eighths, and its accents never fall where one
waits for them, because the steps go in fives, five, five and six beats in every four
bars. Tuba, trombone and baritone saxophone snarl a tune of tritones and semitones that
slides down at its ends, and the strings run away above it. Bars from 1:

- 1-4 it comes: G and D alone, four steps, each one nearer, the ground trembles
- 5-20 the trampling: the tune twice, the second time with the trumpets
- 21-28 everybody runs: strings in sixteenths that climb, short cries of the brass
- 29-44 the tune a third higher, against a second voice that goes the other way
- 45-52 hiding: it stands still and breathes, a heartbeat, a sniff, a creeping line
- 53-68 it has found you: the last tune, the fullest passage, steps on every second beat
- 69-76 out: three last steps, then they go away

The leitmotif, in G minor G A Bb D: low and short on the tuba in bar 48 (disguise 7),
and bright in G major, G A B D, on the horn in bars 73-74.
"""

from arrange import Fills, Motor, Patterns, motors, swell
from palette import sampled
from score import BEATS, SHARP_NAMES, Score, Stroke, Touch, melody, octaves, pitch
from studio import Mix, Track
from synth import Boom, Crash, Hat, Riser, Snare, Sound, Timbre

TITLE = "Nonconforming Use"
SECONDS = (120, 180)
TEMPO = 150
FASTEST = 160  # beats per minute of the last tune
FASTER_FROM = 52  # bars before it does
SLOWEST = 96  # at the very end
PIANO, TREMOLO, FAST_STRINGS, TROMBONE, TUBA, HORN, BRASS = 0, 44, 48, 57, 58, 60, 61
TAIKO, BARITONE = 116, 67

TUNE_ROOTS = "Gm|Gm|Gm|Ab|Gm|Gm|C#|D"
HIGHER_ROOTS = "Bbm|Bbm|Bbm|B|Bbm|Bbm|E|F"
FORM = [
    ("coming", "Gm|Gm|Gm|Gm"),
    ("trampling", f"{TUNE_ROOTS}|{TUNE_ROOTS}"),
    ("running", "Gm|G#m|Am|A#m|Bm|Cm|C#m|D"),
    ("higher", f"{HIGHER_ROOTS}|{HIGHER_ROOTS}"),
    ("hiding", "Gm|Gm|Gm|Gm|G#m|G#m|Am|D"),
    ("found", f"{TUNE_ROOTS}|{TUNE_ROOTS}"),
    ("out", "Gm|Ab|Gm|Gm|Gadd6|Gadd6|Em7|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
TUNE = """\
G2 1 C#3 1.5 D3 .5 Ab2 1|G2 1.5 r .5 G2 .5 Ab2 .5 Bb2 .5 C#3 .5
D3 1 G3 1.5 F#3 .5 C#3 1|Eb3 2 D3 .5 C3 .5 Ab2 1
G2 1 C#3 1.5 D3 .5 Ab2 1|G2 1.5 r .5 Bb2 .5 C#3 .5 E3 .5 G3 .5
G#3 1 F3 .5 G#3 .5 B3 2|A3 1 F#3 .5 Eb3 .5 D3 1 r 1"""
TUNE_AGAIN = """\
G2 1 C#3 1.5 D3 .5 Ab2 1|G2 1 G2 .5 Ab2 .5 Bb2 .5 C#3 .5 D3 .5 E3 .5
G3 1 C#4 1.5 C4 .5 F#3 1|Ab3 2 Eb3 .5 D3 .5 C3 1
G2 1 C#3 1.5 D3 .5 Ab2 1|G2 1 Bb2 .5 C#3 .5 E3 .5 G3 .5 Bb3 .5 C#4 .5
B3 1 G#3 .5 B3 .5 D4 2|C4 1 A3 .5 F#3 .5 D3 1 r 1"""
# the second voice goes up where the tune goes down
AGAINST = """\
F4 2 E4 2|C#4 1 r 1 F4 1 E4 1|C#4 2 E4 1 G4 1|F#4 2 B4 2
F4 2 E4 2|G4 1 r 1 E4 1 C#4 1|E4 1 G#4 1 B4 2|A4 1 C5 1 Eb5 1 r 1"""
AGAINST_LAST = octaves(
    """\
D3 2 C#3 2|Bb2 1 r 1 D3 1 C#3 1|Bb2 2 C#3 1 E3 1|Eb3 2 Ab3 2
D3 2 C#3 2|E3 1 r 1 C#3 1 Bb2 1|C#3 1 F3 1 G#3 2|F#3 1 A3 1 C4 1 r 1""",
    2,
)
HIGHER_BY = 3  # semitones
LAST_WORDS = "G2 1 r 3|Ab2 1 r 3|G2 1 r 3|r 4"
CREEP = "r 4|r 1 D3 .5 C#3 .5 C3 .5 B2 .5 r 1|r 4|r 4|r 1 Eb3 .5 D3 .5 C#3 .5 C3 .5 r 1"
MOTIF = "G2 .5 A2 .5 Bb2 .5 D3 .5 r 2"
BRIGHT = "G3 1 A3 1 B3 2|D4 3.5 r .5"

STAMPED = Touch(0.92, 7, 0, 0.005)
SUNG = Touch(1, 3, -0.1, 0.01)


def raised(text: str, by: int) -> str:
    """The melody that many semitones higher."""
    bars: dict[int, list[str]] = {}
    for bar, _, name, length in melody(text):
        moved = name
        if name != "r":
            number = pitch(name) + by
            moved = SHARP_NAMES[number % 12] + str(number // 12 - 1)
        bars.setdefault(bar, []).append(f"{moved} {length:g}")
    return "|".join(" ".join(bar) for bar in bars.values())


HIGHER = raised(TUNE, HIGHER_BY)
HIGHER_AGAIN = raised(TUNE_AGAIN, HIGHER_BY)
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("snarl", "trampling", 0, TUNE, 112, STAMPED),
    ("trombone", "trampling", 0, octaves(TUNE, 1), 110, STAMPED),
    ("snarl", "trampling", 8, TUNE_AGAIN, 114, STAMPED),
    ("trombone", "trampling", 8, octaves(TUNE_AGAIN, 1), 112, STAMPED),
    ("brass", "trampling", 8, octaves(TUNE_AGAIN, 1), 104, STAMPED),
    ("snarl", "higher", 0, HIGHER, 114, STAMPED),
    ("trombone", "higher", 0, octaves(HIGHER, 1), 112, STAMPED),
    ("brass", "higher", 0, AGAINST, 106, STAMPED),
    ("snarl", "higher", 8, HIGHER_AGAIN, 114, STAMPED),
    ("trombone", "higher", 8, octaves(HIGHER_AGAIN, 1), 114, STAMPED),
    ("brass", "higher", 8, octaves(HIGHER_AGAIN, 1), 108, STAMPED),
    ("snarl", "hiding", 0, CREEP, 92, STAMPED),
    ("tuba", "hiding", 3, MOTIF, 104, STAMPED),
    ("snarl", "found", 0, TUNE, 116, STAMPED),
    ("trombone", "found", 0, octaves(TUNE, 1), 114, STAMPED),
    ("brass", "found", 0, AGAINST_LAST, 110, STAMPED),
    ("snarl", "found", 8, TUNE_AGAIN, 116, STAMPED),
    ("trombone", "found", 8, octaves(TUNE_AGAIN, 1), 116, STAMPED),
    ("brass", "found", 8, octaves(TUNE_AGAIN, 1), 112, STAMPED),
    ("snarl", "out", 0, LAST_WORDS, 114, STAMPED),
    ("trombone", "out", 0, octaves(LAST_WORDS, 1), 112, STAMPED),
    ("horn", "out", 4, BRIGHT, 72, SUNG),
]
# Long notes that slide down at their end, as if it growled: part, section, bars
SLIDING = (
    ("trombone", "trampling", (3, 11)),
    ("trombone", "higher", (3, 11)),
    ("trombone", "found", (3, 11)),
    ("snarl", "trampling", (3, 11)),
    ("snarl", "higher", (3, 11)),
    ("snarl", "found", (3, 11)),
)
DEEPEST = -8191  # of the pitch wheel, two semitones
SLIDE = 1.9  # beats after the start of the bar, where such a note ends
SLIDE_STEPS = 12

PLAYERS = {
    # the harsh chord: a minor triad with a tritone and a semitone in it
    "chord": Motor(43, (0, 6, 11, 13), soft=74, hard=118, held=0.6),
    "piano": Motor(31, (0, 1, 12), soft=78, hard=120, held=0.6),
    "bass": Motor(31, soft=84, hard=114, held=0.75),
    "tuba": Motor(31, soft=100, hard=118, held=0.9),
    "chase": Motor(55, soft=78, hard=106, held=0.8),
    "cries": Motor(62, (0, 1, 6), soft=94, hard=114, held=0.7),
    "scream": Motor(74, (0, 1), soft=94, hard=106, held=1),
    "step": Motor(60, soft=96, hard=118, drum=True),
    "taiko": Motor(36, soft=78, hard=120, drum=True),
    "snare": Motor(60, soft=46, hard=104, drum=True),
    "hat": Motor(60, soft=64, hard=100, drum=True),
    "crash": Motor(60, soft=72, hard=102, drum=True),
    "riser": Motor(60, soft=80, hard=104, held=1, drum=True),
}

# The chord in eighths, whose accents come after 3, 2, 3, 4, 2, 3, 3, 2 ... eighths
STRUCK = [
    "0! 0 0 0! 0 0! 0 0",
    "0! 0 0 0 0! 0 0! 0",
    "0 0! 0 0 0! 0 0! 0",
    "0! 0 0! 0 0 0! 0! 0",
]
STRUCK_AGAIN = [
    "0! 0 0! 0 0 0! 0 0",
    "0! 0 0 0! 0 0 0! 0!",
    "0 0! 0 0! 0 0 0! 0",
    "0! 0! 0 0 0! 0 0! 0!",
]
# Five, five and six beats in four bars
STEPS = ["0! . . .", ". 0! . .", ". . 0! .", ". . . ."]
STEPS_NEARER = ["0! . 0 .", ". 0! . 0", ". 0 0! .", "0! . 0! 0"]
STEPS_ON_EVERY_SECOND = ["0! . 0! ."]
TREMBLING = [
    "0! . . 0 0 . 0! . . 0 0! . 0 0 5 5",
    "0! . . 0 0 . 0 . 0! . . 0 0! . 5 5",
    "0 . 0! . . 0 0 . 0! . . 0 0! . 5 7",
    "0! . . 0 0! . 0 . 0 5 0! . 0! 5 7! 7",
]
MOTOR = ["0! . 0 0 0 . 0 0 0! . 0 0 0 . 1! 0", "0! . 0 0 0 . 0 0 1! . 0 0 6! . 1 0"]
FLEEING = [
    "0! 1 3 4 6 4 3 1 3! 4 6 7 9 7 6 4",
    "0! 1 3 4 6 7 9 10 12! 10 9 7 6 4 3 1",
]
HURRYING = ["0! 1 0 1 3 1 0 1 6! 4 3 1 3 1 0 1", "0! 1 0 1 3 1 0 1 6! 7 6 4 3 4 3 1"]
SNARE = [". . 0 . 0! . . 0 . 0 . . 0! . . 0", ". . 0 . 0! . . 0 . 0 . . 0! . 0! 0"]
ROLL = "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0! 0 0 0 0! 0 0 0 0! 0 0! 0 0! 0! 0! 0!"
HATS = ["0! 0 0 0! 0 0 0! 0 0! 0 0 0! 0 0 0! 0"]
HOLD = "0:8 . . . . . . ."
CUT = "0! . . . . . . ."
FULL = {"bass": MOTOR, "taiko": TREMBLING, "snare": SNARE, "hat": HATS}
PATTERNS: Patterns = {
    "coming": {
        "bass": ["7 . 7 0 7 . 7 0 7 . 7 0 7 . 7 0"],
        "step": ["0", "0 . 0 .", "0! . 0! .", "0! 0! 0! 0!"],
    },
    "trampling": FULL | {"chord": STRUCK, "piano": STRUCK, "step": STEPS},
    "running": FULL
    | {
        "piano": STRUCK_AGAIN,
        "chase": FLEEING,
        "cries": [
            "0! . . . . . . .",
            ". . 0! . . . . .",
            ". . . . 0! . . 0!",
            "0! . 0! . . 0! . .",
        ],
        "step": STEPS_NEARER,
    },
    "higher": FULL
    | {
        "chord": STRUCK_AGAIN,
        "piano": STRUCK_AGAIN,
        "chase": HURRYING,
        "step": STEPS_NEARER,
    },
    "hiding": {
        "scream": [HOLD],
        "bass": ["0 . . . 0 . . . 0 . . . 0 . . .", "0 . . . 0 . . . 0 . . . 0 . 1 0"],
        "step": ["0 . . 0! . . . . . . . . . . . ."],
        "chase": ["", "", "", "", "0 . 0 . 1 . 0 . 0 . 0 . 1 . 0 ."],
    },
    "found": FULL
    | {
        "chord": STRUCK,
        "piano": STRUCK,
        "chase": FLEEING,
        "step": STEPS_ON_EVERY_SECOND,
        "cries": ["", "", "", ". . . . 0! . 0! 0!"],
    },
    "out": {
        "chord": [CUT, CUT, CUT, *[""] * 5],
        "piano": [CUT, CUT, CUT, *[""] * 5],
        "step": ["0!", "0!", "0!", "0 . . .", *[""] * 4],
        "taiko": [
            "0! . . . . . . . 0 . 0 . 0! . 0 0",
            "0! . . . . . . . 0 . 0 . 0! . 0 0",
            "0! . . . . . . . . . . . . . . .",
            "",
            *[""] * 4,
        ],
        "bass": [
            *["7 . 7 0 7 . 7 0 7 . 7 0 7 . 7 0"] * 3,
            "7 . 0 . 7 . . . 0 . . . . . . .",
            *[""] * 4,
        ],
    },
}
STRIKE = {"crash": "0!"}
FILLS: Fills = {
    ("coming", 0): {"riser": "0:16" + " ." * 15},
    ("coming", 2): {"taiko": ". . . . 0 . 0 0 0! . 0 0 0! . 0 0"},
    ("coming", 3): {"taiko": TREMBLING[3], "snare": ROLL, "riser": "0!:4 . . ."},
    ("trampling", 0): STRIKE,
    ("trampling", 7): {"snare": ROLL},
    ("trampling", 8): STRIKE,
    ("trampling", 15): {"snare": ROLL, "riser": "0!:4 . . ."},
    ("running", 0): STRIKE,
    ("running", 4): STRIKE,
    ("running", 7): {
        "snare": ROLL,
        "cries": "0! . 0! . 0! . 0! 0!",
        "riser": "0!:4 . . .",
    },
    ("higher", 0): STRIKE,
    ("higher", 7): {"snare": ROLL},
    ("higher", 8): STRIKE,
    # it stops in the middle of a step
    ("higher", 15): {
        "chord": "0! 0! . . . . . .",
        "piano": "0! 0! . . . . . .",
        "chase": "0! 1 3 4 6 7 9 10 12! . . . . . . .",
        "bass": "0! . 0! . . . . . . . . . . . . .",
        "taiko": "0! . 0! . . . . . . . . . . . . .",
        "snare": "0! . 0! . . . . . . . . . . . . .",
        "hat": "0! . 0! . . . . . . . . . . . . .",
        "step": "0! . . .",
    },
    ("hiding", 6): {"step": "0! . . 0! . . . . 0! . . 0! . . . ."},
    ("hiding", 7): {
        "step": "0! . . 0! . . 0! . . 0! . . 0! . 0! .",
        "snare": ROLL,
        "taiko": "0 0 0 0 0 0 0 0 0! 0 0! 0 0! 0! 0! 0!",
        "riser": "0!:4 . . .",
    },
    ("found", 0): STRIKE,
    ("found", 4): STRIKE,
    ("found", 7): {"snare": ROLL, "riser": "0!:4 . . ."},
    ("found", 8): STRIKE,
    ("found", 12): STRIKE,
    ("found", 15): {
        "snare": ROLL,
        "step": "0! 0! 0! 0!",
        "cries": "0! . 0! . 0! 0! 0! 0!",
    },
    ("out", 0): STRIKE,
    ("out", 1): STRIKE,
}
LAST_CHORD = ("G2", "D3", "G3", "B3", "D4")


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: it gets faster once it has found you."""
    if bar < FASTER_FROM:
        return TEMPO
    if bar < bars - 5:
        return min(FASTEST, TEMPO + (FASTEST - TEMPO) * (bar - FASTER_FROM) / 8)
    return FASTEST - (FASTEST - SLOWEST) * min(1, (bar - bars + 5) / 4)


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=1954)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    motors(score, PLAYERS, PATTERNS, FILLS)
    for part, section, bars in SLIDING:
        for bar in bars:
            _slide(score, part, (score.sections[section] + bar) * BEATS)
    for name in LAST_CHORD:
        start = (len(score.bars) - 3) * BEATS
        score.note("held", Stroke(start, 12.5, pitch(name), 70), 0.01)
    hiding = score.sections["hiding"]
    breath = [(hiding + at, level) for at, level in BREATHING]
    swell(score, "scream", breath)
    return score


BREATHING = (  # bar and expression of the strings, while it stands still
    (0, 40),
    (1, 84),
    (2, 46),
    (3, 92),
    (4, 50),
    (5, 100),
    (6, 60),
    (7.9, 126),
)


def _slide(score: Score, part: str, beat: float) -> None:
    """The first note of a bar falls at its end and the next one is in tune again."""
    for number in range(SLIDE_STEPS + 1):
        way = number / SLIDE_STEPS
        at = score.seconds(beat + SLIDE * (0.55 + 0.45 * way))
        score.bend(part, at, DEEPEST * way**2)
    score.bend(part, score.seconds(beat + SLIDE + 0.06), 0)


STRINGS = Timbre(  # a section that bows hard, with the attack the sampled one lacks
    voices=(-11, -4, 4, 11),
    spread=0.8,
    cutoff=1700,
    sweep=2.2,
    fall=0.05,
    resonance=0.3,
    attack=0.003,
    decay=0.09,
    sustain=0.4,
    release=0.05,
)
CHOPPED = STRINGS._replace(cutoff=1700, decay=0.11, sustain=0.25)
GROWL = Timbre(
    voices=(-10, 0, 10),
    cutoff=340,
    sweep=4,
    fall=0.09,
    resonance=0.8,
    attack=0.003,
    decay=0.16,
    sustain=0.5,
    release=0.05,
    body=0.9,
)


def winds(part: str, program: int, level: float, pan: float, high: float) -> Track:
    """A section of the winds."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.22, low=40, high=high, pan=pan, width=0.6)


def drum(sound: Sound, level: float, high: float) -> Track:
    """A drum in the middle."""
    return Track(sound, level, room=0.2, low=30, high=high, width=0.5)


MIX = Mix(
    tracks={
        "snarl": winds("snarl", BARITONE, -18.5, -0.05, 6000),
        "trombone": winds("trombone", TROMBONE, -18.5, 0.08, 6000),
        "brass": winds("brass", BRASS, -20, 0, 6000),
        "tuba": winds("tuba", TUBA, -21, 0, 4000),
        "horn": winds("horn", HORN, -21, 0, 4000),
        "cries": winds("cries", BRASS, -22, 0.2, 6000),
        "chord": Track(CHOPPED, -18.5, room=0.12, low=90, high=6000, pan=-0.15),
        "chase": Track(STRINGS, -20, room=0.15, low=200, high=7000, pan=0.2),
        "scream": Track(sampled("scream", TREMOLO), -23, room=0.3, low=250, high=6000),
        "held": Track(sampled("held", FAST_STRINGS), -26, room=0.3, low=90, high=3000),
        "piano": Track(
            sampled("piano", PIANO), -20, room=0.1, low=30, high=6000, width=0.4
        ),
        "bass": Track(GROWL, -22, low=32, high=4000, width=0.2),
        "step": drum(Boom(40, 0.24, 0.15, 0.3), -18.5, 5000),
        "taiko": Track(
            sampled("taiko", TAIKO), -21, room=0.2, low=32, high=6000, width=0.5
        ),
        "snare": drum(Snare(1.2, 7500), -24.5, 7500),
        "hat": Track(Hat(0.025, 9000), -35.5, low=2500, high=9000, pan=-0.15),
        "crash": Track(Crash(2.6, 8000), -33, room=0.3, low=400, high=8000),
        "riser": Track(Riser(6000), -31, room=0.2, low=300, high=6000),
    },
    gains=((0, 0), (4, 0), (44, 0), (44.5, 1), (52, 0), (68, 0), (72, 2), (76, 2)),
    room=1.6,
    ring=3,
)

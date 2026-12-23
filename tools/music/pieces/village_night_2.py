"""The second night of the village "Standing Order": G major and C major, 84 BPM.

Mallet minimalism, 96 bars. The plant runs on alone. A low figure of the marimba keeps
its place, and a call of three notes above it comes half a beat later in every bar. Its
notes stay, only its place and the chords below move. Each round goes further, until the
call has gone once around the bar and strikes together with the figure. Bars from 1:

- 1-8 opening: the low figure, then the first round of the call, four bars
- 9-16 the strings sing the theme, the call fills their rests with two notes
- 17-24 the second round, six bars; the leitmotif between the marimba and the xylophone
- 25-32 the strings go on, higher, and turn to C major
- 33-48 C major: the strings carry a long song over a marimba pattern of 7 eighths; from
  bar 41 a xylophone pattern of 5 starts with it, and both drift apart
- 49-56 a breath: single notes of the marimba over held strings
- 57-64 the third round, a whole circle, at first without strings
- 65-72 the call and the figure strike together, the theme with a second voice: the
  warmest moment
- 73-80 the song of the middle part in G major, now on the marimba
- 81-88 the strings say goodbye, the call goes its first way again
- 89-96 end: the marimba runs on alone and comes to rest

The leitmotif G A B D, hidden: divided between the low marimba in bar 23 and the
xylophone in bar 24 (disguise 8), and backwards, one long note in each bar of the inner
strings, in bars 85-88 (6).
"""

from typing import NamedTuple

from palette import sampled
from score import BEATS, Score, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Standing Order"
TEMPO = 84
SLOWEST = 63  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
MARIMBA, XYLOPHONE, SLOW_STRINGS = 12, 13, 49  # programs

FORM = [
    ("opening", "Gadd6|Gadd6|Gadd6|Gadd6|Em7|Cmaj9|Am7|Gadd6"),
    ("theme", "Gadd6/B|Cmaj9|Am7|D9sus|Em7|Cmaj9|Am7|D9sus"),
    ("second round", "Em7|Cmaj9|Gadd6/B|Am7|Em7|Cmaj9|Gadd6|D9sus"),
    ("going on", "Em7|Bm7|Cmaj9|Gadd6/B|Am7|Em7|Cmaj9|G9sus"),
    ("middle", "Cmaj9|Fmaj9|Bbmaj9|Am7|Dm7|Em7|Fmaj9|G9sus"),
    ("two patterns", "Cmaj9|Am7|Fmaj9|Cadd6/E|Dm7|Bbmaj9|Am7|G9sus"),
    ("breath", "Fmaj9|Fmaj9|Cmaj9/E|Cmaj9/E|Dm7|Am7|Em7|D9sus"),
    ("third round", "Gadd6|Em7|Cmaj9|Gadd6/B|Am7|Cmaj9|Em7|Dadd6"),
    ("together", "Gadd6|Cmaj9|Am7|D9sus|Em7|Cmaj9|Am7|Gadd6"),
    ("marimba song", "Gadd6|Cmaj9|Fmaj9|Em7|Am7|Bm7|Cmaj9|D9sus"),
    ("goodbye", "Gadd6/B|Cmaj9|Am7|Em7|Gadd6|Em7|Dadd6|Gadd6"),
    ("end", "Gadd6|Gadd6|Em7|Cmaj9|Gadd6|Gadd6|Gadd6|Gadd6"),
]

# The figure that keeps its place, one bar between two |, see score.melody()
LOW = {
    "opening": """\
G3 1.5 D4 1.5 B3 1|G3 1.5 E4 2.5|G3 1.5 D4 1.5 B3 1|G3 1.5 E4 2.5
E3 1.5 B3 1.5 G3 1|C3 1.5 G3 1.5 E4 1|A2 1.5 E3 2.5|G3 1.5 D4 2.5""",
    "theme": """\
B2 1.5 G3 1.5 D4 1|C3 1.5 G3 2.5|A2 1.5 E3 1.5 C4 1|D3 1.5 A3 2.5
E3 1.5 B3 1.5 G3 1|C3 1.5 G3 2.5|A2 1.5 E3 1.5 G3 1|D3 1.5 A3 2.5""",
    "second round": """\
E3 1.5 B3 1.5 G3 1|C3 1.5 G3 1.5 E4 1|B2 1.5 G3 1.5 D4 1|A2 1.5 E3 1.5 G3 1
E3 1.5 B3 1.5 D4 1|C3 1.5 G3 2.5|G2 1.5 A2 2.5|D3 1.5 A3 2.5""",
    "going on": """\
E3 1.5 B3 2.5|B2 1.5 F#3 1.5 D4 1|C3 1.5 G3 1.5 E4 1|B2 1.5 G3 2.5
A2 1.5 E3 1.5 G3 1|E3 1.5 B3 2.5|C3 1.5 G3 1.5 E4 1|G2 1.5 D3 1.5 F3 1""",
    "middle": """\
C3 3 r 1|F3 3 r 1|Bb2 3 r 1|A2 3 r 1
D3 3 r 1|E3 3 r 1|F3 3 r 1|G2 1.5 D3 2.5""",
    "two patterns": """\
C3 1.5 G3 2.5|A2 1.5 E3 2.5|F2 1.5 C3 2.5|E3 1.5 G3 2.5
D3 1.5 A3 2.5|Bb2 1.5 F3 2.5|A2 1.5 E3 2.5|G2 1.5 D3 2.5""",
    "third round": """\
G3 1.5 D4 1.5 B3 1|E3 1.5 B3 1.5 G3 1|C3 1.5 G3 1.5 E4 1|B2 1.5 G3 1.5 D4 1
A2 1.5 E3 1.5 G3 1|C3 1.5 G3 1.5 E4 1|E3 1.5 B3 1.5 G3 1|D3 1.5 A3 2.5""",
    "together": """\
G3 1.5 D4 1.5 B3 1|C3 1.5 G3 1.5 E4 1|A2 1.5 E3 1.5 G3 1|D3 1.5 A3 1.5 D4 1
E3 1.5 B3 1.5 G3 1|C3 1.5 G3 1.5 E4 1|A2 1.5 E3 1.5 G3 1|G2 1.5 D3 1.5 B3 1""",
    "marimba song": """\
G3 1.5 D4 1.5 B3 1|C3 1.5 G3 2.5|F3 1.5 C4 1.5 A3 1|E3 1.5 B3 2.5
A2 1.5 E3 1.5 G3 1|B2 1.5 F#3 2.5|C3 1.5 G3 1.5 E4 1|D3 1.5 A3 2.5""",
    "goodbye": """\
B2 1.5 G3 1.5 D4 1|C3 1.5 G3 2.5|A2 1.5 E3 1.5 G3 1|E3 1.5 B3 2.5
G3 1.5 D4 2.5|E3 1.5 B3 1.5 G3 1|D3 1.5 A3 2.5|G3 1.5 D4 2.5""",
    "end": """\
G3 1.5 D4 1.5 B3 1|G3 1.5 E4 2.5|E3 1.5 B3 1.5 G3 1|C3 1.5 G3 2.5
G3 1.5 D4 1.5 B3 1|G3 1.5 E4 2.5|G3 1.5 D4 2.5|G3 4""",
}

THEME = """\
D5 3 B4 1|G4 3 r 1|r 1 E4 1 G4 1 B4 1|A4 3 r 1
r 1 G4 1 B4 1 D5 1|E5 3 D5 1|C5 2 B4 1 G4 1|E4 3 r 1"""
GOING_ON = """\
r 1 B4 1 D5 1 E5 1|D5 2 A4 1 r 1|r 1 G4 1 B4 1 D5 1|B4 3 r 1
r 1 C5 1 B4 1 G4 1|B4 3 r 1|r 1 E4 1 D4 1 G4 1|A4 3 r 1"""
SONG = """\
r 1 E4 1 G4 2|A4 3 G4 1|F4 2 D4 2|E4 3 r 1
r 1 F4 1 A4 1 C5 1|B4 2 G4 2|A4 2 C5 1 E5 1|D5 3 r 1"""
SONG_ENDS = """\
r 1 G4 1 C5 1 E5 1|G5 1 E5 2 r 1|r 1 C5 1 A4 2|G4 3 r 1
r 1 A4 1 D5 1 F5 1|D5 2 C5 1 A4 1|G4 3 E4 1|A4 3 r 1"""
BREATH = """\
r 1 A4 1 C5 2|r 4|r 1 G4 1 B4 2|r 2 D5 2
r 1 F4 1 A4 1 C5 1|G4 2 r 2|r 1.5 D4 1 G4 1.5|r 4"""
TOGETHER = """\
D5 3 B4 1|E5 3 D5 1|r 1 C5 1 B4 1 G4 1|A4 3 r 1
r 1 G4 1 B4 1 D5 1|E5 2 G5 2|C5 2 B4 1 A4 1|B4 3 r 1"""
SECOND_VOICE = """\
B4 3 G4 1|G4 3 B4 1|r 1 E4 1 G4 1 E4 1|E4 3 r 1
r 1 E4 1 G4 1 B4 1|G4 2 D5 2|E4 2 G4 1 E4 1|G4 3 r 1"""
MARIMBA_SONG = """\
r 1 B4 1 D5 2|E5 2.5 D5 1.5|C5 1.5 A4 2.5|B4 2.5 r 1.5
r 1 C5 1 E5 1 G5 .5 r .5|F#5 1.5 D5 2.5|E5 1.5 D5 1 B4 1.5|A4 2.5 r 1.5"""
GOODBYE = "D5 3 B4 1|G4 3 r 1|r 1 E4 1 G4 1 B4 1|G4 3 r 1"
LEITMOTIF_BACKWARDS = "D4 4|B3 4|A3 4|G3 4"

# The call in the rhythm and at the place of the figure
MEETING = """\
D4 1.5 G4 1.5 B4 1|D4 1.5 G4 1.5 B4 1|D4 1.5 G4 1.5 B4 1|D4 1.5 G4 2.5"""
SETTING_OUT = """\
r .5 D4 .5 G4 1 r 2|r 1 D4 .5 G4 1 r 1.5|r 1.5 D4 .5 G4 1 r 1|r 4"""

SOFT = Touch(1.4, 3, 0, 0.012)
STEADY = Touch(1.15, 3, 0, 0.012)
BOWED = Touch(1.04, 2, -0.25, 0.012)
# The melodies: part, section, bar of the section, notes, velocity, touch
PLAYED = [
    ("strings", "theme", 0, THEME, 62, BOWED),
    ("answers", "theme", 1, "r 3 D4 .5 G4 .5|r 4|r 3 D4 .5 G4 .5", 54, SOFT),
    ("answers", "theme", 7, "r 2.5 D4 .5 G4 .5 r .5", 52, SOFT),
    ("xylophone", "second round", 7, "r .5 B4 1 D5 2.5", 52, SOFT),
    ("strings", "going on", 0, GOING_ON, 64, BOWED),
    ("answers", "going on", 1, "r 2.5 D4 .5 F#4 .5 r .5", 54, SOFT),
    ("answers", "going on", 3, "r 3 D4 .5 G4 .5", 54, SOFT),
    ("answers", "going on", 5, "r 2.5 D4 .5 G4 .5 r .5", 54, SOFT),
    ("strings", "middle", 0, SONG, 64, BOWED),
    ("strings", "two patterns", 0, SONG_ENDS, 65, BOWED),
    ("marimba", "breath", 0, BREATH, 60, SOFT),
    ("strings", "together", 0, TOGETHER, 65, BOWED),
    ("marimba", "together", 0, MEETING, 60, SOFT),
    ("answers", "together", 4, SETTING_OUT, 58, SOFT),
    ("inner strings", "together", 0, SECOND_VOICE, 62, BOWED),
    ("marimba", "marimba song", 0, MARIMBA_SONG, 64, SOFT),
    ("answers", "marimba song", 7, "r 2.5 D4 .5 G4 .5 r .5", 52, SOFT),
    ("strings", "goodbye", 0, GOODBYE, 58, BOWED),
    ("inner strings", "goodbye", 4, LEITMOTIF_BACKWARDS, 54, BOWED),
]


class Round(NamedTuple):
    """The call moves through the bars: each time half a beat later."""

    section: str
    bar: int  # of the section
    beat: float  # of the first call
    calls: int
    velocity: float


CALL = (("D4", 0.5), ("G4", 0.5), ("B4", 1.0))
STEP = 0.5  # beats that each call comes later than the one before
SWELL = 6  # how much louder the call gets in the middle of a round, then softer again
ROUNDS = [
    Round("opening", 2, 1, 4, 62),
    Round("second round", 0, 0.5, 6, 60),
    Round("third round", 0, 0.5, 7, 60),
    Round("goodbye", 4, 1, 4, 54),
    Round("end", 0, 1, 4, 56),
    Round("end", 5, 1.5, 1, 50),
]


class Pattern(NamedTuple):
    """A pattern that is shorter than a bar, so that it drifts.

    Each bar has the notes of its chord, and the strokes take them in turn.
    """

    part: str
    section: str
    beat: float  # of its first note
    length: float  # beats
    velocity: float
    strokes: int  # each time, half a beat apart
    notes: list[tuple[str, ...]]


SEVEN, FIVE = 3.5, 2.5  # beats, 7 and 5 eighths
PATTERNS = [
    Pattern(
        "answers",
        "middle",
        0.5,
        SEVEN,
        60,
        1,
        [("E4",), ("C4",), ("D4",), ("C4",), ("D4",), ("D4",), ("C4",), ("D4",)],
    ),
    Pattern(
        "answers",
        "two patterns",
        0.5,
        SEVEN,
        60,
        2,
        [
            ("E4", "G4"),
            ("C4", "E4"),
            ("A3", "C4"),
            ("C4", "E4"),
            ("D4", "F4"),
            ("D4", "F4"),
            ("C4", "E4"),
            ("D4", "G4"),
        ],
    ),
    Pattern(
        "xylophone",
        "two patterns",
        0.5,
        FIVE,
        54,
        1,
        [
            ("G4", "D5"),
            ("A4", "C5"),
            ("G4", "C5"),
            ("G4", "D5"),
            ("A4", "D5"),
            ("A4", "D5"),
            ("G4", "C5"),
            ("A4", "D5"),
        ],
    ),
]
RINGING = 1.4  # beats

# The held low strings, two or three notes in each bar
HELD = {
    "opening": [*[""] * 4, "E3 B3", "C3 G3", "A2 G3", "G2 D3"],
    "theme": [
        *("B2 G3", "C3 G3", "A2 G3", "D3 A3"),
        *("E3 B3", "C3 G3", "A2 E3", "D3 A3"),
    ],
    "second round": [*[""] * 4, "E3 B3", "C3 G3", "E3 B3", "D3 A3"],
    "going on": [
        *("E3 B3", "B2 F#3", "C3 G3", "B2 G3"),
        *("A2 E3", "E3 B3", "C3 G3", "G2 F3"),
    ],
    "middle": [
        *("C3 G3", "F2 C3", "Bb2 F3", "A2 E3"),
        *("D3 A3", "E3 B3", "F2 C3", "G2 F3"),
    ],
    "two patterns": [
        *("C3 G3", "A2 E3", "F2 C3", "E3 G3"),
        *("D3 A3", "Bb2 F3", "A2 E3", "G2 F3"),
    ],
    "breath": [
        *("F2 C3 A3", "F2 C3 A3", "E3 G3", "E3 G3 B3"),
        *("D3 A3", "A2 E3", "E3 B3", "D3 A3"),
    ],
    "third round": [*[""] * 4, "A2 E3", "C3 G3", "E3 B3", "D3 A3"],
    "together": [
        *("G2 D3 B3", "C3 G3 E4", "A2 E3 C4", "D3 A3"),
        *("E3 B3", "C3 G3 E4", "A2 E3 C4", "G2 D3 B3"),
    ],
    "marimba song": [*[""] * 4, "A2 E3", "B2 F#3", "C3 G3", "D3 A3"],
    "goodbye": ["B2 G3", "C3 G3", "A2 E3", "E3 B3", "G2 D3", *[""] * 3],
    "end": [*[""] * 7, "G2 D3"],
}
EARLY = 0.25  # beats, because the slow strings speak late
HELD_LENGTH = 4.1  # beats
HELD_VELOCITY = 54


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=84)
    for section, text in LOW.items():
        score.line("low marimba", score.sections[section], text, 62, STEADY)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    for moving in ROUNDS:
        _call(score, moving)
    score.line("marimba", score.sections["end"] + 7, "B3 4", 50, SOFT)
    for pattern in PATTERNS:
        _drift(score, pattern)
    for section, bars in HELD.items():
        for bar, names in enumerate(bars, score.sections[section]):
            for name in names.split():
                beat = bar * BEATS - EARLY
                stroke = Stroke(beat, HELD_LENGTH, pitch(name), HELD_VELOCITY)
                score.note("low strings", stroke, 0.02)
    return score


def _call(score: Score, moving: Round) -> None:
    first = (score.sections[moving.section] + moving.bar) * BEATS + moving.beat
    middle = (moving.calls - 1) / 2
    for number in range(moving.calls):
        nearness = 1 - abs(number - middle) / max(middle, 1)
        beat = first + number * (BEATS + STEP)
        for rise, (name, length) in enumerate(CALL):
            velocity = moving.velocity + SWELL * nearness + rise
            stroke = Stroke(beat, length * RINGING, pitch(name), velocity)
            score.note("marimba", stroke, 0.012)
            beat += length


def _drift(score: Score, pattern: Pattern) -> None:
    first = score.sections[pattern.section]
    beat, number = pattern.beat, 0
    while beat < len(pattern.notes) * BEATS - 1:
        names = pattern.notes[int(beat) // BEATS]
        for place in range(pattern.strokes):
            start = first * BEATS + beat + place * STEP
            tone = pitch(names[number % len(names)])
            stroke = Stroke(start, RINGING, tone, pattern.velocity - place)
            score.note(pattern.part, stroke, 0.012)
            number += 1
        beat += pattern.length


MIX = Mix(
    {
        "marimba": Track(
            sampled("marimba", MARIMBA), -19.5, room=0.45, low=120, pan=0.12, width=0.7
        ),
        "answers": Track(
            sampled("answers", MARIMBA), -23.5, room=0.5, low=120, pan=0.25, width=0.6
        ),
        "low marimba": Track(
            sampled("low marimba", MARIMBA),
            -23.5,
            room=0.4,
            low=70,
            pan=-0.15,
            width=0.7,
        ),
        "xylophone": Track(
            sampled("xylophone", XYLOPHONE),
            -28,
            room=0.7,
            low=250,
            pan=-0.25,
            width=0.5,
            high=2600,
        ),
        "strings": Track(
            sampled("strings", SLOW_STRINGS),
            -20,
            room=0.45,
            low=150,
            width=0.55,
            high=5000,
        ),
        "inner strings": Track(
            sampled("inner strings", SLOW_STRINGS),
            -24,
            room=0.45,
            low=120,
            pan=-0.1,
            width=0.5,
            high=4000,
        ),
        "low strings": Track(
            sampled("low strings", SLOW_STRINGS),
            -26.5,
            room=0.35,
            low=60,
            width=0.4,
            high=2500,
        ),
    },
    gains=(
        (0, -2),
        (6, -1),
        (16, 0),
        (62, 0),
        (65, -1),
        (71, -1),
        (74, 0),
        (80, 0),
        (88, -0.5),
        (92, -1.5),
        (95, -4),
        (96, -5),
    ),
    room=2.8,
)

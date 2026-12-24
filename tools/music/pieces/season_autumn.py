"""A day in autumn "Low Adhesion": A minor and F major, 90 BPM, 100 bars.

Gospel blues for a drawbar organ, a piano, a tenor saxophone, an acoustic bass and
brushes. Low adhesion is what a railway calls wet leaves on the rails: the trains are
careful, and nobody minds. The bass goes down one step in every bar, and the melody
falls like the leaves: each phrase begins a step lower than the one before. A beat has
three parts, as in a hall where everybody sways. Bars from 1:

- 1-8 opening: the piano lets the first leaves fall, the organ holds its breath
- 9-24 the theme on the organ, the piano answers, the bass goes down an octave
- 25-32 the saxophone calls, the organ answers as a choir of three voices
- 33-40 the theme low on the saxophone over a bass in semitones
- 41-56 solo of the piano, in its second half over long notes of the saxophone
- 57-68 F major: a hymn of the saxophone, which the organ takes over
- 69-76 only leaves: single notes of the piano over a held organ
- 77-92 the last theme in block chords, then the last line comes round and round
- 93-100 end: the saxophone goes down once more, the piano drops the last leaf

The leitmotif, in A minor C D E G, hidden: one note in each bar of the saxophone below
the solo in bars 49-52 (disguise 2) and backwards and slowly, G E D C, on the
saxophone in bars 93-96 (6).
"""

from typing import NamedTuple

from arrange import LEADING, Band, Fills, Hit, Patterns, close_voice, drums
from bending import Saxophone
from palette import sampled
from score import BEATS, Instrument, Score, SoftKeys, Stroke, Touch, octaves, pitch
from studio import Mix, Track

TITLE = "Low Adhesion"
TEMPO = 90
SLOWEST = 68  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.16  # so a quarter and a half of a beat are its second and third part
PIANO, DRAWBAR_ORGAN, ACOUSTIC_BASS, BRUSHES, TENOR = 0, 16, 32, 40, 66  # programs
KEYS = {"swirl": 40, "tap": 38, "ride": 51, "pedal": 44, "kick": 36}

FORM = [
    ("opening", "A9sus|Gadd6|Em7|Gadd6/D|Cadd6|Dm7/C|Bm7b5|E7"),
    ("theme", "Am7|Gadd6|Fmaj7|Cadd6/E|Dm7|Am7/C|Bm7b5|E7"),
    ("theme goes on", "Am7|Am7/G|D9/F#|Dm6/F|Cadd6/E|Dm7 G9|Cadd6 E7|Am7"),
    ("call", "Am7|D9|Am7/G|D9/F#|Fmaj7|Cadd6/E|Dm7 Am7/C|Bm7b5 E7"),
    ("low theme", "Am7|Am7/G|D9/F#|Fmaj7|Cadd6/E|Ebmaj7|Dm7|E7"),
    ("solo", "Am7|Gadd6|F9|E7|Am7 Am7/G|D9/F# Dm6/F|Cadd6/E A7|Dm7 E7"),
    (
        "solo goes on",
        "Am7|Gadd6|Fmaj7|Cadd6/E|Dm7|Cadd6 F#m7b5|Bm7b5 E7|Am7 C9",
    ),
    ("hymn", "Fadd6|Cadd6/E|Dm7|Am7/C|Bbmaj7|Fadd6/A|Gm7|C9sus"),
    ("hymn goes on", "Bbmaj7|Fadd6/A|Dm7 G9|E9sus E7"),
    ("leaves", "Am7|Am7/G|Fmaj7|Fmaj7|Cadd6/E|Cadd6/E|Dm7|E7"),
    ("last", "Am7|Gadd6|Fmaj7|Cadd6/E|Dm7|Am7/C|Bm7b5|E7"),
    (
        "round and round",
        (
            "Am7 Am7/G|D9/F# Dm6/F|Cadd6/E A7/C#|Dm7 G9"
            "|Cadd6/E A7/C#|Dm7 F9|Cadd6/E Fmaj7|E9sus E7"
        ),
    ),
    ("end", "Cadd6/E|Am7|Dm7|Cadd6|Gadd6|Em7|Gadd6/D|A9sus"),
]

# Melodies, one bar between two |, see score.melody()
FIRST_LEAVES = """\
r 1 A5 .5 E5 .5 D5 1 A4 1|r 4
r 1 G5 .5 D5 .5 B4 1 E4 1|r 4
r 1 E5 .5 C5 .5 A4 1 G4 1|r 1 F5 .5 D5 .5 A4 1 r 1
r 1 D5 .5 B4 .5 A4 1 F4 1|G#4 1 r 3"""
THEME = """\
r 1 A4 .5 C5 .5 E5 1.5 C5 .5|D5 1 B4 1 r 2
r 1 G4 .5 A4 .5 D5 1.5 C5 .5|A4 1 G4 1 r 2
r 1 F4 .5 A4 .5 C5 1.5 B4 .5|G4 1 E4 1 r 2
r 1 D4 .5 F4 .5 A4 1 B4 1|G#4 1.5 E4 .5 r 2"""
THEME_ANSWERS = """\
r 4|r 2 G5 .25 E5 .25 D5 .5 r 1
r 4|r 2 E5 .25 C5 .25 A4 .5 G4 .5 r .5
r 4|r 2 C5 .5 G4 .5 A4 1
r 4|r 2 D5 .25 B4 .25 G#4 .5 B4 1"""
THEME_GOES_ON = """\
r 1 A4 .5 C5 .5 E5 1.5 C5 .5|G5 1.5 E5 .5 C5 1 r 1
r 1 D5 .5 C5 .5 A4 1.5 F#4 .5|A4 1 B4 1 D5 1 r 1
r .5 E5 .5 G5 .5 E5 .5 D5 .5 C5 .5 A4 1|C5 1 A4 1 B4 .5 A4 .5 G4 1
G4 .5 A4 .5 C5 1 B4 .5 G#4 .5 E4 1|A4 1.5 r 2.5"""
GOES_ON_ANSWERS = """\
r 4|r 3 A5 .5 G5 .5
r 4|r 3 F5 .25 D5 .25 B4 .5
r 4|r 4
r 4|r 2 C5 .25 D5 .25 Eb5 .25 D5 .25 C5 .5 A4 .5"""
CALL = """\
r .5 E4 .5 D4 .25 C4 .25 A3 1.5 r 1|r 4
r .5 E4 .5 G4 .25 E4 .25 C4 1.5 r 1|r 4
A3 .5 C4 .5 E4 1 D4 .25 C4 .25 A3 .5 r 1|r 4
F4 1 D4 1 C4 1 E4 1|D4 1 B3 1 G#3 1 r 1"""
CHOIR_ANSWER = """\
r 4|r 1 A4 .5 C5 .5 F#5 .5 E5 1 r .5
r 4|r 1 A4 .5 C5 .5 E5 .25 D5 .25 C5 1 r .5
r 4|r 1 G4 .5 C5 .5 E5 .5 G5 1 r .5
r 4|r 2 B4 .5 D5 .5 E5 .5 r .5"""
LOW_THEME = """\
r 1 A3 .5 C4 .5 E4 1.5 C4 .5|D4 1 C4 1 r 2
r 1 A3 .5 C4 .5 D4 1.5 C4 .5|A3 1 G3 1 r 2
r .5 E3 .5 G3 .5 A3 .5 C4 1 D4 .5 E4 .5|D4 1.5 Bb3 .5 G3 1 r 1
r 1 F4 .5 D4 .5 C4 1 A3 1|B3 1.5 G#3 .5 r 2"""
LOW_THEME_ANSWERS = """\
r 4|r 2 E5 .5 G5 .5 A5 1
r 4|r 2 E5 .5 C5 .5 A4 1
r 4|r 3 D5 .5 Bb4 .5
r 4|r 2 E5 .25 D5 .25 B4 .5 G#4 .5 r .5"""
SOLO = """\
r 1 E4 .25 G4 .25 A4 .5 C5 1.5 E4 .5|D5 .5 B4 1 G4 .5 r 2
r .5 C5 .5 Eb5 .5 C5 .5 A4 .25 C5 .25 A4 .5 G4 1|G#4 .5 B4 .5 D5 1 r 2
E5 .5 G5 .5 A5 1.5 E5 .5 C5 .25 D5 .25 Eb5 .5|D5 .5 C5 .5 A4 .5 F#4 .5 A4 1 r 1
r .5 G4 .5 C5 .5 E5 .5 G5 1 E5 .5 C#5 .5|D5 .25 F5 .25 D5 .5 A4 1 G#4 1 r 1"""
SOLO_GOES_ON = """\
A5 1.5 G5 .5 E5 .25 G5 .25 E5 .5 D5 1|r 1 B4 .5 D5 .5 G5 .5 D5 .5 B4 1
C5 .25 D5 .25 E5 .5 r .5 A5 1 E5 .5 C5 1|r 1.5 G4 .5 A4 .25 C5 .25 D5 .5 E5 1
F5 .5 D5 .5 A5 1.5 F5 .5 D5 1|E5 .5 C5 .5 G4 1 r .5 A4 .5 C5 .5 E5 .5
D5 .25 F5 .25 D5 .5 B4 .5 A4 .5 G#4 .5 B4 .5 E5 1|C5 .5 A4 1.5 r 2"""
HYMN = """\
C4 2 A3 1 C4 1|D4 1.5 C4 .5 G3 2
A3 1 C4 1 F4 2|E4 2 C4 1 r 1
D4 1.5 F4 .5 D4 1 Bb3 1|C4 3 r 1
Bb3 1 D4 1 G4 1 Bb3 1|D4 2 F4 1 r 1"""
HYMN_PIANO = """\
r 4|r 2 G5 .25 E5 .25 C5 .5 G4 1
r 4|r 3 E5 .5 G5 .5
r 4|r 2 A5 .25 F5 .25 D5 .5 C5 1
r 4|r 3 D5 .5 F5 .5"""
HYMN_GOES_ON = """\
D5 1.5 F5 .5 D5 1 Bb4 1|C5 2 A4 1 F4 1
A4 1 C5 1 F5 1 D5 1|A4 1 B4 1 G#4 2"""
LEAVES = """\
E5 .5 C5 .5 A4 1 r 2|r 1 G5 .5 E5 .5 C5 1 G4 1
r 2 E5 .5 C5 .5 A4 1|r 1 F4 1 r 2
D5 .5 C5 .5 G4 1 r 2|r 1 G5 .5 E5 .5 D5 1 C5 1
r 2 A5 .5 F5 .5 D5 1|B4 1 G#4 1 E4 1 r 1"""
LAST_ANSWERS = """\
C4 2 r 2|r 2 D4 .5 E4 .5 G4 1
A3 2 r 2|r 2 C4 .5 D4 .5 E4 1
F3 2 r 2|r 2 A3 .5 C4 .5 E4 1
D4 1 F4 1 r 2|r 2 E4 1 D4 .5 B3 .5"""
ROUND = """\
E5 1 A5 1.5 G5 .5 E5 1|D5 1 C5 .5 A4 .5 B4 1 D5 1
G5 1 E5 .5 C5 .5 E5 .5 G5 .5 C#5 1|D5 1 F5 .5 A4 .5 B4 1 r 1
G5 1 E5 .5 C5 .5 A5 1 G5 .5 C#5 .5|D5 1 F5 1 Eb5 1 C5 1
G4 .5 C5 .5 E5 1 C5 1 A4 1|A4 1 B4 1 G#4 1 r 1"""
ROUND_BELOW = """\
C4 2 C4 2|A3 2 F3 2
G3 2 E4 2|D4 2 r 2
C4 2 E4 2|D4 2 C4 2
r 4|r 3 E4 .5 D4 .5"""
END = """\
r 4|r 1 A4 .5 C5 .5 E5 1.5 C5 .5
r 4|r 1 G4 .5 C5 .5 D5 1.5 C5 .5
r 4|r 4|r 4|r 4"""
LAST_LEAVES = """\
r 4|r 4|r 4|r 4
r 1 D5 .5 B4 .5 G4 1 E4 1|r 4
r 1 A5 .5 E5 .5 D5 1 B4 1|A4 4"""
LEADS = {
    "opening": FIRST_LEAVES,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "call": CHOIR_ANSWER,
    "low theme": LOW_THEME,
    "solo": SOLO,
    "solo goes on": SOLO_GOES_ON,
    "hymn": HYMN,
    "hymn goes on": HYMN_GOES_ON,
    "leaves": LEAVES,
    "last": THEME,
    "round and round": ROUND,
    "end": END,
}


class Played(NamedTuple):
    """A melody and who plays it."""

    part: str
    section: str
    text: str
    velocity: float
    voices: int = 1  # of the chords under the melody


PLAYED = [
    Played("piano", "opening", FIRST_LEAVES, 64),
    Played("organ", "theme", THEME, 90),
    Played("piano", "theme", THEME_ANSWERS, 54),
    Played("organ", "theme goes on", THEME_GOES_ON, 88),
    Played("piano", "theme goes on", GOES_ON_ANSWERS, 62),
    Played("organ", "call", CHOIR_ANSWER, 90, 3),
    Played("piano", "low theme", LOW_THEME_ANSWERS, 68),
    Played("piano", "solo", SOLO, 82),
    Played("piano", "solo goes on", SOLO_GOES_ON, 86),
    Played("piano", "hymn", HYMN_PIANO, 62),
    Played("organ", "hymn goes on", HYMN_GOES_ON, 78, 2),
    Played("piano", "leaves", LEAVES, 74),
    Played("organ", "last", THEME, 88, 3),
    Played("organ", "round and round", ROUND, 86, 3),
    Played("organ", "end", END, 66),
    Played("piano", "end", LAST_LEAVES, 58),
]
# The saxophone: section, melody, velocity, phrases that fall
SAXOPHONE = [
    ("call", CALL, 66, (0, 1)),
    ("low theme", LOW_THEME, 66, ()),
    ("hymn", HYMN, 62, ()),
    ("last", LAST_ANSWERS, 42, ()),
]
LONG_SAXOPHONE = [
    ("solo goes on", "C4 4|D4 4|E4 4|G4 3 r 1|F4 4|G4 2 E4 2|D4 4|C4 2 r 2", 58),
    ("hymn goes on", "Bb3 4|A3 4|A3 2 B3 2|E4 2 D4 1 r 1", 44),
    ("round and round", ROUND_BELOW, 62),
    ("end", "G3 4|E3 4|D3 4|C3 3 r 1", 60),
]
# A higher stop of the organ joins its melody, and how loud it is
FOUR_FOOT = {"theme goes on": 58, "hymn goes on": 60, "last": 66, "round and round": 72}
PRESSED = Touch(0.97, 2, 0, 0.007)
SWUNG = Touch(0.92, 4, 0.01, 0.008)
SUNG = Touch(0.98, 2, -0.04, 0.01)
SOFTER = 9  # how much less the lower voices of the organ are struck
# Some samples of the piano are up to 8 dB softer than their neighbors
PIANO_KEYS = (SoftKeys(63, 66, 1.25), SoftKeys(71, 74, 1.1), SoftKeys(75, 84, 1.18))

Rhythm = list[Hit]


def _struck(beats: list[float], length: float, velocity: float) -> Rhythm:
    return [Hit(at, length, velocity) for at in beats]


# The right hand of the piano, by section, for bars that come in turn
AMEN = [*_struck([0], 0.5, 58), *_struck([2.5], 1.2, 54)]
SWAYING = _struck([1, 3], 0.45, 56)
SOFT = _struck([1, 3], 0.45, 48)
PUSHED = [*_struck([1], 0.45, 56), *_struck([2.5, 3], 0.3, 54)]
THREE_PARTS = (0, 0.25, 0.5)  # of a beat
ALL_THREE = _struck([beat + at for beat in range(4) for at in THREE_PARTS], 0.2, 42)
STOPS = _struck([0, 0.5], 0.25, 64)
CHORDS: dict[str, list[Rhythm]] = {
    "opening": [[]] * 6 + [_struck([0], 3, 50), _struck([0], 1.5, 52)],
    "theme": [SOFT, SOFT, PUSHED, SOFT],
    "theme goes on": [AMEN, PUSHED, AMEN, SWAYING],
    "call": [STOPS, SWAYING],
    "low theme": [_struck([0], 0.8, 52), []],
    "solo": [SWAYING, _struck([0.5, 2.5], 0.4, 56)],
    "solo goes on": [AMEN, _struck([0.5, 2.5], 0.4, 58)],
    "hymn": [_struck([0, 2], 1.8, 54)],
    "hymn goes on": [_struck([0, 2], 1.8, 56)] * 3 + [_struck([0, 2], 1.5, 58)],
    "last": [ALL_THREE],
    "round and round": [ALL_THREE] * 6 + [_struck([0, 1, 2, 3], 0.5, 58)] * 2,
    "end": [_struck([0], 2, 50), []] * 2 + [[]] * 4,
}
LOWEST_CHORD = 52
# How loud the organ holds the chords behind the others
HELD = {
    "opening": 44,
    "low theme": 50,
    "solo": 46,
    "solo goes on": 50,
    "hymn": 52,
    "leaves": 46,
    "end": 46,
}
LOWEST_HELD = 48

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
STEP: Figure = ([Hit(0, 1.9, 88), Hit(2, 1.4, 78), Hit(3.5, 0.4, 62)], [0, 0, 0])
STRIDE: Figure = (
    [Hit(0, 1.4, 88), Hit(1.5, 0.4, 64), Hit(2, 1.4, 80), Hit(3.5, 0.4, 66)],
    [0, 0, 7, 12],
)
OCTAVE: Figure = (
    [Hit(0, 1.4, 88), Hit(1.5, 0.4, 66), Hit(2, 0.9, 80), Hit(3, 0.9, 76)],
    [0, 12, 7, LEADING],
)
WALK: Figure = (
    [Hit(0, 0.92, 88), Hit(1, 0.9, 78), Hit(2, 0.92, 84), Hit(3, 0.9, 78)],
    [0, 4, 7, LEADING],
)
TWO_CHORDS: Figure = (
    [Hit(0, 1.4, 88), Hit(1.5, 0.4, 66), Hit(2, 1.4, 84), Hit(3.5, 0.4, 66)],
    [0, 0, 0, 0],
)
STOP: Figure = ([Hit(0, 0.4, 90), Hit(0.5, 0.9, 82)], [0, 0])
LONG: Figure = ([Hit(0, 3.6, 82)], [0])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [LONG, LONG, LONG, STEP],
    "theme": [STEP, STEP, STRIDE, STEP],
    "theme goes on": [STRIDE, STEP, STRIDE, OCTAVE, STEP, *[TWO_CHORDS] * 2, STRIDE],
    "call": [STOP, STRIDE, STOP, STRIDE, STOP, STRIDE, TWO_CHORDS, TWO_CHORDS],
    "low theme": [STRIDE, STEP, OCTAVE, STEP],
    "solo": [WALK, WALK, WALK, WALK, *[TWO_CHORDS] * 4],
    "solo goes on": [WALK, WALK, OCTAVE, WALK, STRIDE, *[TWO_CHORDS] * 3],
    "hymn": [LONG, STEP],
    "hymn goes on": [STEP, STEP, TWO_CHORDS, TWO_CHORDS],
    "leaves": [NONE],
    "last": [STRIDE, OCTAVE, STRIDE, STEP],
    "round and round": [TWO_CHORDS],
    "end": [STEP, LONG, STEP, LONG] + [NONE] * 4,
}
LOWEST_BASS = 28

# Drums in sixteenths, see score.steps(); the first three of a beat are its three parts
STIRRED = {"swirl": ["o.......o......."], "pedal": ["....o.......o..."]}
SWAY = STIRRED | {
    "tap": ["....o.......o.g.", "....o.g.....o..."],
    "ride": ["o.g.o.g.o.g.o.g."],
}
THREES = STIRRED | {
    "tap": ["....x.g.....x.g.", "....x.....g.x.g."],
    "ride": ["xgo.xgo.xgo.xgo."],
    "kick": ["o.........g.....", "o.......o......."],
}
DRUMS: Patterns = {
    "theme": SWAY,
    "theme goes on": SWAY | {"kick": ["o.........g.....", "o.......o......."]},
    "call": {
        "tap": ["o.o.....g...o...", "....o.......o.g."],
        "pedal": ["....o.......o..."],
        "kick": ["o.o.............", "o.......g......."],
        "ride": ["", "o.g.o.g.o.g.o.g."],
    },
    "low theme": STIRRED | {"tap": ["............o...", "....g.......o..."]},
    "solo": SWAY | {"ride": ["o...x.g.o...x.g."]},
    "solo goes on": THREES,
    "hymn": STIRRED | {"tap": ["........o......."]},
    "hymn goes on": STIRRED
    | {"tap": ["....o.......o..."], "ride": ["o.g.o.g.o.g.o.g."]},
    "last": THREES,
    "round and round": THREES,
}
FILLS: Fills = {
    ("opening", 6): {"swirl": "o.......o......."},
    ("opening", 7): {"swirl": "o.......", "tap": "........o.g.ogo."},
    ("theme", 7): {"tap": "....o.....g.ogg."},
    ("theme goes on", 7): {"tap": "....o...o.......", "ride": "o.g.o..........."},
    ("call", 7): {"tap": "....o...ogo.o...", "kick": "o......."},
    ("low theme", 7): {"tap": "....g...o.g.ogo."},
    ("solo", 7): {"tap": "....o.g.ogo.x..."},
    ("solo goes on", 7): {"tap": "....x...o.......", "ride": "xgo.xgo........."},
    ("hymn goes on", 3): {"tap": "....o...o.......", "ride": "o...o..........."},
    ("leaves", 7): {"swirl": "o.......", "tap": "........g.g.ogo."},
    ("last", 7): {"tap": "....x...ogo.ogo."},
    ("round and round", 6): {"ride": "x...x...x...x...", "kick": "o...o...o...o..."},
    ("round and round", 7): {"ride": "x.......x.......", "tap": "........o......."},
    ("end", 0): {"swirl": "o.......o.......", "pedal": "....o.......o..."},
    ("end", 1): {"swirl": "o.......o.......", "pedal": "....o.......o..."},
    ("end", 2): {"swirl": "o.......o......."},
    ("end", 3): {"swirl": "o..............."},
}
# the notes of the last chord of the organ stop one after the other
LAST_CHORD = {"A2": 3.9, "E3": 3.6, "G3": 3.2, "D4": 2.8}  # beats


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1935)
    for part in ("piano", "chords"):
        score.strike_harder(part, PIANO_KEYS)
    for part, section, text, velocity, voices in PLAYED:
        bar = score.sections[section]
        touch = SWUNG if part == "piano" else PRESSED
        score.line(part, bar, text, velocity, touch)
        if part == "organ" and section in FOUR_FOOT:
            higher = octaves(text, 1)
            score.line("four foot", bar, higher, FOUR_FOOT[section], touch)
        for voice in range(1, voices):
            below = close_voice(score, bar, text, voice)
            score.line(part, bar, below, velocity - SOFTER, touch)
    saxophone = Saxophone(score, "saxophone")
    for section, text, velocity, falls in SAXOPHONE:
        saxophone.play(score.sections[section], text, velocity, falls)
    for section, text, velocity in LONG_SAXOPHONE:
        score.line("low saxophone", score.sections[section], text, velocity, SUNG)
    accompany(score)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The chords of the piano and the organ, and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in CHORDS:
            rhythm = CHORDS[section][number % len(CHORDS[section])]
            band.chords("chords", bar, rhythm, LOWEST_CHORD, 0.012)
        if section in HELD:
            hold = [Hit(at, 3.95, HELD[section]) for *_, at, _ in score.chords(bar)]
            band.chords("held", bar, hold, LOWEST_HELD, 0)
        rhythm, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, rhythm, above, LOWEST_BASS)
    last = (len(score.bars) - 1) * BEATS
    for name, length in LAST_CHORD.items():
        score.note("held", Stroke(last, length, pitch(name), 44), 0.006)


def piano(part: str, level: float, pan: float) -> Track:
    """A hand of the piano."""
    sound = sampled(part, PIANO)
    return Track(sound, level, room=0.25, low=100, high=6500, pan=pan, width=0.7)


def organ(part: str, level: float, pan: float) -> Track:
    """The organ, whose rotor turns slowly."""
    return Track(
        sampled(part, DRAWBAR_ORGAN),
        level,
        room=0.3,
        low=110,
        high=6000,
        pan=pan,
        chorus=0.004,
    )


def tenor(part: str, level: float, pan: float, high: float) -> Track:
    """The saxophone."""
    sound = sampled(part, TENOR)
    return Track(sound, level, room=0.35, low=90, high=high, pan=pan, width=0.5)


def brush(part: str, level: float, pan: float, low: float = 40) -> Track:
    """A drum of the kit that is played with brushes."""
    sound = Instrument(part, BRUSHES, 110, 64, drums=True)
    return Track(sound, level, room=0.25, low=low, high=6500, pan=pan)


MIX = Mix(
    tracks={
        "organ": organ("organ", -19, 0.05),
        "four foot": organ("four foot", -28, -0.05),
        "held": organ("held", -27, 0.2),
        "piano": piano("piano", -19.5, -0.12),
        "chords": piano("chords", -26, -0.2),
        "saxophone": tenor("saxophone", -18.5, 0.1, 4500),
        "low saxophone": tenor("low saxophone", -25, 0.12, 3000),
        "bass": Track(
            sampled("bass", ACOUSTIC_BASS), -21, room=0.08, low=35, width=0.3
        ),
        "kick": brush("kick", -28, 0),
        "swirl": brush("swirl", -33, 0.12),
        "tap": brush("tap", -30, 0.08),
        "ride": brush("ride", -35, 0.28, 600),
        "pedal": brush("pedal", -39, -0.2, 600),
    },
    gains=(
        (0, 1),
        (6, 1),
        (8, 0),
        (68, 0),
        (69, 2.5),
        (75, 2),
        (77, -0.5),
        (91, -0.5),
        (93, 1),
        (100, 0.5),
    ),
    room=1.7,
)

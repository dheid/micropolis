"""The megalopolis at dusk "Flywheel": E minor and C major, 102 BPM, 116 bars.

Afrobeat for the evening. A flywheel stores what the day has put into it, and gives it
back while it slows down. So every part turns in a pattern of its own, and at the end
of the piece each of them drops a gear: sixteenths become eighths, eighths quarters,
quarters half notes, until the wheel stands still. Bars from 1:

- 1-8 opening: short chords of the organ, two low notes of the saxophone; the shaker,
  the hand drums and the bass get in one after the other
- 9-16 the theme of the baritone saxophone, brass and organ in its rests
- 17-24 the theme goes on over chords that fall in fifths, the organ calls after it
- 25-32 the riff of the brass, which starts one tone higher every two bars
- 33-48 solo of the organ, the brass comes back in its second half
- 49-56 the theme on the organ over a bass at half speed, the saxophone below
- 57-64 C major: a long melody of the saxophone that falls, half the drums
- 65-72 the organ takes it over, the chords change above a bass that stays on G
- 73-84 the wheel runs free: organ and saxophone alone, no bass, and no drums until
  the shaker comes back in bar 83
- 85-100 the last theme with everybody, from bar 93 the shaker is a gear lower
- 101-104 the riff at half speed
- 105-116 end: the theme at half speed, one part after the other stops

The leitmotif G A B D, hidden: in the bass in even half notes in bars 53-54 (disguise
1), and backwards and slowly on the saxophone, D B A G, in bars 111-112 (6).
"""

from typing import NamedTuple

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import sampled
from score import BEATS, Instrument, Score, Stroke, Touch, pitch, stretch
from studio import Mix, Track

TITLE = "Flywheel"
TEMPO = 102
SLOWEST = 74  # beats per minute at the very end
SLOWING = 6  # bars at the end, in which the tempo falls
SWING = 0.03
DRAWBAR_ORGAN, FINGER_BASS, BRASS, BARITONE_SAX = 16, 33, 61, 67  # programs
STANDARD_KIT = 0
KEYS = {"slap": 62, "conga": 63, "low conga": 64, "shaker": 82, "block": 77}

FORM = [
    ("opening", "Em7|A9sus|Em7|A9sus|Em9|A9/E|Em9|A9/E"),
    ("theme", "Em69|A9/E|Em69|A9/E|Cmaj9|D9/C|Bm7|B7"),
    ("theme goes on", "Am9|D9/A|Gmaj9|Cmaj9|F#m7b5|B7|Em9|Em9/D"),
    ("riff", "Em9|Em9|A9|A9|Em9|Em9|C9|B7b9"),
    ("solo", "Em9|A9|Em9|A9|Em9|A9|Cmaj9|B7b9"),
    ("solo goes on", "Am9|D9|Gmaj9|Cmaj9|F#m7b5|B7b9|Em9|Em9/D"),
    ("half speed", "Em69|A9/E|Em69|A9/E|Em7/G Am9|Gadd6/B D9|Cmaj9|B7"),
    ("middle", "Cmaj9|Em7|Fmaj9|Cadd6/E|Dm9|Bbmaj9|Am9|G9sus"),
    ("middle goes on", "Fmaj9/G|Em7/G|Dm9/G|Cadd6/G|Fmaj9|Fm69|Am7|B7"),
    (
        "free",
        "Em7|Em7|Am9|Am9|Cmaj9|Cmaj9|F#m7b5|B7|Em9|Em9/D|Cmaj9|B7b9",
    ),
    ("last", "Em69|A9/E|Em69|A9/E|Cmaj9|D9/C|Bm7|B7"),
    ("last goes on", "Am9|D9/A|Gmaj9|Cmaj9|F#m7b5|B7|Em9|Em9/D"),
    ("slow riff", "Cmaj9|Bm7|Am9|B7"),
    ("end", "Em69|Bm7/E|Em9|A9/E|Cmaj9|Bm7|Em7|A9sus"),
    ("goodbye", "Em7|Gadd6|A9sus|Em7"),
]

# Melodies, one bar between two |, see score.melody()
CALLS = """\
r 4|r 4|r 2 E3 2|r 4|r 4|r 2.5 E3 .5 G3 1|r 4|r 1.5 E3 .5 G3 .5 A3 .5 r 1"""
THEME = """\
r .5 G3 .5 B3 .5 C#4 1 B3 .5 F#3 1|G3 .5 E3 1.5 r 2
r .5 G3 .5 B3 .5 C#4 .5 D4 .75 C#4 .25 B3 1|C#4 .5 A3 1.5 r 2
r .5 B3 .5 D4 .5 E4 1 D4 .5 B3 1|C4 .5 A3 1.5 F#3 1 r 1
r .5 A3 .5 D4 .5 F#4 1 E4 .5 D4 1|C4 1 B3 .5 A3 .5 F#3 1 r 1"""
GOES_ON = """\
E4 1 C4 .5 B3 .5 A3 2|r .5 A3 .5 C4 .5 E4 .5 F#4 1 D4 1
D4 1 B3 .5 A3 .5 G3 2|r .5 G3 .5 B3 .5 D4 .5 E4 1 B3 1
C4 1 A3 .5 G3 .5 F#3 2|r .5 D#4 .5 F#4 .5 D#4 .5 B3 1 A3 1
G3 1 F#3 .5 E3 .5 B2 2|r 4"""
ORGAN_CALLS = """\
r 4|r 4|r 2 F#5 .5 E5 .5 D5 1|r 4
r 2 E5 .5 D5 .5 C5 1|r 4|r 2.5 B4 .5 D5 1|F#5 .5 E5 .5 C#5 .5 B4 1.5 r 1"""
RIFF = """\
B4 .5 r .25 B4 .25 A4 .5 G4 .5 r .5 E4 .5 G4 .5 r .5|r 2.5 D4 .5 E4 1
C#5 .5 r .25 C#5 .25 B4 .5 A4 .5 r .5 G4 .5 A4 .5 r .5|r 2.5 E4 .5 G4 1
D5 .5 r .25 D5 .25 C#5 .5 B4 .5 r .5 G4 .5 B4 .5 r .5|r 2.5 F#4 .5 G4 1
E5 .5 r .25 D5 .25 Bb4 .5 G4 .5 r .5 E4 .5 G4 1|F#4 .5 A4 .5 C5 .5 D#5 .5 r 2"""
RIFF_BELOW = """\
E3 .5 r .25 E3 .25 D3 .5 E3 .5 r 2|r 2.5 B2 .5 E3 1
A3 .5 r .25 A3 .25 G3 .5 E3 .5 r 2|r 2.5 C#3 .5 E3 1
B3 .5 r .25 B3 .25 A3 .5 G3 .5 r 2|r 2.5 D3 .5 E3 1
C4 .5 r .25 Bb3 .25 G3 .5 E3 .5 r 2|D#3 .5 F#3 .5 A3 .5 B3 .5 r 2"""
SOLO = """\
r 1 E5 .5 G5 .25 E5 .25 D5 .5 C#5 .5 B4 1|C#5 .75 A4 .25 G4 .5 E4 .5 r 2
r .5 B4 .5 D5 .25 E5 .25 G5 .5 A5 .75 G5 .25 E5 1|G5 .5 F#5 .25 E5 .25 C#5 1 r 2
B5 1.5 A5 .25 G5 .25 E5 .5 G5 .5 D5 1|r .5 C#5 .5 E5 .5 F#5 .5 G5 .5 E5 .5 C#5 1
D5 .25 E5 .25 D5 .5 B4 .5 G4 .5 r .5 A4 .5 B4 1|C5 .5 D#5 .5 F#5 .5 A5 1 r 1.5"""
SOLO_GOES_ON = """\
G5 1 E5 .5 C5 .5 r .5 B4 .5 C5 .5 E5 .5|F#5 .5 E5 .25 D5 .25 C5 .5 A4 .5 r 2
r .5 B4 .5 D5 .5 F#5 .5 A5 1 F#5 .5 D5 .5|E5 .75 D5 .25 B4 .5 G4 .5 r 2
r 1 C5 .5 E5 .5 A5 .5 G5 .5 E5 1|F#5 .5 D#5 .5 C5 .5 A4 .5 r .5 B4 .5 D#5 .5 F#5 .5
G5 1.5 F#5 .5 E5 .5 B4 .5 r 1|D5 .5 B4 .5 G4 1 E4 1 r 1"""
ORGAN_THEME = """\
r .5 G4 .5 B4 .5 C#5 1 B4 .5 F#4 1|G4 .5 E4 1.5 r 2
r .5 G4 .5 B4 .5 C#5 .5 D5 .75 C#5 .25 B4 1|C#5 .5 A4 1.5 r 2
r .5 B4 .5 E5 .5 D5 .5 C5 1 B4 1|D5 1 B4 1 A4 1 F#4 1
r .5 G4 .5 B4 .5 E5 1 D5 .5 G4 1|A4 1 F#4 1 D#4 1 r 1"""
SAX_BELOW = """\
B2 2 E3 1 r 1|r 2 C#3 1 E3 1|G3 3 r 1|r 2 E3 1 G3 1
r 4|r 4|E3 3 r 1|D#3 2 F#3 1 r 1"""
MIDDLE = """\
E4 2 D4 .5 B3 .5 G3 1|G3 1 B3 1 D4 2|C4 2 A3 .5 G3 .5 E3 1|G3 3 r 1
F3 1 A3 1 D4 1 C4 1|D4 2 Bb3 1 F3 1|C4 1.5 B3 .5 A3 1 E3 1|D4 3 r 1"""
MIDDLE_GOES_ON = """\
C5 2 A4 .5 G4 .5 E4 1|G4 1 B4 1 D5 2|F5 2 E5 .5 D5 .5 A4 1|G4 3 r 1
A4 1 C5 1 E5 1 G5 1|F5 1.5 D5 .5 Ab4 2|E5 1 C5 1 A4 1 G4 1|F#4 1 A4 1 B4 1 r 1"""
MIDDLE_BELOW = """\
r 4|r 2 G3 1 B3 1|A3 3 r 1|r 2 G3 1 E3 1
F3 3 r 1|Ab3 2 F3 1 r 1|E3 3 r 1|D#3 2 F#3 1 r 1"""
FREE = """\
E3 3 r 1|r 2 G3 1 B3 1|E4 3 C4 1|A3 3 r 1
r 1 G3 1 B3 1 E4 1|D4 1 B3 1 G3 2|A3 3 r 1|r 1 D#4 1 B3 1 F#3 1
G3 3 r 1|r 4|r 1 E3 1 G3 1 B3 1|A3 3 r 1"""
FREE_ORGAN = """\
r 4|r 4|r 4|r 1 E5 1 C5 1 B4 1
r 4|r 4|r 1 E5 1 C5 1 A4 1|B4 3 r 1
r 1 D5 1 B4 1 F#4 1|G4 3 r 1|r 4|r 4"""
LAST_ORGAN = """\
r 4|r 2 E5 .5 C#5 .5 B4 1|r 4|r 2 G5 .5 E5 .5 C#5 1
r 4|r 3 A4 .5 C5 .5|r 4|r 3 D#5 .5 F#5 .5"""
LAST_ORGAN_GOES_ON = """\
C5 1 E5 1 G5 2|F#5 3 r 1|B4 1 D5 1 F#5 2|E5 3 r 1
A4 1 C5 1 E5 2|D#5 3 r 1|D5 1 B4 1 G4 2|B4 .5 C#5 .5 E5 .5 F#5 1.5 r 1"""
SLOW_RIFF = """\
E5 1 r .5 D5 .5 B4 1 G4 1|D5 1 r .5 B4 .5 A4 1 F#4 1
C5 1 r .5 B4 .5 G4 1 E4 1|F#4 1 A4 1 B4 1 r 1"""
SLOW_RIFF_BELOW = "G3 2 E3 2|F#3 2 D3 2|E3 2 C3 2|D#3 2 F#3 1 r 1"
SLOW_THEME = stretch("r .5 G3 .5 B3 .5 C#4 .5 B3 1 F#3 1|G3 .5 E3 1.5 r 2", 2)
END = f"""\
{SLOW_THEME}
E4 2 D4 1 B3 1|A3 3 r 1|D4 2 B3 2|A3 2 G3 2"""
LAST_WORD = "r 4|r 2 B3 1 A3 1|G3 2 E3 2"
END_ORGAN = """\
r 4|r 4|r 4|r 1 E5 1 C#5 1 A4 1
r 4|r 1 D5 1 B4 1 A4 1|r 4|r 4"""
LEADS = {
    "theme": THEME,
    "theme goes on": GOES_ON,
    "riff": RIFF,
    "solo": SOLO,
    "solo goes on": SOLO_GOES_ON,
    "half speed": ORGAN_THEME,
    "middle": MIDDLE,
    "middle goes on": MIDDLE_GOES_ON,
    "free": FREE,
    "last": THEME,
    "last goes on": GOES_ON,
    "slow riff": SLOW_RIFF,
    "end": END,
}

BLOWN = Touch(0.92, 4, -0.04, 0.008)
LONG = Touch(1, 3, -0.06, 0.01)
SHORT = Touch(0.75, 4, -0.02, 0.005)
PRESSED = Touch(0.94, 0, 0, 0.007)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("saxophone", "opening", CALLS, 66, BLOWN),
    ("saxophone", "theme", THEME, 84, BLOWN),
    ("saxophone", "theme goes on", GOES_ON, 84, BLOWN),
    ("organ", "theme goes on", ORGAN_CALLS, 66, PRESSED),
    ("brass", "riff", RIFF, 62, SHORT),
    ("saxophone", "riff", RIFF_BELOW, 66, SHORT),
    ("organ", "solo", SOLO, 84, PRESSED),
    ("organ", "solo goes on", SOLO_GOES_ON, 88, PRESSED),
    ("organ", "half speed", ORGAN_THEME, 80, PRESSED),
    ("saxophone", "half speed", SAX_BELOW, 50, LONG),
    ("bass", "half speed", "r 4|r 4|r 4|r 4|G2 2 A2 2|B2 2 D3 2", 90, LONG),
    ("saxophone", "middle", MIDDLE, 82, LONG),
    ("organ", "middle goes on", MIDDLE_GOES_ON, 80, PRESSED),
    ("saxophone", "middle goes on", MIDDLE_BELOW, 48, LONG),
    ("saxophone", "free", FREE, 72, LONG),
    ("organ", "free", FREE_ORGAN, 78, PRESSED),
    ("saxophone", "last", THEME, 88, BLOWN),
    ("organ", "last", LAST_ORGAN, 72, PRESSED),
    ("saxophone", "last goes on", GOES_ON, 88, BLOWN),
    ("organ", "last goes on", LAST_ORGAN_GOES_ON, 70, PRESSED),
    ("brass", "slow riff", SLOW_RIFF, 60, LONG),
    ("saxophone", "slow riff", SLOW_RIFF_BELOW, 62, LONG),
    ("saxophone", "end", END, 72, LONG),
    ("saxophone", "goodbye", LAST_WORD, 52, LONG),
    ("organ", "end", END_ORGAN, 62, PRESSED),
]


class Chords(NamedTuple):
    """The rhythms of the chords of a part, for bars that come in turn."""

    part: str
    bars: list[list[Hit]]
    bottom: int = 57


def _struck(beats: list[float], length: float, velocity: float) -> list[Hit]:
    return [Hit(at, length, velocity) for at in beats]


# The organ from its highest gear to its lowest
UP_BEATS = [
    _struck([0.5, 1.5, 2.25, 2.75, 3.5], 0.2, 64),
    _struck([0.5, 1.25, 1.75, 2.5, 3.5], 0.2, 64),
]
EASY = [_struck([0.5, 1.5, 2.5, 3.5], 0.3, 62)]
SLOWER = [_struck([1, 3], 0.5, 60)]
HELD = [[Hit(0, 1.95, 45), Hit(2, 1.95, 45)]]
ANSWER = [*_struck([2.5, 3], 0.28, 58), Hit(3.5, 0.45, 62)]
PUSH = [*_struck([0.5], 0.3, 56), Hit(1.5, 1.2, 60)]
CHORDS: dict[str, list[Chords]] = {
    "opening": [Chords("chords", [*EASY] * 4 + [*UP_BEATS] * 2)],
    "theme": [
        Chords("chords", UP_BEATS),
        Chords("low brass", [[], ANSWER, [], ANSWER, [], [], [], ANSWER[1:]]),
    ],
    "theme goes on": [
        Chords("chords", UP_BEATS),
        Chords("low brass", [[], [], ANSWER, [], ANSWER, [], [], PUSH]),
    ],
    "riff": [Chords("chords", UP_BEATS)],
    "solo": [Chords("low brass", [[]] * 7 + [ANSWER])],
    "solo goes on": [Chords("low brass", [PUSH, ANSWER])],
    "half speed": [
        Chords("low brass", [[], ANSWER, [], ANSWER, *HELD * 2, [], ANSWER])
    ],
    "middle": [Chords("low brass", HELD, 55)],
    "middle goes on": [Chords("low brass", HELD, 53)],
    "free": [Chords("held", HELD, 55)],
    "last": [
        Chords("chords", UP_BEATS),
        Chords("low brass", [PUSH, ANSWER, PUSH, ANSWER, PUSH, [], PUSH, ANSWER]),
    ],
    "last goes on": [
        Chords("chords", EASY),
        Chords("low brass", [PUSH, [], ANSWER, [], ANSWER, [], PUSH, ANSWER]),
    ],
    "slow riff": [Chords("chords", SLOWER)],
    "end": [
        Chords("chords", [*SLOWER * 4, *[[]] * 4]),
        Chords("held", [*[[]] * 4, *HELD * 4]),
        Chords("low brass", [*[[Hit(0, 3.8, 44)]] * 4, *[[]] * 4], 55),
    ],
    "goodbye": [Chords("held", [*HELD * 3, []])],
}

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[list[Hit], list[int]]


def _figure(beats: list[float], above: list[int], length: float = 0.4) -> Figure:
    return [Hit(at, length, 92 if at == 0 else 78) for at in beats], above


NONE: Figure = ([], [])
WHEEL = [
    _figure([0, 0.75, 1.5, 2.5, 3, 3.5], [0, 0, 7, 10, 12, 7], 0.35),
    _figure([0, 0.75, 1.5, 2.5, 3.5], [0, 12, 7, 0, LEADING], 0.35),
]
THIRD_GEAR = [
    _figure([0, 0.5, 1.5, 2.5, 3.5], [0, 7, 12, 0, 7]),
    _figure([0, 0.5, 1.5, 2.5, 3.5], [0, 7, 10, 0, LEADING]),
]
SECOND_GEAR = [_figure([0, 1, 2.5], [0, 7, 0], 0.9)]
FIRST_GEAR = [_figure([0, 2], [0, 7], 1.8)]
STANDS = [_figure([0], [0], 3.6)]
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 6 + WHEEL,
    "theme": WHEEL,
    "theme goes on": THIRD_GEAR,
    "riff": WHEEL,
    "solo": WHEEL,
    "solo goes on": THIRD_GEAR,
    "half speed": [*FIRST_GEAR * 4, NONE, NONE, *FIRST_GEAR * 2],
    "middle": SECOND_GEAR,
    "middle goes on": [*SECOND_GEAR * 6, *FIRST_GEAR * 2],
    "last": WHEEL,
    "last goes on": THIRD_GEAR,
    "slow riff": SECOND_GEAR,
    "end": [*FIRST_GEAR * 4, *STANDS * 4],
}
LOWEST_BASS = 28

# The hand drums in sixteenths, see score.steps()
SHAKERS = {"shaker": ["x.oxx.oxx.oxx.ox"]}
TURNING = SHAKERS | {
    "conga": ["......x.x.....x.", "...x..x.......xx"],
    "low conga": ["x.........xx....", "x.........x....."],
    "slap": ["....o.......o...", "....o..g....o..g"],
}
BLOCKS = {"block": ["x..x...x..x.x...", ""]}
EIGHTHS = {
    "shaker": ["x.o.x.o.x.o.x.o."],
    "conga": ["......x.......x.", "......x...x...x."],
    "low conga": ["x.......x......."],
    "slap": ["....o.......o..."],
}
QUARTERS = {
    "shaker": ["o...o...o...o..."],
    "conga": ["........x......."],
    "low conga": ["x..............."],
}
DRUMS: Patterns = {
    "theme": TURNING,
    "theme goes on": TURNING | BLOCKS,
    "riff": TURNING | {"block": ["x..x...x..x.x..."]},
    "solo": TURNING,
    "solo goes on": TURNING | BLOCKS,
    "half speed": EIGHTHS,
    "middle": EIGHTHS | {"slap": [""]},
    "middle goes on": EIGHTHS,
    "last": TURNING | BLOCKS,
    "last goes on": EIGHTHS | BLOCKS,
    "slow riff": QUARTERS,
}
TURN = {"conga": "x..x..x.x.x.x...", "low conga": "..........x...xx"}
LAST_TURN = {"conga": "x.....x.........", "low conga": "..........x....."}
FILLS: Fills = {
    ("opening", 4): {"shaker": "o.g.o.g.o.g.o.g."},
    ("opening", 5): {"shaker": "o.goo.goo.goo.go", "low conga": "o.........o....."},
    ("opening", 6): {name: bars[0] for name, bars in TURNING.items()},
    ("opening", 7): {name: bars[-1] for name, bars in TURNING.items()},
    ("theme", 7): TURN,
    ("theme goes on", 7): TURN,
    ("riff", 7): TURN,
    ("solo", 7): TURN,
    ("solo goes on", 7): LAST_TURN,
    ("middle goes on", 7): LAST_TURN | {"shaker": "o...o..........."},
    ("free", 10): {"shaker": "g.g.g.g.g.g.g.g."},
    ("free", 11): {"shaker": "g.ggo.ggo.ggo.go", "conga": "............x.x."},
    ("last", 7): TURN,
    ("last goes on", 7): LAST_TURN,
    ("end", 0): {"shaker": "o.......o.......", "low conga": "o..............."},
    ("end", 1): {"shaker": "o.......o......."},
    ("end", 2): {"shaker": "o...............", "low conga": "o..............."},
    ("end", 3): {"shaker": "o..............."},
}
# the wheel stands still: the notes of the last chord stop one after the other
LAST_CHORD = {"G4": 1.8, "D4": 2.3, "B3": 2.8, "E3": 3.3, "G2": 3.7}  # beats


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1977)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        for part, bars, bottom in CHORDS.get(section, []):
            band.chords(part, bar, bars[number % len(bars)], bottom)
        if section in BASSES:
            rhythm, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, rhythm, above, LOWEST_BASS)
    for name, length in LAST_CHORD.items():
        stroke = Stroke((len(score.bars) - 1) * BEATS, length, pitch(name), 50)
        score.note("held", stroke, 0.006)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def hand(part: str, level: float, pan: float, low: float, high: float) -> Track:
    """A hand drum."""
    sound = Instrument(part, STANDARD_KIT, 110, 64, drums=True)
    return Track(sound, level, room=0.25, low=low, high=high, pan=pan)


def quiet_organ(part: str, level: float) -> Track:
    """The organ behind the others."""
    return Track(
        sampled(part, DRAWBAR_ORGAN),
        level,
        room=0.3,
        low=130,
        high=5000,
        pan=-0.2,
        chorus=0.004,
    )


MIX = Mix(
    tracks={
        "saxophone": Track(
            sampled("saxophone", BARITONE_SAX),
            -18,
            room=0.25,
            low=70,
            high=3000,
            width=0.5,
        ),
        "organ": Track(
            sampled("organ", DRAWBAR_ORGAN),
            -19,
            room=0.25,
            low=150,
            high=6000,
            pan=0.08,
            chorus=0.004,
        ),
        "chords": quiet_organ("chords", -24.5),
        # a track of its own, because long chords need another level than short ones
        "held": quiet_organ("held", -28),
        "brass": Track(
            sampled("brass", BRASS), -19, room=0.3, low=150, high=4000, pan=0.1
        ),
        "low brass": Track(
            sampled("low brass", BRASS), -26, room=0.35, low=140, high=3500, pan=0.22
        ),
        "bass": Track(sampled("bass", FINGER_BASS), -21, low=35, width=0.3, high=3000),
        "conga": hand("conga", -24, 0.2, 120, 5000),
        "low conga": hand("low conga", -23.5, 0.12, 80, 4000),
        "slap": hand("slap", -28.5, 0.25, 150, 5000),
        "shaker": hand("shaker", -35, -0.2, 1500, 8500),
        "block": hand("block", -34.5, -0.3, 300, 3500),
    },
    gains=(
        (0, 2),
        (6, 1),
        (8, 0),
        (84, 0),
        (86, -0.5),
        (103, -0.5),
        (110, 1),
        (112, 4.5),
        (114, 4),
        (114.5, 2.2),
        (116, 2),
    ),
    room=1.6,
)

"""The town at dusk "Neon Permit": G major and E minor, 94 BPM, 104 bars.

Synthwave. The neon signs of the main street flicker on, one after the other: two notes
a third apart take turns in an uneven rhythm, then both stay. The theme has the same
stutter, and the chords below it fall in thirds, G, E, C, A and F. Near the end the
whole street moves up by a third. Bars from 1:

- 1-8 opening: pad and signs, from bar 5 the bass behind a closed filter
- 9-16 the theme on the digital lead, over a galloping bass
- 17-24 it goes on, higher, for three bars with a second voice in thirds
- 25-32 the signs talk across the street, bass and beat only in short strokes
- 33-40 the theme on the pluck, half the beat, the bass walks in half notes
- 41-56 solo of the lead: eight bars over slow chords, eight over quick ones
- 57-72 E minor: a long low line over chords that climb in thirds, then the pluck sings
  and the lead answers
- 73-80 the street without cars: pad, signs and a lead far away
- 81-88 the last theme in thirds, everybody
- 89-96 the theme a minor third higher, in B flat major, and the way back
- 97-104 end: beat and bass leave, the signs go out one by one

The leitmotif G A B D, hidden: the bass in even half notes in bars 33-34 (disguise 1)
and backwards, one long note in each bar, behind a closed filter in bars 97-100 (6).
"""

from typing import NamedTuple

import palette
from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import echo
from score import BEATS, Score, Stroke, Touch, pitch, step
from studio import Mix, Track
from synth import Hat, Kick, Snare

TITLE = "Neon Permit"
TEMPO = 94
SLOWEST = 70  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls

FORM = [
    ("opening", "Gadd6|Em7|Gadd6|Em7|Cmaj9|Am7|Fmaj9|D9sus"),
    ("theme", "Gmaj9|Em9|Cmaj9|Am9|Fmaj9|Am7|Cmaj9|D9sus"),
    ("goes on", "Gmaj9|Em9|Cmaj9|Am9 Bm7|Cadd6|Am7|F|D9sus"),
    ("signs", "Cmaj9|Cmaj9|Am9|Am9|Fmaj9|Fmaj9|D9sus|D9"),
    ("on the pluck", "Gadd6 A9sus|Gadd6/B D9sus|Em9|Cmaj9|Am9|Bm7|Cmaj9|D9sus"),
    ("solo", "Em9|Em9|Cmaj9|Cmaj9|Am9|Am9|D9sus|D9"),
    ("solo moves", "Gmaj9|Em9|C#m7b5|Cmaj9|Am9|Fmaj9|D9sus|B7b9"),
    ("middle", "Em9|Gmaj9|Bm7|Dadd6|Cmaj9|Em7/B|Am9|B7b9"),
    ("middle sings", "Em9|Gmaj9|Bm7|D9|Cmaj9|A9/C#|D9sus|D9"),
    ("quiet", "Cmaj9|Cmaj9|Am7|Am7|Fmaj9|Fmaj9|Cmaj9|D9sus"),
    ("last", "G|Em7|Cadd6|Am7|F|Am7|C|F9sus"),
    ("a third higher", "Bb|Gm7|Ebadd6|Cm7|Am7|C|Am7 Gadd6/B|D9"),
    ("end", "Gmaj9|Em7|Cmaj9|Am7|Gadd6|Em7|Gadd6|G"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
B4 .25 r .25 D5 .25 r .5 B4 2.25 r .5|\
G4 .25 r .25 B4 .25 r .5 G4 1.25 A4 .5 G4 .5 F#4 .5
E4 .25 r .25 G4 .25 r .5 E4 1.75 r 1|r .5 G4 .5 A4 .5 C5 .5 B4 1 A4 1
A4 .25 r .25 C5 .25 r .5 A4 1.75 r .5 B4 .5|C5 .25 r .25 E5 .25 r .5 C5 1.75 r 1
D5 1.5 B4 .5 G4 1 E4 1|A4 2.5 r 1.5"""
GOES_ON = """\
B4 .25 r .25 D5 .25 r .5 B4 1.25 r .5 D5 .5 E5 .5|\
G5 1.5 E5 .5 B4 1.5 r .5
E5 1 D5 .5 B4 .5 G4 1 r 1|A4 1.5 G4 .5 B4 1 F#4 1
E4 .25 r .25 G4 .25 r .5 E4 1.25 G4 .5 A4 .5 B4 .5|\
C5 1.5 A4 .5 r .5 B4 .5 G4 .5 E4 .5
A4 1 C5 1.5 A4 .5 F4 1|G4 1 E4 .5 D4 1.5 r 1"""
ACROSS = """\
r 4|r .5 B4 .5 D5 .5 B4 .5 G4 1.5 r .5
r 4|r .5 B4 .5 C5 .5 B4 .5 E4 1.5 r .5
r 4|r .5 G4 .5 A4 .5 G4 .5 C4 1.5 r .5
r 2 E4 .5 G4 .5 A4 1|C5 .5 A4 .5 F#4 1 r 2"""
ON_THE_PLUCK = """\
B4 .25 r .25 D5 .25 r .5 B4 1.25 D5 .5 E5 .5 r .5|D5 1 B4 .5 G4 .5 A4 1 r 1
G4 1 B4 .5 D5 1 B4 .5 r 1|E5 1 D5 .5 B4 .5 G4 1 r 1
C5 .25 r .25 E5 .25 r .5 C5 1.25 B4 .5 A4 .5 r .5|F#4 .5 A4 .5 D5 1 B4 1 r 1
E4 .5 G4 .5 B4 1.5 G4 .5 r 1|A4 2 r 2"""
SOLO = """\
r 1 G4 .25 A4 .25 B4 .25 F#5 .75 E5 .5 D5 .25 B4 .75|r 2.5 B4 .25 D5 .25 E5 .5 G5 .5
G5 .25 F#5 .25 E5 .75 D5 .25 B4 1 r 1.5|\
r .5 G4 .25 r .25 G4 .25 B4 .5 r .25 C5 .25 C#5 .25 D5 1.5
E5 .75 C5 .25 A4 .5 G4 .5 r .5 A4 .25 C5 .25 E5 1|\
G5 .5 E5 .25 C5 .25 D#5 .25 E5 .75 r 2
r .5 A4 .5 C5 .25 E5 .5 D5 .25 r .25 A4 .25 G4 .5 E4 1|\
F#4 .25 r .25 A4 .25 r .5 F#4 .75 r 2"""
SOLO_MOVES = """\
B4 .5 D5 .5 G5 .75 F#5 .25 D5 .5 B4 .25 D5 .25 A5 1|G5 .5 F#5 .25 E5 .25 B4 1 r 2
r .5 E5 .25 G5 .25 B5 .75 A5 .25 G5 .5 E5 .5 C#5 1|\
D5 .75 B4 .25 G4 1 r .75 E4 .25 G4 .5 B4 .5
E5 .25 r .25 C5 .25 r .25 E5 .25 C5 .25 r .25 E5 .25 C5 .25 A4 .75 r 1|\
r 1 B4 .25 C5 .25 E5 .25 G5 1 E5 .25 D5 .5 A4 .5
E5 1.5 D5 .5 C5 .25 D5 .25 C5 .25 A4 .75 r .5|\
B4 .5 D#5 .5 F#5 .5 A5 .5 G5 .25 F#5 .75 r 1"""
MIDDLE = """\
B4 3 A4 .5 G4 .5|F#4 2.5 r .5 D4 .5 G4 .5
A4 2 F#4 1 D4 1|E4 3 r 1
G4 1.5 A4 .5 B4 2|D5 1.5 E5 .5 B4 1 r 1
C5 2 B4 .5 A4 .5 E4 1|D#4 1 F#4 1 A4 1 r 1"""
MIDDLE_SINGS = """\
r 1 B4 1 E5 1.5 D5 .5|B4 2 D5 1 r 1
r 1 F#4 1 D5 1.5 B4 .5|A4 2 F#4 1 r 1
r 1 G4 1 E5 1.5 D5 .5|C#5 2 E5 1 r 1
D5 1.5 C5 .5 A4 1 G4 1|A4 2.5 r 1.5"""
MIDDLE_ANSWERS = """\
r 4|r 3 F#4 .5 A4 .5
r 4|r 3 A4 .5 C5 .5
r 4|r 3 G4 .5 A4 .5
r 4|r 2.5 D5 .5 C5 .5 A4 .5"""
FAR = """\
r 4|r 1 D5 1.5 B4 .5 G4 1
r 4|r 1 C5 1.5 B4 .5 E4 1
r 4|r 1 A4 1.5 G4 .5 C4 1
r 4|r 4"""
LAST_END = "D5 1.5 B4 .5 G4 1 E4 1|G4 2.5 r 1.5"
LAST = "|".join([*THEME.replace("\n", "|").split("|")[:6], LAST_END])
THIRD_HIGHER = """\
D5 .25 r .25 F5 .25 r .5 D5 2.25 r .5|\
Bb4 .25 r .25 D5 .25 r .5 Bb4 1.25 C5 .5 Bb4 .5 A4 .5
G4 .25 r .25 Bb4 .25 r .5 G4 1.75 r 1|r .5 Bb4 .5 C5 .5 Eb5 .5 D5 1 C5 1"""
WAY_BACK = """\
C5 .25 r .25 E5 .25 r .5 C5 1.25 E5 .5 D5 .5 r .5|G5 1.5 E5 .5 D5 1 B4 1
C5 1 B4 1 D5 1 B4 1|A4 1.5 G4 .5 E4 1 r 1"""
MOTIF_BACKWARDS = "D5 3.5 r .5|B4 3.5 r .5|A4 3.5 r .5|G4 3 r 1"
LEADS = {
    "theme": THEME,
    "goes on": GOES_ON,
    "signs": ACROSS,
    "on the pluck": ON_THE_PLUCK,
    "solo": SOLO,
    "solo moves": SOLO_MOVES,
    "middle": MIDDLE,
    "middle sings": MIDDLE_SINGS,
    "quiet": FAR,
    "last": LAST,
    "a third higher": f"{THIRD_HIGHER}|{WAY_BACK}",
}


def _bars(text: str, first: int, last: int) -> str:
    return "|".join(text.replace("\n", "|").split("|")[first:last])


SUNG = Touch(1, 3, 0, 0.005)
STRUCK = Touch(1.1, 3, 0, 0.005)
FREE = Touch(0.94, 4, 0.01, 0.008)
A_THIRD_DOWN = -2  # steps of the key
# The second voice, a third below the lead: section, bar, notes, key, velocity
SECOND_VOICE = [
    ("goes on", 4, _bars(GOES_ON, 4, 6), "G", 74),
    ("goes on", 6, _bars(GOES_ON, 6, 7), "C", 74),
    ("last", 0, _bars(LAST, 0, 4), "G", 78),
    ("last", 4, _bars(LAST, 4, 7), "C", 78),
    ("last", 7, _bars(LAST, 7, 8), "Bb", 78),
    ("a third higher", 0, THIRD_HIGHER, "Bb", 78),
    ("a third higher", 4, WAY_BACK, "G", 74),
]
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("lead", "theme", THEME, 82, SUNG),
    ("lead", "goes on", GOES_ON, 83, SUNG),
    ("lead", "signs", ACROSS, 76, SUNG),
    ("pluck lead", "on the pluck", ON_THE_PLUCK, 84, STRUCK),
    ("lead", "solo", SOLO, 86, FREE),
    ("lead", "solo moves", SOLO_MOVES, 88, FREE),
    ("lead", "middle", MIDDLE, 82, SUNG),
    ("pluck lead", "middle sings", MIDDLE_SINGS, 86, STRUCK),
    ("lead", "middle sings", MIDDLE_ANSWERS, 70, SUNG),
    ("far lead", "quiet", FAR, 76, SUNG),
    ("lead", "last", LAST, 86, SUNG),
    ("lead", "a third higher", f"{THIRD_HIGHER}|{WAY_BACK}", 87, SUNG),
    ("far lead", "end", MOTIF_BACKWARDS, 72, SUNG),
]


class Sign(NamedTuple):
    """A sign that flickers on, two notes a third apart, and stays for some beats."""

    bar: int  # of the section
    beat: float
    third: str
    stays: float
    flicker: str = "l..u.l.u"  # sixteenths: the lower or the upper note, or a rest


QUICK, LAZY, NEARLY = "lu.l.u", "l...u.l...u.", "l..u"
SIGNS: dict[str, list[Sign]] = {
    "opening": [
        Sign(0, 0, "G4 B4", 5),
        Sign(1, 1.5, "B4 D5", 4, QUICK),
        Sign(2, 2, "E4 G4", 5, LAZY),
        Sign(4, 0, "G4 B4", 2),
        Sign(4, 3, "E4 G4", 3, NEARLY),
        Sign(5, 2, "C5 E5", 3, QUICK),
        Sign(6, 1, "A4 C5", 4),
        Sign(7, 1.5, "E4 G4", 1.5, NEARLY),
    ],
    "theme": [Sign(2, 2.5, "B4 D5", 1.5, QUICK), Sign(7, 1.5, "C5 E5", 1, QUICK)],
    "goes on": [Sign(1, 2.5, "G4 B4", 1.5, QUICK), Sign(6, 2.5, "C5 E5", 1.5, QUICK)],
    "signs": [
        Sign(0, 0, "E4 G4", 1.5),
        Sign(0, 2.5, "B4 D5", 1.5, NEARLY),
        Sign(1, 3, "G4 B4", 1, NEARLY),
        Sign(2, 0, "C5 E5", 1.5),
        Sign(2, 2.5, "G4 B4", 1.5, QUICK),
        Sign(4, 0, "A4 C5", 1.5),
        Sign(4, 2, "E5 G5", 2, "l.u.lu"),
        Sign(5, 3, "C5 E5", 1, NEARLY),
        Sign(6, 0, "E4 G4", 1.5, QUICK),
    ],
    "quiet": [
        Sign(0, 0, "E4 G4", 5, LAZY),
        Sign(1, 3, "G4 B4", 2, NEARLY),
        Sign(2, 1, "C5 E5", 4),
        Sign(4, 0, "A4 C5", 5, LAZY),
        Sign(5, 3, "E4 G4", 2, NEARLY),
        Sign(6, 1, "B4 D5", 3),
        Sign(7, 0.5, "A4 C5", 2, QUICK),
    ],
    "last": [Sign(2, 2.5, "B4 D5", 1.5, QUICK)],
    "end": [
        Sign(0, 0.5, "B4 D5", 3),
        Sign(1, 2, "G4 B4", 3, QUICK),
        Sign(2, 2, "E4 G4", 3),
        Sign(4, 0, "B4 D5", 4),
        Sign(5, 1, "G4 B4", 4, LAZY),
        Sign(6, 1.5, "D4", 1.5, "l..l.l"),
    ],
}

# The arpeggio of the pluck: pairs of neighbours, see Band.gears()
ARPEGGIOS: dict[str, tuple[int, list[str]]] = {
    "goes on": (62, ["01-01-12-12-23--", "21-21-10-10-01--"]),
    "solo": (62, ["0---1-0---1-0---", "1---2-1---2-1---"]),
    "solo moves": (62, ["01-12-01-12-0-1-", "12-23-12-23-1-2-"]),
    "middle": (64, ["0-------1-------", "2-------1---0---"]),
    "last": (62, ["01-01-12-12-23--", "32-32-21-21-10--"]),
    "a third higher": (62, ["01-12-23-12-01--", "12-23-34-23-12--"]),
    "end": (62, ["0--1----0--1----", "0-----1---------", "", "", "", "", "", ""]),
}

# The pad: rhythms for bars that come in turn
HELD = [Hit(0, 4, 74), Hit(2, 2, 74)]  # the second one for a second chord
PADS: dict[str, list[list[Hit]]] = {section: [HELD] for section, _ in FORM} | {
    "signs": [[Hit(0, 1.5, 74)], [Hit(0, 4, 60)]],
    "end": [HELD] * 7 + [[]],
}

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[list[Hit], list[int]]


def _figure(beats: list[float], above: list[int], length: float = 0.22) -> Figure:
    hits = [Hit(at, length, 90 if at % 1 == 0 else 74) for at in beats]
    return hits, above


GALLOP = [beat + part for beat in range(BEATS) for part in (0, 0.5, 0.75)]
GALLOPS = [
    _figure(GALLOP, [0, 0, 0, 0, 0, 12, 0, 0, 0, 0, 7, 12]),
    _figure(GALLOP, [0, 0, 0, 0, 0, 12, 0, 0, 0, 0, 7, LEADING]),
]
EIGHTHS = [number / 2 for number in range(8)]
CLOSED = [_figure(EIGHTHS, [0] * 8, 0.35)]
OCTAVES = [
    _figure(EIGHTHS, [0, 12, 0, 12, 0, 12, 0, 12], 0.3),
    _figure([*EIGHTHS, 3.75], [0, 12, 0, 12, 0, 12, 0, 7, LEADING]),
]
SHORT_STROKES = [_figure([0, 0.75, 1.5], [0, 0, 12], 0.3), _figure([0], [0], 1.5)]
WALK: Figure = ([Hit(0, 1.8, 86), Hit(2, 1.8, 82)], [0, 0])
WALK_ON: Figure = ([Hit(0, 1.8, 86), Hit(2, 1.7, 80)], [0, 7])
PUSHED = [
    _figure([0, 1.5, 2.5, 3.5], [0, 0, 7, 12], 0.7),
    _figure([0, 1.5, 2.5, 3.5], [0, 0, 7, LEADING], 0.7),
]
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + CLOSED * 4,
    "theme": GALLOPS,
    "goes on": [*GALLOPS, *OCTAVES],
    "signs": SHORT_STROKES,
    "on the pluck": [WALK, WALK, *[WALK_ON] * 6],
    "solo": CLOSED * 4 + OCTAVES * 2,
    "solo moves": GALLOPS,
    "middle": PUSHED,
    "middle sings": [*PUSHED, *PUSHED, *GALLOPS, *GALLOPS],
    "quiet": [NONE],
    "last": GALLOPS,
    "a third higher": [*OCTAVES, *GALLOPS],
    "end": [GALLOPS[0], CLOSED[0], _figure([0, 1.5], [0, 0], 0.9), WALK_ON]
    + [NONE] * 4,
}
LOWEST_BASS = 31

# Drums in sixteenths, see score.steps()
BEAT = {
    "kick": ["x.......x.......", "x.......x.x....."],
    "snare": ["....x.......x..."],
    "hat": ["o.g.o.g.o.g.o.g."],
}
DRUMS: Patterns = {
    "theme": BEAT,
    "goes on": BEAT | {"hat": ["o.ggo.ggo.ggo.gg"]},
    "signs": {
        "kick": ["x..x..x.........", "x..............."],
        "rim": ["", "............o.o."],
        "hat": ["o.g.o.g.o.g.o.g."],
    },
    "on the pluck": {
        "kick": ["x...............", "x.........o....."],
        "snare": ["........x......."],
        "hat": ["o...g...o...g..."],
    },
    "solo": {
        "kick": ["x.....x.x.......", "x.....x.x.....o."],
        "rim": ["....x.......x...", "....x.......x..g"],
        "hat": ["..o...o...o...o."],
    },
    "solo moves": BEAT
    | {
        "kick": ["x.....x.x.......", "x.....x.x.....o."],
        "hat": ["o.ogo.ogo.ogo.og"],
    },
    "middle": {
        "kick": ["x.....x.........", "x.....x...o....."],
        "snare": ["........x......."],
        "hat": ["o...o...o...o..."],
    },
    "middle sings": {
        "kick": ["x.....x...x....."],
        "snare": ["....x.......x..."],
        "hat": ["o.g.o.g.o.g.o.g."],
    },
    "last": BEAT | {"hat": ["o.ggo.ggo.ggo.gg"], "rim": ["", ".......g..g....."]},
    "a third higher": BEAT
    | {"kick": ["x...x...x...x..."], "hat": ["g.o.g.o.g.o.g.o."]},
}
FILLS: Fills = {
    ("opening", 4): {"hat": "g...g...g...g..."},
    ("opening", 5): {"hat": "g...g...g...g..."},
    ("opening", 6): {"hat": "o.g.o.g.o.g.o.g.", "kick": "o.......o......."},
    ("opening", 7): {
        "hat": "o.g.o.g.o.g.",
        "kick": "o.......",
        "snare": "............o.oo",
    },
    ("theme", 7): {"snare": "....x.......x.go"},
    ("goes on", 7): {"kick": "x.......x.......", "snare": "....x.....g.x.oo"},
    ("signs", 6): {"kick": "x...x...x...x...", "hat": "o.g.o.g.o.g.o.g."},
    ("signs", 7): {"kick": "x.......", "hat": "", "snare": "........o.o.x..."},
    ("on the pluck", 7): {"snare": "........x...o.oo"},
    ("solo", 7): {"snare": "............x.oo"},
    ("solo moves", 7): {"kick": "x...x...x.......", "snare": "....x.....g.x.oo"},
    ("middle", 7): {"snare": "........x.....oo"},
    ("middle sings", 6): {"kick": "x.......x.......", "hat": "o...o...o...o..."},
    ("middle sings", 7): {"kick": "x...............", "snare": "", "hat": ""},
    ("last", 7): {"kick": "x...x...x.x.x...", "snare": "....x.....g.x.oo"},
    ("a third higher", 7): {"kick": "x.......x.......", "snare": "....x.......x..."},
    ("end", 0): {"kick": "x.......x.......", "hat": "o.g.o.g.o.g.o.g."},
    ("end", 1): {"kick": "o.......o.......", "hat": "g...g...g...g..."},
    ("end", 2): {"kick": "o..............."},
}
LAST_CHORD = ("G2", "D3", "G3", "B3", "D4", "A4")


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=1984)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    for section, bar, text, key, velocity in SECOND_VOICE:
        below = step(text, A_THIRD_DOWN, key)
        score.line("second lead", score.sections[section] + bar, below, velocity, SUNG)
    for section, signs in SIGNS.items():
        for sign in signs:
            _switch_on(score, score.sections[section], sign)
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        chords = PADS[section]
        rhythm = chords[number % len(chords)]
        if len(score.chords(bar)) == 1:
            rhythm = rhythm[:1]
        band.chords("pad", bar, rhythm, bottom=54)
        if section in ARPEGGIOS:
            bottom, patterns = ARPEGGIOS[section]
            band.gears("arpeggio", bar, patterns[number % len(patterns)], bottom)
        strokes, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, strokes, above, LOWEST_BASS)
    for name in LAST_CHORD:
        stroke = Stroke((len(score.bars) - 1) * BEATS, 4, pitch(name), 72)
        score.note("pad", stroke, 0)
    drums(score, DRUMS, FILLS)
    return score


def _switch_on(score: Score, first: int, sign: Sign) -> None:
    """The notes take turns, louder and louder, then both stay."""
    notes = [pitch(name) for name in sign.third.split()]
    begin = (first + sign.bar) * BEATS + sign.beat
    for place, sound in enumerate(sign.flicker):
        if sound != ".":
            note = notes[0] if sound == "l" else notes[-1]
            stroke = Stroke(begin + place / 4, 0.16, note, 58 + 1.5 * place)
            score.note("sign", stroke, 0.004)
    for note in notes:
        stroke = Stroke(begin + len(sign.flicker) / 4, sign.stays, note, 76)
        score.note("sign", stroke, 0.002)


# The sound: saw waves, slightly out of tune with each other, behind a filter that is
# half closed
LEAD = palette.LEAD._replace(
    width=0,
    voices=(-9, 0, 9),
    cutoff=1700,
    sweep=0.9,
    fall=0.3,
    release=0.22,
    vibrato=16,
    body=0.5,
)
SINGING_PLUCK = palette.PLUCK._replace(
    cutoff=1500, sweep=2.2, fall=0.12, decay=0.35, sustain=0.3, release=0.35, body=0.5
)
# a soft attack and a short release, so that a sign glows but its flicker stays clear
NEON = palette.PLUCK._replace(
    cutoff=1100,
    sweep=1.6,
    fall=0.2,
    attack=0.02,
    decay=0.5,
    sustain=0.35,
    release=0.28,
    body=0.3,
)
BASS = palette.BASS._replace(cutoff=420, sweep=3, decay=0.18)
# bar, counted from 0: how far the filters of pad, bass and arpeggio are open
OPENING = (
    (0, 0.4),
    (4, 0.6),
    (8, 1),
    (32, 1),
    (33, 0.7),
    (40, 0.7),
    (48, 1),
    (56, 1),
    (57, 0.7),
    (64, 0.9),
    (72, 1),
    (73, 0.5),
    (80, 0.9),
    (81, 1.2),
    (96, 1.3),
    (104, 0.4),
)
MIX = Mix(
    tracks={
        "lead": Track(
            LEAD,
            -18.5,
            room=0.28,
            low=180,
            width=0.8,
            echo=echo(TEMPO, 0.35, 0.22),
            chorus=0.002,
        ),
        "second lead": Track(LEAD, -23.5, room=0.3, low=180, pan=0.12, chorus=0.002),
        "far lead": Track(
            LEAD._replace(cutoff=800, attack=0.05),
            -21,
            room=0.6,
            low=180,
            echo=echo(TEMPO, 0.5, 0.4),
        ),
        "pluck lead": Track(
            SINGING_PLUCK,
            -18.5,
            room=0.3,
            low=180,
            pan=-0.05,
            echo=echo(TEMPO, 0.35, 0.25),
            chorus=0.002,
        ),
        "sign": Track(
            NEON, -23, room=0.4, low=200, pan=0.1, echo=echo(TEMPO, 0.35, 0.22)
        ),
        "arpeggio": Track(
            palette.PLUCK,
            -28,
            room=0.25,
            duck=0.3,
            low=250,
            pan=-0.25,
            opening=OPENING,
            echo=echo(TEMPO, 0.35, 0.2),
        ),
        "pad": Track(
            palette.PAD,
            -24.5,
            room=0.35,
            duck=0.35,
            low=150,
            width=1.3,
            opening=OPENING,
        ),
        "bass": Track(BASS, -22.5, duck=0.4, low=35, width=0.2, opening=OPENING),
        "kick": Track(Kick(0.3, 0.15), -23.5),
        "snare": Track(Snare(0.9, 4500), -28, room=0.5, low=160),
        "rim": palette.KIT["rim"]._replace(level=-30),
        "hat": Track(Hat(0.018, 9000), -37, low=4000, pan=0.18),
    },
    gains=(
        (0, 0),
        (3.5, 0),
        (4, -2),
        (7, -1.5),
        (8, 0),
        (72, 0),
        (73, -2.5),
        (79.5, -2.5),
        (80, 0.7),
        (96, 0.7),
        (97, -1),
        (100, -1),
        (104, -3),
    ),
    room=2.0,
)

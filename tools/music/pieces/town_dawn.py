"""The town at dawn "Shutters Up": A minor and C major, 84 BPM, 92 bars.

Choral minimalism for choir, marimba and cello. Along a street the shutters go up: a row
of short syllables rises, and its last one stays. From section to section more of them
stay open, until every row is a chord. The bass of the theme climbs step by step, too,
and only the last chord of the piece is sung by all voices at once. Bars from 1:

- 1-8 opening: single rows of the choir, then the marimba, one hand after the other
- 9-16 the theme of the sopranos: two notes, then three, then four; the rows answer
- 17-24 the theme climbs further, the cello enters below it
- 25-32 the street: two choirs from both sides, whose rows start closer and closer
  together, over a falling bass
- 33-40 the theme on the cello; broken chords of the marimba, syllables off the beat
- 41-48 the cello goes on, the sopranos join it, the syllables get longer
- 49-56 C major: a long line of the sopranos over open chords, at first no marimba
- 57-64 a cloud: A flat and E flat major, cello and sopranos in turn
- 65-72 the choir alone: one voice after the other stays, chord by chord
- 73-84 the last theme with everybody, all rows open, and four bars at the top
- 85-92 end: marimba and cello leave, the last chord is sung together

The leitmotif, in A minor C D E G, hidden: the top notes of the broken chords of the
marimba in bars 35-36 (disguise 5) and the first notes of its run into bar 73 (4).
"""

from typing import NamedTuple

from arrange import Band, Hit
from palette import MARIMBA, sampled
from score import BEATS, Score, Stroke, Touch, lowest, pitch
from studio import Mix, Track

TITLE = "Shutters Up"
TEMPO = 84
SLOWEST = 63  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
CELLO, CHOIR_AH, CHOIR_OO = 42, 52, 53  # programs

FORM = [
    ("opening", "A9sus|A9sus|Em7|Gadd6|Am9|Gadd6|Fmaj9|E9sus"),
    ("theme", "Am9|Gadd6/B|Cmaj9|D9|Em7|Fmaj9|Gadd6|E9sus"),
    ("climbs", "Am9|Bm7|Cmaj9|D9|Em7|Fmaj9|Dm9 Gadd6|Bbmaj9 E9sus"),
    ("street", "Fmaj9|Cmaj9/E|Dm9|Am7|Bbmaj9|Fmaj9/A|G9sus|E9sus"),
    ("cello", "Am9|D9/F#|Fmaj9|Cmaj9/E|Dm9|Bm7|Fmaj9 Gadd6|Am7"),
    ("cello goes on", "Fmaj9|Gadd6|Am9|D9|Fmaj9|Em7|Dm9 Am7|G9sus"),
    ("middle", "Cmaj9|Gadd6/B|Fmaj9/A|Cadd6/G|Fmaj9|Em7|Dm9|G9sus"),
    ("cloud", "Abmaj9|Ebmaj7/G|Fm9|Cadd6/E|Dm9|Am7|Fmaj9|E9sus E7b9"),
    ("alone", "Am7|Am7|Fmaj9|Fmaj9|Cadd6|Cadd6|Dm9|E9sus"),
    ("last", "Am9|Gadd6/B|Cmaj9|D9|Em7|Fmaj9|Gadd6|Am9 Am7/G"),
    ("top", "Fmaj9|Cmaj9/E|Dm9 Em7|Fmaj9 Gadd6"),
    ("end", "Am9|Gadd6/B|Cadd6|D9|Fmaj9|Gadd6|Em7|A9sus"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
B4 .5 C5 1.5 r 2|B4 .5 C5 .5 D5 2 r 1
B4 .5 C5 .5 D5 .5 E5 1.5 r 1|D5 1 C5 .5 A4 2 r .5
G4 .5 B4 1.5 r 2|G4 .5 B4 .5 C5 2 r 1
A4 .5 B4 .5 D5 .5 E5 1.5 r 1|D5 .5 B4 .5 A4 2 r 1"""
CLIMBS = """\
B4 .5 C5 .5 E5 1.5 r 1.5|A4 .5 B4 .5 D5 2 r 1
B4 .5 D5 .5 E5 .5 G5 1.5 r 1|E5 1 D5 .5 A4 2 r .5
B4 .5 D5 1.5 r 2|C5 .5 D5 .5 E5 2 r 1
F5 .5 E5 .5 C5 .5 D5 1.5 r 1|C5 .5 D5 .5 A4 1 B4 1 r 1"""
CLIMBS_CELLO = """\
E3 3 G3 1|F#3 3 A3 1|G3 2 E3 2|F#3 3 A3 1
G3 3 B3 1|A3 2 C4 2|A3 2 B3 2|D4 2 B3 2"""
CELLO_THEME = """\
B3 .5 C4 2 r 1.5|B3 .5 C4 .5 E4 2 r 1
B3 .5 C4 .5 E4 .5 G4 1.5 r 1|E4 1 D4 .5 G3 2 r .5
A3 .5 E4 1.5 r 2|A3 .5 D4 .5 F#4 2 r 1
E4 .5 C4 .5 A3 1 B3 1 D4 1|C4 1 B3 .5 A3 1.5 r 1"""
CELLO_GOES_ON = """\
C4 1.5 A3 .5 E4 2|D4 1 B3 1 G3 1 r 1
E4 1.5 C4 .5 G4 2|F#4 1 E4 1 A3 1 r 1
A3 .5 C4 .5 E4 1 G4 1 E4 1|D4 1.5 B3 .5 G3 1 r 1
F3 .5 A3 .5 C4 1 E4 1 C4 1|D4 3 r 1"""
JOINING = """\
r 2 C5 1 G4 1|B4 2.5 r 1.5
r 2 C5 1 E5 1|D5 2 C5 1 r 1"""
MIDDLE = """\
G4 1 E5 2 D5 1|B4 3 r 1
A4 1 C5 2 E5 1|D5 1 C5 1 G4 1 r 1
A4 1 G4 .5 A4 .5 C5 2|B4 1 G4 1 D5 1 r 1
E5 1.5 D5 .5 C5 1 A4 1|C5 1 D5 2 r 1"""
CLOUD = """\
r 4|D5 1.5 Bb4 .5 G4 1 r 1
r 4|E5 1.5 D5 .5 C5 1 r 1
r 4|r 1 C5 1 B4 1 G4 1
A4 1 C5 1 E5 2|D5 1 B4 1 B4 1 r 1"""
CLOUD_CELLO = """\
C4 1 Eb4 .5 C4 .5 G4 2|G3 3 r 1
F4 1 Eb4 .5 C4 .5 G4 2|G3 3 r 1
A3 1.5 D4 .5 E4 1 D4 1|E3 3 r 1
C4 2 A3 2|B3 2 G#3 2"""
FAR = """\
r 4|r 1 B4 .5 C5 1.5 r 1
r 4|r 1 G4 .5 A4 .5 C5 1.5 r .5
r 4|r 1 C5 .5 D5 .5 E5 1.5 r .5
r 4|r 4"""
LAST = """\
B4 .5 C5 1.5 r 2|B4 .5 C5 .5 D5 2 r 1
B4 .5 C5 .5 D5 .5 E5 1.5 r 1|F#5 1 E5 .5 A4 2 r .5
B4 .5 D5 1.5 r 2|C5 .5 D5 .5 E5 2 r 1
A4 .5 B4 .5 D5 .5 G5 1.5 r 1|E5 1 D5 .5 C5 1.5 r 1"""
LAST_CELLO = """\
r 2 E3 1 G3 1|D4 3 r 1|r 2 G3 1 B3 1|C4 3 A3 1
r 2 E3 1 G3 1|C4 3 r 1|r 2 B3 1 D4 1|C4 2 E4 2"""
TOP = "C5 1 E5 1 F5 2|G5 2 E5 1 D5 1|F5 1 E5 .5 D5 .5 E5 1 B4 1|C5 2 D5 2"
TOP_CELLO = "A3 2 C4 2|G3 3 B3 1|A3 2 G3 2|A3 2 B3 2"
END = """\
B4 .5 C5 1.5 r 2|r 4|r 4|r 4
G4 .5 A4 .5 C5 2 r 1|r 4|r 1 B4 .5 D5 .5 E5 2|r 4"""
END_CELLO = "r 4|r 4|B3 .5 C4 .5 D4 .5 E4 1.5 r 1|D4 1 C4 .5 A3 2 r .5"
LEADS = {
    "theme": THEME,
    "climbs": CLIMBS,
    "cello": CELLO_THEME,
    "cello goes on": CELLO_GOES_ON,
    "middle": MIDDLE,
    "cloud": CLOUD,
    "last": LAST,
    "top": TOP,
    "end": END,
}
# broken chords of the marimba, whose top notes are a melody
BROKEN = """\
E4 .5 G4 .5 B4 1 A4 .5 E4 .5 C5 1|F#4 .5 A4 .5 E5 1 A4 .5 F#4 .5 C5 1
F4 .5 A4 .5 C5 1 A4 .5 F4 .5 D5 1|E4 .5 B4 .5 E5 1 B4 .5 E4 .5 G5 1
D4 .5 A4 .5 E5 1 A4 .5 D4 .5 C5 1|F#4 .5 A4 .5 D5 1 F#4 .5 D4 .5 B4 1
F4 .5 A4 .5 C5 1 B4 .5 G4 .5 E5 1|E4 .5 G4 .5 C5 1 G4 .5 E4 .5 A4 1"""
RUN = "r 2 C4 .25 D4 .25 E4 .25 G4 .25 A4 .25 B4 .25 D5 .25 E5 .25"

SUNG = Touch(1.02, 3, -0.06, 0.012)
BOWED = Touch(1.05, 2, -0.2, 0.012)
RINGING = Touch(1.2, 3, 0, 0.01)
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("sopranos", "theme", 0, THEME, 72, SUNG),
    ("sopranos", "climbs", 0, CLIMBS, 74, SUNG),
    ("low cello", "climbs", 0, CLIMBS_CELLO, 62, BOWED),
    ("cello", "cello", 0, CELLO_THEME, 78, BOWED),
    ("marimba", "cello", 0, BROKEN, 68, RINGING),
    ("cello", "cello goes on", 0, CELLO_GOES_ON, 80, BOWED),
    ("sopranos", "cello goes on", 4, JOINING, 62, SUNG),
    ("sopranos", "middle", 0, MIDDLE, 74, SUNG),
    ("sopranos", "cloud", 0, CLOUD, 72, SUNG),
    ("cello", "cloud", 0, CLOUD_CELLO, 74, BOWED),
    ("sopranos", "alone", 0, FAR, 60, SUNG),
    ("marimba", "alone", 7, RUN, 66, RINGING),
    ("sopranos", "last", 0, LAST, 80, SUNG),
    ("low cello", "last", 0, LAST_CELLO, 70, BOWED),
    ("sopranos", "top", 0, TOP, 84, SUNG),
    ("low cello", "top", 0, TOP_CELLO, 72, BOWED),
    ("sopranos", "end", 0, END, 62, SUNG),
    ("cello", "end", 0, END_CELLO, 66, BOWED),
]


class Row(NamedTuple):
    """The syllables of a shutter that goes up; the last ones stay open."""

    bar: int  # of the section
    beat: float
    notes: str
    until: float = BEATS  # the beat, counted in its bar, that ends the open ones


class Rows(NamedTuple):
    """The rows of a section."""

    part: str
    stays: int  # how many syllables of each row stay open
    velocity: float
    rows: list[Row]
    step: float = 0.5  # beats between two syllables


SYLLABLE = 0.34  # beats that a short one is held
ROWS: dict[str, list[Rows]] = {
    "opening": [
        Rows(
            "rows",
            1,
            66,
            [
                Row(0, 0, "A3 D4 E4 G4"),
                Row(1, 1, "A3 E4 G4 B4", 4.5),
                Row(2, 0.5, "B3 E4 G4 D5"),
                Row(3, 0, "D4 G4 B4"),
                Row(3, 2, "D4 G4 B4 E5"),
                Row(4, 0.5, "A3 C4 E4 G4"),
                Row(5, 0, "B3 D4 G4"),
                Row(5, 2, "D4 G4 B4"),
                Row(6, 0.5, "A3 C4 E4 C5"),
                Row(7, 0, "B3 D4 F#4"),
                Row(7, 2, "D4 F#4 A4"),
            ],
        )
    ],
    "theme": [
        Rows(
            "rows",
            1,
            82,
            [
                Row(0, 2, "A3 E4 G4"),
                Row(1, 3, "D4 G4"),
                Row(2, 3, "E4 G4"),
                Row(4, 2, "B3 D4 G4"),
                Row(5, 3, "C4 E4"),
                Row(6, 3, "B3 D4"),
                Row(7, 2.5, "B3 D4 F#4"),
            ],
        )
    ],
    "climbs": [
        Rows(
            "rows",
            2,
            82,
            [
                Row(0, 2.5, "C4 E4 G4"),
                Row(1, 2.5, "B3 D4 F#4"),
                Row(2, 2.5, "C4 E4 G4"),
                Row(4, 2, "B3 D4 G4 B4"),
                Row(5, 2.5, "C4 E4 A4"),
                Row(6, 3, "D4 G4"),
                Row(7, 2.5, "B3 D4 F#4"),
            ],
        )
    ],
    # the right side of the street starts half a beat earlier every two bars
    "street": [
        Rows(
            "left row",
            2,
            72,
            [
                Row(0, 0, "F3 C4 G4", 2),
                Row(1, 0, "E3 C4 G4", 2),
                Row(2, 0, "D3 A3 F4", 2),
                Row(3, 0, "A3 E4 G4", 2),
                Row(4, 0, "Bb3 D4 F4", 2.5),
                Row(5, 0, "A3 C4 F4", 2.5),
                Row(6, 0, "G3 C4 F4 A4", 3.5),
                Row(7, 0, "E3 B3 D4 F#4", 3.5),
            ],
        ),
        Rows(
            "right row",
            2,
            72,
            [
                Row(0, 2, "C4 G4 E5"),
                Row(1, 2, "G4 B4 D5"),
                Row(2, 1.5, "E4 A4 C5"),
                Row(3, 1.5, "C4 G4 B4"),
                Row(4, 1, "D4 F4 A4"),
                Row(5, 1, "E4 G4 C5"),
                Row(6, 0.5, "F4 A4 C5 D5", 3.5),
                Row(7, 0.25, "D4 F#4 A4 B4", 3.5),
            ],
        ),
    ],
    "alone": [
        Rows(
            "rows",
            4,
            64,
            [
                Row(0, 0, "A3 C4 E4 G4", 7.5),
                Row(2, 0, "F3 C4 E4 G4", 7.5),
                Row(4, 0, "E3 C4 G4 A4", 7.5),
                Row(6, 0, "D3 A3 C4 F4"),
                Row(7, 0, "E3 B3 D4 A4", 3.5),
            ],
            1,
        )
    ],
    "last": [
        Rows(
            "rows",
            4,
            72,
            [
                Row(0, 2, "A3 C4 E4 G4"),
                Row(1, 2, "B3 D4 G4 B4"),
                Row(2, 2, "G3 B3 E4 G4"),
                Row(3, 2, "A3 D4 F#4"),
                Row(4, 2, "B3 D4 E4 G4"),
                Row(5, 2, "A3 C4 E4 A4"),
                Row(6, 2, "B3 D4 G4 B4"),
                Row(7, 2, "G3 C4 E4 A4"),
            ],
        )
    ],
    "end": [
        Rows(
            "rows",
            4,
            62,
            [
                Row(0, 2, "A3 C4 E4 G4"),
                Row(1, 1, "B3 D4 G4 B4"),
                Row(2, 2, "C4 E4 G4 A4", 4.4),
                Row(3, 2, "A3 D4 E4 F#4"),
                Row(4, 2, "A3 C4 E4 G4"),
                Row(5, 0.5, "B3 D4 G4 B4", 4.4),
                Row(6, 0, "E3 B3 D4 G4", 3.8),
            ],
        )
    ],
}
TOGETHER = ("A2", "E3", "A3", "D4", "G4", "E5")

# The chords of the choir: part, lowest note and rhythms for bars that come in turn
CHORDS: dict[str, tuple[str, int, list[list[Hit]]]] = {
    "cello": (
        "rows",
        55,
        [
            [Hit(2.5, 0.35, 56), Hit(3, 0.35, 60)],
            [Hit(1.5, 0.35, 54), Hit(3, 0.35, 58), Hit(3.5, 0.35, 54)],
        ],
    ),
    "cello goes on": (
        "rows",
        55,
        [
            [Hit(0.5, 0.8, 54), Hit(2, 0.35, 54), Hit(2.5, 1.3, 58)],
            [Hit(0, 0.35, 54), Hit(0.5, 1.3, 58), Hit(2.5, 1.4, 56)],
        ],
    ),
    "middle": ("open choir", 52, [[Hit(0, 4, 62)]]),
    "cloud": ("open choir", 52, [[Hit(0, 4, 60)]]),
    "last": ("open choir", 52, [[Hit(0, 4, 64)]]),
    "top": ("open choir", 55, [[Hit(0, 2, 70), Hit(2, 2, 70)]]),
}
# The two hands of the marimba, see Band.gears(): the lowest note and a pattern for bars
# that come in turn; each hand plays in the rests of the other
Hands = tuple[int, list[str]]
RIGHT: dict[str, Hands] = {
    "opening": (64, ["", "", "", "", "0-----1---------", "0-----1---2-----"]),
    "theme": (64, ["0--1--2-0--1--2-", "1--2--3-1--2--0-"]),
    "climbs": (64, ["0--2--1-3--2--1-", "0--1--2-3---2-1-"]),
    "street": (69, ["0---1---0---2---", "1---0---2---1---"]),
    "cello goes on": (62, ["0-2-3-1-2-3-1-0-", "1-3-2-4-1-0-2-3-"]),
    "middle": (67, ["", "", "", "", "0-----2-----1---", "1-----0-----2---"]),
    "cloud": (62, ["0--1--2---3---2-", "0--1--2-------1-"]),
    "last": (64, ["0--1--2-3--2--1-", "0--2--1-3--1--2-"]),
    "top": (64, ["3-1-4-2-5-3-4-2-"]),
}
LEFT: dict[str, Hands] = {
    "opening": (52, ["", "", "", "", "", "", "0-----1---0-----", "0-----1---2---1-"]),
    "climbs": (52, ["--0--1----0--1--", "--1--0----1--2--"]),
    "last": (52, ["--0--1----0--1--", "--1--0--1---2-0-"]),
    "top": (52, ["-0---1---2---1--"]),
    "end": (57, ["0--1--2---1-----", "0--1--2---------", "0-----1---------", ""]),
}
RING = 0.9  # beats

# The basses of the choir, or the cello when they rest: (beat, length, velocity)
SPOKEN = [Hit(0, 0.4, 66), Hit(1.5, 0.35, 58), Hit(2, 1.6, 64)]
SPOKEN_LATE = [Hit(0, 1.2, 66), Hit(1.5, 0.35, 58), Hit(3, 0.8, 60)]
LONG = [Hit(0, 3.8, 62)]
BASSES: dict[str, tuple[str, list[list[Hit]]]] = {
    "theme": ("basses", [SPOKEN, SPOKEN_LATE]),
    "climbs": ("basses", [SPOKEN_LATE, SPOKEN]),
    "street": ("basses", [[Hit(0, 1.8, 62)]]),
    "cello": ("basses", [[Hit(0, 3, 62)]]),
    "cello goes on": ("basses", [SPOKEN_LATE]),
    "middle": ("low cello", [LONG]),
    "cloud": ("basses", [LONG]),
    "alone": ("basses", [LONG]),
    "last": ("basses", [LONG]),
    "top": ("basses", [LONG]),
    "end": ("basses", [LONG, LONG, LONG, LONG, LONG, [], [], []]),
}
# so that the bass of the theme climbs from A2 to G3 without a jump
LOWEST_BASS = 45
LOWER = {
    "street": 43,
    "middle": 40,
    "cloud": 43,
}  # sections in which it goes further down
HELD_AT_FIRST = (("A2", 1, 1), ("E3", 2, 1), ("G2", 3, 1))  # note, bar, bars


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=630)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    for section, choirs in ROWS.items():
        for rows in choirs:
            _go_up(score, score.sections[section], rows)
    for name, bar, bars in HELD_AT_FIRST:
        stroke = Stroke(bar * BEATS, bars * BEATS - 0.2, pitch(name), 54)
        score.note("basses", stroke, 0.012)
    accompany(score)
    for name in TOGETHER:
        stroke = Stroke((len(score.bars) - 1) * BEATS, 4.2, pitch(name), 62)
        score.note("rows", stroke, 0.008)
    return score


def _go_up(score: Score, first: int, rows: Rows) -> None:
    for bar, beat, names, until in rows.rows:
        notes = names.split()
        for number, name in enumerate(notes):
            at = beat + number * rows.step
            stays = number >= len(notes) - rows.stays
            length = until - at if stays else SYLLABLE
            stroke = Stroke(
                (first + bar) * BEATS + at, length, pitch(name), rows.velocity + number
            )
            score.note(rows.part, stroke, 0.01)


def accompany(score: Score) -> None:
    """The chords and basses of the choir and the hands of the marimba."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in CHORDS:
            part, bottom, rhythms = CHORDS[section]
            band.chords(part, bar, rhythms[number % len(rhythms)], bottom, 0.01)
        for hand, players in (("marimba", RIGHT), ("left hand", LEFT)):
            if section in players:
                bottom, patterns = players[section]
                band.gears(hand, bar, patterns[number % len(patterns)], bottom, RING)
        if section in BASSES:
            part, rhythms = BASSES[section]
            bottom = LOWER.get(section, LOWEST_BASS)
            _basses(score, part, bar, rhythms[number % len(rhythms)], bottom)


def _basses(score: Score, part: str, bar: int, rhythm: list[Hit], bottom: int) -> None:
    """The lowest note of each chord; a second chord always gets its stroke."""
    for low, _, start, length in score.chords(bar):
        strokes = [hit for hit in rhythm if start <= hit.beat < start + length]
        if rhythm and not strokes:
            strokes = [rhythm[0]._replace(beat=start)]
        for beat, held, velocity in strokes:
            held_here = min(held, start + length - beat)
            stroke = Stroke(
                bar * BEATS + beat, held_here, lowest(low, bottom), velocity
            )
            score.note(part, stroke, 0.012)


def voices(part: str, level: float, pan: float = 0, program: int = CHOIR_OO) -> Track:
    """A group of the choir."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.32, low=90, high=6000, pan=pan, width=0.8)


MIX = Mix(
    tracks={
        "sopranos": voices("sopranos", -18.5),
        "rows": voices("rows", -22, -0.08),
        "left row": voices("left row", -21, -0.28),
        "right row": voices("right row", -21, 0.28),
        "open choir": voices("open choir", -26, program=CHOIR_AH),
        "basses": voices("basses", -24.5)._replace(low=60, width=0.4),
        "cello": Track(
            sampled("cello", CELLO), -18.5, room=0.4, low=80, high=5500, width=0.4
        ),
        "low cello": Track(
            sampled("low cello", CELLO),
            -25,
            room=0.35,
            low=60,
            high=4000,
            pan=-0.12,
            width=0.4,
        ),
        "marimba": Track(
            sampled("marimba", MARIMBA), -23, room=0.35, low=120, pan=0.18, width=0.7
        ),
        "left hand": Track(
            sampled("left hand", MARIMBA), -25.5, room=0.35, low=90, pan=0.1, width=0.7
        ),
    },
    gains=((0, 0), (84, 0), (88, -1), (90, -3.5), (92, -4.5)),
    room=2.3,
)

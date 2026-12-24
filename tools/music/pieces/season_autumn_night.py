"""A night in autumn "Runoff": A minor and F major, 78 BPM, 88 bars.

A cello and a piano alone, with the melodies of the day in autumn. Runoff is the water
that a city has to lead away after the rain. The rain has almost stopped: in the first
bars the piano still has many drops, in every part it has fewer, and at the end they
only fall from the gutters. The cello sings what the organ sang by day, and it also
takes the bass that goes down step by step. Bars from 1:

- 1-8 opening: drops over open fifths, the cello holds one long note
- 9-24 the theme on the cello under a thin rain
- 25-32 the call of the saxophone, now low on the piano, the cello answers
- 33-40 the theme on the piano, the cello goes down an octave below it
- 41-52 F major: the hymn in chords of the piano, then on the cello
- 53-64 standing water: the cello nearly still, single notes of the piano
- 65-80 the theme for the last time, in both, without any rain
- 81-88 end: one note of the cello in each bar, the last drops

The leitmotif, in A minor C D E G, hidden: one note in each bar of a middle voice of the
piano in bars 33-36 (disguise 2) and backwards and slowly, G E D C, on the cello in
bars 53-56 (6).
"""

from typing import NamedTuple

from arrange import Band, Hit, close_voice
from palette import sampled
from score import BEATS, Score, SoftKeys, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Runoff"
TEMPO = 78
SLOWEST = 58  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.16  # as by day: 0.25 and 0.5 are the second and third part of a beat
PIANO, CELLO = 0, 42  # programs

FORM = [
    ("opening", "A9sus|A9sus|Em7|Gadd6|Fmaj7|Cadd6/E|Bm7b5|E7"),
    ("theme", "Am7|Gadd6|Fmaj7|Cadd6/E|Dm7|Am7/C|Bm7b5|E7"),
    ("theme goes on", "Am7|Cadd6/G|D9/F#|Dm6/F|Cadd6/E|Dm7 G9|Cadd6 E7|Am7"),
    ("call", "Am7|D9|Am7/G|D9/F#|Fmaj7|Cadd6/E|Dm7 Am7/C|Bm7b5 E7"),
    ("falling", "Am7|Gadd6|Fmaj7|Cadd6/E|Dm7|Am7/C|Bm7b5|E7"),
    ("hymn", "Fadd6|Cadd6/E|Dm7|Am7/C|Bbmaj7|Fadd6/A|Gm7|C9sus"),
    ("hymn goes on", "Bbmaj7|Fadd6/A|Dm7 G9|E9sus E7"),
    ("water", "Cadd6|Am7|Dm7|Cadd6|Fmaj7|Fmaj7|Cadd6/E|Cadd6/E|Dm7|Dm7|Bm7b5|E7"),
    ("last", "Am7|Gadd6|Fmaj7|Cadd6/E|Dm7|Am7/C|Bm7b5|E7"),
    (
        "last goes on",
        "Am7 Am7/G|D9/F# Dm6/F|Cadd6/E A7/C#|Dm7 G9|Cadd6/E|Fmaj7|E9sus E7|Am7",
    ),
    ("end", "Fmaj7|Cadd6/E|Dm7|Cadd6|Gadd6|Em7|Gadd6/D|A9sus"),
]

# Melodies, one bar between two |, see score.melody()
FIRST_DROPS = """\
E5 1.5 D5 .5 r .5 A4 .5 r 1|r .5 G5 .5 r 1 D5 .5 r .5 E4 .5 A4 .5
B4 .5 r 1 E5 .5 r .5 G4 .5 D5 1|r .5 A5 .5 r 1 E5 .5 B4 .5 r 1
r 1 C5 .5 r .5 A5 .5 E5 .5 r 1|r .5 G5 .5 D5 .5 r .5 C5 1 r 1
r 1 F5 .5 r .5 D5 .5 A4 .5 r 1|B4 1 r .5 G#4 .5 r 2"""
THEME = """\
r 1 A3 .5 C4 .5 E4 1.5 C4 .5|D4 1 B3 2 r 1
r 1 G3 .5 A3 .5 D4 1.5 C4 .5|A3 1 G3 2 r 1
r 1 F3 .5 A3 .5 C4 1.5 B3 .5|G3 1 E3 2 r 1
r 1 D3 .5 F3 .5 A3 1 B3 1|G#3 3 r 1"""
THEME_GOES_ON = """\
r 1 A3 .5 C4 .5 E4 1.5 C4 .5|G4 1.5 E4 .5 C4 1 r 1
r 1 D4 .5 C4 .5 A3 1.5 F#3 .5|A3 1 B3 1 D4 1 r 1
r .5 E4 .5 G4 .5 E4 .5 D4 .5 C4 .5 A3 1|C4 1 A3 1 B3 .5 A3 .5 G3 1
G3 .5 A3 .5 C4 1 B3 .5 G#3 .5 E3 1|A3 3 r 1"""
CALL = """\
r .5 E4 .5 D4 .25 C4 .25 A3 1.5 r 1|r 4
r .5 E4 .5 G4 .25 E4 .25 C4 1.5 r 1|r 4
A3 .5 C4 .5 E4 1 D4 .25 C4 .25 A3 .5 r 1|r 4
F4 1 D4 1 C4 1 E4 1|D4 1 B3 1 G#3 1 r 1"""
CALL_ANSWERS = """\
r 4|r 1 A3 .5 C4 .5 E4 2
r 4|r 1 F#3 .5 A3 .5 C4 2
r 4|r 1 G3 .5 C4 .5 D4 2
r 4|r 4"""
FALLING = """\
r 1 A4 .5 C5 .5 E5 1.5 C5 .5|D5 1 B4 1 r 2
r 1 G4 .5 A4 .5 D5 1.5 C5 .5|A4 1 G4 1 r 2
r 1 F4 .5 A4 .5 C5 1.5 B4 .5|G4 1 E4 1 r 1 G5 1
A5 1.5 F5 .5 D5 1 B4 1|G#4 1.5 E4 .5 r 2"""
STEPS_DOWN = "A2 3.8 r .2|G2 3.8 r .2|F2 3.8 r .2|E2 3.8 r .2|\
D3 3.8 r .2|C3 3.8 r .2|B2 2 D3 2|E3 2 E2 1.8 r .2"
MIDDLE_VOICE = "C4 4|D4 4|E4 4|G4 3 r 1"
HYMN = """\
C5 2 A4 1 C5 1|D5 1.5 C5 .5 G4 2
A4 1 C5 1 F5 2|E5 2 C5 1 r 1
D5 1.5 F5 .5 D5 1 Bb4 1|C5 3 r 1
Bb4 1 D5 1 G5 1 Bb4 1|D5 2 F5 1 r 1"""
HYMN_CELLO = """\
F3 3 r 1|E3 3 r 1
D3 3 F3 1|C3 3 r 1
Bb2 3 r 1|A2 2 C3 1 r 1
Bb2 2 D3 2|C3 3 r 1"""
HYMN_GOES_ON = """\
D4 1.5 F4 .5 D4 1 Bb3 1|C4 2 A3 1 F3 1
A3 1 C4 1 F4 1 D4 1|A3 1 B3 1 G#3 2"""
WATER_CELLO = (
    "G3 4|E3 4|D3 4|C3 3 r 1|r 4|A3 3 r 1|r 4|G3 3 r 1|r 4|A3 3 r 1|D3 2 F3 2|E3 3 r 1"
)
WATER = """\
r 4|r 1 E4 .5 G4 .5 C5 2
r 4|r 1 E4 .5 G4 .5 D5 2
E5 .5 C5 .5 A4 2 r 1|r 2 C5 .5 A4 .5 E4 1
r 1 G5 .5 E5 .5 C5 2|r 3 G4 1
A5 .5 F5 .5 D5 2 r 1|r 3 F4 1
r 2 D5 .5 B4 .5 A4 1|B4 1 G#4 2 r 1"""
LAST_PIANO = """\
r 4|r 2 G4 .5 B4 .5 D5 1
r 4|r 2 E4 .5 G4 .5 C5 1
r 4|r 2 E4 .5 A4 .5 C5 1
r 4|r 1 E4 .5 G#4 .5 B4 .5 D5 .5 E5 1"""
LAST_GOES_ON = """\
E4 1 A4 1.5 G4 .5 E4 1|D4 1 C4 .5 A3 .5 B3 1 D4 1
G4 1 E4 .5 C4 .5 E4 .5 G4 .5 C#4 1|D4 1 F4 .5 A3 .5 B3 1 r 1
G3 .5 C4 .5 E4 2 D4 .5 C4 .5|A3 3 r 1
A3 1 B3 1 G#3 2|A3 3 r 1"""
LAST_PIANO_GOES_ON = """\
C5 2 E5 2|F#5 2 D5 2
E5 2 G5 1 E5 1|F5 2 D5 1 G5 1
E5 3 r 1|r 1 A4 .5 C5 .5 E5 2
D5 2 B4 2|r 1 C5 .5 E5 .5 A5 2"""
END = "A3 3 r 1|G3 3 r 1|F3 3 r 1|E3 3 r 1|D3 3 r 1|B2 3 r 1|G2 3 r 1|A2 3.8 r .2"
LAST_DROPS = """\
r 2 E5 .5 C5 1.5|r 4
r 1 A4 .5 D5 2.5|r 3 E5 1
r 4|r 1 B4 .5 G4 .5 E5 2
r 2.5 D5 .5 A4 1|r 1 E5 3"""
LEADS = {
    "opening": FIRST_DROPS,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "call": CALL,
    "falling": FALLING,
    "hymn": HYMN,
    "hymn goes on": HYMN_GOES_ON,
    "water": WATER,
    "last": THEME,
    "last goes on": LAST_GOES_ON,
    "end": END,
}


class Played(NamedTuple):
    """A melody and who plays it."""

    part: str
    section: str
    text: str
    velocity: float
    touch: Touch
    voices: int = 1  # of the chords under the melody


# The cello speaks late, so it begins early
BOWED = Touch(1.02, 2, -0.12, 0.012)
STILL = Touch(1.0, 1, -0.2, 0.012)
FREELY = Touch(1.0, 3, 0.02, 0.012)
RINGING = Touch(2.2, 1, 0, 0.012)
PLAYED = [
    Played("drops", "opening", FIRST_DROPS, 60, RINGING),
    Played("cello", "opening", "r 4|r 4|r 4|r 4|A3 4|G3 4|F3 4|E3 3 r 1", 56, STILL),
    Played("cello", "theme", THEME, 74, BOWED),
    Played("cello", "theme goes on", THEME_GOES_ON, 78, BOWED),
    Played("piano", "call", CALL, 70, FREELY),
    Played("cello", "call", CALL_ANSWERS, 66, BOWED),
    Played("piano", "falling", FALLING, 70, FREELY),
    Played("inner", "falling", MIDDLE_VOICE, 60, FREELY),
    Played("low cello", "falling", STEPS_DOWN, 66, STILL),
    Played("piano", "hymn", HYMN, 70, FREELY, 3),
    Played("low cello", "hymn", HYMN_CELLO, 62, STILL),
    Played("cello", "hymn goes on", HYMN_GOES_ON, 76, BOWED),
    Played("cello", "water", WATER_CELLO, 62, STILL),
    Played("drops", "water", WATER, 66, RINGING),
    Played("cello", "last", THEME, 78, BOWED),
    Played("piano", "last", LAST_PIANO, 62, FREELY),
    Played("cello", "last goes on", LAST_GOES_ON, 82, BOWED),
    Played("piano", "last goes on", LAST_PIANO_GOES_ON, 60, FREELY),
    Played("cello", "end", END, 58, STILL),
    Played("drops", "end", LAST_DROPS, 58, RINGING),
]
SOFTER = 12  # how much less the lower voices of the hymn are struck
# The samples of cello and piano are uneven
CELLO_KEYS = (
    SoftKeys(52, 54, 0.85),
    SoftKeys(55, 57, 1.1),
    SoftKeys(61, 63, 1.22),
    SoftKeys(67, 69, 1.15),
)
PIANO_KEYS = (SoftKeys(63, 66, 1.3), SoftKeys(71, 74, 1.1), SoftKeys(75, 84, 1.18))
EVEN = {
    "cello": CELLO_KEYS,
    "low cello": CELLO_KEYS,
    "piano": PIANO_KEYS,
    "drops": PIANO_KEYS,
    "inner": PIANO_KEYS,
    "left": PIANO_KEYS,
    "rain": PIANO_KEYS,
}

# The rain, for bars that come in turn, see Band.gears(): fewer drops in each part.
# The first three of four steps are the three parts of a beat.
RAIN = {
    "theme": ["--3-1---4---2-5-", "1---4-2---5---3-", "--5---3-1---4---"],
    "theme goes on": ["2---4---5---3-1-", "--4---1---3-----"],
    "falling": ["------------1-2-", "--------2---1---"],
    "hymn goes on": ["--2---4---3---5-", "--3---5---4-----"],
}
LOWEST_DROP, RINGS = 57, 1.8  # beats

Rhythm = list[Hit]
HELD: Rhythm = [Hit(0, 3.8, 52)]
TWICE: Rhythm = [Hit(0, 1.9, 54), Hit(2, 1.8, 48)]
LEANING: Rhythm = [Hit(1, 2.8, 48)]
SWAYING: Rhythm = [Hit(1, 0.9, 50), Hit(2, 0.9, 46), Hit(3, 0.9, 48)]
THREES: Rhythm = [
    Hit(beat + part, 0.3, 50 - 10 * part) for beat in range(BEATS) for part in (0, 0.5)
]
# The left hand of the piano, by section, for bars that come in turn
LEFT: dict[str, list[Rhythm]] = {
    "opening": [[]] * 4 + [LEANING] * 4,
    "theme": [LEANING],
    "theme goes on": [LEANING, LEANING, LEANING, LEANING, LEANING, TWICE, TWICE, HELD],
    "call": [[Hit(2.5, 1.4, 44)], HELD],
    "falling": [LEANING],
    "hymn goes on": [TWICE],
    "water": [HELD, LEANING],
    "last": [SWAYING],
    "last goes on": [THREES] * 4 + [SWAYING, SWAYING, TWICE, HELD],
    "end": [HELD, HELD, HELD, HELD] + [[]] * 4,
}
LOWEST_CHORD = 50
ROLL = 0.05  # beats between the notes of a chord

# The lowest notes of the piano: a rhythm and, for each stroke, the steps above the root
Figure = tuple[Rhythm, list[int]]
ONCE: Figure = ([Hit(0, 3.7, 62)], [0])
TWO: Figure = ([Hit(0, 1.9, 62), Hit(2, 1.8, 56)], [0, 0])
FIFTH: Figure = ([Hit(0, 2.6, 62), Hit(3, 0.9, 50)], [0, 7])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [ONCE],
    "theme": [ONCE, FIFTH],
    "theme goes on": [ONCE, FIFTH, ONCE, FIFTH, ONCE, TWO, TWO, ONCE],
    "call": [ONCE, ONCE, ONCE, ONCE, ONCE, ONCE, TWO, TWO],
    "falling": [NONE],
    "hymn": [ONCE],
    "hymn goes on": [ONCE, ONCE, TWO, TWO],
    "water": [ONCE],
    "last": [FIFTH, FIFTH, ONCE, FIFTH],
    "last goes on": [*[TWO] * 4, FIFTH, FIFTH, TWO, ONCE],
    "end": [ONCE] * 4 + [NONE] * 4,
}
LOWEST_BASS = 33
OPEN_FIFTHS = {
    0: ("A2", "E3"),
    1: ("G2", "D3"),
    2: ("E3", "B3"),
    3: ("D3", "G3"),
    84: ("G3", "D4"),
    85: ("G3", "E4"),
    86: ("D3", "B3"),
}
LAST_CHORD = ("E3", "A3", "D4")


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1889)
    for part, keys in EVEN.items():
        score.strike_harder(part, keys)
    for part, section, text, velocity, touch, voices in PLAYED:
        bar = score.sections[section]
        score.line(part, bar, text, velocity, touch)
        for voice in range(1, voices):
            below = close_voice(score, bar, text, voice)
            score.line("inner", bar, below, velocity - SOFTER, touch)
    accompany(score)
    return score


def accompany(score: Score) -> None:
    """The rain, the left hand and the lowest notes of the piano."""
    band = Band(score, LEADS)
    end = len(score.bars) - 1
    for bar in range(end):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in RAIN:
            pattern = RAIN[section][number % len(RAIN[section])]
            band.gears("rain", bar, pattern, LOWEST_DROP, RINGS)
        if section in LEFT:
            rhythm = LEFT[section][number % len(LEFT[section])]
            band.chords("left", bar, rhythm, LOWEST_CHORD, ROLL)
        line, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, line, above, LOWEST_BASS)
    for bar, names in OPEN_FIFTHS.items():
        _hold(score, bar, names)
    _hold(score, end, LAST_CHORD)


def _hold(score: Score, bar: int, names: tuple[str, ...]) -> None:
    for number, name in enumerate(names):
        start = bar * BEATS + number * ROLL
        score.note("left", Stroke(start, 3.8, pitch(name), 50), 0.008)


def piano(part: str, level: float, pan: float, room: float) -> Track:
    """A voice of the piano."""
    sound = sampled(part, PIANO)
    return Track(sound, level, room=room, low=50, high=5000, pan=pan, width=0.4)


def cello(part: str, level: float, pan: float) -> Track:
    """The cello."""
    sound = sampled(part, CELLO)
    return Track(sound, level, room=0.4, low=60, high=4000, pan=pan, width=0.4)


MIX = Mix(
    tracks={
        "cello": cello("cello", -18.5, -0.1),
        "low cello": cello("low cello", -22, -0.12),
        "piano": piano("piano", -20, 0.1, 0.4),
        "inner": piano("inner", -25, 0.08, 0.4),
        "drops": piano("drops", -21.5, 0.15, 0.55),
        "rain": piano("rain", -26, 0.2, 0.5),
        "left": piano("left", -26, 0.06, 0.35),
        "bass": piano("bass", -24, 0, 0.25),
    },
    gains=((0, -1.5), (4, -1), (8, 0), (84, 0), (88, -1.5)),
    room=2.8,
    ring=3.5,
)

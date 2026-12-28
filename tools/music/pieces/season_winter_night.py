"""A night in winter "Snow Load": E minor and G major, 72 BPM, 80 bars.

A choir with a few strings and the hum of a transformer, without a beat. Snow load is
the weight of snow that a roof has to carry. It has snowed on the city, every edge is
round and every sound is far away, only the hum is left. The voices sing the melodies of
the day in winter, whose gaps are now filled: what was short and dry there is held until
the next note covers it. Bars from 1:

- 1-8 opening: the hum, two voices, then a chord that opens
- 9-16 the theme of the sopranos over a bass that stays on the hum
- 17-24 it goes on and climbs, the strings below
- 25-32 the altos in broken chords, voices and strings in turn
- 33-40 G major: the long line of the day on the strings
- 41-48 the sopranos take it over, the strings sing below them
- 49-56 only the hum: single low and high notes
- 57-72 the theme for the last time, in three voices over a line of the strings
- 73-80 end: the first bars of the theme once more, then the hum

The leitmotif G A B D, hidden: the top notes of the broken chords of the altos in bars
25-26 (disguise 5) and divided between low voices and high strings in bars 49-50 (8).
"""

import itertools
from collections.abc import Sequence
from typing import NamedTuple

from arrange import Band, Hit, close_voice, voicing
from palette import HUM, sampled
from score import BEATS, EXPRESSION, Score, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Snow Load"
TEMPO = 72
SLOWEST = 54  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SLOW_STRINGS, CHOIR_OO = 49, 53  # programs

FORM = [
    ("opening", "Gadd6|Gadd6|Em7/G|Gadd6|Cmaj9/G|Em7/G|Am9/G|D9sus/G"),
    ("theme", "Em7/G|Cmaj9/G|Gadd6|Gmaj7|Em7/G|Cmaj9/G|Am9/G|Bm7"),
    ("theme goes on", "Cmaj9|D9|Em7|Gadd6/B|Am9|Cm69|Gadd6/D|D9sus"),
    ("in turn", "Em7 Dadd6|Gadd6|Cmaj9 Bm7|Am9|Em7 Dadd6/F#|Gadd6|Fmaj9|D9sus"),
    ("middle", "Gmaj9|Em7|Cmaj9|D9sus|Gmaj9/B|Cadd6|Am9|D9sus"),
    ("middle goes on", "Gadd6|D9/F#|Fmaj9|Cadd6/E|Ebmaj9|Gadd6/D|Am9/C|B7"),
    ("hum", "Gadd6|Gadd6|Cmaj9/G|Cmaj9/G|Em7/G|Em7/G|Am9/G|D9sus/G"),
    ("last", "Em9|Cmaj9|Gadd6|D9/F#|Em9|Cmaj9|Am9|Bm7"),
    ("last goes on", "Cmaj9|D9|Em7|Gadd6/B|Am9|Cm69|Gadd6/D|D9sus"),
    ("end", "Em7/G|Cmaj9/G|Gadd6|Am9/G|Gadd6|Em7/G|Gadd6|Em7"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 4|r 2 D4 2|E4 3 r 1|r 2 G4 2
E4 3 D4 1|B3 3 r 1|C4 2 E4 2|D4 3 r 1"""
THEME = """\
E4 .5 B4 1.5 A4 2|G4 .5 E4 1.5 B3 1.5 r .5
D4 .5 B4 1.5 A4 1 G4 1|F#4 3 r 1
E4 .5 B4 1.5 D5 2|B4 .5 G4 1.5 E4 1.5 r .5
C4 .5 E4 1.5 B4 1 A4 1|F#4 2 D4 1.5 r .5"""
THEME_GOES_ON = """\
E4 .5 G4 1 B4 2.5|F#4 .5 A4 1 D5 2.5
G4 .5 B4 1 E5 2.5|D5 2 B4 1.5 r .5
C5 .5 A4 1 E4 2.5|D4 .5 G4 1 Eb4 2.5
B3 .5 D4 .5 G4 1 A4 2|G4 3 r 1"""
GOES_ON_STRINGS = """\
r 4|C4 3 r 1|B3 3 r 1|G3 2 A3 1 B3 1
C4 3 r 1|A3 3 r 1|G3 2 B3 2|A3 3 r 1"""
BROKEN = """\
B3 .5 E4 .5 G4 1 D4 .5 F#4 .5 A4 1
D4 .5 G4 .5 B4 1 G4 .5 B4 .5 D5 1"""
IN_TURN = """\
r 4|r 4
G4 1 D4 1 A4 1 F#4 1|E4 3 r 1
B4 1 G4 1 A4 1 D4 1|E4 1 B4 2 r 1
C5 1 G4 1 E5 1 A4 1|G4 2 A4 1 r 1"""
TURN_STRINGS = """\
r 4|r 4
r 4|r 1 E5 .5 B4 .5 C5 2
r 4|r 1.5 D5 .5 A4 .5 G4 1.5
r 4|r 1.5 E5 .5 D5 .5 C5 1.5"""
MIDDLE = """\
D4 1 G4 1 B4 2|A4 1.5 G4 .5 E4 2
G4 1 B4 1 E5 2|D5 3 G4 1
B4 1 D5 1 F#5 2|E5 1.5 D5 .5 A4 2
B4 1 A4 1 C5 1 E5 1|D5 3 r 1"""
MIDDLE_GOES_ON = """\
D4 1 B4 2 A4 1|F#4 1 A4 2 D4 1
E4 1 C5 2 A4 1|G4 3 D4 1
F4 1 D5 2 Bb4 1|B4 3 r 1
C5 1 B4 1 E4 2|F#4 2 D#4 2"""
MIDDLE_BELOW = """\
B3 2 D4 1 B3 1|C4 2 A3 2
A3 2 C4 2|E4 2 C4 2
Bb3 2 G3 2|D4 2 B3 2
G3 2 C4 2|A3 2 B3 1.5 r .5"""
ONLY_LOW = """\
r 1 G3 1 A3 2|r 4
r 2 D4 2|r 4
r 1 B3 1 D4 2|E4 2 r 2
r 1 C4 1 E4 2|D4 3 r 1"""
ONLY_HIGH = """\
r 4|r 1 B4 1 D5 2
r 4|r 1 G4 1 E5 2
r 4|r 2 B4 2
r 4|r 2 G4 1 A4 1"""
LAST_STRINGS = """\
G3 2 F#3 2|E3 3 r 1
D3 2 E3 2|A3 2 F#3 2
G3 2 B3 2|C4 3 r 1
C4 2 E4 2|D4 2 B3 2"""
LAST_GOES_ON = """\
E4 .5 G4 1 B4 1.5 E5 1|D5 .5 A4 1 F#4 1.5 A4 1
B4 .5 E5 1 G4 1.5 B4 1|D5 1.5 B4 .5 G4 1.5 r .5
C5 .5 E4 1 A4 1.5 C5 1|D5 .5 G4 1 Eb4 1.5 G4 1
B4 .5 D4 1 G4 1 A4 .5 B4 1|G4 1 A4 2 r 1"""
LAST_STRINGS_GO_ON = """\
C4 2 E4 2|F#4 2 C4 2
B3 2 G3 2|B3 2 D4 2
A3 2 C4 2|C4 2 A3 2
B3 2 D4 2|C4 3 r 1"""
END = """\
E4 .5 B4 1.5 A4 2|r 4
D4 .5 B4 1.5 G4 2|r 4
r 1 D4 1 E4 2|r 4
r 1 A3 1 D4 2|G4 3.5 r .5"""
END_STRINGS = """\
r 4|r 1 B4 1 G4 2
r 4|r 1 A4 1 E4 2
r 4|r 2 B4 2
r 4|r 4"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "in turn": IN_TURN,
    "middle": MIDDLE,
    "middle goes on": MIDDLE_GOES_ON,
    "hum": ONLY_LOW,
    "last": THEME,
    "last goes on": LAST_GOES_ON,
    "end": END,
}


class Played(NamedTuple):
    """A melody and who sings or plays it."""

    part: str
    section: str
    text: str
    velocity: float
    voices: int = 1  # of the choir, the lower ones in chords under the melody


PLAYED = [
    Played("sopranos", "opening", OPENING, 58),
    Played("sopranos", "theme", THEME, 68),
    Played("sopranos", "theme goes on", THEME_GOES_ON, 74),
    Played("low strings", "theme goes on", GOES_ON_STRINGS, 60),
    Played("altos", "in turn", BROKEN, 72),
    Played("sopranos", "in turn", IN_TURN, 70),
    Played("strings", "in turn", TURN_STRINGS, 66),
    Played("strings", "middle", MIDDLE, 74),
    Played("sopranos", "middle goes on", MIDDLE_GOES_ON, 74),
    Played("low strings", "middle goes on", MIDDLE_BELOW, 62),
    Played("altos", "hum", ONLY_LOW, 66),
    Played("strings", "hum", ONLY_HIGH, 56),
    Played("sopranos", "last", THEME, 76, 3),
    Played("low strings", "last", LAST_STRINGS, 66),
    Played("sopranos", "last goes on", LAST_GOES_ON, 80, 3),
    Played("low strings", "last goes on", LAST_STRINGS_GO_ON, 68),
    Played("sopranos", "end", END, 62),
    Played("strings", "end", END_STRINGS, 52),
]
# The strings speak late, so they begin early
SUNG = Touch(1.0, 1, -0.05, 0.015)
BOWED = Touch(1.03, 1, -0.25, 0.015)
SOFTER = 10  # how much less the lower voices are struck

# How loud the choir holds the chords and where in its section it begins
HELD = {
    "opening": (46, 4),
    "theme": (50, 0),
    "theme goes on": (54, 0),
    "in turn": (52, 0),
    "middle": (58, 0),
    "middle goes on": (56, 0),
    "hum": (44, 4),
    "last": (50, 0),
    "last goes on": (56, 0),
    "end": (46, 0),
}
LOWEST_CHORD = 50
HEARD = 0.4  # beats, from which on a semitone beside a chord would be heard
BREATH = 0.35  # beats before the next chord
# The chords come and go like gusts: (place in two bars, expression)
GUST = ((0, 84), (0.15, 92), (0.3, 102), (0.5, 114), (0.65, 108), (0.8, 96), (0.95, 86))

# The lowest voice of the strings, by section
BASSES = {
    "theme goes on": 62,
    "in turn": 60,
    "middle": 64,
    "middle goes on": 64,
    "last": 66,
    "last goes on": 70,
}
LOWEST_BASS = 43
HUM_NOTE = "G2"
RUBBING = (pitch("A2"), pitch("F2"))  # a bass on them would beat against the hum
LAST_CHORD = ("E3", "B3", "D4")


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=1818)
    for part, section, text, velocity, voices in PLAYED:
        bar = score.sections[section]
        touch = BOWED if "strings" in part else SUNG
        score.line(part, bar, text, velocity, touch)
        for voice in range(1, voices):
            below = close_voice(score, bar, text, voice)
            score.line("altos", bar, below, velocity - SOFTER, touch)
    accompany(score)
    hum(score)
    last = (len(score.bars) - 1) * BEATS
    for name in LAST_CHORD:
        score.note("choir", Stroke(last, 3.8, pitch(name), 44), 0.015)
    return score


def accompany(score: Score) -> None:
    """The held chords of the choir and the bass of the strings."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        if section in BASSES:
            hold = [
                Hit(at, length, BASSES[section]) for *_, at, length in score.chords(bar)
            ]
            band.bass(bar, hold, [0] * len(hold), LOWEST_BASS)
    _hold_chords(score)
    for bar in range(0, len(score.bars), 2):
        for place, level in GUST:
            moment = score.seconds((bar + place * 2) * BEATS)
            score.control("choir", moment, EXPRESSION, level)


def _hold_chords(score: Score) -> None:
    """The choir behind the others, without tones that rub against one of them."""
    last = None
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        velocity, first = HELD[section]
        if bar - score.sections[section] < first:
            continue
        for _, tones, at, length in score.chords(bar):
            beat = bar * BEATS + at
            rubbing = _rubbing(score, beat, length - BREATH)
            last = voicing([t for t in tones if t not in rubbing], LOWEST_CHORD, last)
            for note in last:
                stroke = Stroke(beat, length - BREATH, note, velocity)
                score.note("choir", stroke, 0.02)


def _rubbing(score: Score, at: float, length: float) -> set[int]:
    """The tones a semitone beside a note that is heard with a chord."""
    return {
        (number + side) % 12
        for part, start, held, number in score.written()
        if part != "choir" and held >= HEARD
        if start < at + length and start + held > at
        for side in (-1, 1)
    }


def hum(score: Score) -> None:
    """The transformer hums where its note belongs to every chord and rubs nowhere.

    It does not begin anew in every bar.
    """
    note = pitch(HUM_NOTE)
    humming = [_fits(score.chords(bar), note) for bar in range(len(score.bars))]
    first = 0
    for fits, bars in itertools.groupby(humming):
        count = len(list(bars))
        if fits:
            stroke = Stroke(first * BEATS, count * BEATS, note, 80)
            score.note("hum", stroke, 0)
        first += count


def _fits(chords: Sequence[tuple[int, list[int], int, int]], note: int) -> bool:
    rubbing = {tone % 12 for tone in RUBBING}
    return all(low not in rubbing and note % 12 in tones for low, tones, _, _ in chords)


def voices(part: str, level: float, pan: float, width: float = 0.6) -> Track:
    """A group of the choir."""
    sound = sampled(part, CHOIR_OO)
    return Track(sound, level, room=0.45, low=90, high=6000, pan=pan, width=width)


def strings(part: str, level: float, pan: float, high: float) -> Track:
    """A group of the strings."""
    sound = sampled(part, SLOW_STRINGS)
    return Track(sound, level, room=0.45, low=60, high=high, pan=pan, width=0.6)


MIX = Mix(
    tracks={
        "sopranos": voices("sopranos", -18.5, 0.05),
        "altos": voices("altos", -21, -0.12),
        "choir": voices("choir", -21.5, 0, 0.8),
        "strings": strings("strings", -20.5, 0.12, 3500),
        "low strings": strings("low strings", -23.5, -0.15, 2800),
        "bass": strings("bass", -25, 0, 1500),
        "hum": Track(HUM, -27, room=0.1, low=60, width=0.3),
    },
    gains=(
        (0, 1.5),
        (7, 1.5),
        (9, 0),
        (47, 0),
        (49, 3),
        (55, 3),
        (57, -0.5),
        (64, -0.5),
        (66, -1.5),
        (72, -1),
        (74, 0.5),
        (76, -0.5),
        (78, -4),
    ),
    room=3,
    ring=3.5,
)

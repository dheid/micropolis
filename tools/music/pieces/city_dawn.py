"""The city at dawn "Passing Loop": E minor and C major, 90 BPM, 100 bars.

Chamber music for two pianos and a contrabass, without a beat. The first train comes
from far away: the second piano plays the rhythm of its wheels, behind a closed filter
and with three strokes a bar at first. It gets a stroke more every few bars, and the
filter opens in three steps. In a passing loop two trains meet, so the pianos do, too.
Bars from 1:

- 1-8 opening: the wheels far away, the first piano tries two calls
- 9-16 the theme on the first piano: a fifth up and back by steps, each time a third
  higher
- 17-24 the theme goes on, the contrabass enters
- 25-32 the points: the filter is open, the wheels of both pianos interlock
- 33-40 the theme on the second piano over other chords, the wheels change sides
- 41-48 the ramp: question and answer of the pianos, higher each time
- 49-56 C major: the second piano sings low over a bass that walks down, the first
  adds broken chords and drops
- 57-64 the first piano takes the song over and leads it through A minor and F minor
- 65-72 the signal is red: no wheels, single chords and pieces of the theme
- 73-80 the loop: the theme, and the second piano follows one bar behind
- 81-88 now it is only half a bar behind, the fullest passage
- 89-100 end: the train goes away as it came, a stroke less every few bars

The leitmotif G A B D, hidden: top notes of the broken chords in bars 25-26 (disguise 5)
and divided between two low and two high notes in bars 69-70 (8).
"""

from arrange import Band, Hit
from palette import sampled
from score import BEATS, Score, Stroke, Touch, octaves
from studio import Mix, Track

TITLE = "Passing Loop"
TEMPO = 90
SLOWEST = 66  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
PIANO, CONTRABASS = 0, 43  # programs
CONTRABASSES = ("bass", "walking")  # parts

FORM = [
    ("opening", "Em7|Em7|Gadd6|Gadd6|Em7|Cmaj9|Am9|Bm7"),
    ("theme", "Em7|Cmaj9|Gadd6/B|A9/C#|Cmaj9|Am7|Bm7|B7b9"),
    ("goes on", "Em7/D|C#m7b5|Cmaj9|Gadd6/B|D9|Bm7|Cmaj9|B7b9"),
    ("points", "Gadd6/B Am7|Em7 Bm7|Cmaj9|A9/C#|D9 E7b9|Am9 D9|Cmaj9|B7b9"),
    ("second piano", "Am9|Em7/B|Cmaj9|A9/C#|Em7/D|Cmaj9|D9/F#|B7b9"),
    ("ramp", "Em9|G9|Cmaj9|E7b9|Am9|D9|Dm7|G9sus"),
    ("song", "Cmaj9|Am9|Fmaj9|Dm7|Cadd6/E|Fmaj9|Bbmaj9|G9sus"),
    ("song goes on", "Cmaj9|E7b9|Am9|D9|Fmaj9|Fm69|Cadd6/G|B7b9"),
    ("red", "Em9|Em9|Cmaj9|Cmaj9|Am9|Gadd6/B|Am9/C|B7b9"),
    ("loop", "Em7|Cmaj9|Gadd6/B|Am9/C|C|Am7|Bm7|B7b9"),
    ("closer", "Em7/D|A9/C#|Cmaj9|Cmaj9/E|D9|Gmaj9|Cmaj9|B7b9"),
    ("end", "Em7|Cmaj9|Am7|Gadd6/B|Em7|Cmaj9|Am7|Gadd6|Em7|Gadd6|Em7|Em7"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 4|r 4
r 1 G4 .5 D5 .5 r 2|r 4
r 4|r 1 E4 .5 B4 .5 r 2
r 1 G4 .5 E5 .5 r 2|D5 2 r 2"""
THEME = """\
r 1 E4 .5 B4 .5 A4 1.5 G4 .5|B4 2 r 2
r 1 G4 .5 D5 .5 C5 1.5 B4 .5|C#5 2 r 2
r 1 B4 .5 G5 .5 F#5 1.5 E5 .5|E5 1 D5 1 C5 1 r 1
r 1 A4 .5 D5 .5 F#5 1 A5 1|F#5 1 D#5 1 r 2"""
GOES_ON = """\
r 1 E4 .5 B4 .5 A4 1 B4 .5 D5 .5|E5 2 r 2
r 1 G4 .5 D5 .5 C5 1 D5 .5 F#5 .5|G5 2 r 2
r 1 A4 .5 E5 .5 D5 1 E5 .5 F#5 .5|D5 2 r 2
r 1 G5 .5 E5 .5 D5 1 B4 1|A4 1 F#4 1 r 2"""
POINTS = """\
B3 .5 D4 .5 G4 1 C4 .5 E4 .5 A4 1|E4 .5 G4 .5 B4 1 D4 .5 F#4 .5 D5 1
E4 .5 G4 .5 E5 1 G4 .5 B4 .5 D5 1|E4 .5 G4 .5 C#5 1 r 2
F#4 .5 A4 .5 E5 1 G#4 .5 B4 .5 F5 1|G4 .5 C5 .5 G5 1 A4 .5 C5 .5 F#5 1
G4 .5 B4 .5 E5 1 E4 .5 G4 .5 D5 1|D#4 .5 A4 .5 C5 1 r 2"""
RAMP = """\
G4 .5 B4 .5 F#5 1.5 E5 .5 r 1|r 4
E5 .5 G5 .5 B5 1.5 A5 .5 r 1|r 4
C5 .5 E5 .5 B5 1.5 A5 .5 G5 1|r 4
F5 1 A5 1 C6 1 A5 1|G5 2 r 2"""
RAMP_ANSWERS = """\
r 4|r .5 D4 .5 F4 .5 B4 .5 A4 1 r 1
r 4|r .5 D4 .5 G#4 .5 B4 .5 F5 1 r 1
r 4|r .5 F#4 .5 A4 .5 C5 .5 E5 1 r 1
r 4|r 2 F4 .5 D4 .5 C4 1"""
SONG = """\
E3 1 G3 1 D4 2|C4 1 A3 1 E3 2
F3 1 A3 1 C4 2|A3 1.5 E3 .5 F3 1 r 1
G3 1 C4 1 D4 2|C4 1 A3 2 r 1
F3 1 A3 1 D4 2|D4 1.5 C4 .5 A3 1 r 1"""
SONG_BASS = """\
C3 3 B2 1|A2 3 G2 1|F2 2 A2 1 C3 1|D2 4
E2 2 G2 2|F2 2 C2 2|Bb2 2 A2 1 F2 1|G2 3 D2 1"""
SONG_DROPS = """\
r 4|r 2 B4 .5 E5 .5 G5 1
r 4|r 2.5 A4 .5 D5 .5 F5 .5
r 4|r 2 C5 .5 E5 .5 G5 1
r 4|r 2.5 A4 .5 C5 .5 D5 .5"""
SONG_GOES_ON = """\
E4 1 G4 1 D5 2|B4 1.5 G#4 .5 F5 1 r 1
E5 1 G5 1 B5 2|A5 1.5 F#5 .5 E5 1 r 1
G5 1 A5 .5 G5 .5 E5 1 C5 1|D5 1.5 C5 .5 Ab4 1 r 1
G4 1 C5 1 D5 1 E5 1|D#5 2 r 2"""
RED = """\
r 1 E4 .5 B4 .5 r 2|r 4
r 1 G4 .5 D5 .5 r 2|r 1 E5 1 B4 1 r 1
G3 1 A3 1 r 2|r 1 B5 1 D6 1 r 1
r 1 A4 .5 E5 .5 r 2|D#5 2 r 2"""
LOOP = """\
r 1 E4 .5 B4 .5 A4 1.5 G4 .5|B4 2 r 2
r 1 G4 .5 D5 .5 C5 1.5 B4 .5|C5 2 r 2
r 1 B4 .5 G5 .5 F#5 1.5 E5 .5|E5 1 D5 1 C5 1 r 1
r 1 A4 .5 D5 .5 F#5 1 A5 1|F#5 1 D#5 1 r 2"""
LOOP_FOLLOWS = """\
r 4|r 1 E3 .5 B3 .5 A3 1.5 G3 .5
B3 2 r 2|r 1 G3 .5 D4 .5 C4 1.5 B3 .5
C4 2 r 2|r 1 B3 .5 G4 .5 F#4 1.5 E4 .5
E4 1 D4 1 B3 1 r 1|r 1 A3 .5 C4 .5 D#4 1 F#4 1"""
CLOSER = """\
r 1 E4 .5 B4 .5 A4 1 B4 .5 D5 .5|E5 2 r 2
r 1 G4 .5 D5 .5 C5 1 D5 .5 F#5 .5|G5 2 r 2
r 1 A4 .5 F#5 .5 E5 1 F#5 .5 A5 .5|B5 2.5 r 1.5
r 1 G5 .5 E5 .5 D5 1 B4 1|A4 1 C5 .5 D#5 .5 F#5 1 r 1"""
CLOSER_FOLLOWS = """\
r 3 E3 .5 B3 .5|A3 1 B3 .5 D4 .5 E4 1 r 1
r 3 G3 .5 D4 .5|C4 1 D4 .5 F#4 .5 G4 1 r 1
r 3 A3 .5 F#4 .5|E4 1 F#4 .5 A4 .5 B4 1 r 1
r 3 G4 .5 E4 .5|D#4 1 C4 .5 A3 .5 F#3 1 r 1"""
END = """\
r 1 E4 .5 B4 .5 A4 1.5 G4 .5|B4 2 r 2
r 1 E4 .5 B4 .5 A4 1.5 G4 .5|D5 2 r 2
r 4|r 4
r 4|r 1 G4 .5 D5 .5 r 2
r 4|r 1 E4 .5 B4 .5 r 2
r 4|B4 4"""
END_FOLLOWS = """\
r 4|r 4|r 4|r 4
r 1 E3 .5 B3 .5 A3 1.5 G3 .5|B3 2 r 2
r 1 E3 .5 B3 .5 A3 1.5 G3 .5|D4 2 r 2"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "goes on": GOES_ON,
    "points": POINTS,
    "second piano": octaves(THEME, -1),
    "ramp": RAMP,
    "song": SONG,
    "song goes on": SONG_GOES_ON,
    "red": RED,
    "loop": LOOP,
    "closer": CLOSER,
    "end": END,
}

SUNG = Touch(1.05, 3, 0, 0.009)
PEDAL = Touch(1.7, 3, 0, 0.012)  # the notes ring into each other
LEFT_HAND = Touch(0.97, 0, 0, 0.01)
# the contrabass speaks late, so it begins early; its samples end at A3 and are thin
# from C#3 on
BOWED = Touch(1.02, 2, -0.2, 0.012)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("first", "opening", OPENING, 62, PEDAL),
    ("first", "theme", THEME, 74, SUNG),
    ("first", "goes on", GOES_ON, 76, SUNG),
    ("first", "points", POINTS, 76, SUNG),
    ("second", "second piano", octaves(THEME, -1), 80, SUNG),
    ("first", "ramp", RAMP, 78, SUNG),
    ("second", "ramp", RAMP_ANSWERS, 76, SUNG),
    ("second", "song", SONG, 82, SUNG),
    ("walking", "song", SONG_BASS, 80, BOWED),
    ("drops", "song", SONG_DROPS, 60, PEDAL),
    ("first", "song goes on", SONG_GOES_ON, 78, SUNG),
    ("first", "red", RED, 60, PEDAL),
    ("first", "loop", LOOP, 78, SUNG),
    ("second", "loop", LOOP_FOLLOWS, 76, SUNG),
    ("first", "closer", CLOSER, 82, SUNG),
    ("second", "closer", CLOSER_FOLLOWS, 80, SUNG),
    ("first", "end", END, 70, PEDAL),
    ("second", "end", END_FOLLOWS, 70, SUNG),
    ("left", "theme", "E3 4|C3 4|B2 4|C#3 4|C3 4|A2 4|B2 4|B2 2 A2 2", 60, LEFT_HAND),
    ("left", "end", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|r 4|r 4|r 4|r 4|E3 4", 56, LEFT_HAND),
]

# The wheels, see Band.gears(): section, part, lowest note, beats held, patterns for
# bars that come in turn
WHEELS = [
    (
        "opening",
        "far",
        52,
        3,
        ["0-21------------"] * 3 + ["0-21--0---------"] * 3 + ["0-21--0-21------"] * 2,
    ),
    ("theme", "half", 50, 1.5, ["0-21--0-21------", "0-21--0-21--1---"]),
    ("goes on", "half", 50, 1.2, ["0-21--0-21--1---", "0-21--0-21--1-2-"]),
    ("points", "near", 54, 0.9, ["0-21--0-21--1-2-", "0-21--0-21--1-23"]),
    ("points", "answering", 55, 0.7, ["", "", "", "--------3-54--3-"]),
    ("second piano", "answering", 67, 0.7, ["0-21--0-21--1-2-", "2-10--2-10--1-0-"]),
    ("ramp", "near", 50, 0.9, ["0--1--2--3--2-1-", "0--2--1--2--3-2-"]),
    ("song", "answering", 60, 2, ["--0-1-2-3-2-1-0-", "--1-0-1-2-1-2-3-"]),
    ("song goes on", "near", 54, 1.5, ["0-1-2-1-3-2-1-2-", "0-2-1-2-3-1-2-1-"]),
    ("red", "far", 52, 2, [""] * 6 + ["0-21------------", "0-21--0-21------"]),
    ("loop", "half", 50, 1, ["0-21--0-21--1---"] * 4 + ["0-21--0-21--1-2-"] * 4),
    ("closer", "near", 50, 0.7, ["0-21--0-21--1-2-", "0-21--0-21--1-23"]),
    ("closer", "answering", 67, 0.6, ["", "----0-12--1---2-"]),
    (
        "end",
        "half",
        52,
        1.2,
        ["0-21--0-21--1-2-"] * 2 + ["0-21--0-21--1---"] * 2 + [""] * 8,
    ),
    (
        "end",
        "far",
        52,
        3,
        [""] * 4
        + ["0-21--0-21------"] * 2
        + ["0-21--0---------"] * 2
        + ["0-21------------"] * 3
        + [""],
    ),
]

# Struck and held chords: velocities by section, for bars that come in turn
HELD = {
    "red": [58, 48, 56, 48, 54, 50, 52, 56],
    "end": [0] * 11 + [52],
}

# The contrabass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[list[Hit], list[int]]
HOLD: Figure = ([Hit(0, 3.9, 74)], [0])
HALVES: Figure = ([Hit(0, 1.95, 78), Hit(2, 1.9, 72)], [0, 0])
FIFTH: Figure = ([Hit(0, 2.4, 78), Hit(2.5, 1.4, 72)], [0, 7])
MOVING: Figure = ([Hit(0, 1.4, 82), Hit(1.5, 1.4, 76), Hit(3, 0.95, 78)], [0, 7, 4])
STANDING: Figure = ([Hit(0, 3.95, 56)], [0])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "goes on": [HOLD],
    "points": [HALVES],
    "second piano": [HOLD, FIFTH],
    "ramp": [FIFTH],
    "song goes on": [HOLD],
    "red": [STANDING],
    "loop": [HOLD, HOLD, HOLD, HOLD, FIFTH, FIFTH, FIFTH, FIFTH],
    "closer": [MOVING, FIFTH],
    "end": [FIFTH, HOLD, HOLD, HOLD, HOLD, HOLD] + [NONE] * 6,
}
LOWEST_BASS = 33
LOWEST_STRUCK = 52
ROLLED = 0.06  # beats between the notes of a struck chord


# The samples of the piano differ by up to 4 dB from one key to the next, so the softer
# ones are struck harder: first and last key, factor of the velocity
SOFT_KEYS = ((63, 66, 1.22), (71, 74, 1.08), (75, 84, 1.2))


class EvenPiano(Score):
    """Notes whose loudness follows the melody instead of the samples."""

    def note(
        self, part: str, stroke: Stroke, jitter: float, *, entry: bool = False
    ) -> None:
        """Adds a note, harder on a soft key of the piano."""
        if part not in CONTRABASSES:
            for first, last, harder in SOFT_KEYS:
                if first <= stroke.pitch <= last:
                    stroke = stroke._replace(velocity=stroke.velocity * harder)
        super().note(part, stroke, jitter, entry=entry)


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = EvenPiano(FORM, tempo, swing=0, seed=1890)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    accompany(score)
    return score


def accompany(score: Score) -> None:
    """The wheels, the struck chords and the contrabass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        for name, part, bottom, held, patterns in WHEELS:
            if name == section:
                band.gears(part, bar, patterns[number % len(patterns)], bottom, held)
        if section in HELD:
            velocity = HELD[section][number]
            strike = [Hit(0, BEATS, velocity)] if velocity else []
            band.chords("struck", bar, strike, LOWEST_STRUCK, ROLLED)
        if section in BASSES:
            line, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, line, above, LOWEST_BASS)


def piano(part: str, level: float, pan: float, high: float, room: float) -> Track:
    """A voice of a piano; the lower its highest tone, the farther away it is."""
    return Track(
        sampled(part, PIANO), level, room=room, low=90, high=high, pan=pan, width=0.5
    )


def contrabass(part: str, level: float, room: float) -> Track:
    """The bowed contrabass in the middle."""
    return Track(sampled(part, CONTRABASS), level, room=room, low=38, width=0.3)


MIX = Mix(
    tracks={
        "first": piano("first", -18.5, -0.1, 7500, 0.3),
        "drops": piano("drops", -23.5, -0.25, 5000, 0.7),
        "answering": piano("answering", -28.5, -0.3, 4000, 0.35),
        "second": piano("second", -19.5, 0.12, 6500, 0.3),
        "far": piano("far", -25, 0.3, 700, 0.9),
        "half": piano("half", -25, 0.28, 1500, 0.55),
        "near": piano("near", -24, 0.25, 4500, 0.3),
        "left": piano("left", -26, 0.15, 3000, 0.3),
        "struck": piano("struck", -23, 0.15, 3000, 0.6),
        "bass": contrabass("bass", -23.5, 0.2),
        "walking": contrabass("walking", -22, 0.3),
    },
    gains=(
        (0, -2.5),
        (8, -1.5),
        (16, -0.5),
        (24, 0.5),
        (40, 0),
        (63, 0),
        (65, -1),
        (72, -1),
        (80, 1),
        (88, 1),
        (90, 0),
        (96, -2),
        (98, -4),
        (100, -6),
    ),
    room=2.4,
    ring=3,
)

"""The village at dusk "Off-Peak": D major and B minor, 72 BPM, 80 bars.

Dub. The working day winds down, the cheap current begins, and every sound leaves its
echo behind: whoever ends a phrase is thrown into the echo, and what stops playing is
heard for a while longer. The trombone and the organ share the melodies. Bars from 1:

- 1-8 opening: strokes of the organ and their echoes, a call of the trombone; then the
  bass, at last a hat and the rim
- 9-16 the theme on the trombone: it falls, and waits for its echo
- 17-24 the theme goes on over a bass that walks down, the organ answers
- 25-32 the desk: bass and drums alone, scraps of the others fly by
- 33-40 the theme on the organ over other chords, the trombone answers late
- 41-48 B minor: a longer line of the organ over a steady kick
- 49-56 the trombone takes over, from step to step, the organ in the gaps
- 57-64 everybody has gone home: no bass and no drums, only echoes over held chords
- 65-72 the theme on the trombone with the organ as second voice, the fullest passage
- 73-80 end: the organ says goodbye with the theme, the players leave, the echo is last

The leitmotif, in D major D E F# A, hidden: one note in each bar of the low trombone in
bars 41-44 (disguise 2) and backwards, one note in each bar, in bars 73-76 (6).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import sampled
from score import Instrument, Score, Touch, octaves
from studio import Echo, Mix, Track

TITLE = "Off-Peak"
TEMPO = 72
SLOWEST = 56  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.08
PERCUSSIVE_ORGAN, TROMBONE, FINGER_BASS = 17, 57, 33  # programs
STANDARD_KIT, ROOM_KIT = 0, 8
KEYS = {"kick": 36, "rim": 37, "thrown rim": 37, "hat": 42}
# Repeats after three sixteenths: a short tail for everybody, a long one for a throw
DOTTED = 0.75 * 60 / TEMPO  # seconds
TAIL = Echo(DOTTED, 0.45, 0.25)
THROW = Echo(DOTTED, 0.72, 0.75)

FORM = [
    ("opening", "Dsus|Gadd6|Dsus|Gadd6|Dadd6|Dadd6|Em7|A9sus"),
    ("theme", "Dadd6|Dadd6|Cmaj9|Gadd6|Dadd6|Dadd6|Em7|A9sus"),
    ("goes on", "Gadd6|Dadd6/F#|Em7|Dadd6|Cmaj9|Gadd6/B|Em7|A9sus"),
    ("desk", "Dadd6|Dadd6|Cmaj9|Gadd6|Dadd6|Dadd6|Em7|A9sus"),
    ("organ theme", "Bm7|Bm7|Cmaj9|Gadd6|Gmaj9|Dadd6/F#|Em7|A9sus"),
    ("minor", "Bm7|Em7|Dadd6/F#|A9sus|Bm7|Gmaj9|Em7|F#m7"),
    ("minor falls", "Gmaj9|F#m7|Em7|Bm7|Cmaj9|Bm7|Em7|A9sus"),
    ("echoes", "Gmaj9|Dadd6|Em7|Bm7|Gmaj9|Cmaj9|Em7|A9sus"),
    ("last", "Dadd6|Dadd6|Cmaj9|Gadd6|Dadd6/F#|Dadd6|Em7|A9sus"),
    ("end", "Dadd6|Bm7|Em7|Gadd6|Dsus|Gadd6|Em7|Dsus"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
r .5 F#4 .5 E4 .5 D4 .5 B3 1.5 r .5|A3 1.5 r 2.5
r .5 E4 .5 D4 .5 C4 .5 G3 1.5 r .5|B3 1.5 r 2.5
r .5 F#4 .5 G4 .5 F#4 .5 D4 1 E4 .5 r .5|r 1 B3 .5 D4 .5 A3 1.5 r .5
r .5 G4 .5 F#4 .5 E4 .5 B3 1 D4 .5 r .5|E4 2 r 2"""
GOES_ON = """\
B3 .5 D4 .5 r .5 E4 1 D4 .5 B3 .5 r .5|A3 1.5 r 2.5
G3 .5 B3 .5 r .5 D4 1 B3 .5 G3 .5 r .5|F#3 1.5 r 2.5
G3 .5 C4 .5 r .5 E4 1 D4 .5 C4 .5 r .5|B3 1.5 r 1.5 D4 .5 E4 .5
G4 1 F#4 .5 E4 .5 D4 1 B3 .5 r .5|A3 2.5 r 1.5"""
MINOR = """\
F#5 1.5 E5 .5 D5 1 B4 1|E5 .5 D5 .5 B4 1 r 2
D5 1.5 B4 .5 A4 1 F#4 1|G4 .5 A4 .5 B4 1 r 2
A5 1.5 F#5 .5 E5 1 D5 1|F#5 .5 E5 .5 D5 1 r 2
G5 1 E5 1 D5 .5 B4 .5 r 1|C#5 2.5 r 1.5"""
MINOR_FALLS = """\
D4 1.5 B3 .5 A3 1 r 1|C#4 1.5 A3 .5 F#3 1 r 1
B3 1.5 G3 .5 E3 1 r 1|D4 2 r 2
E4 1.5 D4 .5 B3 1 r 1|F#4 1.5 D4 .5 B3 1 r 1
G4 1 E4 1 D4 1 B3 1|E4 2.5 r 1.5"""
ECHOES = """\
r 4|r 1 F#4 .5 E4 .5 D4 .5 B3 .5 r 1
r 4|r 1 E4 .5 D4 .5 B3 .5 A3 .5 r 1
r 4|r 1 G4 .5 E4 .5 D4 .5 B3 .5 r 1
B3 1 D4 1 E4 1 G4 1|A3 2.5 r 1.5"""
SECOND_VOICE = """\
r 4|r 1.5 F#5 .5 E5 .5 D5 .5 B4 .5 r .5
r 4|r 1.5 E5 .5 D5 .5 B4 .5 G4 .5 r .5
r .5 A4 .5 B4 .5 A4 .5 F#4 1 A4 .5 r .5|r 2.5 F#4 .5 A4 .5 D5 .5
r .5 B4 .5 A4 .5 G4 .5 D5 1 B4 .5 r .5|r 1.5 B4 .5 D5 .5 E5 .5 A4 1"""
GOODBYE = """\
r .5 F#5 .5 E5 .5 D5 .5 B4 1.5 r .5|A4 1.5 r 2.5
r .5 G5 .5 E5 .5 D5 .5 B4 1.5 r .5|G4 1.5 r 2.5"""
LEADS = {
    "theme": THEME,
    "goes on": GOES_ON,
    "organ theme": octaves(THEME, 1),
    "minor": MINOR,
    "minor falls": MINOR_FALLS,
    "echoes": ECHOES,
    "last": THEME,
    "end": GOODBYE,
}

# the trombone speaks late, so it begins early
BLOWN = Touch(0.95, 3, -0.1, 0.008)
HELD_LONG = Touch(0.98, 0, -0.15, 0.01)
KEYED = Touch(0.8, 2, 0.02, 0.006)
# Who plays what: part, section, melody, velocity, touch. A thrown part goes into the
# long echo, so it has only a few notes with rests behind them.
PLAYED = [
    (
        "thrown trombone",
        "opening",
        "r 4|r 1.5 E4 .5 D4 .5 B3 1 r .5|r 4|r 1.5 D4 .5 B3 .5 G3 1 r .5",
        62,
        BLOWN,
    ),
    (
        "thrown organ",
        "opening",
        "r 4|r 4|r 4|r 4|r 4|r 2.5 F#4 .5 A4 .5 r .5|r 4|r 1.5 D5 .5 B4 .5 r 1.5",
        62,
        KEYED,
    ),
    ("trombone", "theme", THEME, 64, BLOWN),
    ("trombone", "goes on", GOES_ON, 64, BLOWN),
    (
        "thrown organ",
        "goes on",
        (
            "r 4|r 2 F#5 .5 E5 .5 D5 .5 r .5|r 4|r 2 E5 .5 D5 .5 B4 .5 r .5|"
            "r 4|r 1.5 G4 .5 B4 .5 r 1.5|r 4|r 2.5 G4 .5 A4 .5 r .5"
        ),
        66,
        KEYED,
    ),
    (
        "thrown trombone",
        "desk",
        (
            "r 4|r 2 A3 .5 r 1.5|r 4|r 4|"
            "r 4|r .5 F#4 .5 E4 .5 D4 .5 r 2|r 4|r 2 E4 .5 r 1.5"
        ),
        64,
        BLOWN,
    ),
    ("organ", "organ theme", octaves(THEME, 1), 76, KEYED),
    (
        "thrown trombone",
        "organ theme",
        (
            "r 4|r 2 F#4 .5 D4 1 r .5|r 4|r 2 D4 .5 E4 1 r .5|"
            "r 4|r 4|r 4|r 2.5 D4 .5 B3 .5 r .5"
        ),
        62,
        BLOWN,
    ),
    ("organ", "minor", MINOR, 76, KEYED),
    (
        "low trombone",
        "minor",
        "D3 4|E3 4|F#3 4|A3 3 r 1|D3 4|B3 3 r 1|G3 4|A3 3 r 1",
        62,
        HELD_LONG,
    ),
    ("trombone", "minor falls", MINOR_FALLS, 64, BLOWN),
    (
        "thrown organ",
        "minor falls",
        (
            "r 4|r 3 E5 .5 r .5|r 4|r 2 F#5 .5 D5 .5 B4 .5 r .5|"
            "r 4|r 3 A4 .5 r .5|r 4|r 2.5 D5 .5 B4 .5 r .5"
        ),
        66,
        KEYED,
    ),
    ("thrown trombone", "echoes", ECHOES, 62, BLOWN),
    ("trombone", "last", THEME, 66, BLOWN),
    ("organ", "last", SECOND_VOICE, 72, KEYED),
    ("organ", "end", GOODBYE, 72, KEYED),
    ("low trombone", "end", "A3 4|F#3 4|E3 4|D3 3 r 1", 62, HELD_LONG),
    (
        "thrown trombone",
        "end",
        "r 4|r 4|r 4|r 4|r .5 E4 .5 D4 .5 B3 .5 A3 1 r 1|r 4|r 1 D4 .5 B3 .5 G3 1 r 1",
        58,
        BLOWN,
    ),
    ("low trombone", "end", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|D3 3 r 1", 56, HELD_LONG),
]

# The organ strikes chords after the beats, by section, for bars that come in turn
Rhythm = list[Hit]
OFF = [Hit(beat + 0.5, 0.2, 80 - 6 * (beat % 2)) for beat in range(4)]
BUBBLE = [*OFF, Hit(0.75, 0.12, 54), Hit(1.75, 0.12, 50), Hit(2.75, 0.12, 54)]
SKANK: dict[str, list[Rhythm]] = {
    "opening": [[]] * 4 + [OFF[1::2]] * 2 + [OFF] * 2,
    "theme": [OFF],
    "goes on": [BUBBLE, [*BUBBLE, Hit(3.75, 0.12, 50)]],
    "organ theme": [OFF[::2], OFF],
    "minor": [OFF],
    "minor falls": [BUBBLE, OFF],
    "last": [BUBBLE],
    "end": [OFF, OFF, OFF[1::2], OFF[1:2]] + [[]] * 4,
}
# strokes that go into the long echo
STABS: dict[str, list[Rhythm]] = {
    "opening": [[Hit(0, 0.3, 74)], [Hit(0, 0.3, 66)]] * 2 + [[]] * 4,
    "desk": [[Hit(0.5, 0.2, 76)], [], [], [Hit(1.5, 0.2, 72)]],
    "echoes": [[Hit(0.5, 0.25, 74)], []],
    "end": [[]] * 4
    + [[Hit(0, 0.3, 70)], [Hit(0, 0.3, 66)], [Hit(0, 0.3, 60)], [Hit(1, 0.3, 54)]],
}
HOLD = [Hit(0, 3.9, 56)]
HELD: dict[str, list[Rhythm]] = {
    "minor": [HOLD],
    "echoes": [HOLD],
    "last": [HOLD],
    "end": [[]] * 4 + [HOLD] * 3 + [[Hit(0, 2.8, 56)]],
}
LOWEST_STRUCK, LOWEST_HELD = 55, 50

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
CALL: Figure = (
    [
        Hit(0, 0.65, 94),
        Hit(0.75, 0.2, 74),
        Hit(1.5, 0.4, 82),
        Hit(2, 0.95, 90),
        Hit(3.5, 0.4, 78),
    ],
    [0, 0, 4, 7, 9],
)
ANSWER: Figure = (
    [
        Hit(0, 0.45, 90),
        Hit(0.5, 0.45, 80),
        Hit(2.5, 0.4, 80),
        Hit(3, 0.4, 84),
        Hit(3.5, 0.4, 76),
    ],
    [7, 4, 0, -5, LEADING],
)
DOWN: Figure = (CALL[0], [0, 0, 4, 7, 4])
BUSY: Figure = (
    [
        Hit(0, 0.4, 96),
        Hit(0.75, 0.2, 74),
        Hit(1, 0.4, 84),
        Hit(1.5, 0.4, 80),
        Hit(2, 0.4, 92),
        Hit(2.75, 0.2, 74),
        Hit(3, 0.8, 84),
    ],
    [0, -5, 0, 4, 7, 4, 0],
)
LATE: Figure = (
    [
        Hit(1, 0.2, 78),
        Hit(1.25, 0.2, 74),
        Hit(1.5, 0.4, 88),
        Hit(2, 0.8, 84),
        Hit(3.5, 0.4, 80),
    ],
    [7, 9, 7, 4, LEADING],
)
STEADY: Figure = (
    [
        Hit(0, 0.4, 92),
        Hit(0.5, 0.4, 76),
        Hit(1.5, 0.4, 82),
        Hit(2, 0.4, 88),
        Hit(3, 0.4, 82),
        Hit(3.5, 0.4, 76),
    ],
    [0, 0, 3, 7, 10, 7],
)
LONG: Figure = ([Hit(0, 1.4, 90), Hit(1.5, 0.4, 76), Hit(2, 1.6, 84)], [0, 7, 0])
BREAK: Figure = ([Hit(0, 0.4, 90)], [0])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [LONG, ANSWER, CALL, ANSWER],
    "theme": [CALL, ANSWER],
    "goes on": [DOWN],
    "desk": [BUSY, LATE] * 3 + [BUSY, ANSWER],
    "organ theme": [LONG, ANSWER],
    "minor": [STEADY],
    "minor falls": [LONG, LONG, LONG, ANSWER],
    "last": [CALL, ANSWER, BUSY, ANSWER, CALL, BREAK, BUSY, ANSWER],
    "end": [CALL, LONG, LONG, ([Hit(0, 1.4, 86)], [0])] + [NONE] * 4,
}
LOWEST_BASS = 33

# Drums in sixteenths, see score.steps(): the kick waits for the second beat
DROP = {
    "kick": ["....x.......x...", "....x.......x..g"],
    "rim": ["....x.......x...", "....x.....g.x..."],
    "hat": ["o.g.o.o.o.g.o.o.", "o.g.o.o.o.g.o.og"],
}
DRUMS: Patterns = {
    "theme": DROP,
    "goes on": DROP | {"rim": ["....x.......x..g", "....x..g....x..."]},
    "desk": DROP | {"rim": ["....x..g..g.x...", "....x.....g.x.g."]},
    "organ theme": DROP | {"hat": ["..o...o...o...o."]},
    "minor": {
        "kick": ["x...o...x...o..."],
        "rim": ["........x.......", "........x.....g."],
        "hat": ["..o...o...o...o.", "..o...o...o..go."],
    },
    "minor falls": {
        "kick": ["x...o...x...o..."],
        "rim": ["........x.......", "........x..g...."],
        "hat": ["o.o.g.o.o.o.g.o."],
    },
    "last": DROP | {"hat": ["o.ogo.o.o.ogo.o."]},
    "end": DROP | {"hat": ["..o...o...o...o."]},
}
SILENT = {"kick": "", "rim": "", "hat": ""}
FILLS: Fills = {
    ("opening", 5): {"thrown rim": "............o..."},
    ("opening", 6): {"hat": "..o...o...o...o."},
    ("opening", 7): {"hat": "..o...o...o...o.", "rim": "....o.......o.oo"},
    ("theme", 7): {"rim": "....x.......", "thrown rim": "............o..."},
    ("goes on", 3): {"kick": "....x...", "rim": "....x..g..g.....", "hat": "o.g."},
    ("goes on", 7): {"rim": "....x...g.o.x.oo"},
    ("desk", 3): {"rim": "....x.......", "thrown rim": "............x..."},
    ("desk", 7): {
        "kick": "....x...",
        "rim": "",
        "thrown rim": "....x...",
        "hat": "o.g.",
    },
    ("organ theme", 7): {"rim": "....x...g.g.x.x."},
    ("minor", 7): {"kick": "x...o...x.......", "rim": "", "thrown rim": "........o"},
    ("minor falls", 7): {
        "kick": "x...............",
        "rim": "",
        "hat": "o.o.",
        "thrown rim": "....x...",
    },
    ("last", 3): {"rim": "....x.....g.x.oo"},
    # the whole band stops for a moment, the melody goes on alone
    ("last", 5): {"kick": "....x...", "rim": "....x...", "hat": "o.g.o..."},
    ("last", 7): {"rim": "....x.......", "thrown rim": "............o..."},
    ("end", 2): {"kick": "....o.......o...", "rim": "....o.......o..."},
    ("end", 3): {"kick": "....o...", "rim": "....o...", "hat": ""},
    **{("end", bar): SILENT for bar in range(4, 8)},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1973)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    accompany(score)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """Strokes and held chords of the organ, and the bass."""
    band = Band(score, LEADS)
    struck = (
        ("skank", SKANK, LOWEST_STRUCK),
        ("stab", STABS, LOWEST_STRUCK),
        ("held", HELD, LOWEST_HELD),
    )
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        for part, rhythms, bottom in struck:
            if section in rhythms:
                rhythm = rhythms[section][number % len(rhythms[section])]
                band.chords(part, bar, rhythm, bottom)
        if section in BASSES:
            line, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, line, above, LOWEST_BASS)


def organ(part: str, level: float, pan: float, echo: Echo | None) -> Track:
    """The organ behind a closed filter."""
    return Track(
        sampled(part, PERCUSSIVE_ORGAN),
        level,
        room=0.2,
        low=160,
        high=1300,
        pan=pan,
        chorus=0.003,
        echo=echo,
    )


def trombone(part: str, level: float, echo: Echo | None) -> Track:
    """The trombone, a little beside the middle."""
    return Track(
        sampled(part, TROMBONE),
        level,
        room=0.3,
        low=90,
        high=4000,
        pan=-0.08,
        width=0.7,
        echo=echo,
    )


def drum(part: str, kit: int, level: float, low: float, high: float) -> Track:
    """A drum of a kit of the soundfont."""
    sound = Instrument(part, kit, 110, 64, drums=True)
    return Track(sound, level, room=0.25, low=low, high=high)


MIX = Mix(
    tracks={
        "trombone": trombone("trombone", -18.5, TAIL),
        "thrown trombone": trombone("thrown trombone", -21, THROW),
        "low trombone": trombone("low trombone", -27.5, None),
        "organ": organ("organ", -18.5, 0.08, TAIL),
        "thrown organ": organ("thrown organ", -23, 0.15, THROW),
        "stab": organ("stab", -23, 0.1, THROW),
        "skank": organ("skank", -26.5, 0.25, TAIL._replace(level=0.15)),
        "held": organ("held", -31, -0.2, None)._replace(room=0.4),
        "bass": Track(sampled("bass", FINGER_BASS), -20, low=33, width=0.2),
        "kick": drum("kick", ROOM_KIT, -23.5, 38, 3000),
        "rim": drum("rim", STANDARD_KIT, -31, 200, 5000),
        "thrown rim": drum("thrown rim", STANDARD_KIT, -32, 200, 4000)._replace(
            echo=THROW._replace(feedback=0.55)
        ),
        "hat": drum("hat", STANDARD_KIT, -39, 1500, 7500)._replace(pan=0.2),
    },
    gains=(
        (0, -3),
        (4, -2),
        (8, 0),
        (56, 0),
        (57, -1.5),
        (63, -1.5),
        (64, 1),
        (72, 1),
        (76, 0),
        (80, -1),
    ),
    room=1.6,
    ring=3,
)

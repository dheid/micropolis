"""The music for the monster "Nonconforming Use": G minor, G major at the end, 112 BPM.

A mambo march of 64 bars, a wink at old monster films. Something very large walks
through the city and has one step too many: tuba and bass drum go in fives, five, five
and six beats in every four bars, while drums and hand drums keep dancing in four. The
baritone saxophone has the tune. When it is all over, the tune is in G major, and at
last the steps come out even. Bars from 1:

- 1-4 opening: G and D alone, steps far away; from bar 3 the shaker and the hand drums
- 5-12 the theme on the saxophone, a tune that always comes in one beat later
- 13-20 mambo: a riff of the brass, short answers of the saxophone
- 21-28 the brass takes the theme, the saxophone creeps behind it by semitones
- 29-36 five steps down the stairs, and the brass laughs about each flight
- 37-44 on tiptoe: the saxophone nearly alone, it only looks into the windows
- 45-52 the last theme with everybody, the fullest passage, ending in G major
- 53-60 relief: the tune in major and in step, saxophone and brass in turn
- 61-64 end: the steps go away, a last wink, G major

The leitmotif, in G minor G A Bb D: low and short on the tuba in bar 37 (disguise 7),
and bright in G major, G A B D, on the brass in bar 61.
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, close_voice, drums, swell
from bending import Saxophone
from palette import sampled
from score import (
    BEATS,
    Instrument,
    Score,
    SoftKeys,
    Stroke,
    Touch,
    lowest,
    octaves,
    pitch,
)
from studio import Mix, Track

TITLE = "Nonconforming Use"
SECONDS = (120, 180)
TEMPO = 112
SLOWEST = 84  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.1
TUBA, BRASS, BARITONE = 58, 61, 67  # programs
STANDARD_KIT, ROOM_KIT = 0, 8
KEYS = {
    "bass drum": 35,
    "snare": 38,
    "cymbal": 57,
    "slap": 62,
    "conga": 63,
    "low conga": 64,
    "shaker": 82,
}

THEME_CHORDS = "Gm|Gm Cm|Cm6 F#dim/D|F#dim/D Gm|Gm|Gm Cm6|Gm/Bb F#dim/D|F#dim/D {last}"
FORM = [
    ("opening", "Gadd6|Gadd6|Gadd6|Gadd6"),
    ("theme", THEME_CHORDS.format(last="Gm")),
    ("mambo", "Gm7|C9|Gm7|F#dim/D|Gm7|Eb7|F#dim/D|Gm"),
    ("brass theme", THEME_CHORDS.format(last="Gm")),
    ("stairs", "Cm|Ab7|Gm|Eb7|F#dim/D|D7b9|Gm|F#dim/D"),
    ("tiptoe", "Gm|Gm7|Ebmaj7|Bb/D|Cm7|F7|C#dim/A|F#dim/D"),
    ("last", THEME_CHORDS.format(last="G")),
    ("relief", "G|G/B|Cadd6|G/B|Em7|Am7|D7|Gadd6"),
    ("end", "Gadd6|Em7|Gadd6|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
G2 .5 G2 .5 Bb2 1 C#3 1 D3 1|r 1 C3 .5 C3 .5 Eb3 1 F#3 1
G3 1 r 1 Bb3 1 A3 .5 F#3 .5|D3 1 Eb3 .5 C#3 .5 D3 1 r 1
G2 .5 G2 .5 Bb2 1 C#3 1 D3 1|r 1 Eb3 .5 Eb3 .5 G3 1 A3 1
Bb3 1 r 1 D4 1 C4 .5 A3 .5|F#3 .5 A3 .5 G3 1 r 2"""
MAMBO = """\
r .5 G4 .5 r .5 G4 .5 Bb4 1 A4 .5 G4 .5|r .5 E4 .5 G4 1 r 2
r .5 G4 .5 r .5 G4 .5 D5 1 C5 .5 A4 .5|F#4 1 r 3
r .5 Bb4 .5 r .5 Bb4 .5 D5 1 C5 .5 Bb4 .5|r .5 G4 .5 Bb4 1 r 2
r .5 A4 .5 r .5 A4 .5 C5 1 Bb4 .5 A4 .5|G4 1 r 3"""
MAMBO_ANSWERS = """\
r 4|r 2.5 Bb3 .5 G3 .5 E3 .5|r 4|r 1.5 A3 .5 C4 .5 A3 .5 F#3 .5 D3 .5
r 4|r 2.5 Db4 .5 Bb3 .5 G3 .5|r 4|r 1.5 D3 .5 F3 .5 F#3 .5 G3 1"""
CREEPING = """\
r 4|G3 .5 F#3 .5 r 3|r 1 Eb3 .5 E3 .5 r 2|r 3 C#3 .5 D3 .5
r 4|Bb3 .5 A3 .5 r 3|r 1 F#3 .5 G3 .5 r 2|r 2 D3 .5 C#3 .5 D3 1"""
STAIRS = """\
C4 1 B3 1 Bb3 1 A3 1|Ab3 1 r 3|G3 1 F#3 1 F3 1 E3 1|Eb3 1 r 3
D3 1 Eb3 1 E3 1 F3 1|F#3 1 r 3|G3 .5 A3 .5 Bb3 1 C#4 1 D4 1|r 4"""
LAUGHING = """\
r 4|r 1.5 C5 .5 Bb4 .5 C5 .5 Ab4 .5 F#4 .5|r 4|r 1.5 Bb4 .5 A4 .5 Bb4 .5 G4 .5 Eb4 .5
r 4|r 1.5 A4 .5 G#4 .5 A4 .5 C5 .5 Eb5 .5|r 4|r .5 D5 .5 r .5 A4 .5 F#4 1 r 1"""
SHORT_MOTIF = "G2 .5 r .5 A2 .5 r .5 Bb2 .5 r .5 D3 .5 r .5"
TIPTOE = """\
r 4|r 1.5 D3 .5 r .5 F3 .5 G3 1|Bb3 2 G3 1 Eb3 1|F3 2.5 r 1.5
Eb3 1 G3 1 C4 2|A3 2.5 r 1.5|Bb3 1.5 G3 .5 E3 1 C#3 1|D3 2 r 2"""
LAST = octaves(THEME, 1)
RELIEF = """\
G3 .5 G3 .5 B3 1 D4 1 E4 1|D4 2 B3 1 r 1|r 4|r 4
E3 .5 E3 .5 G3 1 B3 1 D4 1|C4 1 G3 1 A3 1.5 r .5|D3 .5 D3 .5 F#3 1 A3 1 C4 1|B3 3 r 1"""
RELIEF_BRASS = """\
r 4|r 4|C4 .5 C4 .5 E4 1 G4 1 A4 1|G4 2 D4 1 r 1
r 4|r 4|r 4|r 1 G4 .5 B4 .5 A4 .5 G4 1 r .5"""
# the brass behind the theme strikes so briefly that nothing can rub
LEADS = {"mambo": MAMBO, "tiptoe": TIPTOE, "relief": RELIEF}

STRUCK = Touch(0.82, 4, 0, 0.006)
SUNG = Touch(0.95, 3, -0.06, 0.008)
STOMPED = Touch(0.7, 3, 0, 0.005)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("brass", "mambo", MAMBO, 54, STRUCK),
    ("brass", "brass theme", LAST, 53, STRUCK),
    ("brass", "stairs", LAUGHING, 51, STRUCK),
    ("bass", "stairs", octaves(STAIRS, -1), 96, STOMPED),
    ("bass", "tiptoe", SHORT_MOTIF, 76, STOMPED),
    ("brass", "last", LAST, 55, STRUCK),
    ("brass", "relief", RELIEF_BRASS, 46, SUNG),
    ("bass", "end", "G2 1 r 1 D3 1 r 1|G2 1 r 1 D3 1 r 1|G2 1 r 3|r 4", 62, SUNG),
    ("brass", "end", "G4 1 A4 1 B4 1 D5 1|r 4|r 4|r 4", 40, SUNG),
]
# Lines that are breathed and slide from note to note, with the phrases that fall off:
# part, section, melody, velocity, falls
BREATHED = [
    (
        "saxophone",
        "opening",
        ("r 4|r 1 D3 .5 D3 .5 G3 1 r 1|r 2 G2 .5 G2 .5 D3 1|r 1 G3 .5 E3 .5 D3 1 r 1"),
        48,
        (),
    ),
    ("saxophone", "theme", THEME, 62, (2, 5)),
    ("saxophone", "mambo", MAMBO_ANSWERS, 60, (1, 3)),
    ("saxophone", "brass theme", CREEPING, 54, ()),
    ("saxophone", "stairs", STAIRS, 63, (0, 1, 2)),
    ("saxophone", "tiptoe", TIPTOE, 50, (4,)),
    ("saxophone", "last", THEME, 63, (2,)),
    ("saxophone", "relief", RELIEF, 54, ()),
    ("saxophone", "end", "r 4|r 4|r 1 E4 .5 D4 .5 B3 1 r 1|r 4", 48, ()),
]
EVEN = {
    "bass": (SoftKeys(45, 49, 0.85), SoftKeys(33, 34, 1.12)),
    "saxophone": (SoftKeys(43, 49, 1.1), SoftKeys(53, 56, 0.93)),
}

# The steps in four bars, five, five and six beats: (beat, semitones above the root)
STEPS = (
    ((0, 0), (2, 7), (4, 0)),
    ((5, 0), (7, 7), (9, 0)),
    ((10, 0), (12, 7), (14, 0), (15, 7)),
)
LIMPING = {"opening", "theme", "brass theme", "last"}
FAR = {"opening"}
STEP_BARS = 4
FAR_STEP, NEAR_STEP = 62, 92  # velocities; the first step of each group is harder
HARDER = 8
LOWEST_TUBA, LOWEST_FAR = 33, 43

Rhythm = list[Hit]
Figure = tuple[Rhythm, list[int]]
TUMBAO: list[Figure] = [
    ([Hit(0, 0.5, 88), Hit(1.5, 0.45, 80), Hit(3, 0.8, 88)], [0, 7, 0]),
    ([Hit(1.5, 0.45, 80), Hit(3, 0.8, 88)], [7, LEADING]),
]
IN_STEP: list[Figure] = [
    ([Hit(0, 0.8, 76), Hit(2, 0.8, 68)], [0, 7]),
    ([Hit(0, 0.8, 76), Hit(2, 0.5, 68), Hit(3, 0.5, 64)], [0, 7, LEADING]),
]
NO_BASS: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "mambo": TUMBAO,
    "tiptoe": [
        NO_BASS,
        NO_BASS,
        *[([Hit(0, 0.5, 60)], [0])] * 5,
        ([Hit(0, 0.5, 64), Hit(2, 0.4, 70), Hit(3, 0.4, 76)], [0, 7, 0]),
    ],
    "relief": IN_STEP,
}

# The strokes of the brass, by section, for bars that come in turn
STROKES: dict[str, list[Rhythm]] = {
    "theme": [
        [Hit(1.5, 0.25, 56), Hit(3.5, 0.25, 52)],
        [Hit(0.5, 0.25, 56), Hit(2.5, 0.25, 52)],
    ],
    "last": [
        [Hit(1.5, 0.25, 60), Hit(3.5, 0.25, 58)],
        [Hit(0.5, 0.25, 60), Hit(2.5, 0.25, 58), Hit(3.5, 0.25, 56)],
    ],
    "relief": [[Hit(1.5, 0.25, 50)], [Hit(1.5, 0.25, 50), Hit(3.5, 0.25, 46)]],
}
HELD = {"tiptoe": 48, "relief": 44, "end": 62}
LOWEST_STROKE, LOWEST_HELD = 55, 55

# The riff of a second saxophone below the brass, see Band.gears()
RIFFS = {
    "mambo": ["0--01---2-0-1---", "0--01-2---1-0---"],
    "brass theme": ["--0---1---0---2-", "--0---1-0---2---"],
}
LOWEST_RIFF, HELD_RIFF = 45, 0.35

# Drums in sixteenths, see score.steps(); the bass drum goes with the steps
DANCING = {
    "shaker": ["x.oxx.oxx.oxx.ox"],
    "conga": ["......x.....x.x.", "......x.....x.x."],
    "low conga": ["............o...", "...x..........oo"],
    "slap": ["....x.......o...", "....x..o....o..."],
}
ROLLING = {"snare": ["x.ggo.ggx.gxo.gg", "x.ggo.ggx.x.oggg"]}
DRUMS: Patterns = {
    "theme": DANCING | {"snare": ["....o..g....o.g.", "....o..g....o.gg"]},
    "mambo": DANCING
    | {
        "bass drum": ["x.....o.....x...", "......o.....x..."],
        "snare": ["..g.x..g..g.x.g.", "..g.x..g..g.x.gg"],
        "cymbal": ["o...............", "", "", ""],
    },
    "brass theme": DANCING | ROLLING,
    "stairs": {
        "bass drum": ["x...x...x...x...", "x..............."],
        "shaker": ["", "x.oxx.oxx.oxx.ox"],
        "conga": ["", "......x...x.x.x."],
        "slap": ["", "....x.......x..."],
    },
    "last": DANCING | ROLLING,
    "relief": {
        "shaker": ["o.g.o.g.o.g.o.g."],
        "conga": ["......o.....o.o."],
        "low conga": ["", "............o..."],
        "bass drum": ["o.......o......."],
        "snare": ["....g.......g..."],
    },
}
FILLS: Fills = {
    ("opening", 2): {"shaker": "o.g.o.g.o.g.o.g.", "conga": "......o.....o.o."},
    ("opening", 3): {
        "shaker": "o.goo.goo.goo.go",
        "conga": "......o...o.o.oo",
        "snare": "........ggggoooo",
    },
    ("theme", 0): {"cymbal": "o..............."},
    ("theme", 7): {"snare": "....o...x.xx.xxx"},
    ("mambo", 7): {"snare": "x...x..x..x.x.xx", "bass drum": "x...x..........."},
    ("brass theme", 0): {"cymbal": "o..............."},
    ("brass theme", 7): {"snare": "x.ggo.ggx......."},
    ("stairs", 6): {"snare": "o.o.o...o...o..."},
    ("stairs", 7): {
        "bass drum": "",
        "shaker": "",
        "conga": "x.x..x..x.......",
        "slap": "",
        "snare": "..x...x.........",
    },
    ("tiptoe", 7): {"snare": "........ggggooxx", "low conga": "........x...x.x."},
    ("last", 0): {"cymbal": "x..............."},
    ("last", 4): {"cymbal": "o..............."},
    ("last", 7): {"snare": "x.x.x...x.......", "conga": "", "low conga": ""},
}
DYING = ((63.2, 110), (64.1, 40))  # bar and expression of the last chord
LAST_CHORD = {
    "bass": ("G2",),
    "held": ("D3", "G3", "B3", "D4", "G4"),
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1954)
    for part, keys in EVEN.items():
        score.strike_harder(part, keys)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    first = score.sections["last"]
    score.line("low brass", first, close_voice(score, first, LAST, 1), 50, STRUCK)
    for part, section, text, velocity, falls in BREATHED:
        player = Saxophone(score, part)
        player.play(score.sections[section], text, velocity, falls)
    accompany(score)
    walk(score)
    drums(score, DRUMS, FILLS, KEYS)
    for part, names in LAST_CHORD.items():
        for name in names:
            stroke = Stroke((len(score.bars) - 1) * BEATS, 4.5, pitch(name), 56)
            score.note(part, stroke, 0.01)
        swell(score, part, DYING)
    return score


def accompany(score: Score) -> None:
    """The brass behind the leads, the riff and the tuba where it does not walk."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in STROKES:
            rhythm = STROKES[section][number % len(STROKES[section])]
            band.chords("strokes", bar, rhythm, LOWEST_STROKE)
        if section in HELD:
            hold = [Hit(at, 3.9, HELD[section]) for *_, at, _ in score.chords(bar)]
            band.chords("held", bar, hold, LOWEST_HELD)
        if section in RIFFS:
            pattern = RIFFS[section][number % len(RIFFS[section])]
            band.gears("riff", bar, pattern, LOWEST_RIFF, HELD_RIFF)
        if section in BASSES:
            rhythm, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, rhythm, above, LOWEST_TUBA)


def walk(score: Score) -> None:
    """The steps of tuba and bass drum, which have one beat too many."""
    for bar in range(0, len(score.bars), STEP_BARS):
        section = score.section(bar)
        if section not in LIMPING:
            continue
        bottom = LOWEST_FAR if section in FAR else LOWEST_TUBA
        velocity = FAR_STEP if section in FAR else NEAR_STEP
        for group in STEPS:
            for number, (at, above) in enumerate(group):
                low, tones = _chord(score, bar * BEATS + at)
                tone = (low + above) % 12
                note = lowest(tone if tone in tones else low, bottom)
                loud = velocity + (0 if number else HARDER)
                score.note("bass", Stroke(bar * BEATS + at, 0.75, note, loud), 0.005)
                if section not in FAR:
                    drum = Stroke(bar * BEATS + at, 0.2, KEYS["bass drum"], loud)
                    score.note("bass drum", drum, 0.003)


def _chord(score: Score, at: int) -> tuple[int, list[int]]:
    """The bass and the tones of the chord at a beat of the piece."""
    bar, inside = divmod(at, BEATS)
    return next(
        (low, tones)
        for low, tones, start, held in score.chords(bar)
        if inside < start + held
    )


def winds(part: str, program: int, level: float, pan: float, high: float) -> Track:
    """A player or a section of the band."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.22, low=70, high=high, pan=pan, width=0.5)


def hand(part: str, level: float, pan: float, low: float, high: float) -> Track:
    """A drum of the soundfont."""
    sound = Instrument(part, STANDARD_KIT, 110, 64, drums=True)
    return Track(sound, level, room=0.18, low=low, high=high, pan=pan)


MIX = Mix(
    tracks={
        "saxophone": winds("saxophone", BARITONE, -17.5, 0, 1000),
        "brass": winds("brass", BRASS, -18.5, 0.1, 1100),
        "low brass": winds("low brass", BRASS, -23, -0.12, 1100),
        "strokes": winds("strokes", BRASS, -26, 0.28, 1300),
        "held": winds("held", BRASS, -31, 0.15, 1200),
        "riff": winds("riff", BARITONE, -23.5, -0.28, 1000),
        "bass": Track(
            sampled("bass", TUBA), -20, room=0.12, low=35, high=2500, width=0.2
        ),
        "bass drum": Track(
            Instrument("bass drum", ROOM_KIT, 110, 64, drums=True),
            -22,
            room=0.14,
            low=36,
            high=2500,
        ),
        "snare": hand("snare", -29, 0.08, 150, 5500),
        "cymbal": hand("cymbal", -38, -0.2, 500, 6000),
        "conga": hand("conga", -24.5, 0.2, 120, 3500),
        "low conga": hand("low conga", -24.5, 0.12, 80, 3000),
        "slap": hand("slap", -29, 0.25, 150, 4000),
        "shaker": hand("shaker", -36, -0.2, 1500, 8000),
    },
    gains=(
        (0, 2),
        (3, 2),
        (4, 0),
        (43.5, 0),
        (44, -0.7),
        (52, -0.7),
        (53, 0),
        (60, 0),
        (62, 0.3),
        (64, 0.3),
    ),
    room=1.3,
)

"""The megalopolis at night "Last Mile": D major and F major, 76 BPM, 84 bars.

A quiet storm, the slow and warm soul that late radio plays. The last mile is the way
from the big line to one's own door, and the hardest one to build. The lines of the alto
saxophone are the way home: each of them begins high and sinks, and the electric piano
answers from a window. Bars from 1:

- 1-8 opening: the electric piano alone, from bar 5 the fretless bass
- 9-16 the theme on the saxophone, the brushes begin to stir
- 17-24 the theme with another end, the strings below it
- 25-32 a second melody of the electric piano
- 33-40 F major: chords go down step by step, the strings sing, the saxophone answers
- 41-48 no drums and no bass: the electric piano alone at a red light
- 49-56 the theme on the electric piano over other chords, the saxophone in its rests
- 57-64 the way down in F major again, now on the saxophone
- 65-72 the last theme, saxophone and electric piano in two voices over the strings
- 73-84 end: two last calls, the players go in one after another, the lamp stays on

The leitmotif, in D major D E F# A, hidden: divided in bars 43-44, two notes low and two
high on the electric piano (disguise 8), one note in each bar of the strings in bars
65-68 (2) and backwards, A F# E D, in the strings in bars 73-76 (6).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from bending import Saxophone, slide_bass
from fm import Envelope, FmVoice, Operator
from palette import echo, sampled
from score import BEATS, Instrument, Score, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Last Mile"
TEMPO = 76
SLOWEST = 58  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.06
ELECTRIC_PIANO, FRETLESS_BASS, SLOW_STRINGS, ALTO, BRUSHES = 4, 35, 49, 65, 40
KEYS = {"kick": 36, "rim": 37, "tap": 38, "swirl": 40}

FORM = [
    ("opening", "Em7|A9sus|Em7|A9sus|Gmaj9|F#m7|Em7|A9sus"),
    ("theme", "Dmaj9|Bm7|Gmaj9|A9sus|F#m7|Bm7|Em7|A9sus"),
    ("theme again", "Dmaj9|Bm7|Gmaj9|C9|F#m7|B7b9|Em9|A9sus"),
    ("strain", "Gmaj9|F#m7|Em7|A9sus|Gmaj9|F#m7 B7b9|Em9|A9sus"),
    ("way down", "Fmaj9|Em7|Dm9|Cmaj9|Bbmaj9|Am7|Gm9|A9sus"),
    ("red light", "Bm9|Bm9|Gmaj9|Gmaj9|Em9|Em9|A9sus|A9sus"),
    ("window", "Gmaj9|Em9|Bm9|Cadd6|Dmaj9|Bm7|Em7|A9sus"),
    ("way down again", "Fmaj9|Em7|Dm7|Cmaj9|Bbmaj9|Am7|Gm9|A9sus"),
    ("last", "Dadd6|Em7|Gmaj9|A9sus|F#m7|B7b9|Em9|A9sus"),
    ("end", "Gmaj9|F#m7|Em7|A9sus|Gmaj9|F#m7|Em7|A9sus|Gadd6|Em7|A9sus|Dsus"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 1 E5 2 A4 .5 r .5|B4 1.5 G4 .5 D4 1 r 1
r 1 D5 2 G4 .5 r .5|A4 1.5 E4 .5 D4 1 r 1
r 1 D5 .5 F#5 .5 A5 1.5 r .5|r .5 E5 .5 C#5 .5 A4 2 r .5
r 1 G4 .5 B4 .5 D5 1 F#5 .5 r .5|E5 1.5 D5 .5 B4 1 r 1"""
THEME = """\
C#5 2 A4 .5 F#4 .5 r 1|r 1 D4 .5 E4 .5 A4 1.5 r .5
B4 2 F#4 .5 D4 .5 r 1|r 1 B3 .5 D4 .5 G4 1 E4 .5 r .5
A4 1.5 C#5 .5 E4 1 r 1|r 1 F#4 .5 A4 .5 D4 1.5 r .5
G4 1 F#4 .5 E4 .5 B4 1.5 r .5|A4 .5 G4 .5 E4 .5 D4 1.5 r 1"""
ANSWERS = """\
r 3 F#5 .5 E5 .5|D5 .5 r 3.5|r 3 D5 .5 B4 .5|A4 .5 r 3.5
r 3 E5 .5 C#5 .5|A4 .5 r 3.5|r 4|r 3 B4 .25 D5 .25 E5 .5"""
THEME_AGAIN = """\
C#5 1.5 B4 .5 A4 .5 F#4 .5 r 1|r 1 D4 .5 E4 .5 F#4 .5 A4 1 r .5
B4 2 A4 .5 D4 .5 r 1|r 1 Bb4 .5 G4 .5 E4 1.5 r .5
A4 1 C#5 1 B4 .5 A4 .5 r 1|r 1 F#4 .5 A4 .5 C5 1 B4 .5 r .5
G4 1.5 F#4 .5 E4 .5 D4 .5 r 1|r .5 B3 .5 E4 .5 G4 .5 A4 1 r 1"""
ANSWERS_AGAIN = """\
r 3 A4 .5 C#5 .5|E5 .5 r 3.5|r 3 F#5 .5 D5 .5|C5 .5 r 3.5
r 3 E5 .5 A5 .5|F#5 .5 r 3.5|r 3 G5 .5 F#5 .5|D5 .5 r 2.5 G4 .25 A4 .25 B4 .5"""
STRAIN = """\
B4 .5 D5 .5 F#5 1.5 A5 .5 F#5 .5 r .5|E5 1 C#5 .5 A4 1.5 r 1
G4 .5 B4 .5 D5 1 F#5 .5 E5 .5 D5 .5 r .5|B4 1.5 A4 .5 G4 1 r 1
r .5 D5 .5 F#5 .5 A5 .5 B5 1 A5 .5 r .5
F#5 .75 E5 .25 C#5 .5 r .5 D#5 .75 C5 .25 A4 .5 r .5
B4 .5 D5 .5 G5 1 F#5 .5 E5 .5 r 1|D5 .5 E5 .5 B4 2 r 1"""
DOWN = """\
A4 3 C5 1|B4 3 r 1|F4 2 A4 2|G4 3 r 1
D5 3 C5 1|E4 2 G4 1 r 1|Bb4 2 A4 1 F4 1|G4 3 r 1"""
DOWN_ANSWERS = """\
r 4|r 1.5 G4 .5 E4 .5 D4 .5 r 1|r 4|r 1.5 E4 .5 D4 .5 B3 .5 r 1
r 4|r 1.5 C4 .5 E4 .5 A3 .5 r 1|r 4|r 1 A3 .5 B3 .5 E4 1 r 1"""
RED_LIGHT = """\
r 1 F#5 1 D5 .5 C#5 .5 r 1|B4 2 r 2|D3 1 E3 1 r 2|r 1 F#5 1 A5 1 r 1
r 1 G5 1 F#5 .5 D5 .5 r 1|B4 2 r 2|r 1 E5 .5 D5 .5 B4 1 r 1|A4 1 G4 .5 E4 1.5 r 1"""
OBBLIGATO = """\
r 4|r 2.5 B3 .5 D4 .5 E4 .5|F#4 1 r 3|r 3 C5 .5 B4 .5
A4 .5 r 3.5|r 3 D4 .5 F#4 .5|r 4|r 2.5 E4 .5 G4 .5 A4 .5"""
DOWN_AGAIN = """\
C5 1.5 A4 .5 G4 1 r 1|B4 1 G4 .5 E4 1.5 r 1
A4 1.5 F4 .5 E4 1 r 1|G4 1 E4 .5 D4 1.5 r 1
r .5 D4 .5 F4 .5 A4 .5 C5 1 r 1|C5 .5 B4 .5 G4 1 E4 1 r 1
Bb4 1 A4 .5 F4 .5 D4 1 r 1|r .5 B3 .5 D4 .5 E4 .5 G4 1 r 1"""
LAST = """\
C#5 1.5 B4 .5 A4 .5 F#4 .5 r 1|r 1 D4 .5 E4 .5 G4 .5 B4 1 r .5
B4 1.5 A4 .5 F#4 .5 D4 .5 r 1|r .5 B3 .5 D4 .5 E4 .5 G4 1.5 r .5
A4 1 C#5 1.5 A4 .5 r 1|C5 1 B4 .5 A4 .5 F#4 1 r 1
G4 1 B4 1 A4 .5 G4 .5 r 1|E4 .5 G4 .5 D4 2 r 1"""
SECOND_VOICE = """\
r 2.5 D5 .5 F#5 .5 E5 .5|D5 .5 r 2.5 D5 .5 G5 .5|F#5 .5 r 2 A5 .5 F#5 .5 D5 .5
E5 1 r 3|r 2.5 E5 .5 A5 .5 F#5 .5|D#5 .5 r 2.5 C5 .5 D#5 .5
E5 .5 r 2 F#5 .5 G5 .5 F#5 .5|D5 .5 r 2 B4 .5 E5 .5 r .5"""
END = """\
B4 2 A4 .5 F#4 .5 r 1|r 4|G4 2 F#4 .5 D4 .5 r 1|r 4
r 4|r 4|r 1 B3 .5 D4 .5 G4 1 E4 .5 r .5|D4 2.5 r 1.5|r 4|r 4|r 4|r 4"""
END_PIANO = """\
r 3 F#5 .5 E5 .5|C#5 1.5 A4 .5 r 2|r 3 D5 .5 B4 .5|A4 1.5 E4 .5 r 2
r 1 D5 .5 F#5 .5 A5 1 r 1|r .5 E5 .5 C#5 .5 A4 1.5 r 1|r 4|r 1.5 B4 .5 D5 .5 E5 .5 r 1
r 1 E5 2 A4 .5 r .5|B4 1.5 G4 .5 D4 1 r 1|r 1 D5 2 G4 .5 r .5|r 4"""
# The long notes that the chords make way for
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "theme again": THEME_AGAIN,
    "strain": STRAIN,
    "way down": DOWN,
    "red light": RED_LIGHT,
    "window": THEME,
    "way down again": DOWN_AGAIN,
    "last": LAST,
    "end": END_PIANO,
}

# The saxophone: section, melody, velocity, phrases that fall
SUNG: list[tuple[str, str, float, tuple[int, ...]]] = [
    ("theme", THEME, 54, ()),
    ("theme again", THEME_AGAIN, 55, (3,)),
    ("way down", DOWN_ANSWERS, 51, ()),
    ("window", OBBLIGATO, 51, ()),
    ("way down again", DOWN_AGAIN, 56, ()),
    ("last", LAST, 57, ()),
    ("end", END, 50, ()),
]
# The electric piano: section, melody, velocity
STRUCK = [
    ("opening", OPENING, 58),
    ("theme", ANSWERS, 54),
    ("theme again", ANSWERS_AGAIN, 55),
    ("strain", STRAIN, 63),
    ("red light", RED_LIGHT, 58),
    ("window", THEME, 64),
    ("last", SECOND_VOICE, 57),
    ("end", END_PIANO, 55),
]
BOWED = Touch(1.02, 2, -0.15, 0.01)
GENTLE = Touch(1.05, 2, 0, 0.008)
SHADOW = Touch(1, 2, 0.02)  # struck with the saxophone, whose tone it carries

Rhythm = list[Hit]
FLOATING: list[Rhythm] = [
    [Hit(0, 1.3, 58), Hit(1.5, 2.3, 54)],
    [Hit(0, 2.3, 58), Hit(2.5, 1.3, 53)],
]
OFF: list[Rhythm] = [
    [Hit(0, 0.7, 58), Hit(1.5, 0.9, 54), Hit(3.5, 0.45, 50)],
    [Hit(0.5, 0.9, 54), Hit(2, 1.7, 56)],
]
HELD: list[Rhythm] = [[Hit(0, 1.95, 54), Hit(2, 1.9, 51)]]
CHORDS: dict[str, list[Rhythm]] = {
    "opening": HELD,
    "theme": FLOATING,
    "theme again": OFF,
    "strain": FLOATING[::-1],
    "way down": OFF,
    "red light": [[Hit(0, 3.9, 50)]],
    "window": OFF[::-1],
    "way down again": FLOATING,
    "last": OFF,
    "end": [*FLOATING * 2, *HELD * 7, []],
}
LAYERS = {"theme again", "strain", "window", "way down again"}  # with held strings
CHORDS_LOWEST, STRINGS_LOWEST = 52, 55
# The leitmotif in the strings: section, the note of each bar
HIDDEN = {"last": ("D4", "E4", "F#4", "A4"), "end": ("A4", "F#4", "E4", "D4")}

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
LAZY: list[Figure] = [
    ([Hit(0, 1.4, 80), Hit(1.5, 0.45, 66), Hit(2.5, 1.3, 74)], [0, 0, 7]),
    ([Hit(0, 1.9, 80), Hit(2.5, 0.9, 72), Hit(3.5, 0.45, 68)], [0, 7, LEADING]),
]
WALK: list[Figure] = [
    (
        [Hit(0, 1.4, 82), Hit(1.5, 0.45, 66), Hit(2, 0.9, 74), Hit(3.5, 0.45, 68)],
        [0, 7, 12, LEADING],
    ),
    (
        [Hit(0, 0.9, 82), Hit(1.5, 0.9, 70), Hit(2.5, 0.9, 74), Hit(3.5, 0.45, 68)],
        [0, 7, 0, LEADING],
    ),
]
LONG: Figure = ([Hit(0, 3.7, 72)], [0])
NONE: Figure = ([], [])
TWO: Figure = ([Hit(0, 1.8, 80), Hit(2, 1.4, 76), Hit(3.5, 0.45, 66)], [0, 0, LEADING])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE, NONE, NONE, NONE, LONG, LONG, LONG, LAZY[1]],
    "theme": LAZY,
    "theme again": WALK,
    "strain": [LAZY[0], LAZY[1], LAZY[0], LAZY[1], WALK[0], TWO, *LAZY],
    "way down": LAZY[::-1],
    "window": [LAZY[0], WALK[0]],
    "way down again": WALK[::-1],
    "last": WALK,
    "end": [*LAZY * 2, LONG, LONG, LONG, LONG, *[NONE] * 4],
}
LOWEST_BASS = 31
SLIDES = 2  # every second long note of the bass slides

# Drums in sixteenths, see score.steps()
STIRRING = {
    "swirl": ["o.......o......."],
    "kick": ["o.........g.....", "o.....g...o....."],
    "tap": ["....g.......g..."],
}
SLOW_BEAT = {
    "swirl": ["o.......o......."],
    "kick": ["x.........o.....", "x.....g...o....."],
    "tap": ["....o..g....o...", "....o.......o..g"],
    "rim": ["..............g.", "......g........."],
}
DRUMS: Patterns = {
    "theme": STIRRING,
    "theme again": SLOW_BEAT,
    "strain": SLOW_BEAT | {"rim": ["....g.....g.....", "..g...........g."]},
    "way down": STIRRING,
    "window": STIRRING | {"rim": ["......g.......g."]},
    "way down again": SLOW_BEAT,
    "last": SLOW_BEAT | {"kick": ["x..g......o.....", "x.....g...o..g.."]},
}
FILLS: Fills = {
    ("theme", 7): {"tap": "....g.......g.go"},
    ("theme again", 7): {"tap": "....o..g....o.go"},
    ("strain", 7): {"tap": "....o.......g...", "rim": ""},
    ("way down", 7): {
        "tap": "....g...........",
        "kick": "o...............",
        "swirl": "o...............",
    },
    ("window", 7): {"tap": "....g.......g.go"},
    ("way down again", 7): {"tap": "....o..g....o.go"},
    ("last", 7): {"tap": "....o.......g...", "rim": ""},
    **{
        ("end", bar): {"swirl": "o.......o.......", "kick": "o..............."}
        for bar in range(4)
    },
    ("end", 4): {"swirl": "o..............."},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=2)
    saxophone = Saxophone(score, "sax")
    for section, text, velocity, falls in SUNG:
        saxophone.play(score.sections[section], text, velocity, falls)
        score.line("shadow", score.sections[section], text, velocity - 6, SHADOW)
    for section, text, strength in STRUCK:
        score.line("piano", score.sections[section], text, strength, GENTLE)
        score.line("tines", score.sections[section], text, strength, GENTLE)
    score.line("strings", score.sections["way down"], DOWN, 72, BOWED)
    for section, names in HIDDEN.items():
        for number, name in enumerate(names):
            beat = (score.sections[section] + number) * BEATS
            score.note("strings", Stroke(beat, 3.95, pitch(name), 66), 0.01)
    accompany(score)
    for name in ("D3", "A3", "B3", "E4"):
        stroke = Stroke((len(score.bars) - 1) * BEATS, 4.5, pitch(name), 52)
        score.note("chords", stroke, 0.012)
    slide_bass(score, "bass", SLIDES)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The chords of the electric piano, the held strings and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        rhythm = CHORDS[section][number % len(CHORDS[section])]
        band.chords("chords", bar, rhythm, CHORDS_LOWEST, 0.02)
        if section in LAYERS:
            hold = [Hit(at, held - 0.05, 60) for *_, at, held in score.chords(bar)]
            band.chords("layer", bar, hold, STRINGS_LOWEST, 0)
        if section in BASSES:
            line, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, line, above, LOWEST_BASS)


def brush(part: str, level: float, pan: float) -> Track:
    """A drum of the kit that is played with brushes."""
    sound = Instrument(part, BRUSHES, 110, 64, drums=True)
    return Track(sound, level, room=0.2, low=40, high=6000, pan=pan)


def electric(part: str, level: float, pan: float, room: float) -> Track:
    """The electric piano, a track for each thing it does."""
    sound = sampled(part, ELECTRIC_PIANO)
    return Track(sound, level, room=room, low=100, pan=pan, chorus=0.003)


def strings(part: str, level: float, high: float) -> Track:
    """The strings behind everybody."""
    return Track(
        sampled(part, SLOW_STRINGS), level, room=0.4, low=160, high=high, width=1.1
    )


TINES = FmVoice(
    Operator(1, 1, Envelope(0.003, 0.5, 0.2, 0.12)),
    Operator(3, 1.4, Envelope(0.002, 0.3, 0.3, 0.12)),
)
MIX = Mix(
    tracks={
        "sax": Track(
            sampled("sax", ALTO),
            -18.5,
            room=0.4,
            low=120,
            high=3200,
            pan=0.06,
            width=0.5,
            echo=echo(TEMPO, 0.25, 0.14),
        ),
        "shadow": electric("shadow", -29, 0.06, 0.3),
        "piano": electric("piano", -20.5, -0.12, 0.3)._replace(
            echo=echo(TEMPO, 0.3, 0.18)
        ),
        "tines": Track(TINES, -26, room=0.3, low=300, high=4500, pan=-0.12),
        "chords": electric("chords", -24.5, -0.2, 0.25),
        "strings": strings("strings", -22, 3000),
        "layer": strings("layer", -28.5, 2400),
        "bass": Track(sampled("bass", FRETLESS_BASS), -21.5, low=40, width=0.2),
        "kick": brush("kick", -26, 0),
        "tap": brush("tap", -32, 0.08),
        "rim": brush("rim", -36, -0.15),
        "swirl": brush("swirl", -34, 0.15),
    },
    gains=((0, -0.5), (4, 0), (40, 0), (41, 1), (48, 0), (76, 0), (84, -2)),
    room=2,
    ring=3.2,
)

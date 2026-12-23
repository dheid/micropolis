"""The city by night "One Window Left": D major and B minor, 78 BPM, 88 bars.

Trip-hop, very calm. The lit windows of a tall house go out one after another: from the
middle on each round loses a sound for good, until one electric piano is left. Bars
from 1:

- 1-8 opening: the electric piano alone, from bar 5 with bass and choir
- 9-16 the theme on the electric piano, a soft and dusty beat far behind it
- 17-24 a long line of the cello, the electric piano answers: all windows are lit
- 25-32 the theme moves on, higher and with more rests
- 33-40 B minor, the choir is gone: the cello sings, the beat is half as dense
- 41-48 the electric piano takes over, low; the hat is gone
- 49-56 the beat is gone: back in D, the cello holds one note in each bar
- 57-64 the theme an octave lower, the cello above it
- 65-72 the bass is gone: the last line of the cello
- 73-80 the cello is gone: the electric piano alone; in bars 77-78 somebody turns the
  light on once more, and the choir hums two chords
- 81-88 end: the first notes again, with longer and longer rests

The leitmotif, in D major D E F# A, hidden: divided between the low cello and a high
electric piano in bars 29-30 (disguise 8), one note in each bar of the cello in bars
49-52 (2) and backwards, one note in each bar below the melody, in bars 73-76 (6).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import echo, sampled
from score import Instrument, Score, Touch
from studio import Mix, Track
from synth import Timbre

TITLE = "One Window Left"
TEMPO = 78
SLOWEST = 58  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.1
ELECTRIC_PIANO, CELLO, CHOIR = 4, 42, 52  # programs
STANDARD_KIT, DUSTY_KIT = 0, 32
KEYS = {"kick": 36, "snare": 38, "hat": 42}
ROUND_BASS = Timbre(
    voices=(0,),
    cutoff=320,
    sweep=0.8,
    fall=0.12,
    attack=0.015,
    decay=0.5,
    sustain=0.7,
    release=0.16,
    body=1.4,
)

FORM = [
    ("opening", "Dsus|Gadd6|Dsus|Asus|Gmaj9|Em7|Gm69|A9sus"),
    ("theme", "Dmaj9|Fmaj9|Gmaj9|Em9|Dmaj9|Fmaj9|Gm69|A9sus"),
    ("all lit", "Gmaj9|Em9|Dmaj9/F#|Fmaj9|Gmaj9|Bbmaj9|Em9|A9sus"),
    ("theme moves", "Dmaj9|Fmaj9|Gmaj9|Gm69|Dmaj9/A|Bm9|Em7|F#7"),
    ("no choir", "Bm9|Gmaj9|Em9|Cmaj9|Bm9|Gmaj9|Em9|F#7"),
    ("no hat", "Bm9|E9|Gmaj9|Dmaj9/F#|Em7|Cmaj9|Em9|A9sus"),
    ("no beat", "Gmaj9|Em9|Dmaj9/F#|Fmaj9|Gmaj9|Gm69|Dmaj9/A|A9sus"),
    ("theme lower", "Dmaj9|Fmaj9|Gmaj9|Em9|Bbmaj9|Fmaj9|Gm69|A9sus"),
    ("no bass", "Gmaj9|Dmaj9/F#|Em9|Bm9|Cmaj9|Gmaj9/B|Em9|A9sus"),
    ("alone", "Dmaj9|Bm9|Em9|Gmaj9|Fmaj9|Cmaj9|Gm69|A9sus"),
    ("end", "Dsus|Gadd6|Dsus|Asus|Gadd6|Em7|Gadd6|Dsus"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 1 D5 1 E5 1 A4 1|B4 2 G4 1 D5 1
r 1 E5 1 D5 .5 B4 .5 A4 1|r 1 D5 1 B4 1 r 1
D5 1 E5 .5 D5 .5 B4 1 r 1|r 2 G4 .5 B4 .5 D5 1
Bb4 1.5 A4 .5 G4 1 r 1|B4 1 A4 1 r 2"""
THEME = """\
r .5 A4 .5 C#5 .5 E5 1 D5 .5 C#5 .5 A4 .5|C5 1.5 A4 .5 G4 1 r 1
r .5 B4 .5 D5 .5 F#5 1.5 D5 .5 B4 .5|F#5 1.5 D5 .5 r 2
r .5 A4 .5 C#5 .5 F#5 1 E5 .5 C#5 .5 A4 .5|G5 1.5 E5 .5 C5 1 r 1
Bb4 1 D5 1 E5 1 r 1|E5 1.5 D5 .5 B4 1 r 1"""
CELLO_LINE = """\
B3 3 D4 1|E4 2.5 r 1.5
A3 2 F#3 2|C4 3 r 1
D4 3 B3 1|A3 1 C4 1 F4 2
E4 2 D4 1 B3 1|D4 3 r 1"""
THEME_MOVES = """\
r 1 F#5 1 E5 .5 C#5 .5 r 1|E5 1.5 C5 .5 A4 1 r 1
r 1 B4 .5 D5 .5 A5 1 F#5 1|E5 1.5 D5 .5 Bb4 1 r 1
A4 1 C#5 1 r 2|r 4
r 1 G4 .5 B4 .5 D5 1 r 1|C#5 2 A#4 1 r 1"""
CELLO_SINGS = """\
D4 2 C#4 1 B3 1|A3 3 r 1
G3 1 B3 1 E4 2|D4 2.5 r 1.5
F#4 2 D4 1 C#4 1|B3 3 r 1
G3 1 A3 1 B3 1 D4 1|C#4 3 r 1"""
LOW_PIANO = """\
r 1 F#4 1 B4 1 C#5 1|D5 1.5 B4 .5 G#4 1 r 1
r 1 A4 1 B4 1 F#5 1|E5 1.5 C#5 .5 A4 1 r 1
r 1 G4 .5 B4 .5 D5 2|E5 2 B4 1 r 1
r 1 F#4 .5 A4 .5 B4 1 G4 1|E4 2 r 2"""
BACK_IN_D = """\
r 1 D5 1 B4 1 A4 1|B4 1.5 G4 .5 E4 1 r 1
r 1 C#5 1 E5 1 A5 1|G5 1.5 E5 .5 C5 1 r 1
r 1 F#5 1 D5 .5 B4 .5 r 1|E5 1 D5 1 Bb4 1 r 1
A4 1 C#5 1 F#5 1 E5 1|D5 2 B4 1 r 1"""
THEME_LOWER = """\
r .5 A3 .5 C#4 .5 E4 1 D4 .5 C#4 .5 A3 .5|C4 1.5 A3 .5 G3 1 r 1
r .5 B3 .5 D4 .5 F#4 1.5 D4 .5 B3 .5|F#4 1.5 D4 .5 r 2
r .5 A3 .5 C4 .5 F4 1 D4 .5 C4 .5 A3 .5|G4 1.5 E4 .5 C4 1 r 1
Bb3 1 D4 1 E4 1 r 1|E4 1.5 D4 .5 B3 1 r 1"""
LAST_CELLO = """\
B3 2 D4 2|F#4 2.5 r 1.5
E4 1 D4 1 B3 1 G3 1|B3 3 r 1
D4 1 E4 1 G4 2|F#4 2 D4 1 r 1
B3 2 G3 1 E3 1|D3 3 r 1"""
ALONE = """\
r 1 C#5 1 E5 1 r 1|D5 2 C#5 1 r 1
r 1 B4 1 G5 1 r 1|F#5 1.5 D5 .5 B4 1 r 1
r 1 A4 1 C5 1 E5 1|D5 2.5 r 1.5
Bb4 1 D5 1 E5 1 r 1|E5 1 D5 .5 B4 .5 r 2"""
END = """\
r 1 D5 1 E5 1 A4 1|B4 2 r 2
r 1 E5 1 D5 .5 B4 .5 r 1|A4 2 r 2
r 2 D5 1 E5 1|B4 2 r 2
r 1 G4 1 A4 1 r 1|B4 4"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "all lit": CELLO_LINE,
    "theme moves": THEME_MOVES,
    "no choir": CELLO_SINGS,
    "no hat": LOW_PIANO,
    "no beat": BACK_IN_D,
    "theme lower": THEME_LOWER,
    "no bass": LAST_CELLO,
    "alone": ALONE,
    "end": END,
}

RINGING = Touch(1.15, 3, 0, 0.012)
LAZY = Touch(1, 3, 0.05, 0.012)
BOWED = Touch(1, 2, -0.18, 0.01)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("piano", "opening", OPENING, 66, RINGING),
    ("piano", "theme", THEME, 72, LAZY),
    (
        "cello",
        "theme",
        "r 4|r 2 E3 2|r 4|r 2 E3 2|r 4|r 3 G3 1|Bb3 3 r 1|G3 2 A3 1 r 1",
        62,
        BOWED,
    ),
    ("cello", "all lit", CELLO_LINE, 74, BOWED),
    (
        "piano",
        "all lit",
        ("r 4|r 2.5 G5 .5 B4 1|r 4|r 3 E5 .5 G5 .5|r 4|r 4|r 4|r 2 B4 .5 D5 .5 E5 1"),
        62,
        LAZY,
    ),
    ("piano", "theme moves", THEME_MOVES, 72, LAZY),
    (
        "cello",
        "theme moves",
        "r 4|r 2 A3 2|B3 3 r 1|Bb3 3 r 1|D3 2 E3 2|r 4|B3 3 r 1|C#4 2 E4 1 r 1",
        62,
        BOWED,
    ),
    ("bell", "theme moves", "r 4|r 4|r 4|r 4|r 4|r 1 F#5 1.5 A5 1.5", 58, RINGING),
    ("cello", "no choir", CELLO_SINGS, 74, BOWED),
    (
        "piano",
        "no choir",
        (
            "r 4|r 3 D5 .5 F#5 .5|r 4|r 2.5 E5 .5 G5 1|"
            "r 4|r 3 A5 .5 F#5 .5|r 4|r 3 E4 .5 A#4 .5"
        ),
        60,
        LAZY,
    ),
    ("piano", "no hat", LOW_PIANO, 74, LAZY),
    (
        "cello",
        "no hat",
        "r 4|r 3 B3 1|r 4|r 3 A3 1|r 4|r 3 G3 1|r 4|r 2 D4 1 E4 1",
        60,
        BOWED,
    ),
    ("piano", "no beat", BACK_IN_D, 72, LAZY),
    (
        "cello",
        "no beat",
        "D3 4|E3 4|F#3 4|A3 4|r 4|G3 3 r 1|F#3 3 r 1|G3 2 A3 1 r 1",
        62,
        BOWED,
    ),
    ("piano", "theme lower", THEME_LOWER, 78, LAZY),
    (
        "cello",
        "theme lower",
        "r 4|r 3 E4 1|r 4|r 2 E4 2|r 4|r 3 C4 1|r 4|r 3 E4 1",
        60,
        BOWED,
    ),
    ("cello", "no bass", LAST_CELLO, 72, BOWED),
    (
        "piano",
        "no bass",
        ("r 4|r 2.5 A4 .5 C#5 1|r 4|r 3 F#5 1|r 4|r 3 B4 .5 D5 .5|r 4|r 3 B4 .5 D5 .5"),
        60,
        LAZY,
    ),
    ("piano", "alone", ALONE, 68, RINGING),
    ("low", "alone", "A3 4|F#3 4|E3 4|D3 4", 62, Touch(1)),
    ("piano", "end", END, 62, RINGING),
]

# Held chords, by section, for bars that come in turn
Rhythm = list[Hit]
STILL: list[Rhythm] = [[Hit(0, 3.9, 56)]]
LEANING: list[Rhythm] = [
    [Hit(0, 2.3, 56), Hit(2.5, 1.3, 48)],
    [Hit(0.5, 3.2, 54)],
]
SPARSE: list[Rhythm] = [[Hit(0, 3.6, 54)], [Hit(1, 2.6, 50)]]
CHORDS: dict[str, list[Rhythm]] = {
    "opening": STILL,
    "theme": LEANING,
    "all lit": LEANING[::-1],
    "theme moves": SPARSE,
    "no choir": [[Hit(0.5, 1.2, 54), Hit(2, 1.8, 50)], [Hit(0, 2.6, 54)]],
    "no hat": SPARSE[::-1],
    "no beat": STILL,
    "theme lower": [[Hit(2, 1.8, 52)], [Hit(0, 1.4, 50), Hit(2.5, 1.3, 54)]],
    "no bass": [[Hit(0, 3.9, 60)], [Hit(0, 2.4, 58)]],
    "alone": [[Hit(0, 3.9, 54)], [Hit(0, 3, 52)]],
    "end": [[Hit(0, 3.8, 52)], [Hit(0, 3.8, 48)]],
}
WITH_CHOIR = {"theme": 52, "all lit": 60, "theme moves": 52}  # velocities
CHOIR_ENTERS = 4  # bar
LIGHT_AGAIN = (76, 77)  # bars
LOWEST_CHORD, HIGHER_CHORD = 50, 60
ROLL = 0.02  # beats between the notes of a chord

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
SLOW_BASS: list[Figure] = [
    ([Hit(0, 1.3, 86), Hit(2.5, 1, 76)], [0, 7]),
    ([Hit(0, 1.3, 86), Hit(2.5, 0.8, 74), Hit(3.5, 0.45, 62)], [0, 0, LEADING]),
]
SINGING_BASS: list[Figure] = [
    ([Hit(0, 1.3, 86), Hit(1.75, 0.5, 66), Hit(2.5, 1.2, 78)], [0, 7, 4]),
    ([Hit(0, 1.8, 86), Hit(2.5, 0.8, 74), Hit(3.5, 0.45, 62)], [0, 7, LEADING]),
]
LONG_BASS: list[Figure] = [
    ([Hit(0, 2.6, 82)], [0]),
    ([Hit(0, 2.6, 82), Hit(3, 0.8, 66)], [0, LEADING]),
]
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + LONG_BASS[:1] * 4,
    "theme": SLOW_BASS,
    "all lit": SINGING_BASS,
    "theme moves": SLOW_BASS,
    "no choir": LONG_BASS,
    "no hat": SLOW_BASS[::-1],
    "no beat": [LONG_BASS[0]] * 5 + [LONG_BASS[1], LONG_BASS[0], LONG_BASS[1]],
    "theme lower": [([Hit(0, 1.6, 78)], [0]), ([Hit(0, 1.6, 74)], [0])],
}
LOWEST_BASS = 33

# Drums in sixteenths, see score.steps()
DUST = {
    "kick": ["o.........o.....", "o.....g...o....."],
    "snare": ["....o.......o...", "....o.......o..g"],
    "hat": ["o.g.o.g.o.g.o.g.", "o.g.o.g.o.g.o.gg"],
}
DRUMS: Patterns = {
    "theme": DUST,
    "all lit": DUST | {"kick": ["o......g..o.....", "o.....g...o..g.."]},
    "theme moves": DUST | {"hat": ["o...o...o...o...", "o...o...o...o.g."]},
    "no choir": {
        "kick": ["o...............", "o.........g....."],
        "snare": ["........o......."],
        "hat": ["o...g...o...g..."],
    },
    "no hat": {
        "kick": ["o...............", "o.........g....."],
        "snare": ["........o......."],
    },
}
FILLS: Fills = {
    ("theme", 0): {"kick": "", "snare": ""},
    ("theme", 1): {"kick": "", "snare": "............g..."},
    ("theme moves", 5): {"kick": "o...............", "snare": ""},
    ("theme moves", 7): {
        "kick": "o...............",
        "snare": "....o...........",
        "hat": "",
    },
    ("no hat", 6): {"snare": "........g......."},
    ("no hat", 7): {"kick": "g...............", "snare": ""},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=2359)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    accompany(score)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """Chords, choir and bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        rhythm = CHORDS[section][number % len(CHORDS[section])]
        bottom = HIGHER_CHORD if section == "theme lower" else LOWEST_CHORD
        band.chords("keys", bar, rhythm, bottom, ROLL)
        if section in WITH_CHOIR:
            band.chords("choir", bar, [Hit(0, 3.9, WITH_CHOIR[section])], LOWEST_CHORD)
        if section in BASSES:
            line, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, line, above, LOWEST_BASS)
    for bar in (*range(CHOIR_ENTERS, score.sections["theme"]), *LIGHT_AGAIN):
        band.chords("choir", bar, [Hit(0, 3.9, 46)], LOWEST_CHORD)


def electric_piano(part: str, level: float, pan: float) -> Track:
    """A voice of the electric piano with its echo."""
    return Track(
        sampled(part, ELECTRIC_PIANO),
        level,
        room=0.3,
        low=130,
        pan=pan,
        width=0.75,
        chorus=0.004,
        echo=echo(TEMPO, 0.4, 0.2),
    )


def drum(part: str, kit: int, level: float, low: float, high: float) -> Track:
    """A drum of a kit of the soundfont, far behind the others."""
    sound = Instrument(part, kit, 110, 64, drums=True)
    return Track(sound, level, room=0.35, low=low, high=high)


MIX = Mix(
    tracks={
        "piano": electric_piano("piano", -18.5, 0.05),
        "bell": electric_piano("bell", -23, 0.3),
        "low": electric_piano("low", -24, -0.1),
        "keys": electric_piano("keys", -27, -0.12)._replace(echo=None),
        "cello": Track(
            sampled("cello", CELLO), -20.5, room=0.45, low=90, high=5000, pan=-0.15
        ),
        "choir": Track(sampled("choir", CHOIR), -29, room=0.6, low=170, high=4000),
        "bass": Track(ROUND_BASS, -22, duck=0.15, low=35, width=0.2),
        "kick": drum("kick", DUSTY_KIT, -25, 40, 2500),
        "snare": drum("snare", DUSTY_KIT, -30, 140, 4500),
        "hat": drum("hat", STANDARD_KIT, -41, 1500, 7000)._replace(pan=0.2),
    },
    gains=(
        (0, -2.2),
        (3, -2),
        (8, 0),
        (46, 0),
        (50, -1.5),
        (56, -1),
        (60, 0),
        (80, 0),
        (88, -2),
    ),
    room=2.4,
)

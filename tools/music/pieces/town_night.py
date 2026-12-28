"""The town by night "Night Line": E minor and G major, 68 BPM, 76 bars.

A late piano trio. The last bus is on its round, and a muted trumpet comes by three
times: it walks along, it sits down for a while, it waves from far away. Bars from 1:

- 1-4 opening: the piano alone
- 5-12 the theme on the piano over a walking bass and brushes; the trumpet comes by
  for the first time and finishes the thought of the piano
- 13-20 the theme goes on without it, an inner voice moves down by semitones
- 21-28 the bus stop: a short dry figure with rests, the left hand answers
- 29-36 G major: a long melody over broken chords, the brushes only stir
- 37-44 the second visit: the trumpet low and for eight bars, the piano answers
- 45-52 bass and piano alone: the bass sings, the left hand softly an octave above it,
  the right hand speaks in its rests
- 53-60 the theme an octave lower over other chords
- 61-68 the last theme with a second voice; third visit, a few high and soft calls
- 69-76 end: brushes and bass leave, the piano returns to its first notes

The leitmotif G A B D, hidden: one note in each bar in the middle voice of the piano in
bars 13-16 (disguise 2) and backwards in the same voice in bars 69-72 (6).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import sampled
from score import Instrument, Score, Touch, octaves
from studio import Mix, Track

TITLE = "Night Line"
TEMPO = 68
SLOWEST = 51  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.16
PIANO, MUTED_TRUMPET, ACOUSTIC_BASS, BRUSHES = 0, 59, 32, 40  # programs
KEYS = {"swirl": 40, "tap": 38, "ride": 51, "pedal": 44}

FORM = [
    ("opening", "Em7|Gadd6|Em7|Am9 B7b9"),
    (
        "theme",
        (
            "Em9 Gmaj9/D|C#m7b5 Cmaj9|Bm7 E9sus|Am9 D9|"
            "Gmaj9 Bbmaj7|Am9 D9sus|Cmaj9 Cm69|Gmaj9 B7b9"
        ),
    ),
    (
        "theme goes on",
        (
            "Em7 Gadd6/D|A9/C# Cadd6|Bm7 E9sus|Am9 D9|"
            "Gmaj9 C9|F#m7b5 B7b9|Em9 A9|Am9 B7b9"
        ),
    ),
    ("stop", "Cmaj9|Bm7|Am9|Gmaj9|F#m7b5|B7b9|Em9|Am9 D9sus"),
    ("middle", "Gmaj9|Em9|Cmaj9|Cm69|Gmaj9/B|Bbmaj7|Am9|D9sus"),
    ("visit", "Gmaj9|Em9|Cmaj9|Cm69|G/D|E7b9|Am9 D9|Gmaj7 B7b9"),
    ("alone", "Em9|Am9|D9|Gmaj9|Cmaj9|F#m7b5|B7b9|B7b9"),
    (
        "other light",
        ("Cmaj9 Bm7|A9 Am9|D9 Bm7|Em9 D9|Gmaj9/B Bbmaj7|Am9 D9sus|Cmaj9 Cm69|Bm7 B7b9"),
    ),
    (
        "last",
        (
            "Em9 Gmaj9/D|C#m7b5 Cmaj9|Bm7 E9sus|Am9 D9|"
            "Gmaj9 Bbmaj7|Am9 D9sus|Cmaj9 Cm69|Gmaj9 Bm7"
        ),
    ),
    ("end", "Em9|Cmaj9|Am7|D9sus|Em7|Gadd6|Asus|Em7"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 1 B4 1 D5 1 E5 1|G5 1.5 E5 .5 D5 1 B4 1
r .5 D5 .5 E5 .5 G5 .5 A5 1 G5 .5 E5 .5|C5 1 E5 .5 B4 .5 D#5 1 r 1"""
THOUGHT = """\
r 1 B4 .5 D5 .5 F#5 1.5 E5 .5|E5 1 G5 .5 E5 .5 B4 1.5 r .5
r .5 A4 .5 D5 .5 F#5 .5 A5 1 B5 .5 A5 .5|G5 1.5 E5 .5 F#5 .5 E5 .5 C5 1"""
FINISHED = """\
B4 1 D5 .5 F#5 .5 F5 1 D5 .5 A4 .5|C5 1.5 E5 .5 G5 1 E5 1
B4 1 E5 1 Eb5 1 D5 .5 C5 .5|B4 1.5 A4 .5 D5 1 r 1"""
THEME = f"{THOUGHT}\n{FINISHED}"
THEME_GOES_ON = """\
r 1 B4 .5 D5 .5 F#5 1.5 E5 .5|E5 1 G5 .5 E5 .5 D5 1 B4 .5 r .5
r .5 A4 .5 D5 .5 F#5 .5 B5 1.5 A5 .5|G5 .5 F#5 .5 E5 1 D5 .5 C5 .5 r 1
B4 .5 D5 .5 A5 1 G5 .5 E5 .5 D5 1|C5 1 E5 .5 F#5 .5 D#5 1 r 1
G5 1 F#5 .5 D5 .5 C#5 1 B4 .5 A4 .5|C5 1 B4 .5 A4 .5 F#4 1 r 1"""
STOP = """\
E5 .5 r .5 D5 .5 B4 .5 r 2|r 1 D5 .5 r .5 A4 .5 F#4 .5 r 1
C5 .5 r .5 B4 .5 G4 .5 r 2|r 1 B4 .5 r .5 F#4 .5 D4 .5 r 1
A4 .5 C5 .5 E5 1 r 1 C5 .5 A4 .5|D#5 1 C5 .5 A4 .5 r 2
G4 .5 B4 .5 F#5 1.5 D5 .5 r 1|E5 1 C5 .5 A4 .5 r 2"""
STOP_ANSWERS = """\
r 2.5 G3 .5 B3 .5 r .5|r 3 D4 .5 A3 .5
r 2.5 E3 .5 G3 .5 r .5|r 3 B3 .5 G3 .5
r 2 E4 .5 C4 .5 r 1|r 2.5 D#4 .5 F#4 .5 A3 .5
r 3 G3 .5 B3 .5|r 2 G4 .5 E4 .5 D4 .5 r .5"""
MIDDLE = """\
D5 2 B4 1 F#4 1|G4 1.5 A4 .5 B4 2
E5 2 D5 1 G4 1|A4 1.5 G4 .5 Eb5 1 r 1
D5 1 F#5 1 A5 1.5 F#5 .5|F5 1.5 D5 .5 A4 1 r 1
C5 1 E5 1 B5 1.5 A5 .5|G5 1.5 E5 .5 D5 1 r 1"""
VISIT = """\
r 1 D4 1 F#4 1 A4 1|G4 2.5 r 1.5
r .5 E4 .5 G4 1 B4 1 D5 1|C5 1.5 A4 .5 G4 1 r 1
B4 1.5 A4 .5 G4 1 D4 1|F4 1.5 G#4 .5 B4 1 r 1
C5 1 B4 .5 G4 .5 E4 1 F#4 1|G4 2 r 2"""
VISIT_ANSWERS = """\
r 4|r 2.5 B4 .5 D5 .5 F#5 .5
r 4|r 3 Eb5 .5 D5 .5
r 4|r 3 D5 .5 F5 .5
r 4|r 2 D#5 .5 F#5 .5 A5 1"""
BASS_SINGS = """\
E2 1 r 1 B2 .5 D3 .5 F#3 1|E3 1.5 C3 .5 A2 1 r 1
D2 1 r 1 A2 .5 C3 .5 E3 1|D3 1.5 B2 .5 G2 1 r 1
C2 1 r 1 G2 .5 B2 .5 E3 1|C3 1.5 A2 .5 F#2 1 r 1
B1 1 r 1 D#3 .5 C3 .5 A2 1|F#2 1 B1 1 r 2"""
PIANO_SPEAKS = """\
r 1 B4 .5 D5 .5 r 2|r 2 G5 .5 E5 .5 B4 1
r 1 F#4 .5 C5 .5 r 2|r 2 F#5 .5 D5 .5 B4 1
r 1 E5 .5 D5 .5 r 2|r 2 E5 .5 C5 .5 A4 1
r 1 C5 .5 F#4 .5 r 2|r 1 F#4 .5 A4 .5 C5 .5 D#5 .5 r 1"""
OTHER_LIGHT = f"""\
{THOUGHT}
B4 1 D5 .5 F#5 .5 F5 1 D5 .5 A4 .5|C5 1.5 E5 .5 G5 1 E5 1
B4 1 E5 1 Eb5 1 D5 .5 C5 .5|B4 1.5 A4 .5 D#5 1 r 1"""
LAST = """\
r 1 B4 .5 D5 .5 F#5 1.5 E5 .5|E5 1 G5 .5 E5 .5 B4 1.5 r .5
r .5 A4 .5 D5 .5 F#5 .5 A5 1 B5 .5 A5 .5|G5 1.5 E5 .5 F#5 .5 E5 .5 C5 1
B4 .5 D5 .5 G5 .5 F#5 .5 F5 1 D5 1|C5 1.5 E5 .5 G5 1 r 1
B4 .5 D5 .5 E5 1 Eb5 1 D5 .5 C5 .5|B4 1.5 A4 .5 D5 1 r 1"""
SECOND_VOICE = """\
r 1 G4 .5 B4 .5 D5 1.5 B4 .5|B4 1 r 1 G4 1.5 r .5
r 1.5 D5 .5 E5 1 F#5 .5 E5 .5|B4 1.5 A4 .5 C5 1 A4 1
G4 1 B4 1 A4 1 F4 1|A4 1.5 C5 .5 C5 1 r 1
G4 1 G4 1 A4 1 G4 1|F#4 2 A4 1 r 1"""
CALLS = """\
r 4|r 2.5 G5 1 r .5
r 4|r 3.5 A5 .5
B5 1.5 r 2.5|r 3 A5 .5 G5 .5
E5 1 r 3|r 2.5 A5 .5 F#5 1"""
END = """\
r 1 B4 .5 D5 .5 F#5 1 r 1|G5 1 E5 .5 D5 .5 r 2
r 1 C5 .5 E5 .5 B4 1 r 1|A4 1 G4 .5 E4 .5 r 2
r 1 B4 1 D5 1 E5 1|G5 1.5 E5 .5 D5 1 r 1
r 1 A4 1 D5 1 r 1|B4 4"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "stop": STOP,
    "middle": MIDDLE,
    "visit": VISIT,
    "alone": PIANO_SPEAKS,
    "other light": octaves(OTHER_LIGHT, -1),
    "last": LAST,
    "end": END,
}

SINGING = Touch(1, 3, 0.03, 0.012)
RINGING = Touch(1.4, 3, 0, 0.02)
LIGHT = Touch(1.1, 3, 0, 0.012)
DRY = Touch(0.7, 3, 0.02, 0.012)
BLOWN = Touch(0.95, 3, 0.04, 0.012)
INNER = Touch(1, 1, 0.04, 0.012)
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("piano", "opening", 0, OPENING, 64, RINGING),
    ("piano", "theme", 0, THOUGHT, 74, SINGING),
    ("trumpet", "theme", 4, FINISHED, 54, BLOWN),
    ("piano", "theme", 4, "r 4|r 3 B5 .5 A5 .5|r 4|r 3 F#5 .5 A5 .5", 58, LIGHT),
    ("piano", "theme goes on", 0, THEME_GOES_ON, 74, SINGING),
    (
        "inner",
        "theme goes on",
        0,
        "G3 4|A3 4|B3 4|D4 4|F#4 2 E4 2|E4 2 D#4 2|D4 2 C#4 2|C4 2 D#4 2",
        62,
        INNER,
    ),
    ("piano", "stop", 0, STOP, 70, DRY),
    ("inner", "stop", 0, STOP_ANSWERS, 64, DRY),
    ("piano", "middle", 0, MIDDLE, 72, SINGING),
    ("trumpet", "visit", 0, VISIT, 57, BLOWN),
    ("piano", "visit", 0, VISIT_ANSWERS, 60, LIGHT),
    ("bass", "alone", 0, BASS_SINGS, 88, Touch(0.95, 3, 0.02, 0.012)),
    ("inner", "alone", 0, octaves(BASS_SINGS, 1), 74, INNER),
    ("piano", "alone", 0, PIANO_SPEAKS, 60, LIGHT),
    ("piano", "other light", 0, octaves(OTHER_LIGHT, -1), 80, SINGING),
    ("piano", "last", 0, LAST, 78, SINGING),
    ("inner", "last", 0, SECOND_VOICE, 55, INNER),
    ("far trumpet", "last", 0, CALLS, 46, BLOWN),
    ("piano", "end", 0, END, 66, RINGING),
    ("inner", "end", 0, "D4 4|B3 4|A3 4|G3 4", 60, INNER),
    ("left", "end", 7, "E3 4", 54, INNER),
    ("left", "end", 7, "D4 4", 50, INNER),
    ("left", "end", 7, "G4 4", 50, INNER),
]

# The chords of the left hand, by section, for bars that come in turn
Rhythm = list[Hit]
HELD: Rhythm = [Hit(0, 3.9, 56)]
HELD_TWICE: Rhythm = [Hit(0, 1.9, 56), Hit(2, 1.9, 53)]
COMPING: list[Rhythm] = [
    [Hit(0.5, 1.2, 58), Hit(2, 1.6, 62)],
    [Hit(0, 1.3, 58), Hit(1.5, 0.3, 50), Hit(2.5, 1.2, 62)],
]
LEFT: dict[str, list[Rhythm]] = {
    "opening": [HELD, HELD, HELD, HELD_TWICE],
    "theme": COMPING[::-1],
    "theme goes on": [
        [Hit(0, 1.6, 56), Hit(2.5, 1.2, 60)],
        [Hit(0.5, 1.2, 58), Hit(2, 0.4, 52), Hit(3.5, 0.45, 56)],
        [Hit(1.5, 0.4, 54), Hit(2, 1.7, 60)],
        [Hit(0, 1.6, 57), Hit(2.5, 1.2, 55)],
    ],
    "stop": [[Hit(1.5, 0.3, 54)], [Hit(0, 0.4, 58), Hit(2.5, 0.3, 50)]],
    "visit": [
        [Hit(0.5, 2.6, 54)],
        [Hit(0, 2.2, 56)],
        [Hit(0.5, 1.2, 54), Hit(2.5, 1.3, 56)],
        [Hit(0, 1.8, 56), Hit(2, 1.6, 52)],
    ],
    "alone": [[Hit(0.5, 1.4, 54)], [Hit(0.5, 0.4, 50)]],
    "other light": [
        [Hit(0.5, 0.4, 56), Hit(2, 1.4, 58)],
        [Hit(1.5, 0.4, 52), Hit(2.5, 1.3, 58)],
        [Hit(0.5, 1.2, 56), Hit(3, 0.8, 54)],
    ],
    "last": [
        [Hit(0, 0.9, 58), Hit(1.5, 0.4, 54), Hit(2.5, 1.2, 64)],
        [Hit(0.5, 1.2, 60), Hit(2, 1.3, 62), Hit(3.5, 0.45, 56)],
        [Hit(0, 1.4, 60), Hit(2, 0.4, 54), Hit(3, 0.9, 62)],
    ],
    "end": [[Hit(0, 3.8, 54)], [Hit(0, 3, 52)], [Hit(0.5, 3, 50)], [Hit(0, 3.8, 48)]],
}
HIGH_CHORDS = {"other light": 62}  # above the melody, which lies low here
LOWEST_CHORD = 50
ROLL = 0.03  # beats between the notes of a chord, so nobody hears a machine

# The broken chords of the middle part, see Band.gears()
BROKEN = ["0---1---2-3-4---", "0---2---3---2-1-", "0---1---2-4-3---"]
BROKEN_LOWEST, RINGS = 48, 2  # beats

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
STEPS = [
    Hit(0, 0.92, 84),
    Hit(1, 0.9, 74),
    Hit(2, 0.92, 82),
    Hit(3, 0.85, 76),
    Hit(3.5, 0.4, 60),
]
WALK: list[Figure] = [
    (STEPS, [0, 7, 0, 12, LEADING]),
    (STEPS[:4], [0, 12, 0, LEADING]),
    (STEPS, [0, 4, 0, 7, LEADING]),
    (STEPS[:4], [0, 7, 0, LEADING]),
]
HALVES: list[Figure] = [
    ([Hit(0, 1.9, 82), Hit(2, 1.7, 76)], [0, 7]),
    ([Hit(0, 1.9, 82), Hit(2, 0.9, 74), Hit(3, 0.85, 72)], [0, 12, LEADING]),
]
LONG: list[Figure] = [
    ([Hit(0, 3.4, 80)], [0]),
    ([Hit(0, 2.7, 80), Hit(3, 0.85, 68)], [0, LEADING]),
]
TWO_CHORDS: Figure = ([Hit(0, 1.8, 82), Hit(2, 1.7, 76)], [0, 0])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE],
    "theme": WALK,
    "theme goes on": WALK[2:] + WALK[:2],
    "stop": [HALVES[0], HALVES[1]],
    "middle": LONG,
    "visit": [*HALVES, HALVES[0], HALVES[0], *HALVES, TWO_CHORDS, TWO_CHORDS],
    "alone": [NONE],
    "other light": [TWO_CHORDS],
    "last": WALK,
    "end": [LONG[0]] * 3 + [([Hit(0, 2.6, 72)], [0])] + [NONE] * 4,
}
LOWEST_BASS = 28

# Drums in sixteenths, see score.steps()
STIRRING = {"swirl": ["o.......o......."]}
LATE_BEAT = STIRRING | {
    "tap": ["....o.g.....o...", "....o.......o.g."],
    "ride": ["o...x.g.o...x.g."],
    "pedal": ["....x.......x..."],
}
DRUMS: Patterns = {
    "theme": LATE_BEAT,
    "theme goes on": LATE_BEAT | {"ride": ["o...x...o...x.g.", "o...x.g.o...x..."]},
    "stop": {
        "tap": ["........o.....g.", "o...........o..."],
        "pedal": ["....x.......x..."],
    },
    "middle": STIRRING,
    "visit": STIRRING | {"pedal": ["....o.......o..."], "tap": ["............g..."]},
    "other light": STIRRING | {"tap": ["....o.......o...", "....o.g.....o..."]},
    "last": LATE_BEAT | {"ride": ["o...x.g.o...x.g.", "o...x.g.o.g.x.g."]},
}
FILLS: Fills = {
    ("theme goes on", 7): {"tap": "....o.g.o...", "ride": "o...x...o......."},
    ("stop", 7): {"tap": "o.......", "pedal": "....x...", "swirl": "........o......."},
    ("other light", 7): {"tap": "....o...o.g.o.g."},
    ("last", 7): {"ride": "o...x...o.......", "tap": "....o..........."},
    ("end", 0): {"swirl": "o.......o.......", "pedal": "....o.......o..."},
    ("end", 1): {"swirl": "o.......o......."},
    ("end", 2): {"swirl": "o..............."},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1948)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    accompany(score)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The left hand and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in LEFT and bar < len(score.bars) - 1:
            rhythm = LEFT[section][number % len(LEFT[section])]
            bottom = HIGH_CHORDS.get(section, LOWEST_CHORD)
            band.chords("left", bar, rhythm, bottom, ROLL)
        if section == "middle":
            pattern = BROKEN[number % len(BROKEN)]
            band.gears("broken", bar, pattern, BROKEN_LOWEST, RINGS)
        line, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, line, above, LOWEST_BASS)


def brush(part: str, level: float, pan: float, low: float = 25) -> Track:
    """A drum of the kit that is played with brushes."""
    sound = Instrument(part, BRUSHES, 110, 64, drums=True)
    return Track(sound, level, room=0.3, low=low, high=7000, pan=pan)


def piano(part: str, level: float, pan: float) -> Track:
    """A voice of the one piano; each has a level of its own."""
    sound = sampled(part, PIANO)
    return Track(sound, level, room=0.3, low=90, high=7000, pan=pan, width=0.7)


MIX = Mix(
    tracks={
        "piano": piano("piano", -18.5, -0.05),
        "inner": piano("inner", -25, -0.09),
        "left": piano("left", -25, -0.12),
        "broken": piano("broken", -26, -0.12),
        "trumpet": Track(
            sampled("trumpet", MUTED_TRUMPET),
            -18.5,
            room=0.45,
            low=180,
            high=6500,
            pan=0.12,
        ),
        "far trumpet": Track(
            sampled("far trumpet", MUTED_TRUMPET),
            -20.5,
            room=0.8,
            low=250,
            high=2600,
            pan=0.3,
        ),
        "bass": Track(sampled("bass", ACOUSTIC_BASS), -21, room=0.08, low=35),
        "swirl": brush("swirl", -33, 0.15),
        "tap": brush("tap", -32, 0.1),
        "ride": brush("ride", -36, 0.28, low=600),
        "pedal": brush("pedal", -40, -0.2, low=600),
    },
    gains=((0, 0.8), (4, 0), (68, 0), (72, -1.5), (76, -2.5)),
    room=1.8,
)

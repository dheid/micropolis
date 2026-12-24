"""The music for flood, tornado and quake "Return Period": A minor, 88 BPM, 56 bars.

A tone poem for low brass, which ends in G major. The return period is the number of
years after which a flood comes again, and everything here comes in waves: the strings
roll up and down in every bar, the sound swells and sinks with them, and nobody beats
time. The tuba has the tune first: a long note, a climb, a fall. Bars from 1:

- 1-4 opening: E and B alone, the call of a horn, thunder far away
- 5-12 the theme on the tuba, with the cellos an octave above it
- 13-20 the horn takes it into darker chords, the tuba goes against it
- 21-28 the great wave: the bass falls by semitones while the horn climbs
- 29-36 the eye of the storm: the waves stand still, the horn alone
- 37-44 the last theme: horn, tuba and strings with a tune each, turning to G major
- 45-52 relief: the strings sing the theme in G major, the waves are light
- 53-56 end: the horn, and the water lies still

The leitmotif, in A minor A B C E: low and short on the tuba in bar 29 (disguise 7), and
bright in G major, G A B D, on the horn in bars 53-54.
"""

from arrange import Band, Drum, Hit, beat, swell
from palette import sampled
from score import BEATS, Score, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Return Period"
SECONDS = (120, 180)
TEMPO = 88
SLOWEST = 66  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
TIMPANI, SLOW_STRINGS, TUBA, HORN = 47, 49, 58, 60  # programs

FORM = [
    ("opening", "A9sus|A9sus|A9sus|A9sus"),
    ("tuba", "Am|Am/C|F|G#dim/E|C|G7|Am/E G#dim/E|Am"),
    ("horn", "Am|Fmaj7|Dm|Bb|Gm|Dm/F|G#dim/E|Am"),
    ("great wave", "Am|Fm/Ab|C/G|F#m7b5|F|Dm/F|G#dim/E|G#dim/E"),
    ("eye", "Am|Am|Fmaj7|C/E|Dm7|Bb|E9sus|G#dim/E"),
    ("last", "Am|Am/C|F|G#dim/E|C|G7|Am7|D7"),
    ("relief", "G|G/B|Cadd6|D/F#|Em7|C|G/D D7|G"),
    ("end", "Gadd6|Em7|Gadd6|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
TUBA_THEME = """\
A2 3 C3 1|E3 2 D3 1 C3 1|F3 3 E3 1|B2 3 r 1
C3 3 E3 1|G3 2 F3 1 D3 1|E3 2 C3 1 G#2 1|A2 3 r 1"""
CELLOS = """\
A3 3 C4 1|E4 2 D4 1 C4 1|F4 3 E4 1|B3 3 r 1
C4 3 E4 1|G4 2 F4 1 D4 1|E4 2 C4 1 G#3 1|A3 3 r 1"""
HORN_ANSWERS = """\
r 4|r 4|r 4|r 1 E4 1 G#4 1 B4 1
r 4|r 4|r 4|r 1 E4 1 A4 1 B4 1"""
HORN_THEME = """\
A3 3 C4 1|E4 2 D4 1 C4 1|F4 3 A4 1|D4 3 r 1
G4 3 F4 1|A4 2 F4 1 D4 1|E4 2 D4 1 B3 1|C4 3 r 1"""
TUBA_AGAINST = """\
r 4|r 2 A2 1 C3 1|D3 4|r 1 D3 1 F3 1 D3 1
G2 4|r 1 F2 1 A2 1 D3 1|E3 3 D3 1|A2 3 r 1"""
GREAT_WAVE = """\
E4 1 A4 3|F4 1 Ab4 3|E4 1 G4 2 C5 1|A4 3 r 1
A4 1 C5 3|A4 2 F4 1 D4 1|E4 1 G#4 3|B4 3 r 1"""
TUBA_FALLS = """\
A2 4|Ab2 4|G2 3 E3 1|F#2 1 A2 1 C3 1 E3 1
F3 3 E3 1|F2 4|E2 4|r 1 B2 1 D3 1 E3 1"""
SHORT_MOTIF = "A2 .5 r .5 B2 .5 r .5 C3 .5 r .5 E3 .5 r .5"
EYE = """\
r 4|r 2 E4 1 G4 1|E4 2 C4 1 A3 1|G3 3 r 1
A3 1 C4 1 F4 2|D4 3 r 1|E4 2 D4 1 A3 1|B3 3 r 1"""
LAST_HORN = """\
A3 3 C4 1|E4 2 D4 1 C4 1|F4 3 E4 1|G#4 3 B4 1
C5 3 G4 1|B4 2 A4 1 F4 1|E4 2 G4 1 A4 1|F#4 2 A4 2"""
LAST_TUBA = """\
A2 3 E3 1|C3 2 E3 1 A2 1|F2 3 A2 1|E3 3 D3 1
C3 3 B2 1|G2 2 A2 1 B2 1|C3 2 A2 1 C3 1|D3 2 C3 2"""
LAST_STRINGS = """\
C5 4|C5 2 E5 2|A4 3 C5 1|D5 3 B4 1
E5 4|D5 4|C5 2 E5 2|D5 2 F#5 2"""
RELIEF = """\
G4 3 B4 1|D5 2 C5 1 B4 1|E5 3 D5 1|A4 3 r 1
B4 3 D5 1|E5 2 D5 1 C5 1|B4 2 A4 1 F#4 1|G4 3 r 1"""
RELIEF_HORN = """\
D4 4|G4 3 r 1|C4 2 E4 2|D4 1 F#4 1 A4 2
G4 4|E4 2 G4 2|D4 2 C4 2|B3 3 r 1"""
LEADS = {
    "tuba": CELLOS,
    "horn": HORN_THEME,
    "great wave": GREAT_WAVE,
    "eye": EYE,
    "last": LAST_HORN,
    "relief": RELIEF,
}

BLOWN = Touch(1, 4, -0.15, 0.012)
HEAVY = Touch(1, 4, -0.1, 0.012)
BRIEF = Touch(0.9, 4, -0.05, 0.008)
BOWED = Touch(1.03, 3, -0.2, 0.012)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("horn", "opening", "r 4|r 1 E4 2 D4 1|B3 3 r 1|r 1 B3 1 D4 2", 62, BLOWN),
    ("tuba", "tuba", TUBA_THEME, 84, HEAVY),
    ("cellos", "tuba", CELLOS, 70, BOWED),
    ("horn", "tuba", HORN_ANSWERS, 58, BLOWN),
    ("horn", "horn", HORN_THEME, 76, BLOWN),
    ("tuba", "horn", TUBA_AGAINST, 74, HEAVY),
    ("horn", "great wave", GREAT_WAVE, 84, BLOWN),
    ("tuba", "great wave", TUBA_FALLS, 86, HEAVY),
    ("tuba", "eye", SHORT_MOTIF, 78, BRIEF),
    ("horn", "eye", EYE, 60, BLOWN),
    ("horn", "last", LAST_HORN, 90, BLOWN),
    ("tuba", "last", LAST_TUBA, 90, HEAVY),
    ("violins", "last", LAST_STRINGS, 74, BOWED),
    ("violins", "relief", RELIEF, 78, BOWED),
    ("horn", "relief", RELIEF_HORN, 58, BLOWN),
    ("horn", "end", "G3 1 A3 1 B3 2|D4 3 r 1|r 4|r 4", 62, BLOWN),
]

# The waves, see Band.gears(): up and down again in every bar
ROLLING = ["0-1-2-3-4-3-2-1-"]
HIGHER = ["0-1-2-3-4-5-4-2-", "1-2-3-4-5-4-3-1-"]
AGAINST = ["5-4-2-1-0-1-2-4-"]
LIGHT = ["0-1-2-3-4-3-2-1-", "0-2-1-3-2-4-3-1-"]
WAVES = {
    "tuba": ROLLING,
    "horn": HIGHER,
    "great wave": HIGHER[::-1],
    "last": ["0-1-3-4-5-4-3-1-", "0-1-2-4-5-4-2-1-"],
    "relief": LIGHT,
    "end": ["0-1-2-3-2---1---", "0---1---2-------"],
}
CROSSING = {"great wave": AGAINST, "last": AGAINST}
RINGING = 1.1  # beats that a note of the waves lasts, into the next one
LOWEST_WAVE, LOWEST_CROSSING = 48, 55
LAST_WAVE = 2  # bar of the end from which the water lies still

# How loud the strings hold the chords and their basses
HELD = {
    "tuba": 50,
    "horn": 56,
    "great wave": 66,
    "eye": 52,
    "last": 72,
    "relief": 54,
    "end": 46,
}
BASSES = {"horn": 60, "great wave": 70, "last": 72, "relief": 60}
LOWEST_CHORD, LOWEST_BASS = 52, 33

# Each swell lasts two bars: (bar, share of the way from the ebb to the flood)
TIDE = ((0, 0), (1.1, 1), (1.4, 0.95), (1.95, 0.05))
LEVELS = {  # of the ebb and the flood, by section
    "opening": (34, 88),
    "tuba": (66, 100),
    "horn": (70, 108),
    "great wave": (72, 124),
    "eye": (66, 90),
    "last": (86, 126),
    "relief": (76, 104),
    "end": (64, 86),
}
SWELLING = ("strings", "waves", "crossing", "bass")

DRUMS = [
    Drum("opening", 2, 0, "B2", 40, 3.9),
    Drum("opening", 3, 0, "A2", 66, 3.9),
    Drum("tuba", 0, 0, "A2", 84),
    Drum("tuba", 2, 0, "A2", 62),
    Drum("tuba", 3, 1, "E2", 52, 2.9),
    Drum("tuba", 4, 0, "G2", 74),
    Drum("tuba", 6, 0, "E2", 62),
    Drum("tuba", 7, 1, "A2", 58, 2.9),
    Drum("horn", 0, 0, "A2", 80),
    Drum("horn", 2, 0, "D3", 70),
    Drum("horn", 3, 1, "D3", 50, 2.9),
    Drum("horn", 4, 0, "G2", 80),
    Drum("horn", 6, 0, "E2", 66),
    Drum("horn", 6, 2, "E2", 52),
    Drum("horn", 7, 1, "A2", 74, 2.9),
    Drum("great wave", 0, 1, "A2", 92),
    Drum("great wave", 1, 1, "Ab2", 80),
    Drum("great wave", 2, 1, "G2", 84),
    Drum("great wave", 3, 0, "F#2", 58, 3.9),
    Drum("great wave", 4, 1, "F2", 90),
    Drum("great wave", 5, 0, "D3", 66),
    Drum("great wave", 6, 1, "E2", 88),
    Drum("great wave", 7, 0, "E2", 84, 2.4),
    Drum("eye", 7, 0, "E2", 62, 3.9),
    Drum("last", 0, 0, "A2", 96),
    Drum("last", 1, 2, "C3", 70),
    Drum("last", 2, 0, "F2", 80),
    Drum("last", 3, 0, "E2", 62, 3.9),
    Drum("last", 4, 0, "C3", 92),
    Drum("last", 5, 0, "G2", 80),
    Drum("last", 6, 0, "A2", 76),
    Drum("last", 7, 0, "D3", 80, 3.9),
    Drum("relief", 0, 0, "G2", 80),
    Drum("relief", 4, 0, "E2", 50),
]
OPENING = (("E3", 0), ("B3", 0), ("E4", 4), ("G3", 8), ("D4", 12))  # and its beat
LAST_CHORD = {
    "strings": ("G3", "D4", "G4", "B4"),
    "tuba": ("G2",),
    "horn": ("B3",),
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=100)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    accompany(score)
    for drum in DRUMS:
        beat(score, "timpani", drum)
    _hold_ends(score)
    for part in SWELLING:
        swell(score, part, _tides(score))
    return score


def accompany(score: Score) -> None:
    """The strings: held chords, their basses and the waves."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        number = bar - score.sections[section]
        chords = score.chords(bar)
        if section in HELD:
            hold = [Hit(at, 3.95, HELD[section]) for *_, at, _ in chords]
            band.chords("strings", bar, hold, LOWEST_CHORD, 0)
        if section in BASSES:
            bows = [Hit(at, held - 0.05, BASSES[section]) for *_, at, held in chords]
            band.bass(bar, bows, [0] * len(bows), LOWEST_BASS)
        if section == "end" and number >= LAST_WAVE:
            continue
        for part, waves, bottom in (
            ("waves", WAVES, LOWEST_WAVE),
            ("crossing", CROSSING, LOWEST_CROSSING),
        ):
            if section in waves:
                pattern = waves[section][number % len(waves[section])]
                band.gears(part, bar, pattern, bottom, RINGING)


def _hold_ends(score: Score) -> None:
    """The held notes of the opening and the last chord."""
    end = score.sections["tuba"] * BEATS
    for name, start in OPENING:
        stroke = Stroke(start, end - start - 0.1, pitch(name), 58)
        score.note("strings", stroke, 0.015)
    for part, names in LAST_CHORD.items():
        for name in names:
            stroke = Stroke((len(score.bars) - 1) * BEATS, 4.5, pitch(name), 52)
            score.note(part, stroke, 0.015)


def _tides(score: Score) -> list[tuple[float, float]]:
    """The loudness of the strings, which comes and goes every two bars."""
    points = []
    for bar in range(0, len(score.bars), 2):
        ebb, flood = LEVELS[score.section(bar)]
        points += [(bar + at, ebb + (flood - ebb) * share) for at, share in TIDE]
    return points


def brass(part: str, program: int, level: float, pan: float, high: float) -> Track:
    """A player of the brass."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.42, low=40, high=high, pan=pan, width=0.5)


def strings(part: str, level: float, pan: float, low: float, high: float) -> Track:
    """A section of the strings."""
    sound = sampled(part, SLOW_STRINGS)
    return Track(sound, level, room=0.4, low=low, high=high, pan=pan, width=0.45)


MIX = Mix(
    tracks={
        "horn": brass("horn", HORN, -18, 0.1, 5000),
        "tuba": brass("tuba", TUBA, -18.5, -0.05, 4000),
        "cellos": strings("cellos", -25.5, -0.1, 120, 2600),
        "violins": strings("violins", -20.5, -0.1, 150, 2600),
        "strings": strings("strings", -26, 0, 130, 2400),
        "waves": strings("waves", -23, -0.25, 110, 2600),
        "crossing": strings("crossing", -25, 0.3, 130, 2400),
        "bass": strings("bass", -25, 0, 38, 1500)._replace(width=0.2, room=0.2),
        "timpani": Track(
            sampled("timpani", TIMPANI), -21.5, room=0.45, low=40, high=2500, width=0.5
        ),
    },
    gains=(
        (0, 5.5),
        (3, 4.5),
        (4, 0),
        (28, 0),
        (28.5, 2.5),
        (35, 2.5),
        (36, -1.5),
        (43.5, -1.5),
        (44.5, 0),
        (52, 0),
        (53, 1.5),
        (54, 3),
        (56, 3),
    ),
    room=2.8,
    ring=3.5,
)

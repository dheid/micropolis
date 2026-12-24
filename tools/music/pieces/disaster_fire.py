"""The music for a fire "Response Time": E minor, G major at the end, 120 BPM, 72 bars.

A string thriller. A small figure, a note that flickers to its neighbor and back,
catches from part to part and a little higher each time, over a pulse that never waits.
The brave fire brigade is the trombone: it takes the figure and makes a tune of it. The
warm song it has for itself in the middle comes back bright when the fire is out. Bars
from 1:

- 1-4 opening: E and B alone, a soft pulse; from bar 3 the timpani far away
- 5-12 the theme on the trombone over a pulse that counts to three
- 13-20 the figure catches: from the contrabass to the piano, the trombone, the strings
- 21-28 the strings take the theme a fourth higher, the trombone in long notes below
- 29-36 both in canon, the first high point, cut off at once
- 37-44 embers: the trombone sings, no drums, a slow piano
- 45-52 it flares up again: the bass climbs from E to B, sparks above it
- 53-60 the last theme in two voices, the fullest passage, turning to G major
- 61-68 relief: the song of bar 37 in G major, trombone, then strings
- 69-72 end: the piano, a last word of the trombone, G major

The leitmotif, in E minor E F# G B: low and short on trombone and contrabass in bar 45
(disguise 7), and bright in G major, G A B D, on the piano in bars 69-70.
"""

from arrange import LEADING, Band, Drum, Hit, beat, swell
from palette import sampled
from score import BEATS, Score, SoftKeys, Stroke, Touch, lowest, pitch
from studio import Mix, Track

TITLE = "Response Time"
SECONDS = (120, 180)
TEMPO = 120
SLOWEST = 88  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
PIANO, CONTRABASS, TREMOLO, TIMPANI, TROMBONE = 0, 43, 44, 47, 57  # programs

FORM = [
    ("opening", "Em7|Em7|Em7|Em7"),
    ("theme", "Em|C|G|Am7|D#dim/B|Em/G|Am7 D#dim/B|Em"),
    ("catching", "Em|Am|D7|G|C|F#m7b5|D#dim/B|D#dim/B"),
    ("strings", "Am|F|C|Fm|Em|C#m7b5|D#dim/B|Em D#dim/B"),
    ("canon", "Em|C|G/B|Am7|D#dim/B|Em/G|Am7 D#dim/B|Em"),
    ("embers", "C|G/B|Am7|Em|F|C/E|Am7|F#m7b5 D#dim/B"),
    ("flaring up", "Em|Em|F|F#m7b5|G|Am|A#dim|D#dim/B"),
    ("last", "Em|C|G/B|Am7|D#dim/B|Em/G|Am7 D7|D7"),
    ("relief", "G|D/F#|Em7|Bm7|Cadd6|G/B|Am7|D9sus"),
    ("end", "Gadd6|Em7|Gadd6|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
B3 1.5 C4 .5 B3 .5 G3 .5 B3 1|E4 3 r 1|D4 1.5 E4 .5 D4 .5 B3 .5 D4 1|G4 3 r 1
F#4 1.5 G4 .5 F#4 .5 D#4 .5 F#4 1|B4 3 r 1|A4 1 G4 1 F#4 1 D#4 1|E4 3 r 1"""
CAUGHT = {
    "bass": """\
B1 .5 C2 .5 B1 .5 G1 .5 E1 1.5 r .5|r 4
A1 .5 B1 .5 A1 .5 F#1 .5 D2 1.5 r .5|r 4
G1 .5 A1 .5 G1 .5 E1 .5 C2 1.5 r .5|r 4
F#1 .5 G1 .5 F#1 .5 D#1 .5 B1 1.5 r .5|r 4""",
    "low piano": """\
B2 .5 C3 .5 B2 .5 G2 .5 E2 1.5 r .5|r 4
A2 .5 B2 .5 A2 .5 F#2 .5 D3 1.5 r .5|r 4
G2 .5 A2 .5 G2 .5 E2 .5 C3 1.5 r .5|r 4
F#2 .5 G2 .5 F#2 .5 D#2 .5 B2 1.5 r .5|r 4""",
    "sparks": """\
r 2 E4 .5 F#4 .5 E4 .5 B3 .5|C4 1.5 r 2.5
r 2 F#4 .5 G4 .5 F#4 .5 D4 .5|B4 1.5 r 2.5
r 2 G4 .5 A4 .5 G4 .5 E4 .5|C5 1.5 r 2.5
r 2 A4 .5 B4 .5 A4 .5 F#4 .5|D#5 1.5 r 2.5""",
    "trombone": """\
r 4|C4 .5 D4 .5 C4 .5 A3 .5 E4 1.5 r .5
r 4|D4 .5 E4 .5 D4 .5 B3 .5 G4 1.5 r .5
r 4|E4 .5 F#4 .5 E4 .5 C4 .5 A4 1.5 r .5
r 4|F#4 .5 G4 .5 F#4 .5 D#4 .5 B4 1.5 r .5""",
    "strings": """\
r 4|r 2 A4 2|A4 1 r 3|r 2 B4 2
r 4|r 2 C5 2|B4 1 r 3|r 2 D#5 1 F#5 1""",
}
STRINGS = """\
E4 1.5 F4 .5 E4 .5 C4 .5 E4 1|A4 3 r 1|G4 1.5 A4 .5 G4 .5 E4 .5 G4 1|C5 3 r 1
B4 1.5 C5 .5 B4 .5 G4 .5 B4 1|E5 3 r 1|D#5 1 C5 1 A4 1 F#4 1|G4 2 F#4 1 r 1"""
BELOW_STRINGS = """\
A3 3 r 1|r 1 C4 1 F4 1 C4 1|E4 3 r 1|r 1 F3 1 Ab3 1 C4 1
G3 3 r 1|r 1 C#4 1 G4 1 E4 1|F#4 2 D#4 2|B3 2 D#4 1 r 1"""
CANON = """\
B3 1.5 C4 .5 B3 .5 G3 .5 B3 1|E4 3 r 1|D4 1.5 E4 .5 D4 .5 B3 .5 D4 1|G4 3 r 1
F#4 1.5 G4 .5 F#4 .5 D#4 .5 F#4 1|B4 3 r 1|A4 1 G4 1 F#4 1 D#4 1|E4 .5 r 3.5"""
CANON_STRINGS = """\
G4 3 r 1|G4 1.5 A4 .5 G4 .5 E4 .5 G4 1|B4 3 r 1|C5 1.5 D5 .5 C5 .5 A4 .5 C5 1
D#5 3 r 1|E5 1.5 F#5 .5 E5 .5 B4 .5 E5 1|C5 2 A4 1 F#4 1|G4 .5 r 3.5"""
SONG = """\
E4 1.5 G4 .5 C4 2|D4 3 r 1|C4 1.5 E4 .5 A3 2|B3 3 r 1
A3 1.5 C4 .5 F4 2|E4 3 r 1|E4 1 D4 1 C4 1 A4 1|F#4 2 D#4 1 r 1"""
FLARES = """\
r 4|r 2 B3 .5 C4 .5 B3 .5 G3 .5|r 2 C4 .5 D4 .5 C4 .5 A3 .5
E4 .5 F#4 .5 E4 .5 C4 .5 r 2|r 2 D4 .5 E4 .5 D4 .5 B3 .5
E4 .5 F#4 .5 E4 .5 C4 .5 E4 .5 F#4 .5 E4 .5 C4 .5
G4 .5 A4 .5 G4 .5 E4 .5 G4 .5 A4 .5 G4 .5 E4 .5
A4 .5 B4 .5 A4 .5 F#4 .5 D#5 1 r 1"""
FLARING_UP = """\
E3 .5 r .5 F#3 .5 r .5 G3 .5 r .5 B3 .5 r .5|r 4|r 4|A3 2 C4 2
D4 3 r 1|E4 3 r 1|E4 1 C#4 1 E4 2|F#4 2 A4 1 r 1"""
LAST = """\
B3 1.5 C4 .5 B3 .5 G3 .5 B3 1|E4 3 r 1|D4 1.5 E4 .5 D4 .5 B3 .5 D4 1|G4 3 r 1
F#4 1.5 G4 .5 F#4 .5 D#4 .5 F#4 1|B4 3 r 1|A4 1 G4 1 F#4 1 D4 1|F#4 1 A4 1 C5 2"""
LAST_STRINGS = """\
G4 1.5 A4 .5 G4 .5 E4 .5 G4 1|C5 3 r 1|B4 1.5 C5 .5 B4 .5 G4 .5 B4 1|E5 3 r 1
D#5 1.5 E5 .5 D#5 .5 B4 .5 D#5 1|E5 3 r 1|C5 1 B4 1 A4 1 F#4 1|A4 1 C5 1 F#5 2"""
# the piano answers the long notes of the last theme
LAST_SPARKS = """\
r 4|r 1 G5 .5 A5 .5 G5 .5 E5 .5 r 1|r 4|r 1 A5 .5 B5 .5 A5 .5 E5 .5 r 1
r 4|r 1 B5 .5 C6 .5 B5 .5 G5 .5 r 1|r 4|r 4"""
RELIEF = """\
B4 1.5 D5 .5 G4 2|A4 3 r 1|G4 1.5 B4 .5 E4 2|F#4 3 r 1
r 4|r 1 G3 1 B3 1 D4 1|E4 3 C4 1|D4 3 r 1"""
RELIEF_STRINGS = """\
r 4|r 4|r 4|r 4
E4 1.5 G4 .5 C5 2|B4 3 r 1|A4 1.5 B4 .5 E5 2|D5 2 A4 1 r 1"""
RELIEVED = "|".join(
    RELIEF.replace("\n", "|").split("|")[:4]
    + RELIEF_STRINGS.replace("\n", "|").split("|")[4:]
)
LOUDNESS = (84, 84, 84, 68, 84)  # of these parts
LEADS = {
    "theme": THEME,
    "strings": STRINGS,
    "canon": CANON,
    "embers": SONG,
    "flaring up": FLARING_UP,
    "last": LAST,
    "relief": RELIEVED,
}

BLOWN = Touch(0.94, 4, -0.08, 0.007)
SUNG = Touch(1, 3, -0.12, 0.01)
BOWED = Touch(1, 3, -0.1, 0.008)
STRUCK = Touch(0.8, 5, 0, 0.004)
RINGING = Touch(1.2, 3, 0, 0.008)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    (
        "low piano",
        "opening",
        (
            "E3 .5 r 1 E3 .5 r 1 E3 .5 r .5|E3 .5 r 1 E3 .5 r .5 B3 .5 E3 .5 r .5|"
            "E3 .5 B3 .5 r .5 E3 .5 B3 .5 r .5 E3 .5 G3 .5|"
            "E3 .5 B3 .5 D4 .5 E3 .5 B3 .5 D4 .5 E3 .5 G3 .5"
        ),
        56,
        STRUCK,
    ),
    ("trombone", "opening", "r 4|r 4|r 2 B3 .5 G3 .5 B3 1|E4 3 r 1", 58, BLOWN),
    ("trombone", "theme", THEME, 67, BLOWN),
    *(
        (part, "catching", text, velocity, BOWED if part == "strings" else BLOWN)
        for (part, text), velocity in zip(CAUGHT.items(), LOUDNESS, strict=True)
    ),
    ("strings", "strings", STRINGS, 84, BOWED),
    ("trombone", "strings", BELOW_STRINGS, 51, BLOWN),
    ("trombone", "canon", CANON, 71, BLOWN),
    ("strings", "canon", CANON_STRINGS, 86, BOWED),
    ("trombone", "embers", SONG, 60, SUNG),
    ("trombone", "flaring up", FLARING_UP, 67, BLOWN),
    ("sparks", "flaring up", FLARES, 78, STRUCK),
    ("trombone", "last", LAST, 74, BLOWN),
    ("strings", "last", LAST_STRINGS, 90, BOWED),
    ("sparks", "last", LAST_SPARKS, 62, STRUCK),
    ("trombone", "relief", RELIEF, 62, SUNG),
    ("strings", "relief", RELIEF_STRINGS, 74, BOWED),
    ("sparks", "end", "G4 1.5 A4 .5 B4 2|D5 3 r 1|r 4|r 4", 70, RINGING),
    ("trombone", "end", "r 4|r 4|D4 1.5 B3 .5 G3 2|r 4", 54, SUNG),
]
EVEN = {
    "trombone": (SoftKeys(59, 60, 0.88),),
    "sparks": (SoftKeys(63, 66, 1.25), SoftKeys(74, 84, 1.25)),
    "piano": (SoftKeys(63, 66, 1.25),),
}

# The pulse of the piano, see Band.gears(): three eighths against the four beats
PULSE = ["2-1-0-2-1-0-2-1-", "0-2-1-0-2-1-0-1-"]
CRACKLE = ["2-1-0-201-0-2-1-", "0-2-1-021-2-1-0-"]
FULL = ["2-102-102-102-10", "2-102-102-120-12"]
FLOWING = ["0-2-1-3-2-4-3-1-", "0-1-3-2-4-2-3-1-"]
GEARS = {
    "theme": PULSE,
    "strings": CRACKLE,
    "canon": [*FULL * 3, FULL[0], "2---------------"],
    "embers": ["0---1---2---1---", "0---1-------2---"],
    "flaring up": [
        "0-----0-----0---",
        "0-----0-----0-0-",
        *["0-0-0-0-0-0-0-0-"] * 2,
        *PULSE,
        *FULL,
    ],
    "last": FULL[::-1],
    "relief": FLOWING,
}
SLOW = {"embers": 1.8, "relief": 1.4}  # beats that a note rings, elsewhere it is short
LOWEST_GEARS = {"strings": 50, "embers": 60, "relief": 55}
LOWEST_GEAR = 47

# How loud the tremolo holds the chords, and the swell in each half of the section
HELD = {
    "theme": 56,
    "catching": 60,
    "strings": 58,
    "canon": 66,
    "embers": 48,
    "flaring up": 66,
    "last": 70,
    "relief": 56,
    "end": 50,
}
SWELLS = {
    "theme": (60, 100),
    "catching": (64, 116),
    "strings": (70, 104),
    "canon": (84, 120),
    "embers": (70, 86),
    "flaring up": (50, 122),
    "last": (92, 122),
    "relief": (80, 96),
}
WHOLE = {"flaring up"}  # one long swell
LOWEST_CHORD = 52

# The contrabass: a rhythm and, for each stroke, the semitones above the root
RUNNING = [
    Hit(number / 2, 0.42, 92 if number % 3 == 0 else 74) for number in range(BEATS * 2)
]
STEADY = (RUNNING, [0, 0, 7, 0, 0, 7, 0, LEADING])
WALKING = ([Hit(at, 0.45, 86) for at in (0, 1.5, 3)], [0, 0, LEADING])
HOLDING = ([Hit(0, 3.8, 74)], [0])
SPARSE = ([Hit(0, 1.8, 76), Hit(2, 1.7, 68)], [0, 7])
CUT_OFF = ([Hit(0, 0.45, 96)], [0])
NO_BASS: tuple[list[Hit], list[int]] = ([], [])
BASSES = {
    "theme": [WALKING] * 4 + [STEADY] * 4,
    "catching": [NO_BASS, WALKING],
    "strings": [STEADY],
    "canon": [STEADY] * 7 + [CUT_OFF],
    "embers": [HOLDING],
    "flaring up": [NO_BASS, WALKING, WALKING, WALKING, *[STEADY] * 4],
    "last": [STEADY],
    "relief": [SPARSE],
}
LOWEST_BASS = 33
ACCENTED = (0, 1.5, 3)  # beats on which the low piano doubles the contrabass
DOUBLED = {"theme", "strings", "canon", "last"}

# The timpani on the root of the chord in eighths: loud, soft or nothing
MARCHING = {
    "theme": ["", "", "", "", "x..o..o.", "x..o..o.", "x..ox.o.", "x..o.oo."],
    "catching": ["x...x...", "x..o..x."],
    "strings": ["x..o..o.", "x..o..oo"],
    "canon": ["x.ox.ox.", "x.ox.oxo"] * 3 + ["x..xx.xx", "x......."],
    "flaring up": ["", "o..o....", "o..o..o.", "o..o..o.", "x..o..o."],
    "last": ["x.ox.ox.", "x.ox.oxo"] * 3 + ["x..ox.oo", "x......."],
}
LOUD, SOFT = 84, 60
DRUMS = [pitch(name) for name in ("E2", "G2", "A2", "B2", "C3", "D3")]
ROLLS = [
    Drum("opening", 2, 0, "B2", 34),
    Drum("opening", 2, 1.5, "B2", 28),
    Drum("opening", 3, 0, "B2", 58, 3.9),
    Drum("catching", 7, 2, "B2", 74, 1.9),
    Drum("flaring up", 5, 2, "A2", 60, 1.9),
    Drum("flaring up", 6, 0, "Bb2", 66, 3.9),
    Drum("flaring up", 7, 0, "B2", 92, 3.9),
    Drum("last", 7, 2, "D3", 74, 1.9),
    Drum("relief", 0, 0, "G2", 74),
    Drum("relief", 1, 0, "D3", 48),
]
OPENING = (("B3", 0), ("E4", 0), ("G4", 8), ("D4", 12))  # and the beat it enters
LAST_CHORD = {
    "tremolo": ("G2", "D3", "B3"),
    "sparks": ("G3", "D4", "G4", "B4"),
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=112)
    for part, keys in EVEN.items():
        score.strike_harder(part, keys)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    low_motif = Stroke(score.sections["flaring up"] * BEATS, 0.5, 0, 88)
    for number, name in enumerate(("E2", "F#2", "G2", "B2")):
        stroke = low_motif._replace(beat=low_motif.beat + number, pitch=pitch(name))
        score.note("bass", stroke, 0.004)
    accompany(score)
    drum(score)
    _hold_ends(score)
    _swell(score)
    return score


def accompany(score: Score) -> None:
    """The pulse of the piano, the tremolo of the strings and the contrabass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in GEARS:
            pattern = GEARS[section][number % len(GEARS[section])]
            bottom = LOWEST_GEARS.get(section, LOWEST_GEAR)
            band.gears("piano", bar, pattern, bottom, SLOW.get(section, 0.3))
        if section in HELD and bar != score.sections["flaring up"]:
            hold = [Hit(at, 3.95, HELD[section]) for *_, at, _ in score.chords(bar)]
            band.chords("tremolo", bar, hold, LOWEST_CHORD, 0)
        if section in BASSES:
            rhythm, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, rhythm, above, LOWEST_BASS)
        if section in DOUBLED:
            for low, _, start, length in score.chords(bar):
                for at in ACCENTED:
                    if start <= at < start + length:
                        note = lowest(low, LOWEST_BASS + 12)
                        stroke = Stroke(bar * BEATS + at, 0.4, note, 72)
                        score.note("low piano", stroke, 0.004)


def drum(score: Score) -> None:
    """The timpani: on the roots of the chords, and their rolls."""
    for section, patterns in MARCHING.items():
        for bar in range(score.sections[section], len(score.bars)):
            if score.section(bar) != section:
                break
            pattern = patterns[(bar - score.sections[section]) % len(patterns)]
            for eighth, sign in enumerate(pattern):
                if sign == ".":
                    continue
                at = eighth / 2
                low, tones = next(
                    (low, tones)
                    for low, tones, start, held in score.chords(bar)
                    if at < start + held
                )
                note = _tuned(low, tones)
                velocity = LOUD if sign == "x" else SOFT
                score.note(
                    "timpani", Stroke(bar * BEATS + at, 0.45, note, velocity), 0.004
                )
    for roll in ROLLS:
        beat(score, "timpani", roll)


def _tuned(low: int, tones: list[int]) -> int:
    """The drum for the bass of a chord, or else for another tone of it."""
    return next(note for tone in (low, *tones) for note in DRUMS if note % 12 == tone)


def _hold_ends(score: Score) -> None:
    """The held notes of the opening and the last chord."""
    opening = score.sections["theme"] * BEATS
    for name, start in OPENING:
        stroke = Stroke(start, opening - start - 0.1, pitch(name), 58)
        score.note("tremolo", stroke, 0.01)
    for part, names in LAST_CHORD.items():
        for name in names:
            stroke = Stroke((len(score.bars) - 1) * BEATS, 5, pitch(name), 56)
            score.note(part, stroke, 0.008)


def _swell(score: Score) -> None:
    swell(score, "tremolo", ((0, 30), (2, 70), (4, 104)))
    starts = [*score.sections.values(), len(score.bars)]
    for section, end in zip(score.sections, starts[1:], strict=True):
        if section not in SWELLS:
            continue
        first, (low, high) = score.sections[section], SWELLS[section]
        half = (end - first) / 2
        points = [(first, low), (first + half, (low + high) / 2 + 8), (end - 0.3, high)]
        if section not in WHOLE:
            points = [
                (first, low),
                (first + half - 0.3, high),
                (first + half, low),
                (end - 0.3, high),
            ]
        swell(score, "tremolo", points)
    swell(score, "tremolo", ((68, 90), (71, 80), (72, 70)))


def bowed(part: str, program: int, level: float, high: float) -> Track:
    """A section of the strings."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.3, low=120, high=high, pan=-0.12, width=0.7)


def keys(part: str, level: float, pan: float, high: float) -> Track:
    """The piano, a track for each thing it does."""
    sound = sampled(part, PIANO)
    return Track(sound, level, room=0.18, low=60, high=high, pan=pan, width=0.5)


MIX = Mix(
    tracks={
        "trombone": Track(
            sampled("trombone", TROMBONE),
            -18,
            room=0.28,
            low=90,
            high=1800,
            pan=0.06,
            width=0.5,
        ),
        "strings": bowed("strings", TREMOLO, -20, 2300),
        "tremolo": bowed("tremolo", TREMOLO, -25.5, 2200),
        "piano": keys("piano", -22.5, 0.25, 2600),
        "sparks": keys("sparks", -20.5, 0.2, 3500),
        "low piano": keys("low piano", -22.5, 0.1, 2200),
        "bass": Track(
            sampled("bass", CONTRABASS), -21.5, room=0.1, low=35, high=2000, width=0.2
        ),
        "timpani": Track(
            sampled("timpani", TIMPANI), -21.5, room=0.3, low=45, high=2500, width=0.4
        ),
    },
    gains=(
        (0, 4),
        (3.5, 3),
        (4, 0),
        (51, 0),
        (52, -0.8),
        (60, -0.5),
        (62, 0),
        (68, 0),
        (69, 1.5),
        (70, 2.5),
        (72, 2.5),
    ),
    room=1.8,
    ring=3,
)

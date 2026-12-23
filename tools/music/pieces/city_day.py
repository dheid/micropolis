"""The city by day "Green Wave": G major and B flat major, 112 BPM, 124 bars.

Electro swing. The rush hour runs smoothly, because every traffic light turns green in
time: riffs of an old band over a modern beat. A sampler repeats short pieces of the
piano behind a filter that opens in three steps. Bars from 1:

- 1-8 opening: a stride piano alone, then the sampler behind its filter and the kick
- 9-16 the theme on the muted trumpet, the trombone answers at the ends of the lines
- 17-24 trumpet and trombone share the line, a bar for each
- 25-32 the piano leads through other keys, long notes of the trombone
- 33-40 the sampler alone in front, its filter opens
- 41-56 solo of the piano
- 57-72 B flat major: a long melody of the trumpet in half time, from bar 65 with the
  trombone below and broken chords of the piano
- 73-80 no kick and hardly a bass: the theme low, behind the closed filter
- 81-88 the filter opens, the beat comes back piece by piece
- 89-96 the theme again, the bass in half notes at first
- 97-104 trumpet, piano and trombone pass the line on twice in a bar
- 105-116 the last theme with the trombone as second voice, and four bars more
- 117-124 end: one after the other leaves, the stride piano stays

The leitmotif G A B D, hidden: syncopated over A minor in bar 41 (disguise 3), in
B flat major as the top notes of the broken chords in bars 65-66 (5) and in the bass in
even half notes in bars 89-90 (1).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import sampled
from score import Instrument, Score, Touch, octaves
from studio import Mix, Track
from synth import Kick

TITLE = "Green Wave"
TEMPO = 112
SLOWEST = 84  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.14
PIANO, MUTED_TRUMPET, TROMBONE, ACOUSTIC_BASS = 0, 59, 57, 32  # programs
STANDARD_KIT, DRUM_MACHINE = 0, 25
KEYS = {"clap": 39, "hat": 42, "rim": 37}

FORM = [
    ("opening", "Gadd6|Em7|Gadd6|Dsus|Gadd6|F9|Am7|D9"),
    ("theme", "Gadd6|F9|Gadd6|E9|Am7|Cm69|Gadd6/D|D9"),
    ("shared", "Gadd6|F9|Em7|A9|Am7|Cm69|Gadd6/D D9|Gadd6 D9"),
    ("answer", "Bbmaj7|Cm7 F9|Dm7|Ebmaj7|Am7 D9|Gadd6|Am7|D9"),
    ("sampler", "Em7|Em7|A9|A9|Cmaj7|Cm69|Gadd6/D|D9"),
    ("solo", "Am7|D9|Gadd6|E9|Am7|Cm69|Gadd6/D|D9"),
    ("solo goes on", "Gadd6|G7|Cmaj7|C#m7b5|Gadd6/D|E9|Am7 D9|Gadd6 F9sus"),
    ("middle", "Bbmaj7|Gm7|Cm9|F9sus|Bbmaj7/D|Dbmaj7|Cm9|F9"),
    ("middle together", "Ebmaj7|Dm7|Cm7|Bbmaj7|Ebmaj9|Abmaj7|Am7b5|D7b9"),
    ("filter", "Gadd6|F9|Gadd6|E9|Am7|Cm69|Gadd6/D|D9"),
    ("opens", "Em7|Em7|A9|A9|Am7|Am7|D9sus|D9"),
    ("theme again", "G D9/A|Gadd6/B D9sus|Em7|E9|Am7|Cm69|Gadd6/D|D9"),
    (
        "passed on",
        "Gadd6 E9|Am7 D9|Bm7 E9|A9 D9|G G7|Cmaj7 Cm69|Gadd6/D E9|A9 D9sus",
    ),
    (
        "last",
        (
            "Gadd6|F9|Gadd6|E9|Am7|Cm69|Gadd6/D|D9 B7b9|"
            "Em7 A9|Am7 D9|Cmaj7 Cm69|Am7 D9sus"
        ),
    ),
    ("end", "Gadd6|F9|Cmaj7|D9sus|Gadd6|Em7|Gadd6|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 4|r 2 B4 .5 D5 .5 E5 .5 G5 .5
r .5 G5 .5 E5 .5 D5 .5 B4 1 D5 1|E5 .5 D5 .5 B4 .5 A4 .5 D5 1 r 1"""
THEME = """\
D5 .5 B4 .5 r .5 D5 .5 E5 .5 D5 .5 B4 .5 r .5|C5 .5 A4 .5 r .5 C5 .5 Eb5 1 r 1
D5 .5 B4 .5 r .5 D5 .5 G5 .5 E5 .5 D5 .5 B4 .5|G#4 .5 B4 .5 D5 .5 B4 .5 E5 1 r 1
r .5 C5 .5 E5 .5 G5 .5 E5 1 C5 1|Eb5 .5 D5 .5 C5 .5 A4 .5 G4 1 r 1
r .5 B4 .5 D5 .5 E5 .5 G5 1 E5 .5 D5 .5|E5 .5 C5 .5 A4 .5 F#4 .5 D5 1 r 1"""
SHARED = """\
D5 .5 B4 .5 r .5 D5 .5 G5 1 r 1|r 4
E5 .5 D5 .5 r .5 B4 .5 G5 1 r 1|r 4
r .5 C5 .5 E5 .5 G5 .5 A5 1 G5 .5 E5 .5|Eb5 1 r 1 G5 .5 Eb5 .5 C5 1
D5 1 B4 .5 D5 .5 r .5 C5 .5 A4 .5 F#4 .5|G4 1.5 r 2.5"""
SHARED_TROMBONE = """\
r 3 B3 .5 D4 .5|C4 .5 r .5 A3 .5 C4 .5 Eb4 1 r 1
r 3 B3 .5 G3 .5|C#4 .5 r .5 A3 .5 C#4 .5 E4 1 r 1
r 4|r 1 G3 .5 A3 .5 r 2
r 4|r 2 F#3 .5 A3 .5 C4 1"""
ANSWER = """\
D5 .5 F5 .5 A5 .5 F5 .5 r .5 D5 .5 F5 1|Eb5 .5 G5 .5 Eb5 .5 C5 .5 A5 1 r 1
r .5 F5 .5 A5 .5 C6 .5 A5 .5 F5 .5 D5 1|G5 .5 Bb5 .5 G5 .5 D5 .5 Eb5 1 r 1
C5 .5 E5 .5 G5 .5 E5 .5 F#5 .5 A5 .5 C6 .5 A5 .5|B5 .5 G5 .5 D5 .5 E5 .5 G5 1 r 1
r .5 G5 .5 E5 .5 C5 .5 D5 .5 E5 .5 A5 1|F#5 1 D5 .5 C5 .5 A4 1 r 1"""
SOLO = """\
r .5 G4 .5 r .5 A4 .5 r .5 B4 .5 D5 1|r .5 E5 .5 F#5 .5 A5 .5 F#5 1 r 1
r 1 D5 .5 E5 .5 G5 .5 B5 .5 A5 .5 G5 .5|G#5 .5 E5 .5 D5 .5 B4 .5 r 2
C5 .5 B4 .5 A4 .5 C5 .5 E5 1 G5 .5 E5 .5|Eb5 1.5 D5 .5 r 2
r .5 B4 .5 D5 .5 F#5 .5 E5 .5 D5 .5 r 1|r 1.5 A4 .5 C5 .5 E5 .5 F#5 .5 A5 .5"""
SOLO_GOES_ON = """\
B5 1 G5 .5 E5 .5 D5 .5 r 1.5|r .5 F5 .5 r .5 D5 .5 B4 .5 D5 .5 F5 1
E5 1 r 1 G5 .5 B5 .5 A5 .5 G5 .5|E5 .5 C#5 .5 B4 .5 G4 .5 r 2
r 1 B4 .5 C#5 .5 D5 .5 G5 .5 E5 1|D5 .5 B4 .5 G#4 1 r 1 B4 .5 D5 .5
C5 .5 E5 .5 G5 .5 A5 .5 C6 .5 A5 .5 F#5 .5 E5 .5|D5 1 r 1 C5 .5 r 1.5"""
MIDDLE = """\
D5 2 C5 1 F4 1|Bb4 2.5 r 1.5
r 1 G4 1 Bb4 1 D5 1|C5 2 Bb4 .5 G4 .5 r 1
F5 2 D5 1 A4 1|C5 2.5 r 1.5
r 1 Eb5 1 G5 1 F5 1|D5 1.5 C5 .5 A4 1 r 1"""
MIDDLE_TROMBONE = """\
r 4|r 3 F3 .5 G3 .5|G3 3 r 1|r 3 F3 .5 A3 .5
F3 3 r 1|r 3 Ab3 .5 F3 .5|G3 3 r 1|A3 2 r 2"""
TOGETHER = """\
G5 2 F5 1 D5 1|C5 2 A4 1 r 1
Eb5 2 D5 1 Bb4 1|D5 2 r 2
r 1 F5 1 G5 1 D5 1|Eb5 1.5 C5 .5 G4 1 r 1
C5 1 Eb5 1 G5 1 Eb5 1|D5 2 r 2"""
TOGETHER_TROMBONE = """\
Bb3 2 Bb3 2|A3 2 F3 1 r 1
G3 2 G3 2|F3 2 r 2
r 1 D4 1 Eb4 1 Bb3 1|C4 2 Eb3 1 r 1
Eb4 2 C4 2|C4 2 r 2"""
BROKEN = """\
Eb4 .5 G4 .5 Bb4 1 Eb4 .5 G4 .5 C5 1|D4 .5 A4 .5 D5 1 F4 .5 A4 .5 F5 1
C4 .5 G4 .5 Bb4 1 Eb4 .5 G4 .5 C5 1|D4 .5 F4 .5 A4 1 F4 .5 Bb4 .5 A4 1
Eb4 .5 G4 .5 Bb4 1 F4 .5 G4 .5 Bb4 1|C4 .5 Eb4 .5 Ab4 1 Eb4 .5 G4 .5 C5 1
C4 .5 Eb4 .5 G4 1 Eb4 .5 A4 .5 C5 1|C4 .5 F#4 .5 A4 1 F#4 .5 A4 .5 C5 1"""
AGAIN = """\
D5 .5 B4 .5 r .5 D5 .5 E5 .5 D5 .5 B4 .5 r .5|D5 .5 B4 .5 r .5 G5 .5 E5 1 r 1
D5 .5 B4 .5 r .5 D5 .5 G5 .5 E5 .5 D5 .5 B4 .5|G#4 .5 B4 .5 D5 .5 B4 .5 E5 1 r 1
r .5 C5 .5 E5 .5 A5 .5 G5 1 E5 .5 C5 .5|Eb5 .5 G5 .5 Eb5 .5 C5 .5 A4 1 r 1
r .5 B4 .5 D5 .5 E5 .5 G5 1 D5 .5 B4 .5|A4 .5 C5 .5 E5 .5 F#5 .5 D5 1 r 1"""
PASSED_ON = """\
G5 .5 D5 .5 B4 .5 r 2.5|C5 .5 E5 .5 G5 .5 r 2.5
F#5 .5 D5 .5 B4 .5 r 2.5|E5 .5 C#5 .5 A4 .5 r 2.5
r 4|E5 .5 G5 .5 E5 .5 r .5 Eb5 .5 G5 .5 Eb5 1
r 4|C#5 .5 E5 .5 G5 1 E5 .5 D5 .5 r 1"""
PASSED_ON_PIANO = """\
r 2 G#4 .5 B4 .5 D5 .5 r .5|r 4
r 2 D5 .5 E5 .5 G#5 .5 r .5|r 4
B4 .5 D5 .5 G5 .5 r .5 F5 .5 D5 .5 B4 1|r 4
D5 .5 G5 .5 B5 .5 r .5 G#5 .5 E5 .5 D5 1|r 4"""
PASSED_ON_TROMBONE = """\
r 4|r 2 F#3 .5 A3 .5 C4 .5 r .5
r 4|r 2 A3 .5 C4 .5 D4 .5 r .5"""
BELOW_TRUMPET = """\
r 4|C4 1.5 r .5 C4 1.5 r .5
r 4|A3 .5 C#4 .5 E4 1 C4 .5 A3 .5 r 1"""
LAST = """\
D5 .5 B4 .5 r .5 D5 .5 E5 .5 D5 .5 B4 .5 r .5|C5 .5 A4 .5 r .5 C5 .5 Eb5 1 r 1
D5 .5 B4 .5 r .5 D5 .5 B5 .5 G5 .5 E5 .5 D5 .5|G#4 .5 B4 .5 D5 .5 B4 .5 E5 1 r 1
r .5 C5 .5 E5 .5 G5 .5 E5 1 C5 1|Eb5 .5 D5 .5 C5 .5 A4 .5 G4 1 r 1
r .5 B4 .5 D5 .5 E5 .5 G5 1 E5 .5 D5 .5|E5 .5 C5 .5 A4 .5 F#4 .5 D#5 1 r 1
r .5 E5 .5 G5 .5 B5 .5 A5 1 G5 .5 E5 .5|C5 .5 E5 .5 G5 .5 E5 .5 F#5 1 r 1
r .5 E5 .5 G5 .5 E5 .5 Eb5 1 D5 .5 C5 .5|B4 .5 C5 .5 E5 .5 G5 .5 D5 1 r 1"""
SECOND_VOICE = """\
B3 .5 G3 .5 r .5 B3 .5 B3 .5 B3 .5 G3 .5 r .5|A3 .5 F3 .5 r .5 A3 .5 C4 1 r 1
B3 .5 G3 .5 r .5 B3 .5 G4 .5 D4 .5 B3 .5 B3 .5|E3 .5 G#3 .5 B3 .5 G#3 .5 B3 1 r 1
r .5 A3 .5 C4 .5 E4 .5 C4 1 A3 1|C4 .5 A3 .5 A3 .5 G3 .5 Eb3 1 r 1
r .5 G3 .5 B3 .5 B3 .5 D4 1 B3 .5 B3 .5|C4 .5 A3 .5 F#3 .5 D3 .5 B3 1 r 1
r .5 B3 .5 E4 .5 G4 .5 C#4 1 E4 .5 C#4 .5|A3 .5 C4 .5 E4 .5 C4 .5 A3 1 r 1
r .5 C4 .5 E4 .5 C4 .5 C4 1 A3 .5 G3 .5|G3 .5 A3 .5 C4 .5 E4 .5 A3 1 r 1"""
END = """\
D5 .5 B4 .5 r .5 D5 .5 r 2|r 4
r .5 E5 .5 G5 .5 E5 .5 B4 1 r 1|r 2 A4 .5 C5 .5 D5 1
r 2 B4 .5 D5 .5 E5 .5 G5 .5|r .5 G5 .5 E5 .5 D5 .5 B4 1 r 1
E5 .5 D5 .5 B4 .5 G4 .5 D5 1 r 1|B4 4"""

# What the sampler repeats
SAMPLES_OPENING = """\
B4 .25 B4 .25 r .25 D5 .25 r .5 E5 .25 r .25 D5 .25 r .25 B4 .5 r 1
r .5 A4 .25 A4 .25 C5 .5 r .5 Eb5 .25 Eb5 .25 C5 .25 A4 .25 r 1
C5 .25 C5 .25 r .25 E5 .25 r .5 G5 .25 r .25 E5 .25 r .25 C5 .5 r 1
r .5 F#4 .25 F#4 .25 A4 .5 r .5 C5 .25 C5 .25 C5 .25 C5 .25 r 1"""
SAMPLES_E = """\
B4 .25 B4 .25 r .25 D5 .25 r .5 E5 .25 r .25 D5 .25 r .25 B4 .5 r 1
r .5 G4 .25 G4 .25 B4 .5 r .5 E5 .25 E5 .25 D5 .25 B4 .25 r 1"""
SAMPLES_A = """\
C#5 .25 C#5 .25 r .25 E5 .25 r .5 G5 .25 r .25 E5 .25 r .25 C#5 .5 r 1
r .5 A4 .25 A4 .25 C#5 .5 r .5 E5 .25 E5 .25 C#5 .25 A4 .25 r 1"""
SAMPLES_OPEN = """\
B4 .25 B4 .25 r .25 C5 .25 r .5 E5 .25 r .25 G5 .25 r .25 E5 .5 r 1
r .5 A4 .25 A4 .25 C5 .5 r .5 Eb5 .25 Eb5 .25 D5 .25 C5 .25 r 1
B4 .25 B4 .25 r .25 D5 .25 r .5 E5 .25 r .25 G5 .25 r .25 E5 .5 r 1
D5 .25 D5 .25 D5 .25 D5 .25 r 1 F#5 .25 F#5 .25 F#5 .25 F#5 .25 r 1"""
SAMPLES_HIGHER = """\
A4 .25 A4 .25 r .25 C5 .25 r .5 E5 .25 r .25 G5 .25 r .25 E5 .5 r 1
r .5 C5 .25 C5 .25 E5 .5 r .5 G5 .25 G5 .25 E5 .25 C5 .25 r 1
D5 .25 D5 .25 r .25 E5 .25 r .5 G5 .25 r .25 A5 .25 r .25 G5 .5 r 1
F#4 .25 F#4 .25 F#4 .25 F#4 .25 r 1 A4 .25 A4 .25 A4 .25 A4 .25 r 1"""
LEADS = {
    "opening": f"{OPENING}\n{SAMPLES_OPENING}",
    "theme": THEME,
    "shared": SHARED,
    "answer": ANSWER,
    "solo": SOLO,
    "solo goes on": SOLO_GOES_ON,
    "middle": MIDDLE,
    "middle together": TOGETHER,
    "filter": octaves(THEME, -1),
    "theme again": AGAIN,
    "passed on": PASSED_ON,
    "last": LAST,
    "end": END,
}

MUTED = Touch(0.7, 3, 0, 0.005)
SUNG = Touch(0.96, 3, 0.02, 0.008)
SLIDE = Touch(0.75, 3, -0.05, 0.005)
LONG = Touch(0.95, 2, -0.08, 0.006)
SWUNG = Touch(0.8, 4, 0, 0.005)
CUT = Touch(0.6, 0, 0, 0)  # by a machine
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("piano", "opening", 0, OPENING, 76, Touch(0.75, 4)),
    ("closed", "opening", 4, "|".join(SAMPLES_OPENING.split("\n")[:2]), 80, CUT),
    ("half open", "opening", 6, "|".join(SAMPLES_OPENING.split("\n")[2:]), 80, CUT),
    ("trumpet", "theme", 0, THEME, 55, MUTED),
    (
        "trombone",
        "theme",
        0,
        (
            "r 4|r 2.5 C4 .5 A3 .5 F3 .5|r 4|r 2.5 G#3 .5 B3 .5 D4 .5|"
            "r 4|r 2.5 G3 .5 A3 .5 C4 .5|r 4|r 2 F#3 .5 A3 .5 C4 1"
        ),
        72,
        SLIDE,
    ),
    ("trumpet", "shared", 0, SHARED, 56, MUTED),
    ("trombone", "shared", 0, SHARED_TROMBONE, 76, SLIDE),
    ("piano", "shared", 0, "r 4|r 3 A5 .5 F5 .5|r 4|r 3 G5 .5 C#5 .5", 66, SWUNG),
    ("piano", "answer", 0, ANSWER, 82, SWUNG),
    (
        "trombone",
        "answer",
        0,
        (
            "F4 3 r 1|G4 2 A4 1 r 1|F4 3 r 1|G4 3 r 1|"
            "E4 2 F#4 1 r 1|D4 3 r 1|E4 3 r 1|C4 2 A3 1 r 1"
        ),
        46,
        LONG,
    ),
    ("closed", "sampler", 0, SAMPLES_E, 82, CUT),
    ("half open", "sampler", 2, SAMPLES_A, 82, CUT),
    ("chop", "sampler", 4, SAMPLES_OPEN, 82, CUT),
    (
        "trombone",
        "sampler",
        0,
        (
            "r 3 E3 .5 G3 .5|r 4|r 3 E3 .5 G3 .5|A3 1 r 3|"
            "r 3 G3 .5 B3 .5|A3 1 r 3|r 3 G3 .5 B3 .5|r 1 A3 1 r 1 C4 1"
        ),
        68,
        SLIDE,
    ),
    ("piano", "solo", 0, SOLO, 82, SWUNG),
    ("piano", "solo goes on", 0, SOLO_GOES_ON, 84, SWUNG),
    (
        "trombone",
        "solo goes on",
        0,
        "r 4|r 4|G3 3 r 1|G3 3 r 1|B3 3 r 1|G#3 3 r 1|C4 2 A3 1 r 1|r 4",
        60,
        LONG,
    ),
    ("trumpet", "middle", 0, MIDDLE, 57, SUNG),
    ("trombone", "middle", 0, MIDDLE_TROMBONE, 62, LONG),
    ("trumpet", "middle together", 0, TOGETHER, 57, SUNG),
    ("trombone", "middle together", 0, TOGETHER_TROMBONE, 62, LONG),
    ("broken", "middle together", 0, BROKEN, 66, Touch(1.3, 2, 0, 0.008)),
    ("closed", "filter", 0, octaves("|".join(THEME.split("\n")[:2]), -1), 86, SWUNG),
    ("half open", "filter", 4, octaves("|".join(THEME.split("\n")[2:]), -1), 86, SWUNG),
    (
        "piano",
        "filter",
        0,
        (
            "r 4|r 3 A5 .5 F5 .5|r 4|r 3 B5 .5 G#5 .5|"
            "r 4|r 3 G5 .5 D5 .5|r 4|r 3 E5 .5 F#5 .5"
        ),
        60,
        SWUNG,
    ),
    ("closed", "opens", 0, SAMPLES_E, 82, CUT),
    ("half open", "opens", 2, SAMPLES_A, 82, CUT),
    ("chop", "opens", 4, SAMPLES_HIGHER, 82, CUT),
    (
        "trumpet",
        "opens",
        0,
        (
            "r 4|r 3 D5 .5 E5 .5|r 4|r 3 E5 .5 G5 .5|"
            "r 4|r 3 G5 .5 A5 .5|r 4|r 3 C5 .5 A4 .5"
        ),
        52,
        MUTED,
    ),
    (
        "trombone",
        "opens",
        4,
        "r 3 A3 .5 C4 .5|E4 2 r 2|r 3 C4 .5 D4 .5|r 1 A3 1 r 1 C4 1",
        68,
        SLIDE,
    ),
    ("trumpet", "theme again", 0, AGAIN, 56, MUTED),
    ("bass", "theme again", 0, "G2 2 A2 2|B2 2 D3 2", 88, LONG),
    (
        "piano",
        "theme again",
        0,
        (
            "r 4|r 3 G5 .5 A5 .5|r 4|r 3 B5 .5 G#5 .5|"
            "r 4|r 3 G5 .5 A5 .5|r 4|r 3 A5 .5 F#5 .5"
        ),
        66,
        SWUNG,
    ),
    ("trumpet", "passed on", 0, PASSED_ON, 57, MUTED),
    ("piano", "passed on", 0, PASSED_ON_PIANO, 82, SWUNG),
    ("trombone", "passed on", 0, PASSED_ON_TROMBONE, 92, SLIDE),
    ("trombone", "passed on", 4, BELOW_TRUMPET, 60, SLIDE),
    ("trumpet", "last", 0, LAST, 59, MUTED),
    ("trombone", "last", 0, SECOND_VOICE, 64, SLIDE),
    (
        "piano",
        "last",
        0,
        (
            "r 4|r 3 A5 .5 F5 .5|r 4|r 3 B5 .5 G#5 .5|"
            "r 4|r 3 G5 .5 A5 .5|r 4|r 3 A5 .5 F#5 .5|"
            "r 4|r 3 A5 .5 C6 .5|r 4|r 3 A5 .5 D5 .5"
        ),
        68,
        SWUNG,
    ),
    ("piano", "end", 0, END, 74, SWUNG),
    ("trumpet", "end", 1, "C5 .5 A4 .5 r .5 C5 .5 Eb5 1 r 1", 50, MUTED),
    ("trombone", "end", 2, "r 2.5 G3 .5 B3 1|A3 2 r 2", 60, LONG),
    (
        "stride",
        "opening",
        0,
        "G2 .5 r 1.5 D3 .5 r 1.5|E3 .5 r 1.5 B2 .5 r 1.5",
        78,
        CUT,
    ),
    (
        "stride",
        "opening",
        2,
        "G2 .5 r 1.5 D3 .5 r 1.5|D3 .5 r 1.5 A2 .5 r 1.5",
        78,
        CUT,
    ),
    ("stride", "end", 4, "G2 .5 r 1.5 D3 .5 r 1.5|E3 .5 r 1.5 B2 .5 r 1.5", 70, CUT),
    ("stride", "end", 6, "G2 .5 r 1.5 D3 .5 r 1.5|G2 4", 66, Touch(0.9)),
    ("stride", "end", 7, "D4 4", 60, Touch(0.9)),
    ("stride", "end", 7, "G3 4", 60, Touch(0.9)),
]

# The chords, by section, for bars that come in turn: the left hand of the piano
Rhythm = list[Hit]
OFF_BEATS: Rhythm = [Hit(1, 0.3, 74), Hit(3, 0.3, 76)]
STRIDE: list[Rhythm] = [OFF_BEATS, [*OFF_BEATS, Hit(3.5, 0.2, 60)]]
PUSHED: list[Rhythm] = [
    [Hit(1, 0.3, 72), Hit(2.5, 0.3, 66)],
    [Hit(0.5, 0.2, 60), Hit(1, 0.3, 72), Hit(3, 0.3, 76)],
]
LEFT: dict[str, list[Rhythm]] = {
    "opening": [OFF_BEATS] * 4 + [[]] * 4,
    "theme": STRIDE,
    "shared": STRIDE[::-1],
    "answer": PUSHED,
    "solo": [[Hit(1, 0.3, 66)], [Hit(1, 0.3, 66), Hit(3, 0.3, 70)]],
    "solo goes on": PUSHED,
    "middle": [[Hit(0, 1.8, 56), Hit(2.5, 1.2, 60)], [Hit(0, 2.8, 58)]],
    "theme again": STRIDE,
    "passed on": [OFF_BEATS],
    "last": STRIDE,
    "end": [OFF_BEATS] * 7 + [[]],
}
# and the same chords cut to pieces by the sampler, behind its half open filter
GATED: list[Rhythm] = [
    [Hit(at, 0.18, 74) for at in (0.75, 1.5, 2.75, 3.5)],
    [Hit(at, 0.18, 74) for at in (0.5, 0.75, 1.75, 2.5, 3.75)],
]
GATES: dict[str, list[Rhythm]] = {
    "shared": GATED,
    "solo": [[], GATED[0]],
    "middle": [[Hit(at / 4, 0.12, 52 + 3 * (at % 4)) for at in range(8, 16)], []],
    "opens": [[]] * 4 + GATED * 2,
    "passed on": GATED,
    "last": GATED,
}
LOWEST_CHORD, LOWEST_GATED = 55, 58

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
STEPS = [
    Hit(0, 0.7, 92),
    Hit(1, 0.5, 70),
    Hit(2, 0.7, 88),
    Hit(3, 0.5, 74),
    Hit(3.5, 0.3, 66),
]
SWINGING: list[Figure] = [
    (STEPS, [0, 4, 7, 4, 0]),
    (STEPS, [0, 0, 7, 7, LEADING]),
]
WALK: list[Figure] = [
    (STEPS[:4], [0, 4, 7, 12]),
    (STEPS, [0, 7, 4, 7, LEADING]),
]
PUMPING: list[Figure] = [
    ([Hit(beat + 0.5, 0.35, 88 - 6 * (beat % 2)) for beat in range(4)], [0, 0, 12, 0]),
    (
        [Hit(beat + 0.5, 0.35, 88 - 6 * (beat % 2)) for beat in range(4)],
        [0, 7, 12, LEADING],
    ),
]
HALF_TIME: list[Figure] = [
    ([Hit(0, 2.3, 86), Hit(2.5, 1.2, 76)], [0, 7]),
    ([Hit(0, 2.3, 86), Hit(3, 0.8, 74)], [0, LEADING]),
]
TWO_CHORDS: Figure = (STEPS, [0, 7, 0, 7, LEADING])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 6 + PUMPING,
    "theme": SWINGING,
    "shared": [*SWINGING] * 3 + [TWO_CHORDS, TWO_CHORDS],
    "answer": [SWINGING[0], TWO_CHORDS, *SWINGING, TWO_CHORDS, *SWINGING, SWINGING[1]],
    "sampler": PUMPING,
    "solo": WALK,
    "solo goes on": [*WALK] * 3 + [TWO_CHORDS, TWO_CHORDS],
    "middle": HALF_TIME,
    "middle together": HALF_TIME,
    "filter": [NONE] * 4 + [([Hit(0, 0.7, 80)], [0])] * 4,
    "opens": [NONE] * 2 + [PUMPING[0], PUMPING[1]] * 3,
    "theme again": [NONE, NONE, *SWINGING, *SWINGING, *SWINGING],
    "passed on": [TWO_CHORDS],
    "last": [*SWINGING] * 3 + [SWINGING[0]] + [TWO_CHORDS] * 5,
    "end": [*SWINGING, SWINGING[0], ([Hit(0, 1.8, 80)], [0])] + [NONE] * 4,
}
LOWEST_BASS = 31

# Drums in sixteenths, see score.steps()
BEAT = {
    "kick": ["x...x...x...x...", "x...x...x...x.o."],
    "clap": ["....x.......x..."],
    "hat": ["..x...x...x...x.", "..x...x.g.x...xo"],
    "rim": ["......o...o.....", "..o...o......o.."],
}
BROKEN_BEAT = {
    "kick": ["x.....x...x.....", "x..o..x...x..o.."],
    "clap": ["....x.......x..."],
    "hat": ["g.x.g.x.g.x.g.x.", "g.x.g.x.g.x.gxx."],
    "rim": ["...o......o.....", "...o......o..o.."],
}
SLOW_BEAT = {
    "kick": ["x.........o.....", "x......o........"],
    "clap": ["........x......."],
    "hat": ["..o...o...o...o.", "..o...o...o.g.o."],
}
DRUMS: Patterns = {
    "theme": BEAT,
    "shared": BEAT | {"hat": ["g.x.g.x.g.x.g.x.", "g.x.g.x.g.x.g.xo"]},
    "answer": BEAT | {"kick": ["x...x...x...x..."], "rim": [""]},
    "sampler": BROKEN_BEAT,
    "solo": BEAT | {"clap": [""], "rim": ["....o.......o...", "....o.......o..o"]},
    "solo goes on": BEAT,
    "middle": SLOW_BEAT,
    "middle together": SLOW_BEAT | {"rim": ["......g...o.....", "......g......o.."]},
    "filter": {"hat": ["..o...o...o...o."], "rim": ["", "............o..."]},
    "theme again": BEAT,
    "passed on": BROKEN_BEAT,
    "last": BEAT | {"hat": ["g.x.g.x.g.x.g.x.", "g.x.g.x.g.x.g.xo"]},
}
FILLS: Fills = {
    ("opening", 4): {"kick": "o...o...o...o..."},
    ("opening", 5): {"kick": "o...o...o...o..."},
    ("opening", 6): {"kick": "x...x...x...x...", "hat": "..o...o...o...o."},
    ("opening", 7): {"kick": "x...x...x.......", "hat": "..x...x...x....."},
    ("theme", 7): {"kick": "x...x...x.......", "clap": "....x.......x.x."},
    ("shared", 7): {"kick": "x...x...x.......", "clap": "....x.......x..."},
    ("answer", 7): {"kick": "x...x...x..x..x."},
    ("sampler", 7): {"kick": "x.......x.......", "hat": "", "rim": "......o.......o."},
    ("solo goes on", 7): {"kick": "x...x...x.......", "hat": "..x...x...x....."},
    ("middle together", 7): {"kick": "x...............", "clap": ""},
    ("opens", 0): {"hat": "..o...o...o...o."},
    ("opens", 1): {"hat": "..o...o...o...oo"},
    ("opens", 2): {"kick": "o...o...o...o...", "hat": "..x...x...x...x."},
    ("opens", 3): {"kick": "o...o...o...o...", "hat": "..x...x...x...xo"},
    ("opens", 4): {name: bars[0] for name, bars in BEAT.items()},
    ("opens", 5): {name: bars[-1] for name, bars in BEAT.items()},
    ("opens", 6): {name: bars[0] for name, bars in BEAT.items()},
    ("opens", 7): {"kick": "x.......x.......", "clap": "............x.x."},
    ("passed on", 7): {"kick": "x...x...x.......", "clap": "....x.......x.x."},
    ("last", 11): {"kick": "x...x...x.......", "clap": "....x..........."},
    ("end", 0): {"kick": "x...x...x...x...", "hat": "..x...x...x...x."},
    ("end", 1): {"kick": "x...x...x...x...", "hat": "..o...o...o...o."},
    ("end", 2): {"kick": "o...o...o...o...", "rim": "......o...o....."},
    ("end", 3): {"kick": "o.......o......."},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1936)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    accompany(score)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The left hand of the piano, the cut chords and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in LEFT:
            rhythm = LEFT[section][number % len(LEFT[section])]
            band.chords("stride", bar, rhythm, LOWEST_CHORD)
        if section in GATES:
            rhythm = GATES[section][number % len(GATES[section])]
            band.chords("gate", bar, rhythm, LOWEST_GATED, roll=0)
        line, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, line, above, LOWEST_BASS)


def piano(part: str, level: float, pan: float, high: float) -> Track:
    """A voice of the piano; the lower its highest tone, the more closed the filter."""
    sound = sampled(part, PIANO)
    return Track(sound, level, room=0.12, duck=0.2, low=110, high=high, pan=pan)


def machine(part: str, kit: int, level: float, pan: float) -> Track:
    """A drum of a kit of the soundfont."""
    sound = Instrument(part, kit, 110, 64, drums=True)
    return Track(sound, level, room=0.2, low=250, high=6500, pan=pan)


MIX = Mix(
    tracks={
        "trumpet": Track(
            sampled("trumpet", MUTED_TRUMPET),
            -19.5,
            room=0.2,
            low=250,
            high=7000,
            pan=0.08,
        ),
        "trombone": Track(
            sampled("trombone", TROMBONE), -24, room=0.25, low=110, pan=0.25
        ),
        "piano": Track(
            sampled("piano", PIANO), -18.5, room=0.15, low=150, high=7500, pan=-0.05
        ),
        "stride": piano("stride", -24.5, -0.2, 7500),
        "broken": piano("broken", -26, -0.2, 6000),
        "closed": piano("closed", -21.5, 0.1, 700),
        "half open": piano("half open", -21.5, 0.1, 1800),
        "chop": piano("chop", -21.5, 0.1, 5000),
        "gate": piano("gate", -27, 0.3, 2200),
        "bass": Track(sampled("bass", ACOUSTIC_BASS), -21.5, duck=0.25, low=38),
        "kick": Track(Kick(0.6, 0.14), -21),
        "clap": machine("clap", DRUM_MACHINE, -28, 0),
        "hat": Track(
            Instrument("hat", DRUM_MACHINE, 110, 64, drums=True),
            -38,
            low=3000,
            high=9500,
            pan=0.2,
        ),
        "rim": machine("rim", STANDARD_KIT, -36, -0.25),
    },
    gains=((0, -2.5), (4, -1), (8, 0), (120, 0), (121, -3), (124, -5)),
    room=1.0,
)

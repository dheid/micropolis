"""The metropolis at dawn "East Elevation": D major and G major, 92 BPM, 104 bars.

Bell ambient without a beat. An east elevation is the drawing of the side of a house
that the morning sun meets first. The light touches the top of the towers and comes
down floor by floor: every line falls, and each one falls a little further than the
one before, until the last ones reach the street. Bars from 1:

- 1-8 opening: the bell falls by two notes, then three, then four, then six
- 9-16 the theme: it begins three times alike, and its last note sinks from C sharp
  over B and B flat to A; quick runs of the pluck slide down in its rests
- 17-24 the theme over other chords, the pluck begins to turn
- 25-32 the windows: the pluck alone, small groups that start one floor lower each time
- 33-40 the theme low on the pluck, the bell answers each line from above
- 41-48 the pluck goes on with a longer line, the only one that climbs
- 49-56 G major: a wide melody of the bell over a gear of three against four,
  its second half in E flat
- 57-64 it goes on over a second gear and wandering chords
- 65-76 the sun is behind a tower: pad and single strokes, the key moves up by thirds;
  at the end one run goes up instead of down
- 77-84 the last theme with a second voice of the pluck
- 85-92 the highest point, and from there more than two octaves down
- 93-104 end: the theme has arrived in the street, an octave lower; then the first
  notes again, while one window far above still catches the sun

The leitmotif, in D major D E F# A, hidden: the top notes of the broken chords in bars
25-26 (disguise 5), and divided between a low pluck and the bell in bars 65-66 (8).
"""

from arrange import Band, Hit
from palette import BELL, PAD, PLUCK, echo
from score import BEATS, Score, Stroke, Touch
from studio import Mix, Track

TITLE = "East Elevation"
TEMPO = 92
SLOWEST = 69  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls

FORM = [
    ("opening", "Dsus|Dsus|Gadd6|Em7|Gmaj9|Bm7|Em9|A9sus"),
    ("theme", "Dmaj9|Bm9|Gmaj9|Em9|Bbmaj9|Gm69|Em9|A9sus"),
    ("theme higher", "Dmaj9|Bm9|Gmaj9|E9|Cmaj9|Em7|Gm6|A7"),
    ("windows", "Gadd6 Em7|Bm7 Dmaj9|Cmaj9|Cmaj9|Bbmaj9|Bbmaj9|A9sus|A7"),
    ("below", "Bm9|F#m7|Gmaj9|Dadd6/F#|Bbmaj9|Fmaj9/A|Gm69|A9sus"),
    ("below climbs", "Gmaj9|F#7|Bm9|E9|Gmaj9|Gm6|Dmaj9/A|A7"),
    ("middle", "Gmaj9|Em9|Cmaj9|Am9|Ebmaj9|Cm9|Abmaj9|D7b9"),
    ("middle wanders", "Gmaj9|Bm9|Cmaj9|Cm69|Gmaj9/B|E9|Am9|Gm6"),
    (
        "shade",
        "Dmaj9|Dmaj9|Fmaj9|Fmaj9|Abmaj9|Abmaj9|Cmaj9|Bbmaj9|Gm69|Em9|A9sus|A7",
    ),
    ("last", "Dmaj9|Bm7|Gadd6|Em7|Bbmaj9|Gm69|Em9|A9sus"),
    ("all the way down", "Gmaj9|F#7|Bm9|E9|Cmaj9|Cm69|Dmaj9/A|A7"),
    ("end", "Dmaj9|Bm9|Gmaj9|Em9|Bbmaj9|Gm69|Em7|A9sus|Dsus|Gadd6|Em7|Dsus"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
B5 2 A5 2|r 4
B5 1 A5 1 E5 2|r 4
B5 1 A5 1 F#5 1 D5 1|r 4
B5 .75 A5 .75 F#5 .5 D5 1 B4 1|A4 2.5 r 1.5"""
THEME = """\
A5 1 F#5 .75 E5 .75 C#5 1.5|r 4
A5 1 F#5 .75 D5 .75 B4 1.5|r 2.5 D5 .5 E5 .5 G5 .5
A5 1 F5 .75 D5 .75 C5 1.5|Bb4 2 r 2
G5 1 F#5 .75 D5 .75 B4 1.5|A4 2.5 r 1.5"""
THEME_HIGHER = """\
A5 1 F#5 .75 E5 .75 C#5 .5 E5 1|r 1 D5 1 F#5 1.5 r .5
A5 1 F#5 .75 D5 .75 B4 1.5|r 2 B4 .5 D5 .5 G#5 1
B5 1 G5 .75 E5 .75 D5 1.5|r 1 B4 1 G5 1.5 r .5
E5 1 D5 .75 Bb4 .75 G4 1.5|C#5 2.5 r 1.5"""
# the first notes of the four runs are the leitmotif
WINDOWS = """\
D5 .25 B4 .25 G4 .25 D4 .25 B4 .25 G4 .25 D4 .25 r .25 \
E5 .25 B4 .25 G4 .25 D4 .25 B4 .25 G4 .25 D4 .25 r .25
F#5 .25 D5 .25 B4 .25 F#4 .25 D5 .25 B4 .25 F#4 .25 r .25 \
A5 .25 F#5 .25 E5 .25 A4 .25 F#5 .25 E5 .25 A4 .25 r .25"""
WINDOWS_BELL = """\
r 4|r 4
B5 2 r 2|r 4
A5 2 r 2|r 4
G5 2 r 2|r 1 E5 1 C#5 1 r 1"""
BELOW = """\
A4 1 F#4 .75 E4 .75 C#4 1.5|r 4
A4 1 F#4 .75 D4 .75 B3 1.5|r 4
A4 1 F4 .75 D4 .75 C4 1.5|A3 2 r 2
G4 1 E4 .75 D4 .75 Bb3 1.5|A3 2.5 r 1.5"""
BELOW_ANSWERS = """\
r 4|r 1 A5 .75 F#5 .75 E5 1.5
r 4|r 1 F#5 .75 D5 .75 A4 1.5
r 4|r 1 C6 .75 A5 .75 E5 1.5
r 4|r 1 B5 .75 G5 .75 E5 1.5"""
CLIMBS = """\
B4 1 D5 .75 A4 .75 F#4 1.5|E4 1 F#4 .75 A#4 .75 C#5 1.5
D5 1 C#5 .75 A4 .75 F#4 1.5|r 1 G#4 1 B4 1 r 1
B4 1 D5 .75 A4 .75 F#4 1.5|E4 1 D4 .75 Bb3 .75 D4 1.5
F#4 1 A4 .75 C#5 .75 E5 1.5|C#5 2 r 2"""
CLIMBS_ANSWERS = """\
r 4|r 4
r 4|r 2 B5 .5 G#5 .5 D5 1
r 4|r 2.5 A5 .5 G5 .5 E5 .5
r 4|r 1.5 B5 .5 G5 .5 E5 1.5"""
MIDDLE = """\
D5 1.5 G5 1.5 F#5 1|E5 2 B4 1 r 1
E5 1.5 B5 1.5 A5 1|G5 2 E5 1 r 1
G5 1.5 Bb5 1.5 G5 1|D5 2 Eb5 1 r 1
C5 1.5 Eb5 1.5 G5 1|F#5 2 C5 1 r 1"""
MIDDLE_WANDERS = """\
r 1 B5 1 A5 .5 F#5 1.5|D5 1 C#5 1 F#5 1 r 1
r 1 G5 1 E5 .5 D5 1.5|Eb5 1 D5 1 A4 1 r 1
r 1 D5 1 F#5 .5 A5 1.5|G#5 1 F#5 1 D5 1 r 1
E5 1.5 G5 1.5 B5 1|Bb5 2 G5 1 r 1"""
SHADE = """\
r 4|F#5 2 A5 2
C6 1 A5 .75 G5 .75 E5 1.5|r 4
Bb5 1 G5 .75 Eb5 .75 C5 1.5|r 4
B5 1 G5 .75 E5 .75 D5 1.5|r 2 C5 1 A4 1
E5 1 D5 .75 Bb4 .75 A4 1.5|r 2 B4 1 D5 1
E5 3 r 1|r 4"""
SHADE_LOW = "D3 2 E3 2|r 4"
LAST = """\
A5 1 F#5 .75 E5 .75 C#5 1.5|r 4
A5 1 B5 .75 G5 .75 D5 1.5|r 2.5 D5 .5 E5 .5 G5 .5
A5 1 F5 .75 D5 .75 C5 1.5|Bb4 2 r 2
G5 1 F#5 .75 D5 .75 B4 1.5|A4 2 E5 .5 G5 .5 A5 1"""
SECOND_VOICE = """\
C#5 1 A4 .75 F#4 .75 E4 1.5|r 1 B4 .75 D5 .75 F#5 1.5
B4 1 D5 .75 B4 .75 F#4 1.5|r 1 G4 1 B4 2
C5 1 A4 .75 F4 .75 A4 1.5|r 2 D5 1 E5 1
B4 1 G4 .75 E4 .75 G4 1.5|E4 2.5 r 1.5"""
ALL_THE_WAY = """\
B5 1 A5 .75 F#5 .75 D5 1.5|r 1 A#4 1 C#5 1 E5 1
D6 1 B5 .75 A5 .75 F#5 1.5|r 1 G#5 1 F#5 1 D5 1
B5 1 G5 1 E5 1 D5 1|Eb5 1 D5 1 C5 1 A4 1
A4 1 F#4 1 E4 1 C#4 1|C#4 2 A3 1 r 1"""
WAY_VOICE = """\
D5 1 B4 .75 A4 .75 F#4 1.5|E4 2 F#4 2
F#5 1 D5 .75 C#5 .75 A4 1.5|B4 2 G#4 2
G4 2 B4 2|G4 2 Eb4 2
r 4|r 4"""
END = """\
A4 1 F#4 .75 E4 .75 D4 1.5|r 4
r 1 F#4 .75 D4 .75 B3 1.5|r 4
r 1 F4 .75 D4 .75 C4 1.5|Bb3 2 r 2
r 1 G4 .75 D4 .75 B3 1.5|A3 2 r 2
B4 2 A4 2|r 4
B4 1 A4 1 E4 2|D4 4"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "theme higher": THEME_HIGHER,
    "windows": WINDOWS_BELL,
    "below": BELOW,
    "below climbs": CLIMBS,
    "middle": MIDDLE,
    "middle wanders": MIDDLE_WANDERS,
    "shade": SHADE,
    "last": LAST,
    "all the way down": ALL_THE_WAY,
    "end": END,
}

RINGING = Touch(1.2, 3, 0, 0.01)
FLOWING = Touch(1.03, 3, 0, 0.01)
PLUCKED = Touch(1, 3, 0, 0.006)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("bell", "opening", OPENING, 70, RINGING),
    ("bell", "theme", THEME, 78, RINGING),
    ("bell", "theme higher", THEME_HIGHER, 80, RINGING),
    ("call", "windows", WINDOWS, 80, PLUCKED),
    ("bell", "windows", WINDOWS_BELL, 70, RINGING),
    ("call", "below", BELOW, 84, PLUCKED),
    ("far bell", "below", BELOW_ANSWERS, 70, RINGING),
    ("call", "below climbs", CLIMBS, 84, PLUCKED),
    ("far bell", "below climbs", CLIMBS_ANSWERS, 70, RINGING),
    ("bell", "middle", MIDDLE, 80, FLOWING),
    ("bell", "middle wanders", MIDDLE_WANDERS, 82, FLOWING),
    ("call", "shade", SHADE_LOW, 80, Touch(1.2)),
    ("bell", "shade", SHADE, 68, RINGING),
    ("bell", "last", LAST, 82, RINGING),
    ("call", "last", SECOND_VOICE, 72, PLUCKED),
    ("bell", "all the way down", ALL_THE_WAY, 84, RINGING),
    ("call", "all the way down", WAY_VOICE, 72, PLUCKED),
    ("bell", "end", END, 74, RINGING),
    ("far bell", "end", f"{'r 4|' * 11}r 1 A5 3", 50, RINGING),
]

# The pad, by section, for bars that come in turn
Rhythm = list[Hit]
STILL: list[Rhythm] = [[Hit(0, 4, 60)]]
HALVES: list[Rhythm] = [[Hit(0, 2, 60), Hit(2, 2, 60)]]
BREATHING: list[Rhythm] = [[Hit(0, 1.4, 58), Hit(1.5, 2.5, 64)]]
PADS = {
    "windows": HALVES,
    "middle": BREATHING,
    "middle wanders": BREATHING,
    "all the way down": HALVES,
}
PAD_ENTERS = 1  # bar
LOWEST_CHORD = 55
ROLL = 0

# Its lowest voice: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
ROOT: list[Figure] = [([Hit(0, 4, 74)], [0])]
MOVING: list[Figure] = [
    ([Hit(0, 2.5, 76), Hit(2.5, 1.5, 68)], [0, 7]),
    ([Hit(0, 2.5, 76), Hit(2.5, 1.5, 68)], [0, 0]),
]
GROUND = {
    "below climbs": MOVING,
    "middle": MOVING,
    "middle wanders": MOVING,
    "last": MOVING,
    "all the way down": MOVING,
}
GROUND_ENTERS = 4  # bar
LOWEST_GROUND = 43  # G2, below which another piece may still play its bass
DEEP_GROUND = 36
LAST_CHORD = (57, 62, 64, 69)  # A3 D4 E4 A4: open, without its third
DEEP = ("below climbs", "middle", "middle wanders", "last", "all the way down")

# The falling lines of the pluck: which note of the chord in each sixteenth, see
# Band.gears(); part, lowest note, patterns for bars that come in turn
Gear = tuple[str, int, list[str]]
TURNING = ["7-4-5-2-6-3-4-1-", "6-3-4-1-5-2-3-0-"]
SPARKS = ["8---6---5---3---", "7---5---4---2---"]
THREES = ["6--5--4--3--2--1", "5--4--3--2--1--0"]
# runs that slide down in the rests of the theme
RUNS = ["", "----876543------", "", ""]
MORE_RUNS = ["", "------76543210--", "", "------87654-----"]
LAST_RUNS = [
    "7---5---4---2---",
    "----876543------",
    "6---4---3---1---",
    "------76543-----",
    "",
    "------543210----",
]
GEARS: dict[str, list[Gear]] = {
    "theme": [("pluck", 60, RUNS + MORE_RUNS)],
    "theme higher": [("pluck", 60, TURNING)],
    "windows": [
        (
            "pluck",
            57,
            [
                "",
                "",
                "876-765-654-543-",
                "765-654-543-432-",
                "876-765-654-543-",
                "654-543-432-321-",
                "543-432-321-210-",
                "7-6-5-4-3-2-1-0-",
            ],
        )
    ],
    "below": [("pluck", 64, SPARKS)],
    "below climbs": [("pluck", 64, ["8-7-6-5-4-------", "7-6-5-4-3-------"])],
    "middle": [("pluck", 60, THREES)],
    "middle wanders": [
        ("pluck", 60, THREES),
        ("left", 57, ["-4--3--2--1--0--", "-5--4--3--2--1--"]),
    ],
    "shade": [("pluck", 60, [""] * 11 + ["----012345678---"])],
    "last": [("pluck", 60, TURNING), ("left", 57, ["-------43210----", ""])],
    "all the way down": [
        (
            "pluck",
            60,
            [
                "876-765-654-543-",
                "765-654-543-432-",
                "876-765-654-543-",
                "765-654-543-432-",
                "876-765-654-543-",
                "765-654-543-432-",
                "654-543-432-321-",
                "5-4-3-2-1-0-----",
            ],
        ),
        ("left", 57, THREES),
    ],
    "end": [("pluck", 60, LAST_RUNS)],
}
HELD = 0.45  # beats that a note of the pluck is held


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, swing=0, seed=615)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    accompany(score)
    return score


def accompany(score: Score) -> None:
    """The pad with its lowest voice, and the falling lines of the pluck."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if PAD_ENTERS <= bar < len(score.bars) - 1:
            rhythms = PADS.get(section, STILL)
            rhythm = rhythms[number % len(rhythms)]
            band.chords("pad", bar, rhythm, LOWEST_CHORD, ROLL)
        if bar >= GROUND_ENTERS:
            figures = GROUND.get(section, ROOT)
            strokes, above = figures[number % len(figures)]
            bottom = DEEP_GROUND if section in DEEP else LOWEST_GROUND
            band.bass(bar, strokes, above, bottom)
        for part, lowest, patterns in GEARS.get(section, []):
            if number < len(patterns) or section != "end":
                pattern = patterns[number % len(patterns)]
                band.gears(part, bar, pattern, lowest, HELD)
    start = (len(score.bars) - 1) * BEATS
    for note in LAST_CHORD:
        score.note("pad", Stroke(start, BEATS, note, 58), 0.004)


# bar, counted from 0: how far the filters are open; the sun rises
OPENING_FILTER = (
    (0, 0.5),
    (24, 0.9),
    (48, 1.1),
    (64, 1.4),
    (66, 0.6),
    (75, 0.8),
    (77, 1.3),
    (88, 1.7),
    (92, 1.1),
    (104, 0.6),
)
RINGING_BELL = BELL._replace(bright=1.7, glow=0.7, decay=1.1, release=1)
CALL = PLUCK._replace(cutoff=1500, sweep=2, decay=0.35, sustain=0.3, release=0.35)
MIX = Mix(
    tracks={
        "bell": Track(
            RINGING_BELL, -19, room=0.4, low=180, pan=0.05, echo=echo(TEMPO, 0.42, 0.26)
        ),
        "far bell": Track(
            RINGING_BELL, -22, room=0.7, low=250, pan=0.25, echo=echo(TEMPO, 0.42, 0.3)
        ),
        "call": Track(
            CALL, -20.5, room=0.3, low=90, pan=-0.12, echo=echo(TEMPO, 0.35, 0.2)
        ),
        "pluck": Track(
            PLUCK,
            -25.5,
            room=0.35,
            low=220,
            pan=0.28,
            opening=OPENING_FILTER,
            echo=echo(TEMPO, 0.4, 0.28),
        ),
        "left": Track(PLUCK, -29, room=0.35, low=220, pan=-0.3, opening=OPENING_FILTER),
        "pad": Track(
            PAD._replace(attack=0.5, release=1.1),
            -27,
            room=0.45,
            low=150,
            width=1.2,
            opening=OPENING_FILTER,
        ),
        "bass": Track(
            PAD._replace(voices=(-5, 5), cutoff=520, attack=0.2, release=0.8, body=0.9),
            -24.5,
            room=0.15,
            low=35,
            width=0.4,
        ),
    },
    gains=((0, -1), (8, 0), (98, 0), (101, -3), (104, -4)),
    room=3.2,
    ring=4,
)

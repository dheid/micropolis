"""The village at dawn "Cold Start": D major and G major, 80 BPM, 88 bars.

An organ prelude, ambient and without a beat. The machines of the power plant are still
cold, and the organ opens one stop after the other: first the eight foot alone, then the
four foot, at last the two foot. The theme begins three times alike and reaches one step
higher each time, E, F sharp, G. The A is out of reach until the last time. Bars from 1:

- 1-8 opening: the organ tries two notes, then three, then four; the hum of a
  transformer begins
- 9-16 the theme on the organ, over chords that build up note by note
- 17-24 the theme goes on, the four foot opens, the pedals enter
- 25-32 the first pump turns: pedals in half notes, broken chords, the horn answers
- 33-40 the theme on the horn over other chords, the organ runs in eighths above it
- 41-48 G major: a new line that falls instead of rising, with the two foot
- 49-56 the horn takes it over, the organ answers and climbs into B flat and C minor
- 57-64 the fuse is out: only the hum is left, and the organ tries the first notes again
- 65-72 this time it runs: the theme with all stops, the horn below, up to the A
- 73-80 organ and horn share the second half of the theme, the fullest passage
- 81-88 end: one stop after the other closes

The leitmotif, in D major D E F# A, hidden: the top notes of the broken chords in bars
25-26 (disguise 5) and one note in each bar of the horn in bars 65-68 (2).
"""

from arrange import Band, Hit
from palette import HUM, sampled
from score import BEATS, Score, Stroke, Touch, octaves, pitch
from studio import Mix, Track

TITLE = "Cold Start"
TEMPO = 80
SLOWEST = 60  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
DRAWBAR_ORGAN, HORN = 16, 60  # programs

FORM = [
    ("opening", "Dsus|Dsus|Gadd6|Gadd6|Em9|Em9|Gm69|A9sus"),
    ("theme", "Dmaj9|Gmaj9|Bm7|Em9|Cmaj9|Gmaj7/B|Em9|A9sus"),
    ("theme goes on", "Bm7|E9|Gmaj9|Dmaj9/F#|Em9|Gm69|Dmaj9/A|A9sus"),
    ("pump", "Gadd6|Dadd6/F#|Em7|A9sus|Fadd6|Cmaj9/E|Em7|A9sus"),
    ("horn theme", "Bm7|Gmaj9|Dmaj9/F#|Em9|Cmaj9|Gmaj7/B|Em9|D9"),
    ("middle", "Gmaj9|Em7|Cmaj9|Gmaj9/B|Am7|D9|Ebmaj9|D9sus"),
    ("middle climbs", "Cmaj9|Bm7|Am9|Gmaj9|Ebmaj9|Fmaj9|Cm6|D9sus"),
    ("fuse", "Gadd6|Gmaj9|Gmaj9|Em9|Em9|Cmaj9|Gm69|A9sus"),
    ("all stops", "Dadd6|Gmaj9|Bm7|Em7|Cmaj9|Gmaj7/B|Em9|A9sus"),
    ("full", "Bm7|E9|Gmaj9|Dmaj9/F#|Em7|Gm6|Bbmaj7|A9sus"),
    ("end", "Bm7|Gmaj9|Em7|Gm69|Dsus|Gadd6|Em7|Dsus"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
A3 1 D4 2.5 r .5|r 4
B3 1 D4 1 E4 1.5 r .5|r 4
B3 1 D4 1 E4 1 F#4 1|G4 2.5 r 1.5
Bb3 1 D4 1 E4 1 A4 1|B4 3 r 1"""
THEME = """\
F#4 1.5 A4 .5 E5 2|D5 2.5 r 1.5
F#4 1.5 A4 .5 F#5 2|E5 1.5 D5 .5 B4 1 r 1
G4 1.5 B4 .5 G5 2|F#5 1 D5 1 B4 1 r 1
B4 1 D5 1 F#5 1 E5 1|A4 2.5 r 1.5"""
THEME_GOES_ON = """\
D5 1.5 C#5 .5 F#5 2|E5 1 G#5 1 B4 1 r 1
D5 1.5 B4 .5 F#5 2|E5 1 F#5 1 A4 1 r 1
B4 1.5 D5 .5 G5 2|E5 1 Bb4 1 D5 1 r 1
C#5 1 A4 1 E5 1 F#5 1|E5 2.5 r 1.5"""
BROKEN = """\
G3 .5 B3 .5 D4 1 G3 .5 B3 .5 E4 1|F#3 .5 A3 .5 F#4 1 B3 .5 D4 .5 A4 1
G3 .5 B3 .5 D4 1 r 2|r 4
A3 .5 C4 .5 E4 1 A3 .5 C4 .5 G4 1|G3 .5 B3 .5 E4 1 B3 .5 D4 .5 G4 1
G3 .5 B3 .5 E4 1 r 2|r 4"""
PUMP_HORN = """\
r 4|r 4
B3 1 D4 1 F#4 2|E4 3 r 1
r 4|r 4
G3 1 B3 1 D4 2|E4 3 r 1"""
MIDDLE = """\
G5 2 F#5 .5 D5 .5 E5 1|B4 2.5 r 1.5
E5 2 D5 .5 B4 .5 C5 1|G4 2.5 r 1.5
A4 1 C5 1 E5 1 G5 1|F#5 2 D5 1 r 1
G5 1.5 F5 .5 D5 1 Bb4 1|C5 1.5 D5 .5 E5 1 r 1"""
MIDDLE_HORN = """\
E4 2 D4 .5 B3 .5 C4 1|D4 2.5 r 1.5
C4 2 B3 .5 G3 .5 A3 1|B3 2.5 r 1.5
Bb3 1 D4 1 F4 1 G4 1|A4 2 F4 1 r 1
G4 1.5 Eb4 .5 C4 2|D4 3 r 1"""
MIDDLE_ANSWERS = """\
r 4|r 2 D5 .5 F#5 .5 A5 1
r 4|r 2 D5 .5 F#5 .5 A5 1
r 4|r 2 E5 .5 G5 .5 A5 1
r 4|r 1 A4 .5 C5 .5 D5 .5 E5 .5 r 1"""
FUSE = """\
r 4|F#4 1.5 A4 .5 r 2
r 4|F#4 1.5 A4 .5 B4 1.5 r .5
r 4|G4 1.5 B4 .5 D5 1.5 r .5
r 4|E4 1 G4 1 B4 1 D5 1"""
ALL_STOPS = """\
F#4 1.5 A4 .5 E5 2|D5 2.5 r 1.5
F#4 1.5 A4 .5 F#5 2|E5 1.5 D5 .5 B4 1 r 1
G4 1.5 B4 .5 G5 2|F#5 1 D5 1 B4 1 r 1
G4 1.5 B4 .5 A5 2|G5 1 E5 1 D5 1 r 1"""
SHARED_ORGAN = """\
D5 1.5 C#5 .5 F#5 2|r 4
D5 1.5 B4 .5 F#5 2|r 4
B4 1.5 D5 .5 A5 2|G5 1 E5 1 D5 1 r 1
F5 1 D5 1 A4 1 D5 1|E5 3 r 1"""
SHARED_HORN = """\
D4 3 r 1|E4 1 G#4 1 B3 1 r 1
B3 3 r 1|E4 1 F#4 1 A3 1 r 1
B3 3 r 1|Bb3 2 D4 1 r 1
D4 2 F4 2|D4 2 B3 1 r 1"""
MOTIF = "D4 4|E4 4|F#4 4|A4 3 r 1"
END = """\
F#4 1.5 A4 .5 F#5 2|D5 2.5 r 1.5
E4 1.5 G4 .5 D5 2|Bb4 2.5 r 1.5
A3 1 D4 1 E4 2|r 4
B3 1 D4 1 E4 1.5 r .5|D4 4"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "pump": PUMP_HORN,
    "horn theme": octaves(THEME, -1),
    "middle": MIDDLE,
    "middle climbs": MIDDLE_HORN,
    "fuse": FUSE,
    "all stops": ALL_STOPS,
    "full": SHARED_ORGAN,
    "end": END,
}

PIPED = Touch(0.97, 0, 0, 0.006)
# the horn speaks late, so it begins early
BLOWN = Touch(1, 2, -0.18, 0.01)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("organ", "opening", OPENING, 74, PIPED),
    ("organ", "theme", THEME, 78, PIPED),
    ("organ", "theme goes on", THEME_GOES_ON, 78, PIPED),
    ("broken", "pump", BROKEN, 76, Touch(1.3, 0, 0, 0.006)),
    ("horn", "pump", PUMP_HORN, 76, BLOWN),
    ("horn", "horn theme", octaves(THEME, -1), 80, BLOWN),
    ("organ", "middle", MIDDLE, 78, PIPED),
    ("horn low", "middle", "r 4|r 4|r 4|r 4|C4 4|A3 3 r 1|Bb3 4|C4 2 A3 2", 62, BLOWN),
    ("horn", "middle climbs", MIDDLE_HORN, 80, BLOWN),
    ("organ", "middle climbs", MIDDLE_ANSWERS, 74, PIPED),
    ("organ", "fuse", FUSE, 72, PIPED),
    ("organ", "all stops", ALL_STOPS, 82, PIPED),
    ("horn low", "all stops", f"{MOTIF}|G4 4|D4 3 r 1|B3 4|D4 4", 70, BLOWN),
    ("organ", "full", SHARED_ORGAN, 82, PIPED),
    ("horn", "full", SHARED_HORN, 80, BLOWN),
    ("organ", "end", END, 74, PIPED),
    ("horn low", "end", "r 4|r 2 B3 2|r 4|r 2 D4 2|r 4|r 4|r 4|r 4", 66, BLOWN),
]
# The stops that open above the melody of the organ: section, bars, part, octaves
STOPS = {
    "theme goes on": [("four foot", 1, 0, 8)],
    "middle": [("four foot", 1, 0, 8), ("two foot", 2, 0, 8)],
    "middle climbs": [("four foot", 1, 0, 8)],
    "all stops": [("four foot", 1, 0, 8), ("two foot", 2, 0, 8)],
    "full": [("four foot", 1, 0, 8), ("two foot", 2, 0, 8)],
    "end": [("four foot", 1, 0, 4), ("two foot", 2, 0, 2)],
}
# The hum, only where the chord has a G: section, first bar, bars
HUMMING = [
    ("opening", 4, 4),
    ("middle", 0, 5),
    ("fuse", 0, 8),
    ("end", 5, 2),
]

# Held chords of the organ: velocity by section, and in which bar they begin
HELD = {
    "opening": (66, 1),
    "pump": (64, 0),
    "horn theme": (66, 0),
    "middle": (70, 0),
    "middle climbs": (72, 0),
    "all stops": (72, 0),
    "full": (74, 0),
    "end": (68, 0),
}
LOWEST_CHORD = 50
# Which note of the chord in each sixteenth, see Band.gears(): lowest note, beats held,
# patterns for bars that come in turn
Gears = tuple[int, float, list[str]]
GROWING: Gears = (52, 4, ["0---1---2-------", "0-----1-----2---"])
GEARS: dict[str, Gears] = {
    "theme": GROWING,
    "theme goes on": (52, 4, ["0-1-2---3-------", "0-1---2---3-----"]),
    "horn theme": (62, 0.9, ["--0-1-2-3-2-1---", "--2-1-0-1-2-3---"]),
    "middle": (55, 1.5, ["0---2---1---2---", "0---1---2---1---"]),
    "middle climbs": (57, 0.9, ["0-1-2-1-0-1-2-1-", "2-1-0-1-2-1-0-1-"]),
    "all stops": (55, 0.9, ["0-1-2-3-2-1-2-1-", "3-2-1-0-1-2-1-2-"]),
    "full": (55, 0.6, ["0-12-3-2-1-2-1--", "3-21-0-1-2-1-2--"]),
}

# The pedals: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[list[Hit], list[int]]
HOLD: Figure = ([Hit(0, 3.9, 80)], [0])
PUMP: Figure = ([Hit(0, 1.5, 84), Hit(2, 1.5, 74)], [0, 12])
STEP: Figure = ([Hit(0, 2.8, 82), Hit(3, 0.9, 72)], [0, 4])
FIFTH: Figure = ([Hit(0, 2.4, 82), Hit(2.5, 1.4, 74)], [0, 7])
STEPS: Figure = ([Hit(0, 1.8, 84), Hit(2, 0.9, 74), Hit(3, 0.9, 76)], [0, 7, 4])
NONE: Figure = ([], [])
PEDALS: dict[str, list[Figure]] = {
    "theme goes on": [HOLD, STEP],
    "pump": [PUMP],
    "horn theme": [HOLD, HOLD, HOLD, STEP],
    "middle": [HOLD, STEP],
    "middle climbs": [FIFTH, STEP],
    "all stops": [FIFTH, STEP],
    "full": [STEPS, STEP],
    "end": [HOLD, STEP, HOLD, HOLD, NONE, NONE, NONE, NONE],
}
LOWEST_PEDAL = 36


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, swing=0, seed=1882)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    open_stops(score)
    for section, bar, bars in HUMMING:
        beat = (score.sections[section] + bar) * BEATS
        score.note("hum", Stroke(beat, bars * BEATS - 0.5, pitch("G2"), 80), 0)
    accompany(score)
    return score


def open_stops(score: Score) -> None:
    """The melody of the organ again, one and two octaves higher."""
    melodies = {section: text for part, section, text, *_ in PLAYED if part == "organ"}
    for section, stops in STOPS.items():
        for part, higher, first, end in stops:
            bars = melodies[section].replace("\n", "|").split("|")[first:end]
            text = octaves("|".join(bars), higher)
            score.line(part, score.sections[section] + first, text, 72, PIPED)


def accompany(score: Score) -> None:
    """Held and broken chords and the pedals of the organ."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in HELD:
            velocity, first = HELD[section]
            if number >= first:
                hold = [Hit(0, 3.9, velocity)]
                band.chords("held", bar, hold, LOWEST_CHORD, 0)
        if section in GEARS:
            bottom, held, patterns = GEARS[section]
            pattern = patterns[number % len(patterns)]
            band.gears("broken", bar, pattern, bottom, held)
        if section in PEDALS:
            rhythm, above = PEDALS[section][number % len(PEDALS[section])]
            band.bass(bar, rhythm, above, LOWEST_PEDAL)


def organ(part: str, level: float, pan: float = 0) -> Track:
    """A stop of the organ, whose rotor turns slowly."""
    return Track(
        sampled(part, DRAWBAR_ORGAN),
        level,
        room=0.4,
        low=100,
        high=6000,
        pan=pan,
        chorus=0.003,
    )


MIX = Mix(
    tracks={
        "organ": organ("organ", -19),
        "four foot": organ("four foot", -25.5, 0.1),
        "two foot": organ("two foot", -32, -0.1),
        "held": organ("held", -29, -0.15),
        "broken": organ("broken", -24.5, 0.2),
        "bass": organ("bass", -25)._replace(low=35, room=0.15, width=0.2, chorus=0),
        "horn": Track(
            sampled("horn", HORN), -19.5, room=0.45, low=80, pan=-0.1, width=0.6
        ),
        "horn low": Track(
            sampled("horn low", HORN), -25.5, room=0.5, low=80, pan=-0.2, width=0.6
        ),
        "hum": Track(HUM, -30, room=0.1, low=60),
    },
    gains=(
        (0, 0),
        (24, 0),
        (55.5, 0),
        (56.5, 3),
        (63, 3),
        (64, 0),
        (84, 0),
        (86, -2),
        (88, -4),
    ),
    room=2.8,
)

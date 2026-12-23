"""The village by night "Low Voltage": A minor and F major, 76 BPM, 84 bars.

A nocturne for bassoon, celesta, cello and contrabass, with a choir as a guest. One lamp
burns over the crossing of a small city: that is the celesta. The contrabass hums like a
transformer, and somebody walks home. Bars from 1:

- 1-4 opening: the celesta over a held contrabass, the bassoon finds the first notes
- 5-12 the theme on the bassoon; from bar 9 the contrabass walks
- 13-20 the theme goes on over other chords, the celesta only answers
- 21-28 the crossing: steps of the contrabass, the celesta asks, the bassoon answers
  short and dry; two chords in each bar
- 29-36 F major: the cello sings, broken chords of the celesta, the choir enters
- 37-44 the bassoon answers lower, by way of D flat
- 45-52 the celesta alone over the hum; at the end the bassoon clears its throat
- 53-60 the theme on the cello while the bass climbs from F to C; the bassoon plays the
  steps, beside the beat
- 61-68 the highest point: bassoon and celesta in octaves, cello and choir below
- 69-76 the crossing from the other side: the bass goes up, the bassoon asks, the
  celesta answers
- 77-84 end: the theme once more in pieces, the lamp stays on

The leitmotif, in A minor C D E G, hidden: one note in each bar of the cello in bars
13-16 (disguise 2) and the top notes of the broken chords in bars 45-46 (5).
"""

from arrange import LEADING, Band, Hit
from palette import sampled
from score import BEATS, Score, Stroke, Touch, octaves, pitch
from studio import Mix, Track

TITLE = "Low Voltage"
TEMPO = 76
SLOWEST = 60  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
BASSOON, CELESTA, CELLO, CONTRABASS, CHOIR = 70, 8, 42, 43, 53  # programs

FORM = [
    ("opening", "A9sus|Gadd6|Em7|A9sus"),
    ("theme", "Am7|D9|Fmaj9|Bbmaj9|Cmaj9/G|Bm7 E9sus|Fmaj9|E9sus"),
    ("theme goes on", "Am7|D9|Cmaj9/E|Em7/G|Dm9|G9sus|Cmaj9|E9sus"),
    (
        "crossing",
        (
            "Am9 Am7/G|D9/F# Fmaj9|Cmaj9/E Ebmaj7|Dm9 G9sus|"
            "Am9 Am7/G|D9/F# Bbmaj7|Cmaj9 Bm7|Bbmaj7 E9sus"
        ),
    ),
    ("middle", "Fmaj9|Am7|Bbmaj9|C9sus|Dm9|Dbmaj9|Gm9|C9sus"),
    ("middle answer", "Fmaj9|Am7|Bbmaj9|C9sus|Dbmaj9|Cm9|Bbmaj9|E9sus"),
    ("lamp", "Am7|Cadd6/G|Em7|D9|Fmaj9|Cadd6/G|Dm9|E9sus"),
    ("other light", "Fmaj9|D9/F#|Cmaj9/G|Dm9/A|Em7/B|D9/C|Am9|E9sus"),
    ("top", "Am7|D9|Fmaj9|Dm7|Cmaj9/G|Bm7 E9sus|Fmaj9|G9sus"),
    (
        "way back",
        (
            "Am7 Bm7|Cmaj9 D9|Em7 Fmaj9|D9/F# G9sus|"
            "Am7 Bm7|Cmaj9 D9|Fmaj9 Cadd6/E|Dm9 E9sus"
        ),
    ),
    ("end", "Am9|D9|Fmaj9|Cadd6/E|A9sus|Gadd6|Em7|A9sus"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
E4 2 C4 .5 D4 .5 E4 1|F#4 2.5 r 1.5
E4 2 C4 .5 D4 .5 G4 1|A4 2 F4 1 r 1
G4 2 E4 .5 D4 .5 B3 1|D4 1 F#4 1 E4 1 r 1
C4 1.5 E4 .5 G4 1 A4 1|F#4 1 E4 1.5 r 1.5"""
THEME_GOES_ON = """\
E4 1 D4 1 C4 .5 D4 .5 E4 1|A4 2 F#4 .5 E4 .5 r 1
E4 2 C4 .5 D4 .5 G4 1|B4 2 G4 .5 D4 .5 r 1
A4 2 F4 .5 E4 .5 C4 1|D4 1 F4 1 A4 1 r 1
G4 2 E4 .5 D4 .5 B3 1|A3 1 B3 2 r 1"""
QUESTIONS = """\
r .5 E5 .5 G5 .5 B5 1.5 r 1|r 4
r .5 G5 .5 B5 .5 D5 1.5 r 1|r 4
r .5 E5 .5 B5 .5 A5 1.5 r 1|r 4
r .5 G5 .5 E5 .5 F#5 1.5 r 1|r 4"""
REPLIES = """\
r 4|r 1 A3 .5 C4 .5 E4 .5 r .5 C4 .5 A3 .5
r 4|r 1 F3 .5 A3 .5 C4 .5 r .5 D4 .5 F4 .5
r 4|r 1 F#3 .5 A3 .5 D4 .5 r .5 F4 .5 D4 .5
r 4|r 1 D4 .5 Bb3 .5 B3 .5 r .5 F#3 .5 E3 .5"""
MIDDLE = """\
C4 1 A3 1 G4 2|E4 2 D4 .5 C4 .5 r 1
F4 1 D4 1 A4 2|G4 2 F4 .5 D4 .5 r 1
E4 1 D4 1 F4 2|C4 1 Ab4 2 r 1
Bb4 1 A4 .5 F4 .5 D4 2|G4 3 r 1"""
MIDDLE_ANSWER = """\
C4 1 A3 1 E4 2|C4 1 G3 1 A3 1 r 1
D4 1 F4 1 C4 2|Bb3 1 C4 1 D4 1 r 1
F4 2 Eb4 1 C4 1|G4 1 Eb4 1 C4 1 r 1
A3 1 C4 1 D4 2|B3 3 r 1"""
# broken chords of the celesta, whose top notes are a melody
LAMP = """\
A3 .5 E4 .5 C5 1 A3 .5 G4 .5 D5 1|G3 .5 C4 .5 E5 1 G3 .5 E4 .5 G5 1
B3 .5 G4 .5 D5 1 E4 .5 G4 .5 B4 1|A3 .5 F#4 .5 E5 1 C4 .5 E4 .5 F#5 1
A3 .5 G4 .5 C5 1 C4 .5 E4 .5 A5 1|G3 .5 E4 .5 G5 1 C4 .5 E4 .5 D5 1
A3 .5 F4 .5 E5 1 C4 .5 E4 .5 A4 1|B3 .5 F#4 .5 A4 1 E4 .5 B4 .5 E5 1"""
TOP = """\
E4 1 A4 1 G4 .5 E4 .5 B4 1|A4 2 F#4 .5 E4 .5 r 1
G4 1 C5 1 A4 .5 G4 .5 E4 1|A4 1 F4 .5 D4 .5 C5 1 r 1
B4 2 G4 .5 E4 .5 D4 1|F#4 1 A4 1 E4 1 r 1
C4 1 E4 .5 G4 .5 A4 2|G4 1 F4 1 D4 1 r 1"""
WAY_BACK = """\
A3 .5 C4 .5 E4 .5 r .5 D4 .5 B3 .5 F#3 .5 r .5|r 4
E3 .5 G3 .5 B3 .5 r .5 C4 .5 A3 .5 G3 .5 r .5|r 4
A3 .5 C4 .5 E4 .5 r .5 D4 .5 F#4 .5 A4 1|r 4
A4 1 G4 .5 E4 .5 G4 1 E4 1|F4 1 D4 1 B3 1 r 1"""
WAY_BACK_LAMP = """\
r 4|r .5 G5 .5 E5 .5 B4 .5 r .5 F#5 .5 E5 .5 D5 .5
r 4|r .5 A5 .5 E5 .5 C5 .5 r .5 D5 .5 F5 .5 A5 .5
r 4|r .5 E5 .5 G5 .5 B5 .5 r .5 A5 .5 F#5 .5 C5 .5
r 4|r 2 A4 .5 B4 .5 E5 1"""
LEADS = {
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "crossing": QUESTIONS,
    "middle": MIDDLE,
    "middle answer": MIDDLE_ANSWER,
    "other light": THEME,
    "top": TOP,
    "way back": WAY_BACK,
}

# The cello and the contrabass speak late, so they begin early
WIND = Touch(0.98, 2, -0.08, 0.01)
DRY = Touch(0.55, 3, 0, 0.008)
BOWED = Touch(1, 1, -0.2, 0.01)
SUNG = Touch(1, 2, -0.18, 0.01)
RINGING = Touch(1.6, 3, 0, 0.008)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    (
        "celesta",
        "opening",
        (
            "E5 .5 B4 .5 D5 .5 E5 .5 r .5 G4 .5 B4 .5 D5 .5|"
            "E5 .5 D5 .5 B4 .5 G4 .5 r .5 B4 .5 D5 .5 E5 .5|"
            "r .5 G4 .5 B4 .5 E5 .5 D5 .5 B4 .5 G4 1|"
            "r .5 A4 .5 D5 .5 E5 .5 r .5 G4 .5 B4 1"
        ),
        70,
        RINGING,
    ),
    ("bassoon", "opening", "r 4|r 2 B3 .5 D4 .5 E4 1|G4 2.5 r 1.5|r 4", 66, WIND),
    ("cello", "opening", "r 4|r 2 E3 2|B2 4|D3 3 r 1", 60, BOWED),
    ("bassoon", "theme", THEME, 78, WIND),
    (
        "celesta",
        "theme",
        (
            "r 2 A4 .5 C5 .5 G5 1|r 2.5 A4 .5 C5 .5 E5 .5|"
            "r 2 A4 .5 C5 .5 G5 1|r 3 D5 .5 F5 .5|"
            "E5 .5 r .5 G5 .5 E5 .5 r .5 B4 .5 D5 .5 E5 .5|"
            "D5 .5 r .5 A5 .5 F#5 .5 r 1 B5 .5 F#5 .5|"
            "E5 .5 r .5 C5 .5 E5 .5 r 1 G5 .5 C6 .5|"
            "B5 .5 r .5 F#5 .5 D5 .5 r .5 B4 .5 E5 .5 D5 .5"
        ),
        70,
        RINGING,
    ),
    (
        "cello",
        "theme",
        (
            "C3 3 B2 1|A2 3 C3 1|A3 3 G3 1|F3 2 A3 2|"
            "E3 2 G3 2|F#3 2 D3 2|A3 2 C4 2|B3 2 A3 1 G#3 1"
        ),
        62,
        BOWED,
    ),
    ("bassoon", "theme goes on", THEME_GOES_ON, 78, WIND),
    (
        "cello",
        "theme goes on",
        "C3 4|D3 4|E3 4|G3 4|F3 2 A3 2|C4 2 A3 2|G3 2 B3 2|F#3 2 A3 2",
        66,
        BOWED,
    ),
    ("celesta", "crossing", QUESTIONS, 80, RINGING),
    ("bassoon", "crossing", REPLIES, 80, DRY),
    (
        "cello",
        "crossing",
        "C4 4|C4 2 A3 2|G3 4|F3 4|C4 4|C4 2 Bb3 2|B3 2 A3 2|Bb3 2 A3 2",
        58,
        BOWED,
    ),
    ("cello", "middle", MIDDLE, 98, SUNG),
    (
        "bassoon",
        "middle",
        (
            "r 4|r 3 A3 .5 C4 .5|r 4|r 3 Bb3 .5 D4 .5|"
            "r 4|r 3 Eb4 .5 C4 .5|r 4|r 1 D4 1 Bb3 1 r 1"
        ),
        60,
        DRY,
    ),
    ("bassoon", "middle answer", MIDDLE_ANSWER, 80, WIND),
    (
        "cello",
        "middle answer",
        (
            "F3 3 G3 1|E3 2 C3 2|D3 2 F3 2|G3 2 F3 2|"
            "Ab3 2 F3 2|Eb3 2 G3 2|F3 2 A3 2|A3 2 F#3 2"
        ),
        62,
        BOWED,
    ),
    ("celesta", "lamp", LAMP, 78, Touch(1.9, 3, 0, 0.012)),
    (
        "bassoon",
        "lamp",
        "r 4|r 4|r 4|r 4|r 4|r 4|r 2.5 F3 .5 A3 .5 C4 .5|B3 3 r 1",
        64,
        WIND,
    ),
    ("cello", "other light", THEME, 86, SUNG),
    (
        "celesta",
        "other light",
        (
            "r 4|r 3 E5 .5 A5 .5|r 4|r 3 C5 .5 E5 .5|"
            "r 4|r 3 C5 .5 F#5 .5|r 4|r 2.5 B4 .5 D5 .5 E5 .5"
        ),
        70,
        RINGING,
    ),
    ("bassoon", "top", TOP, 82, WIND),
    ("celesta", "top", octaves(TOP, 1), 74, RINGING),
    (
        "cello",
        "top",
        (
            "A3 2 G3 2|A3 3 F#3 1|A3 2 C4 2|F3 2 A3 1 r 1|"
            "E3 2 G3 2|D3 2 F#3 1 r 1|A3 2 C4 2|C4 2 A3 1 r 1"
        ),
        68,
        BOWED,
    ),
    ("bassoon", "way back", WAY_BACK, 80, DRY),
    ("celesta", "way back", WAY_BACK_LAMP, 78, RINGING),
    (
        "cello",
        "way back",
        ("C4 2 B3 2|B3 2 C4 2|B3 2 A3 2|C4 4|C4 2 B3 2|B3 2 A3 2|A3 2 G3 2|F3 2 A3 2"),
        58,
        BOWED,
    ),
    (
        "bassoon",
        "end",
        (
            "E4 2 C4 .5 D4 .5 E4 1|F#4 2.5 r 1.5|r 4|r 4|"
            "r 4|r 2 B3 .5 D4 .5 E4 1|G4 2.5 r 1.5|r 4"
        ),
        70,
        WIND,
    ),
    (
        "cello",
        "end",
        "C3 4|A2 3 r 1|E4 2 C4 .5 D4 .5 G4 1|E4 3 r 1|D3 4|E3 4|B2 3 r 1|G3 4",
        66,
        BOWED,
    ),
    (
        "celesta",
        "end",
        (
            "r 2 A4 .5 C5 .5 G5 1|r 2.5 A4 .5 C5 .5 E5 .5|"
            "r 3 G4 .5 C5 .5|r 2 G4 .5 C5 .5 E5 1|"
            "E5 .5 B4 .5 D5 .5 E5 .5 r .5 G4 .5 B4 .5 D5 .5|"
            "E5 .5 D5 .5 B4 .5 G4 .5 r 2|"
            "r 2 B4 .5 D5 .5 E5 1|r 1 A4 1 D5 1 E5 1"
        ),
        66,
        RINGING,
    ),
]
# The held notes of the contrabass: section, bar, bars, note
HELD = [
    ("opening", 0, 2, "G2"),
    ("opening", 2, 1, "E3"),
    ("opening", 3, 1, "A2"),
    ("lamp", 0, 3, "G2"),
    ("end", 4, 2, "G2"),
    ("end", 6, 1, "E3"),
    ("end", 7, 1, "A2"),
]

# Which note of the chord in each sixteenth, see Band.gears(): part, lowest note, beats
# held, patterns for bars that come in turn
GEARS = {
    "theme goes on": (
        "celesta",
        67,
        1.5,
        ["--------0-1-3---", "----------3-2-0-"],
    ),
    "middle": ("celesta", 69, 1.5, ["0-1-2---2-1-----", "--2-1-3-----2-1-"]),
    "middle answer": ("celesta", 65, 1.5, ["--0-3-----1-4---", "--1-2-----0-3---"]),
    # the steps, beside the beat
    "other light": ("bassoon", 45, 0.28, ["--0---1---2---1-", "--2---1---0-----"]),
}

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[list[Hit], list[int]]
LONG: Figure = ([Hit(0, 2.7, 78), Hit(3, 0.8, 64)], [0, 7])
SWAYING: list[Figure] = [
    ([Hit(0, 1.8, 80), Hit(2, 0.9, 68), Hit(3, 0.8, 70)], [0, 7, 4]),
    ([Hit(0, 1.8, 80), Hit(2, 0.9, 68), Hit(3, 0.8, 70)], [0, 12, LEADING]),
]
STEPS: Figure = (
    [Hit(beat, 0.55, 82 - 8 * (beat % 2)) for beat in range(4)],
    [0, 7, 0, LEADING],
)
ROOT: Figure = ([Hit(0, 3.6, 78)], [0])
NO_BASS: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "theme": [LONG] * 4 + [STEPS] * 4,
    "theme goes on": SWAYING,
    "crossing": [STEPS],
    "middle": [LONG, SWAYING[1]],
    "middle answer": SWAYING,
    "lamp": [NO_BASS] * 6 + [LONG, ROOT],
    "other light": [ROOT, LONG],
    "top": SWAYING,
    "way back": [STEPS],
    "end": [STEPS, STEPS, LONG, ROOT] + [NO_BASS] * 4,
}
LOWEST_BASS = 31
WITH_CHOIR = {"middle": 50, "middle answer": 56, "top": 60}  # velocities


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, swing=0.02, seed=1991)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    for section, bar, bars, name in HELD:
        beat = (score.sections[section] + bar) * BEATS
        score.note("bass", Stroke(beat, bars * BEATS - 0.3, pitch(name), 70), 0)
    accompany(score)
    return score


def accompany(score: Score) -> None:
    """Choir, broken chords, steps and bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in WITH_CHOIR:
            for start in range(0, BEATS, BEATS // len(score.chords(bar))):
                band.chords("choir", bar, [Hit(start, BEATS, WITH_CHOIR[section])], 53)
        if section in GEARS:
            part, bottom, held, patterns = GEARS[section]
            band.gears(part, bar, patterns[number % len(patterns)], bottom, held)
        if section in BASSES:
            rhythm, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, rhythm, above, LOWEST_BASS)


MIX = Mix(
    tracks={
        "bassoon": Track(
            sampled("bassoon", BASSOON), -18.5, room=0.35, low=90, width=0.5
        ),
        "celesta": Track(
            sampled("celesta", CELESTA),
            -23,
            room=0.5,
            low=200,
            high=7000,
            pan=0.18,
            width=0.6,
        ),
        "cello": Track(
            sampled("cello", CELLO),
            -23,
            room=0.45,
            low=70,
            high=5000,
            pan=-0.15,
            width=0.4,
        ),
        "bass": Track(
            sampled("bass", CONTRABASS),
            -23.5,
            room=0.2,
            low=38,
            high=3000,
            width=0.2,
        ),
        "choir": Track(
            sampled("choir", CHOIR), -28, room=0.55, low=160, high=5000, width=0.9
        ),
    },
    gains=((0, -3.5), (3, -2), (4, 0), (80, 0), (81, -1.5), (84, -1.5)),
    room=2.6,
)

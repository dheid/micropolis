"""The town by day "Open for Business": D major and F major, 104 BPM, 116 bars.

Soul jazz and funk. The shops of a street open one by one: each phrase brings a player
who stays, and then they talk across the street. The organ leads, the brass answers.
Bars from 1:

- 1-8 opening: the riff of the clavinet over a held organ, then come the bass and a hat,
  at last the drums and the brass
- 9-16 the theme on the organ, low brass in its rests
- 17-24 the brass calls, the organ replies
- 25-32 the theme with a new second half; brass strokes, the bass in half notes at first
- 33-48 solo of the organ: eight bars over two chords and little else, eight over moving
  ones with the brass behind
- 49-56 stops: the band strikes together, and bass, clavinet, drums and organ fill one
  bar each
- 57-72 F major: a long melody of the brass in half time, then on the organ, higher
- 73-80 the street at noon: clavinet and bass over a held organ, only a pedal hat
- 81-88 the theme on the brass, now the organ replies
- 89-96 both share each bar, two chords in it, and play the last two together
- 97-108 the last theme with the brass as second voice, and four bars more
- 109-116 end: the players leave in the opposite order, the riff stays

The leitmotif, in D major D E F# A, hidden: the bass in even half notes in bars 25-26
(disguise 1), the first notes of a longer line of the solo in bar 41 (4) and one note
in each bar of the low brass in bars 97-100 (2).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from palette import sampled
from score import Instrument, Score, Touch, octaves
from studio import Mix, Track

TITLE = "Open for Business"
TEMPO = 104
SLOWEST = 78  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.02
PERCUSSIVE_ORGAN, ORGAN, CLAVINET, BRASS, TROMBONE, FINGER_BASS = 17, 16, 7, 61, 57, 33
STANDARD_KIT, ROOM_KIT = 0, 8
KEYS = {"kick": 36, "rim": 37, "snare": 38, "hat": 42, "pedal": 44, "tambourine": 54}

FORM = [
    ("opening", "Dsus|Gadd6|Dsus|Asus|D9|G9|D9|A9sus"),
    ("theme", "D9|D9|G9|G9|Bm7|E9|Gmaj7|A9sus"),
    ("answer", "Bm7|E9|Gmaj7|A9sus|D9|D9|G9|Em7 A9sus"),
    ("theme again", "D9 A9sus/E|D9/F# A9sus|G9|G9|Bm7|E9|Gmaj7 Gm6|D9/A A9sus"),
    ("solo", "D9|D9|G9|G9|D9|D9|Em7|A9sus"),
    ("solo moves", "Bm7|E9|Gmaj7|F#m7 Bm7|Em7|A9sus|D9|D9"),
    ("stops", "D9|D9|G9|G9|Bb9|Bb9|Gm9|C9sus"),
    ("middle", "Fmaj9|Dm9|Bbmaj9|C9sus|Am7|Dm9|Gm9|C9sus"),
    ("middle higher", "Fmaj9|Dm9|Bbmaj9|Bbm6|Am7 Dm7|Gm9 C9sus|Bbmaj9|A9sus"),
    ("noon", "D9|D9|G9|G9|D9|C9|G9|A9sus"),
    ("other hands", "D9|D9|G9|G9|Bm7|E9|Gmaj7|A9sus"),
    ("trade", "Bm7 E9|A9sus D9|Gmaj7 C9|F#m7 B7b9|Em7 A9sus|D9 B7b9|Em7 F#m7|G9 A9sus"),
    ("last", "D9|D9|Gmaj9|G9|Bm7|E9|Gmaj7|F#m7 B7b9|Em9|A9sus|D9|G9 A9sus"),
    ("end", "Bm7|Gmaj7|Em7|A9sus|Dsus|Gadd6|Asus|Dsus"),
]

# Melodies, one bar between two |, see score.melody()
BEGINNING = """\
r .5 A4 .25 B4 .25 D5 .5 E5 .25 D5 .25 F#5 .75 E5 .25 D5 .5 B4 .5|\
A4 1 r 1.5 A4 .5 C5 .25 B4 .25 A4 .5
r .5 B4 .25 D5 .25 G5 .5 A5 .25 G5 .25 B5 .75 A5 .25 G5 .5 E5 .5|\
D5 1 r 1 F5 .5 E5 .25 D5 .25 B4 .5 r .5"""
THEME = f"""\
{BEGINNING}
D5 .75 F#5 .25 A5 .5 F#5 .5 r .5 E5 .25 F#5 .25 D5 .5 B4 .5|\
B4 .75 D5 .25 E5 .5 G#5 .5 F#5 1 r 1
r .5 B4 .5 D5 .5 F#5 .5 A5 .75 G5 .25 F#5 .5 D5 .5|E5 1.5 D5 .5 r 2"""
CALLS = """\
D4 .25 r .25 F#4 .5 A4 .75 F#4 .25 r 2|G#4 .25 r .25 B4 .5 D5 .75 B4 .25 r 2
B4 .25 r .25 D5 .5 F#5 .75 D5 .25 r 2|E5 .25 r .25 D5 .5 E5 .75 A4 .25 r 2
D5 .25 r .25 C5 .5 A4 .75 C5 .25 D5 .5 r 1.5|r .5 A4 .5 C5 .5 D5 .5 r 2
B4 .25 r .25 A4 .5 F4 .75 A4 .25 B4 .5 r 1.5|r .5 G4 .5 B4 .5 D5 .5 E5 .75 r 1.25"""
REPLIES = """\
r 2 r .25 F#5 .25 E5 .25 D5 .25 B4 .5 D5 .5|r 2 r .25 E5 .25 D5 .25 B4 .25 G#4 .5 B4 .5
r 2 r .25 A5 .25 F#5 .25 D5 .25 E5 .5 F#5 .5|r 2 r .5 G5 .25 E5 .25 D5 .5 B4 .5
r 2.5 F5 .25 E5 .25 D5 .25 C5 .25 A4 .5|r 2 D5 1 r 1
r 2.5 D5 .25 F5 .25 E5 .25 D5 .25 B4 .5|r 2.75 E5 .25 D5 .25 B4 .25 A4 .5"""
THEME_AGAIN = """\
r .5 A4 .25 B4 .25 D5 .5 E5 .25 D5 .25 F#5 .75 E5 .25 D5 .5 B4 .5|\
A4 1 r .5 F#5 .25 E5 .25 D5 .5 A4 .5 C5 .25 B4 .25 A4 .5
r .5 B4 .25 D5 .25 G5 .5 A5 .25 G5 .25 B5 .75 A5 .25 G5 .5 E5 .5|\
D5 .75 r 1.25 F5 .5 E5 .25 D5 .25 B4 .5 G4 .5
D5 .75 F#5 .25 A5 .5 B5 .5 r .5 A5 .25 F#5 .25 E5 .5 D5 .5|\
E5 .75 D5 .25 B4 .5 G#5 .5 F#5 .75 E5 .25 r 1
r .5 B4 .5 D5 .5 F#5 .5 G5 .75 E5 .25 D5 .5 Bb4 .5|A4 1.5 B4 .5 D5 .5 r 1.5"""
SOLO = """\
r 1 F5 .25 F#5 .75 D5 .25 B4 .25 A4 .5 r 1|r .5 A4 .25 B4 .25 C5 .25 C#5 .25 D5 .5 r 2
r .75 D5 .25 F5 .5 G5 1 F5 .25 D5 .25 B4 .5 A4 .5|G4 .75 r 3.25
F#5 .25 r .25 F#5 .25 E5 .25 r .25 D5 .25 C5 .25 r .25 A4 .5 C5 .5 D5 .25 r .75|\
r 2 D5 .25 E5 .25 F5 .25 F#5 .25 A5 .5 F#5 .5
G5 .25 r .25 G5 .25 F#5 .25 r .25 E5 .25 D5 .5 B4 .75 r 1.25|\
r 1 B4 .25 D5 .25 r .25 B4 .25 D5 .25 E5 .25 r .25 G5 1.25"""
SOLO_MOVES = """\
D5 .5 E5 .5 F#5 .5 A5 .5 B5 .5 A5 .25 F#5 .25 E5 .5 D5 .5|\
B4 .75 r .75 G4 .25 G#4 .25 B4 .5 D5 .5 E5 1
r .5 F#5 .25 G5 .25 A5 .5 F#5 .5 D5 .5 B4 .5 r 1|\
C#5 .75 E5 .25 A4 .5 C#5 .5 D5 .5 F#5 .5 r 1
r .25 B4 .25 D5 .25 E5 .25 G5 .75 E5 .25 r .5 G5 .25 E5 .25 D5 .5 B4 .5|\
A4 1 r 2 C#5 .25 D5 .25 E5 .25 G5 .25
F#5 1 E5 .5 D5 .25 F#5 .25 A5 1 F#5 .5 E5 .5|D5 1.25 r .75 A4 .25 B4 .25 D5 .5 r 1"""
STOPS = """\
F#4 .25 r .5 F#4 .25 A4 .75 r 2.25|r 4|B4 .25 r .5 B4 .25 D5 .75 r 2.25|r 4
D5 .25 r .5 D5 .25 F5 .75 r 2.25|r 4|D5 .25 r .5 D5 .25 Bb4 .75 r 2.25|r 4"""
MIDDLE = """\
C5 1.5 A4 .5 G4 .5 A4 1.5|F4 1 r 1 A4 .5 C5 .5 D5 1
F5 1.5 D5 .5 C5 .5 D5 1 r .5|Bb4 .5 G4 1 r 1 G4 .5 Bb4 .5 D5 .5
E5 1.5 C5 .5 A4 1 G4 .5 A4 .5|F4 1.5 r 1 E4 .5 F4 .5 A4 .5
D5 1.5 Bb4 .5 A4 .5 G4 .5 F4 1|G4 2 r 2"""
MIDDLE_HIGHER = """\
C5 1 D5 .5 C5 .5 A4 .5 G4 .5 A4 1|F5 1 E5 .5 D5 .5 r 1 A4 .5 C5 .5
D5 1.5 F5 .5 A5 1 G5 .5 F5 .5|G5 1.5 F5 .5 Db5 1 r 1
E5 1 C5 .5 A4 .5 F5 1 D5 .5 A4 .5|Bb4 1 D5 .5 F5 .5 G5 1 F5 .5 D5 .5
C5 1.5 D5 .5 F5 1 D5 1|E5 1.5 D5 .5 r 2"""
OTHER_HANDS = """\
r .5 A4 .5 D5 .5 E5 .5 F#5 1 D5 .5 B4 .5|A4 1.5 r 2.5
r .5 B4 .5 D5 .5 E5 .5 G5 1 E5 .5 D5 .5|B4 1.5 r 2.5
D5 .75 F#5 .25 A5 .5 F#5 .5 D5 1 r 1|B4 .75 D5 .25 E5 .5 D5 .5 B4 1 r 1
r .5 B4 .5 D5 .5 F#5 .5 E5 1 D5 .5 B4 .5|A4 1.5 r 2.5"""
TRADE = """\
D5 .5 F#5 .5 A5 .5 F#5 .5 r 2|G5 .5 E5 .5 D5 .5 B4 .5 r 2
B4 .5 D5 .5 F#5 .5 G5 .5 r 2|A4 .5 C#5 .5 E5 .5 C#5 .5 r 2
r .5 E5 .25 F#5 .25 G5 .75 E5 .25 D5 .5 r 1.5|\
r .5 D5 .25 E5 .25 F#5 .75 D5 .25 D#5 .5 r 1.5
E5 .5 r .5 G5 .5 r .5 F#5 .5 r .5 A5 .5 r .5|B5 1 A5 .5 F5 .5 E5 1 r 1"""
TRADE_BRASS = """\
r 2 G#4 .25 r .25 B4 .5 D5 .5 r .5|r 2 F#4 .25 r .25 A4 .5 C5 .5 r .5
r 2 E4 .25 r .25 G4 .5 Bb4 .5 r .5|r 2 A4 .25 r .25 C5 .5 D#5 .5 r .5
r 3 B4 .25 r .25 D5 .5|r 3 A4 .25 r .25 C5 .5"""
TOGETHER = """\
B4 .5 r .5 D5 .5 r .5 C#5 .5 r .5 E5 .5 r .5|D5 1 F5 .5 D5 .5 B4 1 r 1"""
LAST = """\
r .5 A4 .25 B4 .25 D5 .5 E5 .25 D5 .25 F#5 .75 E5 .25 D5 .5 B4 .5|\
A4 1 r .5 D5 .25 E5 .25 F#5 .5 A4 .5 C5 .25 B4 .25 A4 .5
r .5 B4 .25 D5 .25 G5 .5 A5 .25 G5 .25 B5 .75 A5 .25 G5 .5 E5 .5|\
D5 1 r 1 F5 .5 E5 .25 D5 .25 B4 .5 r .5
D5 .75 F#5 .25 A5 .5 F#5 .5 r .5 E5 .25 F#5 .25 D5 .5 B4 .5|\
B4 .75 D5 .25 E5 .5 G#5 .5 F#5 1 r 1
r .5 B4 .5 D5 .5 F#5 .5 A5 .75 G5 .25 F#5 .5 D5 .5|\
E5 .75 C#5 .25 A4 .5 C#5 .5 D#5 .5 F#5 .5 A5 1
B5 1 G5 .5 E5 .5 F#5 .5 G5 .5 E5 1|D5 1 E5 .5 G5 .5 B4 1 r 1
F#5 .75 E5 .25 D5 .5 B4 .5 A4 1 r 1|B4 .5 D5 .5 F5 .5 D5 .5 E5 1 r 1"""
SECOND_VOICE = """\
r 2 D5 .75 B4 .25 A4 .5 F#4 .5|F#4 1 r 3
r 1 D5 .5 E5 .25 D5 .25 G5 .75 E5 .25 D5 .5 B4 .5|\
B4 1 r 1 D5 .5 B4 .25 A4 .25 F4 .5 r .5
B4 .75 D5 .25 F#5 .5 D5 .5 r .5 C#5 .25 D5 .25 B4 .5 F#4 .5|\
G#4 .75 B4 .25 B4 .5 D5 .5 D5 1 r 1
r .5 G4 .5 B4 .5 D5 .5 F#5 .75 D5 .25 D5 .5 B4 .5|\
C#5 .75 A4 .25 F#4 .5 A4 .5 B4 .5 D#5 .5 F#5 1
G5 1 E5 .5 B4 .5 D5 .5 E5 .5 B4 1|A4 1 B4 .5 D5 .5 G4 1 r 1
r 3 F#4 .25 r .25 A4 .5|r 3 B4 .25 r .25 D5 .5"""
GOODBYE = """\
D5 .75 F#5 .25 A5 .5 F#5 .5 E5 1 r 1|r 4
r .5 B4 .25 D5 .25 E5 .5 D5 .5 B4 1 r 1|E5 1 D5 1 r 2
r .5 A4 .25 B4 .25 D5 .5 E5 .5 D5 1 r 1|B4 1 r 3
r 1 A4 .5 B4 .5 D5 .5 E5 .5 r 1|E4 4"""
LEADS = {
    "theme": THEME,
    "answer": CALLS,
    "theme again": THEME_AGAIN,
    "solo": SOLO,
    "solo moves": SOLO_MOVES,
    "stops": STOPS,
    "middle": MIDDLE,
    "middle higher": MIDDLE_HIGHER,
    "other hands": OTHER_HANDS,
    "trade": TRADE,
    "last": LAST,
    "end": GOODBYE,
}

# The riff of the clavinet, a figure of one bar over each chord
RIFF = """\
D3 .25 D3 .25 r .25 A3 .25 D4 .5 r .25 B3 .25 \
r .25 A3 .25 G3 .25 A3 .25 E3 .5 D3 .5"""
RIFF_G = """\
G3 .25 G3 .25 r .25 B3 .25 D4 .5 r .25 E4 .25 \
r .25 D4 .25 B3 .25 A3 .25 G3 .5 B3 .5"""
RIFF_A = """\
A3 .25 A3 .25 r .25 D4 .25 E4 .5 r .25 D4 .25 \
r .25 B3 .25 A3 .25 G3 .25 E3 .25 G3 .25 A3 .25 B3 .25"""
NOON = """\
D3 .25 D3 .25 r .25 A3 .25 C4 .5 r .25 B3 .25 \
r .25 A3 .25 G3 .25 F3 .25 F#3 .5 D3 .5"""
NOON_G = """\
G3 .25 G3 .25 r .25 D4 .25 F4 .5 r .25 E4 .25 \
r .25 D4 .25 C4 .25 A#3 .25 B3 .5 G3 .5"""
NOON_C = """\
C3 .25 C3 .25 r .25 G3 .25 Bb3 .5 r .25 A3 .25 \
r .25 G3 .25 E3 .25 D3 .25 E3 .5 C3 .5"""

SUNG = Touch(0.85, 3, 0, 0.006)
SHORT = Touch(0.7, 2, 0, 0.005)
SMOOTH = Touch(0.97, 2, -0.03, 0.007)
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    (
        "clavinet",
        "opening",
        0,
        "|".join([RIFF, RIFF_G, RIFF, RIFF_A, RIFF, RIFF_G, RIFF, RIFF_A]),
        78,
        SHORT,
    ),
    ("organ low", "opening", 0, "D4 4|D4 4|E4 4|E4 4", 50, SMOOTH),
    ("organ low", "opening", 0, "A3 4|B3 4|A3 4|D4 4", 50, SMOOTH),
    ("low brass", "opening", 7, "r 2.5 E4 .25 D4 .25 E4 .25 G4 .25 A4 .5", 56, SHORT),
    ("organ", "theme", 0, THEME, 84, SUNG),
    (
        "low brass",
        "theme",
        0,
        (
            "r 4|r 2.5 A3 .25 C4 .25 r 1|r 4|r 2.5 F4 .25 D4 .25 r 1|"
            "r 4|r 2.5 B3 .25 D4 .25 r 1|r 4|r 2 E4 .5 D4 .25 E4 .25 G4 .5 A4 .5"
        ),
        58,
        SHORT,
    ),
    ("brass", "answer", 0, CALLS, 60, SHORT),
    ("low brass", "answer", 0, octaves(CALLS, -1), 60, SHORT),
    ("organ", "answer", 0, REPLIES, 82, SUNG),
    ("organ", "theme again", 0, THEME_AGAIN, 84, SUNG),
    (
        "brass",
        "theme again",
        0,
        (
            "r 4|r 1 D5 .25 r 2.75|r 4|r 1 D5 .25 r .25 B4 .25 r 2.25|"
            "r 4|r 3 D5 .25 r .25 E5 .5|r 4|r 2.5 D5 .25 r .25 E5 .25 G5 .25 r .5"
        ),
        56,
        SHORT,
    ),
    ("bass", "theme again", 0, "D2 2 E2 2|F#2 2 A2 2", 88, SMOOTH),
    ("organ", "solo", 0, SOLO, 84, SUNG),
    ("organ", "solo moves", 0, SOLO_MOVES, 85, SUNG),
    (
        "low brass",
        "solo moves",
        0,
        (
            "r 4|r 4|r 3 D4 .25 r .25 B3 .5|r 4|"
            "D4 3 r 1|E4 2 G4 .5 r 1.5|A3 .25 r .5 A3 .25 C4 .5 r 2.5|"
            "r 2 r .5 C4 .25 r .25 D4 .5 r .5"
        ),
        58,
        SHORT,
    ),
    ("brass", "stops", 0, STOPS, 62, SHORT),
    (
        "bass",
        "stops",
        1,
        (
            "D2 .25 D3 .25 r .25 C3 .25 A2 .5 G2 .25 G#2 .25 "
            "A2 .25 r .25 F#2 .25 E2 .25 D2 .5 r .5"
        ),
        92,
        Touch(0.8, 3, 0, 0.004),
    ),
    (
        "clavinet",
        "stops",
        3,
        (
            "G3 .25 r .25 F4 .25 D4 .25 r .25 B3 .25 D4 .25 F4 .25 "
            "G4 .5 F4 .25 D4 .25 B3 .5 r .5"
        ),
        84,
        SHORT,
    ),
    (
        "organ",
        "stops",
        7,
        "r .5 G4 .25 A4 .25 Bb4 .5 C5 .5 D5 .25 C5 .25 G4 .5 r 1",
        82,
        SUNG,
    ),
    ("brass", "middle", 0, MIDDLE, 58, SMOOTH),
    (
        "organ",
        "middle",
        0,
        (
            "r 4|r 1 E5 .25 D5 .25 C5 .25 A4 .25 r 2|"
            "r 4|r 1.5 F5 .25 D5 .25 C5 .25 Bb4 .25 r 1.5|"
            "r 4|r 1.5 C5 .25 D5 .25 F5 .25 D5 .25 r 1.5|"
            "r 4|r 2 G4 .25 Bb4 .25 C5 .5 D5 .5 C5 .5"
        ),
        74,
        SUNG,
    ),
    ("organ", "middle higher", 0, MIDDLE_HIGHER, 82, SMOOTH),
    (
        "low brass",
        "middle higher",
        0,
        ("A3 4|F3 4|F3 2 A3 2|G3 2 Bb3 2|C4 2 A3 2|Bb3 2 G3 2|A3 3 r 1|D4 1 E4 1 r 2"),
        56,
        SMOOTH,
    ),
    (
        "clavinet",
        "noon",
        0,
        "|".join([NOON, NOON, NOON_G, NOON_G, NOON, NOON_C, NOON_G, RIFF_A]),
        82,
        SHORT,
    ),
    (
        "bass",
        "noon",
        2,
        (
            "r 4|r 2 G2 .25 r .25 B2 .25 C3 .25 D3 .5 r .5|"
            "D2 .5 r 3 C2 .5|r 2.5 C3 .25 Bb2 .25 G2 .5 C2 .5|"
            "G2 .5 r 1.5 F2 .25 r .25 D2 .25 F2 .25 G2 .5 r .5|"
            "A2 .5 r .25 A2 .25 r 1 G2 .25 r .25 E2 .5 A2 .5 C#3 .5"
        ),
        88,
        Touch(0.8, 3, 0, 0.004),
    ),
    ("low brass", "noon", 6, "D4 3 r 1|E4 2 G4 1 r 1", 52, SMOOTH),
    ("brass", "other hands", 0, OTHER_HANDS, 62, Touch(0.88, 3, 0, 0.006)),
    (
        "organ",
        "other hands",
        0,
        (
            "r 4|r 1.5 C5 .25 D5 .25 F5 .25 F#5 .25 D5 .5 C5 .5 A4 .5|"
            "r 4|r 1.5 F5 .25 G5 .25 A5 .25 G5 .25 F5 .5 D5 .5 B4 .5|"
            "r 3 E5 .25 F#5 .25 A5 .5|r 3 G#5 .25 F#5 .25 E5 .5|"
            "r 4|r 1.5 B4 .25 D5 .25 E5 .25 F#5 .25 A5 .5 G5 .5 E5 .5"
        ),
        80,
        SUNG,
    ),
    ("organ", "trade", 0, TRADE, 84, SUNG),
    ("brass", "trade", 0, TRADE_BRASS, 67, SHORT),
    ("low brass", "trade", 0, octaves(TRADE_BRASS, -1), 63, SHORT),
    ("brass", "trade", 6, TOGETHER, 54, SHORT),
    ("low brass", "trade", 6, octaves(TOGETHER, -1), 54, SHORT),
    ("organ", "last", 0, LAST, 86, SUNG),
    ("brass", "last", 0, SECOND_VOICE, 53, Touch(0.85, 2, 0, 0.007)),
    (
        "low brass",
        "last",
        0,
        (
            "D4 4|E4 4|F#4 2 r 2|A4 4|r 4|r 2.5 B3 .25 D4 .25 r 1|"
            "B3 3 r 1|A3 2 D#4 2|B3 4|D4 3 r 1|"
            "r 3 D4 .25 r .25 F#4 .5|r 3 G4 .25 r .25 A4 .5"
        ),
        58,
        SMOOTH,
    ),
    ("organ", "end", 0, GOODBYE, 78, SUNG),
    ("brass", "end", 1, "r .5 B4 .5 D5 .5 F#5 .5 E5 .5 D5 .5 r 1", 54, SHORT),
    ("low brass", "end", 1, "r 2 B3 .5 D4 .5 r 1", 54, SHORT),
    (
        "clavinet",
        "end",
        4,
        f"{RIFF}|{RIFF_G}|A3 .25 A3 .25 r .25 D4 .25 E4 .5 r 2.5|D3 .5 r 3.5",
        72,
        SHORT,
    ),
    ("organ low", "end", 4, "D4 4|D4 4|D4 4|A3 4", 50, SMOOTH),
    ("organ low", "end", 4, "A3 4|B3 4|A3 4|D3 4", 50, SMOOTH),
    ("organ low", "end", 7, "B3 4", 48, SMOOTH),
]

# The clavinet strikes chords in the rests, by section, for bars that come in turn
Rhythm = list[Hit]
STABS = [
    Hit(0.25, 0.15, 74),
    Hit(0.75, 0.2, 86),
    Hit(1.75, 0.15, 72),
    Hit(2.25, 0.15, 78),
    Hit(2.75, 0.25, 88),
    Hit(3.75, 0.15, 70),
]
FUNK: list[Rhythm] = [STABS, STABS[1:], STABS, STABS[:4]]
SPARSE: list[Rhythm] = [
    [Hit(0.75, 0.2, 80)],
    [Hit(1.75, 0.15, 70), Hit(2.75, 0.25, 82)],
]
OFF: list[Rhythm] = [[Hit(0.5, 0.2, 76), Hit(1.5, 0.2, 80), Hit(2.75, 0.2, 84)]]
STOP = [Hit(0, 0.25, 90), Hit(0.75, 0.25, 84), Hit(1, 0.75, 92)]
STRUCK: dict[str, list[Rhythm]] = {
    "theme": FUNK,
    "answer": [[*STABS[3:]], [Hit(2.25, 0.15, 78), Hit(3.75, 0.15, 72)]],
    "theme again": OFF,
    "solo": SPARSE,
    "solo moves": FUNK,
    "stops": [STOP, []],
    "middle higher": [[Hit(1.5, 0.2, 66), Hit(3.5, 0.2, 70)], [Hit(1.5, 0.2, 66)]],
    "other hands": FUNK[::-1],
    "trade": OFF,
    "last": FUNK,
    "end": [STABS[1:3], [], [Hit(0.75, 0.2, 74)], []],
}
# The quiet organ: velocity and how long its chords are held
HELD: dict[str, list[Rhythm]] = {
    "theme": [[Hit(0, 3.8, 52)]],
    "answer": [[Hit(0, 1.8, 50)]],
    "theme again": [[Hit(0, 1.9, 52), Hit(2, 1.8, 52)]],
    "solo moves": [[Hit(0, 1.9, 50), Hit(2, 1.8, 50)]],
    "middle": [[Hit(0, 3.9, 56)]],
    "middle higher": [[Hit(0, 1.9, 56), Hit(2, 1.9, 56)]],
    "noon": [[Hit(0, 3.9, 50)]],
    "other hands": [[Hit(0, 0.4, 52), Hit(1.5, 2.2, 54)]],
    "trade": [[Hit(0, 1.8, 50), Hit(2, 1.8, 50)]],
    "last": [[Hit(0, 1.9, 54), Hit(2, 1.8, 54)]],
    "end": [[Hit(0, 3.8, 50)]] * 4 + [[]] * 4,
}
STRUCK_LOWEST, HELD_LOWEST = 53, 50

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
LINE = [
    Hit(0, 0.45, 96),
    Hit(0.75, 0.2, 74),
    Hit(1.5, 0.3, 84),
    Hit(1.75, 0.2, 66),
    Hit(2.5, 0.4, 90),
    Hit(3.25, 0.2, 72),
    Hit(3.5, 0.4, 82),
]
GROOVE: list[Figure] = [
    (LINE, [0, 0, 7, 10, 12, 10, 7]),
    (LINE, [0, 0, 10, 12, 0, 7, LEADING]),
]
FEW: list[Figure] = [
    ([LINE[0], LINE[1], LINE[4]], [0, 0, 7]),
    ([LINE[0], LINE[2], LINE[6]], [0, 12, LEADING]),
]
TWO_CHORDS: Figure = (
    [
        Hit(0, 0.45, 94),
        Hit(0.75, 0.2, 72),
        Hit(1.5, 0.4, 82),
        Hit(2, 0.45, 90),
        Hit(2.75, 0.2, 72),
        Hit(3.5, 0.4, 82),
    ],
    [0, 0, 7, 0, 0, LEADING],
)
WALK: list[Figure] = [
    ([Hit(beat, 0.7, 86 - 6 * (beat % 2)) for beat in range(4)], [0, 4, 7, 10]),
    ([Hit(beat, 0.7, 86 - 6 * (beat % 2)) for beat in range(4)], [0, 12, 7, LEADING]),
]
LONG: list[Figure] = [
    ([Hit(0, 2.3, 84), Hit(2.5, 0.4, 72), Hit(3, 0.9, 78)], [0, 7, 0]),
    ([Hit(0, 2.3, 84), Hit(3, 0.4, 74), Hit(3.5, 0.45, 78)], [0, 7, LEADING]),
]
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + FEW * 2,
    "theme": GROOVE,
    "answer": [*FEW, *FEW, *GROOVE, GROOVE[0], TWO_CHORDS],
    "theme again": [NONE, NONE, *GROOVE, *GROOVE, TWO_CHORDS, TWO_CHORDS],
    "solo": FEW,
    "solo moves": [*WALK, WALK[0], TWO_CHORDS, *WALK, *GROOVE],
    "stops": [(STOP, [0, 0, 0]), NONE] * 3 + [(STOP, [0, 0, 0]), FEW[1]],
    "middle": LONG,
    "middle higher": [
        LONG[1],
        LONG[0],
        LONG[1],
        LONG[1],
        TWO_CHORDS,
        TWO_CHORDS,
        *LONG,
    ],
    "other hands": GROOVE[::-1],
    "trade": [TWO_CHORDS],
    "last": [*GROOVE] * 3 + [GROOVE[0], TWO_CHORDS, *GROOVE, GROOVE[0], TWO_CHORDS],
    "end": [FEW[0], FEW[1], FEW[0], FEW[0]] + [NONE] * 4,
}
LOWEST_BASS = 28

# Drums in sixteenths, see score.steps()
BEAT = {
    "kick": ["x..o...g..x..o..", "x..o......x.x..."],
    "snare": ["....x..g.g..x..g", "....x..g.g..x.g."],
    "hat": ["x.o.x.ogx.o.x.o.", "x.o.x.o.x.ogx.oo"],
}
TAMBOURINE = {"tambourine": ["....o.......o..."]}
DRY_BEAT = {
    "kick": ["x.....o...x.....", "x..o......o....."],
    "rim": ["....x.......x...", "....x.......x..o"],
    "hat": ["o.g.o.g.o.g.o.g.", "o.g.o.g.o.g.o.gg"],
}
HALF_TIME = {
    "kick": ["x.....o.......o.", "x......o........"],
    "rim": ["........x......."],
    "hat": ["o...o.g.o...o.g."],
}
DRUMS: Patterns = {
    "opening": {},
    "theme": BEAT,
    "answer": BEAT | TAMBOURINE,
    "theme again": BEAT
    | {"kick": ["x.....x...x.....", "x..o..x...x....."]}
    | TAMBOURINE,
    "solo": DRY_BEAT,
    "solo moves": BEAT | {"hat": ["x.o.x.o.x.o.x.o."]},
    "stops": {"kick": ["x..xx...........", ""], "hat": ["x...o...o...o..."]},
    "middle": HALF_TIME,
    "middle higher": HALF_TIME
    | {"snare": ["........x......g"], "rim": [""], "tambourine": ["..o...o...o...o."]},
    "noon": {"pedal": ["....o.......o..."]},
    "other hands": BEAT | {"kick": ["x..o..x...x..o..", "x......x..x....."]},
    "trade": BEAT | {"kick": ["x..o..o.x..o..o."]} | TAMBOURINE,
    "last": BEAT | {"tambourine": ["..g.o.g...g.o.g."]},
}
PICK_UP = {"snare": "....x..g.gx.xoxx"}
FILLS: Fills = {
    ("opening", 4): {"hat": "x.o.x.o.x.o.x.o."},
    ("opening", 5): {"hat": "x.o.x.ogx.o.x.o."},
    ("opening", 6): {"hat": "x.o.x.ogx.o.x.o.", "kick": "x.........x....."},
    ("opening", 7): {
        "hat": "x.o.x.o.x.o.....",
        "kick": "x..o......x.....",
        "snare": "....x.....g.o.xx",
    },
    ("theme", 7): {"snare": "....x..g.gx.x..o"},
    ("answer", 7): PICK_UP,
    ("theme again", 7): {"snare": "....x..gx......."},
    ("solo", 7): {"rim": "....x.......x.xx"},
    ("solo moves", 7): PICK_UP,
    ("stops", 5): {
        "snare": "g.gxg.gxg.x.gxxx",
        "kick": "x.....x...x..x..",
        "hat": "x...x...x...x...",
    },
    ("stops", 7): {"rim": "....x.......x...", "hat": "o.g.o.g.o.g....."},
    ("middle higher", 7): {"snare": "........x.......", "tambourine": ""},
    ("noon", 6): {"hat": "o.g.o.g.o.g.o.g.", "kick": "x.........o....."},
    ("noon", 7): {"hat": "x.o.x.o.x.o.....", "kick": "x......", **PICK_UP},
    ("trade", 7): {"snare": "x...x.x.x..gxoxx"},
    ("last", 7): {"snare": "....x..g.gx.x.xx"},
    ("last", 11): PICK_UP,
    ("end", 0): {"kick": "x.........x.....", "hat": "x.o.x.o.x.o.x.o."},
    ("end", 1): {"kick": "x...............", "hat": "o.g.o.g.o.g.o.g."},
    ("end", 2): {"rim": "....o.......o...", "hat": "o...o...o...o..."},
    ("end", 3): {"rim": "....o...o......."},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1974)
    for part, section, bar, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, velocity, touch)
    accompany(score)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """Strokes of the clavinet, held chords of the organ and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in STRUCK:
            rhythm = STRUCK[section][number % len(STRUCK[section])]
            band.chords("clavinet", bar, rhythm, STRUCK_LOWEST)
        if section in HELD:
            rhythm = HELD[section][number % len(HELD[section])]
            band.chords("organ low", bar, rhythm, HELD_LOWEST)
        if section == "stops":
            band.chords("low brass", bar, STRUCK[section][number % 2], HELD_LOWEST)
        if section in BASSES:
            line, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, line, above, LOWEST_BASS)
    band.chords("organ low", 6, [Hit(0, 3.8, 50)], HELD_LOWEST)
    band.chords("organ low", 7, [Hit(0, 3.8, 50)], HELD_LOWEST)


def drum(part: str, kit: int) -> Instrument:
    """A drum of a kit of the soundfont."""
    return Instrument(part, kit, 110, 64, drums=True)


MIX = Mix(
    tracks={
        "organ": Track(
            sampled("organ", PERCUSSIVE_ORGAN),
            -18.3,
            room=0.15,
            low=150,
            high=1500,
            chorus=0.003,
        ),
        "organ low": Track(
            sampled("organ low", ORGAN), -29, room=0.2, low=120, chorus=0.004
        ),
        "clavinet": Track(
            sampled("clavinet", CLAVINET),
            -25.5,
            room=0.1,
            low=140,
            high=7000,
            pan=-0.25,
        ),
        "brass": Track(
            sampled("brass", BRASS), -21.5, room=0.25, low=150, high=5000, pan=0.2
        ),
        "low brass": Track(
            sampled("low brass", TROMBONE), -27, room=0.25, low=110, pan=0.25
        ),
        "bass": Track(sampled("bass", FINGER_BASS), -21.5, low=35),
        "kick": Track(drum("kick", ROOM_KIT), -23, low=35),
        "snare": Track(
            drum("snare", STANDARD_KIT),
            -27.5,
            room=0.2,
            low=120,
            high=8000,
            pan=-0.05,
        ),
        "rim": Track(
            drum("rim", STANDARD_KIT), -31, room=0.2, low=200, high=7000, pan=-0.05
        ),
        "hat": Track(drum("hat", STANDARD_KIT), -37, low=2000, high=9000, pan=0.25),
        "pedal": Track(drum("pedal", STANDARD_KIT), -39, low=2000, high=9000, pan=0.25),
        "tambourine": Track(
            drum("tambourine", STANDARD_KIT), -42, room=0.2, high=9000, pan=-0.3
        ),
    },
    gains=(
        (0, 5.5),
        (6, 4),
        (8, 0),
        (72, 0),
        (72, 3.5),
        (79, 3),
        (80, 0),
        (109, 0),
        (112, -2),
        (113, -4.5),
        (116, -6),
    ),
    room=0.9,
)

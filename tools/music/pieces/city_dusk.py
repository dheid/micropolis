"""The city at dusk "Outbound": A minor and F major, 116 BPM, 132 bars.

Deep house. The offices close and the headlights stand in a long row: the bass gets in
on bar 5 and does not stop before bar 128, mostly on one low A, while the chords float
above it. The kick is soft, and no other drum comes to the front. Bars from 1:

- 1-8 opening: chords of the organ and their echoes, then the bass, then the kick
- 9-16 the groove: the riff of the organ in pieces, strings far above
- 17-24 the theme on the vibraphone, F and F sharp float over the A of the bass
- 25-32 the theme goes on in long falling lines, now the bass moves along
- 33-40 the organ alone in front with its riff
- 41-56 solo of the vibraphone
- 57-64 the theme low on the organ, the bass climbs, the vibraphone answers
- 65-72 F major: a long line of the organ over half the beat
- 73-80 the vibraphone takes it over and leads it back
- 81-92 between the lights: no kick, only bass and strings, the theme in pieces
- 93-100 the last theme with the organ as second voice, the bass walks down
- 101-108 both go on together, the fullest passage
- 109-116 the riff again, the vibraphone in its rests
- 117-124 end: the drums get out one after the other
- 125-132 the bass alone under the last chords, at last it stops, too

The leitmotif, in A minor C D E G, hidden: one note in each bar in the strings in bars
17-20 (disguise 2), the first notes of the solo in bar 41 (4) and backwards, one note in
each bar of the strings, in bars 109-112 (6).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from fm import Envelope, FmVoice, Operator
from palette import BASS, VIBRAPHONE, echo, sampled
from score import Instrument, Score, SoftKeys, Touch
from studio import Mix, Track
from synth import Clap, Hat, Kick

TITLE = "Outbound"
TEMPO = 116
SLOWEST = 88  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.05
PERCUSSIVE_ORGAN, SLOW_STRINGS, DRUM_MACHINE = 17, 49, 25  # programs
KEYS = {"shaker": 70, "rim": 37}

FORM = [
    ("opening", "A9sus|A9sus|Em7|A9sus|Am9|A9sus|Em7|Am7"),
    ("groove", "Am9|Am9|Fmaj9/A|Gadd6/A|Am9|Am9|Fmaj9/A|E7b9"),
    ("theme", "Am9|Am9|Fmaj9/A|Fmaj9/A|D9/A|D9/A|Dm9/A|E7b9"),
    ("goes on", "Fmaj9|G9sus|Em7|A7b9|Dm9|G9|Cmaj9|E7b9"),
    ("riff", "Am9|Gadd6/A|Fmaj9/A|Gadd6/A|Am9|C9|Fmaj9|E7b9"),
    ("solo", "Am9|Am9|Dm9|Dm9|Fmaj9|G9sus|Em7|A7b9"),
    ("solo goes on", "Dm9|G9|Cmaj9|Fmaj9|Bm7b5|E7b9|Am9|E7b9"),
    ("low theme", "Am9/C|Am9/C|Fmaj9|Dm9|D9/F#|D9|Dm9/F|E7b9"),
    ("middle", "Fmaj9|D7b9|Gm9|C9|Am7|D7b9|Gm9|C9sus"),
    ("middle leads back", "Bbmaj9|Bbm6|Am7|D9|Gm9|C9|Fmaj9|Bm7b5 E7b9"),
    (
        "between",
        ("Am9|A9sus|Fmaj9/A|Fmaj9/A|D9/A|D9/A|Dm9/A|Dm9/A|Bbmaj9|Bbmaj9|E9sus|E7b9"),
    ),
    ("last", "Am9|Am9/G|Fmaj9|Fmaj9/E|D9/F#|D9|Dm9/F|E7b9"),
    ("last goes on", "Fmaj9|G9sus|Em7|A7b9|Dm9|G9|Cmaj9|E7b9"),
    ("riff again", "Am9|Gadd6/A|Dm9/A|Am9|Fmaj9|G9sus|Am9|E7b9"),
    ("end", "Am9|Am9|Fmaj9/A|Fmaj9/A|D9/A|D9/A|Dm9/A|E7b9"),
    ("stop", "Am9|Em7/A|Am9|Em7/A|A9sus|Em7|A9sus|A9sus"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 4|r 2 E5 .5 B4 1 r .5
r 4|r 2 D5 .5 A4 1 r .5
r 4|r 2 E5 .5 B4 1 r .5
r 4|r 2.5 B4 .5 C5 .5 D5 .5"""
THEME = """\
r .5 E5 1 B4 .5 C5 1 A4 .5 r .5|r 2.5 A4 .5 B4 .5 C5 .5
r .5 D5 1 A4 .5 C5 1 G4 .5 r .5|r 2.5 F4 .5 G4 .5 A4 .5
r .5 F#5 1 C5 .5 E5 1 D5 .5 r .5|r 1.5 D5 .5 C5 .5 A4 1 r .5
r .5 F5 1 C5 .5 E5 1 D5 .5 r .5|r .5 D5 .5 B4 .5 G#4 1 r 1.5"""
LOW_THEME = """\
r .5 E4 1 B3 .5 C4 1 A3 .5 r .5|r 2.5 A3 .5 B3 .5 C4 .5
r .5 D4 1 A3 .5 C4 1 G3 .5 r .5|r 2.5 F3 .5 G3 .5 A3 .5
r .5 F#4 1 C4 .5 E4 1 D4 .5 r .5|r 1.5 D4 .5 C4 .5 A3 1 r .5
r .5 F4 1 C4 .5 D4 1 A3 .5 r .5|r .5 D4 .5 B3 .5 G#3 1 r 1.5"""
GOES_ON = """\
E5 1.5 D5 .5 C5 1.5 r .5|D5 1.5 C5 .5 A4 1 r 1
D5 1.5 B4 .5 G4 1 r 1|r .5 C#5 .5 E5 .5 C#5 .5 Bb4 1 r 1
F5 1.5 E5 .5 D5 1.5 r .5|E5 1.5 D5 .5 B4 1 r 1
r .5 D5 1 B4 .5 C5 .5 G4 1 r .5|G#4 .5 B4 .5 D5 .5 F5 .5 E5 1 r 1"""
RIFF = """\
A4 .5 C5 .5 r .5 E5 .5 r .5 D5 .5 C5 .5 r .5|r .5 B4 .5 r .5 D5 .5 r 2
A4 .5 C5 .5 r .5 E5 .5 r .5 G5 .5 E5 .5 r .5|r .5 D5 .5 r .5 B4 .5 r 2
A4 .5 C5 .5 r .5 E5 .5 r .5 D5 .5 C5 .5 r .5|r .5 Bb4 .5 r .5 E5 .5 D5 .5 C5 .5 r 1
A4 .5 C5 .5 r .5 F5 .5 r .5 E5 .5 C5 .5 r .5|B4 .5 G#4 .5 r .5 F4 .5 D4 1 r 1"""
PIECES_OF_RIFF = """\
r 4|r .5 C5 .5 r .5 E5 .5 r 2
r 4|r .5 B4 .5 r .5 D5 .5 r 2
r 4|r .5 C5 .5 r .5 E5 .5 r .5 D5 .5 C5 .5 r .5
r 4|B4 .5 G#4 .5 r .5 F4 .5 D4 1 r 1"""
SOLO = """\
r .5 C4 .5 D4 .5 E4 .5 G4 .5 B4 .5 C5 .5 E5 .5|D5 1 r 1 B4 .5 C5 .5 A4 1
r 1 F5 .5 E5 .5 r .5 C5 .5 D5 .5 A4 .5|r .5 F4 .5 E4 .5 A4 1 C5 .5 G4 .5 r .5
E5 1.5 C5 .5 r .5 G4 .5 A4 .5 C5 .5|D5 .5 r .5 F5 .5 D5 .5 C5 1 r 1
r .5 B4 .5 D5 .5 E5 1 D5 .5 B4 .5 G4 .5|C#5 .5 r .5 E4 .5 G4 .5 Bb4 1 r 1"""
SOLO_GOES_ON = """\
A4 .25 C5 .25 E5 1 F5 .5 r .5 E5 .5 C5 .5 A4 .5|B4 1 r 1 A4 .5 B4 .5 D5 .5 F5 .5
E5 .5 D5 .5 B4 .5 G4 .5 r 2|r .5 A4 .5 C5 1 E5 .5 G4 .5 A4 .5 r .5
F5 1 D5 .5 B4 .5 r .5 A4 .5 B4 .5 D5 .5|G#4 1.5 F4 .5 D4 .5 r 1.5
r 1 E5 .5 C5 .5 B4 .5 r .5 G4 .5 A4 .5|r .5 D5 .5 B4 1 G#4 .5 r 1.5"""
ANSWERS = """\
r 4|E5 .5 r .5 C5 .5 B4 .5 r 2
r 4|D5 .5 r .5 C5 .5 A4 .5 r 2
r 4|E5 .5 r .5 F#5 .5 C5 .5 r 2
r 4|r 2.5 F5 .5 D5 .5 B4 .5"""
MIDDLE = """\
C5 2 A4 1 G4 1|F#4 1.5 A4 .5 Eb5 1 r 1
D5 2 Bb4 1 A4 1|G4 1.5 Bb4 .5 E4 1 r 1
E5 2 C5 1 G4 1|A4 1.5 C5 .5 F#4 1 r 1
Bb4 1 D5 1 F5 1 D5 1|C5 2.5 r 1.5"""
LEADS_BACK = """\
D5 1 F5 1 C5 1.5 r .5|Db5 1.5 Bb4 .5 G4 1 r 1
C5 1 E5 1 G4 1.5 r .5|F#5 1.5 E5 .5 C5 1 r 1
Bb4 1 D5 1 F5 1.5 r .5|E5 1.5 D5 .5 Bb4 1 r 1
A4 1 C5 1 E5 1 D5 1|D5 1 B4 1 G#4 1.5 r .5"""
BETWEEN = """\
r 4|r .5 E5 1 B4 1 r 1.5
r 4|r .5 D5 1 A4 1 r 1.5
r 4|r .5 F#5 1 C5 1 r 1.5
r 4|r .5 F5 1 C5 1 r 1.5
D5 2 A4 1 F4 1|r 1 F4 1 A4 1 D5 1
B4 2.5 r 1.5|r 1.5 G#4 .5 B4 .5 D5 .5 F5 .5 r .5"""
SECOND_VOICE = """\
r .5 C5 1 G4 .5 A4 1 E4 .5 r .5|r 2.5 E4 .5 G4 .5 A4 .5
r .5 A4 1 E4 .5 G4 1 E4 .5 r .5|r 2.5 C4 .5 E4 .5 F4 .5
r .5 D5 1 A4 .5 C5 1 A4 .5 r .5|r 1.5 A4 .5 F#4 .5 E4 1 r .5
r .5 D5 1 A4 .5 C5 1 A4 .5 r .5|r .5 B4 .5 G#4 .5 D4 1 r 1.5"""
SECOND_GOES_ON = """\
C5 1.5 A4 .5 A4 1.5 r .5|A4 1.5 F4 .5 F4 1 r 1
B4 1.5 G4 .5 E4 1 r 1|r .5 A4 .5 C#5 .5 A4 .5 G4 1 r 1
D5 1.5 C5 .5 A4 1.5 r .5|B4 1.5 B4 .5 F4 1 r 1
r .5 B4 1 G4 .5 E4 .5 E4 1 r .5|E4 .5 G#4 .5 B4 .5 D5 .5 B4 1 r 1"""
RIFF_AGAIN = """\
A4 .5 C5 .5 r .5 E5 .5 r .5 D5 .5 C5 .5 r .5|r .5 B4 .5 r .5 D5 .5 r 2
A4 .5 C5 .5 r .5 E5 .5 r .5 F5 .5 E5 .5 r .5|r .5 D5 .5 r .5 C5 .5 r 2
A4 .5 C5 .5 r .5 E5 .5 r .5 D5 .5 C5 .5 r .5|r .5 C5 .5 r .5 F5 .5 D5 .5 C5 .5 r 1
A4 .5 C5 .5 r .5 E5 .5 r .5 G5 .5 E5 .5 r .5|B4 .5 G#4 .5 r .5 F4 .5 D4 1 r 1"""
IN_ITS_RESTS = """\
r 4|r 2.5 E5 .5 D5 .5 B4 .5
r 4|r 2.5 E5 .5 C5 .5 B4 .5
r 4|r 3 D5 .5 A4 .5
r 4|r 2.5 D5 .5 F5 .5 E5 .5"""
END = """\
r .5 E5 1 B4 .5 C5 1 A4 .5 r .5|r 4
r .5 D5 1 A4 .5 C5 1 G4 .5 r .5|r 4
r .5 F#5 1 C5 .5 E5 1 D5 .5 r .5|r 4
r .5 F5 1 C5 .5 E5 1 D5 .5 r .5|r .5 D5 .5 B4 .5 G#4 1 r 1.5"""
STOP = """\
r .5 E5 1 B4 .5 C5 1 A4 .5 r .5|r 4
r .5 E5 1 B4 .5 A4 1.5 r .5|r 4
r .5 E5 1 B4 .5 D5 1 A4 .5 r .5|r 4
r .5 E5 1 B4 1 r 1.5|A4 4"""
LEADS = {
    "opening": OPENING,
    "groove": PIECES_OF_RIFF,
    "theme": THEME,
    "goes on": GOES_ON,
    "riff": RIFF,
    "solo": SOLO,
    "solo goes on": SOLO_GOES_ON,
    "low theme": LOW_THEME,
    "middle": MIDDLE,
    "middle leads back": LEADS_BACK,
    "between": BETWEEN,
    "last": THEME,
    "last goes on": GOES_ON,
    "riff again": RIFF_AGAIN,
    "end": END,
    "stop": STOP,
}

STRUCK = Touch(1.25, 3, 0.02, 0.007)
SOLOIST = Touch(1.1, 4, 0.03, 0.008)
KEYED = Touch(0.75, 2, 0, 0.005)
DRAWN = Touch(0.98, 0, 0, 0.007)
# the slow strings speak late, so they begin early
BOWED = Touch(1.05, 1, -0.3, 0.012)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("answers", "opening", OPENING, 52, STRUCK),
    ("inner strings", "opening", "A3 4|A3 4|B3 4|A3 3 r 1", 56, BOWED),
    ("organ", "groove", PIECES_OF_RIFF, 66, KEYED),
    ("vibraphone", "theme", THEME, 56, STRUCK),
    ("inner strings", "theme", "C4 4|D4 4|E4 4|G4 3 r 1", 60, BOWED),
    ("vibraphone", "goes on", GOES_ON, 57, STRUCK),
    ("organ", "riff", RIFF, 74, KEYED),
    ("vibraphone", "solo", SOLO, 58, SOLOIST),
    ("vibraphone", "solo goes on", SOLO_GOES_ON, 60, SOLOIST),
    ("organ", "low theme", LOW_THEME, 80, DRAWN),
    ("answers", "low theme", ANSWERS, 54, STRUCK),
    ("organ", "middle", MIDDLE, 76, DRAWN),
    ("vibraphone", "middle leads back", LEADS_BACK, 57, STRUCK),
    (
        "inner strings",
        "middle leads back",
        "F4 4|Db4 4|E4 4|C4 4|Bb3 4|D4 4|C4 4|A3 2 B3 2",
        62,
        BOWED,
    ),
    ("vibraphone", "between", BETWEEN, 52, STRUCK),
    ("vibraphone", "last", THEME, 59, STRUCK),
    ("second organ", "last", SECOND_VOICE, 72, DRAWN),
    ("vibraphone", "last goes on", GOES_ON, 60, STRUCK),
    ("second organ", "last goes on", SECOND_GOES_ON, 74, DRAWN),
    ("organ", "riff again", RIFF_AGAIN, 74, KEYED),
    ("answers", "riff again", IN_ITS_RESTS, 54, STRUCK),
    ("inner strings", "riff again", "G4 4|E4 4|D4 4|C4 3 r 1", 60, BOWED),
    ("vibraphone", "end", END, 55, STRUCK),
    ("vibraphone", "stop", STOP, 51, STRUCK),
]
# The vibraphone of the soundfont has no overtones, so an FM voice adds the partial two
# octaves above the note, which the bars of a real one have
BARS = {"vibraphone": "bars", "answers": "bars"}
# Its samples from E4 to F#4 are 4 dB softer than their neighbors, high ones 2 dB
SOFT_KEYS = (SoftKeys(64, 66, 1.25), SoftKeys(75, 78, 1.12))

# The organ strikes chords between the kicks, by section, for bars that come in turn
Rhythm = list[Hit]
FLOATING: list[Rhythm] = [
    [Hit(0.75, 0.3, 74), Hit(1.5, 0.45, 80), Hit(3.25, 0.3, 70)],
    [Hit(0.5, 0.3, 72), Hit(1.75, 0.3, 74), Hit(2.5, 0.6, 80)],
]
PUSHING: list[Rhythm] = [
    [Hit(0.5, 0.25, 76), Hit(1.25, 0.25, 68), Hit(2.75, 0.5, 80)],
    [Hit(0.5, 0.25, 76), Hit(2, 0.25, 66), Hit(2.75, 0.25, 78), Hit(3.5, 0.25, 72)],
]
CALLING: list[Rhythm] = [[Hit(0, 0.4, 78), Hit(0.75, 0.3, 68)], [Hit(1.5, 0.4, 72)]]
CHORDS: dict[str, list[Rhythm]] = {
    "opening": [*CALLING, *CALLING, FLOATING[0], *CALLING[1:], *FLOATING],
    "groove": FLOATING,
    "theme": FLOATING,
    "goes on": PUSHING,
    "solo": FLOATING,
    "solo goes on": PUSHING,
    "middle leads back": [[Hit(0.5, 0.6, 72), Hit(2.5, 0.6, 68)]],
    "between": [[]] * 8 + [CALLING[0], CALLING[0], FLOATING[0], PUSHING[1]],
    "last": FLOATING,
    "last goes on": PUSHING,
    "end": [*FLOATING] * 3 + [CALLING[0], CALLING[0]],
    "stop": [CALLING[0], [], CALLING[0], [], CALLING[0], CALLING[1], CALLING[0], []],
}
# The strings hold every chord: velocities by section
HELD = {
    "opening": 50,
    "groove": 52,
    "goes on": 54,
    "riff": 50,
    "solo goes on": 52,
    "low theme": 52,
    "middle": 58,
    "between": 62,
    "last": 56,
    "last goes on": 60,
    "end": 54,
    "stop": 54,
}
LOWEST_CHORD = 55
FAR_ABOVE = 12  # semitones, where the strings float over the chords
FLOATS = {"opening", "groove", "between", "stop"}

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
ROW: list[Figure] = [
    (
        [
            Hit(0, 0.5, 92),
            Hit(0.75, 0.3, 74),
            Hit(1.5, 0.45, 86),
            Hit(2.5, 0.45, 84),
            Hit(3.25, 0.2, 70),
            Hit(3.5, 0.4, 82),
        ],
        [0, 0, 0, 7, 0, 0],
    ),
    (
        [
            Hit(0, 0.5, 92),
            Hit(0.75, 0.3, 74),
            Hit(1.5, 0.45, 86),
            Hit(2.25, 0.2, 72),
            Hit(2.5, 0.45, 84),
            Hit(3.5, 0.4, 82),
        ],
        [0, 0, 0, 0, 10, 7],
    ),
]
MOVING: list[Figure] = [
    (
        [
            Hit(0, 0.6, 92),
            Hit(0.75, 0.6, 80),
            Hit(1.5, 0.45, 84),
            Hit(2.5, 0.45, 84),
            Hit(3, 0.4, 78),
            Hit(3.5, 0.4, 82),
        ],
        [0, 0, 7, 0, 7, LEADING],
    ),
]
OFF_BEAT: list[Figure] = [
    ([Hit(beat + 0.5, 0.4, 90 - 6 * (beat % 2)) for beat in range(4)], [0, 0, 12, 0]),
    (
        [Hit(beat + 0.5, 0.4, 90 - 6 * (beat % 2)) for beat in range(4)],
        [0, 7, 12, 7],
    ),
]
SLOWER: list[Figure] = [
    ([Hit(0, 1.3, 90), Hit(1.5, 0.9, 80), Hit(2.5, 1.2, 84)], [0, 0, 7]),
    ([Hit(0, 1.3, 90), Hit(1.5, 0.9, 80), Hit(3, 0.8, 82)], [0, 7, LEADING]),
]
TWO_CHORDS: Figure = (
    [Hit(0, 1.3, 90), Hit(1.5, 0.45, 80), Hit(2, 0.9, 86), Hit(3, 0.8, 78)],
    [0, 7, 0, 0],
)
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + ROW * 2,
    "groove": ROW,
    "theme": ROW,
    "goes on": MOVING,
    "riff": OFF_BEAT,
    "solo": ROW,
    "solo goes on": MOVING,
    "low theme": MOVING,
    "middle": SLOWER,
    "middle leads back": [*SLOWER] * 3 + [SLOWER[0], TWO_CHORDS],
    "between": ROW,
    "last": MOVING,
    "last goes on": MOVING,
    "riff again": OFF_BEAT,
    "end": ROW,
    "stop": [*ROW, ROW[0], ([Hit(0, 0.5, 86), Hit(0.75, 1.5, 74)], [0, 0])]
    + [NONE] * 4,
}
LOWEST_BASS = 33

# Drums in sixteenths, see score.steps()
FOUR = ["x...x...x...x...", "x...x...x...x..g"]
BEAT = {
    "kick": FOUR,
    "clap": ["....o.......o..."],
    "hat": ["..o...o...o...o.", "..o...o...o...oo"],
    "shaker": ["g.ogg.ogg.ogg.og"],
}
FULL = BEAT | {
    "shaker": ["gooxgooxgooxgoox"],
    "rim": ["...o......o.....", "...o..o......o.."],
}
HALF = {
    "kick": ["x.........o.....", "x.....o...o....."],
    "clap": ["........o......."],
    "shaker": ["g.o.g.o.g.o.g.o."],
}
DRUMS: Patterns = {
    "groove": BEAT | {"clap": [""]},
    "theme": BEAT,
    "goes on": FULL,
    "riff": BEAT | {"rim": ["..o..o....o..o..", "..o..o..o......."]},
    "solo": BEAT | {"clap": [""], "rim": ["....o.......o..."]},
    "solo goes on": FULL,
    "low theme": BEAT,
    "middle": HALF,
    "middle leads back": HALF | {"hat": ["..o...o...o...o."]},
    "last": FULL,
    "last goes on": FULL,
    "riff again": BEAT | {"rim": ["..o..o....o..o..", "..o..o..o......."]},
    "end": {
        "kick": [FOUR[0]] * 4 + ["o...o...o...o..."] * 3 + ["o...o..."],
        "clap": ["....o.......o..."] * 2 + [""] * 6,
        "hat": ["..o...o...o...o."] * 4 + [""] * 4,
        "shaker": ["g.ogg.ogg.ogg.og"] * 6 + ["g.o.g.o.g.o.g.o.", "g...g..."],
    },
}
STOPS = {"kick": "x...x...x.......", "hat": "..o...o...o....."}
FILLS: Fills = {
    ("opening", 6): {"kick": "o...o...o...o..."},
    ("opening", 7): {"kick": "o...o...o...o...", "shaker": "g.ogg.ogg.ogg.og"},
    ("theme", 7): STOPS,
    ("goes on", 7): {"kick": "x...x...x..x...."},
    ("riff", 7): STOPS,
    ("solo", 7): {"kick": "x...x...x..x...."},
    ("solo goes on", 7): STOPS | {"rim": "..o..o.........."},
    ("low theme", 7): {"kick": "x...x...x.......", "clap": "....o..........."},
    ("middle leads back", 7): {"kick": "x.......x.......", "clap": ""},
    ("between", 8): {"shaker": "g...g...g...g..."},
    ("between", 9): {"shaker": "g.o.g.o.g.o.g.o."},
    ("between", 10): {"shaker": "g.ogg.ogg.ogg.og", "hat": "..o...o...o...o."},
    ("between", 11): {"shaker": "g.ogg.ogg.o.....", "hat": "..o...o...o....."},
    ("last", 7): STOPS,
    ("last goes on", 7): {"kick": "x...x...x..x...."},
    ("riff again", 7): STOPS,
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1987)
    for part in BARS:
        score.strike_harder(part, SOFT_KEYS)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
        if part in BARS:
            score.line(BARS[part], score.sections[section], text, velocity, touch)
    accompany(score)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The chords of the organ and the strings, and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in CHORDS:
            rhythm = CHORDS[section][number % len(CHORDS[section])]
            band.chords("chords", bar, rhythm, LOWEST_CHORD)
        if section in HELD:
            bottom = LOWEST_CHORD + (FAR_ABOVE if section in FLOATS else 0)
            band.chords("strings", bar, [Hit(0, 3.95, HELD[section])], bottom, 0)
        if section in BASSES:
            line, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, line, above, LOWEST_BASS)


def organ(part: str, level: float, pan: float, high: float) -> Track:
    """The organ behind a filter, with its echoes."""
    return Track(
        sampled(part, PERCUSSIVE_ORGAN),
        level,
        room=0.25,
        duck=0.25,
        low=160,
        high=high,
        pan=pan,
        width=0.7,
        chorus=0.003,
        echo=echo(TEMPO, 0.45, 0.25),
    )


def bars(sound: Instrument | FmVoice, level: float, pan: float) -> Track:
    """The vibraphone, or the partial that its samples lack."""
    ringing = echo(TEMPO, 0.35, 0.22)
    return Track(sound, level, room=0.35, low=170, pan=pan, width=0.6, echo=ringing)


def bowed(part: str, level: float, pan: float, high: float) -> Track:
    """The slow strings, which make way for the kick."""
    sound = sampled(part, SLOW_STRINGS)
    return Track(sound, level, room=0.5, duck=0.35, low=200, high=high, pan=pan)


def machine(part: str, level: float, high: float, pan: float) -> Track:
    """A drum of the drum machine of the soundfont."""
    sound = Instrument(part, DRUM_MACHINE, 110, 64, drums=True)
    return Track(sound, level, room=0.2, low=300, high=high, pan=pan)


PARTIAL = FmVoice(Operator(4, 1, Envelope(0.003, 0.18, 0.12, 0.2)), Operator(1, 0))
ROUND_BASS = BASS._replace(cutoff=420, sweep=1.6, release=0.09)
MIX = Mix(
    tracks={
        "vibraphone": bars(sampled("vibraphone", VIBRAPHONE), -18, 0.05),
        "answers": bars(sampled("answers", VIBRAPHONE), -21.5, 0.25),
        "bars": bars(PARTIAL, -26.5, 0.08),
        "organ": organ("organ", -19, -0.05, 1900),
        "second organ": organ("second organ", -22, -0.2, 1600),
        "chords": organ("chords", -26, -0.2, 1100),
        "strings": bowed("strings", -28.5, 0.1, 2800),
        "inner strings": bowed("inner strings", -25.5, 0.2, 2500),
        "bass": Track(ROUND_BASS, -21, duck=0.4, low=35, width=0.2),
        "kick": Track(Kick(0.25, 0.15), -23),
        "clap": Track(Clap(highest=4200), -33, room=0.35, low=500),
        "hat": Track(Hat(0.03, 9500), -36.5, low=4000, pan=0.18),
        "shaker": machine("shaker", -38, 8500, -0.22),
        "rim": machine("rim", -36, 4000, 0.25),
    },
    gains=(
        (0, 1.5),
        (8, 0),
        (92, 0),
        (100, 0.5),
        (108, 0.5),
        (112, 0),
        (124, 0),
        (128, -1.5),
        (132, -4),
    ),
    room=1.8,
    ring=3,
)

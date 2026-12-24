"""The capital by night "Alternate Side": A minor and C major, 64 BPM, 72 bars.

A slow chamber tango for cello, piano, strings and contrabass, without drums. The
avenues are empty, and two street sweepers work on opposite sides: the cello is one of
them, the piano the other, and the strings are their brooms, a stroke that swells on
the left and one that answers on the right. Bars from 1:

- 1-4 opening: the brooms, the piano has the rhythm of the tango in its left hand
- 5-12 the theme on the cello: three steps up, a long note and a sigh
- 13-20 the piano on the other side, over a bass that falls by semitones
- 21-28 the corner: short calls from side to side, off the beat
- 29-36 C major: a song of the cello over broken chords
- 37-44 the piano takes it over, through A flat and F minor
- 45-52 they sit down for a while: the piano nearly alone, low and high notes
- 53-60 the theme again, now both share every phrase
- 61-64 side by side in thirds
- 65-72 end: each says the first steps once more, the brooms go on

The leitmotif, in A minor C D E G, hidden: one note in each bar of the inner strings in
bars 5-8 (disguise 2) and divided between the low and the high piano in bars 49-50 (8).
"""

from arrange import LEADING, Band, Hit, voicing
from bending import slide_bass
from palette import sampled
from score import BEATS, EXPRESSION, Score, SoftKeys, Stroke, Touch
from studio import Mix, Track

TITLE = "Alternate Side"
TEMPO = 64
SLOWEST = 48  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
PIANO, CELLO, CONTRABASS, SLOW_STRINGS = 0, 42, 43, 49  # programs

FORM = [
    ("opening", "A9sus|Gadd6|Em7|E7"),
    ("theme", "Am7|Dm6|E7|Am7|Dm9|G9|Cmaj7|Bm7b5 E7"),
    ("other side", "Am7|Am7/G|F#m7b5|Fmaj7|Em7|Ebmaj7|Dm7|E7"),
    ("corner", "Am7 E7|Am7 Dm7|Bm7b5 E7|Am7|Dm7 G9|Cmaj7 A7|Bm7b5 E7|Am7 G9sus"),
    ("song", "Cadd6|Em7/B|Am7|Fmaj7|Dm7|G9sus|Cadd6/E|Ebmaj7"),
    ("song goes on", "Abmaj7|Ebmaj7/G|Fm7|Cadd6/E|Dm7|Am7/C|Bm7b5|E7"),
    ("rest", "Am7|Am7|Fmaj7|Fmaj7|Cadd6/G|Cadd6/G|Dm7|E7"),
    ("both", "Am7|Dm6|E7|Am7|Dm9|G9|Cmaj7|Bm7b5 E7"),
    ("side by side", "Dm7|Am7/C|Bm7b5 E7|Am7"),
    ("end", "Am7|Fmaj7|Dm7|E7|Am7|Gadd6|Em7|A9sus"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
r .5 E3 .5 A3 .5 B3 .5 C4 1.5 B3 .5|A3 1.5 F3 .5 D3 1 r 1
r .5 E3 .5 G#3 .5 B3 .5 D4 1.5 C4 .5|B3 1 A3 1.5 r 1.5
r .5 A3 .5 D4 .5 E4 .5 F4 1.5 E4 .5|D4 1.5 B3 .5 G3 1 r 1
E4 1 D4 .5 C4 .5 B3 1 G3 1|A3 1 F3 1 E3 1 r 1"""
OTHER_SIDE = """\
r .5 E4 .5 A4 .5 B4 .5 C5 1.5 B4 .5|A4 1 G4 .5 E4 .5 C4 1 r 1
r .5 A4 .5 C5 .5 E5 .5 F#5 1.5 E5 .5|C5 1.5 A4 .5 F4 1 r 1
r .5 G4 .5 B4 .5 D5 .5 E5 1.5 D5 .5|Bb4 1.5 G4 .5 Eb4 1 r 1
F4 .5 A4 .5 C5 1 D5 1 A4 1|G#4 1.5 B4 .5 E4 1 r 1"""
OTHER_SIDE_CELLO = """\
E3 3 G3 1|C4 3 r 1|A3 3 C4 1|A3 3 r 1
G3 3 B3 1|G3 3 r 1|F3 2 A3 2|B3 2 G#3 1 r 1"""
CORNER = """\
E3 .5 A3 1 G#3 .5 B3 1 r 1|r 4
D4 .5 F4 1 D4 .5 B3 .5 G#3 .5 r 1|r 4
F3 .5 A3 1 F3 .5 B3 1 r 1|r 4
D4 1 B3 .5 A3 .5 G#3 1 E3 1|r 2 A3 1 B3 1"""
CORNER_PIANO = """\
r 4|A4 .5 C5 1 A4 .5 F4 1 r 1
r 4|C5 .5 E5 1 C5 .5 B4 .5 A4 .5 r 1
r 4|G4 .5 B4 1 G4 .5 C#5 1 r 1
r 4|A4 1.5 E4 .5 r 2"""
SONG = """\
E4 2.5 D4 .5 C4 1|B3 3 r 1
C4 1 E4 1 G4 1.5 E4 .5|F4 2 C4 1 r 1
F4 2 E4 1 D4 1|C4 1.5 A3 .5 D4 1 r 1
E4 2 D4 .5 C4 .5 G3 1|Bb3 3 r 1"""
SONG_PIANO = """\
C5 2.5 Bb4 .5 Ab4 1|G4 3 r 1
Ab4 1 C5 1 Eb5 1.5 C5 .5|E5 2 D5 1 r 1
F5 2 E5 .5 D5 .5 A4 1|C5 1.5 B4 .5 G4 1 r 1
A4 1 B4 1 F5 1.5 D5 .5|B4 2 G#4 1 r 1"""
SONG_CELLO = """\
Eb3 4|G3 3 r 1|F3 4|G3 3 r 1
A3 2 F3 2|E3 3 r 1|F3 2 A3 2|G#3 2 E3 1 r 1"""
INNER_STRINGS = "C4 1.5 r 2.5|D4 4|E4 4|G4 3 r 1"
REST = """\
r 1 C5 1 B4 2|r 2 E4 1 A4 1
r 1 C5 1 A4 2|r 4
r 4|r 4
r 1 F4 1 A4 1 C5 1|B4 1.5 A4 .5 G#4 1 r 1"""
BOTH_PIANO = """\
r 4|r 2.5 A4 .5 D5 .5 F5 .5
E5 1 r 3|r 2.5 E4 .5 A4 .5 C5 .5
D5 1 r 3|r 2.5 B4 .5 D5 .5 F5 .5
r 2.5 B4 .5 D5 .5 E5 .5|C5 1 A4 1 G#4 1 r 1"""
SIDE_BY_SIDE = """\
F4 1.5 E4 .5 D4 1 A3 1|E4 1.5 D4 .5 C4 1 G3 1
D4 1 B3 1 G#3 1 B3 1|A3 3 r 1"""
SIDE_BY_SIDE_PIANO = """\
A4 1.5 G4 .5 F4 1 D4 1|G4 1.5 F4 .5 E4 1 C4 1
F4 1 D4 1 E4 1 D4 1|C4 1 E4 1 A4 1 r 1"""
END = """\
r .5 E3 .5 A3 .5 B3 .5 C4 1.5 B3 .5|A3 2.5 r 1.5
r 4|r 4
r .5 E3 .5 A3 .5 B3 .5 E4 2|r 4
G3 1.5 B3 .5 E3 2|r 4"""
END_PIANO = """\
r 4|r 4
r .5 A4 .5 D5 .5 E5 .5 F5 1.5 E5 .5|D5 1.5 B4 .5 G#4 1 r 1
r 4|r 1 D5 1 G4 1 B4 1
r 4|r 4"""
LEADS = {
    "theme": THEME,
    "other side": OTHER_SIDE,
    "corner": CORNER,
    "song": SONG,
    "song goes on": SONG_PIANO,
    "rest": REST,
    "both": THEME,
    "side by side": SIDE_BY_SIDE,
    "end": END,
}

# The cello speaks late, so it begins early
BOWED = Touch(1.02, 2, -0.12, 0.012)
SHORT = Touch(0.75, 3, -0.06, 0.01)
STILL = Touch(1.03, 1, -0.2, 0.012)
PLAYED_FREELY = Touch(0.98, 3, 0.02, 0.012)
RINGING = Touch(1.6, 1, 0, 0.012)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("cello", "theme", THEME, 72, BOWED),
    (
        "inner strings",
        "theme",
        INNER_STRINGS,
        58,
        STILL,
    ),
    ("piano", "other side", OTHER_SIDE, 72, PLAYED_FREELY),
    ("low cello", "other side", OTHER_SIDE_CELLO, 60, STILL),
    ("cello", "corner", CORNER, 84, SHORT),
    ("piano", "corner", CORNER_PIANO, 72, PLAYED_FREELY),
    ("cello", "song", SONG, 76, BOWED),
    ("piano", "song goes on", SONG_PIANO, 74, PLAYED_FREELY),
    ("low cello", "song goes on", SONG_CELLO, 60, STILL),
    ("piano", "rest", REST, 62, PLAYED_FREELY),
    ("left", "rest", "r 4|r 4|r 4|r 4|C3 1 D3 3|r 4|r 4|r 4", 84, RINGING),
    ("drops", "rest", "r 4|r 4|r 4|r 4|r 4|E5 1 G5 3|r 4|r 4", 68, RINGING),
    ("cello", "both", THEME, 78, BOWED),
    ("piano", "both", BOTH_PIANO, 74, PLAYED_FREELY),
    ("cello", "side by side", SIDE_BY_SIDE, 78, BOWED),
    ("piano", "side by side", SIDE_BY_SIDE_PIANO, 78, PLAYED_FREELY),
    ("cello", "end", END, 66, BOWED),
    ("piano", "end", END_PIANO, 62, PLAYED_FREELY),
    ("low cello", "end", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|A2 4", 56, STILL),
    ("left", "end", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|E3 4", 52, RINGING),
    ("left", "end", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|A3 4", 52, RINGING),
    ("drops", "end", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|r 1 D5 3", 50, RINGING),
]
# The samples of cello, contrabass and piano are uneven
CELLO_KEYS = (
    SoftKeys(52, 54, 0.85),
    SoftKeys(55, 57, 1.1),
    SoftKeys(61, 63, 1.22),
    SoftKeys(67, 69, 1.15),
)
PIANO_KEYS = (SoftKeys(63, 66, 1.3), SoftKeys(71, 74, 1.1), SoftKeys(75, 84, 1.18))
EVEN = {
    "cello": CELLO_KEYS,
    "low cello": CELLO_KEYS,
    "bass": (SoftKeys(33, 35, 1.2), SoftKeys(45, 48, 1.3)),
    "piano": PIANO_KEYS,
    "left": PIANO_KEYS,
}

Rhythm = list[Hit]
# The left hand of the piano, by section, for bars that come in turn
MARKED: Rhythm = [Hit(1, 0.45, 48), Hit(3, 0.45, 50)]
SYNCOPES: Rhythm = [Hit(0.5, 0.9, 52), Hit(2.5, 0.8, 52)]
LEFT: dict[str, list[Rhythm]] = {
    "theme": [[]] * 4 + [MARKED] * 4,
    "other side": [MARKED, [Hit(1, 0.45, 48), Hit(2.5, 1.2, 50)]],
    "corner": [SYNCOPES],
    "song goes on": [[Hit(0.5, 1.4, 46), Hit(2.5, 1.2, 46)]],
    "both": [MARKED, SYNCOPES],
    "side by side": [MARKED],
    "end": [MARKED, MARKED, MARKED, [Hit(1, 0.45, 44)]] + [[]] * 4,
}
LOWEST_CHORD = 52
BROKEN = ["0---1---2---3---", "0---2---1---3---"]  # see Band.gears()
LOWEST_BROKEN, RINGS = 52, 1.4  # beats

# The brooms: how long a stroke is, its velocity, and whether both sides share a bar
Broom = tuple[float, float, bool]
BROOMS: dict[str, Broom] = {
    "opening": (2.0, 60, True),
    "theme": (3.2, 52, False),
    "other side": (3.2, 52, False),
    "corner": (1.6, 58, True),
    "song": (3.6, 56, False),
    "song goes on": (3.6, 54, False),
    "rest": (3.4, 40, False),
    "both": (3.4, 60, False),
    "side by side": (2.0, 62, True),
    "end": (2.0, 52, True),
}
LOWEST_BROOM = 55
SIDES = ("left broom", "right broom")
EARLY = 0.2  # beats, as the strings speak late
MELODIES = ("cello", "piano", "low cello", "inner strings")
HEARD = 0.4  # beats, from which on a semitone between two parts would be heard
# How a stroke swells and fades: (place in the stroke, expression)
STROKE = (
    (0, 56),
    (0.15, 70),
    (0.3, 86),
    (0.45, 102),
    (0.6, 116),
    (0.75, 108),
    (0.9, 88),
)

# The contrabass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
HABANERA: Figure = (
    [Hit(0, 1.4, 80), Hit(1.5, 0.45, 64), Hit(2, 0.9, 74), Hit(3, 0.8, 66)],
    [0, 7, 12, 7],
)
LEANING: Figure = ([Hit(0, 1.8, 80), Hit(2, 0.9, 70), Hit(3, 0.9, 68)], [0, 7, LEADING])
EACH_HALF: Figure = ([Hit(0, 1.4, 80), Hit(2, 1.4, 74)], [0, 0])
LONG: Figure = ([Hit(0, 3.6, 72)], [0])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE, NONE, NONE, LONG],
    "theme": [LONG, LONG, LONG, LEANING, HABANERA, LEANING, HABANERA, EACH_HALF],
    "other side": [LEANING],
    "corner": [EACH_HALF],
    "song": [LONG, LEANING],
    "song goes on": [LEANING],
    "rest": [NONE] * 6 + [LONG, LONG],
    "both": [HABANERA, LEANING, HABANERA, LEANING] * 2,
    "side by side": [LEANING, LEANING, EACH_HALF, LONG],
    "end": [LEANING, LONG, LEANING, LONG] + [NONE] * 4,
}
LOWEST_BASS = 28
SLIDING = 3  # every third long note of the contrabass begins below and slides up


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0.02, seed=1917)
    for part, keys in EVEN.items():
        score.strike_harder(part, keys)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    accompany(score)
    slide_bass(score, "bass", SLIDING)
    return score


def accompany(score: Score) -> None:
    """The left hand, the brooms and the contrabass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in LEFT:
            rhythm = LEFT[section][number % len(LEFT[section])]
            band.chords("left", bar, rhythm, LOWEST_CHORD, 0.012)
        if section == "song":
            pattern = BROKEN[number % len(BROKEN)]
            band.gears("broken", bar, pattern, LOWEST_BROKEN, RINGS)
        if bar < len(score.bars) - 1:
            _sweep(score, bar, BROOMS[section])
        line, above = BASSES[section][number % len(BASSES[section])]
        band.bass(bar, line, above, LOWEST_BASS)
    _tread(score)


def _sweep(score: Score, bar: int, broom: Broom) -> None:
    """The strokes of the brooms in a bar, without tones that rub against a melody."""
    length, velocity, shared = broom
    chords = score.chords(bar)
    shared = shared or len(chords) > 1
    strokes = [(SIDES[0], 0), (SIDES[1], 2)] if shared else [(SIDES[bar % 2], 0)]
    for side, beat in strokes:
        tones = next(
            tones for _, tones, start, held in chords if start <= beat < start + held
        )
        lasts = min(length, BEATS / len(strokes))
        at = bar * BEATS + beat
        kept = [tone for tone in tones if tone not in _rubbing(score, at, lasts)]
        for note in voicing(kept, LOWEST_BROOM, None):
            score.note(side, Stroke(max(0, at - EARLY), lasts, note, velocity), 0.02)
        for place, level in STROKE:
            moment = score.seconds(at + place * lasts)
            score.control(side, moment, EXPRESSION, level)


def _rubbing(score: Score, at: float, length: float) -> set[int]:
    """The tones a semitone beside a melody that is heard with a stroke."""
    return {
        (number + side) % 12
        for part, start, held, number in score.written()
        if part in MELODIES and held >= HEARD
        if start + HEARD <= at + length and start + held >= at + HEARD
        for side in (-1, 1)
    }


OPENING_STEPS = "A2 1.5 E3 .5 A3 1 E3 1|G2 1.5 D3 .5 G3 1 D3 1"
OPENING_GOES_ON = "B2 1.5 E3 .5 G3 1 E3 1|E2 1.5 B2 .5 G#3 1 B2 1"


def _tread(score: Score) -> None:
    """The rhythm of the tango in single notes of the left hand."""
    steps = f"{OPENING_STEPS}|{OPENING_GOES_ON}"
    score.line("left", 0, steps, 62, RINGING)


def piano(part: str, level: float, pan: float, room: float) -> Track:
    """A voice of the piano."""
    sound = sampled(part, PIANO)
    return Track(sound, level, room=room, low=70, high=5500, pan=pan, width=0.6)


def bowed(part: str, program: int, level: float, pan: float, high: float) -> Track:
    """A cello, or a section of the strings."""
    sound = sampled(part, program)
    return Track(sound, level, room=0.45, low=70, high=high, pan=pan, width=0.4)


MIX = Mix(
    tracks={
        "cello": bowed("cello", CELLO, -18.5, -0.12, 4000),
        "low cello": bowed("low cello", CELLO, -25.5, -0.15, 3000),
        "piano": piano("piano", -19, 0.12, 0.35),
        "drops": piano("drops", -23, 0.2, 0.7),
        "left": piano("left", -25.5, 0.08, 0.3),
        "broken": piano("broken", -26, 0.1, 0.4),
        "left broom": bowed("left broom", SLOW_STRINGS, -26, -0.3, 2800),
        "right broom": bowed("right broom", SLOW_STRINGS, -26, 0.3, 2800),
        "inner strings": bowed("inner strings", SLOW_STRINGS, -26, 0, 2500),
        "bass": Track(
            sampled("bass", CONTRABASS), -22.5, room=0.15, low=36, high=2500, width=0.2
        ),
    },
    # The rest is not too soft, and the highest point is warm rather than loud
    gains=(
        (0, 0),
        (43, 0),
        (45, 1),
        (51, 1),
        (53, 0),
        (59, 0),
        (61, -1),
        (64, -1),
        (65, 0),
    ),
    room=2.6,
    ring=3.5,
)

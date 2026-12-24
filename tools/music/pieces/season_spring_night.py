"""A night in spring "Leak Detection": G major and D major, 80 BPM, 88 bars.

Mallets and voices without a beat. At night, when the city is quiet, somebody listens
at the pipes. Drops of the xylophone fall every 7 beats, then every 6, 5, 4 and 3: the
leak comes nearer. In the middle part it is found, and afterwards the drops get rare.
The melodies are those of "Catch Basin", twice as slow, and between them is much air.
Bars from 1:

- 1-8 opening: a held chord of the choir, drops, single notes of the vibraphone
- 9-24 the theme on the vibraphone, its runs grow in quarters from two notes to five
- 25-32 the choir sings the riff of the day piece, low and in quarters
- 33-48 the theme goes on, its longest run spills over
- 49-56 D major: the choir sings the calm line, the vibraphone breaks the chords
- 57-64 the vibraphone takes this line over, no drops any more
- 65-72 almost nothing: runs that shrink to one note, a low voice
- 73-80 the theme in the choir, the vibraphone runs through its rests: the warmest part
- 81-88 end: the last drops

The leitmotif, hidden: D E F# A as the top notes of the broken chords in bars 49-50, one
in each half bar (disguise 5), and D B A G backwards, one note in each bar of the inner
choir, in bars 81-84 (6).
"""

from typing import NamedTuple

from arrange import Band, Hit
from fm import Envelope, FmVoice, Operator
from palette import VIBRAPHONE, sampled
from pieces.season_spring import MIDDLE
from score import BEATS, Instrument, Score, SoftKeys, Stroke, Touch, lowest, octaves
from studio import Mix, Track

TITLE = "Leak Detection"
TEMPO = 80
SLOWEST = 60  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
XYLOPHONE, OOHS = 13, 53  # programs

FORM = [
    ("opening", "Gadd6|Gadd6|Gadd6|Em7|Cmaj9|Cmaj9|Am7|D9sus"),
    (
        "theme",
        "Gmaj9|Gmaj9|Em9|Em9|Am9|Am9|D9sus|D9|Bm7|Bm7|E9sus|E9|Am9|Am9|D9sus|D9",
    ),
    ("choir", "Em9|A9|Em9|A9|Cmaj9|Bm7|Am9|D9sus"),
    (
        "goes on",
        (
            "Gmaj9|Gmaj9|Dm9|G9|Cmaj9|Cmaj9|Cm69|Cm69"
            "|Bm7|E9|Am9|Am9|D9|D9sus|Gadd6|A9sus"
        ),
    ),
    ("middle", "Dmaj9|Bm9|Gmaj9|Gm69|F#m7|Bm9|Em9|A9"),
    ("middle goes on", "Dmaj9|F#m7|Gmaj9|G#m7b5|F#m7|B9|Em9|Am9 D9"),
    ("almost nothing", "Cmaj9|Bm7|Am7|Gadd6|Cmaj9|Em7|Am7|D9sus"),
    ("last", "Gadd6|Em9|Am9|D9sus|Bm7|E9|Am9|D9sus"),
    ("end", "Gadd6|Em7|Am7|Gadd6|Cmaj9|Em7|A9sus|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r 4|r 2 B4 2
r 4|r 2 D5 2
r 4|r 2 B4 1 E5 1
r 4|r 2 D4 1 E4 1"""
THEME = """\
B4 2 D5 1.5 r .5|A4 3 r 1|r 4|r 2 D4 1 F#4 1
C5 2 E5 1.5 r .5|B4 3 r 1|r 4|r 1 D4 1 F#4 1 A4 1
D5 2 F#5 1.5 r .5|A4 3 r 1|r 4|E4 1 G#4 1 B4 1 D5 1
E5 2 C5 1.5 r .5|B4 3 r 1|r 2 D4 1 E4 1|F#4 1 A4 1 C5 1 r 1"""
CHOIR = """\
E4 1 G4 1 E4 1 B3 1|C#4 1 E4 1 C#4 1 r 1
E4 1 G4 1 B4 1 F#4 1|G4 1 E4 2 r 1
E4 1 G4 1 D4 1 B3 1|D4 1 F#4 1 D4 1 r 1
C4 1 E4 1 B3 1 G3 1|A3 3 r 1"""
GOES_ON = """\
F#5 2 D5 1.5 r .5|B4 3 r 1|r 2 A4 1 C5 1|G4 1 B4 1 D5 1 F5 1
E5 2 C5 1.5 r .5|B4 3 r 1|r 1 G4 1 A4 1 C5 1|Eb5 1 D5 1 C5 1 r 1
F#5 2 D5 1.5 r .5|G#4 3 r 1|E4 1 G4 1 A4 1 B4 1|C5 1 D5 1 E5 1 G5 1
F#5 .5 E5 .5 D5 .5 C5 .5 A4 1 F#4 1|E4 3 r 1|G4 2 B4 1.5 r .5|r 4"""
BROKEN = """\
D5 .5 A4 .5 F#4 .5 A4 .5 E5 .5 A4 .5 F#4 .5 A4 .5|\
F#5 .5 D5 .5 B4 .5 F#4 .5 A5 .5 D5 .5 B4 .5 r .5
D5 .5 B4 .5 F#4 .5 B4 .5 D5 .5 B4 .5 A4 1|D5 .5 Bb4 .5 G4 .5 D5 .5 E5 .5 Bb4 .5 G4 1
C#5 .5 A4 .5 F#4 .5 A4 .5 E5 .5 C#5 .5 A4 1|F#5 .5 D5 .5 B4 .5 F#4 .5 C#5 .5 A4 .5 F#4 1
B4 .5 G4 .5 E4 .5 G4 .5 D5 .5 B4 .5 D5 1|C#5 .5 G4 .5 E4 .5 G4 .5 B4 2"""
FOUND = """\
F#5 2 D5 1 E5 1|C#5 1 E5 2 r 1
B4 1 D5 1 F#5 2|B4 1 D5 2 r 1
A4 1 C#5 1 E5 2|F#5 1 D#5 1 A4 1 r 1
G4 1 B4 1 D5 2|C5 1 B4 1 F#4 1 r 1"""
SHRINKING = """\
E4 1 G4 1 B4 1 D5 1|r 1 F#4 1 A4 1 D5 1
r 2 G4 1 C5 1|r 3 B4 1
r 4|r 2 G4 2
r 4|r 1 D4 1 G4 1 A4 1"""
LAST = """\
B4 2 D5 2|A4 3 r 1
C5 2 E5 2|B4 3 r 1
D5 2 F#5 2|A4 1.5 G#4 1.5 r 1
E5 2 C5 1 B4 1|A4 3 r 1"""
RUNS = """\
G4 3 r 1|r 3 D4 .5 F#4 .5
A4 3 r 1|r 2.5 D4 .5 G4 .5 A4 .5
B4 3 r 1|r 2 E4 .5 G#4 .5 B4 .5 D5 .5
C5 2 A4 1 G4 1|r 1.5 D4 .5 E4 .5 G4 .5 A4 .5 C5 .5"""
END = """\
r 2 B4 1 D5 1|r 4
r 2 G4 1 C5 1|r 4
r 2 G4 1 B4 1|r 4
r 2 E4 2|D5 4"""
LEITMOTIF_BACKWARDS = "D4 4|B3 4|A3 4|G3 3.5 r .5"
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "choir": CHOIR,
    "goes on": GOES_ON,
    "middle": octaves(MIDDLE, -1),
    "middle goes on": FOUND,
    "almost nothing": SHRINKING,
    "last": LAST,
    "end": END,
}

RINGING = Touch(1.15, 3, 0, 0.014)
# the choir speaks a little late, so it begins early
SUNG = Touch(1.02, 2, -0.12, 0.012)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("vibraphone", "opening", OPENING, 54, RINGING),
    ("vibraphone", "theme", THEME, 60, RINGING),
    ("choir", "choir", CHOIR, 62, SUNG),
    ("vibraphone", "goes on", GOES_ON, 61, RINGING),
    ("choir", "middle", octaves(MIDDLE, -1), 68, SUNG),
    ("breaking", "middle", BROKEN, 37, RINGING),
    ("vibraphone", "middle goes on", FOUND, 61, RINGING),
    ("vibraphone", "almost nothing", SHRINKING, 55, RINGING),
    ("choir", "last", LAST, 62, SUNG),
    ("breaking", "last", RUNS, 60, RINGING),
    ("vibraphone", "end", END, 54, RINGING),
    ("inner choir", "end", LEITMOTIF_BACKWARDS, 56, SUNG),
]
# The vibraphone of the soundfont has no overtones, so an FM voice adds the partial two
# octaves above the note, which the bars of a real one have
BARS = {"vibraphone": "bars", "breaking": "bars"}
SOFT_KEYS = (SoftKeys(64, 66, 1.25), SoftKeys(75, 78, 1.12), SoftKeys(79, 83, 1.5))


class Drops(NamedTuple):
    """Drops that fall at a steady distance, whatever the bars do."""

    section: str
    beat: float  # of the section, when the first one falls
    distance: float  # beats
    number: int
    velocity: float


DROPS = [
    Drops("opening", 3, 7, 4, 52),
    Drops("theme", 4.5, 6, 10, 54),
    Drops("choir", 3.5, 5, 6, 54),
    Drops("goes on", 7.5, 4, 14, 54),
    Drops("middle", 2.5, 3, 9, 52),
    Drops("almost nothing", 13.5, 5, 4, 54),
    Drops("end", 1, 6, 3, 52),
    Drops("end", 21, 6, 1, 46),
]
LOWEST_DROP, HIGHEST_DROP = 72, 84  # the notes the drops fall on
SPLASH = 0.5  # beats until the second, lower note of a drop
SPLASH_BELOW = 5  # semitones at least
SPLASH_SOFTER = 9

# The choir holds the chords: velocities by section, and the bars that a chord lasts
HELD = {
    "opening": 50,
    "theme": 50,
    "choir": 0,
    "goes on": 54,
    "middle": 0,
    "middle goes on": 58,
    "last": 56,
}
LOW = {
    "opening": 0,
    "theme": 52,
    "choir": 56,
    "goes on": 56,
    "middle": 58,
    "middle goes on": 58,
    "almost nothing": 50,
    "last": 60,
    "end": 52,
}
LOWEST_CHORD, LOWEST_VOICE = 53, 43
BREATH = 3.7  # beats that a voice holds a note


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=80)
    for part in BARS:
        score.strike_harder(part, SOFT_KEYS)
    for part, section, text, velocity, touch in PLAYED:
        bar = score.sections[section]
        score.line(part, bar, text, velocity, touch)
        if part in BARS:
            score.line(BARS[part], bar, text, velocity, touch)
    band = Band(score, LEADS)
    for bar in range(len(score.bars)):
        section = score.section(bar)
        if HELD.get(section):
            held = [Hit(0, BREATH, HELD[section]), Hit(2, BREATH / 2, HELD[section])]
            whole = len(score.chords(bar)) == 1
            band.chords("inner choir", bar, held[:1] if whole else held, LOWEST_CHORD)
        if LOW[section]:
            _low_voice(score, bar, LOW[section])
    last = (len(score.bars) - 1) * BEATS
    for number in (50, 59, 67):  # D3 B3 G4 above the G2 of the low voice
        score.note("inner choir", Stroke(last, 4, number, 50), 0.02)
    for drops in DROPS:
        _drip(score, drops)
    return score


def _low_voice(score: Score, bar: int, velocity: float) -> None:
    for low, _, at, length in score.chords(bar):
        note = lowest(low, LOWEST_VOICE)
        stroke = Stroke(bar * BEATS + at, length * BREATH / BEATS, note, velocity)
        score.note("low choir", stroke, 0.02)


def _drip(score: Score, drops: Drops) -> None:
    """Drops on tones of the chord, never two on the same one."""
    first = score.sections[drops.section] * BEATS + drops.beat
    last = 0
    for number in range(drops.number):
        beat = first + number * drops.distance
        chords = score.chords(int(beat) // BEATS)
        tones = next(c[1] for c in reversed(chords) if c[2] <= beat % BEATS)
        clear = _clear(score, beat, tones)
        high = [n for n in range(LOWEST_DROP, HIGHEST_DROP) if n % 12 in clear]
        free = [n for n in high if n != last]
        note = free[number * 2 % len(free)]
        below = max(n for n in range(note - SPLASH_BELOW + 1) if n % 12 in clear)
        softer = drops.velocity - SPLASH_SOFTER
        score.note("xylophone", Stroke(beat, 0.5, note, drops.velocity), 0.01)
        score.note("xylophone", Stroke(beat + SPLASH, 0.5, below, softer), 0.01)
        last = note


def _clear(score: Score, beat: float, tones: list[int]) -> set[int]:
    """The tones that rub against nothing that sounds during a drop."""
    sounding = {
        note % 12
        for _, start, length, note in score.written()
        if start < beat + 2 * SPLASH and start + length > beat
    }
    beside = {(note + side) % 12 for note in sounding for side in (-1, 1)}
    return set(tones) - beside


def voices(part: str, level: float, pan: float, low: float, high: float) -> Track:
    """A row of the choir."""
    sound = sampled(part, OOHS)
    return Track(sound, level, room=0.5, low=low, high=high, pan=pan, width=0.7)


def bars(sound: Instrument | FmVoice, level: float, pan: float) -> Track:
    """The vibraphone, or the partial that its samples lack."""
    return Track(sound, level, room=0.55, low=150, pan=pan, width=0.6)


PARTIAL = FmVoice(Operator(4, 1, Envelope(0.003, 0.18, 0.1, 0.2)), Operator(1, 0))
MIX = Mix(
    tracks={
        "vibraphone": bars(sampled("vibraphone", VIBRAPHONE), -19, 0.05),
        "breaking": bars(sampled("breaking", VIBRAPHONE), -23, 0.2),
        "bars": bars(PARTIAL, -29, 0.08),
        "xylophone": Track(
            sampled("xylophone", XYLOPHONE),
            -26,
            room=0.8,
            low=250,
            high=2800,
            pan=-0.25,
            width=0.5,
        ),
        "choir": voices("choir", -19, -0.05, 130, 5000),
        "inner choir": voices("inner choir", -25, 0.12, 120, 4000),
        "low choir": voices("low choir", -25.5, 0, 60, 2500),
    },
    gains=((0, 0), (80, 0), (85, -0.5), (88, -2)),
    room=3,
    ring=3.5,
)

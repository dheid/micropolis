"""The megalopolis at night "Dark Fiber": D major and B minor, 88 BPM, 100 bars.

Calm IDM electronica. Dark fiber is a cable in the ground that carries no light yet.
Tonight it does: a message of seventeen notes is the slow song of a voice, and at the
same time it runs through two lines of glass, one note every eighth in one of them and
every dotted eighth in the other, so that the two drift apart and meet again. Bars
from 1:

- 1-8 opening: the hum of a transformer, the first notes of the message on the glass
- 9-16 the message as a song of the voice, the line of dotted eighths starts above it
- 17-24 the song goes on, a soft beat gets in
- 25-32 both lines alone over a bass that stays on A
- 33-40 the glass sings the message over other chords, the voice below it
- 41-48 the voice goes on, the lines are slower than before
- 49-56 B minor: a new melody of the voice, the beat at half speed
- 57-64 the glass takes it over, no line runs
- 65-76 in the cable duct: the hum again, single notes, no beat and no bass
- 77-92 the message for the last time, in two voices, with both lines
- 93-100 end: the lines stop one after the other, the message is delivered

The leitmotif, in D major D E F# A, hidden: divided in bars 71-72, two notes low on the
voice and two high on the glass (disguise 8), and backwards and slowly, A F# E D, on
the voice in bars 93-94 (6).
"""

from typing import NamedTuple

from arrange import Band, Fills, Hit, Patterns, drums
from palette import BASS, GLASS, HUM, VOICE, echo
from score import BEATS, Instrument, Score, Stroke, Touch, melody, pitch
from studio import Mix, Track

TITLE = "Dark Fiber"
TEMPO = 88
SLOWEST = 66  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
DRUM_MACHINE = 25
KEYS = {"kick": 36, "rim": 37, "snare": 38, "hat": 42}

FORM = [
    ("opening", "Gadd6|Gadd6|Em7|Gadd6|Gmaj9|Em9|Gmaj9|A9sus"),
    ("theme", "Dadd6|Dadd6/F#|Gmaj9|F#m7|Gmaj9|Bm7|Em9|Dadd6"),
    ("theme goes on", "Bm7|Cmaj9|Gmaj9/B|F#m7|Em9|Gm6|Dmaj9/F#|A9sus"),
    ("lines", "Dadd6/A|Bm7/A|Gmaj9/A|Em9/A|Dadd6/A|Cmaj9/A|Gmaj9/A|A9sus"),
    ("glass", "Bm7|Gmaj9|Em7|D9/F#|Gmaj9|Dadd6/F#|Bm7|Bbmaj9"),
    ("voice", "Gmaj9|Cmaj9/E|Em7|Bm7|A9sus|Gm6/Bb|Dmaj9/A|A9sus"),
    ("middle", "Bm9|Gmaj9/B|Em9/B|F#m7|Dmaj9|C#m7b5|Bm7 Em7|F#7"),
    ("middle goes on", "Gmaj9|F#m7|Em9|Dmaj9|Cmaj9|Bm7|Em9|A9sus"),
    (
        "duct",
        "Gadd6|Gadd6|Em7|Em7|Cmaj9/G|Cmaj9/G|Gmaj9|Gmaj9|Em9|Gm6|Dadd6/A|A9sus",
    ),
    ("last", "Dadd6|Dadd6/F#|Gadd6|F#m7|Gadd6|Bm7|Em7|Dadd6"),
    ("last goes on", "Bm7|Cadd6|Gmaj9/B|F#m7|Em7|Gm6|Dmaj9/F#|A9sus"),
    ("end", "Dadd6/F#|Gmaj9|Em9|Gm6|Gadd6|Em7|A9sus|Dsus"),
]

# Melodies, one bar between two |, see score.melody()
MESSAGE = """\
D4 1 A4 3|F#4 2 E4 2|B3 1 F#4 2 E4 1|A3 3 r 1
D4 1 B4 2 A4 1|F#4 3 D4 1|E4 2 F#4 1 B3 1|D4 3 r 1"""
GOES_ON = """\
F#4 1 B4 2 A4 1|E4 3 D4 1|G4 1 B4 1 A4 2|F#4 3 r 1
E4 1 A4 2 G4 1|D4 3 E4 1|F#4 2 E4 1 C#4 1|B3 3 r 1"""
OPENING = """\
D5 1 A4 3|r 4|r 2 D5 1 B4 1|r 4
D5 1 A5 3|F#5 2 E5 2|r 4|r 4"""
GLASS_SINGS = """\
D5 1 A5 3|F#5 2 E5 2|B4 1 F#5 2 E5 1|A4 3 r 1
D5 1 B5 2 A5 1|F#5 3 D5 1|E5 2 F#5 1 B4 1|D5 3 r 1"""
VOICE_BELOW = """\
F#4 3 r 1|D4 2 B3 2|G4 3 r 1|F#4 2 C4 2
B3 3 r 1|A3 2 D4 2|F#4 3 r 1|F4 3 r 1"""
GLASS_ANSWERS = """\
r 4|r 2 G5 1 E5 1|r 4|r 1 D5 1 F#5 2
r 4|r 2 D5 1 Bb4 1|r 4|r 1 D5 1 G5 2"""
MIDDLE = """\
B3 1 D4 1 F#4 2|G4 1.5 F#4 .5 D4 2|E4 1 G4 1 B4 2|A4 1 F#4 1 C#4 2
D4 1 F#4 1 A4 2|G4 1.5 E4 .5 C#4 2|F#4 1 D4 1 B3 1 G3 1|A#3 3 r 1"""
MIDDLE_GLASS = """\
D5 2 B4 1 A4 1|C#5 3 A4 1|G4 1 B4 1 F#5 2|E5 3 r 1
D5 1 B4 1 G4 1 E4 1|F#4 3 A4 1|B4 1 D5 1 G5 2|E5 3 r 1"""
MIDDLE_BELOW = """\
r 4|E4 2 C#4 2|r 4|r 2 A3 1 C#4 1
r 4|D4 2 B3 2|r 4|r 2 E4 1 D4 1"""
DUCT = """\
r 4|r 1 B3 1 D4 2|r 4|r 1 G3 1 B3 2
r 4|r 1 E4 1 D4 2|D3 1 E3 3|r 4
r 4|r 1 D4 1 Bb3 2|A3 3 r 1|r 4"""
DUCT_GLASS = """\
D5 3 r 1|r 4|B4 3 r 1|r 4
E5 3 r 1|r 4|r 4|F#5 1 A5 3
r 1 G5 1 E5 2|r 4|r 1 F#5 1 E5 2|r 4"""
SECOND_VOICE = """\
B3 1 F#4 3|D4 2 B3 2|G3 1 D4 2 B3 1|F#3 3 r 1
B3 1 G4 2 F#4 1|D4 3 B3 1|G3 2 D4 1 G3 1|A3 3 r 1"""
SECOND_GOES_ON = """\
D4 1 F#4 2 F#4 1|C4 3 G3 1|D4 1 G4 1 F#4 2|C#4 3 r 1
B3 1 E4 2 D4 1|Bb3 3 Bb3 1|A3 3 r 1|G3 3 r 1"""
END = """\
A4 2 F#4 2|E4 2 D4 2|r 4|r 1 E4 1 D4 1 Bb3 1
B3 3 r 1|r 4|r 4|r 4"""
END_GLASS = """\
r 4|r 4|r 1 D5 1 A5 2|r 4
r 4|r 1 D5 1 A4 2|r 4|r 4"""
LEADS = {
    "opening": OPENING,
    "theme": MESSAGE,
    "theme goes on": GOES_ON,
    "glass": GLASS_SINGS,
    "voice": GOES_ON,
    "middle": MIDDLE,
    "middle goes on": MIDDLE_GLASS,
    "duct": DUCT,
    "last": MESSAGE,
    "last goes on": GOES_ON,
    "end": END,
}

SUNG = Touch(1, 2, 0, 0.01)
RINGING = Touch(1.3, 2, 0, 0.008)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("glass", "opening", OPENING, 66, RINGING),
    ("voice", "theme", MESSAGE, 66, SUNG),
    ("voice", "theme goes on", GOES_ON, 71, SUNG),
    ("glass", "glass", GLASS_SINGS, 78, RINGING),
    ("second voice", "glass", VOICE_BELOW, 66, SUNG),
    ("voice", "voice", GOES_ON, 74, SUNG),
    ("glass", "voice", GLASS_ANSWERS, 64, RINGING),
    ("voice", "middle", MIDDLE, 74, SUNG),
    ("glass", "middle goes on", MIDDLE_GLASS, 78, RINGING),
    ("second voice", "middle goes on", MIDDLE_BELOW, 66, SUNG),
    ("voice", "duct", DUCT, 68, SUNG),
    ("glass", "duct", DUCT_GLASS, 62, RINGING),
    ("voice", "last", MESSAGE, 82, SUNG),
    ("second voice", "last", SECOND_VOICE, 72, SUNG),
    ("voice", "last goes on", GOES_ON, 84, SUNG),
    ("second voice", "last goes on", SECOND_GOES_ON, 74, SUNG),
    ("voice", "end", END, 72, SUNG),
    ("glass", "end", END_GLASS, 58, RINGING),
]


class Line(NamedTuple):
    """A data line: it sends a message again and again at a speed of its own."""

    part: str
    message: str
    step: float  # beats between two notes
    velocity: float
    first: int = 0  # the bars of the section in which it runs
    end: int = 99


FAST, SLOW, SLOWER = 0.5, 0.75, 1.25  # beats
LINES: dict[str, list[Line]] = {
    "opening": [Line("slow line", MESSAGE, SLOWER, 48, first=6)],
    "theme": [Line("slow line", MESSAGE, SLOW, 58)],
    "theme goes on": [Line("slow line", MESSAGE, SLOW, 60)],
    "lines": [
        Line("slow line", MESSAGE, SLOW, 74),
        Line("fast line", MESSAGE, FAST, 72, first=2),
    ],
    "glass": [Line("slow line", MESSAGE, SLOWER, 54)],
    "voice": [
        Line("slow line", MESSAGE, SLOWER, 58),
        Line("fast line", MESSAGE, SLOW, 52, first=4),
    ],
    "middle": [Line("slow line", MIDDLE, SLOW, 54, first=4)],
    "last": [
        Line("slow line", MESSAGE, SLOW, 62),
        Line("fast line", MESSAGE, FAST, 54, first=4),
    ],
    "last goes on": [
        Line("slow line", MESSAGE, SLOW, 64),
        Line("fast line", MESSAGE, FAST, 58),
    ],
    "end": [Line("slow line", MESSAGE, SLOWER, 50, end=3)],
}
START_OF_MESSAGE = 10  # how much louder its first note is
OCTAVE = 12
SEMITONE = (1, 11)  # up or down, within an octave

# How loud the voices hold the chords
HELD = {
    "theme": 52,
    "theme goes on": 56,
    "lines": 56,
    "glass": 58,
    "voice": 58,
    "middle": 60,
    "middle goes on": 62,
    "duct": 50,
    "last": 66,
    "last goes on": 70,
    "end": 54,
}
HELD_AT_FIRST = 4  # bar of the opening in which the chords begin
LOWEST_CHORD, LOWEST_BASS = 52, 33
HUMMING = (("opening", 0, 5), ("duct", 0, 4), ("duct", 6, 2), ("end", 4, 1))

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[list[Hit], list[int]]
LONG: Figure = ([Hit(0, 3.6, 84)], [0])
SPOKEN: Figure = ([Hit(0, 1.6, 86), Hit(2.75, 1, 70)], [0, 0])
MOVING: Figure = ([Hit(0, 1.1, 86), Hit(1.75, 0.4, 66), Hit(2.5, 1.2, 74)], [0, 12, 7])
BASSES: dict[str, list[Figure]] = {
    "theme": [LONG],
    "theme goes on": [SPOKEN, MOVING],
    "lines": [MOVING, SPOKEN],
    "glass": [SPOKEN, MOVING],
    "voice": [MOVING, SPOKEN],
    "middle": [LONG],
    "middle goes on": [LONG, SPOKEN],
    "last": [SPOKEN, MOVING],
    "last goes on": [MOVING],
    "end": [LONG, LONG, LONG, LONG, *[([], [])] * 4],
}

# Drums in sixteenths, see score.steps(): no two bars in a row are the same
DRUMS: Patterns = {
    "theme goes on": {
        "kick": ["x.........o.....", "x......o........"],
        "rim": ["........o.......", "........o....g.."],
        "hat": ["..o...g...o.....", "..o...o...ggg..."],
    },
    "lines": {
        "kick": ["x.....o.........", "x.........o..o.."],
        "rim": ["....g...o.......", "........o.....gg"],
        "hat": ["..o..g..o..g..o.", "..g.o...g.ggo..."],
    },
    "glass": {
        "kick": ["x......o..o.....", "x.........o....."],
        "snare": ["........o.......", "........o..g...."],
        "hat": ["..o...o.g.o...o.", "..o..g..o.o.ggg."],
    },
    "voice": {
        "kick": ["x......o..o.....", "x..o......o....."],
        "snare": ["........o.....g.", "........o..g...."],
        "hat": ["..o.g.o...o.g.o.", "..o...ggg.o...o."],
    },
    "middle": {
        "kick": ["x...............", "x.........o....."],
        "rim": ["........o......."],
    },
    "middle goes on": {
        "kick": ["x.........o.....", "x..............."],
        "rim": ["........o.......", "........o....g.."],
        "hat": ["......o.......o."],
    },
    "last": {
        "kick": ["x......o..o.....", "x.........o..o.."],
        "snare": ["........o.......", "........o....g.."],
        "hat": ["..o...o.g.o...o.", "..o..g..o.o.ggg."],
    },
    "last goes on": {
        "kick": ["x......o..o.....", "x..o......o....."],
        "snare": ["........o..g....", "........o.....g."],
        "hat": ["..o.g.o...o.g.o.", "..ogg.o.g.o...o."],
    },
}
FILLS: Fills = {
    ("theme", 7): {"hat": "........g.g.ggg."},
    ("theme goes on", 7): {"kick": "x...............", "hat": "..o...o........."},
    ("lines", 7): {"kick": "x...............", "rim": "........o..g.gg."},
    ("voice", 7): {"kick": "x...............", "hat": "", "snare": ""},
    ("middle goes on", 6): {"kick": "o...............", "hat": ""},
    ("middle goes on", 7): {"kick": "", "rim": "", "hat": ""},
    ("last goes on", 7): {"kick": "x...............", "hat": "..o.g..........."},
    ("end", 0): {"kick": "o...............", "hat": "..o.....g......."},
    ("end", 1): {"kick": "o..............."},
}
LAST_CHORD = ("A2", "D3", "A3", "E4", "B4")


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=17)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    for section, lines in LINES.items():
        for line in lines:
            send(score, section, line)
    for section, bar, bars in HUMMING:
        beat = (score.sections[section] + bar) * BEATS
        score.note("hum", Stroke(beat, bars * BEATS - 0.5, pitch("G2"), 80), 0)
    accompany(score)
    last = (len(score.bars) - 1) * BEATS
    for name in LAST_CHORD:
        score.note("voices", Stroke(last, 3.6, pitch(name), 56), 0.01)
    score.note("glass", Stroke(last, 4, pitch("D5"), 58), 0.01)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def send(score: Score, section: str, line: Line) -> None:
    """The notes of a message at the speed of a line, an octave above the song.

    A note that would rub against the chord gets lost on the way.
    """
    notes = [
        pitch(name) + OCTAVE for _, _, name, _ in melody(line.message) if name != "r"
    ]
    first = score.sections[section]
    bars = sum(score.section(bar) == section for bar in range(len(score.bars)))
    beats = (min(bars, line.end) - line.first) * BEATS
    for number in range(round(beats / line.step)):
        place = number % len(notes)
        at = line.first * BEATS + number * line.step
        if _rubs(score, first * BEATS + at, notes[place]):
            continue
        velocity = line.velocity + (0 if place else START_OF_MESSAGE)
        stroke = Stroke(first * BEATS + at, line.step * 0.9, notes[place], velocity)
        score.note(line.part, stroke, 0.003)


def _rubs(score: Score, beat: float, note: int) -> bool:
    """Whether a note is a semitone away from a tone of its chord and not in it."""
    bar, at = divmod(beat, BEATS)
    tones = [tones for _, tones, start, _ in score.chords(int(bar)) if start <= at][-1]
    return note % 12 not in tones and any(
        (note - tone) % 12 in SEMITONE for tone in tones
    )


def accompany(score: Score) -> None:
    """The held chords of the voices and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        number = bar - score.sections[section]
        velocity = HELD.get(section, 44 if number >= HELD_AT_FIRST else 0)
        if velocity:
            hold = [Hit(at, 3.9, velocity) for _, _, at, _ in score.chords(bar)]
            band.chords("voices", bar, hold, LOWEST_CHORD, 0.02)
        if section in BASSES:
            rhythm, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, rhythm, above, LOWEST_BASS)


def glass(level: float, pan: float, highest: float) -> Track:
    """A line of glass and its echoes."""
    ringing = echo(TEMPO, 0.45, 0.35)
    return Track(
        SOFT_GLASS, level, room=0.4, low=250, high=highest, pan=pan, echo=ringing
    )


def drum(part: str, level: float, low: float, high: float) -> Track:
    """A drum of the drum machine of the soundfont, far behind the others."""
    sound = Instrument(part, DRUM_MACHINE, 110, 64, drums=True)
    return Track(sound, level, room=0.3, low=low, high=high)


SOFT_GLASS = GLASS._replace(bright=1.6, glow=0.45, decay=0.45)
SONG = VOICE._replace(cutoff=1500)
MIX = Mix(
    tracks={
        "voice": Track(SONG, -18.5, room=0.4, low=110, width=0.7),
        "second voice": Track(VOICE, -22.5, room=0.4, low=110, pan=-0.12, width=0.8),
        "glass": glass(-20, 0.08, 6000),
        "slow line": glass(-26.5, -0.3, 4500),
        "fast line": glass(-25.5, 0.3, 4500),
        "voices": Track(
            VOICE._replace(attack=0.5, release=0.7, spread=0.9),
            -26,
            room=0.5,
            duck=0.15,
            low=130,
        ),
        "hum": Track(HUM, -29, room=0.1, low=60),
        "bass": Track(
            BASS._replace(cutoff=300, sweep=1.2, attack=0.015, release=0.15),
            -22,
            duck=0.2,
            low=35,
            width=0.2,
        ),
        "kick": drum("kick", -24.5, 35, 2500),
        "snare": drum("snare", -29, 150, 4000),
        "rim": drum("rim", -30.5, 200, 3500),
        "hat": drum("hat", -37.5, 1500, 6500)._replace(pan=0.18),
    },
    gains=(
        (0, 3),
        (7, 3),
        (10, 0),
        (64, 0),
        (66, 1.5),
        (75, 1.5),
        (77, 0),
        (96, 0),
        (100, 0.5),
    ),
    room=2.6,
    ring=3.2,
)

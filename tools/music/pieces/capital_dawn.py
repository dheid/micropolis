"""The capital at dawn "Sight Lines": G major and C major, 86 BPM, 96 bars.

An impressionist orchestra: horn, celesta, bassoon and strings, without a beat. Fog lies
over the squares, and somebody calls: a step down and a wide leap up, E D B. The answer
is the exact mirror of the call, A B D, a step up and a wide leap down, and it comes
late, because nobody sees the other side yet. The fog lifts, and from section to section
the answer comes sooner, until both speak at once and fit together. Bars from 1:

- 1-8 opening: the strings, the call of the horn, and three bars later its answer
- 9-16 the theme on the horn; the bassoon answers two bars after each call
- 17-24 the theme goes on, whole chords of the strings slide down below it
- 25-32 fog: falling waves of the celesta, the bassoon looks for its way
- 33-40 the theme on the celesta, now the horn answers; the bassoon walks below them
- 41-48 the bassoon begins with the answer, and the call comes after it
- 49-56 C major: a long song of the horn, by way of A flat
- 57-64 the strings take the song over, higher, the celesta has the waves
- 65-72 the fog is back: calls without an answer, very few notes
- 73-80 the theme with everybody: the answer comes after one bar, then after half a bar
- 81-88 call and answer at the same time, the highest point
- 89-96 end: the answer comes first, the call last

The leitmotif G A B D, hidden: the top notes of the waves of the celesta in bars 25-26
(disguise 5) and one note in each bar of the inner strings in bars 73-76 (2).
"""

import math

from arrange import voicing
from palette import sampled
from score import BEATS, EXPRESSION, Score, SoftKeys, Stroke, Touch, lowest
from studio import Mix, Track

TITLE = "Sight Lines"
TEMPO = 86
SLOWEST = 64  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
HORN, CELESTA, BASSOON, SLOW_STRINGS = 60, 8, 70, 49  # programs

FORM = [
    ("opening", "Gadd6|Gadd6|Em7|Cmaj9|Cmaj9|Am9|Em7|D9sus"),
    ("theme", "Gmaj9|Em9|Cmaj9|Cm69|Bm7|E9sus|Am9|D9sus"),
    ("theme goes on", "Gmaj9|Fmaj9|Ebmaj9|Cmaj9/E|Am9|Bm7|Cmaj9|D9sus"),
    ("fog", "Cadd6|Bm7|Bbmaj9|Am9|Abmaj9|Cmaj9/G|F#m7b5|B7"),
    ("celesta", "Em9|A9|Cmaj9|Cm69|Bm7|E9sus|Am9|D9sus"),
    ("bassoon", "Gadd6|Fmaj9|Ebmaj9|Cmaj9|Am9|Bm7|Bbmaj9|G9sus"),
    ("song", "Cmaj9|Gadd6/B|Am9|Fmaj9|Abmaj9|Ebmaj7/G|Dm9|G9sus"),
    ("strings", "Cmaj9|Em7/B|Am9|F#m7b5|Fm9|Cadd6/E|Ebmaj7|D9sus"),
    ("no answer", "Gadd6|Gadd6|Cmaj9/G|Cmaj9/G|Ebmaj7/G|Ebmaj7/G|Am9|D9sus"),
    ("sooner", "Gadd6|Fmaj9|Em9|D9|Cmaj9|Cm69|Bm7 E9sus|Am9 D9sus"),
    ("at once", "Gmaj9|Ebmaj9|Cmaj9|Am9|Bbmaj9|Am9|Abmaj9|D9sus"),
    ("end", "Gadd6|Cmaj9|Em9|Cmaj9/E|D9sus|Em7|Gadd6|Gadd6"),
]

# Melodies, one bar between two |, see score.melody()
THEME = """\
E4 1 D4 .5 B4 2.5|A4 1.5 G4 .5 r 2|r 4|r 4
F#4 1 E4 .5 D5 2.5|B4 1.5 A4 .5 r 2|r 4|r 2 G4 1 A4 1"""
ANSWERS = """\
r 4|r 4|A3 1 B3 .5 D3 2.5|Eb3 1.5 F3 .5 G3 1 r 1
r 4|r 4|B3 1 C4 .5 E3 2.5|D3 1.5 E3 .5 G3 1 r 1"""
THEME_GOES_ON = """\
E4 1 D4 .5 B4 2.5|A4 2 G4 .5 E4 .5 r 1
G4 2 F4 .5 D4 .5 r 1|E4 3 r 1
E4 1 G4 1 C5 2|B4 1 A4 .5 F#4 .5 r 2
E4 1 G4 .5 A4 .5 D5 2|B4 1 A4 2 r 1"""
FOG = """\
r 4|r 1 F#3 1 A3 1 D4 1
C4 2 A3 1 F3 1|E3 3 r 1
r 1 Eb3 1 G3 1 C4 1|B3 2 G3 1 E3 1
A3 1 C4 1 E4 2|D#4 2.5 r 1.5"""
# falling eighths, the first of each half bar belongs to a melody
WAVES = """\
G5 .5 E5 .5 C5 .5 G4 .5 A5 .5 E5 .5 C5 .5 A4 .5
B5 .5 F#5 .5 D5 .5 A4 .5 D6 .5 B5 .5 F#5 .5 D5 .5
C6 .5 A5 .5 F5 .5 D5 .5 A5 .5 F5 .5 D5 .5 A4 .5
B5 .5 G5 .5 E5 .5 C5 .5 G5 .5 E5 .5 C5 .5 G4 .5
Bb5 .5 G5 .5 Eb5 .5 C5 .5 G5 .5 Eb5 .5 C5 .5 Ab4 .5
B5 .5 G5 .5 E5 .5 B4 .5 G5 .5 E5 .5 D5 .5 G4 .5
C6 .5 A5 .5 E5 .5 C5 .5 A5 .5 E5 .5 C5 .5 F#4 .5
F#5 .5 D#5 .5 A4 .5 F#4 .5 r 2"""
CELESTA_THEME = """\
E5 1 D5 .5 B5 1.5 A5 .5 G5 .5|E5 1.5 C#5 .5 r 2
r 4|r 2 G5 .5 A5 .5 C6 .5 Eb6 .5
F#5 1 E5 .5 D6 1.5 B5 .5 A5 .5|F#5 1.5 E5 .5 r 2
r 4|r 2 E5 .5 G5 .5 A5 .5 D6 .5"""
HORN_ANSWERS = """\
r 4|r 4|A4 1 B4 .5 D4 2.5|Eb4 1.5 D4 .5 C4 1 r 1
r 4|r 4|B4 1 C5 .5 E4 2.5|G4 1.5 E4 .5 D4 1 r 1"""
WALK = """\
E3 2 B2 2|A2 2 C#3 2|C3 2 G2 2|C3 2 Eb3 1 C3 1
B2 2 D3 2|E3 2 B2 2|A2 2 C3 2|D3 2 C3 1 A2 1"""
BASSOON_FIRST = """\
A3 1 B3 .5 D3 1.5 E3 .5 G3 .5|A3 1 C4 2 r 1
r 4|r 4
B3 1 C4 .5 E3 1.5 F#3 .5 A3 .5|D4 2 B3 1 r 1
r 4|r 4"""
CALL_AFTER = """\
r 4|r 4
F5 1 Eb5 .5 C6 1.5 Bb5 .5 G5 .5|E5 1.5 D5 .5 r 2
r 4|r 4
C6 1 A5 .5 F5 .5 D5 1 C5 1|r 4"""
SONG = """\
G4 3 E4 .5 F4 .5|D4 3 r 1
E4 1 G4 1 B4 2|A4 3 r 1
G4 3 Eb4 .5 F4 .5|D4 3 r 1
F4 1 A4 1 C5 2|A4 1 G4 1 D4 1 r 1"""
SONG_STRINGS = """\
G5 3 E5 .5 F5 .5|D5 3 r 1
E5 1 G5 1 B5 2|A5 2 E5 1 C5 1
Ab5 3 G5 .5 F5 .5|E5 3 r 1
D5 1 F5 1 Bb5 2|A5 1 G5 1 E5 1 r 1"""
# arches of the celesta below the strings
SONG_WAVES = """\
C4 .5 G4 .5 B4 .5 D5 .5 E5 .5 D5 .5 B4 .5 G4 .5
B3 .5 G4 .5 B4 .5 D5 .5 E5 .5 D5 .5 B4 .5 G4 .5
A3 .5 E4 .5 G4 .5 C5 .5 E5 .5 C5 .5 G4 .5 E4 .5
A3 .5 E4 .5 F#4 .5 C5 .5 E5 .5 C5 .5 A4 .5 F#4 .5
C4 .5 F4 .5 G4 .5 C5 .5 Eb5 .5 C5 .5 Ab4 .5 F4 .5
C4 .5 E4 .5 A4 .5 C5 .5 E5 .5 C5 .5 A4 .5 G4 .5
Bb3 .5 Eb4 .5 G4 .5 Bb4 .5 D5 .5 Bb4 .5 G4 .5 D4 .5
C4 .5 D4 .5 G4 .5 A4 .5 D5 1 r 1"""
SONG_BASSOON = """\
r 4|r 1 E3 .5 G3 .5 B3 1 D4 1
r 4|r 1 A3 .5 C4 .5 E4 1 C4 1
r 4|r 1 G3 .5 C4 .5 E4 1 G3 1
r 4|A3 1 C4 1 G3 1 r 1"""
SOONER = """\
E4 1 D4 .5 B4 2.5|A4 1.5 G4 .5 r 2
F#4 1 E4 .5 D5 2.5|C5 1 A4 1 r 2
E4 1 D4 .5 B4 2.5|A4 1.5 G4 .5 r 2
F#4 1 E4 .5 D5 1.5 B4 1|A4 2 G4 1 r 1"""
SOONER_CELESTA = """\
r 4|A5 1 B5 .5 D5 2 r .5
r 4|B5 1 C#6 .5 E5 2 r .5
r 2 A5 1 B5 .5 D5 .5|D5 1 Eb5 .5 G5 1.5 r 1
r 2 B5 1 C#6 .5 E5 .5|r 1 E5 1 A5 1 D6 1"""
AT_ONCE = """\
E4 1 D4 .5 B4 2.5|G4 2 F4 1 r 1
A4 1 G4 .5 E5 2.5|D5 1.5 C5 .5 A4 1 r 1
A4 3 F4 1|G4 3 E4 1
G4 2 Eb4 1 C4 1|D4 3 r 1"""
AT_ONCE_CELESTA = """\
A5 1 B5 .5 D5 2.5|Bb5 2 D6 1 r 1
D6 1 E6 .5 G5 2.5|B5 1.5 C6 .5 E6 1 r 1
r 1 C6 1 D6 1 A5 1|r 1 B5 1 C6 1 G5 1
r 1 Bb5 1 C6 1 G5 1|r 1 A5 1 E5 1 r 1"""
# The horn and above all the strings speak late, so they begin early
CALLED = Touch(1, 2, -0.12, 0.01)
WIND = Touch(0.98, 2, -0.08, 0.01)
BOWED = Touch(1.04, 2, -0.3, 0.012)
RINGING = Touch(1.5, 3, 0, 0.01)
FLOWING = Touch(1.3, 4, 0, 0.012)
# Who plays what: part, section, melody, velocity, touch
PLAYED = [
    ("horn", "opening", "r 4|E4 1 D4 .5 B4 2.5|r 4|r 4", 72, CALLED),
    (
        "celesta",
        "opening",
        "r 4|r 4|r 4|r 4|A5 1 B5 .5 D5 2.5|r 4|r 2 G5 1 A5 1|E5 2 r 2",
        70,
        RINGING,
    ),
    (
        "bassoon",
        "opening",
        "r 4|r 4|r 4|r 4|r 4|r 1 C4 1 B3 .5 G3 .5 E3 1|D3 3 r 1|r 4",
        62,
        WIND,
    ),
    ("horn", "theme", THEME, 72, CALLED),
    ("bassoon", "theme", ANSWERS, 74, WIND),
    (
        "celesta",
        "theme",
        (
            "r 4|r 2 G5 .5 B5 .5 D6 1|r 4|r 3 G5 .5 A5 .5|"
            "r 4|r 2 A5 .5 B5 .5 E6 1|r 4|r 1 A5 .5 G5 .5 E5 .5 D5 .5 r 1"
        ),
        58,
        RINGING,
    ),
    ("horn", "theme goes on", THEME_GOES_ON, 76, CALLED),
    (
        "celesta",
        "theme goes on",
        (
            "r 4|r 3 C6 .5 A5 .5|r 2 Bb5 .5 F5 .5 r 1|r 1 G5 .5 B5 .5 D6 1 r 1|"
            "r 4|r 2 A5 1 D6 1|r 4|r 3 E5 .5 A5 .5"
        ),
        60,
        RINGING,
    ),
    (
        "bassoon",
        "theme goes on",
        "r 4|r 4|r 4|r 2 G3 1 B3 1|C4 3 r 1|D4 1.5 C4 .5 A3 1 F#3 1|G3 3 r 1|r 4",
        62,
        WIND,
    ),
    ("bassoon", "fog", FOG, 76, WIND),
    ("waves", "fog", WAVES, 66, FLOWING),
    ("celesta", "celesta", CELESTA_THEME, 76, RINGING),
    ("horn", "celesta", HORN_ANSWERS, 70, CALLED),
    ("walking", "celesta", WALK, 70, WIND),
    ("bassoon", "bassoon", BASSOON_FIRST, 80, WIND),
    ("celesta", "bassoon", CALL_AFTER, 76, RINGING),
    ("horn", "bassoon", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|r 1 A3 1 D4 1 F4 1", 66, CALLED),
    ("horn", "song", SONG, 78, CALLED),
    (
        "celesta",
        "song",
        (
            "r 4|r 1 B4 .5 D5 .5 G5 .5 A5 .5 r 1|r 4|r 1 C5 .5 E5 .5 G5 .5 A5 .5 r 1|"
            "r 4|r 1 Bb4 .5 D5 .5 G5 .5 Bb5 .5 r 1|r 4|r 1 A4 .5 C5 .5 F5 .5 A5 .5 r 1"
        ),
        62,
        RINGING,
    ),
    ("high strings", "strings", SONG_STRINGS, 76, BOWED),
    ("bassoon", "strings", SONG_BASSOON, 70, WIND),
    ("waves", "strings", SONG_WAVES, 62, FLOWING),
    (
        "horn",
        "strings",
        "E4 4|G4 3 r 1|C4 4|E4 3 r 1|C4 4|G4 3 r 1|D4 4|r 4",
        54,
        CALLED,
    ),
    (
        "celesta",
        "no answer",
        (
            "E5 1 D5 .5 B5 2.5|r 4|r 4|r 3 E5 .5 G5 .5|"
            "D5 1 C5 .5 Bb5 2.5|r 4|r 2 C5 .5 E5 .5 G5 1|A5 1 E5 1 r 2"
        ),
        62,
        RINGING,
    ),
    (
        "bassoon",
        "no answer",
        (
            "r 4|r 4|r 1 G3 1 B3 .5 A3 .5 E3 1|D3 2 r 2|"
            "r 4|r 1 G3 1 Bb3 .5 C4 .5 D4 1|C4 3 r 1|r 4"
        ),
        58,
        WIND,
    ),
    ("horn", "no answer", "r 4|r 4|r 4|r 4|r 4|r 4|r 4|r 2 A3 1 C4 1", 56, CALLED),
    ("horn", "sooner", SOONER, 82, CALLED),
    ("celesta", "sooner", SOONER_CELESTA, 80, RINGING),
    ("inner strings", "sooner", "G3 4|A3 4|B3 4|D4 4|B3 4|A3 4|D4 4|C4 4", 66, BOWED),
    (
        "walking",
        "sooner",
        (
            "r 4|C4 2 A3 1 F3 1|G3 3 r 1|F#3 2 A3 1 C4 1|"
            "E3 3 r 1|G3 2 Eb3 1 C3 1|D3 2 E3 2|E3 2 D3 1 r 1"
        ),
        62,
        WIND,
    ),
    ("horn", "at once", AT_ONCE, 86, CALLED),
    ("celesta", "at once", AT_ONCE_CELESTA, 82, RINGING),
    (
        "inner strings",
        "at once",
        "D4 4|Bb3 4|G3 2 B3 2|C4 4|D4 4|C4 4|C4 4|A3 3 r 1",
        66,
        BOWED,
    ),
    (
        "walking",
        "at once",
        (
            "G3 1 B3 1 D4 1 B3 1|G3 1 Bb3 1 D4 1 Bb3 1|E3 1 G3 1 D4 1 G3 1|"
            "A3 1 C4 1 E4 1 C4 1|Bb3 1 D4 1 F4 1 D4 1|A3 1 C4 1 G3 1 E3 1|"
            "Ab3 1 C4 1 Eb4 1 C4 1|A3 2 r 2"
        ),
        58,
        WIND,
    ),
    ("bassoon", "end", "A3 1 B3 .5 D3 2.5|r 4|r 4|r 4|r 4|r 4|r 4|r 4", 74, WIND),
    (
        "horn",
        "end",
        "r 4|r 4|E4 1 D4 .5 B4 2.5|A4 1.5 G4 .5 E4 1 r 1|r 4|r 4|E4 1 D4 .5 B3 2.5|r 4",
        66,
        CALLED,
    ),
    (
        "celesta",
        "end",
        (
            "r 4|r 2 G5 .5 B5 .5 D6 1|r 4|r 3 G5 .5 A5 .5|"
            "E5 1.5 D5 .5 r 2|A5 1 B5 .5 D5 2.5|r 4|D5 4"
        ),
        64,
        RINGING,
    ),
]

# The bassoon and the horn jump by up to 7 dB between neighboring samples
BASSOON_KEYS = (
    SoftKeys(47, 49, 1.08),
    SoftKeys(50, 52, 0.85),
    SoftKeys(53, 55, 1.27),
    SoftKeys(56, 58, 0.92),
    SoftKeys(62, 64, 1.17),
)
EVEN = {
    "bassoon": BASSOON_KEYS,
    "walking": BASSOON_KEYS,
    "horn": (SoftKeys(56, 58, 1.08), SoftKeys(65, 70, 0.95), SoftKeys(71, 76, 1.13)),
}

# The velocity of the chords of the strings
HELD = {
    "opening": 52,
    "theme": 62,
    "theme goes on": 68,
    "fog": 54,
    "celesta": 58,
    "bassoon": 60,
    "song": 62,
    "strings": 60,
    "no answer": 42,
    "sooner": 70,
    "at once": 76,
    "end": 58,
}
WITHOUT_BASS = {"celesta", "no answer"}
LOWEST_CHORD, LOWEST_BASS = 52, 38
# In the first and last bars no bass goes below G2
EDGES = {"opening": 43, "end": 43}
EARLY = 0.25  # beats, because the strings speak late
HEARD = 0.5  # beats, from which on a semitone between two parts would be heard
WAVE = 8  # beats in which the strings swell and fade
EBB, FLOOD = 84, 118  # their expression


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, 0, seed=1909)
    for part, keys in EVEN.items():
        score.strike_harder(part, keys)
    for part, section, text, velocity, touch in PLAYED:
        score.line(part, score.sections[section], text, velocity, touch)
    accompany(score)
    return score


def accompany(score: Score) -> None:
    """The chords of the strings and the basses below them, in slow waves."""
    played = [
        (beat, beat + length, number)
        for _, beat, length, number in score.written()
        if length >= HEARD
    ]
    last = None
    for bar in range(len(score.bars)):
        section = score.section(bar)
        velocity = HELD[section]
        for low, tones, start, length in score.chords(bar):
            at = max(0, bar * BEATS + start - EARLY)
            rubbing = {
                (number + side) % 12
                for begin, end, number in played
                if begin + HEARD <= at + length and end >= at + HEARD
                for side in (-1, 1)
            }
            kept = [tone for tone in tones if tone not in rubbing]
            last = voicing(kept, LOWEST_CHORD, last)
            for note in last:
                score.note("strings", Stroke(at, length, note, velocity), 0.015)
            if section not in WITHOUT_BASS:
                note = lowest(low, EDGES.get(section, LOWEST_BASS))
                score.note("low strings", Stroke(at, length, note, velocity), 0.015)
    _swell(score, ("strings", "low strings"))


def _swell(score: Score, parts: tuple[str, ...]) -> None:
    for beat in range(len(score.bars) * BEATS):
        height = math.sin(math.pi * (beat % WAVE + 0.5) / WAVE)
        for part in parts:
            level = EBB + (FLOOD - EBB) * height
            score.control(part, score.seconds(beat), EXPRESSION, level)


def strings(part: str, level: float, pan: float, low: float, high: float) -> Track:
    """A section of the strings."""
    sound = sampled(part, SLOW_STRINGS)
    return Track(sound, level, room=0.42, low=low, high=high, pan=pan, width=0.35)


MIX = Mix(
    tracks={
        "horn": Track(
            sampled("horn", HORN), -18.5, room=0.38, low=90, pan=-0.08, width=0.35
        ),
        "bassoon": Track(
            sampled("bassoon", BASSOON), -20, room=0.35, low=90, pan=0.12, width=0.3
        ),
        "walking": Track(
            sampled("walking", BASSOON), -26.5, room=0.35, low=70, pan=0.2, width=0.3
        ),
        "celesta": Track(
            sampled("celesta", CELESTA),
            -19,
            room=0.48,
            low=200,
            high=7000,
            pan=0.1,
            width=0.5,
        ),
        "waves": Track(
            sampled("waves", CELESTA),
            -23,
            room=0.6,
            low=200,
            high=6000,
            pan=0.2,
            width=0.5,
        ),
        "high strings": strings("high strings", -19.5, 0, 200, 4500),
        "strings": strings("strings", -24.5, -0.1, 130, 3500),
        "inner strings": strings("inner strings", -24.5, 0.2, 120, 3500),
        "low strings": strings("low strings", -26, 0, 50, 1500)._replace(width=0.4),
    },
    gains=(
        (0, 0.5),
        (8, 0),
        (64, 0),
        (65, 2.5),
        (71, 2.5),
        (72, 0),
        (80, -0.5),
        (88, -0.5),
        (89, 0),
        (94, -0.8),
        (96, -2.5),
    ),
    room=2.8,
    ring=3.5,
)

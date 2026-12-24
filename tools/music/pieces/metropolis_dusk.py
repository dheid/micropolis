"""The metropolis at dusk "Air Rights": D major and B minor, 84 BPM, 96 bars.

Boom bap hip-hop. Air rights are the empty space above a house, which its owner can
sell to a neighbor. Here the melody sells hers to the bass: a muted trumpet says
something short that falls, and leaves the rest of the time to a fretless bass, which
has the longest lines of the piece. The harmony sinks like the sun, F sharp, F, E,
E flat, D. Bars from 1:

- 1-8 opening: a loop of the vibraphone alone; from bar 5 the bass finds its way in
- 9-16 the theme on the muted trumpet, the bass answers in every second bar
- 17-24 the theme goes on, the vibraphone answers too
- 25-32 the bass has the floor, two short chords of muted trumpets in each bar
- 33-40 the theme climbs on the vibraphone, the trumpet comments low, long bass notes
- 41-56 solo of the vibraphone, the short chords come back in its second half
- 57-68 B minor: a long melody of the trumpet, the beat is half as fast
- 69-76 the skyline in silhouette: no beat and no bass, a far trumpet and the
  vibraphone take turns; the last word before the theme belongs to the bass
- 77-88 the last theme with a second trumpet, the fullest passage
- 89-96 end: the drums leave, the bass says goodbye high up

The leitmotif, in D major D E F# A, hidden: syncopated over E minor, where it is the
seventh, root, ninth and eleventh, in the first bar of the solo, bar 41 (disguise 3),
and backwards, one note in each bar of the vibraphone in bars 89-92 (6).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from bending import slide_bass
from fm import Envelope, FmVoice, Operator
from palette import VIBRAPHONE, echo, sampled
from score import BEATS, Instrument, Score, Stroke, Touch
from studio import Mix, Track

TITLE = "Air Rights"
TEMPO = 84
SLOWEST = 63  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.12
FRETLESS_BASS, MUTED_TRUMPET = 35, 59  # programs
STANDARD_KIT, DUSTY_KIT = 0, 32
KEYS = {"kick": 36, "snare": 38, "stick": 37, "hat": 42}

FORM = [
    ("opening", "Gadd6|Em7|Gadd6|Dsus|Gmaj9|F#m7 Fmaj9|Em9|Ebmaj9"),
    ("theme", "Dmaj9|Dmaj9|Bm9|Bm9 E9|Gmaj9|F#m7 Fmaj9|Em9|Ebmaj9"),
    ("theme goes on", "Dmaj9|Am7 D7b9|Gmaj9|Gm6|F#m7|Fmaj9|Em9|A9sus"),
    ("bass", "Gmaj9|C9|F#m7|B7b9|Em9|A9sus|Dmaj9|Ebmaj9"),
    ("theme climbs", "Dmaj9|D9|Gmaj9|Gm69|F#m7|Fmaj9|Em9|Ebmaj9"),
    ("solo", "Em9|A9sus|Dmaj9|Bm9|Em9|F#7|Bm9|E9"),
    ("solo goes on", "Gmaj9|Gm69|F#m7|B7b9|Em9|C9|C#m7b5|F#7"),
    (
        "middle",
        ("Bm9|Gmaj9|C#m7b5|F#7|Bm9|Am7 D9|Gmaj9|Gm69|Em9|Cmaj9|Em9|A9sus"),
    ),
    ("silhouette", "Dmaj9|Bbmaj9|Gmaj9|Gm6|Dadd6/F#|Fmaj9|Em9|A7"),
    (
        "last",
        (
            "Dmaj9|Dmaj9|Bm7|Bm9 E9|Gmaj9|F#m7 Fmaj9|Em9|Ebmaj9|"
            "Gmaj9|Gm6|Dadd6/F# Fmaj9|Em7 A9sus"
        ),
    ),
    ("end", "Dmaj9|Bm9|Gadd6|Em7|Gadd6|Em7|Gadd6|Dsus"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r .5 B4 .5 D5 .5 E5 .5 D5 .5 B4 .5 A4 1|G4 1.5 A4 .5 B4 1 r 1
r .5 B4 .5 D5 .5 E5 .5 G5 .5 D5 .5 E5 1|A4 2.5 r 1.5
r .5 B4 .5 D5 .5 F#5 .5 E5 .5 D5 .5 B4 1|A4 1 C#5 1 C5 1 A4 1
B4 1.5 G4 .5 F#4 1 r 1|r 4"""
THEME = """\
r .5 A4 .5 C#5 .75 B4 .25 A4 .5 F#4 1.5|r 4
r .5 A4 .5 C#5 .75 D5 .25 B4 .5 F#4 1.5|r 2.5 G#4 .5 B4 1
D5 1 B4 .5 A4 .5 F#4 1.5 r .5|r .5 A4 .5 C#5 1 C5 1 A4 1
B4 1.5 G4 .5 F#4 1 r 1|r 1 G4 .5 Bb4 .5 D5 1.5 r .5"""
THEME_GOES_ON = """\
r .5 A4 .5 C#5 .75 B4 .25 A4 .5 F#4 1.5|r 2 F#4 .5 A4 .5 C5 1
B4 1.5 D5 .5 A4 .5 F#4 1 r .5|r 1 Bb4 .5 A4 .5 E4 1.5 r .5
r .5 C#5 .5 E5 .75 C#5 .25 A4 .5 F#4 1.5|r 1.5 E4 .5 G4 .5 A4 .5 C5 1
B4 1 G4 .5 F#4 .5 D4 1.5 r .5|E4 2 r 2"""
THEME_ANSWERS = """\
r 4|r 4
r 4|r 2.5 G4 .5 Bb4 .5 D5 .5
r 4|r 4
r 4|r 2 D5 .5 B4 .5 G4 1"""
CLIMBS = """\
r .5 A4 .5 C#5 .75 B4 .25 A4 .5 F#5 1.5|E5 .5 C5 .5 A4 1 r 2
r .5 B4 .5 D5 .75 C#5 .25 B4 .5 A5 1.5|G5 .5 E5 .5 Bb4 1 r 2
r .5 C#5 .5 E5 .75 C#5 .25 B4 .5 A4 1.5|r 1 G4 .5 A4 .5 C5 .5 E5 .5 G5 1
F#5 1 D5 .5 B4 .5 G4 1.5 r .5|r 1 Bb4 .5 D5 .5 F5 1 D5 1"""
CLIMBS_COMMENTS = """\
r 4|r 2.5 F#4 .5 E4 1
r 4|r 2.5 E4 .5 D4 1
r 4|r 4
r 4|r 4"""
SOLO = """\
r .5 D5 .5 r .25 E5 .5 F#5 .5 A5 1.25 r .5|r 1 G5 .25 E5 .25 D5 .5 B4 .5 D5 .5 r 1
A5 .5 F#5 .25 E5 .25 r .5 C#5 .5 E5 .5 F#5 .25 E5 .25 C#5 .5 A4 .5
r 1.5 F#4 .25 A4 .25 B4 .25 C#5 .25 D5 .5 F#5 1
G5 .75 F#5 .25 D5 .5 B4 .5 r .5 A#4 .25 B4 .25 D5 .5 G5 .5|E5 1 C#5 .5 A#4 .5 r 2
r .5 F#5 .25 E5 .25 D5 .25 C#5 .25 B4 .5 r .5 D5 .5 A5 1
G#5 .5 F#5 .25 D5 .25 B4 .5 G#4 .5 r 2"""
SOLO_GOES_ON = """\
B5 .5 r .25 A5 .25 B5 .5 F#5 .5 r .5 D5 .25 F#5 .25 A5 .5 G5 .5
r .5 Bb4 .5 D5 .25 E5 .25 G5 .5 A5 .5 E5 .5 r 1
C#5 .25 E5 .25 F#5 .25 A5 .25 r .5 B5 .5 A5 .75 F#5 .25 E5 1
D#5 .5 F#5 .5 C5 .5 A4 .5 r 2
r .25 B4 .25 D5 .25 E5 .25 G5 .5 F#5 .5 r .25 E5 .25 D5 .25 B4 .25 G4 1
E4 .25 G4 .25 Bb4 .25 D5 .25 E5 .5 G5 .5 A5 1 r 1
G5 .5 E5 .5 B4 .5 C#5 .5 E5 .5 G5 .5 B5 1|A#5 1 E5 .5 C#5 .5 A#4 1 r 1"""
MIDDLE = """\
D5 2.5 C#5 .5 B4 1|A4 1.5 B4 .5 F#4 1 r 1
r 1 G4 1 B4 1 E5 1|C#5 2 A#4 1 r 1
D5 2.5 C#5 .5 F#4 1|r .5 C5 .5 B4 .5 G4 .5 F#4 1 r 1
B4 1.5 D5 .5 F#4 2|E4 1.5 Bb4 .5 A4 1 r 1
r 1 D5 1 E5 .5 D5 .5 B4 1|G4 1.5 A4 .5 B4 2
G4 1.5 F#4 .5 D4 2|E4 2.5 r 1.5"""
MIDDLE_ANSWERS = """\
r 4|r 3 D5 .5 F#5 .5
r 4|r 3 E5 .5 C#5 .5
r 4|r 3 E5 .5 F#5 .5
r 4|r 3 D5 .5 E5 .5
r 4|r 4
r 4|r 2.5 G5 .5 E5 .5 D5 .5"""
FAR = """\
r .5 A4 .5 C#5 .75 B4 .25 A4 .5 F#4 1.5|r 4
r .5 B4 .5 D5 .75 B4 .25 A4 .5 F#4 1.5|r 4
r .5 A4 .5 C#5 .75 A4 .25 F#4 .5 E4 1.5|r 4
r 4|r 4"""
SILHOUETTE = """\
r 4|r 1 D5 1 F5 1 A5 1
r 4|r 1 Bb4 1 E5 1 D5 1
r 4|r 1 C5 1 E5 1 G5 1
r 1 F#5 1 D5 1 B4 1|C#5 2 r 2"""
LAST = """\
r .5 A4 .5 C#5 .75 B4 .25 A4 .5 F#4 1.5|r 4
r .5 A4 .5 C#5 .75 D5 .25 B4 .5 F#4 1.5|r 2.5 G#4 .5 B4 1
D5 1 B4 .5 A4 .5 F#4 1.5 r .5|r .5 A4 .5 C#5 1 C5 1 A4 1
B4 1.5 G4 .5 F#4 1 r 1|r 1 G4 .5 Bb4 .5 D5 1.5 r .5
r .5 B4 .5 D5 .75 C#5 .25 B4 .5 A4 1.5|r .5 Bb4 .5 D5 .75 Bb4 .25 A4 .5 E4 1.5
F#4 .5 A4 .5 D5 1 C5 1 A4 1|G4 1 B4 .5 D5 .5 B4 1 r 1"""
SECOND_VOICE = """\
r .5 F#4 .5 A4 .75 F#4 .25 E4 .5 C#4 1.5|r 4
r .5 F#4 .5 A4 .75 B4 .25 F#4 .5 D4 1.5|r 2.5 E4 .5 G#4 1
B4 1 G4 .5 F#4 .5 D4 1.5 r .5|r .5 F#4 .5 A4 1 A4 1 E4 1
G4 1.5 E4 .5 D4 1 r 1|r 1 Eb4 .5 G4 .5 Bb4 1.5 r .5
r .5 G4 .5 B4 .75 A4 .25 G4 .5 F#4 1.5|r .5 G4 .5 Bb4 .75 G4 .25 E4 .5 Bb3 1.5
D4 .5 F#4 .5 B4 1 A4 1 E4 1|E4 1 G4 .5 G4 .5 E4 1 r 1"""
LAST_ANSWERS = """\
r 4|r 2 C#5 .25 E5 .25 F#5 .5 E5 .5 C#5 .5
r 4|r 1 A5 .5 F#5 .5 r 2
r 4|r 4
r 3 D5 .5 F#5 .5|r 4
r 3 F#5 .5 D5 .5|r 3 G5 .5 E5 .5
r 4|r 3 E5 .5 D5 .5"""
# the leitmotif backwards, one note in each bar
END = """\
A4 3 r 1|F#4 3 r 1
E4 3 r 1|D4 3 r 1
r .5 B4 .5 D5 .5 E5 .5 D5 .5 B4 .5 A4 1|G4 2 r 2
r .5 B4 .5 D5 .5 E5 .5 D5 2|A4 4"""
END_TRUMPET = """\
r 2 C#5 .75 B4 .25 A4 .5 F#4 .5|r 4
r 2 D5 .75 B4 .25 A4 .5 F#4 .5|r 4
r 4|r 1 B4 .75 A4 .25 G4 .5 E4 1.5
r 4|r 4"""
LEADS = {
    "opening": OPENING,
    "theme": THEME,
    "theme goes on": THEME_GOES_ON,
    "theme climbs": CLIMBS,
    "solo": SOLO,
    "solo goes on": SOLO_GOES_ON,
    "middle": MIDDLE,
    "silhouette": FAR,
    "last": LAST,
    "end": END,
}

# The bass, written out where it answers the melody
OPENING_BASS = """\
G2 2 r .5 D3 .5 F#3 .5 D3 .5|F#2 1.5 C#3 .5 F2 1.5 C3 .5
E2 2 r .5 B2 .25 D3 .25 E3 .5 B2 .5|Eb2 1.5 Bb2 .5 D3 .5 Bb2 .5 G2 .5 F2 .5"""
THEME_BASS = """\
D2 .75 D2 .25 r .5 A2 .5 r .5 B2 .25 A2 .25 F#2 .5 E2 .5
D2 1 r .25 A2 .25 D3 .5 F#3 .75 E3 .25 D3 .5 A2 .5
B1 .75 B1 .25 r .5 F#2 .5 r .5 A2 .25 B2 .25 F#2 .5 D2 .5
B1 1 F#2 .5 B2 .5 E2 1 G#2 .25 B2 .25 D3 .5
G2 .75 G2 .25 r .5 D3 .5 r .5 B2 .5 A2 .25 G2 .25 F#2 .5
F#2 1 r .5 C#3 .5 F2 1 r .5 C3 .5
E2 .75 E2 .25 r .5 B2 .5 r .5 D3 .5 E3 .5 B2 .5
Eb2 1 Bb2 .5 D3 .5 r .5 F3 .25 D3 .25 Bb2 .5 G2 .5"""
GOING_ON_BASS = """\
D2 .75 D2 .25 r .5 A2 .5 r .5 C#3 .25 D3 .25 A2 .5 F#2 .5
A2 1 E3 .5 C3 .5 D2 1 F#2 .5 C3 .5
G2 .75 G2 .25 r .5 B2 .5 D3 .5 r .5 F#3 .5 D3 .5
G2 1 r .25 D3 .25 Bb2 .5 r .5 G2 .5 A2 .25 Bb2 .25 D3 .5
F#2 .75 F#2 .25 r .5 C#3 .5 r .5 E3 .25 C#3 .25 A2 .5 F#2 .5
F2 1 r .5 C3 .5 E3 .75 C3 .25 A2 .5 F2 .5
E2 .75 E2 .25 r .5 B2 .5 r .5 G2 .25 B2 .25 D3 .5 B2 .5
A2 1 r .5 E3 .5 G3 .75 E3 .25 D3 .5 B2 .5"""
BASS_SPEAKS = """\
G2 .75 r .25 D3 .5 F#3 .75 E3 .25 D3 .5 B2 1
C3 .75 r .25 G3 .5 Bb3 .75 A3 .25 G3 .5 E3 1
F#2 .75 r .25 C#3 .5 E3 .75 F#3 .25 A3 .5 F#3 1
B2 .75 r .25 D#3 .5 F#3 .5 A3 .5 C4 .5 A3 1
E2 .5 E3 .5 r .5 G3 .75 F#3 .25 E3 .5 B2 1
A2 .5 A3 .5 r .5 G3 .75 E3 .25 D3 .5 B2 1
D3 .75 r .25 A3 .5 C#4 .75 B3 .25 A3 .5 F#3 1
Eb3 1 D3 .5 Bb2 .5 G2 .5 F2 .5 Eb2 1"""
CLIMBS_BASS = """\
D2 2.5 A2 .5 D3 1|C3 1.5 A2 .5 F#2 1 D2 1
G2 2.5 D3 .5 G3 1|G2 1.5 Bb2 .5 D3 1 G2 1
F#2 2.5 C#3 .5 E3 1|F2 1.5 A2 .5 C3 1 F2 1
E2 2.5 B2 .5 E3 1|Eb2 1.5 Bb2 .5 D3 .5 Bb2 .5 G2 .5 E2 .5"""
MIDDLE_BASS = """\
B1 2.5 F#2 .5 A2 1|G2 2 r .5 D3 .5 B2 .5 G2 .5
C#3 2 B2 1 G2 1|F#2 2.5 A#2 .5 C#3 .5 E3 .5
B2 2.5 A2 .5 F#2 1|A2 1.5 E2 .5 D2 1.5 F#2 .5
G2 2 r .5 B2 .5 D3 .5 B2 .5|G2 2 r .5 Bb2 .5 D3 .5 E3 .5
E3 1.5 D3 .5 B2 1 G2 1|C3 2 r .5 G2 .5 E2 .5 D2 .5
E2 2.5 B2 .5 D3 .5 E3 .5|A2 2.5 r 1.5"""
LAST_WORD = "r 1.5 A2 .5 C#3 .25 E3 .25 G3 .5 E3 .5 C#3 .5"
LAST_BASS = """\
D2 .75 D2 .25 r .5 A2 .5 r .5 B2 .25 A2 .25 F#2 .5 E2 .5
D2 .75 D2 .25 r .5 A2 .5 D3 .5 A3 .75 F#3 .25 D3 .5
B1 .75 B1 .25 r .5 F#2 .5 r .5 A2 .25 B2 .25 D3 .5 B2 .5
B1 .75 F#2 .25 B2 .5 D3 .5 E2 .75 B2 .25 D3 .5 E3 .5
G2 .75 G2 .25 r .5 D3 .5 r .5 F#3 .25 D3 .25 B2 .5 G2 .5
F#2 .75 F#2 .25 C#3 .5 E3 .5 F2 .75 F2 .25 C3 .5 E3 .5
E2 .75 E2 .25 r .5 B2 .5 E3 .5 G3 .25 E3 .25 D3 .5 B2 .5
Eb2 .75 Eb2 .25 Bb2 .5 D3 .5 r .5 G3 .25 F3 .25 D3 .5 Bb2 .5
G2 .75 G2 .25 r .5 D3 .5 r .5 B2 .25 D3 .25 G3 .5 D3 .5
G2 .75 G2 .25 r .5 Bb2 .5 r .5 D3 .25 E3 .25 D3 .5 Bb2 .5
F#2 .75 F#2 .25 A2 .5 D3 .5 F2 .75 F2 .25 A2 .5 C3 .5
E2 .75 B2 .25 D3 .5 B2 .5 A2 .75 E3 .25 G3 .5 A2 .5"""
END_BASS = """\
D2 1.5 A2 .5 D3 1 F#2 1|B2 1.5 F#2 .5 D3 .5 F#3 .5 E3 .5 D3 .5
G2 1.5 D3 .5 B2 1 G2 1|E3 1.5 D3 .5 B2 .5 D3 .5 E3 .5 G3 .5
G2 3 r 1|r 4
G3 1 E3 .5 D3 .5 B2 2|D3 4"""

RINGING = Touch(1.1, 3, 0.02, 0.008)
SOLOING = Touch(1, 4, 0.01, 0.006)
LAZY = Touch(0.9, 3, 0.05, 0.01)
PLUCKED = Touch(0.92, 4, 0.01, 0.005)
# Who plays what: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("vibraphone", "opening", 0, OPENING, 56, RINGING),
    ("bass", "opening", 4, OPENING_BASS, 88, PLUCKED),
    ("trumpet", "theme", 0, THEME, 56, LAZY),
    ("bass", "theme", 0, THEME_BASS, 94, PLUCKED),
    ("trumpet", "theme goes on", 0, THEME_GOES_ON, 57, LAZY),
    ("vibraphone", "theme goes on", 0, THEME_ANSWERS, 50, RINGING),
    ("bass", "theme goes on", 0, GOING_ON_BASS, 94, PLUCKED),
    ("bass", "bass", 0, BASS_SPEAKS, 104, PLUCKED),
    ("vibraphone", "theme climbs", 0, CLIMBS, 58, RINGING),
    ("trumpet", "theme climbs", 0, CLIMBS_COMMENTS, 50, LAZY),
    ("bass", "theme climbs", 0, CLIMBS_BASS, 92, PLUCKED),
    ("vibraphone", "solo", 0, SOLO, 58, SOLOING),
    ("vibraphone", "solo goes on", 0, SOLO_GOES_ON, 60, SOLOING),
    ("trumpet", "middle", 0, MIDDLE, 57, LAZY),
    ("vibraphone", "middle", 0, MIDDLE_ANSWERS, 48, RINGING),
    ("bass", "middle", 0, MIDDLE_BASS, 92, PLUCKED),
    ("far trumpet", "silhouette", 0, FAR, 54, LAZY),
    ("vibraphone", "silhouette", 0, SILHOUETTE, 54, RINGING),
    ("bass", "silhouette", 7, LAST_WORD, 92, PLUCKED),
    ("trumpet", "last", 0, LAST, 58, LAZY),
    ("second trumpet", "last", 0, SECOND_VOICE, 54, LAZY),
    ("vibraphone", "last", 0, LAST_ANSWERS, 54, RINGING),
    ("bass", "last", 0, LAST_BASS, 96, PLUCKED),
    ("vibraphone", "end", 0, END, 54, RINGING),
    ("trumpet", "end", 0, END_TRUMPET, 50, LAZY),
    ("bass", "end", 0, END_BASS, 86, PLUCKED),
]

# The soft chords of the vibraphone, by section, for bars that come in turn
Rhythm = list[Hit]
HELD: list[Rhythm] = [[Hit(0, 3.9, 50)]]
LEANING: list[Rhythm] = [
    [Hit(0, 1.8, 52), Hit(2.5, 1.4, 46)],
    [Hit(0.5, 1.4, 48), Hit(2, 1.8, 52)],
]
COMPING: list[Rhythm] = [
    [Hit(0, 1.3, 52), Hit(1.5, 0.4, 44), Hit(2.75, 1.1, 50)],
    [Hit(0.5, 1.4, 50), Hit(2, 0.4, 44), Hit(2.75, 1.1, 50)],
]
CHORDS: dict[str, list[Rhythm]] = {
    "opening": HELD,
    "theme": LEANING,
    "theme goes on": COMPING,
    "middle": [[Hit(0, 1.9, 50), Hit(2, 1.9, 44)]],
    "silhouette": HELD,
    "last": COMPING,
    "end": HELD,
}
# The short chords of three muted trumpets
SHORT: list[Rhythm] = [
    [Hit(1.5, 0.3, 54), Hit(3.5, 0.3, 50)],
    [Hit(1.5, 0.3, 54), Hit(2.25, 0.2, 46), Hit(3.5, 0.3, 50)],
]
STABS: dict[str, list[Rhythm]] = {
    "bass": SHORT,
    "theme climbs": [[Hit(3.5, 0.3, 50)], []],
    "solo goes on": [[Hit(0, 0.3, 50), Hit(1.5, 0.3, 54)], [Hit(3.5, 0.3, 50)]],
    "last": [[], [Hit(0.5, 0.3, 48), Hit(1.5, 0.3, 54)]],
}
LOWEST_CHORD, LOWEST_STAB = 55, 57
ROLL = 0.015  # beats between the notes of a chord

# The bass below the solo: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
SOLO_BASS: list[Figure] = [
    (
        [
            Hit(0, 0.7, 88),
            Hit(0.75, 0.2, 68),
            Hit(1.5, 0.9, 80),
            Hit(3, 0.4, 74),
            Hit(3.5, 0.45, 76),
        ],
        [0, 0, 7, 10, LEADING],
    ),
    (
        [Hit(0, 1.2, 88), Hit(1.5, 0.4, 76), Hit(2.25, 0.7, 82), Hit(3.5, 0.45, 76)],
        [0, 12, 7, LEADING],
    ),
]
LOWEST_BASS = 34
SLIDES = 3  # every so many notes of the bass slide, if they are long

# Drums in sixteenths, see score.steps()
BOOM_BAP = {
    "kick": ["x..g....o.x.....", "x.....g.o.x..o.."],
    "snare": ["....x.......x..g", "....x..g....x..."],
    "hat": ["x.o.x.o.x.o.x.og", "x.o.x.ogx.o.x.o."],
}
FULLER = BOOM_BAP | {
    "kick": ["x..o....o.x..g..", "x..o..g.o.x..o.."],
    "snare": ["....x..g.g..x..g", "....x..g....x.g."],
}
HALF_TIME = {
    "kick": ["x.........g.....", "x.....g.......o."],
    "snare": ["........x.......", "........x......g"],
    "hat": ["o.g.o.g.o.g.o.g."],
}
DRUMS: Patterns = {
    "theme": BOOM_BAP,
    "theme goes on": BOOM_BAP | {"stick": ["", "..........g..g.."]},
    "bass": BOOM_BAP
    | {"kick": ["x..g......x.....", "x.........x..o.."], "stick": ["......g...g....."]},
    "theme climbs": BOOM_BAP | {"hat": ["o...o...o...o...", "o...o...o...o.g."]},
    "solo": {
        "kick": ["x..g....o.x.....", "x.....g...x....."],
        "stick": ["....x.......x...", "....x..g....x..."],
        "hat": ["o.g.o.g.o.g.o.gg", "o.g.o.ggo.g.o.g."],
    },
    "solo goes on": BOOM_BAP,
    "middle": HALF_TIME,
    "last": FULLER,
    "end": {
        "kick": ["x.........o.....", "x..............."],
        "stick": ["....o.......o..."],
        "hat": ["o...o...o...o..."],
    },
}
OFF = ""  # a drum that rests in a bar
SILENT = {"kick": OFF, "stick": OFF, "hat": OFF}
FILLS: Fills = {
    ("opening", 6): {"hat": "g...g...g...g..."},
    ("opening", 7): {"hat": "o.g.o.g.o.g.o...", "snare": "..........g.o.xo"},
    ("theme", 7): {"kick": "x.....g.........", "snare": "....x.....g.x.oo"},
    ("theme goes on", 7): {"kick": "x...............", "hat": "x.o.x.o.x......."},
    ("bass", 7): {"kick": "x.......x.......", "snare": "....x.......o.xx"},
    ("theme climbs", 7): {"snare": "....x..g..g.x...", "hat": "o...o...o......."},
    ("solo", 7): {"stick": "....x.....", "snare": "..........g.o.xo"},
    ("solo goes on", 3): {"snare": "....x..g..o.x.g."},
    ("solo goes on", 7): {"kick": "x...............", "snare": "....x..........."},
    ("middle", 11): {
        "kick": "x...............",
        "snare": OFF,
        "hat": "o...o...",
    },
    ("silhouette", 7): {"snare": "............o.xo"},
    ("last", 3): {"snare": "....x..g..o.x.go"},
    ("last", 7): {"kick": "x.....g.........", "snare": "....x.....g.x.oo"},
    ("last", 11): {"snare": "....x..g....x..."},
    ("end", 3): {"kick": "x...............", "stick": "....o...........", "hat": OFF},
    ("end", 4): SILENT,
    ("end", 5): SILENT,
    ("end", 6): SILENT,
    ("end", 7): SILENT,
}
# D4 E4 A4: the tonic without its third, as every piece of the city may end
LAST_CHORD = (62, 64, 69)


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1916)
    for part, section, bar, text, velocity, touch in PLAYED:
        first = score.sections[section] + bar
        score.line(part, first, text, velocity, touch)
        if part == "vibraphone":
            score.line("bars", first, text, velocity, touch)
    accompany(score)
    slide_bass(score, "bass", SLIDES)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The chords of vibraphone and trumpets, and the bass below the solo."""
    band = Band(score, LEADS)
    last = len(score.bars) - 1
    for bar in range(last):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in CHORDS:
            rhythm = CHORDS[section][number % len(CHORDS[section])]
            band.chords("chords", bar, rhythm, LOWEST_CHORD, ROLL)
        if section in STABS:
            rhythm = STABS[section][number % len(STABS[section])]
            band.chords("stabs", bar, rhythm, LOWEST_STAB, 0)
        if section.startswith("solo"):
            strokes, above = SOLO_BASS[number % len(SOLO_BASS)]
            band.bass(bar, strokes, above, LOWEST_BASS)
    for note in LAST_CHORD:
        score.note("chords", Stroke(last * BEATS, BEATS, note, 48), 0.004)


def trumpet(part: str, level: float, room: float, high: float, pan: float) -> Track:
    """A muted trumpet, darker the farther away it is."""
    sound = sampled(part, MUTED_TRUMPET)
    return Track(sound, level, room=room, low=170, high=high, pan=pan)


def drum(part: str, kit: int, level: float, low: float, high: float) -> Track:
    """A drum of a kit of the soundfont."""
    sound = Instrument(part, kit, 110, 64, drums=True)
    return Track(sound, level, room=0.18, low=low, high=high)


# the soundfont has the vibraphone without its overtone two octaves above the note
BARS = FmVoice(Operator(4, 1, Envelope(0.003, 0.18, 0.12, 0.2)), Operator(1, 0))
MIX = Mix(
    tracks={
        "trumpet": trumpet("trumpet", -19, 0.3, 6000, 0.05)._replace(
            echo=echo(TEMPO, 0.25, 0.12)
        ),
        "second trumpet": trumpet("second trumpet", -23, 0.35, 4500, -0.2),
        "far trumpet": trumpet("far trumpet", -21, 0.8, 2800, 0.2)._replace(
            echo=echo(TEMPO, 0.45, 0.35)
        ),
        "stabs": trumpet("stabs", -26, 0.3, 4000, -0.25),
        "vibraphone": Track(
            sampled("vibraphone", VIBRAPHONE),
            -18.5,
            room=0.35,
            low=170,
            pan=-0.08,
            width=0.7,
            echo=echo(TEMPO, 0.3, 0.16),
        ),
        "bars": Track(BARS, -29, room=0.35, low=400, high=7000, pan=-0.08),
        "chords": Track(
            sampled("chords", VIBRAPHONE), -26, room=0.4, low=150, pan=0.15, width=0.7
        ),
        "bass": Track(sampled("bass", FRETLESS_BASS), -20.5, low=35, width=0.2),
        "kick": drum("kick", DUSTY_KIT, -22.8, 40, 3500),
        "snare": drum("snare", DUSTY_KIT, -24, 140, 5500),
        "stick": drum("stick", DUSTY_KIT, -28.5, 200, 5000)._replace(pan=-0.1),
        "hat": drum("hat", STANDARD_KIT, -36, 1500, 7500)._replace(pan=0.2),
    },
    gains=(
        (0, -4),
        (3, -4),
        (8, 0),
        (68, 0),
        (69, -1.5),
        (75, -1.5),
        (76, 0.8),
        (88, 0.8),
        (90, 0),
        (92, 0),
        (94, -4),
        (96, -6.5),
    ),
    room=1.8,
    ring=2.6,
)

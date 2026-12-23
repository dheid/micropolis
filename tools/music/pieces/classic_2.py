"""The second piece of the classic mode "Zoning Meeting": A minor and C major, 108 BPM.

Dry funk that opens into synth pop, 116 bars. A meeting over a plan: short remarks go
round the table, and now and then all of them see the whole city. An FM lead has the
word, the saxophone answers. Bars from 1:

- 1-8 opening: an FM bell over FM keys, from bar 5 bass and hat
- 9-16 the groove: a short motif of the lead, answers of the saxophone, brass
- 17-24 a second strain without the motif: now the saxophone asks
- 25-32 C major: a wide melody of the saxophone, the lead softly with it, pad
- 33-40 the lead takes over with a melody of its own, higher
- 41-48 bass and drums alone, at the end the keys
- 49-56 the motif in another rhythm, low on the saxophone; the lead answers
- 57-64 solo of the lead in calm phrases
- 65-72 electronic excursion by way of A flat: bell, arpeggio and pad, no drums
- 73-80 the same with an even, light beat; first the saxophone, then the lead
- 81-88 the second strain again, on the lead, with brass
- 89-104 the last pop section: a new melody of the lead, the saxophone as second voice,
  brass; then both take turns and end together
- 105-116 end: the motif once more, the players leave, the bell comes back

The leitmotif, in A minor C D E G, hidden: the bass in even half notes in bars 25-26
(disguise 1), the top notes of the arpeggio, one in each half bar, in bars 67-68 (5) and
one note in each bar of the inner voice in bars 97-100 (2).
"""

from arrange import LEADING, Band, Fills, Hit, Patterns, drums
from bending import Saxophone
from fm import Envelope, FmVoice, Operator
from palette import PAD, echo, sampled
from score import BEATS, Instrument, Score, Stroke, Touch, pitch
from studio import Mix, Track

TITLE = "Zoning Meeting"
TEMPO = 108
SLOWEST = 82  # beats per minute at the very end
SLOWING = 4  # bars at the end, in which the tempo falls
SWING = 0.02
SLAP_BASS, BRASS, ALTO = 36, 61, 65
STANDARD_KIT, ROOM_KIT = 0, 8
KEYS = {"kick": 36, "snare": 38, "hat": 42, "open": 46, "shaker": 70}

FORM = [
    ("opening", "A9sus|Em7|A9sus|Em7|Am9|D9|Fmaj9|E9sus"),
    ("groove", "Am9|Am9 D9|Fmaj9|Em7|Am9|Am9 D9|Bbmaj9|E9sus"),
    ("strain", "Dm9|G9sus|Cmaj9|Fmaj9|Bm7b5|E7b9|Am9|D9"),
    (
        "pop",
        ("Cadd6 Gadd6/D|Cmaj9/E G9sus|Am7|Fmaj9 G9sus|Am7 Em7|Fmaj9 G9sus|Dm9|E9sus"),
    ),
    (
        "pop higher",
        "Cadd6 Gadd6/B|Am7 Em7|Fmaj9|G9sus|Cadd6 Gadd6/B|Am7 D9|Fmaj9 G9sus|E9sus",
    ),
    ("break", "Am7|Am7|D9|Am7|Am7|Am7|Fmaj9|E9sus"),
    ("swapped", "Am9|Am9 D9|Fmaj9|Em7|Am9|Am9 D9|Bbmaj9|E9sus"),
    ("solo", "Am9|Am9|Dm9|Dm9|Fmaj9|Fmaj9|Bm7b5|E7b9"),
    ("excursion", "Abmaj9|Bb|Cadd6|Cadd6|Abmaj9|Bb|Gm7|G9sus"),
    ("pulse", "Abmaj9|Bb|Cadd6|Am7|Abmaj9|Bb|Dm7|E9sus"),
    ("trade", "Dm9|G9sus|Cmaj9|Fmaj9|Bm7b5|E7b9|Am9 D9|Fmaj9 G9sus"),
    (
        "last",
        (
            "Cadd6 Gadd6/B|Am7 Em7|Fmaj9 Cadd6/E|Dm9 G9sus|"
            "Cadd6 Gadd6/B|Am7 D9|Fmaj9 G9sus|Cadd6"
        ),
    ),
    (
        "together",
        ("Fmaj9 G9sus|Em7 Am7|Fmaj9 Cadd6/G|Cadd6|Fmaj9 G9sus|Em7 Am7|Dm7|E9sus"),
    ),
    ("end", "Am9|Am9 D9|Fmaj9|Em7|Am9|Fmaj9|Em7|A9sus|Em7|A9sus|Em7|A9sus"),
]

# Melodies, one bar between two |, see score.melody()
OPENING = """\
r .5 E5 .25 D5 .25 B4 .5 A4 .5 r 2|r .5 E5 .25 D5 .25 B4 .5 G4 .5 r 2
r .5 E5 .25 G5 .25 A5 .5 G5 .5 r 2|r .5 D5 .25 E5 .25 D5 .5 B4 1 r 1.5
r 4|r 2.5 C5 .25 D5 .25 F#5 .5 E5 .5
r 4|r .5 E5 .25 D5 .25 B4 .5 A4 .5 r 2"""
GROOVE = """\
E5 .25 r .25 G5 .25 E5 .5 D5 .25 C5 .5 r 2|r 4
E5 .25 r .25 G5 .25 E5 .5 C5 .25 A4 .5 r 2|r 4
E5 .25 r .25 G5 .25 A5 .5 G5 .25 E5 .5 r .5 D5 .25 C5 .25 r 1|r 4
F5 .5 D5 .25 C5 .25 r .5 A4 .5 D5 .5 C5 .25 A4 .75 r .5|B4 .75 A4 .25 B4 .5 r 2.5"""
GROOVE_ANSWERS = """\
r 4|r 1.5 A4 .25 C5 .25 D5 .75 E4 .25 F#4 .5 r .5
r 4|r 1.5 G4 .25 A4 .25 B4 .75 A4 .25 G4 .5 r .5
r 4|r 1 C5 .25 D5 .25 C5 .5 A4 .75 G4 .25 F#4 .5 r .5
r 4|r 2 E4 .25 F#4 .25 A4 .5 B4 .5 r .5"""
STRAIN = """\
r .5 A4 .25 C5 .25 A4 .5 F4 .5 D4 1 r 1|r 4
r .5 G4 .25 B4 .25 G4 .5 E4 .5 D4 1 r 1|r 4
D4 .5 F4 .5 A4 .5 B4 .5 r 2|G#4 .5 F4 .5 E4 1 r 2
C5 .75 B4 .25 G4 .5 E4 1.5 r 1|r 4"""
STRAIN_ANSWERS = """\
r 4|r .5 D5 .25 F5 .25 G5 .5 F5 .25 D5 .25 C5 .5 r 1.5
r 4|r .5 C5 .25 E5 .25 G5 .5 A5 .75 G5 .25 E5 .5 r 1
r 2 D5 .5 F5 .5 A5 .5 F5 .5|r 2 G#5 .5 F5 .5 D5 .5 B4 .5
r 4|r 1 A5 .5 F#5 .5 E5 .5 D5 .5 C5 .5 r .5"""
POP = """\
E4 1.5 G4 .5 B4 1.5 r .5|D5 1 B4 .5 G4 .5 A4 1.25 r .75
E4 1.5 G4 .5 C5 1.5 r .5|A4 .75 G4 .25 E4 .5 G4 .5 A4 .75 r 1.25
C5 1 B4 .5 A4 .5 G4 1 E4 .5 r .5|C5 .5 A4 .5 G4 .5 E4 .5 D4 1 r 1
F4 .5 A4 .5 C5 .5 B4 .75 A4 .25 F4 .75 r .75|B4 1.5 A4 .5 F#4 1 r 1"""
POP_HIGHER = """\
G5 1.5 E5 .5 D5 1 B4 .5 r .5|C5 1 E5 .5 G5 .5 B5 1 G5 .5 r .5
A5 1.5 G5 .5 E5 .5 C5 1 r .5|D5 .75 F5 .25 A5 .5 G5 1.5 r 1
G5 1 A5 .5 G5 .5 D5 1 B4 .5 r .5|C5 .5 E5 .5 A5 .5 E5 .5 F#5 1 D5 .5 r .5
C5 .5 A5 1 G5 .5 F5 .5 D5 .5 C5 .5 r .5|B4 1.5 D5 .5 F#5 1 r 1"""
BREAK = """\
A1 .5 r .25 A1 .25 A2 .25 r .5 G2 .25 E2 .5 r .5 G2 .5 G#2 .5
A2 .25 r .75 E2 .25 G2 .25 r .5 A2 .5 r 1.5
D2 .5 r .25 D2 .25 D3 .25 r .5 C3 .25 A2 .5 r .5 F#2 .5 G2 .5
A1 .5 r 1.5 C3 .25 A2 .25 G2 .25 r .25 E2 .5 G2 .5
A1 .5 r .25 A1 .25 A2 .25 r .5 G2 .25 A2 .5 C3 .25 r .25 D3 .5 E3 .5
r .5 E3 .25 D3 .25 C3 .5 A2 .5 r 1 G2 .25 r .25 A2 .5
F2 .5 r .25 F2 .25 F3 .25 r .5 E3 .25 C3 .5 r .5 A2 .5 F2 .5
E2 .5 r .25 E2 .25 B2 .5 D3 .5 r 1 F#2 .5 G2 .5"""
SWAPPED = """\
r .5 E4 .25 G4 .25 r .25 E4 .25 D4 .5 C4 .5 r 1.5|r 4
r .5 E4 .25 G4 .25 r .25 C5 .25 A4 .5 G4 1 r 1|r 4
E4 .5 G4 .5 r .5 A4 .25 G4 .25 E4 .5 D4 .5 r 1|r 4
F4 .5 A4 .25 C5 .25 A4 .5 F4 .5 D4 1 r 1|E4 .5 F#4 .5 B4 1 r 2"""
SWAPPED_ANSWERS = """\
r 4|r 1 B4 .5 C5 .5 D5 .5 F#5 .5 A5 .5 r .5
r 4|r 1 G5 .75 F#5 .25 D5 .5 B4 1 r .5
r 4|r 1 C5 .5 E5 .5 F#5 .5 E5 .25 D5 .25 A4 .5 r .5
r 4|r 2 D5 .5 F#5 .5 A5 .5 r .5"""
SOLO = """\
A4 .5 C5 .5 E5 .5 G5 .5 B5 1 r 1|A5 .25 G5 .25 E5 .5 D5 .25 E5 .25 C5 .5 r 2
r .5 F5 .5 A5 .5 C6 .5 A5 .5 G5 .25 F5 .25 r 1|E5 .75 F5 .25 D5 .5 A4 .5 r 2
C5 .25 D5 .25 E5 .5 G5 .5 A5 .75 G5 .25 E5 .5 r 1|\
r .5 C5 .5 E5 .25 D5 .25 C5 .5 A4 1 r 1
B4 .5 D5 .5 F5 .5 A5 .5 G5 .5 F5 .5 r 1|G#5 .75 F5 .25 D5 .5 B4 1 r 1.5"""
EXCURSION = """\
r 1 Eb5 1 G5 .5 C5 .5 r 1|F5 1.5 D5 .5 C5 1 r 1
r 4|r 4
r 1 G5 1 Eb5 .5 C5 .5 r 1|D5 1.5 F5 .5 Bb4 1 r 1
D5 .5 F5 .5 A5 1 F5 .5 r 1.5|C5 .5 D5 .5 F5 .5 G5 1.5 r 1"""
TOPS = """\
C4 .5 G4 .5 C5 .5 G4 .5 C4 .5 G4 .5 D5 .5 G4 .5
C4 .5 G4 .5 E5 .5 G4 .5 E4 .5 C5 .5 G5 .5 C5 .5"""
PULSE = """\
Eb4 1 G4 .5 C5 1.5 r 1|Bb4 1 F4 .5 D4 1 r 1.5
E4 1 D4 .5 G4 1 r 1.5|C5 .5 B4 .5 G4 .5 E4 1 r 1.5"""
PULSE_HIGHER = """\
r .5 Eb5 .5 G5 .5 Bb5 1 G5 .5 r 1|F5 1 D5 .5 Bb4 .5 C5 1 r 1
D5 .5 F5 .5 A5 1 G5 .5 F5 .5 r 1|F#5 1 E5 .5 B4 1 r 1.5"""
TRADE = """\
r .5 A5 .25 C6 .25 A5 .5 F5 .5 D5 1 r 1|r 4
r .5 G5 .25 B5 .25 G5 .5 E5 .5 D5 1 r 1|r 4
D5 .5 F5 .5 A5 .5 B5 .5 r 2|G#5 .5 F5 .5 E5 1 r 2
C6 .75 B5 .25 G5 .5 E5 .5 F#5 1 r 1|A5 .5 G5 .5 E5 .5 C5 .5 D5 1 r 1"""
TRADE_ANSWERS = """\
r 4|r 1 D4 .25 F4 .25 A4 .5 C5 .5 A4 .5 r 1
r 4|r 1 E4 .25 G4 .25 A4 .5 C5 .75 G4 .25 r 1
r 2 B4 .5 A4 .5 F4 .5 D4 .5|r 2 E4 .5 G#4 .5 B4 .5 r .5"""
LAST = """\
E5 1.5 G5 .5 B5 1 G5 .5 r .5|C6 1 B5 .5 G5 .5 E5 1 r 1
A5 1 G5 .5 E5 .5 G5 1 C5 .5 r .5|F5 1 A5 .5 F5 .5 D5 1 r 1
E5 1.5 G5 .5 D5 1 B4 .5 r .5|C5 .5 E5 .5 G5 .5 A5 .5 F#5 1 r 1
A5 .75 G5 .25 E5 .5 C5 .5 D5 1 F5 .5 r .5|E5 1.5 D5 .5 G5 1 r 1"""
SECOND_VOICE = """\
r 1 E4 1 D4 1 B3 .5 r .5|E4 1 G4 1 G4 .5 B4 .5 r 1
r 1 C5 1 G4 .5 E4 .5 r 1|r 1 A4 .5 C5 .5 A4 .5 F4 .5 r 1
r 1 G4 1 B4 1 G4 .5 r .5|r 1 E4 .5 C5 .5 A4 .5 F#4 .5 r 1
r .5 A4 .5 C5 1 A4 .5 F4 .5 r 1|r 1 G4 .5 A4 .5 C5 1 r 1"""
TOGETHER = """\
A5 1 G5 .5 E5 .5 D5 1 r 1|r 4
A5 1 C6 .5 A5 .5 G5 1 r 1|r 4
A5 .5 G5 .5 E5 .5 C5 .5 D5 1 F5 .5 r .5|G5 1 E5 .5 D5 .5 C5 1 r 1
F5 .5 A5 .5 C6 .5 A5 .5 G5 .5 F5 .5 r 1|F#5 1.5 E5 .5 B4 1 r 1"""
TOGETHER_LOWER = """\
r 4|B4 1 G4 .5 E4 .5 C5 1 r 1
r 4|E4 .5 G4 .5 A4 .5 G4 .5 E4 1 r 1
C5 .5 A4 .5 G4 .5 E4 .5 F4 1 A4 .5 r .5|B4 1 G4 .5 G4 .5 E4 1 r 1
r 2 C5 .5 A4 .5 r 1|r 1 B4 1 F#4 1 r 1"""
END = """\
E5 .25 r .25 G5 .25 E5 .5 D5 .25 C5 .5 r 2|r 4
E5 .5 D5 .5 C5 .5 A4 1 r 1.5|r 4
C5 .5 E5 .5 r .5 D5 .5 B4 1 r 1"""
END_ANSWERS = """\
r 4|r 1.5 A4 .25 C5 .25 B4 .5 F#4 .5 r 1
r 4|r 1 D4 .25 E4 .25 G4 .5 B4 1 r 1
r 4|r 1 C5 .5 A4 .5 G4 1.5 r .5"""
GOODBYE = """\
r .5 E5 .25 D5 .25 B4 .5 A4 .5 r 2|r .5 E5 .25 D5 .25 B4 .5 G4 1.5 r 1
r .5 E5 .25 G5 .25 A5 .5 G5 .5 r 2|r .5 D5 .25 E5 .25 D5 .5 B4 1.5 r 1"""
# The long notes that the chords make way for
LEADS = {
    "groove": GROOVE,
    "strain": STRAIN,
    "pop": POP,
    "pop higher": POP_HIGHER,
    "swapped": SWAPPED,
    "solo": SOLO,
    "excursion": EXCURSION,
    "pulse": f"{PULSE}|{PULSE_HIGHER}",
    "trade": TRADE,
    "last": LAST,
    "together": TOGETHER,
    "end": END,
}

# The saxophone: section, melody, velocity, phrases that fall
SUNG: list[tuple[str, str, float, tuple[int, ...]]] = [
    ("groove", GROOVE_ANSWERS, 58, (1,)),
    ("strain", STRAIN, 57, ()),
    ("pop", POP, 55, ()),
    ("swapped", SWAPPED, 57, ()),
    ("pulse", PULSE, 53, ()),
    ("trade", TRADE_ANSWERS, 56, ()),
    ("last", SECOND_VOICE, 53, ()),
    ("together", TOGETHER_LOWER, 56, ()),
    ("end", END_ANSWERS, 51, ()),
]
DRY = Touch(legato=0.85, accent=4, jitter=0.003)
SMOOTH = Touch(legato=0.95, jitter=0.004)
SHADOW = Touch(legato=1, late=0.02, jitter=0.003)
# Everybody else: part, section, bar of the section, melody, velocity, touch
PLAYED = [
    ("bell", "opening", 0, OPENING, 62, SMOOTH),
    ("lead", "groove", 0, GROOVE, 76, DRY),
    ("lead", "strain", 0, STRAIN_ANSWERS, 74, DRY),
    ("shadow", "pop", 0, POP, 66, SHADOW),
    ("lead", "pop higher", 0, POP_HIGHER, 75, SMOOTH),
    ("bass", "break", 0, BREAK, 90, Touch(legato=0.8, accent=4, jitter=0.003)),
    ("lead", "swapped", 0, SWAPPED_ANSWERS, 74, SMOOTH),
    ("lead", "solo", 0, SOLO, 76, SMOOTH),
    ("bell", "excursion", 0, EXCURSION, 64, SMOOTH),
    ("arpeggio", "excursion", 2, TOPS, 66, SMOOTH),
    ("lead", "pulse", 4, PULSE_HIGHER, 72, SMOOTH),
    ("lead", "trade", 0, TRADE, 75, DRY),
    ("lead", "last", 0, LAST, 78, SMOOTH),
    ("lead", "together", 0, TOGETHER, 79, SMOOTH),
    ("lead", "end", 0, END, 70, DRY),
    ("bell", "end", 7, GOODBYE, 54, SMOOTH),
    ("bass", "end", 7, "A2 3.5 r .5|E3 3.5 r .5|A2 3.5 r .5|E3 3.5 r .5", 70, SMOOTH),
]

# The FM keys strike the chords, by section, for bars that come in turn
Rhythm = list[Hit]
REMARKS: list[Rhythm] = [
    [
        Hit(0.5, 0.15, 62),
        Hit(0.75, 0.2, 70),
        Hit(1.75, 0.2, 66),
        Hit(2.5, 0.2, 60),
        Hit(3.25, 0.4, 70),
    ],
    [
        Hit(0.25, 0.15, 58),
        Hit(0.75, 0.3, 70),
        Hit(1.5, 0.15, 60),
        Hit(2.25, 0.2, 66),
        Hit(3.5, 0.3, 68),
    ],
]
OFF: list[Rhythm] = [
    [Hit(0.5, 0.25, 62), Hit(1.5, 0.25, 66), Hit(2.75, 0.9, 66)],
    [Hit(0.5, 0.25, 62), Hit(1.75, 0.2, 60), Hit(2.5, 0.25, 66), Hit(3.5, 0.3, 64)],
]
EVEN: list[Rhythm] = [
    [
        Hit(0, 0.9, 66),
        Hit(1, 0.4, 58),
        Hit(1.75, 0.25, 62),
        Hit(2, 0.9, 66),
        Hit(3, 0.4, 58),
        Hit(3.75, 0.2, 62),
    ]
]
WIDE: list[Rhythm] = [
    [Hit(0, 1.4, 64), Hit(1.5, 0.4, 60), Hit(2, 1.4, 64), Hit(3.5, 0.4, 60)],
    [Hit(0, 0.9, 64), Hit(1.5, 0.4, 62), Hit(2, 1.8, 64)],
]
FEW: list[Rhythm] = [[Hit(0.75, 0.3, 64)], [Hit(1.75, 0.2, 60), Hit(2.75, 0.9, 64)]]
SOFT: list[Rhythm] = [
    [Hit(0, 0.5, 58), Hit(1.75, 1.6, 60)],
    [Hit(0, 0.5, 58), Hit(1.75, 1.9, 60)],
]
HELD: Rhythm = [Hit(0, 3.6, 54)]
CHORDS: dict[str, list[Rhythm]] = {
    "opening": [*SOFT, *SOFT, *FEW, *REMARKS],
    "groove": REMARKS,
    "strain": OFF,
    "pop": EVEN,
    "pop higher": WIDE,
    "break": [[]] * 6 + REMARKS,
    "swapped": [REMARKS[1], FEW[1], REMARKS[0], FEW[1]],
    "solo": [*OFF[::-1], *FEW],
    "pulse": WIDE[::-1],
    "trade": [*OFF, *REMARKS],
    "last": EVEN,
    "together": [WIDE[0], EVEN[0]],
    "end": [*REMARKS, *REMARKS, *FEW, HELD, *SOFT, *SOFT, []],
}
# from this bar of a section on the pad holds the chords
HELD_FROM = {
    "opening": 0,
    "pop": 0,
    "pop higher": 0,
    "solo": 4,
    "excursion": 0,
    "pulse": 0,
    "last": 0,
    "together": 0,
    "end": 5,
}
# The sixteenths of the arpeggio, see Band.gears()
WAVE, STEADY = "0-1-2-3-4-3-2-1-", "0-2-1-3-2-4-3-1-"
RUNNING = "0123212301232123"
TURNING = {
    ("pop", 2): WAVE,
    ("pop", 3): WAVE,
    ("pop", 6): WAVE,
    **{("pop higher", bar): STEADY for bar in range(4, 8)},
    **{("excursion", bar): RUNNING for bar in (0, 1, 4, 5, 6, 7)},
    **{("pulse", bar): RUNNING for bar in range(8)},
    **{("together", bar): STEADY for bar in range(8)},
}
# Short strokes of the brass, by section and bar of the section
ENDING = [Hit(1.75, 0.2, 58), Hit(3.5, 0.35, 62)]
TWO_SHORT = [Hit(3.25, 0.15, 58), Hit(3.75, 0.2, 62)]
BRIGHT = [Hit(1.5, 0.3, 58), Hit(2, 0.8, 60)]
STABS: dict[tuple[str, int], Rhythm] = {
    ("groove", 1): TWO_SHORT,
    ("groove", 3): [Hit(3.75, 0.2, 60)],
    ("groove", 5): TWO_SHORT,
    ("groove", 7): ENDING,
    ("strain", 1): [Hit(3, 0.2, 58)],
    ("strain", 5): ENDING[1:],
    ("strain", 7): TWO_SHORT,
    ("pop", 3): [Hit(3.5, 0.2, 58)],
    ("pop", 7): [Hit(2.75, 0.2, 58), Hit(3.5, 0.35, 62)],
    ("swapped", 7): ENDING[1:],
    ("solo", 5): [Hit(3, 0.2, 56), Hit(3.5, 0.3, 60)],
    ("solo", 7): [Hit(3, 0.2, 56), Hit(3.5, 0.3, 60)],
    ("trade", 1): [Hit(0, 0.2, 60), Hit(0.75, 0.2, 58)],
    ("trade", 3): [Hit(0, 0.2, 60), Hit(0.75, 0.2, 58)],
    ("trade", 5): ENDING[1:],
    ("trade", 7): TWO_SHORT,
    ("last", 1): [Hit(3, 0.25, 58), Hit(3.5, 0.4, 62)],
    ("last", 3): [Hit(3, 0.25, 58), Hit(3.5, 0.4, 62)],
    ("last", 5): [Hit(3, 0.25, 58), Hit(3.5, 0.4, 62)],
    ("last", 7): [Hit(3, 0.25, 60), Hit(3.5, 0.4, 64)],
    ("together", 0): [Hit(3, 0.2, 60), Hit(3.5, 0.3, 62)],
    ("together", 2): [Hit(3, 0.2, 60), Hit(3.5, 0.3, 62)],
    ("together", 4): BRIGHT,
    ("together", 5): BRIGHT,
    ("together", 7): ENDING[1:],
    ("end", 1): TWO_SHORT[1:],
}
KEYS_LOWEST, PAD_LOWEST, BRASS_LOWEST, ARPEGGIO_LOWEST = 55, 55, 57, 60
# The leitmotif in the inner voice from the first bar of a section on
HIDDEN = ("together", ("C4", "D4", "E4", "G4"))

# The bass: a rhythm and, for each stroke, the semitones above the root
Figure = tuple[Rhythm, list[int]]
GROOVES: list[Figure] = [
    (
        [
            Hit(0, 0.35, 96),
            Hit(0.75, 0.15, 74),
            Hit(1, 0.15, 90),
            Hit(1.75, 0.2, 72),
            Hit(2.25, 0.2, 80),
            Hit(2.75, 0.15, 90),
            Hit(3.5, 0.3, 80),
        ],
        [0, 0, 12, 0, 10, 12, 7],
    ),
    (
        [
            Hit(0, 0.35, 96),
            Hit(0.5, 0.15, 70),
            Hit(1.25, 0.15, 88),
            Hit(1.75, 0.2, 74),
            Hit(2, 0.35, 88),
            Hit(2.75, 0.15, 86),
            Hit(3.25, 0.2, 74),
            Hit(3.75, 0.2, 80),
        ],
        [0, 0, 12, 7, 0, 12, 7, LEADING],
    ),
]
SPARSE: list[Figure] = [
    ([Hit(0, 0.4, 94), Hit(0.75, 0.2, 74), Hit(2.5, 0.4, 82)], [0, 0, 7]),
    ([Hit(0, 0.4, 94), Hit(1.75, 0.2, 74), Hit(2, 0.7, 84)], [0, 12, 0]),
]
HALF_NOTES: Rhythm = [Hit(0, 1.7, 84), Hit(2, 1.7, 84)]
ROUND: Figure = (
    [
        Hit(0, 0.7, 88),
        Hit(0.75, 0.2, 68),
        Hit(1.5, 0.4, 78),
        Hit(2, 0.7, 86),
        Hit(2.75, 0.2, 70),
        Hit(3.5, 0.4, 78),
    ],
    [0, 0, 7, 0, 12, 7],
)
EIGHTHS: Figure = (
    [Hit(at / 2, 0.4, 82 - 8 * (at % 2)) for at in range(8)],
    [0, 0, 0, 7, 0, 0, 12, 7],
)
LONG: Figure = ([Hit(0, 3.6, 70)], [0])
NONE: Figure = ([], [])
BASSES: dict[str, list[Figure]] = {
    "opening": [NONE] * 4 + [*SPARSE, SPARSE[0], GROOVES[1]],
    "groove": GROOVES,
    "strain": [*SPARSE, *SPARSE, *GROOVES, *GROOVES],
    "pop": [(HALF_NOTES, [0, 0]), (HALF_NOTES, [0, 12]), *[ROUND] * 5, GROOVES[1]],
    "pop higher": [ROUND],
    "swapped": [GROOVES[1], SPARSE[1], GROOVES[0], SPARSE[0]],
    "solo": [ROUND, SPARSE[1]],
    "excursion": [LONG],
    "pulse": [EIGHTHS],
    "trade": GROOVES[::-1],
    "last": [ROUND],
    "together": [EIGHTHS, ROUND],
    "end": [*GROOVES, *GROOVES, *SPARSE, LONG] + [NONE] * 5,
}
LOWEST_BASS = 31

# Drums in sixteenths, see score.steps()
GROOVE_BEAT = {
    "kick": ["x..g..x...o.....", "x.....x..g.o...."],
    "snare": ["....x..g.g..x..g", "....x..g.g..x.g."],
    "hat": ["o.ogo.ogo.ogo.o.", "o.ogo.ogogogo.og"],
}
SHAKEN = {"shaker": ["g.g.g.g.g.g.g.g."]}
POP_BEAT = {
    "kick": ["x.......x.....g.", "x.....g.x......."],
    "snare": ["....x.......x...", "....x.......x..g"],
    "hat": ["o.g.o.g.o.g.o.g."],
    "shaker": ["gogogogogogogogo"],
}
SILENT = [""] * 6  # bars
LEAVING = {
    "kick": [*GROOVE_BEAT["kick"], *GROOVE_BEAT["kick"], *["x.........o....."] * 2],
    "snare": [*GROOVE_BEAT["snare"], *GROOVE_BEAT["snare"], *["....o.......o..."] * 2],
    "hat": [*GROOVE_BEAT["hat"], *GROOVE_BEAT["hat"], *["o.g.o.g.o.g.o.g."] * 2],
}
DRUMS: Patterns = {
    "groove": GROOVE_BEAT | {"shaker": [*[""] * 4, *["g.g.g.g.g.g.g.g."] * 4]},
    "strain": GROOVE_BEAT
    | SHAKEN
    | {"kick": ["x......o..x.....", "x..g......x..o.."], "hat": ["o.o.o.o.o.o.o.o."]},
    "pop": POP_BEAT,
    "pop higher": POP_BEAT
    | {"kick": ["x.....x.x.....g.", "x.....x...x....."], "open": ["..............g."]},
    "break": GROOVE_BEAT
    | {
        "kick": ["x..g..x...o.....", "x.........o..o.."],
        "snare": ["....x..g.g..x..g", "....x..g.gg.x.gg"],
        "shaker": [*[""] * 4, *["g.g.g.g.g.g.g.g."] * 4],
    },
    "swapped": GROOVE_BEAT | {"hat": ["o.g.o.g.o.g.o.g."]},
    "solo": GROOVE_BEAT | SHAKEN | {"kick": ["x..g..o...x.....", "x.....x..g.o...."]},
    "pulse": {
        "kick": ["x...o...x...o..."],
        "hat": ["..o...o...o...o."],
        "shaker": ["gogogogogogogogo"],
        "snare": ["", "", "", "", *["....o.......o..."] * 4],
    },
    "trade": GROOVE_BEAT | SHAKEN,
    "last": POP_BEAT | {"kick": ["x.....x.x.....g.", "x.....x...x....."]},
    "together": POP_BEAT
    | {
        "kick": ["x...o.x.x...o...", "x...o...x.x.o..."],
        "snare": ["....x..g....x..g", "....x..g.g..x.g."],
        "open": ["..............g."],
    },
    "end": {part: [*bars, *SILENT] for part, bars in LEAVING.items()},
}
FILLS: Fills = {
    ("opening", 4): {"hat": "o...o...o...o..."},
    ("opening", 5): {"hat": "o...o...o...o.g."},
    ("opening", 6): {"hat": "o.g.o.g.o.g.o.g.", "kick": "x.........o....."},
    ("opening", 7): {
        "hat": "o.g.o.g.g.g.o.og",
        "kick": "x.........o.....",
        "snare": "..............oo",
    },
    ("groove", 3): {"open": "..............o.", "hat": "o.ogo.ogogogo..."},
    ("groove", 7): {"kick": "x......x..x.....", "snare": "....x.......x.xx"},
    ("strain", 7): {"snare": "....x..g..o.x.oo"},
    ("pop", 7): {"snare": "....x..g..o.x.oo", "kick": "x.......x.o....."},
    ("pop higher", 7): {"snare": "....x.......x.o.", "hat": "o.g.o.g.o.g....."},
    ("break", 3): {"kick": "x...............", "snare": "....x..........."},
    ("break", 7): {"snare": "....x..g..g.x.oo"},
    ("swapped", 7): {"snare": "....x..g.g..x.go"},
    ("solo", 7): {"kick": "x...............", "snare": "....x...........", "hat": ""},
    ("pulse", 7): {"snare": "....o.......x.oo", "kick": "x...o...x......."},
    ("trade", 7): {"snare": "....x..g..o.x.oo"},
    ("last", 7): {"snare": "....x..g..o.x.xo", "open": "......o........."},
    ("together", 7): {"snare": "....x..g..g.x...", "open": ""},
}


def tempo(bar: float, bars: int) -> float:
    """Beats per minute at a bar: steady until the last bars."""
    slowed = max(0, min(1, (bar - bars + SLOWING) / SLOWING))
    return TEMPO - (TEMPO - SLOWEST) * slowed


def compose() -> Score:
    """The notes of the piece."""
    score = Score(FORM, tempo, SWING, seed=1993)
    saxophone = Saxophone(score, "sax")
    for section, text, velocity, falls in SUNG:
        saxophone.play(score.sections[section], text, velocity, falls)
    for part, section, bar, text, strength, touch in PLAYED:
        score.line(part, score.sections[section] + bar, text, strength, touch)
    section, names = HIDDEN
    for number, name in enumerate(names):
        beat = (score.sections[section] + number) * BEATS
        score.note("inner", Stroke(beat, 3.9, pitch(name), 80), 0)
    accompany(score)
    finish(score)
    drums(score, DRUMS, FILLS, KEYS)
    return score


def accompany(score: Score) -> None:
    """The chords of the keys, the pad and the brass, the arpeggio and the bass."""
    band = Band(score, LEADS)
    for bar in range(len(score.bars) - 1):
        section = score.section(bar)
        number = bar - score.sections[section]
        if section in CHORDS:
            rhythm = CHORDS[section][number % len(CHORDS[section])]
            band.chords("keys", bar, rhythm, KEYS_LOWEST)
        if number >= HELD_FROM.get(section, len(score.bars)):
            held = [Hit(at, length, 60) for _, _, at, length in score.chords(bar)]
            band.chords("pad", bar, held, PAD_LOWEST)
        band.chords("brass", bar, STABS.get((section, number), []), BRASS_LOWEST)
        pattern = TURNING.get((section, number), "")
        band.gears("arpeggio", bar, pattern, ARPEGGIO_LOWEST)
        if section in BASSES:
            line, above = BASSES[section][number % len(BASSES[section])]
            band.bass(bar, line, above, LOWEST_BASS)


def finish(score: Score) -> None:
    """The last chord, A minor without its third."""
    end = (len(score.bars) - 1) * BEATS
    for finger, name in enumerate(("A3", "E4", "G4", "D5")):
        score.note("keys", Stroke(end + finger * 0.03, 3.6, pitch(name), 56), 0)
        score.note("pad", Stroke(end, 3.6, pitch(name), 56), 0)
    score.note("bass", Stroke(end, 3.4, pitch("A2"), 66), 0)


def drum(part: str, kit: int = STANDARD_KIT) -> Instrument:
    """A drum of a kit of the soundfont."""
    return Instrument(part, kit, 110, 64, drums=True)


FM_KEYS = FmVoice(
    Operator(1, 1, Envelope(0.003, 0.5, 0.25, 0.08)),
    Operator(1, 1.5, Envelope(0.002, 0.18, 0.3, 0.08)),
)
FM_LEAD = FmVoice(
    Operator(1, 1, Envelope(0.008, 0.3, 0.7, 0.07)),
    Operator(2, 1.1, Envelope(0.004, 0.16, 0.45, 0.07)),
    feedback=0.4,
    vibrato=8,
)
FM_BELL = FmVoice(
    Operator(1, 1, Envelope(0.002, 0.45, 0.1, 0.3)),
    Operator(4, 0.7, Envelope(0.002, 0.15, 0.1, 0.3)),
)
SOFT_PAD = PAD._replace(cutoff=1200)
MIX = Mix(
    tracks={
        "lead": Track(
            FM_LEAD,
            -19.5,
            room=0.14,
            low=180,
            high=4500,
            pan=-0.08,
            echo=echo(TEMPO, 0.25, 0.16),
        ),
        "sax": Track(
            sampled("sax", ALTO),
            -18.5,
            room=0.22,
            low=120,
            high=3800,
            pan=0.1,
            width=0.5,
        ),
        "shadow": Track(FM_LEAD, -28, room=0.2, low=180, high=3500, pan=-0.05),
        "bell": Track(
            FM_BELL,
            -22,
            room=0.3,
            low=200,
            high=5000,
            pan=0.1,
            echo=echo(TEMPO, 0.35, 0.3),
        ),
        "keys": Track(
            FM_KEYS, -23.5, room=0.1, low=160, high=4000, pan=-0.2, chorus=0.002
        ),
        "arpeggio": Track(FM_BELL, -29, room=0.25, low=250, high=5000, pan=0.28),
        "brass": Track(
            sampled("brass", BRASS), -25, room=0.18, low=160, high=4500, pan=0.18
        ),
        "inner": Track(SOFT_PAD, -26, room=0.3, low=150, width=0.8),
        "pad": Track(SOFT_PAD, -28, room=0.3, low=180, width=1.3),
        "bass": Track(sampled("bass", SLAP_BASS), -21.5, low=45, high=5000, width=0.2),
        "kick": Track(drum("kick", ROOM_KIT), -24, low=45, high=6000),
        "snare": Track(drum("snare"), -27, room=0.06, low=150, high=7000, pan=-0.04),
        "hat": Track(drum("hat"), -37.5, low=2500, high=9000, pan=0.22),
        "open": Track(drum("open"), -40, low=2500, high=8500, pan=0.22),
        "shaker": Track(drum("shaker"), -41, low=2000, high=8500, pan=-0.28),
    },
    gains=((0, -0.8), (4, -0.8), (6, 0), (104, 0), (111, -1), (116, -2.5)),
    room=0.9,
    ring=2.6,
)

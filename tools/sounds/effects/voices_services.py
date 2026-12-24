"""What answers where somebody helps: fire station, police, hospital and church."""

import numpy as np
import pedalboard

from sounds import bodies, finish, synth, toys
from sounds.families import VOICES, Effect
from sounds.synth import RATE, Audio, Layer
from sounds.toys import Point

# seconds of the strokes on the gong of the engine: always two, and two again
ALARMS = ((0, 0.13, 0.42, 0.55), (0, 0.11, 0.34, 0.45, 0.68, 0.79))
GONG = bodies.Body((1, 2.02, 2.76, 4.1, 5.4), loss=0.0022, leak=6, split=0.005)
GONG_NOTE = 587.33  # Hz, D5: deeper than the hand bell of the fire itself


def fire_bell(seed: int) -> Audio:
    """The pedal gong of an old fire engine: ding-ding, ding-ding."""
    hits = [
        (start, GONG_NOTE, -2.0 * (number % 2))
        for number, start in enumerate(toys.variant(ALARMS, seed))
    ]
    layers = toys.strokes(GONG, hits, 0.6, seed, bodies.HAMMER)
    return toys.ended(layers, hits[-1][0] + 0.55, 0.35)


PEA = 34  # times per second that the pea runs around in the whistle
# the courses of the breath
BLOWS: tuple[tuple[Point, ...], ...] = (
    ((0, 0), (0.006, 0.8), (0.1, 1), (0.42, 0.9), (0.5, 0)),
    (
        *((0, 0), (0.006, 1), (0.09, 0.8), (0.12, 0)),
        *((0.18, 0), (0.19, 1), (0.5, 0.9), (0.58, 0)),
    ),
)


def pea_whistle(course: tuple[Point, ...], seed: int, hertz: float = 2489) -> Audio:
    """Two notes that beat, and a pea that shuts the whistle again and again."""
    breath = toys.curve(course)
    at = synth.times(course[-1][0])
    runs = np.sin(2 * np.pi * PEA * at)
    pitch = hertz * (0.94 + 0.06 * breath) * (1 + 0.025 * runs)
    found = synth.tone(pitch) + 0.6 * synth.tone(1.09 * pitch)
    found += 0.15 * synth.tone(2 * pitch)
    found += 0.25 * synth.noise(course[-1][0], seed, 1500, 12_000)
    return synth.normalized(found * (0.6 + 0.4 * runs) * breath)


def police(seed: int) -> Audio:
    """The whistle of a policeman at the crossing."""
    whistle = pea_whistle(toys.variant(BLOWS, seed), seed)
    return toys.ended([Layer(whistle)], len(whistle) / RATE + 0.12, 0.08, 0.4)


BEEP = 987.77  # Hz, B5
BEEPS = ((0, 0.5), (0, 0.33, 0.66))  # seconds, of a calm heart and one that hurries
BEEP_LENGTH = 0.13  # seconds


def beep(seed: int, hertz: float = BEEP) -> Audio:
    """One soft beep of the small box beside a bed."""
    pitch = np.full(round(BEEP_LENGTH * RATE), hertz)
    found = synth.tone(pitch) + 0.1 * synth.tone(3 * pitch)
    found += 0.008 * synth.noise(BEEP_LENGTH, seed, 4000, 16_000)
    return found * toys.curve(((0, 0), (0.008, 1), (0.09, 0.9), (BEEP_LENGTH, 0)))


def hospital(seed: int) -> Audio:
    """The box beside a bed beeps softly: all is well."""
    starts = toys.variant(BEEPS, seed)
    note = beep(seed, toys.variant((BEEP, 880), seed))
    layers = [Layer(note, start) for start in starts]
    return toys.ended(layers, starts[-1] + 0.3, 0.1, 0.3)


# hum, prime, third, fifth and nominal of a church bell, and what lies above
BRONZE = bodies.Body(
    (1, 2, 2.4, 3, 4, 5.33, 6.7, 8), loss=0.0011, leak=1.1, split=0.0016
)
HUMS = (196, 146.83)  # Hz, an octave below the note that is heard: G4 and D4
CLAPPER = bodies.Beater(0.0005, 0.2)
DEEP, LESS = 290, -12  # Hz and dB, the hum, which small speakers leave out
SWINGS = (((0, 0),), ((0, 0), (0.7, -5)))  # seconds and dB of its strokes


def church(seed: int) -> Audio:
    """The bell in the tower strikes, deep and slow."""
    hertz = toys.variant(HUMS, seed)
    hits = [(start, hertz, level) for start, level in toys.variant(SWINGS, seed)]
    layers = toys.strokes(BRONZE, hits, 1.45, seed, CLAPPER)
    ringing = toys.ended(layers, 1.45, 0.8, 0.5)
    return finish.finished(ringing, pedalboard.LowShelfFilter(DEEP, LESS))


SOUNDS = (
    Effect("voice-fire-station", VOICES, fire_bell, variants=2),
    Effect("voice-police", VOICES, police, variants=2),
    Effect("voice-hospital", VOICES, hospital, variants=2),
    Effect("voice-church", VOICES, church, variants=2),
)

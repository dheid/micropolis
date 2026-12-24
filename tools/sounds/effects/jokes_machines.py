"""Jokes of the things: a till, a machine, a rubber duckling, a bell and a trumpet."""

import numpy as np

from sounds import bodies, synth, toys
from sounds.effects import budget, voices_power, voices_services, voices_town
from sounds.families import VOICES, Effect
from sounds.synth import RATE, Audio, Layer
from sounds.toys import Shape, Sound

KEYS = ((0, 587, -6), (0.2, 587, -5), (0.36, 587, -3), (0.46, 587, -2))
JUMP_AT = 0.72  # seconds, after a moment in which nothing moves
FLIGHT = 0.72  # seconds that the spring is in the air
SWING = 15  # times per second that the spring swings as it leaves
LANDS = ((1.5, 1319, -9), (1.6, 1480, -13), (1.67, 1397, -17), (1.72, 1568, -21))
COIL = bodies.TIN._replace(loss=0.012, leak=18)


def spring(seed: int) -> Audio:
    """The key of the till is stuck, is hit again, and a spring flies out and lands."""
    jammed = [(start, 0.5 * hertz, level - 3) for start, hertz, level in KEYS]
    layers = [
        *toys.strokes(budget.KEY, KEYS, 0.08, seed),
        *toys.strokes(budget.LEVER, jammed, 0.09, seed),
        *toys.strokes(COIL, ((JUMP_AT, 988, -5), *LANDS), 0.2, seed),
        Layer(_boing(seed), JUMP_AT),
    ]
    return toys.ended(layers, 1.95, 0.1, 0.25)


def _boing(seed: int) -> Audio:
    """It flies up, and what it says gets higher and faster: boi-oi-oing."""
    at = synth.times(FLIGHT)
    turns = 2 * np.pi * np.cumsum(SWING * (1 + 0.8 * at / FLIGHT)) / RATE
    swinging = np.exp(-at / 0.3) * np.sin(turns)
    pitch = 294 * 2 ** (0.9 * at / FLIGHT) * (1 + 0.09 * swinging)
    source = synth.tone(pitch, "saw") + 0.04 * synth.noise(FLIGHT, seed, 900, 12_000)

    def bending(frequencies: Audio, moment: Audio) -> Audio:
        middle = 1500 * 2 ** (np.interp(moment, at, swinging) + 0.6 * moment)
        away = np.log2(np.maximum(frequencies, 1) / middle)
        return np.asarray(np.exp(-((away / 0.4) ** 2)) + 0.05)

    found = synth.normalized(synth.shaded(source, bending))
    course = ((0, 0), (0.003, 1), (0.3, 0.6), (FLIGHT, 0))
    return np.asarray(found * toys.curve(course))


CHUGS = (0, 0.2, 0.4, 0.6)  # seconds: in time, until it hiccups
HICCUPS = ((0.74, 1), (1.36, 1.22))  # seconds and bend
AFTER = (1.12,)  # seconds: it tries to go on
PISTON = bodies.TIN._replace(loss=0.04, leak=26)


def hiccup(seed: int) -> Audio:
    """A machine works in time, hiccups, listens, goes on, and hiccups again."""
    layers = []
    for number, start in enumerate((*CHUGS, *AFTER)):
        puff = toys.air(((0, 900), (0.09, 500)), 1, seed + number)
        puff *= toys.curve(((0, 0), (0.006, 1), (0.03, 0.5), (0.09, 0)))
        layers += [
            Layer(puff, start, -7),
            *toys.strokes(PISTON, ((start, 196, -4),), 0.12, seed + number),
        ]
    for number, (start, bend) in enumerate(HICCUPS):
        hic = Sound(
            pitch=((0, 300 * bend), (0.07, 860 * bend), (0.09, 1000 * bend)),
            course=((0, 0), (0.01, 0.6), (0.075, 1), (0.09, 0)),
            mouth=(Shape(0, (350, 1700, 2700)), Shape(0.08, (480, 2200, 3000))),
            breath=0.2,
            drive=2,
        )
        lid = (start + 0.095, 880 * bend, -7)
        layers += [
            Layer(toys.voiced(hic, seed + number), start),
            *toys.strokes(voices_power.VALVE, (lid,), 0.08, seed),
        ]
    return toys.ended(layers, 1.72, 0.1, 0.25)


SUSPENSE = (0, 0.16, 0.3, 0.42, 0.52, 0.6, 0.67, 0.73, 0.78, 0.82, 0.86, 0.9)
SQUEEZE, RELEASE = 0.19, 0.3  # seconds
SQUEAK_AT = 1.08  # seconds, after the counter has stopped


def squeaky_toy(seed: int) -> Audio:
    """The counter ticks faster and faster, stops, and somebody trod on a toy."""
    press = _squeak(((0, 900), (0.05, 1650), (0.13, 1850), (SQUEEZE, 1500)), seed)
    release = _squeak(((0, 1250), (0.1, 1050), (RELEASE, 620)), seed + 1)
    layers = [
        *(
            layer._replace(level=layer.level - 5)
            for layer in voices_power.ticks(SUSPENSE, seed)
        ),
        Layer(press, SQUEAK_AT),
        Layer(release, SQUEAK_AT + SQUEEZE + 0.09, -4),
    ]
    return toys.ended(layers, SQUEAK_AT + SQUEEZE + RELEASE + 0.2, 0.08, 0.25)


def _squeak(points: tuple[toys.Point, ...], seed: int) -> Audio:
    """Air through the small whistle in the sole of a rubber toy."""
    pitch = toys.glide(points)
    seconds = points[-1][0]
    reed = synth.tone(pitch, "square") + 0.15 * synth.noise(seconds, seed, 1200, 11_000)
    found = toys.spoken(reed, (Shape(0, (1500, 2700, 4200)),), 700)
    return found * toys.curve(((0, 0), (0.012, 1), (0.6 * seconds, 0.8), (seconds, 0)))


BONK_AT = 0.72  # seconds, when the bell should strike again
DAMPED_BELL = voices_services.BRONZE._replace(loss=0.02, leak=14)
IRON = bodies.STEEL._replace(loss=0.012, leak=14)
STAIRS = (
    *((1.12, 392, -5), (1.3, 440, -8), (1.44, 415, -11)),
    *((1.55, 466, -14), (1.64, 440, -17), (1.71, 466, -20)),
)  # what the clapper touches on its way down


def bell_bonk(seed: int) -> Audio:
    """The church bell strikes; the next time it only bonks, and its clapper falls."""
    ringing = voices_services.church(1)[: round(1.4 * RATE)]
    ringing *= synth.envelope(
        1.4, (0, 1), (BONK_AT - 0.05, 0.7), (BONK_AT, 0.12), (1.4, 0)
    )
    layers = [
        Layer(synth.normalized(ringing), level=-2),
        *toys.strokes(DAMPED_BELL, ((BONK_AT, 311, 2),), 0.2, seed, bodies.FELT),
        *toys.strokes(voices_town.BOX, ((BONK_AT, 262, 0),), 0.12, seed),
        *toys.strokes(IRON, STAIRS, 0.14, seed),
        *toys.strokes(
            voices_town.BOX, [(at, 0.5 * hz, lv) for at, hz, lv in STAIRS], 0.09, seed
        ),
    ]
    return toys.ended(layers, 1.95, 0.1, 0.3)


TRUMPET = (Shape(0, (900, 1500, 2700)), Shape(0.06, (1250, 2100, 3300)))
# seconds, lengths and Hz: G4 A4 B4 of the leitmotif, and D5 would come
FANFARE = ((0, 0.11, 392), (0.14, 0.11, 440), (0.28, 0.2, 493.88))
MISSED_AT = 0.62  # seconds


def toy_trumpet(seed: int) -> Audio:
    """A toy trumpet climbs proudly, and slides off the last and highest note."""
    layers = []
    for number, (start, length, hertz) in enumerate(FANFARE):
        note = Sound(
            pitch=((0, 0.94 * hertz), (0.02, hertz), (length, hertz)),
            course=((0, 0), (0.008, 1), (0.8 * length, 0.8), (length, 0)),
            mouth=TRUMPET,
            breath=0.05,
            drive=2.5,
            width=330,
        )
        layers.append(Layer(toys.voiced(note, seed + number), start, number - 3))
    missed = Sound(
        # it reaches for the D, breaks over it, tries again and gives up
        pitch=(
            *((0, 520), (0.04, 587.33), (0.22, 575), (0.25, 820), (0.31, 790)),
            *((0.34, 545), (0.5, 520), (0.62, 400), (0.9, 235), (1.1, 170)),
        ),
        course=(
            *((0, 0), (0.01, 1), (0.22, 1), (0.25, 0.5), (0.31, 0.6)),
            *((0.35, 0.9), (0.55, 0.7), (0.9, 0.4), (1.1, 0)),
        ),
        mouth=(
            *TRUMPET,
            Shape(0.55, (1200, 2000, 3200)),
            Shape(1.1, (500, 1000, 2300)),
        ),
        breath=0.09,
        rough=0.3,
        rattle=29,
        drive=2.5,
        width=330,
    )
    layers.append(Layer(toys.voiced(missed, seed + 9), MISSED_AT))
    return toys.ended(layers, MISSED_AT + 1.2, 0.1, 0.25)


SOUNDS = (
    Effect("joke-spring", VOICES, spring),
    Effect("joke-hiccup", VOICES, hiccup),
    Effect("joke-squeaky-toy", VOICES, squeaky_toy),
    Effect("joke-bell-bonk", VOICES, bell_bonk),
    Effect("joke-toy-trumpet", VOICES, toy_trumpet),
)

"""What answers where something moves: a road, rails, a platform, a port, a runway."""

import numpy as np
import pedalboard

from sounds import bodies, finish, synth, toys
from sounds.families import VOICES, Effect
from sounds.synth import Audio, Layer
from sounds.toys import Point, Shape, Sound

BULB = (Shape(0, (520, 1300, 2600)), Shape(0.05, (760, 1650, 3000)))
# seconds and length of the squeezes of the rubber ball, and its Hz
SQUEEZES = (((0, 0.3, 440),), ((0, 0.12, 466), (0.17, 0.17, 440)))


def toot(seed: int) -> Audio:
    """The ball horn of a small old car is squeezed, and draws its breath again."""
    layers = []
    end = 0.0
    for number, (start, length, hertz) in enumerate(toys.variant(SQUEEZES, seed)):
        horn = Sound(
            pitch=(
                (0, 0.8 * hertz),
                (0.03, hertz),
                (0.7 * length, 1.02 * hertz),
                (length, 0.7 * hertz),
            ),
            course=((0, 0), (0.008, 1), (0.8 * length, 0.85), (length, 0)),
            mouth=BULB,
            breath=0.05,
            drive=3,
            width=220,
        )
        layers.append(Layer(toys.voiced(horn, seed + number), start))
        end = start + length
    refill = toys.air(((0, 900), (0.16, 1900)), 0.6, seed)
    refill *= np.hanning(len(refill))
    layers.append(Layer(refill, end + 0.02, -17))
    return toys.ended(layers, end + 0.25, 0.06)


# seconds between two waggons and how many there are
TRAINS = ((0.36, 3), (0.27, 4))
AXLES = 0.085  # seconds between the two axles of a bogie
JOINT = bodies.STEEL._replace(loss=0.02, leak=22)
SLEEPER = bodies.WOOD._replace(loss=0.07, leak=14)


def clack(seed: int) -> Audio:
    """The wheels of a train clack over the gap between two rails, and it goes away."""
    apart, waggons = toys.variant(TRAINS, seed)
    layers = []
    for number in range(waggons):
        for axle in (0, 1):
            start = number * apart + axle * AXLES
            level = -4 * number - 2 * axle
            layers += [
                *toys.strokes(JOINT, ((start, 554, level),), 0.12, seed + axle),
                *toys.strokes(SLEEPER, ((start, 196, level - 3),), 0.16, seed + axle),
            ]
    seconds = waggons * apart + 0.05
    rolling = toys.air(((0, 420), (seconds, 300)), 1, seed)
    rolling *= synth.envelope(seconds, (0, 0.8), (seconds, 0.1))
    layers.append(Layer(rolling, level=-17))
    return toys.ended(layers, seconds, 0.15)


# Hz of the three plates: A4 E5 D5, and A4 D5 E5
PLATES = ((440, 659.26, 587.33), (587.33, 440, 659.26))
PLATE = bodies.Body((1, 2.01, 3.02, 5.1), loss=0.002, leak=3, split=0.003)
PLATE_STEP = 0.24  # seconds


def platform(seed: int) -> Audio:
    """The loudspeaker of a platform clicks and strikes three plates."""
    notes = [
        (0.03 + PLATE_STEP * number, hertz, -0.5 * number)
        for number, hertz in enumerate(toys.variant(PLATES, seed))
    ]
    gong = synth.layered(*toys.strokes(PLATE, notes, 0.85, seed, bodies.STICK))

    def speaker(frequencies: Audio, _seconds: Audio) -> Audio:
        low = 1 / (1 + (480 / np.maximum(frequencies, 1)) ** 4)
        ringing = 1 + 1.6 / (1 + ((frequencies - 1900) / 260) ** 2)
        return np.asarray(low * ringing / (1 + (frequencies / 3600) ** 6))

    tinny = synth.saturate(synth.normalized(synth.shaded(gong, speaker)), 3)
    switched = synth.noise(0.02, seed, 500, 15_000) * synth.fall(1920, 0.003)
    layers = [Layer(tinny), Layer(switched, level=-15)]
    return toys.ended(layers, 1.4, 0.45, 0.5)


REEDS = ((0, (420, 760, 1500)), (0.72, (420, 760, 1500)), (1.05, (330, 620, 1200)))
FUNNEL = tuple(Shape(second, formants) for second, formants in REEDS)
# the pitch of the fog horn: it holds one note and falls into its grunt
FOGS: tuple[tuple[Point, ...], ...] = (
    ((0, 72), (0.07, 82.4), (0.72, 82.4), (0.8, 55), (1.05, 52)),
    ((0, 86), (0.07, 98), (0.42, 98), (0.5, 73.4), (1.05, 73.4)),
)
DEEP, LESS = 230, -14  # Hz and dB
VALVE = 0.02  # level of the air beside the horn
PUFF = 5  # times as much of it when the valve opens
SHORE = 0.36  # seconds until it comes back


def fog_horn(seed: int) -> Audio:
    """The fog horn of the mole: one deep note that falls into a grunt."""
    horn = Sound(
        pitch=toys.variant(FOGS, seed),
        course=((0, 0), (0.005, 0.7), (0.09, 1), (0.9, 0.85), (1.05, 0)),
        mouth=FUNNEL,
        breath=0.05,
        rough=0.25,
        rattle=27,
        drive=2.5,
        width=170,
    )
    # small speakers play the overtones of a note so deep, so these are in front
    brass = pedalboard.LowShelfFilter(DEEP, LESS)
    blast = synth.normalized(finish.finished(toys.voiced(horn, seed), brass))
    valve = synth.noise(1.05, seed, 1500, 15_000) * toys.curve(horn.course)
    valve[: round(0.05 * synth.RATE)] *= PUFF
    blast += VALVE * valve

    def far(frequencies: Audio, _seconds: Audio) -> Audio:
        return np.asarray(1 / (1 + (frequencies / 600) ** 2))

    echo = synth.shaded(blast, far)
    return toys.ended([Layer(blast), Layer(echo, SHORE, -14)], 1.45, 0.3, 0.4)


# seconds and Hz of two soft electric tones that open upwards: G4 D5, and A4 E5
CHIMES = (((0, 392), (0.42, 587.33)), ((0, 440), (0.34, 659.26)))
HALLS = ((0.09, -13), (0.17, -17), (0.27, -21))  # seconds and dB of the wide hall


def announced(seed: int) -> Audio:
    """The soft gong of a departure hall, two electric tones that open upwards."""
    layers = []
    for number, (start, hertz) in enumerate(toys.variant(CHIMES, seed)):
        pitch = np.full(round(1.0 * synth.RATE), hertz)
        tone = synth.tone(pitch) + 0.3 * synth.tone(2 * pitch)
        tone += 0.12 * synth.tone(3 * pitch) + 0.012 * synth.noise(
            1, seed, 2000, 16_000
        )
        tone *= toys.curve(((0, 0), (0.012, 1), (0.05, 0.85), (0.4, 0.35), (1, 0)))
        layers.append(Layer(tone, start, -1.5 * (1 - number)))
        layers += [
            Layer(tone, start + later, level - 1.5 * (1 - number))
            for later, level in HALLS
        ]
    return toys.ended(layers, 1.45, 0.4, 0.5)


SOUNDS = (
    Effect("voice-road", VOICES, toot, variants=2),
    Effect("voice-rail", VOICES, clack, variants=2),
    Effect("voice-train-station", VOICES, platform, variants=2),
    Effect("voice-seaport", VOICES, fog_horn, variants=2),
    Effect("voice-airport", VOICES, announced, variants=2),
)

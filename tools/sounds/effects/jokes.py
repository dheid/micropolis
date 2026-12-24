"""Jokes of those who live here: animals, a singer, a cat and a policeman.

Each begins with what the place always says, or with a short expectation, and turns.
"""

import numpy as np

from sounds import bodies, synth, toys, water
from sounds.effects import disasters, voices_nature, voices_services
from sounds.families import VOICES, Effect
from sounds.synth import Audio, Grain, Layer
from sounds.toys import Point, Shape, Sound

COWBELL = bodies.TIN._replace(ratios=(1, 1.5, 2.62, 3.9, 5.3), loss=0.02, split=0.004)
MOO_AT = 0.42  # seconds


def cow(seed: int) -> Audio:
    """The wind blows over empty land, and somebody stands there after all: a cow."""
    breeze = toys.air(((0, 620), (0.25, 900), (0.5, 520)), 0.12, seed)
    breeze *= toys.curve(((0, 0.6), (0.2, 1), (0.42, 0.1), (0.5, 0)))
    layers = [
        Layer(breeze, level=-9),
        Layer(disasters.moo(seed), MOO_AT),
        *toys.strokes(COWBELL, ((1.62, 554, -8), (1.76, 554, -13)), 0.2, seed),
    ]
    return toys.ended(layers, 1.95, 0.1, 0.25)


# seconds, lengths and top Hz of the breaths before a sneeze
GASPS = ((0.36, 0.13, 430), (0.62, 0.16, 520))
SNEEZE_AT = 0.98  # seconds: it waits a moment longer than one expects


def duck_sneeze(seed: int) -> Audio:
    """A duck quacks, draws its breath twice, waits, and sneezes a quack."""
    layers = [Layer(voices_nature.quack(1, seed), level=-3)]
    for number, (start, length, top) in enumerate(GASPS):
        gasp = Sound(
            pitch=((0, 0.6 * top), (length, top)),
            course=((0, 0), (0.7 * length, 1), (length, 0)),
            mouth=(Shape(0, (650, 1400, 2600)), Shape(length, (900, 1800, 3000))),
            breath=0.9,
            drive=1.2,
        )
        layers.append(Layer(toys.voiced(gasp, seed + number), start, 3 * number - 11))
    burst = toys.air(((0, 5200), (0.09, 2600)), 0.8, seed, 0)
    burst *= toys.curve(((0, 0), (0.004, 1), (0.05, 0.7), (0.09, 0)))
    layers += [
        Layer(burst, SNEEZE_AT, -2),
        Layer(voices_nature.quack(1.75, seed + 5), SNEEZE_AT + 0.07),
        *(
            Layer(water.bubble(hertz, 0.3), SNEEZE_AT + start, -13)
            for start, hertz in ((0.34, 1320), (0.43, 990), (0.49, 1480))
        ),
    ]
    return toys.ended(layers, SNEEZE_AT + 0.62, 0.05, 0.3)


# (seconds, Hz) of the song: D3 G3 A3, and a last note that is meant to be D4
SONG: tuple[Point, ...] = (
    (0, 146.8),
    (0.26, 146.8),
    (0.31, 196),
    (0.52, 196),
    (0.57, 220),
    (0.8, 218),
    (0.92, 300),
    (1.3, 294),
    (1.34, 470),
    (1.44, 455),
    (1.5, 290),
    (1.8, 262),
)
LAST_NOTE = 0.9  # seconds, from where he puts all of his heart into it
DROPS = Grain(per_second=900, low=1500, high=11_000, length=0.0012)


def shower_song(seed: int) -> Audio:
    """Somebody sings under the shower, without words, and his last note cracks."""
    seconds = SONG[-1][0]
    at = synth.times(seconds)
    heart = np.clip((at - LAST_NOTE) / 0.15, 0, 1)
    vibrato = 1 + (0.008 + 0.035 * heart) * np.sin(2 * np.pi * 6.2 * at)
    source = synth.tone(toys.glide(SONG) * vibrato, "saw")
    source += 0.05 * synth.noise(seconds, seed, 300, 12_000)
    mouth = (
        *(Shape(start, (420, 800, 2500)) for start in (0, 0.26)),
        *(Shape(start, (700, 1150, 2600)) for start in (0.32, 0.5)),
        *(Shape(start, (450, 850, 2500)) for start in (0.57, 0.8)),
        *(Shape(start, (780, 1200, 2700)) for start in (0.92, seconds)),
    )
    # he begins each note anew, which makes a "dum" and a "daa" of it
    course = (
        *((0, 0.3), (0.05, 0.7), (0.22, 0.6), (0.27, 0.15), (0.33, 0.75)),
        *((0.48, 0.65), (0.54, 0.15), (0.6, 0.75), (0.8, 0.5), (0.86, 0.15)),
        *((0.95, 1), (1.3, 1), (1.34, 0.6), (1.45, 0.7), (1.5, 0.45), (seconds, 0)),
    )
    voice = toys.spoken(source, mouth, 110) * toys.curve(course)
    shower = synth.normalized(synth.grains(1.95, seed, DROPS))
    spray = toys.air(((0, 3400), (1.95, 3400)), 1.1, seed)
    # the tiles of a bathroom throw it back
    tiles = [Layer(voice, later, level) for later, level in ((0.031, -7), (0.073, -11))]
    layers = [Layer(voice), *tiles, Layer(shower, level=-17), Layer(spray, level=-21)]
    return toys.ended(layers, 1.95, 0.12, 0.6)


CRANK = bodies.TIN._replace(loss=0.03, leak=32)
RUNGS = 6  # of the ladder that is cranked up
MEOW_AT = 0.78  # seconds
MEOW = 0.72  # seconds


def cat(seed: int) -> Audio:
    """The ladder of the fire engine is cranked up, and from its top comes a meow."""
    rungs = [
        (0.095 * number, 440 * 2 ** (number / 6), -4 - number)
        for number in range(RUNGS)
    ]
    layers = [
        *toys.strokes(CRANK, rungs, 0.09, seed),
        Layer(meow(seed), MEOW_AT),
        Layer(meow(seed), MEOW_AT + 0.13, -13),
    ]
    return toys.ended(layers, MEOW_AT + MEOW + 0.3, 0.2, 0.7)


def meow(seed: int) -> Audio:
    """A small cat: its mouth goes from an i over an a to an u."""
    return toys.voiced(
        Sound(
            pitch=((0, 520), (0.14, 760), (0.34, 830), (0.55, 640), (MEOW, 470)),
            course=((0, 0), (0.05, 0.5), (0.2, 1), (0.45, 0.8), (MEOW, 0)),
            mouth=(
                Shape(0, (420, 2300, 3300)),
                Shape(0.16, (650, 2100, 3200)),
                Shape(0.36, (1050, 1700, 3000)),
                Shape(MEOW, (520, 950, 2700)),
            ),
            breath=0.05,
            width=190,
        ),
        seed,
    )


SNORE = 0.78  # seconds
WHEEZE = 0.62  # seconds
# the breath of a sleeper who forgot to take the whistle out of his mouth
SLEEPS: tuple[Point, ...] = ((0, 0), (0.15, 0.6), (0.3, 1), (0.45, 0.7), (WHEEZE, 0))


def snoring(seed: int) -> Audio:
    """A policeman snores, and breathes out through the whistle in his mouth."""
    snore = Sound(
        pitch=((0, 62), (0.3, 78), (SNORE, 92)),
        course=((0, 0.15), (0.12, 0.6), (0.55, 1), (0.72, 0.8), (SNORE, 0)),
        mouth=(Shape(0, (520, 1100, 2100)), Shape(SNORE, (780, 1500, 2700))),
        breath=0.7,
        rough=0.85,
        rattle=24,
        drive=2,
        width=230,
    )
    whistle = voices_services.pea_whistle(SLEEPS, seed, 2093)
    layers = [
        Layer(toys.voiced(snore, seed)),
        Layer(whistle, SNORE + 0.14, -4),
    ]
    return toys.ended(layers, SNORE + WHEEZE + 0.3, 0.12, 0.25)


SOUNDS = (
    Effect("joke-cow", VOICES, cow),
    Effect("joke-duck-sneeze", VOICES, duck_sneeze),
    Effect("joke-shower-song", VOICES, shower_song),
    Effect("joke-cat", VOICES, cat),
    Effect("joke-snoring", VOICES, snoring),
)

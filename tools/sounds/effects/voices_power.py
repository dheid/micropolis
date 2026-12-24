"""What answers where power is made: a wire, steam, a counter, a blade and the sun."""

import numpy as np

from sounds import bodies, synth, toys
from sounds.families import VOICES, Effect
from sounds.synth import RATE, Audio, Layer

HUM = 98  # Hz, G2, near the hum of a real wire
# Hz that stand out of the hum, and how often per second they tremble
HUMS = ((880, 8.5), (622, 5.5))
TREMBLING = 0.22  # octaves
HUMMING = 0.95  # seconds
SPARK = synth.Grain(per_second=330, low=2500, high=12_000, length=0.0009)


def wire(seed: int) -> Audio:
    """A wire hums on one note, trembles in it, and lets off a tiny spark."""
    middle, often = toys.variant(HUMS, seed)
    seconds = HUMMING
    buzz = synth.tone(np.full(round(seconds * RATE), float(HUM)), "saw")
    beating = synth.tone(np.full(len(buzz), HUM * 1.012), "saw")
    source = synth.saturate(buzz + beating, 2)
    source += 0.01 * synth.noise(seconds, seed, 3000, 16_000)
    at = synth.times(seconds)
    trembles = TREMBLING * np.sin(2 * np.pi * often * at)

    def singing(frequencies: Audio, moment: Audio) -> Audio:
        away = np.log2(np.maximum(frequencies, 1) / middle)
        away = away - np.interp(moment, at, trembles)
        return np.asarray(np.exp(-((away / 0.3) ** 2)) + 0.1 / (1 + away**2))

    hum = synth.normalized(synth.shaded(source, singing))
    hum *= toys.curve(((0, 0.5), (0.03, 0.9), (0.4, 1), (0.8, 0.8), (seconds, 0)))
    spark = synth.normalized(synth.grains(0.05, seed, SPARK))
    layers = [Layer(hum), Layer(spark, 0.86, -11)]
    return toys.ended(layers, seconds, 0.06)


# seconds, length and dB of the puffs that leave the valve
PUFFS = (((0, 0.85, 0),), ((0, 0.16, -2), (0.2, 0.7, 0)))
VALVE = bodies.TIN._replace(loss=0.03, leak=35)


def steam(seed: int) -> Audio:
    """A valve opens, steam shoots out and gets tired, and the valve falls shut."""
    puffs = toys.variant(PUFFS, seed)
    layers = []
    end = 0.0
    for number, (start, length, level) in enumerate(puffs):
        jet = toys.air(((0, 3600), (length, 1300)), 1, seed + number, 0)
        jet *= toys.curve(((0, 0), (0.006, 1), (0.35 * length, 0.55), (length, 0)))
        body = toys.air(((0, 620), (length, 380)), 0.7, seed + 5 + number)
        body *= toys.curve(((0, 0), (0.006, 1), (0.3 * length, 0.4), (length, 0)))
        layers += [Layer(jet, start, level), Layer(body, start, level - 4)]
        end = start + length
    clacks = ((0, 740, -9), (end - 0.05, 554, -10))
    layers += toys.strokes(VALVE, clacks, 0.09, seed)
    return toys.ended(layers, end + 0.08, 0.05)


# seconds of the ticks: a counter that finds something, and calms down
TICKS = (
    (0, 0.14, 0.23, 0.29, 0.33, 0.36, 0.42, 0.45, 0.53, 0.7, 0.95),
    (0, 0.05, 0.22, 0.27, 0.45, 0.48, 0.51, 0.55, 0.62, 0.66, 0.81),
)
COUNTER = bodies.WOOD._replace(loss=0.08, leak=100)
CONE = bodies.WOOD._replace(loss=0.09, leak=50)


def ticks(starts: tuple[float, ...], seed: int) -> list[Layer]:
    """A counter with a small paper cone; each tick is one touch of a wooden pin."""
    levels = np.random.default_rng(seed).uniform(-4, 0, len(starts))
    hits = [
        (start, 1568, float(level)) for start, level in zip(starts, levels, strict=True)
    ]
    return [
        *toys.strokes(COUNTER, hits, 0.03, seed, bodies.HAMMER),
        *toys.strokes(CONE, [(at, 622, lv - 5) for at, _, lv in hits], 0.04, seed),
    ]


def counter(seed: int) -> Audio:
    """The counter in the reactor hall ticks, faster for a moment, and calms down."""
    starts = toys.variant(TICKS, seed)
    return toys.ended(ticks(starts, seed), starts[-1] + 0.12, 0.05, 0.12)


# seconds at which a blade is nearest, and how wide it swings
BLADES = ((0.12, 0.62), (0.1, 0.46, 0.82))
SWINGS = (0.15, 0.1)  # seconds


def blade(seed: int) -> Audio:
    """The blades of a wind turbine come by one after the other: whoom, whoom."""
    nearest = toys.variant(BLADES, seed)
    swing = toys.variant(SWINGS, seed)
    seconds = nearest[-1] + 0.45
    at = synth.times(seconds)
    away = np.min([np.abs(at - middle) for middle in nearest], axis=0)
    near = np.exp(-((away / swing) ** 2))
    points = [(0.0, 400.0)]
    for middle in nearest:
        # it comes nearer brighter than it goes
        points += [(middle - 0.05, 900), (middle + 0.12, 430), (middle + 0.22, 320)]
    points.append((seconds, 300))
    whoosh = toys.air(points, 0.55, seed) * near
    whum = synth.tone(np.full(len(at), 123.47), "saw") * near**2

    def dull(frequencies: Audio, _seconds: Audio) -> Audio:
        return np.asarray(1 / (1 + (frequencies / 420) ** 2))

    gears = bodies.struck(bodies.TIN._replace(loss=0.04, leak=30), 988, 0.06, seed)
    layers = [
        Layer(whoosh),
        Layer(synth.normalized(synth.shaded(whum, dull)) * near, level=-24),
        *(Layer(gears, middle + 0.2, -19) for middle in nearest),
    ]
    return toys.ended(layers, seconds, 0.15)


# Hz of the glasses that the light touches: D6 G6 A6 B6 D7 G7, up, and there and back
GLASSES = (
    (1174.66, 1567.98, 1760, 1975.53, 2349.32, 3135.96),
    (2349.32, 1975.53, 1567.98, 1975.53, 2349.32, 3135.96),
)
GLINT = 0.055  # seconds between two of them
GLASS = bodies.GLASS._replace(loss=0.0012, leak=3)
TREMBLE = 11  # times per second


def shimmer(seed: int) -> Audio:
    """Light runs over panes of glass, which ring and tremble."""
    glasses = toys.variant(GLASSES, seed)
    hits = [
        (GLINT * number * (1 + 0.04 * number), hertz, number - 6)
        for number, hertz in enumerate(glasses)
    ]
    seconds = 1.15
    at = synth.times(seconds)
    held = np.zeros(len(at))
    for number, (start, hertz, _) in enumerate(hits):
        rise = np.clip((at - start) / 0.12, 0, 1) * np.exp(-(at - start) / 0.35)
        tremble = 0.6 + 0.4 * np.sin(2 * np.pi * (TREMBLE + number) * at + number)
        held += rise * tremble * np.sin(2 * np.pi * hertz * 1.002 * at)
    layers = [
        *toys.strokes(GLASS, hits, 0.8, seed, bodies.Beater(0.0008, 0.06)),
        Layer(synth.normalized(held), level=-2),
    ]
    return toys.ended(layers, seconds, 0.5, 0.35)


SOUNDS = (
    Effect("voice-power", VOICES, wire, variants=2),
    Effect("voice-coal", VOICES, steam, variants=2),
    Effect("voice-nuclear", VOICES, counter, variants=2),
    Effect("voice-wind-turbine", VOICES, blade, variants=2),
    Effect("voice-solar", VOICES, shimmer, variants=2),
)

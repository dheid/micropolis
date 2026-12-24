"""A ship on the water."""

import numpy as np

from sounds import synth
from sounds.families import SCENERY, Effect
from sounds.synth import Audio, Layer

G2, B2 = 98, 123.47  # Hz of the two reeds, which fit every key of the music
SHORT, PAUSE, LONG = 0.38, 0.12, 1.15  # seconds of the blasts and between them
VALVE = 0.05  # seconds until the steam is at full pressure, and until it is gone
FLAT = 0.07  # share by which a pitch is too low while the pressure rises
TIRED = 0.035  # share by which the long blast sinks when the steam runs out
SINKS = 0.35  # seconds that this takes
AIR = 0.09  # level of the steam beside the reeds
SHORES = ((0.41, -13, 900), (0.78, -21, 500))  # seconds, dB and Hz of the echoes
AWAY = 2600  # Hz, what the way across the water leaves of the highs


def horn(seed: int) -> Audio:
    """A small steamer greets across the water, short and long, and tires at the end."""
    blasts = synth.layered(
        Layer(_blast(SHORT, seed)), Layer(_blast(LONG, seed + 1), SHORT + PAUSE, 1)
    )
    echoes = [
        Layer(synth.shaded(blasts, _dull(highest)), start, level)
        for start, level, highest in SHORES
    ]
    return synth.layered(Layer(synth.shaded(blasts, _dull(AWAY))), *echoes)


def _blast(seconds: float, seed: int) -> Audio:
    whole = seconds + VALVE
    course = synth.envelope(whole, (0, 0), (VALVE, 1), (seconds, 0.9), (whole, 0))
    size = len(course)
    tired = TIRED * synth.envelope(whole, (0, 0), (whole - SINKS, 0), (whole, 1))
    bend = 1 - FLAT * synth.fall(size, VALVE / 2) - tired * (seconds > SHORT)
    reeds = synth.tone(G2 * bend, "saw") + 0.8 * synth.tone(B2 * bend, "saw")
    steam = synth.noise(whole, seed, 700, 16_000)
    blown = synth.saturate(synth.normalized(synth.shaded(reeds, _funnel)), 2)
    return np.asarray((blown + AIR * steam) * course**1.5)


def _funnel(frequencies: Audio, _seconds: Audio) -> Audio:
    """The brass funnel, which carries the overtones that small speakers play."""
    octaves = np.log2(np.maximum(frequencies, 1) / 480)
    return np.asarray(1 / (1 + (octaves / 1.3) ** 4))


def _dull(highest: float) -> synth.Shade:
    def gain(frequencies: Audio, _seconds: Audio) -> Audio:
        return np.asarray(1 / (1 + (frequencies / highest) ** 1.6))

    return gain


# a sound of the engine, which plays in the classic mode too: beside the others
SHIP = SCENERY._replace(folder="")
SOUNDS = (Effect("honkhonk-low", SHIP, horn, replaces="honkhonk-low.wav"),)

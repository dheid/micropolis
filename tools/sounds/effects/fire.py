"""A fire: the bell of the toy fire engine, crackling, and a roof that bursts."""

import numpy as np

from sounds import bodies, debris, drama, synth
from sounds.drama import Hit
from sounds.families import DISASTER, Effect
from sounds.synth import RATE, Audio, Layer

SECONDS = 3.9
BURST = 1.45  # seconds, when the roof bursts into flames: the climax
HOLE = 2.4  # seconds, when the fire has used up its air
WINK = 2.8  # seconds, when a kettle boils that nobody took off the stove
# a small bell of brass that is rung by hand: prime, third, fifth, octave and above
BELL = bodies.Body((1, 1.2, 1.5, 2, 2.67, 3.35), loss=0.006, leak=6, split=0.004)
RINGING = 987.77  # Hz, B5
STROKE = 0.115  # seconds between two strokes of its clapper
FLUTTER = 14  # times per second that the flames turn, which tells fire from wind
BEAMS = (Hit(0, 174, 0, -0.5), Hit(0.09, 233, -2, 0.5), Hit(0.21, 196, -3, -0.2))
SPLINTERS = debris.Grit(
    low=180, high=5200, touches=12_000, many=0.6, quiet=0.7, uneven=0.6
)
EMBERS = debris.Heap(low=700, high=6000, ring=1.4, contact=1.4, bouncing=0.2)
BOIL = 0.85  # seconds that the kettle whistles


def burning(seed: int) -> Audio:
    """The bell rings, it crackles, the roof bursts, and a kettle whistles."""
    heat = synth.envelope(
        SECONDS,
        (0, 0.11),
        (0.5, 0.15),
        (1.1, 0.42),
        (BURST, 0.7),
        (BURST + 0.12, 1),
        (HOLE - 0.25, 0.7),
        (HOLE, 0.04),
        (HOLE + 0.12, 0.04),
        (HOLE + 0.45, 0.3),
        (SECONDS, 0.1),
    )

    def flames(ear: int) -> Audio:
        return _flames(heat, ear)

    def crackling(ear: int) -> Audio:
        many = 30 + 100 * heat
        many[: round(0.02 * RATE)] += 200  # the first spark answers at once
        return debris.tumbling(EMBERS, many, ear) * np.sqrt(heat)

    layers = [
        Layer(drama.wide(flames, seed), level=0),
        Layer(drama.wide(crackling, seed + 10), level=2),
        Layer(_bell(seed), level=-15, side=-0.25),
        Layer(_burst(seed), start=BURST, level=3),
        Layer(kettle(seed), start=WINK, level=-23, side=0.5),
    ]
    return drama.finished(layers, SECONDS)


def _flames(heat: Audio, seed: int) -> Audio:
    """Air that flares and flutters, brighter the hotter it is."""
    at = np.arange(len(heat)) / RATE
    flutter = np.exp(0.55 * drama.wavering(SECONDS, FLUTTER, seed + 5))
    strong = heat * np.minimum(flutter, 2.2) / 2.2

    def glow(frequencies: Audio, seconds: Audio) -> Audio:
        open_to = 240 + 1500 * np.interp(seconds, at, strong)
        low = 1 / (1 + (130 / np.maximum(frequencies, 1)) ** 4)
        return np.asarray(low / (1 + (frequencies / open_to) ** 2))

    air = synth.shaded(synth.colored(SECONDS, seed, -3), glow)
    return synth.normalized(air) * strong


def _bell(seed: int) -> Audio:
    """It is rung as fast as an arm can, and nearer with every stroke."""
    strokes = np.arange(0, BURST + 0.05, STROKE)
    late = np.random.default_rng(seed).uniform(0, 0.012, len(strokes))
    thrown = [
        Hit(float(start + late[number] * (number > 0)), RINGING, 6 * start - number % 2)
        for number, start in enumerate(strokes)
    ]
    return synth.layered(*drama.hits(BELL, thrown, 0.3, seed, bodies.HAMMER))


def _burst(seed: int) -> Audio:
    """The flames leap up with a deep breath, and the beams of the roof break."""
    seconds = HOLE - BURST
    course = synth.envelope(seconds, (0, 0.6), (0.06, 1), (0.5, 0.45), (seconds, 0))

    def splinters(ear: int) -> Audio:
        return debris.grinding(SPLINTERS, course, ear)

    layers = [
        Layer(drama.boom(88, seconds, 0.2), level=-5),
        Layer(drama.wide(splinters, seed + 20), level=-1),
        *drama.hits(bodies.WOOD, BEAMS, 0.4, seed + 30),
    ]
    return synth.normalized(synth.layered(*layers)[: len(course)])


def kettle(seed: int) -> Audio:
    """It hums, whistles its one note, and is out of steam."""
    pitch = synth.envelope(
        BOIL, (0, 880), (0.3, 1480), (0.42, 1568), (0.68, 1560), (BOIL, 1050)
    )
    pitch *= 1 + 0.012 * np.sin(2 * np.pi * 19 * synth.times(BOIL))
    steam = synth.noise(BOIL, seed, 1200, 9000)
    whistle = synth.tone(pitch) + 0.25 * synth.tone(2 * pitch) + 0.3 * steam
    points = (0, 0), (0.2, 0.35), (0.42, 1), (0.66, 0.9), (BOIL, 0)
    return synth.normalized(whistle * synth.envelope(BOIL, *points))


SOUNDS = (Effect("disaster-fire", DISASTER, burning),)

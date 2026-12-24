"""The shore and the port: small waves, gulls, horns and a bell on a buoy."""

from typing import NamedTuple

import numpy as np

from sounds import bodies, circles, distance, synth, water
from sounds.bodies import Body
from sounds.cries import Point, cry
from sounds.distance import Away
from sounds.families import AMBIENCE, SCENERY, Effect
from sounds.synth import RATE, Audio, Layer

SHORE = 36  # seconds
WAVES = 9  # that come in, never at the same pace
SWELL = (4.6, 6.6)  # seconds of one of them


class Part(NamedTuple):
    """What a wave does: it comes, falls over and runs back between the stones."""

    middle: float  # Hz
    octaves: float
    level: float  # dB
    course: tuple[tuple[float, float], ...]  # share of its time, and level


WAVE = (
    Part(260, 1, 0, ((0, 0), (0.34, 1), (0.6, 0.35), (1, 0))),
    Part(760, 0.7, -8, ((0, 0), (0.2, 0.1), (0.38, 1), (0.62, 0.25), (1, 0))),
    Part(5400, 0.9, -11, ((0, 0), (0.3, 0.05), (0.44, 1), (0.7, 0.4), (1, 0))),
)
STONES = -13  # dB of the bubbles in the water that runs back
PER_SECOND = 45  # of them
LAKE = -11  # dB of the water between the waves


def shore(seed: int) -> Audio:
    """Small waves on a bank of stones, one after the other and never in step."""
    random = np.random.default_rng(seed)
    found = np.zeros((SHORE * RATE, 2))
    noises = [
        circles.wide(SHORE, seed + 10 * number, circles.bell(part.middle, part.octaves))
        for number, part in enumerate(WAVE, 1)
    ]
    for number, chance in enumerate(random.uniform(-0.22, 0.22, WAVES)):
        second = (number + chance) * SHORE / WAVES
        seconds = random.uniform(*SWELL)
        size, side = round(seconds * RATE), random.uniform(-0.6, 0.6)
        ears = np.sqrt(np.array([1 - side, 1 + side]))
        strength = random.uniform(0.7, 1)
        places = (round(second * RATE) + np.arange(size)) % len(found)
        way = np.linspace(0, 1, size)
        for noise, part in zip(noises, WAVE, strict=True):
            shares, levels = np.transpose(part.course)
            course = np.interp(way, shares, levels) ** 1.5
            level = strength * 10 ** (part.level / 20)
            found[places] += level * course[:, None] * noise[places] * ears
        circles.put(found, strength * _stones(size, seed + number), second, side)
    level = np.sqrt((found**2).mean()) * 10 ** (LAKE / 20)
    lake = circles.wide(SHORE, seed + 90, circles.bell(380, 1.2))
    return synth.normalized(found + level * lake)


def _stones(size: int, seed: int) -> Audio:
    """The bubbles that the water leaves between the stones."""
    way = np.linspace(0, 1, size)
    course = PER_SECOND * np.interp(way, (0.36, 0.5, 0.92), (0, 1, 0))
    return 3 * 10 ** (STONES / 20) * water.bubbling(380, 1500, course, seed)


HARBOUR = Away(highest=3600, echo=-14, seconds=0.8)
GULL = (1, 0.9, 0.75, 0.5, 0.3, 0.2, 0.1)  # its overtones
KIA = (  # seconds, Hz and level of one cry
    Point(0, 640, 0),
    Point(0.05, 980, 0.8),
    Point(0.13, 1240, 1),
    Point(0.26, 1080, 0.7),
    Point(0.36, 760, 0),
)
MEW = (
    Point(0, 700, 0),
    Point(0.1, 900, 0.7),
    Point(0.38, 1110, 1),
    Point(0.62, 980, 0.7),
    Point(0.8, 690, 0),
)
HOARSE = (63, 0.35)  # per second, and how deep, the roughness of its throat
BREATH = 0.09  # level of the air in its throat


def gull(seed: int) -> Audio:
    """One that laughs, one that mews and one that has seen a fish."""
    cries = (
        [(KIA, 0.27 * turn, 1 - 0.04 * turn, -2.0 * turn) for turn in range(4)],
        [(MEW, 0, 1, 0), (MEW, 0.98, 0.9, -4)],
        [(MEW, 0, 1.12, 0), (KIA, 0.8, 1.05, -2), (KIA, 1.06, 1, -5)],
    )[(seed - 1) % 3]
    speed, depth = HOARSE
    parts = []
    for points, start, pitch, level in cries:
        call = cry([each._replace(hertz=pitch * each.hertz) for each in points], GULL)
        at = np.arange(len(call)) / RATE
        rough = 1 - depth * (0.5 + 0.5 * np.sin(2 * np.pi * speed * at + seed))
        air = synth.noise(len(call) / RATE, seed + 5, 2500, 15_000)
        whole = synth.normalized(call) + BREATH * air * np.hanning(len(call))
        parts.append(Layer(whole * rough, start, level))
    return distance.far(synth.layered(*parts), HARBOUR)


class Horn(NamedTuple):
    """The horn of a ship: its reeds and when it blows."""

    reeds: tuple[float, ...]  # Hz
    blasts: tuple[tuple[float, float], ...]  # seconds and length


HORNS = (
    Horn((98, 146.83), ((0, 2.3),)),  # a freighter: G2 and D3
    Horn((123.47, 196), ((0, 0.95), (1.25, 1.3))),  # a ferry: B2 and G3
)
ACROSS = Away(highest=750, echo=-5, seconds=1.8)
BRASS = Away(highest=620, echo=-4, seconds=2.2)
VALVE = 0.16  # seconds until a horn has its full breath, and until it is out


def ship_horn(seed: int) -> Audio:
    """A freighter once and long, a ferry twice, both out in the haze."""
    horn = HORNS[(seed - 1) % len(HORNS)]
    blasts = [
        Layer(_blown([(0, 0.965), (VALVE, 1), (length, 0.985)], horn.reeds), start)
        for start, length in horn.blasts
    ]
    return distance.far(synth.layered(*blasts), ACROSS)


def _blown(course: list[tuple[float, float]], reeds: tuple[float, ...]) -> Audio:
    """Reeds in a funnel whose pitch follows the course of (second, share)."""
    seconds = course[-1][0]
    bend = synth.envelope(seconds, *course)
    whole = sum(synth.tone(hertz * bend, "saw") for hertz in reeds)
    breath = synth.envelope(
        seconds, (0, 0), (VALVE, 1), (seconds - VALVE, 0.9), (seconds, 0)
    )
    # the funnel brings out what small speakers can play
    formed = synth.shaded(np.asarray(whole), _funnel)
    return synth.saturate(synth.normalized(formed), 1.5) * breath**1.5


def _funnel(frequencies: Audio, _seconds: Audio) -> Audio:
    octaves = np.log2(np.maximum(frequencies, 1) / 400)
    return np.asarray(1 / (1 + (octaves / 1.2) ** 4))


FOG = ((0, 0.97), (0.2, 1), (2.1, 1), (2.32, 0.75), (2.85, 0.745))  # G2, then D2
FOG_REEDS = (98, 98.7, 196)  # Hz, two of them beat slowly


def foghorn(_seed: int) -> Audio:
    """The old horn on the mole: a long note, and a grunt when the air runs out."""
    return distance.far(_blown(list(FOG), FOG_REEDS), BRASS)


# a small bell whose third is a major one: G B D and the G above
BRONZE = Body((1, 1.26, 1.5, 2, 2.67, 3.01, 4.1), loss=0.0011, leak=1.1, split=0.003)
BELL = 783.99  # Hz, G5
SWAYS = (  # seconds and dB of the strokes, as the waves will have it
    ((0, 0), (0.86, -5), (1.31, -2), (2.6, -7)),
    ((0, -4), (0.52, 0), (1.72, -3)),
)
MOLE = Away(highest=9000, echo=-14, seconds=1)


def buoy(seed: int) -> Audio:
    """The bell of a buoy that sways in the waves, struck as they come."""
    strokes = [
        Layer(
            bodies.struck(BRONZE, BELL, 2.2, seed + 7 * number, bodies.HAMMER),
            start,
            level,
        )
        for number, (start, level) in enumerate(SWAYS[(seed - 1) % len(SWAYS)])
    ]
    return distance.far(synth.layered(*strokes), MOLE)


SOUNDS = (
    Effect("shore", AMBIENCE, shore),
    Effect("gull", SCENERY, gull, variants=3),
    Effect("ship-horn", SCENERY, ship_horn, variants=2, muffled=True),
    Effect("foghorn", SCENERY, foghorn, muffled=True),
    Effect("buoy-bell", SCENERY, buoy, variants=2),
)

"""The yearly budget: the till of the town hall counts in the notes of the leitmotif.

It is heard once a year, so it is a small thing that one likes to hear again, and no
fanfare: the till opens, coins fall in or are taken out, and that is all.
"""

import numpy as np

from sounds import bodies, debris, finish, synth
from sounds.families import NEWS, Effect
from sounds.synth import RATE, Audio, Layer

SECONDS = 1.35
FADE = 0.25  # seconds
D5, E5, G5, A5, B5, D6, G6, A6, B6, D7 = 74, 76, 79, 81, 83, 86, 91, 93, 95, 98  # MIDI
# seconds and MIDI, at the uneven pace of a hand that counts
COINS_IN = ((0.34, G6), (0.43, A6), (0.55, B6), (0.72, D7))
COINS_OUT = ((0.34, B5), (0.53, A5), (0.76, G5))
KEY = bodies.WOOD._replace(loss=0.09, leak=30)
LEVER = bodies.TIN._replace(loss=0.025, leak=40)
CUP = bodies.Body(bodies.CUP, loss=0.0025, leak=6, split=0.002)  # the bell of the till
COIN = bodies.Body((1, 2.3, 3.9, 5.7), loss=0.004, leak=11, split=0.006)
DRAWER = bodies.WOOD._replace(loss=0.05, leak=16)
SLIDE = debris.Grit(low=350, high=5500, touches=7000, many=1, quiet=0.5, uneven=0.3)
OPENED = 0.24  # seconds, when the drawer is open


def hertz(pitch: float) -> float:
    """Hz of a MIDI pitch."""
    return float(440 * 2 ** ((pitch - 69) / 12))


def surplus(seed: int) -> Audio:
    """The key, the bell, the drawer, and four coins that rise as they fall in."""
    layers = [
        *_opened(seed),
        Layer(bodies.struck(CUP, hertz(D6), 0.9, seed), start=0.05, level=-9),
        Layer(bodies.struck(CUP, hertz(G5), 0.9, seed + 1), start=0.05, level=-12),
    ]
    for number, (start, pitch) in enumerate(COINS_IN):
        layers += _coin(start, pitch, -4 - number, seed + 10 + number)
    return _closed(layers)


def deficit(seed: int) -> Audio:
    """The key without the bell, three coins that are taken out, the drawer shuts."""
    layers = _opened(seed)
    for number, (start, pitch) in enumerate(COINS_OUT):
        layers += _coin(start, pitch, -2 - number, seed + 10 + number)
    shut = COINS_OUT[-1][0] + 0.24
    layers += [
        Layer(_sliding(0.13, seed + 3), start=shut - 0.12, level=-19),
        Layer(bodies.struck(DRAWER, 247, 0.3, seed + 4, bodies.FELT), shut, -10),
        Layer(bodies.struck(LEVER, 660, 0.12, seed + 5), shut + 0.01, -19),
    ]
    return _closed(layers)


def _opened(seed: int) -> list[Layer]:
    """A key goes down, and the drawer slides out until it stops."""
    stop = bodies.struck(DRAWER, 330, 0.2, seed + 1, bodies.FELT)
    return [
        Layer(bodies.struck(KEY, 587, 0.08, seed), level=-7),
        Layer(bodies.struck(LEVER, 1320, 0.09, seed), start=0.018, level=-15),
        Layer(_sliding(OPENED - 0.06, seed), start=0.06, level=-18),
        Layer(stop, start=OPENED, level=-8),
    ]


def _sliding(seconds: float, seed: int) -> Audio:
    """Wood that runs on wood."""
    course = synth.envelope(seconds, (0, 0.2), (0.7 * seconds, 1), (seconds, 0.3))
    return debris.grinding(SLIDE, course, seed)


def _coin(start: float, pitch: int, level: float, seed: int) -> list[Layer]:
    """A coin that touches another one, and once more, softer."""
    coin = bodies.struck(COIN, hertz(pitch), 0.45, seed)
    wood = bodies.struck(KEY, 494, 0.06, seed + 1)
    return [
        Layer(coin, start, level),
        Layer(coin, start + 0.045, level - 11),
        Layer(wood, start, level - 9),
    ]


def _closed(layers: list[Layer]) -> Audio:
    """All of it in a little room, gone after SECONDS."""
    mix = finish.in_room(synth.normalized(synth.layered(*layers)), 0.2)
    size = min(len(mix), round(SECONDS * RATE))
    fade = synth.envelope(SECONDS, (0, 1), (SECONDS - FADE, 1), (SECONDS, 0))
    return np.asarray(mix[:size] * fade[:size])


SOUNDS = (
    Effect("budget-surplus", NEWS, surplus),
    Effect("budget-deficit", NEWS, deficit),
)

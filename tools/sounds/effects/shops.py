"""The street with the shops: people who talk, the bell of a door and of a bicycle."""

import numpy as np

from sounds import babble, bodies, circles, distance, synth
from sounds.bodies import Beater, Body
from sounds.distance import Away
from sounds.families import AMBIENCE, SCENERY, Effect
from sounds.synth import Audio, Layer

MURMUR = 22  # seconds
STREET = Away(highest=2000, echo=-7, seconds=0.45)
PAVEMENT = -15  # dB of the air of the street below the voices

DOOR = Away(highest=5200, echo=-14, seconds=0.3)
BRASS = Body((1, 2.02, 2.74, 4.1), loss=0.0016, leak=5, split=0.004)
SPRING = Beater(0.00025, 0.12)
# Hz, and seconds and dB of the strokes: D6, and B5 with a shorter spring
DOORS = (
    (1174.66, ((0, -2), (0.13, 0), (0.29, -4), (0.42, -8), (0.6, -13))),
    (987.77, ((0, 0), (0.19, -4), (0.34, -9))),
)

CORNER = Away(highest=5500, echo=-15, seconds=0.3)
CUP = Body((1, 1.98, 3.02, 4.6), loss=0.0011, leak=7, split=0.005)
STRIKER = Beater(0.0002, 0.2)
CLICKING = 0.042  # seconds between two strokes of the little wheel in the bell
# Hz, and second and strokes of each push of the thumb: A6 twice, G6 once
PUSHES = ((1760.0, ((0, 6), (0.42, 7))), (1567.98, ((0, 10),)))


def murmur(seed: int) -> Audio:
    """People in front of the shops, too many to follow one of them."""
    said = babble.around(MURMUR, babble.STREET, seed)
    level = np.sqrt((said**2).mean()) * 10 ** (PAVEMENT / 20)
    air = circles.wide(MURMUR, seed + 1, circles.bell(380, 1.3))
    return distance.around(said + level * air, STREET)


def door_bell(seed: int) -> Audio:
    """A small brass bell on a spring, over the door of a shop down the street."""
    hertz, strokes = DOORS[(seed - 1) % len(DOORS)]
    return distance.far(
        synth.layered(
            *(
                Layer(bodies.struck(BRASS, hertz, 0.65, seed, SPRING), start, level)
                for start, level in strokes
            )
        ),
        DOOR,
    )


def bicycle_bell(seed: int) -> Audio:
    """A thumb pushes the lever, and the little wheel strikes the bell: dring."""
    hertz, pushes = PUSHES[(seed - 1) % len(PUSHES)]
    strokes = [
        Layer(
            bodies.struck(CUP, hertz, 0.45, seed + number % 2, STRIKER),
            start + number * CLICKING * (1 + 0.03 * number),
            -5 + min(number, 3) - 2 * (number % 2),
        )
        for start, count in pushes
        for number in range(count)
    ]
    return distance.far(synth.layered(*strokes), CORNER)


SOUNDS = (
    Effect("crowd-murmur", AMBIENCE, murmur),
    Effect("shop-door-bell", SCENERY, door_bell, variants=2),
    Effect("bicycle-bell", SCENERY, bicycle_bell, variants=2),
)

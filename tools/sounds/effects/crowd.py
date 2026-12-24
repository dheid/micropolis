"""The citizens have an opinion: they cheer, grumble or boo, a village or a metropolis.

In each sound the crowd makes one gesture, and somebody is late or odd. Rising and
clapping is a cheer, syllables behind closed lips are a grumble, and one long falling
"ooh" is a boo, which ends with a wink, because nobody here hates the mayor.
"""

import numpy as np

from sounds import crowds, people, synth
from sounds.crowds import Mass, Seat
from sounds.families import CROWD, Effect
from sounds.people import Call, Figure, Speaker
from sounds.synth import Audio, Layer

BAKER = Figure(118, 1.12, rough=0.4)
GRANDFATHER = Figure(147, 1.06, rough=0.55, quaver=0.02, per_second=6.4)
POSTMAN = Figure(186, 1.2, rough=0.15)
TEACHER = Figure(228, 1.24, rough=0.05)
GRANDMOTHER = Figure(262, 1.16, rough=0.3, quaver=0.03, per_second=6.8)
BOY = Figure(318, 1.38)
GIRL = Figure(372, 1.48, rough=0.02)

VILLAGE_ROOM, SQUARE_ROOM = 0.22, 0.5
VILLAGE_CHEERS = 2.6  # seconds
VILLAGE_GRUMBLES = 2.4
VILLAGE_BOOS = 2.8
CITY_CHEERS = CITY_BOOS = 2.9
CITY_GRUMBLES = 2.8

CHEERING = (
    (
        Seat(POSTMAN, 0, -0.3),
        Seat(GRANDMOTHER, 0.09, 0.5, -2),
        Seat(BAKER, 0.15, 0.1),
        Seat(BOY, 0.24, -0.7, -3),
    ),
    (
        Seat(TEACHER, 0, 0.3),
        Seat(BAKER, 0.07, -0.5),
        Seat(GIRL, 0.18, 0.7, -4),
        Seat(POSTMAN, 0.27, -0.1, -1),
    ),
    (
        Seat(BAKER, 0, -0.2),
        Seat(TEACHER, 0.11, 0.6, -1),
        Seat(GRANDFATHER, 0.17, -0.6),
        Seat(GRANDMOTHER, 0.29, 0.2, -2),
    ),
)
LATE = (  # who comes too late with it
    (people.YAY, Seat(GIRL, 1.55, 0.6, -3)),
    (people.HOORAY, Seat(GRANDFATHER, 1.33, -0.6, -3)),
    (people.YAY, Seat(BOY, 1.5, 0.4, -4)),
)
PAIRS = ((900, 0.21, -0.5), (1250, 0.17, 0.4), (1600, 0.25, 0))
GRUMBLING = (
    (BAKER, POSTMAN, GRANDFATHER, TEACHER),
    (GRANDFATHER, GRANDMOTHER, BAKER, POSTMAN),
    (POSTMAN, GRANDFATHER, TEACHER, BAKER),
)
# when each of them mumbles, for how long and where: never more than two at once
TURNS = ((0, 0.95, -0.2), (0.34, 0.85, 0.6), (0.72, 0.8, -0.7), (1.06, 0.6, 0.3))
# two who stand near while the square murmurs
NEAR = ((POSTMAN, BAKER), (GRANDFATHER, TEACHER), (BAKER, GRANDMOTHER))
# seconds and levels: a square grumbles in waves
HEAVES = (
    *((0, 0.5), (0.22, 1), (0.46, 0.35), (0.72, 1), (0.98, 0.35), (1.25, 0.9)),
    *((1.6, 0.4), (2.2, 0.15), (CITY_GRUMBLES, 0)),
)
LOWER = 0.82  # who grumbles speaks lower than usual
BOOING = (
    (
        Seat(BAKER, 0, 0.1),
        Seat(TEACHER, 0.16, -0.6, -1),
        Seat(POSTMAN, 0.36, 0.6),
        Seat(GRANDMOTHER, 0.55, -0.2, -2),
    ),
    (
        Seat(POSTMAN, 0, -0.4),
        Seat(GRANDFATHER, 0.18, 0.3),
        Seat(BOY, 0.33, 0.7, -3),
        Seat(BAKER, 0.52, -0.1),
    ),
    (
        Seat(GRANDFATHER, 0, 0.4),
        Seat(BAKER, 0.14, -0.3),
        Seat(TEACHER, 0.38, 0.1, -1),
        Seat(POSTMAN, 0.58, -0.7),
    ),
)

CHEERERS = Mass(110, 320, wave=0.75)
MURMURERS = Mass(88, 210, wave=0.35, voices=22)
SIGHERS = Mass(110, 270, wave=0.35, voices=16)
BOOERS = Mass(110, 300, wave=0.6)


def cheered(seed: int, speaker: Speaker = people.said) -> Audio:
    """The village cheers and claps, and one is late."""
    number = _variant(seed)
    late, seat = LATE[number]
    details: tuple[list[Layer], ...] = (
        [],
        [Layer(crowds.ratchet(seed), 0.8, -11, 0.7)],
        [Layer(crowds.hat(seed), 1.95, -9, -0.5)],
    )
    layers = [
        *crowds.together(people.HOORAY, CHEERING[number], seed, speaker),
        *_quieter(crowds.clapping(PAIRS, 0.75, 2.0, seed), -5),
        *crowds.together(late, [seat], seed + 5, speaker),
        *details[number],
    ]
    return crowds.gathered(layers, VILLAGE_CHEERS, VILLAGE_ROOM)


def grumbled(seed: int, speaker: Speaker = people.said) -> Audio:
    """The village mumbles into its beard until somebody has had enough."""
    number = _variant(seed)
    random = np.random.default_rng(seed)
    layers = [
        crowds.alone(
            people.mumbled(seconds, random),
            Seat(_lower(figure), start, side),
            seed + place,
            speaker,
        )
        for place, (figure, (start, seconds, side)) in enumerate(
            zip(GRUMBLING[number], TURNS, strict=True)
        )
    ]
    last = (
        (people.SIGH, Seat(GRANDMOTHER, 1.55, -0.4)),
        (people.HUMPH, Seat(TEACHER, 1.78, 0.5)),
        (people.SIGH, Seat(BAKER, 1.55, 0.2, 1)),
    )
    layers.append(crowds.alone(*last[number], seed, speaker))
    return crowds.gathered(layers, VILLAGE_GRUMBLES, VILLAGE_ROOM)


def booed(seed: int, speaker: Speaker = people.said) -> Audio:
    """The village boos, and what comes after it takes the edge off."""
    number = _variant(seed)
    winks = (
        crowds.alone(people.OH, Seat(GIRL, 2.3, 0.5, -3), seed, speaker),
        Layer(people.raspberry(seed), 2.2, -1, -0.5),
        crowds.alone(_short(people.BOO), Seat(GIRL, 2.2, -0.3, -3), seed, speaker),
    )
    layers = [
        *crowds.together(people.BOO, BOOING[number], seed, speaker),
        winks[number],
    ]
    return crowds.gathered(layers, VILLAGE_BOOS, VILLAGE_ROOM)


def city_cheered(seed: int, speaker: Speaker = people.said) -> Audio:
    """A cheer runs through the square, and applause follows it like rain."""
    number = _variant(seed)
    near = (
        (Seat(TEACHER, 0, -0.8), Seat(BOY, 0.5, 0.8, -3)),
        (Seat(BAKER, 0, 0.8), Seat(GRANDMOTHER, 0.42, -0.8, -2)),
        (Seat(POSTMAN, 0, 0.7), Seat(GIRL, 0.6, -0.8, -4)),
    )
    rain = synth.envelope(2.7, (0, 0), (0.45, 0.1), (1.2, 1), (1.9, 0.8), (2.7, 0.1))
    details = (
        crowds.alone(people.YAY, Seat(GIRL, 2.05, 0.8, -11), seed, speaker),
        Layer(crowds.ratchet(seed), 1.5, -15, -0.8),
        crowds.alone(people.YAY, Seat(BOY, 1.95, -0.8, -11), seed, speaker),
    )
    layers = [
        Layer(_many(people.HOORAY, CHEERERS, seed, speaker)),
        Layer(crowds.applause(rain, 260, seed), level=-2),
        *_quieter(crowds.together(people.HOORAY, near[number], seed, speaker), -9),
        details[number],
    ]
    return crowds.gathered(layers, CITY_CHEERS, SQUARE_ROOM)


def city_grumbled(seed: int, speaker: Speaker = people.said) -> Audio:
    """The square murmurs, it swells, and then all of them sigh."""
    number = _variant(seed)

    def murmuring(random: np.random.Generator) -> Call:
        return people.mumbled(random.uniform(1.6, 2.1), random)

    swell = synth.envelope(CITY_GRUMBLES, *HEAVES)
    murmur = crowds.many(murmuring, MURMURERS, seed, speaker)
    size = min(len(murmur), len(swell))
    murmur = murmur[:size] * swell[:size, None]
    random = np.random.default_rng(seed)
    near = zip(NEAR[number], ((0, 1.5, 0.8), (0.4, 1.1, -0.8)), strict=True)
    layers = [
        Layer(murmur),
        Layer(_many(people.SIGH, SIGHERS, seed + 1, speaker), 1.45, -3),
        *(
            crowds.alone(
                people.mumbled(seconds, random),
                Seat(_lower(figure), start, side, -5),
                seed + place,
                speaker,
            )
            for place, (figure, (start, seconds, side)) in enumerate(near)
        ),
    ]
    return crowds.gathered(layers, CITY_GRUMBLES, SQUARE_ROOM)


def city_booed(seed: int, speaker: Speaker = people.said) -> Audio:
    """A boo rolls over the square, and one goes on until it notices."""
    number = _variant(seed)
    winks = (
        [
            crowds.alone(people.BOO, Seat(POSTMAN, 0.95, 0.7, -8), seed, speaker),
            crowds.alone(people.OH, Seat(POSTMAN, 2.47, 0.7, -8), seed, speaker),
        ],
        [Layer(people.raspberry(seed), 2.3, -5, -0.7)],
        [crowds.alone(_short(people.BOO), Seat(GIRL, 2.3, -0.7, -8), seed, speaker)],
    )
    near = (Seat(BAKER, 0, -0.7), Seat(GRANDMOTHER, 0.33, 0.7, -2))
    layers = [
        Layer(_many(people.BOO, BOOERS, seed, speaker)),
        *_quieter(crowds.together(people.BOO, near, seed, speaker), -9),
        *winks[number],
    ]
    return crowds.gathered(layers, CITY_BOOS, SQUARE_ROOM)


def _many(call: Call, mass: Mass, seed: int, speaker: Speaker) -> Audio:
    def each(random: np.random.Generator) -> Call:
        return people.own_way(call, random)

    return crowds.many(each, mass, seed, speaker)


def _variant(seed: int) -> int:
    return (seed - 1) % len(CHEERING)


def _lower(figure: Figure) -> Figure:
    return figure._replace(hertz=LOWER * figure.hertz)


def _short(call: Call) -> Call:
    """The same call from somebody who runs out of breath at once."""
    pace = 0.3
    return Call(
        tuple((pace * at, pitch) for at, pitch in call.pitch),
        tuple((pace * at, vowel) for at, vowel in call.mouth),
        tuple((pace * at, level) for at, level in call.level),
        effort=call.effort,
    )


def _quieter(layers: list[Layer], level: float) -> list[Layer]:
    return [layer._replace(level=layer.level + level) for layer in layers]


SOUNDS = (
    Effect("crowd-cheer-small", CROWD, cheered, variants=3),
    Effect("crowd-grumble-small", CROWD, grumbled, variants=3),
    Effect("crowd-boo-small", CROWD, booed, variants=3),
    Effect("crowd-cheer-large", CROWD, city_cheered, variants=3),
    Effect("crowd-grumble-large", CROWD, city_grumbled, variants=3),
    Effect("crowd-boo-large", CROWD, city_booed, variants=3),
)

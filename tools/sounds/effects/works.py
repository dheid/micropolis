"""The works: a small workshop and a large hall, steam, iron and the whistle.

No machine keeps step with another one or quite with itself, so the halls are rhythmic,
but have no beat that the music could stumble over.
"""

from collections.abc import Callable
from typing import NamedTuple

import numpy as np

from sounds import bodies, circles, distance, synth
from sounds.bodies import HAMMER
from sounds.distance import Away
from sounds.families import AMBIENCE, SCENERY, Effect
from sounds.synth import RATE, Audio, Layer

VERSIONS = 14  # of a stroke that take turns by chance
SHIFT = 5  # seconds, the quickest in which a machine gets busier or calmer
BUSY = 0.3  # how much louder it is then
Stroke = Callable[[np.random.Generator], Audio]


class Machine(NamedTuple):
    """Something in a hall that does the same again and again."""

    stroke: Stroke
    pace: float  # seconds from one stroke to the next
    chance: float  # by which it is early or late, as a share of the pace
    level: float  # dB
    side: float  # -1 to 1


class Hall(NamedTuple):
    """The machines of a loop and the air between them."""

    seconds: int
    machines: tuple[Machine, ...]
    air: tuple[float, float, float]  # Hz, octaves and dB
    away: Away


def _knock(hertz: float, seconds: float, leak: float) -> Stroke:
    """Wood on wood, never twice at the same place."""

    def stroke(random: np.random.Generator) -> Audio:
        body = bodies.WOOD._replace(leak=leak)
        pitch = hertz * random.uniform(0.93, 1.07)
        return bodies.struck(body, pitch, seconds, int(random.integers(99)))

    return stroke


def _swish(hertz: float, octaves: float, seconds: float) -> Stroke:
    """Air or a belt that moves once from one side to the other."""

    def stroke(random: np.random.Generator) -> Audio:
        seed, length = int(random.integers(99)), seconds * random.uniform(0.85, 1.1)
        noise = circles.hiss(1.5 * seconds, seed, circles.bell(hertz, octaves))
        size = round(length * RATE)
        return 0.3 * noise[:size] * np.hanning(size) ** 1.3

    return stroke


def _needle(random: np.random.Generator) -> Audio:
    """The needle of a sewing machine goes through the cloth: a tick with a hiss."""
    seed = int(random.integers(99))
    pitch = 980 * random.uniform(0.93, 1.07)
    tick = bodies.struck(bodies.WOOD._replace(leak=80), pitch, 0.06, seed)
    cloth = synth.noise(0.06, seed, 1500, 15_000) * synth.fall(len(tick), 0.008)
    return synth.layered(Layer(tick), Layer(cloth, level=-1))


def _press(random: np.random.Generator) -> Audio:
    """Something heavy comes down on a bed of oak, and the floor feels it."""
    seconds = 0.5
    at = synth.times(seconds)
    weight = 82 * random.uniform(0.95, 1.05) * (1 + 0.5 * np.exp(-at / 0.03))
    thud = synth.tone(np.asarray(weight)) * np.exp(-at / 0.09)
    thud *= np.minimum(1, at / 0.004)
    seed = int(random.integers(99))
    oak = bodies.WOOD._replace(ratios=(1, 1.7, 2.6, 3.9), leak=22)
    bed = bodies.struck(oak, 215 * random.uniform(0.95, 1.05), 0.3, seed, bodies.FELT)
    dust = synth.noise(seconds, seed, 250, 2200) * np.exp(-at / 0.04)
    return synth.layered(Layer(thud), Layer(bed, level=1), Layer(dust, level=-5))


WORKSHOP = Hall(
    22,
    (
        Machine(_needle, 0.157, 0.3, -14, -0.5),  # a sewing machine
        Machine(_knock(255, 0.16, 45), 1.07, 0.3, -1, 0.35),  # a small press
        Machine(_swish(700, 0.9, 0.5), 0.71, 0.35, -1, -0.2),  # a plane
        Machine(_swish(300, 0.5, 0.17), 0.26, 0.3, 0, 0.6),  # a belt that flaps
        Machine(_knock(345, 0.12, 60), 0.63, 0.35, -8, 0.1),  # a mallet
    ),
    (290, 0.9, -7),
    Away(highest=3600, echo=-10, seconds=0.35),
)
FACTORY = Hall(
    22,
    (
        Machine(_press, 2.17, 0.2, 0, -0.3),
        Machine(_swish(190, 0.7, 1.1), 1.3, 0.25, 4, 0.2),  # a piston comes
        Machine(_swish(330, 0.6, 0.9), 1.44, 0.25, 1, -0.3),  # another one goes
        Machine(_swish(240, 0.5, 0.24), 0.31, 0.25, -4, 0),  # rollers
    ),
    (170, 1, -8),
    Away(highest=1700, echo=-5, seconds=1),
)


def _hall(hall: Hall, seed: int) -> Audio:
    random = np.random.default_rng(seed)
    found = np.zeros((hall.seconds * RATE, 2))
    for number, machine in enumerate(hall.machines):
        strokes = [machine.stroke(random) for _ in range(VERSIONS)]
        count = round(hall.seconds / machine.pace)
        chances = machine.chance * random.uniform(-1, 1, count)
        shift = circles.wander(hall.seconds, seed + 20 + number, SHIFT)
        for start in (np.arange(count) + chances) * hall.seconds / count:
            busy = np.exp(BUSY * shift[round(start * RATE) % len(shift)])
            level = 10 ** (machine.level / 20) * busy * random.uniform(0.75, 1)
            stroke = level * strokes[random.integers(VERSIONS)]
            circles.put(found, stroke, start, machine.side)
    hertz, octaves, level = hall.air
    air = circles.wide(hall.seconds, seed + 50, circles.bell(hertz, octaves))
    found += air * np.sqrt((found**2).mean()) * 10 ** (level / 20)
    return circles.turned(distance.around(found, hall.away))


def light(seed: int) -> Audio:
    """A small workshop: a needle, a plane, a mallet and a belt that flaps."""
    return _hall(WORKSHOP, seed)


def heavy(seed: int) -> Audio:
    """A large hall that breathes slowly, with a press in it."""
    return _hall(FACTORY, seed)


YARD = Away(highest=3200, echo=-11, seconds=0.6)
# second, length and dB of the puffs: a long sigh, and a valve that lets go in steps
PUFFS = (((0, 1.7, 0),), ((0, 0.3, -5), (0.42, 0.34, -3), (0.88, 0.95, 0)))
# Hz of the steam as it leaves the valve, and when it is tired
PRESSURE = (1500, 520)


def steam(seed: int) -> Audio:
    """Steam sighs out of a valve across the yard."""
    layers = []
    for number, (start, seconds, level) in enumerate(PUFFS[(seed - 1) % len(PUFFS)]):
        noise = synth.colored(seconds, seed + number, -3)
        found = synth.normalized(synth.shaded(noise, _tired(seconds)))
        rise = 0.12 * seconds
        found *= synth.envelope(
            seconds, (0, 0), (rise, 1), (0.4 * seconds, 0.55), (seconds, 0)
        )
        layers.append(Layer(found, start, level))
    return distance.far(synth.layered(*layers), YARD)


def _tired(seconds: float) -> synth.Shade:
    def gain(frequencies: Audio, at: Audio) -> Audio:
        middle = np.interp(at, (0, seconds), PRESSURE)
        away = np.log2(np.maximum(frequencies, 1) / middle) / 1.1
        return np.asarray(1 / (1 + np.abs(away) ** 3))

    return gain


IRON_HALL = Away(highest=5200, echo=-12, seconds=0.7)
BEAM = bodies.STEEL._replace(loss=0.011, leak=8, split=0.004)
SHEET = bodies.TIN._replace(loss=0.012, leak=12)
GROUND = bodies.WOOD._replace(leak=20)


class Clank(NamedTuple):
    """A piece of iron and the strokes with which it comes to rest."""

    body: bodies.Body
    hertz: float
    strokes: tuple[tuple[float, float], ...]  # seconds and dB


CLANKS = (
    Clank(BEAM, 293.66, ((0, 0), (0.17, -7))),  # a beam is laid down
    Clank(SHEET, 392, ((0, 0), (0.15, -4), (0.25, -7), (0.32, -11), (0.37, -15))),
    Clank(BEAM, 493.88, ((0, -5), (0.24, 0))),  # a hook grips
)


def clank(seed: int) -> Audio:
    """A beam, a sheet that rattles until it lies, and the hook of a crane."""
    piece = CLANKS[(seed - 1) % len(CLANKS)]
    layers = []
    for number, (start, level) in enumerate(piece.strokes):
        iron = bodies.struck(piece.body, piece.hertz, 0.6, seed + number, HAMMER)
        ground = bodies.struck(GROUND, piece.hertz / 2, 0.2, seed, bodies.FELT)
        rust = synth.noise(0.05, seed + number, 3000, 16_000)
        rust *= synth.fall(len(rust), 0.01)
        layers += [
            Layer(iron, start, level),
            Layer(ground, start, level - 4),
            Layer(rust, start, level - 14),
        ]
    return distance.far(synth.layered(*layers), IRON_HALL)


PIPES = ((392.0, 1.0), (493.88, 0.85), (587.33, 0.6))  # Hz and level: G4 B4 D5
SHIFT_ENDS = ((0, 0), (0.12, 0.5), (0.35, 1), (1.75, 0.95), (2.25, 0))  # its steam
FLAT = 0.09  # by which the pipes are too low without pressure
ACROSS_TOWN = Away(highest=1900, echo=-7, seconds=1.2)


def whistle(seed: int) -> Audio:
    """Three pipes on the roof of the works, across the town: the shift is over."""
    seconds = SHIFT_ENDS[-1][0]
    force = synth.envelope(seconds, *SHIFT_ENDS)
    bend = 1 - FLAT * (1 - force) ** 2
    blown = np.zeros(len(force))
    for hertz, level in PIPES:
        pitch = hertz * bend
        for overtone, gain in enumerate((1, 0.3, 0.14), 1):
            blown += level * gain * synth.tone(np.asarray(overtone * pitch))
    air = 0.25 * synth.noise(seconds, seed, 500, 5000)
    whole = (synth.normalized(blown) + air) * force
    return distance.far(np.asarray(whole), ACROSS_TOWN)


SOUNDS = (
    Effect("machines-light", AMBIENCE, light),
    Effect("machines-heavy", AMBIENCE, heavy, muffled=True),
    Effect("steam", SCENERY, steam, variants=2),
    Effect("metal-clank", SCENERY, clank, variants=3),
    Effect("factory-whistle", SCENERY, whistle, muffled=True),
)

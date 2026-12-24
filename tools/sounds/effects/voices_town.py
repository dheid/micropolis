"""What answers in town: homes, shops, factories, and the houses where people meet."""

import numpy as np

from sounds import bodies, debris, synth, toys
from sounds.families import VOICES, Effect
from sounds.synth import RATE, Audio, Layer
from sounds.toys import Point, Shape, Sound

# two bars of a door chime over their wooden box: B5 and G5
CHIME = ((0, 987.77, 0), (0.36, 783.99, -1))
CHIME_BAR = bodies.Body(bodies.BAR, loss=0.0009, leak=3.2, split=0.0015)
PLUNGER = bodies.Beater(0.0002, 0.25)
BOX = bodies.WOOD._replace(loss=0.08, leak=25)
BARK = 0.15  # seconds
# seconds, bend and dB of its barks
BARKS = ((0, 1, 0), (0.24, 1.08, -1))


def home(seed: int) -> Audio:
    """Somebody is at home: the door chime, and the next time the dog behind it."""
    return toys.variant((_door_chime, _dog), seed)(seed)


def _door_chime(seed: int) -> Audio:
    layers = [
        *toys.strokes(CHIME_BAR, CHIME, 1.0, seed, PLUNGER),
        *toys.strokes(BOX, [(at, 294, lv - 10) for at, _, lv in CHIME], 0.1, seed),
    ]
    return toys.ended(layers, 1.3, 0.5, 0.25)


def _dog(seed: int) -> Audio:
    layers = [
        Layer(bark(bend, seed + number), start, level)
        for number, (start, bend, level) in enumerate(BARKS)
    ]
    return toys.ended(layers, 0.55, 0.1, 0.45)


def bark(bend: float, seed: int) -> Audio:
    """A small dog: its voice leaps up and falls, its mouth snaps open and shut."""
    course = ((0, 320), (0.035, 640), (0.08, 540), (BARK, 250))
    return toys.voiced(
        Sound(
            pitch=tuple((at, bend * hertz) for at, hertz in course),
            course=((0, 0), (0.006, 0.8), (0.03, 1), (0.08, 0.6), (BARK, 0)),
            mouth=(
                Shape(0, (420, 900, 2400)),
                Shape(0.05, (900, 1450, 2700)),
                Shape(BARK, (400, 850, 2300)),
            ),
            breath=0.35,
            rough=0.3,
            rattle=95,
            drive=3,
            width=220,
        ),
        seed,
    )


# seconds and dB with which the clapper of a bell on a spring still touches it
JINGLES = (
    ((0, 0), (0.07, -3), (0.17, -2), (0.23, -7), (0.35, -6), (0.42, -11), (0.56, -12)),
    ((0, -2), (0.12, 0), (0.19, -5), (0.31, -4), (0.44, -8), (0.6, -11)),
)
SHOP_NOTES = (2637.02, 2349.32)  # Hz, E7 and D7
SHOP_BELL = bodies.Body((1, 1.51, 2.32, 3.4, 4.6), loss=0.0014, leak=5, split=0.007)
LATCH = bodies.TIN._replace(loss=0.04, leak=50)


def shop(seed: int) -> Audio:
    """The door of a shop pushes a tiny bell on a spring, which tinkles unevenly."""
    hertz = toys.variant(SHOP_NOTES, seed)
    hits = [
        (0.012 + start, hertz * (1 + 0.004 * (number % 2)), level)
        for number, (start, level) in enumerate(toys.variant(JINGLES, seed))
    ]
    layers = [
        *toys.strokes(SHOP_BELL, hits, 0.6, seed, bodies.HAMMER),
        *toys.strokes(LATCH, ((0, 494, -9),), 0.08, seed),
        *toys.strokes(BOX, ((0, 247, -8),), 0.08, seed),
    ]
    return toys.ended(layers, 1.05, 0.35)


# the course of the steam in the whistle of the works
SHIFTS: tuple[tuple[Point, ...], ...] = (
    ((0, 0.25), (0.05, 0.9), (0.12, 1), (0.6, 0.95), (0.85, 0)),
    (
        *((0, 0.25), (0.05, 1), (0.14, 0.9), (0.2, 0.05)),
        *((0.27, 0.05), (0.33, 1), (0.75, 0.95), (0.95, 0)),
    ),
)
PIPES = ((587.33, 1), (783.99, 0.9), (987.77, 0.55))  # Hz and level: D5 G5 B5


def works_whistle(course: tuple[Point, ...], seed: int) -> Audio:
    """Three pipes on one steam valve, flat while the pressure is low."""
    force = toys.curve(course)
    seconds = course[-1][0]
    bend = 1 - 0.16 * (1 - force) ** 2
    blown = np.zeros(len(force))
    for hertz, level in PIPES:
        pitch = hertz * bend
        blown += level * (synth.tone(pitch) + 0.3 * synth.tone(2 * pitch))
        blown += 0.16 * level * synth.tone(3 * pitch)
    hiss = toys.air(((0, 3000), (seconds, 2400)), 1.2, seed, 0)
    return np.asarray((synth.normalized(blown) + 0.3 * hiss) * force)


def factory(seed: int) -> Audio:
    """The whistle of the works says that the shift begins."""
    whistle = works_whistle(toys.variant(SHIFTS, seed), seed)
    return toys.ended([Layer(whistle)], len(whistle) / RATE + 0.15, 0.1, 0.4)


TIN_HORN = (Shape(0, (560, 1150, 2300)), Shape(0.08, (720, 1400, 2700)))
# seconds and lengths of the blasts of the horn of a fan
CHEERS = (((0, 0.6),), ((0, 0.12), (0.17, 0.12), (0.34, 0.42)))
FANS = 9
MURMUR = (130, 330)  # Hz of their voices


def stadium(seed: int) -> Audio:
    """A fan blows a long tin horn, and the stand behind him goes "aah"."""
    layers = []
    end = 0.0
    for number, (start, length) in enumerate(toys.variant(CHEERS, seed)):
        horn = Sound(
            pitch=((0, 215), (0.04, 246.94), (0.8 * length, 246.94), (length, 225)),
            course=((0, 0), (0.008, 0.8), (0.05, 1), (length - 0.04, 0.9), (length, 0)),
            mouth=TIN_HORN,
            breath=0.04,
            rough=0.3,
            rattle=31,
            drive=3.5,
            width=300,
        )
        layers.append(Layer(toys.voiced(horn, seed + number), start))
        end = start + length
    layers.append(Layer(_stand(end + 0.5, seed), level=-1))
    return toys.ended(layers, end + 0.5, 0.35, 0.5)


def _stand(seconds: float, seed: int) -> Audio:
    """Many small voices far away, none of which says a word."""
    random = np.random.default_rng(seed)
    at = synth.times(seconds)
    found = 0.5 * synth.noise(seconds, seed, 400, 9000)
    for number in range(FANS):
        sways = 1 + 0.04 * np.sin(2 * np.pi * random.uniform(3, 6) * at + number)
        turns = np.cumsum(random.uniform(*MURMUR) * sways) / RATE
        found += 2 * (turns % 1) - 1
    cheering = toys.spoken(
        found, (Shape(0, (500, 950, 2500)), Shape(0.4, (800, 1250, 2600)))
    )
    return cheering * synth.envelope(seconds, (0, 0.1), (0.35, 1), (seconds, 0))


# how often per second the hinge sticks and slips, as the door is moved
HINGES: tuple[tuple[Point, ...], ...] = (
    ((0, 55), (0.3, 130), (0.5, 95), (0.85, 290)),
    ((0, 240), (0.3, 120), (0.5, 70), (0.65, 150), (0.85, 110)),
)
PANEL = bodies.WOOD._replace(ratios=(1, 1.62, 2.4, 3.3, 5.1), loss=0.035, leak=22)


def museum(seed: int) -> Audio:
    """A heavy old door creaks open, and its latch knocks."""
    hinge = toys.variant(HINGES, seed)
    turns = np.cumsum(toys.glide(hinge)) / RATE
    slips = np.zeros(len(turns))
    at = np.flatnonzero(np.diff(np.floor(turns), prepend=-1))
    slips[at] = np.random.default_rng(seed).uniform(0.6, 1, len(at))
    creak = np.zeros(len(slips))
    for number, hertz in enumerate((587, 1319)):
        panel = bodies.struck(PANEL, hertz, 0.09, seed + number, bodies.HAMMER)
        creak += np.convolve(slips, panel)[: len(slips)] / (1 + number)
    seconds = hinge[-1][0]
    opening = synth.envelope(seconds, (0, 0.7), (0.4, 0.8), (0.8, 1), (seconds, 0))
    layers = [
        Layer(synth.normalized(creak) * opening),
        *toys.strokes(BOX, ((seconds + 0.06, 165, -2),), 0.2, seed, bodies.FELT),
        *toys.strokes(LATCH, ((seconds + 0.08, 392, -12),), 0.1, seed),
    ]
    return toys.ended(layers, seconds + 0.4, 0.15, 0.6)


SKIN = bodies.Body((1, 1.59, 2.14, 2.3, 2.65, 2.92), loss=0.05, leak=14)
CYMBAL = bodies.TIN._replace(loss=0.0012, leak=5)
ROLL = 0.55  # seconds
# seconds, Hz and dB of the last strokes, on the skin and on the cymbal
ENDS = (
    (((0.6, 196, 0),), 0.6),
    (((0, 247, -3), (0.17, 165, -1), (0.42, 196, -2)), 0.42),
)


def stage(seed: int) -> Audio:
    """A drummer on the stage: a roll that ends in a cymbal, or two drums and it."""
    drums, crash = toys.variant(ENDS, seed)
    layers = toys.strokes(SKIN, drums, 0.3, seed)
    if len(drums) == 1:
        layers.append(Layer(_roll(seed), level=-2))
    lid = bodies.struck(CYMBAL, 494, 0.8, seed, bodies.HAMMER)
    splash = synth.noise(0.8, seed, 3000, 14_000) * synth.fall(len(lid), 0.14)
    layers += [Layer(lid, crash, -8), Layer(splash, crash, -10)]
    return toys.ended(layers, crash + 0.75, 0.4, 0.4)


def _roll(seed: int) -> Audio:
    """Two sticks on a small drum with wires below it, closer and louder."""
    random = np.random.default_rng(seed)
    hits = []
    start = 0.0
    while start < ROLL:
        level = -13 + 13 * start / ROLL + random.uniform(-1.5, 0)
        hits.append((start, 294, float(level)))
        start += 0.052 - 0.02 * start / ROLL
    wires = debris.Heap(low=1500, high=7000, ring=1.2, contact=1.2, bouncing=0)
    rattle = debris.tumbling(wires, np.full(round(ROLL * RATE), 700.0), seed)
    rattle *= synth.envelope(ROLL, (0, 0.15), (ROLL, 1))
    return synth.layered(*toys.strokes(SKIN, hits, 0.09, seed), Layer(rattle, level=-9))


DESK_BELL = bodies.Body((1, 2.13, 2.9, 4.3), loss=0.0006, leak=2.6, split=0.0012)
HANDLE = bodies.WOOD._replace(loss=0.06, leak=30)
DESK = bodies.WOOD._replace(ratios=(1, 1.8, 2.9, 4.6), loss=0.07, leak=18)


def city_hall(seed: int) -> Audio:
    """Somebody is at work: a rubber stamp, and the next time the bell on the desk."""
    if toys.variant((True, False), seed):
        return toys.ended(stamped(0.3, seed), 0.75, 0.12, 0.3)
    layers = [
        *toys.strokes(DESK_BELL, ((0.01, 1975.53, 0),), 1.3, seed, bodies.HAMMER),
        *toys.strokes(LATCH, ((0, 880, -8),), 0.05, seed),
        *toys.strokes(DESK, ((0, 330, -9),), 0.08, seed),
    ]
    return toys.ended(layers, 1.25, 0.6)


def stamped(when: float, seed: int) -> list[Layer]:
    """The stamp pats its pad and comes down on the paper, so that the desk shakes."""
    paper = synth.noise(0.05, seed, 700, 9000)
    pad = synth.noise(0.04, seed + 1, 400, 3500)
    return [
        *toys.strokes(DESK, ((0, 392, -10), (when, 262, 0)), 0.25, seed, bodies.FELT),
        *toys.strokes(HANDLE, ((0, 740, -15), (when, 587, -2)), 0.08, seed),
        Layer(pad * synth.fall(len(pad), 0.008), level=-12),
        Layer(paper * synth.fall(len(paper), 0.009), when, -3),
        *toys.strokes(LATCH, ((when + 0.03, 1175, -20),), 0.08, seed),
    ]


SOUNDS = (
    Effect("voice-home", VOICES, home, variants=2),
    Effect("voice-shop", VOICES, shop, variants=2),
    Effect("voice-factory", VOICES, factory, variants=2),
    Effect("voice-stadium", VOICES, stadium, variants=2),
    Effect("voice-museum", VOICES, museum, variants=2),
    Effect("voice-stage", VOICES, stage, variants=2),
    Effect("voice-city-hall", VOICES, city_hall, variants=2),
)

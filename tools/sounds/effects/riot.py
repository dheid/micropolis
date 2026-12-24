"""A riot: pots and pans in one rhythm, a crowd that comes, and one who is late."""

import numpy as np

from sounds import bodies, debris, drama, synth, voices
from sounds.drama import Hit
from sounds.families import DISASTER, Effect
from sounds.synth import RATE, Audio, Layer

SECONDS = 3.9
FENCE = 1.4  # seconds, when the fence gives way: the climax
HOLE = 2.35  # seconds, when all of them are startled
WINK = 2.85  # seconds, when one goes on alone, and notices it
BEATS = (
    0,
    0.2,
    0.4,
    0.5,
    0.6,
    0.8,
    1.0,
    1.2,
    1.3,
)  # seconds: long, long, three short
POTS = (740, 1397, 1245, 1760)  # Hz
BAR = 0.4  # seconds between two shouts
POT = bodies.TIN._replace(loss=0.012, leak=22)
VOICES = 11  # for each ear
DEEPEST, HIGHEST = 105, 235  # Hz of them, so that nobody screams
BOARDS = (Hit(0, 185, 0, -0.5), Hit(0.08, 247, -2, 0.5), Hit(0.2, 165, -1, 0.1))
SPLINTERS = debris.WRECKAGE._replace(low=190, high=5200)


def rioting(seed: int) -> Audio:
    """Pots are beaten, a crowd comes nearer, a fence falls, and one pot is late."""
    force = synth.envelope(
        SECONDS,
        (0, 0.12),
        (0.5, 0.15),
        (1.1, 0.45),
        (FENCE, 0.8),
        (FENCE + 0.12, 1),
        (HOLE - 0.2, 0.7),
        (HOLE, 0.03),
        (HOLE + 0.15, 0.03),
        (HOLE + 0.5, 0.16),
        (SECONDS, 0.05),
    )

    def shouting(ear: int) -> Audio:
        return _crowd(force, ear)

    pots = [
        Hit(beat, hertz, 9 * beat - 21 - 2 * number, 0.5 * number - 0.6)
        for beat in BEATS
        for number, hertz in enumerate(POTS)
    ]
    late = [Hit(WINK + start, 740, -19, 0.5) for start in (0, 0.2, 0.62)]
    layers = [
        Layer(drama.wide(shouting, seed), level=3),
        *drama.hits(POT, pots, 0.18, seed),
        Layer(_fence(seed), start=FENCE, level=3),
        *drama.hits(POT, late, 0.25, seed + 5),
    ]
    return drama.finished(layers, SECONDS)


def _crowd(force: Audio, seed: int) -> Audio:
    """Many small voices that murmur, then shout, in the beat of the pots."""
    random = np.random.default_rng(seed)
    at = synth.times(SECONDS)
    found = np.zeros(len(at))
    for number in range(VOICES):
        wobble = 1 + 0.05 * drama.wavering(SECONDS, 6, seed + 10 + number)
        turns = np.cumsum(random.uniform(DEEPEST, HIGHEST) * wobble) / RATE
        beat = at / BAR + random.uniform(-0.12, 0.12)
        shout = 0.35 + np.maximum(0, np.cos(2 * np.pi * beat))
        found += (2 * (turns % 1) - 1) * shout
    found += 1.5 * synth.noise(SECONDS, seed, 300, 6000)

    def mouths(frequencies: Audio, seconds: Audio) -> Audio:
        wide_open = np.interp(seconds, at, force)
        shaped = np.zeros(np.broadcast_shapes(frequencies.shape, seconds.shape))
        for closed, opened in zip(voices.VOWELS["u"], voices.VOWELS["a"], strict=True):
            middle = closed + (opened - closed) * wide_open
            shaped += (400 / middle) / (1 + ((frequencies - middle) / 140) ** 2)
        return shaped

    return synth.normalized(synth.shaded(found, mouths)) * force


def _fence(seed: int) -> Audio:
    """The fence of the town hall gives way."""
    seconds = HOLE - FENCE
    course = synth.envelope(seconds, (0, 0.8), (0.08, 1), (0.6, 0.6), (seconds, 0))

    def splinters(ear: int) -> Audio:
        return debris.grinding(SPLINTERS, course, ear)

    layers = [
        Layer(drama.boom(90, seconds, 0.18), level=-6),
        Layer(drama.wide(splinters, seed + 20), level=-1),
        *drama.hits(bodies.WOOD, BOARDS, 0.4, seed + 30),
    ]
    return synth.normalized(synth.layered(*layers)[: len(course)])


SOUNDS = (Effect("disaster-riot", DISASTER, rioting),)

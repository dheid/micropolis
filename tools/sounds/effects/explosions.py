"""Explosions: a full, round boom, after which the rubble comes down.

An explosion is the climax itself, so it begins with it. A bulldozed house bursts with
the small one, so that is short; what comes last is small and far away.
"""

from typing import NamedTuple

import numpy as np

from sounds import bodies, debris, finish, synth
from sounds.families import DISASTER, Effect
from sounds.synth import RATE, Audio, Layer

CRACK = 0.05  # seconds
RISE = 0.004  # seconds, because MP3 would smear a harder start into a click
FADE = 0.3  # seconds
LOWEST = 110  # Hz, of the fire; below it only the boom is heard
DUST = debris.Grit(low=240, high=4500, touches=9000, many=0.7, quiet=0.7, uneven=0.5)

BRICKS = debris.RUBBLE._replace(low=360, high=4200, bouncing=0.6)


class Blast(NamedTuple):
    """One explosion."""

    seconds: float
    hertz: float  # of the boom, where it ends
    boom: float  # seconds until it has fallen to a third
    fire: float  # Hz, up to which the ball of fire is heard at first
    stones: float  # that fall per second when most of them do
    landing: float  # seconds, when most of them do


class Last(NamedTuple):
    """What comes down last: it hops, faster and faster, until it lies."""

    body: bodies.Body
    hertz: float
    start: float  # seconds
    pause: float  # seconds until its second touch
    shorter: float  # share of a pause that the next one lasts
    side: float


SMALL = (
    Blast(1.5, 104, 0.17, 3600, 120, 0.45),
    Blast(1.4, 123, 0.14, 3600, 170, 0.38),
)
LARGE = (
    Blast(3.4, 78, 0.34, 3000, 170, 0.8),
    Blast(3.2, 92, 0.28, 3800, 130, 0.65),
)
# a wooden brick, a tin pail, the lid of a pot that spins until it lies, a wheel cap
SMALL_LAST = (
    Last(bodies.WOOD, 587, 0.86, 0.15, 0.6, 0.5),
    Last(bodies.TIN, 494, 0.8, 0.17, 0.62, -0.5),
)
LARGE_LAST = (
    Last(bodies.TIN, 784, 1.7, 0.17, 0.87, 0.6),
    Last(bodies.TIN, 587, 1.55, 0.24, 0.78, -0.6),
)
TOUCHES = 14  # that are heard of it at most
SHORTEST = 0.02  # seconds between two of them


def small(seed: int) -> Audio:
    """A house bursts: short and round, and a last brick hops away."""
    number = (seed - 1) % len(SMALL)
    return _blast(SMALL[number], SMALL_LAST[number], seed)


def large(seed: int) -> Audio:
    """A factory bursts: the boom rolls away, and the lid of a pot spins to rest."""
    number = (seed - 1) % len(LARGE)
    return _blast(LARGE[number], LARGE_LAST[number], seed + 50)


def _blast(blast: Blast, last: Last, seed: int) -> Audio:
    size = round(blast.seconds * RATE)
    ears = [_ear(blast, seed + 10 * ear) for ear in (1, 2)]
    mix = synth.layered(
        Layer(_boom(blast), level=-4),
        Layer(_crack(seed), level=-3),
        Layer(np.stack(ears, axis=1), level=2),
        Layer(_hopping(last, seed), last.start, -17, last.side),
    )[:size]
    points = (0, 0), (RISE, 1), (blast.seconds - FADE, 1), (blast.seconds, 0)
    mix *= synth.envelope(blast.seconds, *points)[:, None]
    return finish.in_room(synth.saturate(synth.normalized(mix), 2), 0.4)


def _boom(blast: Blast) -> Audio:
    """The deep body: it drops at once, and its overtones reach small speakers."""
    size = round(blast.seconds * RATE)
    pitch = blast.hertz * (1 + 2.2 * synth.fall(size, 0.05))
    pressed = synth.saturate(synth.tone(pitch) + 0.8 * synth.tone(2.98 * pitch), 3)
    return pressed * synth.fall(size, blast.boom)


def _crack(seed: int) -> Audio:
    """The first touch: something breaks."""
    snap = synth.noise(CRACK, seed, 500, 13_000) * synth.fall(
        round(CRACK * RATE), 0.007
    )
    board = bodies.struck(bodies.WOOD, 294, 0.2, seed, bodies.HAMMER)
    return synth.layered(Layer(snap), Layer(board, level=-2))


def _ear(blast: Blast, seed: int) -> Audio:
    """The ball of fire, the stones and the dust, as one of the ears hears them."""
    size = round(blast.seconds * RATE)

    def cooling(frequencies: Audio, seconds: Audio) -> Audio:
        hot = np.exp(-np.maximum(seconds, 0) / (0.7 * blast.boom))
        open_to = 190 + blast.fire * hot
        return np.asarray(
            1
            / (1 + (frequencies / open_to) ** 1.7)
            / (1 + (LOWEST / np.maximum(frequencies, 1)) ** 4)
        )

    air = synth.colored(blast.seconds, seed, -3)
    fire = synth.normalized(synth.shaded(air, cooling))
    fire *= synth.fall(size, 1.5 * blast.boom)
    falling = synth.envelope(
        blast.seconds,
        (0, 0),
        (0.08, 0.15),
        (blast.landing, 1),
        (2 * blast.landing, 0.35),
        (0.9 * blast.seconds, 0),
    )
    stones = debris.tumbling(BRICKS, blast.stones * falling, seed + 1)
    dust = debris.grinding(DUST, falling**1.5 + 1e-6, seed + 2)
    return np.asarray(1.3 * fire + 0.9 * stones * np.sqrt(falling) + 0.45 * dust)


def _hopping(last: Last, seed: int) -> Audio:
    layers = []
    start, pause = 0.0, last.pause
    for number in range(TOUCHES):
        touch = bodies.struck(last.body, last.hertz, 0.18, seed + number % 3)
        layers.append(Layer(touch, start, -1.2 * number))
        start += pause
        pause = max(SHORTEST, last.shorter * pause)
    return synth.layered(*layers)


SOUNDS = (
    Effect("explosion-high", DISASTER, small, 2, replaces="explosion-high.wav"),
    Effect("explosion-low", DISASTER, large, 2, replaces="explosion-low.wav"),
)

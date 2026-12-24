"""What the disasters share: things that break one after the other, and a wide end."""

from collections.abc import Callable, Sequence
from typing import NamedTuple

import numpy as np

from sounds import bodies, finish, synth
from sounds.synth import RATE, Audio, Layer

RISE = 0.004  # seconds, because MP3 would smear a harder start into a click
FADE = 0.35  # seconds
ROOM = 0.45
OVERTONE = 2.98  # of the boom, so that small speakers play it too


class Hit(NamedTuple):
    """Something that is struck, falls or flies past."""

    start: float  # seconds
    hertz: float
    level: float = 0  # dB
    side: float = 0  # -1 to 1


def hits(
    body: bodies.Body,
    thrown: Sequence[Hit],
    seconds: float,
    seed: int,
    beater: bodies.Beater = bodies.STICK,
) -> list[Layer]:
    """A layer for each of them, every one struck at another place."""
    return [
        Layer(
            bodies.struck(body, hit.hertz, seconds, seed + number, beater),
            hit.start,
            hit.level,
            hit.side,
        )
        for number, hit in enumerate(thrown)
    ]


def wide(make: Callable[[int], Audio], seed: int) -> Audio:
    """The same thing with grains of their own for the two ears."""
    return np.stack([make(seed), make(seed + 1)], axis=1)


def wavering(seconds: float, per_second: float, seed: int) -> Audio:
    """A random curve around 0 that changes its way so often per second."""
    points = np.random.default_rng(seed).standard_normal(
        round(seconds * per_second) + 2
    )
    at = synth.times(seconds) * per_second
    return np.asarray(np.interp(at, np.arange(len(points)), points))


def boom(hertz: float, seconds: float, length: float) -> Audio:
    """A deep blow that drops at once; length is that until it has fallen to a third."""
    size = round(seconds * RATE)
    pitch = hertz * (1 + 1.6 * synth.fall(size, 0.05))
    both = synth.tone(pitch) + 0.8 * synth.tone(OVERTONE * pitch)
    return np.asarray(synth.saturate(both, 3) * synth.fall(size, length))


def finished(layers: Sequence[Layer], seconds: float, drive: float = 1.5) -> Audio:
    """The mix, pressed together, in much of the common room and gone at its end."""
    mix = synth.layered(*layers)
    size = round(seconds * RATE)
    ringing = finish.in_room(synth.saturate(synth.normalized(mix), drive), ROOM)
    points = (0, 0), (RISE, 1), (seconds - FADE, 1), (seconds, 0)
    found = np.zeros((size, 2))
    found[: len(ringing)] = ringing[:size]
    return found * synth.envelope(seconds, *points)[:, None]

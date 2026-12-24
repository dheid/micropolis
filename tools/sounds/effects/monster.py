"""The monster: as large as a house, and a little tired."""

import numpy as np

from sounds import bodies, finish, synth
from sounds.families import DISASTER, Effect
from sounds.synth import RATE, Audio, Layer

ROAR = 2.0  # seconds
SMACK = 2.08  # seconds, when it closes its mouth
LIPS = 0.11  # seconds of one smack
# (seconds, Hz): it leaps up to the roar and sinks for long, as in a yawn
PITCH = (
    (0, 88),
    (0.18, 118),
    (0.5, 196),
    (0.8, 190),
    (1.3, 128),
    (1.75, 86),
    (ROAR, 72),
)
# (seconds, 0 shut to 1 as wide as it goes)
MOUTH = ((0, 0.1), (0.2, 0.35), (0.5, 1), (0.95, 0.9), (1.5, 0.4), (ROAR, 0.05))
LEVEL = ((0, 0.05), (0.2, 0.18), (0.5, 1), (0.9, 0.85), (1.4, 0.3), (ROAR, 0))
# a throat of twice our length: (Hz shut, Hz open, width in Hz, level)
THROAT = (
    (190, 470, 100, 1),
    (420, 860, 140, 0.9),
    (1150, 1600, 260, 0.6),
    (2300, 2900, 500, 0.4),
)
ROUGH = (31, 17)  # Hz with which the voice rattles, at its loudest and at the end
RATTLE = 0.6  # share of the voice that it takes
BREATH = 0.5  # level of the air beside the voice
APART = 0.012  # share by which the voice differs between the ears


def roar(seed: int) -> Audio:
    """It stamps, roars with its mouth wide open, yawns in the end and smacks its lips.

    The yawn is in the pitch, which sinks for longer than a roar would.
    """
    ears = [_voice(1 + APART * side, seed + side) for side in (-1, 1)]
    middle = _voice(1, seed + 5)
    mix = synth.layered(
        Layer(_stamp(seed), level=-13),
        Layer(middle),
        Layer(ears[0], level=-4, side=-0.8),
        Layer(ears[1], level=-4, side=0.8),
        Layer(_smack(seed), SMACK, -17),
        Layer(_smack(seed + 1), SMACK + 1.4 * LIPS, -21),
    )
    return finish.in_room(synth.saturate(synth.normalized(mix), 1.4), 0.4)


def _voice(bend: float, seed: int) -> Audio:
    """The throat: folds that rattle, and air, through a mouth that opens and shuts."""
    at = synth.times(ROAR)
    shiver = np.random.default_rng(seed).standard_normal(round(ROAR * 30) + 2)
    unsteady = 1 + 0.018 * np.interp(at * 30, np.arange(len(shiver)), shiver)
    pitch = bend * _curve(PITCH) * unsteady
    open_wide = _curve(MOUTH)
    rattling = np.cumsum(ROUGH[1] + (ROUGH[0] - ROUGH[1]) * open_wide) / RATE
    rough = 1 - RATTLE * open_wide * (0.5 + 0.5 * np.cos(2 * np.pi * rattling))
    folds = synth.tone(pitch, "saw") + 0.5 * synth.tone(pitch / 2, "saw")
    air = synth.noise(ROAR, seed, 200, 14_000)
    source = synth.saturate(synth.normalized(folds * rough), 2) + BREATH * air
    return synth.normalized(synth.shaded(source, _throat)) * _curve(LEVEL)


def _throat(frequencies: Audio, seconds: Audio) -> Audio:
    at, wide_open = np.array(MOUTH).T
    opening = np.interp(seconds, at, wide_open)
    found = 0.004 + 0.06 * opening / (1 + (frequencies / 6000) ** 2)
    for shut, wide, width, level in THROAT:
        middle = shut + (wide - shut) * opening
        found = found + level / (1 + ((frequencies - middle) / width) ** 2)
    return np.asarray(found)


def _curve(points: tuple[tuple[float, float], ...]) -> Audio:
    return synth.envelope(ROAR, *points)


def _stamp(seed: int) -> Audio:
    """Its foot comes down, and something of tin in the street jumps."""
    size = len(synth.times(0.35))
    ground = synth.tone(62 * (1 + 1.5 * synth.fall(size, 0.03))) * synth.fall(
        size, 0.08
    )
    board = bodies.struck(bodies.WOOD, 165, 0.3, seed, bodies.STICK)
    tin = bodies.struck(bodies.TIN, 392, 0.3, seed)
    return synth.layered(Layer(ground), Layer(board, level=-3), Layer(tin, level=-13))


def _smack(seed: int) -> Audio:
    """Wet lips part: a short vowel that jumps open."""
    size = len(synth.times(LIPS))
    pitch = 95 * (1 + 0.25 * synth.fall(size, 0.03))
    voice = synth.tone(pitch, "saw") + 0.4 * synth.noise(LIPS, seed, 300, 9000)

    def opening(frequencies: Audio, seconds: Audio) -> Audio:
        middle = 260 + 900 * np.clip(seconds / LIPS, 0, 1)
        return np.asarray(1 / (1 + ((frequencies - middle) / 170) ** 2))

    course = synth.envelope(LIPS, (0, 0), (0.008, 1), (0.05, 0.5), (LIPS, 0))
    return synth.normalized(synth.shaded(voice, opening)) * course


SOUNDS = (Effect("zombie-roar-5", DISASTER, roar, replaces="zombie-roar-5.wav"),)

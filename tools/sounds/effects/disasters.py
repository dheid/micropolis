"""Disasters: larger than life, as in an old adventure film, and with a wink."""

import numpy as np

from sounds import bodies, debris, finish, synth
from sounds.families import DISASTER, Effect
from sounds.synth import RATE, Audio, Layer

STORM = 3.75  # seconds
# (Hz, share) of the storm's voices: their distance is that of no chord
HOWLS = ((1, 1), (1.47, 0.6), (2.33, 0.3))
NARROW = 0.075  # octaves, of a howl
COLLAPSE = 1.4  # seconds, when the hall gives way: the climax
HOLE = 2.3  # seconds, when the storm has sucked the air away
MOO = 1.15  # seconds
MOO_AT = 2.6  # seconds, when the worst is over
LANDING = 3.3  # seconds
NEAREST = 0.4  # level of what is behind the storm, beside what is before it
WIDE = 0.95  # how far to the side the storm carries things
# the boards and beams of the hall as it is pressed together, coarser than rubble
HALL = debris.Grit(low=170, high=5000, touches=16_000, many=0.6, quiet=0.7, uneven=0.4)
BEAMS = (163, 214, 187, 268)  # Hz
# what flies: seconds, Hz and level; a few before the collapse, then all at once
PLANKS = (
    (0, 520, -13),  # a shutter, the first hint
    (0.75, 310, -16),
    (1.12, 240, -9),
    (1.62, 420, -2),
    (1.74, 280, 0),
    (1.9, 350, -1),
    (2.03, 230, -3),
    (2.16, 390, -6),
    (2.75, 260, -14),
)
PAILS = ((1.0, 610, -14), (1.68, 540, -5), (1.97, 690, -6), (2.85, 610, -16))


def tornado(seed: int) -> Audio:
    """The wind rises, a hall gives way, its boards rattle past, and the air is gone.

    Only then, in the tail, comes the wink: the cow of the picture of the tornado, a
    tin toy that moos when it is turned over, far away. Its bell lands safely.
    """
    turns = np.cumsum(
        synth.envelope(STORM, (0, 0.6), (COLLAPSE, 2), (HOLE, 1.6), (STORM, 0.5))
    )
    turns *= 2 * np.pi / RATE
    force = synth.envelope(
        STORM,
        (0, 0.12),
        (0.6, 0.18),
        (1.1, 0.45),
        (COLLAPSE, 0.85),
        (COLLAPSE + 0.2, 1),
        (HOLE - 0.2, 0.8),
        (HOLE, 0.05),
        (HOLE + 0.12, 0.05),
        (HOLE + 0.4, 0.5),
        (3.2, 0.35),
        (STORM, 0),
    )
    flying = np.zeros((len(turns), 2))
    for body, thrown, seconds in ((bodies.WOOD, PLANKS, 0.3), (bodies.TIN, PAILS, 0.4)):
        for number, (start, hertz, level) in enumerate(thrown):
            piece = bodies.struck(body, hertz, seconds, seed + number, bodies.STICK)
            flying += _carried(piece, start, level, turns)
    grit = [
        debris.tumbling(debris.GRAVEL, 160 * force**2, seed + ear) * force
        for ear in (20, 21)
    ]
    cow = _carried(moo(seed), MOO_AT, -21, turns)
    mix = synth.layered(
        Layer(_storm(turns, force, seed), level=-1),
        Layer(_creaking(seed), level=-13),
        Layer(_collapse(seed), start=COLLAPSE, level=2),
        Layer(np.stack(grit, axis=1), level=-8),
        Layer(flying, level=-1),
        Layer(cow),
        Layer(_landing(seed), start=LANDING, level=-22, side=0.4),
    )
    return finish.in_room(synth.saturate(synth.normalized(mix), 1.5), 0.45)


def _creaking(seed: int) -> Audio:
    """The beams of the hall groan, faster and faster, until they break."""
    random = np.random.default_rng(seed)
    course = synth.envelope(COLLAPSE, (0, 0), (0.55, 0), (0.6, 14), (COLLAPSE, 75))
    cracks = np.flatnonzero(np.diff(np.floor(np.cumsum(course) / RATE)))
    found = np.zeros(len(course))
    found[cracks] = random.uniform(0.4, 1, len(cracks)) * (cracks / len(found)) ** 2
    beam = bodies.struck(bodies.WOOD, BEAMS[1], 0.12, seed, bodies.STICK)
    return synth.normalized(np.convolve(found, beam)[: len(found)])


def _collapse(seed: int) -> Audio:
    """The hall breaks, falls in on itself and is dragged away to both sides."""
    seconds = HOLE - COLLAPSE
    course = synth.envelope(
        seconds, (0, 0.5), (0.05, 1), (0.3, 0.7), (0.7, 0.25), (seconds, 0)
    )
    ears = [debris.grinding(HALL, course, seed + ear) for ear in (60, 61)]
    size = len(course)
    boom = synth.tone(52 + 70 * synth.fall(size, 0.05)) * synth.fall(size, 0.2)
    layers = [
        Layer(np.stack(ears, axis=1), level=1),
        Layer(boom, level=-9),
        Layer(bodies.struck(bodies.TIN, 233, 0.7, seed + 9, bodies.STICK), level=-9),
    ]
    # one beam after the other, first left, then right
    for number, hertz in enumerate(BEAMS):
        beam = bodies.struck(bodies.WOOD, hertz, 0.4, seed + number, bodies.STICK)
        side = (-0.7, 0.7)[number % 2]
        layers.append(Layer(beam, start=0.055 * number, level=-number, side=side))
    return synth.normalized(synth.layered(*layers)[:size])


def _carried(audio: Audio, start: float, level: float, turns: Audio) -> Audio:
    """Something that the storm carries around, from its second on."""
    first = round(start * RATE)
    audio = audio[: len(turns) - first]
    angle = turns[first : first + len(audio)]
    near = NEAREST + (1 - NEAREST) * (1 + np.cos(angle)) / 2
    side = WIDE * np.sin(angle)
    # equal power on both ears together, wherever it is
    ears = np.sqrt(np.stack([1 - side, 1 + side], axis=1) / 2)
    found = np.zeros((len(turns), 2))
    found[first : first + len(audio)] = (audio * near)[:, None] * ears
    return found * 10 ** (level / 20)


def _storm(turns: Audio, force: Audio, seed: int) -> Audio:
    """The roar and the howling of the storm as it turns."""
    at = np.arange(len(turns)) / RATE
    ears = []
    for ear, shift in ((0, 0.0), (1, 0.5 * np.pi)):
        whirl = 0.5 + 0.5 * np.sin(turns + shift)

        def howling(frequencies: Audio, seconds: Audio, whirl: Audio = whirl) -> Audio:
            strong = np.interp(seconds, at, force)
            pitch = (190 + 330 * strong) * (1 + 0.09 * np.interp(seconds, at, whirl))
            octaves = np.log2(np.maximum(frequencies, 1) / pitch)
            peaks = sum(
                share * np.exp(-(((octaves - np.log2(ratio)) / NARROW) ** 2))
                for ratio, share in HOWLS
            )
            return np.asarray(peaks)

        def roaring(frequencies: Audio, seconds: Audio, whirl: Audio = whirl) -> Audio:
            open_to = 160 + 1100 * np.interp(seconds, at, force * (0.4 + 0.6 * whirl))
            return np.asarray(1 / (1 + (frequencies / open_to) ** 2))

        noise = synth.colored(STORM, seed + 30 + ear, -3)
        howl = synth.normalized(synth.shaded(noise, howling))
        roar = synth.normalized(
            synth.shaded(synth.colored(STORM, seed + 40 + ear, -4), roaring)
        )
        breath = force * (0.45 + 0.55 * whirl)
        ears.append(0.75 * howl * breath * force + 0.8 * roar * breath)
    low = synth.normalized(synth.colored(STORM, seed + 50, -6)) * force
    return np.stack(ears, axis=1) + 0.2 * low[:, None]


def moo(seed: int) -> Audio:
    """A tin box that is turned over and moos: a reed whose air runs out."""
    pitch = synth.envelope(
        MOO, (0, 185), (0.18, 232), (0.45, 247), (0.8, 214), (MOO, 138)
    )
    flutter = 1 + 0.02 * np.sin(2 * np.pi * 27 * synth.times(MOO))
    reed = synth.tone(pitch * flutter, "saw")
    reed += 0.05 * synth.noise(MOO, seed, 300, 6000)

    def mouth(frequencies: Audio, seconds: Audio) -> Audio:
        # closed on the m, wide open on the oo, closed again
        opening = np.interp(seconds, (0, 0.14, 0.4, 0.75, MOO), (0, 0.35, 1, 0.8, 0.2))
        first, second = 260 + 330 * opening, 750 + 330 * opening
        found = np.exp(-(((frequencies - first) / 130) ** 2))
        found += (0.1 + 0.6 * opening) * np.exp(-(((frequencies - second) / 170) ** 2))
        found += 0.16 * opening * np.exp(-(((frequencies - 2500) / 420) ** 2))
        return np.asarray(found)

    voice = synth.normalized(synth.shaded(reed, mouth))
    voice *= synth.envelope(MOO, (0, 0), (0.12, 0.6), (0.4, 1), (0.8, 0.8), (MOO, 0))
    box = bodies.struck(_box(), 640, 0.06, seed)
    ringing = synth.normalized(np.convolve(voice, box)[: len(voice)])
    return np.asarray(voice + 0.35 * ringing)


def _box() -> bodies.Body:
    """The tin of the box, which its paper cone keeps from ringing."""
    return bodies.TIN._replace(loss=0.04, leak=40)


def _landing(seed: int) -> Audio:
    """The cow comes down softly and its bell says that it is well."""
    size = len(synth.times(0.2))
    thud = synth.tone(62 + 50 * synth.fall(size, 0.02)) * synth.fall(size, 0.05)
    bell = bodies.TIN._replace(ratios=(1, 1.5, 2.62, 3.9, 5.3), split=0.004)
    return synth.layered(
        Layer(thud, level=-1),
        Layer(bodies.struck(bell, 554, 0.4, seed), start=0.03, level=0),
        Layer(bodies.struck(bell, 554, 0.4, seed + 1), start=0.2, level=-5),
    )


SOUNDS = (Effect("disaster-tornado", DISASTER, tornado),)

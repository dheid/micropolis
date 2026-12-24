"""What the crowds of the village and the metropolis are made of.

In the village each citizen has a place and is heard as a person. In the metropolis they
are a mass that a gesture runs through from one side to the other, and only a few stand
near enough to be heard alone.
"""

from collections.abc import Callable, Sequence
from typing import NamedTuple

import numpy as np

from sounds import bodies, finish, people, synth
from sounds.people import Call, Figure, Speaker
from sounds.synth import RATE, Audio, Layer

RISE = 0.003  # seconds, because MP3 would smear a harder start into a click
FADE = 0.3  # seconds
SMALLEST, LARGEST = 1.05, 1.4  # of the mouths of a mass
FARTHEST = -11  # dB, of those who stand at the back
AWAY = 3200  # Hz, above which the distance swallows the highs
LEFT = 0.1  # share of the highs that is left
HANDS = 14  # different claps, of which the applause is made
SQUARE = ((0.047, -9), (0.113, -13))  # seconds and dB, the houses throw it back


class Seat(NamedTuple):
    """A citizen of the village and when it joins in."""

    figure: Figure
    start: float  # seconds
    side: float = 0  # -1 to 1
    level: float = 0  # dB


class Mass(NamedTuple):
    """Many citizens of the metropolis; nobody speaks so high that it is a scream."""

    deepest: float  # Hz
    highest: float  # Hz
    wave: float  # seconds that a gesture takes to run through them
    voices: int = 36


def together(
    call: Call, seats: Sequence[Seat], seed: int, speaker: Speaker
) -> list[Layer]:
    """All of them make the same call, each in its own way."""
    random = np.random.default_rng(seed)
    return [
        Layer(
            speaker(seat.figure, people.own_way(call, random), seed + 10 * number),
            seat.start,
            seat.level,
            seat.side,
        )
        for number, seat in enumerate(seats, 1)
    ]


def alone(call: Call, seat: Seat, seed: int, speaker: Speaker) -> Layer:
    """One of them makes a call, exactly as it is written."""
    sound = speaker(seat.figure, call, seed)
    return Layer(sound, seat.start, seat.level, seat.side)


def many(
    calls: Callable[[np.random.Generator], Call],
    mass: Mass,
    seed: int,
    speaker: Speaker,
) -> Audio:
    """Many voices from the left to the right, with a peak of 1."""
    count = mass.voices
    random = np.random.default_rng(seed)
    pitches = np.geomspace(mass.deepest, mass.highest, count)
    layers = []
    for number, side in enumerate(random.permutation(np.linspace(-1, 1, count))):
        figure = Figure(
            hertz=float(pitches[number] * random.uniform(0.98, 1.02)),
            size=float(random.uniform(SMALLEST, LARGEST)),
            rough=float(random.uniform(0, 0.4)),
            quaver=float(random.uniform(0.003, 0.02)),
            per_second=float(random.uniform(4.3, 7.2)),
        )
        # the wave comes from the left, and in each place a few are slow
        late = 0.6 * (side + 1) / 2 + 0.4 * random.uniform() ** 2
        layers.append(
            Layer(
                speaker(figure, calls(random), seed + 100 + number),
                # one of them begins at once
                mass.wave * late if number else 0,
                float(random.uniform(FARTHEST, 0)),
                float(0.95 * side),
            )
        )
    return synth.normalized(far(synth.layered(*layers)))


def far(audio: Audio) -> Audio:
    """The sound from across a square: without the highest notes, and thrown back."""

    def swallowed(frequencies: Audio, _at: Audio) -> Audio:
        return np.asarray(LEFT + (1 - LEFT) / (1 + (frequencies / AWAY) ** 2))

    ears = np.stack([synth.shaded(ear, swallowed) for ear in audio.T], axis=1)
    echoes = [
        # what comes back from a house arrives from the other side
        Layer(ears[:, ::-1] if number % 2 else ears, later, level)
        for number, (later, level) in enumerate(SQUARE, 1)
    ]
    return synth.layered(Layer(ears), *echoes)


def clapping(
    pairs: Sequence[tuple[float, float, float]], start: float, end: float, seed: int
) -> list[Layer]:
    """Pairs of hands, each with a pitch in Hz, a pace in seconds and a side."""
    random = np.random.default_rng(seed)
    layers = []
    for hertz, pace, side in pairs:
        at = start + random.uniform(0, pace)
        while at < end:
            tired = -9 * (at - start) / (end - start)
            level = float(random.uniform(-3, 0) + tired)
            hit = people.clap(hertz * random.uniform(0.94, 1.06), int(at * 1000))
            layers.append(Layer(hit, at, level, side))
            at += pace * random.uniform(0.88, 1.14)
    return layers


def applause(course: Audio, per_second: float, seed: int) -> Audio:
    """The hands of a whole square, as dense as the course says, with a peak of 1."""
    random = np.random.default_rng(seed)
    claps = [
        people.clap(hertz, seed + number)
        for number, hertz in enumerate(np.geomspace(750, 1900, HANDS))
    ]
    size = len(claps[0])
    found = np.zeros((len(course) + size, 2))
    hits = np.flatnonzero(random.uniform(size=len(course)) < course * per_second / RATE)
    for start in hits:
        side = random.uniform(-0.95, 0.95)
        ears = np.sqrt([1 - side, 1 + side]) * random.uniform(0.15, 1) ** 1.5
        found[start : start + size] += claps[random.integers(HANDS)][:, None] * ears
    return synth.normalized(far(found))


def ratchet(seed: int) -> Audio:
    """A wooden rattle is swung around once: its tongue snaps from tooth to tooth."""
    at, layers = 0.0, []
    for tooth in range(17):
        knock = bodies.struck(bodies.WOOD, 1180 + 90 * (tooth % 2), 0.05, seed + tooth)
        layers.append(Layer(knock, at, -abs(tooth - 8) * 0.8))
        # it is slow at both ends of the swing
        at += 0.021 + 0.0006 * (tooth - 7) ** 2
    return synth.normalized(synth.layered(*layers))


def hat(seed: int) -> Audio:
    """A tin hat was thrown into the air, comes down and hops twice."""
    tin = bodies.TIN._replace(loss=0.02, leak=26)
    hops = ((0, 620, 0), (0.17, 655, -6), (0.27, 690, -11))
    return synth.normalized(
        synth.layered(
            *(
                Layer(bodies.struck(tin, hertz, 0.2, seed + number), start, level)
                for number, (start, hertz, level) in enumerate(hops)
            )
        )
    )


def gathered(layers: Sequence[Layer], seconds: float, room: float) -> Audio:
    """All that is heard, in so much of the common room, and gone at its end."""
    mix = synth.saturate(synth.normalized(synth.layered(*layers)), 1.2)
    ringing = finish.in_room(mix, room)
    size = round(seconds * RATE)
    found = np.zeros((size, 2))
    found[: len(ringing)] = ringing[:size]
    course = synth.envelope(
        seconds, (0, 0), (RISE, 1), (seconds - FADE, 1), (seconds, 0)
    )
    return np.asarray(found * course[:, None])

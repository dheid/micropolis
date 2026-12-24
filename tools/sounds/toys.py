"""What the answers of the buildings share: small mouths, reeds, whistles and bells.

A thing that speaks is a source with a pitch that glides, through a mouth whose shape
moves. Everything here is short, dry and comes from one place.
"""

from collections.abc import Sequence
from typing import NamedTuple

import numpy as np

from sounds import bodies, finish, synth
from sounds.synth import RATE, Audio, Layer

FLOOR = 0.006  # of a mouth, so that the highs are never quite gone
FORMANT_LEVELS = (1, 0.75, 0.4)
ONSET = 0.004  # seconds, of what is blown
ROOM = 0.18  # of the common room, as much as building sounds have

Point = tuple[float, float]  # seconds and Hz or level


class Shape(NamedTuple):
    """A mouth or the bell of a horn at a moment."""

    second: float
    formants: tuple[float, float, float]  # Hz


class Sound(NamedTuple):
    """Something with a voice: how its pitch, its loudness and its mouth move."""

    pitch: tuple[Point, ...]
    course: tuple[Point, ...]
    mouth: tuple[Shape, ...]
    breath: float = 0.1  # level of the air beside the voice
    rough: float = 0  # share that rattles
    rattle: float = 40  # times per second
    drive: float = 1.5
    width: float = 160  # Hz, of a formant


def variant[T](options: Sequence[T], seed: int) -> T:
    """What belongs to a variant: the first for seed 1, and around again."""
    return options[(seed - 1) % len(options)]


def glide(points: Sequence[Point]) -> Audio:
    """A pitch that moves through the points as the ear hears it, in octaves."""
    at, hertz = zip(*points, strict=True)
    return np.asarray(np.exp(np.interp(synth.times(at[-1]), at, np.log(hertz))))


def curve(points: Sequence[Point]) -> Audio:
    """A level that moves through the points until the last one."""
    return synth.envelope(points[-1][0], *points)


def spoken(source: Audio, mouth: Sequence[Shape], width: float = 160) -> Audio:
    """A source through a mouth that moves, with a peak of 1."""
    seconds = [shape.second for shape in mouth]
    formants = np.array([shape.formants for shape in mouth])

    def shaped(frequencies: Audio, at: Audio) -> Audio:
        found = np.full(np.broadcast_shapes(frequencies.shape, at.shape), FLOOR)
        for number, level in enumerate(FORMANT_LEVELS):
            middle = np.interp(at, seconds, formants[:, number])
            broad = width * (1 + 0.5 * number)
            found += level / (1 + ((frequencies - middle) / broad) ** 2)
        return found

    return synth.normalized(synth.shaded(source, shaped))


def voiced(sound: Sound, seed: int) -> Audio:
    """A voice, a reed or a horn with a peak near 1."""
    pitch = glide(sound.pitch)
    seconds = sound.pitch[-1][0]
    at = synth.times(seconds)
    source = synth.tone(pitch, "saw")
    source *= 1 - sound.rough * (0.5 + 0.5 * np.sin(2 * np.pi * sound.rattle * at))
    source = source + sound.breath * synth.noise(seconds, seed, 300, 15_000)
    found = spoken(source, sound.mouth, sound.width)
    return np.asarray(synth.saturate(found, sound.drive) * curve(sound.course))


def whistled(points: Sequence[Point], seed: int, air: float = 0.04) -> Audio:
    """One note of a small bird or a flute, which rises at once and closes softly."""
    pitch = glide(points)
    seconds = points[-1][0]
    found = synth.tone(pitch) + 0.12 * synth.tone(2 * pitch)
    found += air * synth.noise(seconds, seed, 2000, 15_000)
    course = ((0, 0), (ONSET, 1), (0.6 * seconds, 0.8), (seconds, 0))
    return np.asarray(found * curve(course))


def air(points: Sequence[Point], octaves: float, seed: int, tilt: float = -3) -> Audio:
    """Noise around a pitch that moves, so many octaves wide, with a peak of 1."""
    pitch = glide(points)
    seconds = points[-1][0]
    at = synth.times(seconds)

    def around(frequencies: Audio, moment: Audio) -> Audio:
        middle = np.interp(moment, at, pitch)
        away = np.log2(np.maximum(frequencies, 1) / middle) / octaves
        return np.asarray(1 / (1 + away**4) + FLOOR / 2)

    noise = synth.colored(seconds, seed, tilt)
    return synth.normalized(synth.shaded(noise, around))


def strokes(
    body: bodies.Body,
    hits: Sequence[tuple[float, float, float]],
    seconds: float,
    seed: int,
    beater: bodies.Beater = bodies.STICK,
) -> list[Layer]:
    """A layer for each stroke, given by its second, its Hz and its dB."""
    return [
        Layer(bodies.struck(body, hertz, seconds, seed + number, beater), start, level)
        for number, (start, hertz, level) in enumerate(hits)
    ]


def ended(
    layers: Sequence[Layer], seconds: float, fade: float, room: float = ROOM
) -> Audio:
    """The layers in a little room, faded out until they are gone at the end."""
    mix = finish.in_room(synth.normalized(synth.layered(*layers)), room)
    size = round(seconds * RATE)
    mix = np.pad(mix, (0, max(0, size - len(mix))))[:size]
    course = synth.envelope(seconds, (0, 1), (seconds - fade, 1), (seconds, 0))
    return np.asarray(mix * course**1.5)

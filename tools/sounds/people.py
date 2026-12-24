"""Small toy figures that call, mumble and sigh, and what they do with their hands.

A figure is a pitch, a mouth of a certain size and a habit. A call is a gesture that
any figure can make: how the pitch, the mouth, the loudness and the breath move. Nothing
here is a word, and nobody is a copy of another one: each has a pitch, a pace, a quaver
and a beginning of its own.
"""

from collections.abc import Callable
from typing import NamedTuple

import numpy as np

from sounds import bodies, synth
from sounds.synth import RATE, Audio
from sounds.voices import VOWELS

OCTAVE = 12  # semitones
# the first three formants in Hz, and how much of the highs a mouth lets out
MOUTHS = {
    "a": (*VOWELS["a"], 1.0),
    "e": (*VOWELS["e"], 1.0),
    "i": (*VOWELS["i"], 0.8),
    "o": (*VOWELS["o"], 0.6),
    "u": (*VOWELS["u"], 0.55),
    "r": (420, 1150, 1650, 0.5),
    "m": (270, 1000, 2200, 0.1),
}
FOURTH = 3700  # Hz, the highest formant, which no vowel moves
FORMANT_LEVELS = (1, 0.7, 0.45, 0.3)
NARROW, WIDER = 100, 0.07  # Hz of a formant, and what its height adds
FLOOR = 0.012  # so that the highs are never quite gone
SPOKEN = 300  # Hz, above which the effort is heard
STEP = 0.005  # seconds between two points of a gesture
SOFT = 9  # points over which its corners are rounded
QUAVER_AFTER = 0.25  # seconds, a note begins straight
DRIFT, SHAKE = 0.012, 0.005  # shares by which no voice holds its pitch
UNEVEN = 0.08  # share by which a swing of the voice is weaker than the last one
BUZZ = ((750, 380, 1), (1900, 700, 0.8), (3900, 1500, 0.5))  # Hz, Hz wide, level
THIN = 900  # Hz, below which a kazoo gives little
PAPER = 6  # how hard the paper of a kazoo rattles

Points = tuple[tuple[float, float], ...]  # seconds and a value


class Figure(NamedTuple):
    """One of the citizens."""

    hertz: float  # where it speaks
    size: float  # of its formants: 1 is a grown man, more is a smaller mouth
    rough: float = 0.1  # how hoarse it is: every second swing is weaker by this share
    quaver: float = 0.01  # share by which its pitch swings
    per_second: float = 5.5  # swings of it


class Call(NamedTuple):
    """A gesture of the voice."""

    pitch: Points  # semitones from where the figure speaks
    mouth: tuple[tuple[float, str], ...]
    level: Points
    breath: Points = ((0, 0.06),)  # level of the air beside the voice
    effort: float = 0  # power of the frequency by which a shout is brighter than a word


Speaker = Callable[[Figure, Call, int], Audio]

HOORAY = Call(
    pitch=((0, -4), (0.13, -3), (0.2, -1), (0.33, 6), (0.62, 7), (1.05, 1)),
    mouth=((0, "u"), (0.14, "u"), (0.2, "r"), (0.3, "a"), (0.55, "e"), (0.9, "i")),
    level=(
        *((0, 0.5), (0.05, 0.65), (0.15, 0.55), (0.2, 0.3)),
        *((0.3, 1), (0.65, 0.85), (1.05, 0)),
    ),
    breath=((0, 0.7), (0.06, 0.1), (0.8, 0.08), (1.05, 0.25)),
    effort=0.7,
)
# comes too late, and the voice tips over
YAY = Call(
    pitch=((0, 0), (0.1, 5), (0.24, 7), (0.28, 13), (0.36, 12), (0.4, 6), (0.55, 2)),
    mouth=((0, "i"), (0.12, "e"), (0.3, "a"), (0.55, "e")),
    level=((0, 0.4), (0.06, 1), (0.36, 0.9), (0.55, 0)),
    effort=0.4,
)
BOO = Call(
    pitch=((0, 2), (0.08, 5), (0.4, 4), (1.1, -3), (1.5, -8)),
    mouth=((0, "m"), (0.04, "m"), (0.1, "o"), (0.4, "o"), (1.0, "u"), (1.5, "u")),
    level=((0, 0.3), (0.045, 0.3), (0.07, 1), (0.8, 0.85), (1.2, 0.6), (1.5, 0)),
    effort=0.4,
)
# "oh?", asks who has noticed that all the others are silent
OH = Call(
    pitch=((0, -1), (0.1, -2), (0.3, 6)),
    mouth=((0, "o"), (0.3, "u")),
    level=((0, 0.5), (0.05, 1), (0.2, 0.8), (0.3, 0)),
)
HUMPH = Call(
    pitch=((0, 0), (0.1, 1), (0.16, 4), (0.42, -5)),
    mouth=((0, "m"), (0.14, "m"), (0.2, "o"), (0.32, "m")),
    level=((0, 0.3), (0.09, 0.5), (0.14, 0.15), (0.18, 1), (0.42, 0)),
    breath=((0, 0.1), (0.13, 0.6), (0.2, 0.15), (0.42, 0.6)),
)
SIGH = Call(
    pitch=((0, 4), (0.15, 6), (0.8, -6)),
    mouth=((0, "a"), (0.35, "a"), (0.8, "o")),
    level=((0, 0.2), (0.12, 1), (0.4, 0.55), (0.8, 0)),
    breath=((0, 0.9), (0.15, 0.3), (0.8, 0.9)),
)


def mumbled(seconds: float, random: np.random.Generator) -> Call:
    """Syllables behind lips that hardly open, each group of them falling."""
    pitch, mouth, level = [(0.0, 1.0)], [(0.0, "m")], [(0.0, 0.3)]
    at = 0.0
    while True:
        length = random.uniform(0.13, 0.27)
        if at + length > seconds - 0.1:
            break
        high = random.uniform(-1, 4) - 4 * at / seconds
        strong = random.uniform(0.6, 1)
        pitch += [(at + 0.3 * length, high), (at + 0.9 * length, high - 2.5)]
        mouth += [
            (at + 0.4 * length, str(random.choice(["o", "u", "r", "o"]))),
            (at + 0.95 * length, "m"),
        ]
        level += [(at + 0.35 * length, strong), (at + 0.95 * length, 0.12)]
        at += length
    level.append((seconds, 0))
    return Call(tuple(pitch), tuple(mouth), tuple(level), ((0, 0.3),), 0.4)


def own_way(call: Call, random: np.random.Generator) -> Call:
    """The call as another one makes it: at its pace, and larger or smaller."""
    pace = random.uniform(0.85, 1.2)
    leap = random.uniform(0.75, 1.2)
    return Call(
        tuple((pace * at, leap * semitones) for at, semitones in call.pitch),
        tuple((pace * at, vowel) for at, vowel in call.mouth),
        tuple((pace * at, level) for at, level in call.level),
        tuple((pace * at, level) for at, level in call.breath),
        call.effort,
    )


def said(figure: Figure, call: Call, seed: int) -> Audio:
    """A figure makes the call, with a peak of about 1."""
    seconds = call.level[-1][0]
    source = _swings(figure, call, seed)
    air = synth.noise(seconds, seed + 1, 300, 15_000)
    source += _drawn(call.breath, seconds) * air
    marks = [at for at, _ in call.mouth]
    shapes = np.array([MOUTHS[vowel] for _, vowel in call.mouth])

    def shaped(frequencies: Audio, at: Audio) -> Audio:
        moving = [np.interp(at, marks, column) for column in shapes.T]
        bright = moving[-1]
        middles = [*moving[:-1], np.full(at.shape, FOURTH)]
        found = np.full(np.broadcast_shapes(frequencies.shape, at.shape), FLOOR)
        for number, level in enumerate(FORMANT_LEVELS):
            middle = middles[number] * figure.size
            broad = NARROW + WIDER * middle
            let_out = bright if number else 1
            found += level * let_out / (1 + ((frequencies - middle) / broad) ** 2)
        louder = np.maximum(frequencies / SPOKEN, 1) ** call.effort
        return np.asarray(found * louder)

    spoken = synth.normalized(synth.shaded(source, shaped))
    return np.asarray(spoken * _drawn(call.level, seconds))


def hummed(figure: Figure, call: Call, seed: int) -> Audio:
    """The same gesture through a kazoo: it buzzes, and no mouth is heard."""
    seconds = call.level[-1][0]
    level = _drawn(call.level, seconds)
    tube = _swings(figure, call, seed)
    # the paper is pressed against its frame in one direction only
    paper = synth.saturate(tube, PAPER) + 0.8 * np.maximum(tube, 0) ** 3
    paper += 0.05 * synth.noise(seconds, seed + 1, 1500, 15_000)

    def shaped(frequencies: Audio, _at: Audio) -> Audio:
        found = np.full(frequencies.shape, FLOOR)
        for middle, broad, strong in BUZZ:
            away = (frequencies - middle * figure.size) / broad
            found += strong / (1 + away**2)
        thin = np.minimum(frequencies / THIN, 1) ** 1.5
        return np.asarray(found * thin)

    buzzing = synth.normalized(synth.shaded(paper - paper.mean(), shaped))
    return np.asarray(buzzing * level)


def _swings(figure: Figure, call: Call, seed: int) -> Audio:
    """The swings of the vocal cords, none like the one before."""
    seconds = call.level[-1][0]
    at = synth.times(seconds)
    random = np.random.default_rng(seed)
    shaken = figure.quaver * np.clip(at / QUAVER_AFTER - 1, 0, 1)
    shaken *= np.sin(2 * np.pi * (figure.per_second * at + random.uniform()))
    for share, per_second in ((DRIFT, 5), (SHAKE, 45)):
        points = random.standard_normal(round(seconds * per_second) + 2)
        shaken += share * np.interp(at * per_second, np.arange(len(points)), points)
    semitones = _drawn(call.pitch, seconds)
    hertz = figure.hertz * 2 ** (semitones / OCTAVE) * (1 + shaken)
    turns = np.cumsum(hertz) / RATE
    each = 1 - random.uniform(0, UNEVEN, int(turns[-1]) + 2)
    each[::2] *= 1 - figure.rough
    # a swing changes its strength where it passes zero, so that its jump has it too
    strength = each[(turns + 0.5).astype(int)]
    return np.asarray(_saw(turns % 1, hertz / RATE) * strength)


def _saw(phase: Audio, step: Audio) -> Audio:
    """A saw whose jump is rounded over two samples, so that nothing folds back."""
    found = 2 * phase - 1
    after, before = phase / step, (phase - 1) / step
    found -= np.where(after < 1, 2 * after - after**2 - 1, 0)
    found -= np.where(before > -1, before**2 + 2 * before + 1, 0)
    return np.asarray(found)


def _drawn(points: Points, seconds: float) -> Audio:
    """A curve through the points with round corners; it keeps its two ends."""
    grid = np.arange(0, seconds + STEP, STEP)
    values = np.interp(grid, *np.array(points).T)
    window = np.hanning(SOFT + 2)[1:-1]
    padded = np.pad(values, SOFT // 2, mode="edge")
    rounded = np.convolve(padded, window / window.sum(), "valid")
    rounded[-1] = values[-1]
    return np.asarray(np.interp(synth.times(seconds), grid, rounded))


def clap(hertz: float, seed: int) -> Audio:
    """Two small hands, half flesh and half wood, with a peak of 1."""
    seconds = 0.07
    random = np.random.default_rng(seed)
    found = 0.5 * bodies.struck(bodies.WOOD, hertz, seconds, seed)
    for late in (0, *random.uniform(0.002, 0.009, 2)):
        start = round(late * RATE)
        skin = synth.noise(seconds, seed + start, 0.6 * hertz, 4 * hertz)
        skin *= synth.fall(len(skin), 0.006)
        found[start:] += skin[: len(found) - start]
    return synth.normalized(found * synth.envelope(seconds, (0, 1), (seconds, 0)))


def raspberry(seed: int) -> Audio:
    """Lips that flutter, slower and slower, with a peak of about 1."""
    lips = Figure(hertz=52, size=1.2, rough=0.35)
    flutter = Call(
        pitch=((0, 3), (0.1, 5), (0.5, -7)),
        mouth=((0, "e"), (0.5, "r")),
        level=((0, 0.6), (0.05, 1), (0.35, 0.8), (0.5, 0)),
        breath=((0, 0.8), (0.5, 0.5)),
    )
    return said(lips, flutter, seed)

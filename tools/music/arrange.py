"""The players of the pieces with digital sounds: chords, gears, bass and drums."""

import functools
import itertools
from collections.abc import Mapping, Sequence
from typing import NamedTuple

from score import (
    BEATS,
    DRUM,
    EXPRESSION,
    SHARP_NAMES,
    Harmony,
    Score,
    Stroke,
    closest,
    lowest,
    melody,
    pitch,
    steps,
)

LEADING = -1  # instead of a step of the bass: the note that leads to the next chord
FOUR_TONES = 4
RANGE = 17  # semitones in which the notes of a chord lie
WIDEST_VOICING = 15  # semitones
RUBS = (1, 13)  # semitones between two voices of a chord
ROLL = 0.006  # beats between the notes of a struck chord
SHORT = 0.24  # beats that a note of the gears is held
CLOSEST = 3  # semitones from a melody to the voice below it at least
APART = 2  # semitones between two lower voices at least
ACCENTS = (80, 60, 68, 64)  # velocities of the sixteenths of a beat
ROLL_STEP = 0.125  # beats between two strokes of a roll
SOFTEST = 0.35  # of its velocity, where a roll begins
RINGS = 1.9  # beats that a single stroke of a tuned drum rings
SWELL_STEP = 0.5  # beats between two changes of the loudness

# section: part: patterns as in score.steps() for bars that come in turn
Patterns = Mapping[str, Mapping[str, Sequence[str]]]
# (bar, expression from 0 to 127), with straight lines between
Points = Sequence[tuple[float, float]]
# section, bar of the section: what differs from the pattern
Fills = Mapping[tuple[str, int], Mapping[str, str]]


class Hit(NamedTuple):
    """A stroke of a rhythm that is written for one bar."""

    beat: float
    length: float  # beats
    velocity: float


class Drum(NamedTuple):
    """A stroke of a tuned drum, the timpani, or a roll that swells."""

    section: str
    bar: int  # of the section
    beat: float
    note: str
    velocity: float
    roll: float = 0  # beats


class Motor(NamedTuple):
    """A part that runs through a piece in figures of semitones, see motors()."""

    bottom: int  # the lowest note a root may have, or the key of a drum
    stack: tuple[int, ...] = (0,)  # semitones of the notes struck together
    soft: float = 78  # velocities
    hard: float = 108
    held: float = 0.8  # of its length a stroke is held
    drum: bool = False  # does not follow the root


class Chord(NamedTuple):
    """A chord and where it sounds in its bar."""

    low: int  # the pitch class of the bass
    tones: list[int]
    notes: tuple[int, ...]  # the voicing
    start: float  # beats
    end: float


class Band:
    """Plays the chords of a piece without the tones that rub against its leads."""

    def __init__(self, score: Score, leads: Mapping[str, str]) -> None:
        """The leads are the melodies by section, as Harmony takes them."""
        self._score = score
        self._harmony = Harmony(score, leads)
        self._voiced = functools.cache(self._voicings)

    def _voicings(self, bottom: int) -> list[list[Chord]]:
        """All chords by bar, each one close to the one before."""
        last = None
        bars = []
        for bar in range(len(self._score.bars)):
            chords = []
            for low, tones, at, length in self._harmony(bar):
                last = voicing(tones, bottom, last)
                chords.append(Chord(low, tones, last, at, at + length))
            bars.append(chords)
        return bars

    def chords(
        self,
        part: str,
        bar: int,
        rhythm: Sequence[Hit],
        bottom: int = 55,
        roll: float = ROLL,
    ) -> None:
        """Strikes the chords of a bar in a rhythm; none sounds into the next one.

        The roll is the time between two notes of a chord in beats.
        """
        for chord in self._voiced(bottom)[bar]:
            for beat, length, velocity in rhythm:
                if not chord.start <= beat < chord.end:
                    continue
                held = min(length, chord.end - beat)
                for finger, note in enumerate(chord.notes):
                    start = bar * BEATS + beat + finger * roll
                    self._score.note(part, Stroke(start, held, note, velocity), 0.004)

    def gears(
        self, part: str, bar: int, pattern: str, bottom: int, held: float = SHORT
    ) -> None:
        """Sixteenths that turn over the notes of the chord.

        A digit counts these notes from the lowest one upwards, over three octaves;
        everything else is a rest. Two parts that play in each other's rests interlock.
        The notes are held for so many beats, but not into the next chord.
        """
        for chord in self._voiced(bottom)[bar]:
            ladder = [note + up for up in (0, 12, 24) for note in chord.notes]
            for step, sign in enumerate(pattern):
                if sign.isdigit() and chord.start <= step / 4 < chord.end:
                    start = bar * BEATS + step / 4
                    note = ladder[int(sign)]
                    velocity = ACCENTS[step % 4]
                    length = min(held, chord.end - step / 4)
                    self._score.note(part, Stroke(start, length, note, velocity), 0.002)

    def bass(
        self, bar: int, rhythm: Sequence[Hit], above: Sequence[int], bottom: int
    ) -> None:
        """A figure of the bass: for each stroke the semitones above the root.

        A step that does not belong to the chord moves to the nearest tone of it.
        """
        for chord in self._voiced(55)[bar]:
            root = lowest(chord.low, bottom)
            for (beat, held, velocity), semitones in zip(rhythm, above, strict=True):
                if not chord.start <= beat < chord.end:
                    continue
                if semitones == LEADING:
                    target = lowest(self._score.chords(bar + 1)[0][0], bottom)
                    note = target - 1 if target > bottom else target + 2
                else:
                    note = _in_chord(root + semitones, chord)
                stroke = Stroke(bar * BEATS + beat, held, note, velocity)
                self._score.note("bass", stroke, 0.004)


def _in_chord(note: int, chord: Chord) -> int:
    near = (n for n in range(note - 3, note + 4) if n % 12 in {chord.low, *chord.tones})
    return min(near, key=lambda n: abs(n - note))


def voicing(
    tones: Sequence[int], bottom: int, last: Sequence[int] | None
) -> tuple[int, ...]:
    """Three notes close to the last chord; the root is left to the bass."""

    def penalty(notes: Sequence[int]) -> float:
        rubs = sum(b - a in RUBS for a, b in itertools.combinations(notes, 2))
        return rubs * 5 + (notes[-1] - notes[0] > WIDEST_VOICING) * 20

    choices = [note for note in range(bottom, bottom + RANGE) if note % 12 in tones]
    needed = set(tones[1:] if len(tones) >= FOUR_TONES else tones)
    chosen = itertools.combinations(choices, 3)
    return closest(chosen, needed, last, bottom + RANGE // 2, penalty)


def close_voice(score: Score, first: int, text: str, voice: int) -> str:
    """A lower voice of a section: tones of the chord right below the melody.

    The first voice is the one next to the melody.
    """
    bars: list[list[str]] = [[] for _ in text.replace("\n", "|").split("|")]
    for number, at, name, length in melody(text):
        sung = name
        if name != "r":
            tones = _tones(score, first + number, at)
            below = pitch(name) - CLOSEST
            for _ in range(voice):
                while below % 12 not in tones:
                    below -= 1
                found = below
                below -= APART
            sung = SHARP_NAMES[found % 12] + str(found // 12 - 1)
        bars[number].append(f"{sung} {length:g}")
    return "|".join(" ".join(bar) for bar in bars)


def _tones(score: Score, bar: int, beat: float) -> list[int]:
    """The chord that sounds at a beat of a bar."""
    chords = score.chords(bar)
    return next(tones for _, tones, start, held in chords if beat < start + held)


def drums(
    score: Score,
    patterns: Patterns,
    fills: Fills,
    keys: Mapping[str, int] | None = None,
) -> None:
    """Every bar of the drums.

    The keys say which note of its kit a drum of the soundfont is.
    """
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        played = {
            part: bars[number % len(bars)]
            for part, bars in patterns.get(section, {}).items()
        }
        for part, pattern in (played | dict(fills.get((section, number), {}))).items():
            steps(score, part, bar, pattern, (keys or {}).get(part, DRUM))


def motors(
    score: Score, players: Mapping[str, Motor], patterns: Patterns, fills: Fills
) -> None:
    """Every bar of the parts that repeat a figure on the root of the bar.

    The cells of a pattern divide its bar evenly, so 16 are sixteenths and 12 triplets.
    A cell is a rest or the semitones above the root, with ! for an accent and with :3
    for a stroke as long as three cells: "0! . 6:3 . ."
    """
    for bar in range(len(score.bars)):
        section = score.section(bar)
        number = bar - score.sections[section]
        played = {
            part: bars[number % len(bars)]
            for part, bars in patterns.get(section, {}).items()
        }
        played |= fills.get((section, number), {})
        for part, pattern in played.items():
            _run(score, part, players[part], bar, pattern.split())


def _run(score: Score, part: str, motor: Motor, bar: int, cells: Sequence[str]) -> None:
    """One bar of a motor."""
    root = motor.bottom
    if not motor.drum:
        root = lowest(score.chords(bar)[0][0], motor.bottom)
    for number, cell in enumerate(cells):
        if cell == ".":
            continue
        figure, _, length = cell.partition(":")
        width = BEATS / len(cells)
        held = int(length or 1) * width * motor.held
        velocity = motor.hard if figure.endswith("!") else motor.soft
        for above in motor.stack:
            note = root + int(figure.rstrip("!")) + above
            stroke = Stroke(bar * BEATS + number * width, held, note, velocity)
            score.note(part, stroke, 0.002)


def beat(score: Score, part: str, drum: Drum) -> None:
    """Strikes a tuned drum once or rolls it."""
    first = (score.sections[drum.section] + drum.bar) * BEATS + drum.beat
    strokes = max(1, round(drum.roll / ROLL_STEP))
    for number in range(strokes):
        swelling = SOFTEST + (1 - SOFTEST) * number / strokes if drum.roll else 1
        stroke = Stroke(
            first + number * ROLL_STEP,
            2 * ROLL_STEP if drum.roll else RINGS,
            pitch(drum.note),
            drum.velocity * swelling,
        )
        score.note(part, stroke, 0.004)


def swell(score: Score, part: str, points: Points) -> None:
    """Moves the loudness of a part along straight lines between (bar, expression)."""
    for (start, low), (end, high) in itertools.pairwise(points):
        moves = max(1, round((end - start) * BEATS / SWELL_STEP))
        for number in range(moves):
            bar = start + (end - start) * number / moves
            level = low + (high - low) * number / moves
            score.control(part, score.seconds(bar * BEATS), EXPRESSION, level)
    bar, level = points[-1]
    score.control(part, score.seconds(bar * BEATS), EXPRESSION, level)

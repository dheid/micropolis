"""Players of the soundfont who bend their notes: a saxophone and a fretless bass.

Every note that the soundfont strikes begins alike, which sounds like a keyboard in a
long line. So the saxophone slurs neighbors on one stroke, slides into a phrase, lets
a long note swell and tremble, and may drop off at its end; the bass slides into some of
its long notes.
"""

import itertools
from collections.abc import Collection, Iterator, Sequence
from typing import NamedTuple

from score import (
    BEATS,
    EPSILON,
    EXPRESSION,
    MODULATION,
    SHORTEST_NOTE,
    Note,
    Score,
    Stroke,
    melody,
    pitch,
)

WHEEL = 8191  # the highest value of the pitch bend
CENTS = WHEEL / 200  # its range is two semitones
REACH = 2  # semitones that a slur can cross
SLURRED = 3  # notes on one stroke at most
QUICK = 0.5  # beats, up to which a note is slurred to the next one
SLUR_END = 1.5  # beats, up to which a note can end a slur
GLIDE = 0.035  # seconds from one slurred note to the next
SLIDES = (0, -90, -45, -130)  # cents below the first note, by phrase
FALL = 190  # cents
FALL_STEP = 0.022  # seconds between two of its bends
BREATH = 0.06  # beats that the last note of a phrase is shorter
OVERLAP = 0.015  # beats that any other note is longer
JITTER = 0.004  # seconds
SHORT = 0.6  # seconds, below which a note does not swell
TREMBLES = 0.55  # seconds, from which a note trembles at its end
STILL = 0.3  # seconds until it does
PEAK = 0.55  # where in a phrase its loudest note is
# (place in the note, expression)
Curve = tuple[tuple[float, float], ...]
PUFF: Curve = ((0, 104), (0.25, 116), (0.6, 110), (1, 96))
SWELL: Curve = ((0, 98), (0.15, 104), (0.4, 120), (0.65, 116), (0.85, 100), (1, 98))
FADE: Curve = (*SWELL[:-1], (1, 78))
SOFT = 90  # expression at the beginning of a slur
LONG_BASS = 0.4  # seconds, from which a note of the bass can slide


class Sung(NamedTuple):
    """A note of a line."""

    beat: float  # from the beginning of the line
    length: float  # beats
    pitch: int

    def end(self) -> float:
        """The beat on which it ends."""
        return self.beat + self.length


class Saxophone(NamedTuple):
    """Plays lines that are breathed."""

    score: Score
    part: str
    late: float = 0.02  # beats after the written time

    def play(
        self, bar: int, text: str, velocity: float, falls: Collection[int] = ()
    ) -> None:
        """Plays a melody from a bar on; the phrases in falls drop off at their end.

        A phrase ends at a rest, and the first one has the number 0.
        """
        for number, phrase in enumerate(_phrases(text)):
            slurs = list(_slurs(phrase))
            for place, slur in enumerate(slurs):
                last = place == len(slurs) - 1
                arch = 1 - abs((place + 0.5) / len(slurs) - PEAK)
                accent = 9 * arch - 5 + (2 if slur[0].beat % 1 else 0)
                if last and slur[0].length < QUICK:
                    accent -= 5
                note = self._strike(bar, slur, velocity + accent, last=last)
                slide = 0 if place else SLIDES[number % len(SLIDES)]
                for step in range(6):
                    at = max(0, note.start - 0.004 + step * 0.016)
                    self._bend(at, slide * (1 - step / 5) ** 1.4)
                self._slur(bar, slur)
                self._breathe(note, slur, last=last)
                self._tremble(note, self._held(bar, slur[-1]))
                if last and number in falls:
                    self._fall(note, slur)

    def _strike(
        self, bar: int, slur: Sequence[Sung], velocity: float, *, last: bool
    ) -> Note:
        start = slur[0].beat + self.late
        length = slur[-1].end() - start + (-BREATH if last else OVERLAP)
        stroke = Stroke(bar * BEATS + start, length, slur[0].pitch, velocity)
        self.score.note(self.part, stroke, JITTER)
        return self.score.notes(self.part)[-1]

    def _seconds(self, bar: int, note: Sung) -> float:
        """When a note begins."""
        return self.score.seconds(bar * BEATS + note.beat + self.late)

    def _held(self, bar: int, note: Sung) -> float:
        """For how many seconds a note is written."""
        return self.score.seconds(bar * BEATS + note.end()) - self._seconds(bar, note)

    def _bend(self, seconds: float, cents: float) -> None:
        value = max(-WHEEL, min(WHEEL, cents * CENTS))
        self.score.bend(self.part, seconds, value)

    def _slur(self, bar: int, slur: Sequence[Sung]) -> None:
        """Bends the stroke to each further note, with a dip of the breath."""
        for note, following in itertools.pairwise(slur):
            at = self._seconds(bar, following)
            start = 100 * (note.pitch - slur[0].pitch)
            way = 100 * (following.pitch - note.pitch)
            for step in range(5):
                self._bend(at - GLIDE / 2 + step * GLIDE / 4, start + way * step / 4)
            self.score.control(self.part, at - 0.02, EXPRESSION, 98)
            self.score.control(self.part, at + 0.03, EXPRESSION, 114)

    def _breathe(self, note: Note, slur: Sequence[Sung], *, last: bool) -> None:
        """A short note is blown at once, a long one swells and fades."""
        if len(slur) > 1:
            self.score.control(self.part, note.start, EXPRESSION, SOFT, order=0)
            return
        curve = PUFF
        if note.length >= SHORT:
            curve = FADE if last else SWELL
        for (place, value), (next_place, next_value) in itertools.pairwise(curve):
            for step in range(4):
                at = place + (next_place - place) * step / 4
                level = value + (next_value - value) * step / 4
                seconds = note.start + note.length * at
                self.score.control(self.part, seconds, EXPRESSION, level)

    def _tremble(self, note: Note, held: float) -> None:
        """A vibrato that comes late in the last note of a slur."""
        self.score.control(self.part, note.start, MODULATION, 0, order=0)
        if held <= TREMBLES:
            return
        start = note.start + note.length - held + STILL
        for step in range(6):
            at = start + (held - STILL - SHORTEST_NOTE) * step / 5
            self.score.control(self.part, at, MODULATION, 6 * step)

    def _fall(self, note: Note, slur: Sequence[Sung]) -> None:
        start = 100 * (slur[-1].pitch - slur[0].pitch)
        for step in range(6):
            at = note.start + note.length + (step - 5.5) * FALL_STEP
            self._bend(at, start - FALL * (step / 5) ** 1.5)
            self.score.control(self.part, at, EXPRESSION, 104 - 9 * step)


def slide_bass(score: Score, part: str, every: int) -> None:
    """Slides into every so many notes of a bass, if they are long.

    It comes after the last note of the part, because it goes through all of them.
    """
    for number, note in enumerate(sorted(score.notes(part))):
        depth = -110 if note.length > LONG_BASS and number % every == 0 else 0
        for step in range(6):
            at = max(0, note.start - 0.004 + step * 0.014)
            score.bend(part, at, depth * (1 - step / 5) ** 1.3 * CENTS)


def _phrases(text: str) -> list[list[Sung]]:
    """The notes between two rests."""
    phrases: list[list[Sung]] = []
    end = -1.0
    for bar, at, name, length in melody(text):
        if name == "r":
            continue
        note = Sung(bar * BEATS + at, length, pitch(name))
        if note.beat > end + EPSILON:
            phrases.append([])
        phrases[-1].append(note)
        end = note.end()
    return phrases


def _slurs(phrase: Sequence[Sung]) -> Iterator[list[Sung]]:
    """The notes that are played on one stroke each."""
    slur: list[Sung] = []
    for note in phrase:
        if slur and not _joins(slur, note):
            yield slur
            slur = []
        slur.append(note)
    yield slur


def _joins(slur: Sequence[Sung], note: Sung) -> bool:
    return (
        len(slur) < SLURRED
        and slur[-1].length <= QUICK
        and note.length <= SLUR_END
        and abs(note.pitch - slur[0].pitch) <= REACH
    )

"""What every piece needs to become a MIDI file for Ardour.

Chords, and notes with swing and small deviations.

A piece fills a Score part by part (see pieces/). How the MIDI file becomes audio is
explained in docs/MUSIC.md.
"""

import random
import re
from collections.abc import Callable, Iterable, Iterator, Mapping, Sequence
from pathlib import Path
from typing import NamedTuple

import mido

BEATS = 4  # per bar
HALF_BAR = BEATS // 2
PHRASE_END = 3  # bar % 4 of the last bar of a phrase of four bars
LEAD_IN = (
    60  # seconds of silence before the music, see _setup(); render.py cuts them off
)
START = 0.25  # seconds of silence between the lead-in and the first beat
TICKS_PER_BEAT = 960
TICKS_PER_SECOND = (
    2 * TICKS_PER_BEAT
)  # the file runs at 120 BPM; the tempo of the piece is in the times of its notes

PITCH_CLASSES = {
    "C": 0,
    "C#": 1,
    "Db": 1,
    "D": 2,
    "D#": 3,
    "Eb": 3,
    "E": 4,
    "F": 5,
    "F#": 6,
    "G": 7,
    "G#": 8,
    "Ab": 8,
    "A": 9,
    "A#": 10,
    "Bb": 10,
    "B": 11,
}
SHARP_NAMES = ("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
FLAT_NAMES = ("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")
FLAT_KEYS = {"F", "Bb", "Eb", "Ab", "Db", "Gb", "Dm", "Gm", "Cm", "Fm", "Bbm", "Ebm"}
MAJOR, MINOR = (
    (0, 2, 4, 5, 7, 9, 11),
    (0, 2, 3, 5, 7, 8, 10),
)  # semitones above the tonic; the minor is the natural one
CHORDS = {
    "": (0, 4, 7, 14),
    "add6": (0, 4, 7, 9),
    "sus": (0, 5, 7, 12),
    "7": (0, 4, 10, 14),
    "maj7": (0, 4, 7, 11),
    "m": (0, 3, 7),
    "dim": (0, 3, 6),
    "m6": (0, 3, 7, 9),
    "m7": (0, 3, 7, 10),
    "m7b5": (0, 3, 6, 10),
    "9": (0, 4, 7, 10, 14),
    "9sus": (0, 5, 7, 10, 14),
    "7b9": (0, 4, 7, 10, 13),
    "maj9": (0, 4, 7, 11, 14),
    "m69": (0, 3, 7, 9, 14),
    "m9": (0, 3, 7, 10, 14),
}

MODULATION, VOLUME, PAN, EXPRESSION, PEDAL, REVERB, CHORUS = 1, 7, 10, 11, 64, 91, 93
OFF_BEAT = 0.5  # where the second eighth of a beat begins
EPSILON = 1e-6  # beats, so that sums of floats compare as written
SHORTEST_NOTE = 0.03  # seconds; a shorter one would not be heard
LONG_NOTE = 1.5  # beats, from which a note of a melody counts as long
STROKES = {"X": 104, "x": 84, "o": 62, "g": 38}  # velocities of steps()
DRUM = 60  # the pitch of a drum that has only one


Event = tuple[int, int, mido.Message]  # tick, order, message


class Instrument(NamedTuple):
    """A part and how it sounds."""

    part: str
    program: int  # General MIDI, counted from 0
    volume: int
    pan: int
    drums: bool = False


class Stroke(NamedTuple):
    """A note as the script writes it."""

    beat: float
    length: float  # beats
    pitch: int
    velocity: float


class SoftKeys(NamedTuple):
    """Neighboring keys whose sample in the soundfont is softer than the others."""

    first: int
    last: int
    harder: float  # factor of the velocity


class Span(NamedTuple):
    """Where a chord sounds."""

    beat: float
    length: float  # beats


class Touch(NamedTuple):
    """How a melody is played."""

    legato: float = 0.96  # the share of its length a note is held
    accent: float = 2  # how much louder the strong beats are
    late: float = 0  # beats after the written time
    jitter: float = 0.007  # seconds, the standard deviation of the start


PLAIN = Touch()


class Note(NamedTuple):
    """A note as it is played."""

    start: float  # seconds
    length: float
    pitch: int
    velocity: int
    entry: bool  # begins a phrase or is long, so a wind instrument may slide into it


def pitch(name: str) -> int:
    """The MIDI number of a note such as F#4."""
    found = re.fullmatch(r"([A-G][#b]?)(\d)", name)
    if found is None:
        message = f"{name} is no note such as F#4"
        raise ValueError(message)
    letter, octave = found.groups()
    return PITCH_CLASSES[letter] + 12 * (int(octave) + 1)


def chord(name: str) -> tuple[int, list[int]]:
    """The pitch classes of a chord such as Am7 or D/F#.

    The bass, and all tones from the root upwards.
    """
    top, _, bass = name.partition("/")
    found = re.fullmatch(r"([A-G][#b]?)(.*)", top)
    if found is None:
        message = f"{name} is no chord such as Am7"
        raise ValueError(message)
    root, kind = found.groups()
    return PITCH_CLASSES[bass or root], [
        (PITCH_CLASSES[root] + step) % 12 for step in CHORDS[kind]
    ]


def lowest(pitch_class: int, bottom: int) -> int:
    """The lowest note of a pitch class that is not below the bottom."""
    return bottom + (pitch_class - bottom) % 12


def closest(
    chosen: Iterable[tuple[int, ...]],
    needed: set[int],
    last: Sequence[int] | None,
    middle: float,
    penalty: Callable[[Sequence[int]], float] = lambda _notes: 0,
) -> tuple[int, ...]:
    """The notes for a chord that are closest to those of the last chord.

    So every voice moves as little as possible. Each needed pitch class that is missing
    counts as much as six semitones, and a penalty as many as it says. The first chord
    lies around the middle.
    """

    def cost(notes: Sequence[int]) -> float:
        missing = len(needed - {note % 12 for note in notes})
        moved = (
            sum(abs(a - b) for a, b in zip(notes, last, strict=True))
            if last
            else abs(sum(notes) / len(notes) - middle)
        )
        return missing * 6 + penalty(notes) + moved

    return min(chosen, key=cost)


def melody(text: str) -> Iterator[tuple[int, float, str, float]]:
    """Reads a melody bar by bar.

    "G4 1.5 r .5 B4 2" is a note, a rest and a note with their lengths in beats.
    """
    for number, bar in enumerate(text.replace("\n", "|").split("|")):
        words = bar.split()
        lengths = [float(length) for length in words[1::2]]
        if abs(sum(lengths) - BEATS) > EPSILON:
            message = (
                f"bar {number + 1} of the melody does not have {BEATS} beats: {bar}"
            )
            raise ValueError(message)
        at: float = 0
        for name, length in zip(words[::2], lengths, strict=True):
            yield number, at, name, length
            at += length


# Helpers for a motif that comes back disguised. They take and return the text of
# melody(), so that Score.line() plays the result; a key is "G" for G major or "Em" for
# E minor.


def step(motif: str, by: int, key: str) -> str:
    """The motif that many steps of the key higher, or lower."""
    return _changed(motif, lambda index: index + by, key)


def invert(motif: str, key: str) -> str:
    """The motif upside down: it goes down where it went up, around its first note."""
    first = next(name for _, _, name, _ in melody(motif) if name != "r")
    axis, _ = _degree(pitch(first), key)
    return _changed(motif, lambda index: 2 * axis - index, key, mirrored=True)


def backwards(motif: str) -> str:
    """The motif from its end to its start."""
    events = [(name, length) for _, _, name, length in melody(motif)]
    return _bars(reversed(events))


def stretch(motif: str, factor: float) -> str:
    """Every note and rest that much longer; no note may cross a bar line."""
    return _bars((name, length * factor) for _, _, name, length in melody(motif))


def octaves(motif: str, by: int) -> str:
    """The motif for another voice, that many octaves higher or lower."""
    events = [(name, length) for _, _, name, length in melody(motif)]
    return _bars(
        (name if name == "r" else name[:-1] + str(int(name[-1]) + by), length)
        for name, length in events
    )


def _degree(number: int, key: str) -> tuple[int, int]:
    """The step of the key a MIDI note lies on.

    Counted over all octaves, and its semitones above that step.
    """
    tonic, scale = _scale(key)
    octave, above = divmod(number - tonic, 12)
    index = max(index for index, semitones in enumerate(scale) if semitones <= above)
    return octave * 7 + index, above - scale[index]


def _scale(key: str) -> tuple[int, tuple[int, ...]]:
    root = key.removesuffix("m")
    return PITCH_CLASSES[root], MINOR if key.endswith("m") else MAJOR


def _changed(
    motif: str, move: Callable[[int], int], key: str, *, mirrored: bool = False
) -> str:
    tonic, scale = _scale(key)
    names = FLAT_NAMES if key in FLAT_KEYS else SHARP_NAMES
    events = []
    for _, _, written, length in melody(motif):
        name = written
        if written != "r":
            index, alteration = _degree(pitch(written), key)
            octave, degree = divmod(move(index), 7)
            number = (
                tonic
                + 12 * octave
                + scale[degree]
                + (-alteration if mirrored else alteration)
            )
            name = names[number % 12] + str(number // 12 - 1)
        events.append((name, length))
    return _bars(events)


def _bars(events: Iterable[tuple[str, float]]) -> str:
    """The text of notes and rests.

    Rests are split at bar lines and the last bar is filled with one.
    """
    bars: list[list[tuple[str, float]]] = [[]]
    at = 0.0

    def add(name: str, length: float) -> None:
        nonlocal at
        if at >= BEATS - EPSILON:
            bars.append([])
            at = 0.0
        if name == "r" and bars[-1] and bars[-1][-1][0] == "r":
            bars[-1][-1] = ("r", bars[-1][-1][1] + length)
        else:
            bars[-1].append((name, length))
        at += length

    for name, length in events:
        if name != "r":
            if at < BEATS - EPSILON and at + length > BEATS + EPSILON:
                message = f"the note {name} of {length:g} beats crosses a bar line"
                raise ValueError(message)
            add(name, length)
            continue
        remaining = length
        while remaining > EPSILON:
            fitting = min(
                remaining, BEATS - at % BEATS if at < BEATS - EPSILON else BEATS
            )
            add(name, fitting)
            remaining -= fitting
    if at < BEATS - EPSILON:
        add("r", BEATS - at)
    return "|".join(
        " ".join(f"{name} {length:g}" for name, length in bar) for bar in bars
    )


class Score:
    """The notes of a piece, in seconds.

    form: pairs of a section name and its chords, the bars separated by |
    tempo: a function from (bar, number of bars) to beats per minute
    swing: by how much of a beat the second eighth comes late
    """

    def __init__(
        self,
        form: Sequence[tuple[str, str]],
        tempo: Callable[[float, int], float],
        swing: float,
        seed: int,
    ) -> None:
        """Sets the chords, the tempo, the swing and the seed of the deviations."""
        self.sections: dict[str, int] = {}
        self.bars: list[str] = []
        for name, chords in form:
            self.sections[name] = len(self.bars)
            self.bars += chords.split("|")
        self._swing = swing
        # the same seed plays the same deviations, nothing here is secret
        self._random = random.Random(seed)  # noqa: S311
        self._notes: dict[str, list[Note]] = {}
        self._controls: dict[str, list[Event]] = {}
        self._soft_keys: dict[str, Sequence[SoftKeys]] = {}
        self._written: list[tuple[str, float, float, int]] = []
        self._grid = [0.0]  # the time of each sixteenth
        for sixteenth in range(len(self.bars) * 16 + 64):
            self._grid.append(
                self._grid[-1] + 60 / tempo(sixteenth / 16, len(self.bars)) / 4
            )

    def written(self) -> list[tuple[str, float, float, int]]:
        """Every note as the script wrote it, without the deviations.

        As (part, beat, length in beats, pitch).
        """
        return list(self._written)

    def section_times(self) -> list[tuple[str, float, float]]:
        """(name, start, end) of every section.

        In seconds from the start of the rendered file.
        """
        starts = list(self.sections.items())
        ends = [start for _, start in starts[1:]] + [len(self.bars)]
        return [
            (
                name,
                START + self.seconds(start * BEATS),
                START + self.seconds(end * BEATS),
            )
            for (name, start), end in zip(starts, ends, strict=True)
        ]

    def section(self, bar: int) -> str:
        """The name of the section a bar belongs to."""
        return max(
            (start, name) for name, start in self.sections.items() if start <= bar
        )[1]

    def chords(self, bar: int) -> list[tuple[int, list[int], int, int]]:
        """The chords of a bar with the beat they start on and their length."""
        names = self.bars[bar].split()
        length = BEATS // len(names)
        return [
            (*chord(name), number * length, length) for number, name in enumerate(names)
        ]

    def seconds(self, beat: float) -> float:
        """The time of a beat, with tempo and swing."""
        whole = int(beat)
        part = beat - whole
        if part <= OFF_BEAT:
            beat = whole + part * (1 + 2 * self._swing)
        else:
            beat = whole + 0.5 + self._swing + (part - 0.5) * (1 - 2 * self._swing)
        index = int(beat * 4)
        return self._grid[index] + (self._grid[index + 1] - self._grid[index]) * (
            beat * 4 - index
        )

    def strike_harder(self, part: str, keys: Sequence[SoftKeys]) -> None:
        """Plays some keys of a part harder from now on.

        The samples of an instrument differ by up to 5 dB from one key to the next, and
        a melody would get its accents from them.
        """
        self._soft_keys[part] = keys

    def note(
        self, part: str, stroke: Stroke, jitter: float, *, entry: bool = False
    ) -> None:
        """Adds a note.

        jitter is the standard deviation of its start in seconds, because nobody plays
        exactly.
        """
        beat, length, number, velocity = stroke
        self._written.append((part, beat, round(length, 3), number))
        start = max(0, self.seconds(beat) + self._random.gauss(0, jitter))
        length = max(0.06, self.seconds(beat + length) - self.seconds(beat))
        for first, last, harder in self._soft_keys.get(part, ()):
            if first <= number <= last:
                velocity *= harder
        velocity = max(1, min(127, round(velocity + self._random.gauss(0, 2.5))))
        self._notes.setdefault(part, []).append(
            Note(start, length, number, velocity, entry)
        )

    def line(
        self, part: str, bar: int, text: str, velocity: float, touch: Touch = PLAIN
    ) -> None:
        """Adds a melody.

        Its dynamics follow phrases of four bars, strong beats and the height of the
        notes.
        """
        rested = True
        for number, at, name, length in melody(text):
            if name != "r":
                tone = pitch(name)
                phrase = [-touch.accent, 1, 4, -2][number % 4]
                stress = touch.accent if at in (0, 2) else -2
                loudness = velocity + phrase + stress + (tone - 71) * 0.35
                entry = rested or length >= LONG_NOTE
                beat = (bar + number) * BEATS + at + touch.late
                stroke = Stroke(beat, length * touch.legato, tone, loudness)
                self.note(part, stroke, touch.jitter, entry=entry)
            rested = name == "r"

    def notes(self, part: str) -> list[Note]:
        """The notes of a part as they are played."""
        return self._notes[part]

    def sounding(
        self, start: float, end: float, without: Sequence[str] = ()
    ) -> list[str]:
        """The names of the notes held between two times, from low to high.

        The times are in seconds; without leaves some parts out.
        """
        pitches = {
            note.pitch
            for part, notes in self._notes.items()
            if part not in without
            for note in notes
            if note.start < end and note.start + note.length > start
        }
        return [
            SHARP_NAMES[number % 12] + str(number // 12 - 1)
            for number in sorted(pitches)
        ]

    def control(
        self, part: str, seconds: float, controller: int, value: float, order: int = 1
    ) -> None:
        """Changes a controller.

        Of the events at the same time, those with the lowest order come first.
        """
        value = max(0, min(127, round(value)))
        self._add(
            part,
            seconds,
            order,
            mido.Message("control_change", control=controller, value=value),
        )

    def bend(self, part: str, seconds: float, value: float) -> None:
        """Bends the pitch of a part."""
        self._add(part, seconds, 1, mido.Message("pitchwheel", pitch=round(value)))

    def _add(
        self, part: str, seconds: float, order: int, message: mido.Message
    ) -> None:
        self._controls.setdefault(part, []).append((_tick(seconds), order, message))

    def write(self, path: Path, instruments: Sequence[Instrument]) -> None:
        """Writes one track per instrument."""
        file = mido.MidiFile(ticks_per_beat=TICKS_PER_BEAT)
        for instrument in instruments:
            events = (
                _setup(instrument)
                + self._controls.get(instrument.part, [])
                + self._note_events(instrument.part)
            )
            track = mido.MidiTrack()
            if not file.tracks:
                track.append(mido.MetaMessage("set_tempo", tempo=mido.bpm2tempo(120)))
            now = 0
            for tick, _, message in sorted(events, key=lambda event: event[:2]):
                track.append(
                    message.copy(time=tick - now, channel=9 if instrument.drums else 0)
                )
                now = tick
            file.tracks.append(track)
        file.save(path)

    def _note_events(self, part: str) -> list[Event]:
        by_pitch: dict[int, list[Note]] = {}
        for note in sorted(self._notes[part]):
            by_pitch.setdefault(note.pitch, []).append(note)
        events = []
        for number, notes in by_pitch.items():
            for note, following in zip(notes, [*notes[1:], None], strict=True):
                end = note.start + note.length
                if (
                    following
                ):  # the same key has to be released before it is struck again
                    end = min(end, following.start - 0.01)
                if end - note.start >= SHORTEST_NOTE:
                    on = mido.Message("note_on", note=number, velocity=note.velocity)
                    off = mido.Message("note_off", note=number, velocity=0)
                    events += [(_tick(note.start), 2, on), (_tick(end), 0, off)]
        return events


def steps(score: Score, part: str, bar: int, pattern: str, number: int = DRUM) -> None:
    """One bar of a drum in sixteenths: X accent, x stroke, o soft, g ghost note."""
    for step, sign in enumerate(pattern):
        if sign in STROKES:
            stroke = Stroke(bar * BEATS + step / 4, 0.2, number, STROKES[sign])
            score.note(part, stroke, 0.0025)


class Harmony:
    """The chords without the tones that rub against the melody.

    These lie a semitone below a long note of it.
    """

    def __init__(self, score: Score, leads: Mapping[str, str]) -> None:
        """Notes where the melodies of the sections hold long notes."""
        self._score = score
        self._long_notes: dict[int, list[tuple[float, float, int]]] = {}
        for section, text in leads.items():
            for number, at, name, length in melody(text):
                if name != "r" and length >= 1:
                    bar = score.sections[section] + number
                    self._long_notes.setdefault(bar, []).append(
                        (at, at + length, pitch(name))
                    )

    def __call__(self, bar: int) -> list[tuple[int, list[int], int, int]]:
        """The chords of a bar with the beat they start on and their length."""
        chords = []
        for low, tones, at, length in self._score.chords(bar):
            avoided = {
                (note - 1) % 12
                for start, end, note in self._long_notes.get(bar, [])
                if start < at + length and end > at
            }
            kept = [tone for tone in tones[1:] if tone not in avoided]
            chords.append((low, tones[:1] + kept, at, length))
        return chords


def _tick(seconds: float) -> int:
    """The tick of a time in the file."""
    return round((seconds + LEAD_IN + START) * TICKS_PER_SECOND)


def _setup(instrument: Instrument) -> list[Event]:
    """Program and controllers, again in every second of the lead-in.

    Ardour loads the soundfont while the export already runs and loses what it receives
    before that.
    """
    events = []
    for second in range(LEAD_IN):
        start = second * TICKS_PER_SECOND
        # the drum kits are in bank 128, otherwise the channel plays a melodic
        # instrument
        if instrument.drums:
            events.append(
                (start + 950, 0, mido.Message("control_change", control=0, value=1))
            )
        events.append(
            (start + 960, 0, mido.Message("program_change", program=instrument.program))
        )
        controls = {
            VOLUME: instrument.volume,
            PAN: instrument.pan,
            REVERB: 0,
            CHORUS: 0,
            EXPRESSION: 110,
            MODULATION: 0,
        }
        for controller, value in controls.items():
            events.append(
                (
                    start + 1000,
                    1,
                    mido.Message("control_change", control=controller, value=value),
                )
            )
    return events

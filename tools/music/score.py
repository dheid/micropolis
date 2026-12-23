"""What every piece needs: chords, notes with swing and small deviations, and the MIDI file that Ardour plays.

A piece fills a Score part by part (see pieces/). How the MIDI file becomes audio is explained in docs/MUSIC.md.
"""

import random
import re
from typing import NamedTuple

import mido

BEATS = 4  # per bar
LEAD_IN = 60  # seconds of silence before the music, see _setup(); render.py cuts them off
START = 0.25  # seconds of silence between the lead-in and the first beat
TICKS_PER_BEAT = 960
TICKS_PER_SECOND = 2 * TICKS_PER_BEAT  # the file runs at 120 BPM; the tempo of the piece is in the times of its notes

PITCH_CLASSES = {
    "C": 0, "C#": 1, "Db": 1, "D": 2, "D#": 3, "Eb": 3, "E": 4, "F": 5, "F#": 6,
    "G": 7, "G#": 8, "Ab": 8, "A": 9, "A#": 10, "Bb": 10, "B": 11,
}  # fmt: skip
SHARP_NAMES = ("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
FLAT_NAMES = ("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")
FLAT_KEYS = {"F", "Bb", "Eb", "Ab", "Db", "Gb", "Dm", "Gm", "Cm", "Fm", "Bbm", "Ebm"}
MAJOR, MINOR = (0, 2, 4, 5, 7, 9, 11), (0, 2, 3, 5, 7, 8, 10)  # semitones above the tonic; the minor is the natural one
CHORDS = {
    "": (0, 4, 7, 14), "add6": (0, 4, 7, 9), "sus": (0, 5, 7, 12), "7": (0, 4, 10, 14), "maj7": (0, 4, 7, 11),
    "m6": (0, 3, 7, 9), "m7": (0, 3, 7, 10), "m7b5": (0, 3, 6, 10), "9": (0, 4, 7, 10, 14), "9sus": (0, 5, 7, 10, 14),
    "7b9": (0, 4, 7, 10, 13), "maj9": (0, 4, 7, 11, 14), "m69": (0, 3, 7, 9, 14), "m9": (0, 3, 7, 10, 14),
}  # fmt: skip

MODULATION, VOLUME, PAN, EXPRESSION, PEDAL, REVERB, CHORUS = 1, 7, 10, 11, 64, 91, 93


class Instrument(NamedTuple):
    part: str
    program: int  # General MIDI, counted from 0
    volume: int
    pan: int
    drums: bool = False


class Note(NamedTuple):
    start: float  # seconds
    length: float
    pitch: int
    velocity: int
    entry: bool  # begins a phrase or is long, so a wind instrument may slide into it


def pitch(name):
    """The MIDI number of a note such as F#4."""
    letter, octave = re.fullmatch(r"([A-G][#b]?)(\d)", name).groups()
    return PITCH_CLASSES[letter] + 12 * (int(octave) + 1)


def chord(name):
    """The pitch classes of a chord such as Am7 or D/F#: the bass, and all tones from the root upwards."""
    top, _, bass = name.partition("/")
    root, kind = re.fullmatch(r"([A-G][#b]?)(.*)", top).groups()
    return PITCH_CLASSES[bass or root], [(PITCH_CLASSES[root] + step) % 12 for step in CHORDS[kind]]


def lowest(pitch_class, bottom):
    """The lowest note of a pitch class that is not below the bottom."""
    return bottom + (pitch_class - bottom) % 12


def melody(text):
    """Reads a melody bar by bar: "G4 1.5 r .5 B4 2" is a note, a rest and a note with their lengths in beats."""
    for number, bar in enumerate(text.replace("\n", "|").split("|")):
        words = bar.split()
        lengths = [float(length) for length in words[1::2]]
        if abs(sum(lengths) - BEATS) > 1e-6:
            raise ValueError(f"bar {number + 1} of the melody does not have {BEATS} beats: {bar}")
        at = 0
        for name, length in zip(words[::2], lengths):
            yield number, at, name, length
            at += length


# Helpers for a motif that comes back disguised. They take and return the text of melody(), so that Score.line() plays
# the result; a key is "G" for G major or "Em" for E minor.


def step(motif, by, key):
    """The motif that many steps of the key higher, or lower."""
    return _changed(motif, lambda index: index + by, key)


def invert(motif, key):
    """The motif upside down: it goes down where it went up, around its first note."""
    first = next(name for _, _, name, _ in melody(motif) if name != "r")
    axis, _ = _degree(pitch(first), key)
    return _changed(motif, lambda index: 2 * axis - index, key, mirrored=True)


def backwards(motif):
    events = [(name, length) for _, _, name, length in melody(motif)]
    return _bars(reversed(events))


def stretch(motif, factor):
    """Every note and rest that much longer; a note must not end up across a bar line."""
    return _bars((name, length * factor) for _, _, name, length in melody(motif))


def octaves(motif, by):
    """The motif for another voice, that many octaves higher or lower."""
    events = [(name, length) for _, _, name, length in melody(motif)]
    return _bars((name if name == "r" else name[:-1] + str(int(name[-1]) + by), length) for name, length in events)


def _degree(number, key):
    """The step of the key a MIDI note lies on, counted over all octaves, and its semitones above that step."""
    tonic, scale = _scale(key)
    octave, above = divmod(number - tonic, 12)
    index = max(index for index, semitones in enumerate(scale) if semitones <= above)
    return octave * 7 + index, above - scale[index]


def _scale(key):
    root = key.removesuffix("m")
    return PITCH_CLASSES[root], MINOR if key.endswith("m") else MAJOR


def _changed(motif, move, key, mirrored=False):
    tonic, scale = _scale(key)
    names = FLAT_NAMES if key in FLAT_KEYS else SHARP_NAMES
    events = []
    for _, _, name, length in melody(motif):
        if name != "r":
            index, alteration = _degree(pitch(name), key)
            octave, degree = divmod(move(index), 7)
            number = tonic + 12 * octave + scale[degree] + (-alteration if mirrored else alteration)
            name = names[number % 12] + str(number // 12 - 1)
        events.append((name, length))
    return _bars(events)


def _bars(events):
    """The text of notes and rests; rests are split at bar lines and the last bar is filled with one."""
    bars, at = [[]], 0.0

    def add(name, length):
        nonlocal at
        if at >= BEATS - 1e-6:
            bars.append([])
            at = 0.0
        if name == "r" and bars[-1] and bars[-1][-1][0] == "r":
            bars[-1][-1] = ("r", bars[-1][-1][1] + length)
        else:
            bars[-1].append((name, length))
        at += length

    for name, length in events:
        while name == "r" and length > 1e-6:
            fitting = min(length, BEATS - at % BEATS if at < BEATS - 1e-6 else BEATS)
            add(name, fitting)
            length -= fitting
        if name != "r":
            if at < BEATS - 1e-6 and at + length > BEATS + 1e-6:
                raise ValueError(f"the note {name} of {length:g} beats crosses a bar line")
            add(name, length)
    if at < BEATS - 1e-6:
        add("r", BEATS - at)
    return "|".join(" ".join(f"{name} {length:g}" for name, length in bar) for bar in bars)


class Score:
    """The notes of a piece, in seconds.

    form: pairs of a section name and its chords, the bars separated by |
    tempo: a function from (bar, number of bars) to beats per minute
    swing: by how much of a beat the second eighth comes late
    """

    def __init__(self, form, tempo, swing, seed):
        self.sections, self.bars = {}, []
        for name, chords in form:
            self.sections[name] = len(self.bars)
            self.bars += chords.split("|")
        self._swing = swing
        self._random = random.Random(seed)
        self._notes, self._controls, self._written = {}, {}, []
        self._grid = [0.0]  # the time of each sixteenth
        for sixteenth in range(len(self.bars) * 16 + 64):
            self._grid.append(self._grid[-1] + 60 / tempo(sixteenth / 16, len(self.bars)) / 4)

    def written(self):
        """(part, beat, length in beats, pitch) of every note as the script wrote it, without the deviations."""
        return list(self._written)

    def section_times(self):
        """(name, start, end) of every section, in seconds from the start of the rendered file."""
        starts = list(self.sections.items())
        ends = [start for _, start in starts[1:]] + [len(self.bars)]
        return [
            (name, START + self.seconds(start * BEATS), START + self.seconds(end * BEATS))
            for (name, start), end in zip(starts, ends)
        ]

    def section(self, bar):
        return max((start, name) for name, start in self.sections.items() if start <= bar)[1]

    def chords(self, bar):
        """The chords of a bar with the beat they start on and their length."""
        names = self.bars[bar].split()
        length = BEATS // len(names)
        return [(*chord(name), number * length, length) for number, name in enumerate(names)]

    def seconds(self, beat):
        whole = int(beat)
        part = beat - whole
        if part <= 0.5:
            beat = whole + part * (1 + 2 * self._swing)
        else:
            beat = whole + 0.5 + self._swing + (part - 0.5) * (1 - 2 * self._swing)
        index = int(beat * 4)
        return self._grid[index] + (self._grid[index + 1] - self._grid[index]) * (beat * 4 - index)

    def note(self, part, beat, length, number, velocity, jitter, entry=False):
        """Adds a note; jitter is the standard deviation of its start in seconds, because nobody plays exactly."""
        self._written.append((part, beat, round(length, 3), number))
        start = max(0, self.seconds(beat) + self._random.gauss(0, jitter))
        length = max(0.06, self.seconds(beat + length) - self.seconds(beat))
        velocity = max(1, min(127, round(velocity + self._random.gauss(0, 2.5))))
        self._notes.setdefault(part, []).append(Note(start, length, number, velocity, entry))

    def line(self, part, bar, text, velocity, legato=0.96, accent=2, late=0, jitter=0.007):
        """Adds a melody. Its dynamics follow phrases of four bars, strong beats and the height of the notes."""
        rested = True
        for number, at, name, length in melody(text):
            if name != "r":
                tone = pitch(name)
                phrase = [-accent, 1, 4, -2][number % 4]
                stress = accent if at in (0, 2) else -2
                loudness = velocity + phrase + stress + (tone - 71) * 0.35
                entry = rested or length >= 1.5
                self.note(part, (bar + number) * BEATS + at + late, length * legato, tone, loudness, jitter, entry)
            rested = name == "r"

    def notes(self, part):
        return self._notes[part]

    def sounding(self, start, end, without=()):
        """The names of the notes that are held between two times in seconds, from low to high, without some parts."""
        pitches = {
            note.pitch
            for part, notes in self._notes.items()
            if part not in without
            for note in notes
            if note.start < end and note.start + note.length > start
        }
        return [SHARP_NAMES[number % 12] + str(number // 12 - 1) for number in sorted(pitches)]

    def control(self, part, seconds, controller, value, order=1):
        """Changes a controller. Of the events at the same time, those with the lowest order come first."""
        value = max(0, min(127, round(value)))
        self._add(part, seconds, order, mido.Message("control_change", control=controller, value=value))

    def bend(self, part, seconds, value):
        self._add(part, seconds, 1, mido.Message("pitchwheel", pitch=round(value)))

    def _add(self, part, seconds, order, message):
        self._controls.setdefault(part, []).append((_tick(seconds), order, message))

    def write(self, path, instruments):
        """Writes one track per instrument."""
        file = mido.MidiFile(ticks_per_beat=TICKS_PER_BEAT)
        for instrument in instruments:
            events = _setup(instrument) + self._controls.get(instrument.part, []) + self._note_events(instrument.part)
            track = mido.MidiTrack()
            if not file.tracks:
                track.append(mido.MetaMessage("set_tempo", tempo=mido.bpm2tempo(120)))
            now = 0
            for tick, _, message in sorted(events, key=lambda event: event[:2]):
                track.append(message.copy(time=tick - now, channel=9 if instrument.drums else 0))
                now = tick
            file.tracks.append(track)
        file.save(path)

    def _note_events(self, part):
        by_pitch = {}
        for note in sorted(self._notes[part]):
            by_pitch.setdefault(note.pitch, []).append(note)
        events = []
        for number, notes in by_pitch.items():
            for note, following in zip(notes, notes[1:] + [None]):
                end = note.start + note.length
                if following:  # the same key has to be released before it is struck again
                    end = min(end, following.start - 0.01)
                if end - note.start >= 0.03:
                    on = mido.Message("note_on", note=number, velocity=note.velocity)
                    off = mido.Message("note_off", note=number, velocity=0)
                    events += [(_tick(note.start), 2, on), (_tick(end), 0, off)]
        return events


def _tick(seconds):
    return round((seconds + LEAD_IN + START) * TICKS_PER_SECOND)


def _setup(instrument):
    """Program and controllers, again in every second of the lead-in.

    Ardour loads the soundfont while the export already runs and loses what it receives before that.
    """
    events = []
    for second in range(LEAD_IN):
        start = second * TICKS_PER_SECOND
        if instrument.drums:  # the drum kits are in bank 128, otherwise the channel plays a melodic instrument
            events.append((start + 950, 0, mido.Message("control_change", control=0, value=1)))
        events.append((start + 960, 0, mido.Message("program_change", program=instrument.program)))
        controls = {
            VOLUME: instrument.volume,
            PAN: instrument.pan,
            REVERB: 0,
            CHORUS: 0,
            EXPRESSION: 110,
            MODULATION: 0,
        }
        for controller, value in controls.items():
            events.append((start + 1000, 1, mido.Message("control_change", control=controller, value=value)))
    return events

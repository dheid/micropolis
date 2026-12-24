"""Tones of the instruments of the music, played by FluidSynth at 96 kHz.

So a chime sounds like the glockenspiel or the vibraphone of the pieces.
"""

import tempfile
from collections.abc import Sequence
from pathlib import Path
from typing import NamedTuple

import mido
import numpy as np
import scipy.signal

import measure
import palette
import programs
import synth as music
from sounds.synth import RATE, Audio

TICKS = 480  # per beat of half a second
SECOND = 2 * TICKS
GAIN = 0.5  # of FluidSynth; the loudness is set at the end anyway
SYNTHESIZER: dict[str, music.Sound] = {"bell": palette.BELL, "pluck": palette.PLUCK}
CHANNELS = (*range(9), *range(10, 16))  # of MIDI, without that of the drums


class Note(NamedTuple):
    """A tone of one instrument of the soundfont."""

    program: int  # General MIDI, counted from 0
    pitch: int  # MIDI
    start: float  # seconds
    seconds: float
    velocity: int = 100


def synthetic(name: str, pitch: int, seconds: float) -> Audio:
    """A note of the synthesizer of the pieces: its bell or its pluck, in mono."""
    stereo = SYNTHESIZER[name].sound(pitch, seconds, 1)
    fine = scipy.signal.resample_poly(stereo.mean(axis=1), RATE, measure.RATE)
    return np.asarray(fine / np.abs(fine).max())


def play(notes: Sequence[Note], seconds: float) -> Audio:
    """The notes in stereo, without reverb and chorus, so long."""
    with tempfile.TemporaryDirectory() as folder:
        midi, wav = Path(folder) / "notes.mid", Path(folder) / "notes.wav"
        _midi(notes).save(midi)
        options = ("-ni", "-R", 0, "-C", 0, "-g", GAIN, "-r", RATE, "-O", "float")
        programs.run("fluidsynth", *options, "-F", wav, programs.SOUNDFONT, midi)
        audio = measure.samples(wav, rate=RATE)
    size = round(seconds * RATE)
    return np.concatenate([audio, np.zeros((size, 2))])[:size]


def _midi(notes: Sequence[Note]) -> mido.MidiFile:
    """A file with a channel for each instrument."""
    programs_used = dict.fromkeys(note.program for note in notes)
    channels = dict(zip(programs_used, CHANNELS, strict=False))
    events = [
        (0, mido.Message("program_change", channel=channel, program=program))
        for program, channel in channels.items()
    ]
    for note in notes:
        channel = channels[note.program]
        for kind, at, velocity in (
            ("note_on", note.start, note.velocity),
            ("note_off", note.start + note.seconds, 0),
        ):
            message = mido.Message(
                kind, channel=channel, note=note.pitch, velocity=velocity
            )
            events.append((round(at * SECOND), message))
    track = mido.MidiTrack()
    now = 0
    for tick, message in sorted(events, key=lambda event: event[0]):
        track.append(message.copy(time=tick - now))
        now = tick
    file = mido.MidiFile(ticks_per_beat=TICKS)
    file.tracks.append(track)
    return file

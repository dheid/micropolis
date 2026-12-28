"""Plays a track of a MIDI file with an SFZ instrument, through the library sfizz."""

import contextlib
import os
import sys
from collections.abc import Iterator
from pathlib import Path

import mido
import numpy as np
from pysfizz._sfizz import Synth

from measure import RATE, Audio
from score import EXPRESSION, MODULATION, TICKS_PER_SECOND
from sfz import EXPRESSION_INPUT, MODULATION_INPUT

BLOCK = 256  # samples
VOICES = 256
QUALITY = 3  # of the resampling; the higher ones are no better for these samples
INPUTS = {EXPRESSION: EXPRESSION_INPUT, MODULATION: MODULATION_INPUT}
RINGING = 12  # seconds after the last event, at most


@contextlib.contextmanager
def _quiet() -> Iterator[None]:
    """Hides what the library writes past Python, such as every unknown opcode."""
    sys.stderr.flush()
    kept = os.dup(2)
    with Path(os.devnull).open("w") as nowhere:
        os.dup2(nowhere.fileno(), 2)
    try:
        yield
    finally:
        os.dup2(kept, 2)
        os.close(kept)


def _events(track: mido.MidiTrack, skip: float) -> list[tuple[int, mido.Message]]:
    """The messages with their sample; those before the skipped time come at once."""
    events, now = [], 0
    for message in track:
        now += message.time
        if not message.is_meta:
            sample = round((now / TICKS_PER_SECOND - skip) * RATE)
            events.append((max(0, sample), message))
    return events


def play(track: mido.MidiTrack, instrument: Path, skip: float = 0) -> Audio:
    """The sound of a track from a time in seconds on, until it has rung out."""
    synth = Synth(RATE, BLOCK)
    synth.set_sample_quality(QUALITY)
    synth.set_num_voices(VOICES)
    synth.enable_freewheeling()
    with _quiet():
        loaded = synth.load_sfz_file(str(instrument))
    if not loaded or not synth.get_num_regions():
        problem = f"sfizz cannot play {instrument}"
        raise SystemExit(problem)
    events = _events(track, skip)
    last = events[-1][0] if events else 0
    blocks, place = [], 0
    for start in range(0, last + RINGING * RATE, BLOCK):
        while place < len(events) and events[place][0] < start + BLOCK:
            sample, message = events[place]
            _send(synth, sample - start, message)
            place += 1
        blocks.append(np.stack(synth.render_block(), axis=1))
        if start > last and not synth.get_num_active_voices():
            break
    return np.concatenate(blocks)


def _send(synth: Synth, delay: int, message: mido.Message) -> None:
    if message.type == "note_on" and message.velocity:
        synth.note_on(delay, message.note, message.velocity)
    elif message.type in {"note_on", "note_off"}:
        synth.note_off(delay, message.note, 0)
    elif message.type == "pitchwheel":
        synth.pitch_wheel(delay, message.pitch)
    elif message.type == "control_change" and message.control in INPUTS:
        synth.cc(delay, INPUTS[message.control], message.value)

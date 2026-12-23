"""The FM voices of a sound card of the 1990s, for the music of the classic mode.

On such a card one sine wave bends another, which makes electric pianos, bells and leads
that no sample of the soundfont has. They play next to the instruments of the soundfont,
as in the MIDI files of that time.
"""

from typing import NamedTuple

import numpy as np

import synth
from synth import RATE, Audio

FINER = 4  # times the sample rate, at which a voice is made
LATE = 0.25  # seconds until the vibrato begins, and until it is there in full
ITERATIONS = 24  # of the feedback, whose error shrinks each time


class Envelope(NamedTuple):
    """How a tone comes and goes, in seconds."""

    attack: float = 0.004
    decay: float = 0.3
    sustain: float = 0.6  # the level that remains
    release: float = 0.05

    def curve(self, seconds: float, size: int) -> Audio:
        """The level at each sample of a note that is held so long."""
        t = np.arange(size) / RATE
        after = np.maximum(0, t - self.attack)
        held = self.sustain + (1 - self.sustain) * np.exp(-after / self.decay)
        gone = np.clip((t - seconds) / self.release, 0, 1)
        return np.asarray(np.minimum(1, t / self.attack) * held * (1 - gone) ** 2)

    def size(self, seconds: float) -> int:
        """The number of samples until the note is silent."""
        return round((seconds + self.release) * RATE)


class Operator(NamedTuple):
    """One of the two sine waves of a voice."""

    multiple: float = 1  # of the frequency of the note
    level: float = 1  # of a modulator: how far it bends the carrier, in radians
    envelope: Envelope = Envelope()


class FmVoice(NamedTuple):
    """A voice of the sound card: a modulator bends the sine wave of a carrier."""

    carrier: Operator
    modulator: Operator
    feedback: float = 0  # how far the modulator bends itself, below 1
    vibrato: float = 0  # cents, late in a long tone

    def sound(self, pitch: float, seconds: float, opening: float, /) -> Audio:
        """One note, whose modulator bends the more the wider it is open."""
        size = self.carrier.envelope.size(seconds)
        turns = _finer(
            2 * np.pi * synth.frequency(pitch) * _turning(size, self.vibrato)
        )
        angle = self.modulator.multiple * turns
        bend = np.sin(angle)
        if self.feedback:
            for _ in range(ITERATIONS):
                bend = np.sin(angle + self.feedback * bend)
        bend *= self.modulator.level * opening
        bend *= _finer(self.modulator.envelope.curve(seconds, size))
        wave = _coarser(np.sin(self.carrier.multiple * turns + bend), size)
        wave *= self.carrier.level * self.carrier.envelope.curve(seconds, size)
        return np.stack([wave, wave], axis=1)


def _turning(size: int, vibrato: float) -> Audio:
    """The seconds that a tone has turned, with the vibrato in them."""
    t = np.arange(size) / RATE
    late = np.clip((t - LATE) / LATE, 0, 1)
    cents = vibrato * late * np.sin(2 * np.pi * synth.VIBRATO * t)
    return np.asarray((np.cumsum(2 ** (cents / 1200)) - 1) / RATE)


def _finer(curve: Audio) -> Audio:
    """The same curve at the higher sample rate."""
    index = np.arange(len(curve) * FINER) / FINER
    steps = np.append(curve, 2 * curve[-1] - curve[-2])
    return np.asarray(np.interp(index, np.arange(len(steps)), steps))


def _coarser(wave: Audio, size: int) -> Audio:
    """The wave with so many samples, without overtones that would fold back."""
    found = np.fft.rfft(wave)[: size // 2 + 1]
    places = np.arange(len(found)) / (size / 2)
    edge = synth.HIGHEST / RATE * 2
    way = np.clip((places - edge) / (1 - edge), 0, 1)
    found *= 0.5 + 0.5 * np.cos(np.pi * way)
    return np.asarray(np.fft.irfft(found, size) * size / len(wave))

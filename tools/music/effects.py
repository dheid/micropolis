"""Checks that no stroke of the music sounds like a signal of the game.

uv run python tools/music/effects.py

A player who hears a tick must not think that the game wants something. So the short
sounds of the palette are compared with each sound effect: which frequencies are heard
when, whatever the level. ffmpeg reads the effects.
"""

import sys
from pathlib import Path

import numpy as np

import measure
import palette
from score import DRUM, Instrument
from synth import RATE, Audio

ROOT = Path(__file__).parents[2]
SOUNDS = ROOT / "micropolis-presentation-client/src/main/resources/sounds"
MOST_ALIKE = 0.5  # 1 is the same sound, 0 has nothing in common
BLOCK = RATE // 50
BLOCKS = 40  # 0.8 seconds, so that a long effect differs from a short stroke
EDGES = np.geomspace(100, 12_000, 22)  # Hz, thirds of an octave
BEGINNING = 0.05  # of the highest sample


def likeness(first: Audio, second: Audio) -> float:
    """How much two sounds have in common, from 0 to 1."""
    return float((_picture(first) * _picture(second)).sum())


def _picture(audio: Audio) -> Audio:
    """The strength of each band in each block, from where the sound begins."""
    mono = np.asarray(audio, np.float64).mean(1)
    level = np.abs(mono)
    begin = int(np.argmax(level > level.max() * BEGINNING))
    heard = mono[begin : begin + BLOCKS * BLOCK]
    heard = np.pad(heard, (0, BLOCKS * BLOCK - len(heard))).reshape(BLOCKS, BLOCK)
    power = np.abs(np.fft.rfft(heard * np.hanning(BLOCK), 2 * BLOCK, axis=1)) ** 2
    bands = np.digitize(np.fft.rfftfreq(2 * BLOCK, 1 / RATE), EDGES)
    picture = np.sqrt(
        np.stack([power[:, bands == n].sum(1) for n in range(1, len(EDGES))])
    )
    return np.asarray(picture / np.linalg.norm(picture))


def sounds() -> dict[str, Audio]:
    """One stroke of each part of the kit that could be taken for a signal."""
    return {
        part: track.sound.sound(DRUM, 0.2, 1)
        for part, track in palette.KIT.items()
        if not isinstance(track.sound, Instrument) and part != "kick"
    }


def main() -> int:
    """Prints the closest effect for each sound and returns the exit status."""
    effects = {
        path.stem: measure.samples(path) for path in sorted(SOUNDS.glob("*.wav"))
    }
    failed = False
    for part, audio in sounds().items():
        alike, name = max((likeness(audio, e), name) for name, e in effects.items())
        failed |= alike > MOST_ALIKE
        verdict = "FAILED: too close to" if alike > MOST_ALIKE else "closest to"
        print(f"{part:<8}{verdict} {name} ({alike:.2f}, at most {MOST_ALIKE})")
    return int(failed)


if __name__ == "__main__":
    sys.exit(main())

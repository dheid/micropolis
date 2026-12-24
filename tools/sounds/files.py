"""The files of the sounds: how ffmpeg writes them and how the game reads them.

A short sound is a WAV file of 16 bits, a loop or a longer sound an MP3 file. The game
cuts DELAY samples from the start of every MP3 file, which is what encoder and decoder
add to a file without a Xing header. A loop has a run-in and a run-out of EDGE samples
around it and is a whole number of them long, so that its end can be found.
"""

import contextlib
import tempfile
from collections.abc import Iterator
from pathlib import Path

import numpy as np

import measure
import programs
from sounds.synth import Audio

RATE = measure.RATE
SHORT = 2  # seconds, a longer sound becomes an MP3 file
DELAY = 1105  # samples, of an MP3 file without a Xing header
EDGE = 4800  # samples, 0.1 seconds
MP3 = (
    "-c:a",
    "libmp3lame",
    "-b:a",
    "192k",
    "-compression_level",
    0,
    "-write_xing",
    0,
    "-id3v2_version",
    0,
)
WAV = (
    "-af",
    "aresample=osf=s16:dither_method=triangular",
    "-c:a",
    "pcm_s16le",
    "-bitexact",
)


def is_mp3(audio: Audio, *, loop: bool) -> bool:
    """Whether a sound becomes an MP3 file."""
    return loop or len(audio) > SHORT * RATE


def padded(loop: Audio) -> Audio:
    """A loop with its run-in and run-out."""
    return np.concatenate([loop[-EDGE:], loop, loop[:EDGE]])


def played(decoded: Audio, path: Path, *, loop: bool) -> Audio:
    """What the game plays of a decoded file."""
    if path.suffix != ".mp3":
        return decoded
    if not loop:
        return decoded[DELAY:]
    size = (len(decoded) - DELAY - 2 * EDGE) // EDGE * EDGE
    return decoded[DELAY + EDGE :][:size]


def write(audio: Audio, folder: Path, stem: str, *, loop: bool) -> Path:
    """Writes the file of a sound at 48 kHz, mono or with a column for each ear."""
    if loop and len(audio) % EDGE:
        message = (
            f"{stem}: the loop lasts {len(audio) / RATE:.4f} s, but has to be whole "
            "tenths of a second, so that the game finds its end"
        )
        raise SystemExit(message)
    mp3 = is_mp3(audio, loop=loop)
    if mp3 and audio.ndim == 1:
        audio = np.stack([audio, audio], axis=1)
    if loop:
        audio = padded(audio)
    path = folder / f"{stem}{'.mp3' if mp3 else '.wav'}"
    folder.mkdir(parents=True, exist_ok=True)
    with _raw(audio) as (raw, options):
        source = ("ffmpeg", "-v", "error", "-y", *options, "-i", raw)
        programs.run(*source, *(MP3 if mp3 else WAV), path)
    return path


def heard(path: Path, channels: int, *, loop: bool) -> Audio:
    """The sound of a file as the game plays it, with a column for each ear."""
    found = played(measure.samples(path, channels=channels), path, loop=loop)
    return found if channels > 1 else np.repeat(found, 2, axis=1)


def leveled(audio: Audio, loudness: float) -> Audio:
    """The sound at the loudness of its loudest 400 ms, with its highest peaks limited.

    The gain is constant, so only the limiter changes the course of the sound.
    """
    channels = 1 if audio.ndim == 1 else audio.shape[1]
    with _raw(audio) as (raw, options):
        gain = loudness - measure.momentary(raw, *options)[0]
        filters = f"{measure.HIGHPASS},volume={gain:.2f}dB,{measure.LIMITER}"
        command = ("ffmpeg", "-v", "error", *options, "-i", raw, "-af", filters)
        output = ("-f", "f32le", "-ac", channels, "-ar", RATE, "-")
        found = np.frombuffer(programs.run(*command, *output).stdout, np.float32)
    return found if audio.ndim == 1 else found.reshape(-1, channels)


@contextlib.contextmanager
def _raw(audio: Audio) -> Iterator[tuple[Path, tuple[object, ...]]]:
    """A file of the unrounded samples for ffmpeg, and how to read it."""
    with tempfile.TemporaryDirectory() as folder:
        raw = Path(folder) / "audio.f32"
        audio.astype(np.float32).tofile(raw)
        channels = 1 if audio.ndim == 1 else audio.shape[1]
        yield raw, ("-f", "f32le", "-ar", RATE, "-ac", channels)

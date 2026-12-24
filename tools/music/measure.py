"""Measurements of sound files, which the music and the sound effects share.

ffmpeg reads the files and measures their loudness.
"""

import re
from pathlib import Path
from typing import Any

import numpy as np
import numpy.typing as npt

import programs

Audio = npt.NDArray[np.floating[Any]]
Spectrum = tuple[
    npt.NDArray[np.float64], npt.NDArray[np.float64], npt.NDArray[np.float64]
]

RATE = 48_000
MAX_PEAK = -1  # dBTP, of the encoded file, because encoding raises peaks
MAX_MONO_LOSS = 3  # dB, for the whole mix and for the bass alone
BASS = 200  # Hz
HIGHPASS = "highpass=f=25"  # of ffmpeg: offsets and what lies below 20 Hz go
# of ffmpeg: only the highest peaks are limited, at four times the sample rate
LIMITER = (
    "aresample=192000,"
    f"alimiter=limit=0.82:attack=3:release=80:level=disabled:latency=1,aresample={RATE}"
)
PADDING = 0.4  # seconds of silence around a file, so that every window hears it


def loudness(path: object, *options: object) -> tuple[float, float]:
    """Integrated loudness in LUFS and true peak in dBTP."""
    summary = _summary(_report(path, "ebur128=peak=true", options))
    return _value(summary, "I"), _value(summary, "Peak")


def momentary(path: Path, *options: object) -> tuple[float, float]:
    """The loudness of the loudest 400 ms in LUFS and the true peak in dBTP.

    A mono file counts as heard on both speakers, as the game plays it.
    """
    padding = round(PADDING * 1000)
    filters = (
        f"adelay={padding}:all=1,apad=pad_dur={PADDING},ebur128=peak=true:dualmono=true"
    )
    report = _report(path, filters, options)
    found = [float(value) for value in re.findall(r"M:\s*(-inf|-?[\d.]+)", report)]
    if not found:
        message = f"ffmpeg reported no momentary loudness:\n{report}"
        raise SystemExit(message)
    return max(found), _value(_summary(report), "Peak")


def _report(path: object, filters: str, options: tuple[object, ...]) -> str:
    return programs.output(
        "ffmpeg",
        "-hide_banner",
        "-nostats",
        *options,
        "-i",
        path,
        "-af",
        filters,
        "-f",
        "null",
        "-",
    )


def _summary(report: str) -> str:
    return report[report.rindex("Summary:") :]


def _value(summary: str, label: str) -> float:
    found = re.search(label + r":\s+(-?[\d.]+)", summary)
    if found is None:
        message = f"ffmpeg reported no {label}:\n{summary}"
        raise SystemExit(message)
    return float(found[1])


def samples(
    path: object, *options: object, channels: int = 2, rate: int = RATE
) -> Audio:
    """The samples of a sound file, one column for each channel."""
    command = [
        "ffmpeg",
        "-v",
        "error",
        *options,
        "-i",
        path,
        "-f",
        "f32le",
        "-ac",
        channels,
        "-ar",
        rate,
        "-",
    ]
    audio = programs.run(*command).stdout
    return np.frombuffer(audio, np.float32).reshape(-1, channels)


def decibels(
    power: float | np.floating[Any] | npt.NDArray[np.floating[Any]],
) -> npt.NDArray[np.float64] | np.float64:
    """The level of a power in decibels."""
    level: npt.NDArray[np.float64] | np.float64 = 10 * np.log10(power + 1e-20)
    return level


def mono_loss(audio: Audio) -> float:
    """By how many dB the mix gets quieter in mono."""
    return float(-decibels((audio.mean(1) ** 2).mean() / (audio**2).mean()))


def spectrum(audio: Audio, rate: int) -> Spectrum:
    """The frequencies and the power of the channels and their mix.

    The power is the mean of the two channels and that of their mono mix.
    """
    size = 1 << 16
    if len(audio) < size:
        audio = np.concatenate([audio, np.zeros((size - len(audio), 2), audio.dtype)])
    window = np.hanning(size)[:, None]
    stereo, mono = np.zeros(size // 2 + 1), np.zeros(size // 2 + 1)
    for start in range(0, len(audio) - size + 1, size // 2):
        block = np.fft.rfft(audio[start : start + size] * window, axis=0)
        stereo = stereo + (np.abs(block) ** 2).mean(1)
        mono = mono + np.abs(block.mean(1)) ** 2
    return np.fft.rfftfreq(size, 1 / rate), stereo, mono


def bass_mono_loss(audio: Audio, rate: int) -> float:
    """The same for the bass alone."""
    frequencies, stereo, mono = spectrum(audio, rate)
    low = frequencies < BASS
    return float(decibels(stereo[low].sum()) - decibels(mono[low].sum()))

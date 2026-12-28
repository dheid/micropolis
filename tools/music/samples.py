"""Measures the recordings of the instruments, so that they play evenly.

Every library sets its levels in its own way, leaves more or less silence before a note
and ends its notes at some time. Here each recording gets the level, the beginning and,
where the instrument holds its notes, the loop that the music needs.
"""

import functools
from pathlib import Path
from typing import NamedTuple

import numpy as np
from pedalboard.io import AudioFile

import filters
import studio
from measure import Audio
from sfz import Opcodes, Source

LEVEL = -20.0  # dB, of every recording at the highest velocity
HEARD = 0.3  # seconds whose mean is the level of a recording
STRIKE = 0.8  # seconds after the beginning in which the level is measured
BEFORE = 0.004  # seconds that are kept before the beginning
STEP = 0.002  # seconds between two places of the search for the beginning
LOOP = (0.35, 0.8)  # the shares of a recording between which it is repeated
CROSSFADE = 0.45  # share of the loop in which its end fades into its beginning
SEARCH = 0.1  # share of the recording in which the end of the loop is searched
COMPARED = 0.06  # seconds that are alike at both ends of a loop
TONE = (0.1, 0.9)  # seconds after the beginning in which the pitch is measured
FARTHEST = 40  # cents that a recording can be out of tune
LONGEST = 0.06  # seconds, of the periods that measure a pitch
FINER = 8  # values between two samples


class Recording(NamedTuple):
    """What a file holds, in samples of its own rate."""

    level: float  # dB
    start: int
    loop: tuple[int, int]
    fade: float  # seconds
    balance: float  # dB, how much louder the right side is


def _read(path: Path, offset: int) -> tuple[Audio, int]:
    with AudioFile(str(path)) as file:
        audio = file.read(file.frames)[:, offset:].T.astype(np.float64)
        return audio, int(file.samplerate)


@functools.cache
def measured(path: Path, offset: int, silent: int) -> Recording:
    """The level, the beginning and the best loop of a file from a sample on."""
    audio, rate = _read(path, offset)
    start = _beginning(audio, rate, silent)
    strike = audio[start : start + round(STRIKE * rate)]
    sides = filters.shaped(strike, studio.ear, rate) ** 2
    power = sides.mean(1)
    size = min(round(HEARD * rate), len(power))
    total = np.concatenate([[0], np.cumsum(power)])
    loudest = (total[size:] - total[:-size]).max() / size
    loop = _loop(audio.mean(1), rate)
    return Recording(
        level=_decibels(loudest),
        start=offset + start,
        loop=(offset + loop[0], offset + loop[1]),
        fade=CROSSFADE * (loop[1] - loop[0]) / rate,
        balance=_decibels(sides[:, -1].mean()) - _decibels(sides[:, 0].mean()),
    )


def _beginning(audio: Audio, rate: int, silent: int) -> int:
    """The sample shortly before the recording gets loud."""
    step = round(STEP * rate)
    count = len(audio) // step
    if not count:
        return 0
    peaks = np.abs(audio[: count * step]).reshape(count, -1).max(1)
    first = int(np.argmax(peaks > peaks.max() * 10 ** (-silent / 20)))
    return max(0, first * step - round(BEFORE * rate))


def _loop(audio: Audio, rate: int) -> tuple[int, int]:
    """Two places that sound alike, so that the way back is not heard."""
    size = round(COMPARED * rate)
    start = round(LOOP[0] * len(audio))
    first = round((LOOP[1] - SEARCH / 2) * len(audio))
    wanted = audio[start : start + size]
    region = audio[first : first + round(SEARCH * len(audio)) + size]
    if len(region) <= size:
        return 0, max(0, len(audio) - 1)
    alike = np.correlate(region, wanted, "valid")
    total = np.concatenate([[0], np.cumsum(region**2)])
    power = total[size:] - total[:-size]
    end = first + int(np.argmax(alike / np.sqrt(power + 1e-12)))
    return start, end


def _decibels(power: float | np.floating) -> float:
    return float(10 * np.log10(power + 1e-20))


@functools.cache
def detuned(path: Path, offset: int, key: int) -> int:
    """How many cents a recording is higher than its key.

    A tone is most like itself after each of its periods. The strength of its harmonics
    says less, because the body of a cello or of a singer swallows some of them.
    """
    audio, rate = _read(path, offset)
    tone = audio[round(TONE[0] * rate) : round(TONE[1] * rate)].mean(1)
    size = 1 << int(np.ceil(np.log2(2 * len(tone))))
    power = np.abs(np.fft.rfft(tone * np.hanning(len(tone)), size)) ** 2
    # filled up with zeros, so that the values lie closer together
    alike = np.fft.irfft(power, size * FINER)
    cents = np.arange(-FARTHEST, FARTHEST + 1)
    hertz = 440 * 2 ** ((key - 69) / 12) * 2 ** (cents / 1200)
    periods = np.arange(1, max(1, int(LONGEST * hertz[0])) + 1)
    places = np.rint(periods[:, None] / hertz * rate * FINER).astype(int)
    return int(cents[alike[places].sum(0).argmax()])


def evened(region: Opcodes, source: Source) -> Opcodes:
    """A region whose recording has the common level and begins at once."""
    if region["sample"].startswith("*"):
        return region | {"volume": f"{source.level:g}"}
    path, offset = Path(region["sample"]), int(region.get("offset", 0))
    found = measured(path, offset, source.silent)
    level = found.level
    changed = region | {"offset": str(found.start)}
    if found.balance and not source.wide:
        # the angle at which both sides are equally loud, from -45 to 45 degrees
        angle = np.degrees(np.arctan(10 ** (-found.balance / 20)))
        changed["pan"] = f"{(angle / 45 - 1) * 100:.1f}"
        # the pan makes the louder side quieter and so the recording
        difference = 10 ** (found.balance / 10)
        level += _decibels(4 * difference / (1 + difference) ** 2)
    changed["volume"] = f"{LEVEL - level + source.level:.2f}"
    if source.tuned:
        key = int(region["pitch_keycenter"])
        changed["tune"] = str(-detuned(path, found.start, key))
    if source.loop:
        changed |= {
            "loop_mode": "loop_continuous",
            "loop_start": str(found.loop[0]),
            "loop_end": str(found.loop[1]),
            "loop_crossfade": f"{found.fade:.3f}",
        }
    return changed

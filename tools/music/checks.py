"""What render.py measures in a piece and when it fails. All of it works on samples and notes, without Ardour."""

from typing import NamedTuple

import numpy as np

LOUDNESS = -17  # LUFS, leaves headroom for the sound effects of the game
LOUDNESS_TOLERANCE = 1
MAX_PEAK = -1  # dBTP, of the encoded file, because encoding raises peaks
MAX_MONO_LOSS = 3  # dB, for the whole mix and for the bass alone
BASS = 200  # Hz
EFFECTS = (1000, 4000)  # Hz, where the sound effects lie
SILENCE = -60  # dBFS
MAX_SILENCE = 2  # seconds inside a piece
END = 0.2  # seconds at the end that have to be silent, so that the reverb has rung out
PASSAGE = 8  # bars
MAX_RETURNS = 2  # of a passage, after it was heard for the first time
MAX_DEVIATION = 4  # dB, the good renders stayed below 2, one with a wrong instrument was above 20


class Measured(NamedTuple):
    seconds: float
    loudness: float  # LUFS
    peak: float  # dBTP
    mono_loss: float  # dB
    bass_mono_loss: float  # dB
    silence: float  # the longest inside, in seconds
    end_level: float  # dBFS
    passage: list  # the first bar of each time the most repeated passage is heard
    deviation: float  # dB, highest, between Ardour and FluidSynth


def failures(measured, seconds):
    """Why the piece fails; seconds is the shortest and longest length, or None for a short signal."""
    if seconds:
        shortest, longest = seconds
        if not shortest <= measured.seconds <= longest:
            yield f"lasts {clock(measured.seconds)} instead of {clock(shortest)} to {clock(longest)}"
        if len(measured.passage) > 1 + MAX_RETURNS:
            bars = ", ".join(map(str, measured.passage))
            yield f"the {PASSAGE} bars from bars {bars} are the same, a passage may return {MAX_RETURNS} times"
    if measured.silence > MAX_SILENCE:
        yield f"{measured.silence:.1f} s of silence inside, more than {MAX_SILENCE} s"
    if measured.end_level > SILENCE:
        yield f"still sounds at the end ({measured.end_level:.0f} dBFS), so the reverb is cut off"
    if abs(measured.loudness - LOUDNESS) > LOUDNESS_TOLERANCE:
        yield f"loudness {measured.loudness} LUFS instead of {LOUDNESS}"
    if measured.peak > MAX_PEAK:
        yield f"true peak {measured.peak} dBTP is above {MAX_PEAK}"
    if measured.mono_loss > MAX_MONO_LOSS:
        yield f"loses {measured.mono_loss:.1f} dB in mono"
    if measured.bass_mono_loss > MAX_MONO_LOSS:
        yield f"the range below {BASS} Hz loses {measured.bass_mono_loss:.1f} dB in mono"
    if measured.deviation > MAX_DEVIATION:
        yield "a part is missing or has a wrong instrument in the render of Ardour"


def clock(seconds):
    return f"{int(seconds) // 60}:{int(seconds) % 60:02d}"


def decibels(power):
    return 10 * np.log10(power + 1e-20)


def longest_silence(audio, rate):
    """In seconds, without the silence before the first and after the last sound."""
    size = rate // 20
    windows = audio[: len(audio) // size * size].reshape(-1, size, 2)
    sounding = np.flatnonzero(decibels((windows.astype(np.float64) ** 2).mean((1, 2))) > SILENCE)
    return float((np.diff(sounding).max(initial=1) - 1) * size / rate)


def end_level(audio, rate):
    return float(decibels((audio[-int(END * rate) :].astype(np.float64) ** 2).mean()))


def repeated_bars(written):
    """The first bar, counted from 1, of each time the most often heard passage of 8 bars comes, without overlaps.

    written: (part, beat, length, pitch) of every note as the script wrote it. Bars are the same only if every part plays
    the same notes, so another instrument or one other note is a variation.
    """
    last = max((int(beat // 4) for _, beat, _, _ in written), default=0)
    heard = {}
    for first in range(last - PASSAGE + 2):
        start = first * 4
        notes = tuple(
            sorted(
                (part, round(beat - start, 3), length, pitch)
                for part, beat, length, pitch in written
                if start <= beat < start + PASSAGE * 4
            )
        )
        times = heard.setdefault(notes, [])
        if notes and (not times or first + 1 - times[-1] >= PASSAGE):
            times.append(first + 1)
    return max(heard.values(), key=len, default=[])


def mono_loss(audio):
    return float(-decibels((audio.mean(1) ** 2).mean() / (audio**2).mean()))


def spectrum(audio, rate):
    """The frequencies, the mean power of the two channels and the power of their mono mix."""
    size = 1 << 16
    if len(audio) < size:
        audio = np.concatenate([audio, np.zeros((size - len(audio), 2), audio.dtype)])
    window = np.hanning(size)[:, None]
    stereo = mono = 0
    for start in range(0, len(audio) - size + 1, size // 2):
        block = np.fft.rfft(audio[start : start + size] * window, axis=0)
        stereo = stereo + (np.abs(block) ** 2).mean(1)
        mono = mono + np.abs(block.mean(1)) ** 2
    return np.fft.rfftfreq(size, 1 / rate), stereo, mono


def bass_mono_loss(audio, rate):
    frequencies, stereo, mono = spectrum(audio, rate)
    low = frequencies < BASS
    return float(decibels(stereo[low].sum()) - decibels(mono[low].sum()))


def shares(audio, rate):
    """The shares of the energy in the range of the sound effects and above it."""
    frequencies, stereo, _ = spectrum(audio, rate)
    total = stereo.sum() + 1e-20
    low, high = EFFECTS
    return (
        float(stereo[(frequencies >= low) & (frequencies < high)].sum() / total),
        float(stereo[frequencies >= high].sum() / total),
    )


def loudest_section(audio, rate, spans):
    """The level in dBFS and the name of the loudest of the spans (name, start, end in seconds)."""
    levels = []
    for name, start, end in spans:
        part = audio[int(start * rate) : int(end * rate)].astype(np.float64)
        if len(part):
            levels.append((float(decibels((part**2).mean())), name))
    return max(levels, default=(float(decibels(0)), "-"))


def deviation(ardour, direct, rate):
    """By how many dB the spectra differ, for a window of two seconds in every four (one window for a short signal).

    A wrong instrument shows in no other check: Ardour loses the program of a part or leaves the part out.
    """
    length = min(len(ardour), len(direct))
    size = min(2 * rate, length)
    frequencies = np.fft.rfftfreq(size, 1 / rate)
    edges = [80 * 2 ** (third / 3) for third in range(22)]
    window = np.hanning(size)

    def bands(audio, start):
        power = np.abs(np.fft.rfft(audio[start : start + size].mean(1) * window)) ** 2
        sums = [power[(frequencies >= a) & (frequencies < b)].sum() for a, b in zip(edges, edges[1:])]
        return 10 * np.log10(np.array(sums) + 1e-9)

    result = []
    for start in range(size, length - 4 * size, 2 * size) or [0]:
        first, second = bands(ardour, start), bands(direct, start)
        audible = second > second.max() - 35
        result.append(float(np.std((first - second)[audible])))
    return result

"""What render.py measures in a sound and when it fails.

A sound is judged as the game plays it: at 48 kHz, an MP3 file without its delay. The
limits of the families are in families.py, the others here.
"""

import itertools
from collections.abc import Iterator, Mapping
from pathlib import Path
from typing import Any, NamedTuple

import numpy as np

import measure as shared
from sounds.families import Family
from sounds.synth import Audio

RATE = shared.RATE
TOLERANCE = 1  # LU, around the loudness of the family
CLICK = -40  # dBFS, a louder first or last sample is heard as a click
ONSET = 0.01  # seconds until a sound has to be heard
HEARD = -30  # dB below the peak, from where a sound counts as heard
HARSH = 8000  # Hz, more than MOST_HARSH of the energy above it hurts
MOST_HARSH = 0.35
HIGHS = 11_500  # Hz, above the highest note that the classic sounds have
LEAST_HIGHS = -60  # dB, share of the energy above HIGHS
ORDINARY = 99.9  # percentile of the steps from sample to sample
SEAM = 0.1  # seconds whose level is compared on both sides of the seam
SEAM_STEP = 3  # dB, which the level may change there
HEADER = 200  # bytes of an MP3 file in which the header with the delay stands
VARIANT_SPREAD = 1  # dB of loudness between the variants of a sound
VARIANT_DIFFERENCE = 1  # dB, below this two variants sound alike
AUDIBLE = 30  # dB below the loudest, what counts when two variants are compared
FRAME = 0.01  # seconds of the loudness curve of a variant
MOST_FILE = 1_000_000  # bytes of one file
MOST_SET = 30_000_000  # bytes of all files of the modern set
ONE_PLACE = -40  # dB, by which the ears differ less in a sound from one place
SAME = -60  # dB below the sound, a difference that nobody hears


class Measured(NamedTuple):
    """What was measured in a rendered sound."""

    seconds: float
    loudness: float  # LUFS
    peak: float  # dBTP
    onset: float  # seconds until it is heard
    start_level: float  # dBFS, of the first sample
    end_level: float  # dBFS, of the last one
    mono_loss: float  # dB
    bass_mono_loss: float  # dB
    harsh: float  # share of the energy above 8 kHz
    highs: float  # dB, share of the energy above 11.5 kHz
    seam_jump: float  # of a loop, as a multiple of the steps between its samples
    seam_step: float  # dB, between the levels before and after the seam
    size: int  # bytes
    xing: bool  # an MP3 file with a header that names its delay
    side: float  # dB, what differs between the ears, beside what they share


def measure(
    heard: Audio, level: tuple[float, float], path: Path, *, loop: bool
) -> Measured:
    """What can be said about a sound as the game plays it, at 48 kHz in stereo.

    level is its loudness and true peak, as ffmpeg found them in the file at path.
    """
    loudness, peak = level
    size = np.abs(heard).max(axis=1)
    loud = np.flatnonzero(size > size.max() * 10 ** (HEARD / 20))
    # the spectrum of short sounds is measured with silence around, or its window
    # would hide their beginning
    silence = np.zeros((RATE, 2))
    padded = np.concatenate([silence, heard, silence])
    shared_power = (heard.mean(axis=1) ** 2).sum() + 1e-20
    differing = ((heard[:, 0] - heard[:, 1]) ** 2).sum() / 4
    jump, step = _seam(heard) if loop else (0.0, 0.0)
    with path.open("rb") as file:
        head = file.read(HEADER)
    return Measured(
        seconds=len(heard) / RATE,
        loudness=loudness,
        peak=peak,
        onset=float(loud[0] / RATE) if len(loud) else len(heard) / RATE,
        start_level=_decibels(size[0] ** 2),
        end_level=_decibels(size[-1] ** 2),
        mono_loss=shared.mono_loss(heard),
        bass_mono_loss=shared.bass_mono_loss(padded, RATE),
        harsh=_share(heard, HARSH),
        highs=_decibels(_share(heard, HIGHS)),
        seam_jump=jump,
        seam_step=step,
        size=path.stat().st_size,
        xing=path.suffix == ".mp3" and (b"Xing" in head or b"Info" in head),
        side=_decibels(differing / shared_power),
    )


def _decibels(power: float | np.floating[Any]) -> float:
    return float(shared.decibels(power))


def _share(audio: Audio, above: float) -> float:
    power = (np.abs(np.fft.rfft(audio, axis=0)) ** 2).sum(axis=1)
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    return float(power[frequencies > above].sum() / (power.sum() + 1e-20))


def _seam(loop: Audio) -> tuple[float, float]:
    """How far a loop jumps from its end to its start, and its change of level."""
    ordinary = np.percentile(np.abs(np.diff(loop, axis=0)), ORDINARY, axis=0)
    jump = (np.abs(loop[0] - loop[-1]) / (ordinary + 1e-12)).max()
    window = round(SEAM * RATE)
    before, after = (
        _decibels((part**2).mean()) for part in (loop[-window:], loop[:window])
    )
    return float(jump), abs(after - before)


def failures(
    measured: Measured, family: Family, *, muffled: bool = False
) -> Iterator[str]:
    """Why the sound fails.

    A muffled one comes from so far away that it may have no highs (Effect.muffled).
    """
    yield from _length_failures(measured, family)
    yield from _level_failures(measured, family)
    yield from _spectrum_failures(measured, muffled=muffled)
    yield from (
        _loop_failures(measured) if family.loop else _end_failures(measured, family)
    )
    yield from _file_failures(measured)


def _length_failures(measured: Measured, family: Family) -> Iterator[str]:
    length = f"lasts {measured.seconds:.1f} s"
    if measured.seconds > family.longest:
        yield f"{length}, longer than {family.longest} s"
    if measured.seconds < family.shortest:
        yield f"{length}, shorter than {family.shortest} s"


def _level_failures(measured: Measured, family: Family) -> Iterator[str]:
    if abs(measured.loudness - family.loudness) > TOLERANCE:
        yield (
            f"loudness {measured.loudness:.1f} LUFS instead of {family.loudness} "
            f"for a sound of the family {family.name}"
        )
    if measured.peak > shared.MAX_PEAK:
        yield f"true peak {measured.peak} dBTP is above {shared.MAX_PEAK}"
    if family.mono and measured.side > ONE_PLACE:
        yield (
            f"a sound of the family {family.name} comes from one place, but the ears "
            f"differ ({measured.side:.0f} dB); make it mono"
        )
    if measured.mono_loss > shared.MAX_MONO_LOSS:
        yield f"loses {measured.mono_loss:.1f} dB in mono"
    if measured.bass_mono_loss > shared.MAX_MONO_LOSS:
        loss = measured.bass_mono_loss
        yield f"the range below {shared.BASS} Hz loses {loss:.1f} dB in mono"


def _spectrum_failures(measured: Measured, *, muffled: bool) -> Iterator[str]:
    if measured.harsh > MOST_HARSH:
        yield (
            f"{measured.harsh:.0%} of its energy lies above {HARSH // 1000} kHz, more "
            f"than {MOST_HARSH:.0%}, which hurts"
        )
    if measured.highs < LEAST_HIGHS and not muffled:
        yield (
            f"its highs end below {HIGHS / 1000} kHz, as in the classic sounds "
            f"({measured.highs:.0f} dB above)"
        )


def _end_failures(measured: Measured, family: Family) -> Iterator[str]:
    if measured.onset > ONSET and not family.swells:
        yield (
            f"begins after {measured.onset * 1000:.0f} ms, later than "
            f"{ONSET * 1000:.0f} ms, so it does not answer the hand"
        )
    if measured.start_level > CLICK:
        level = f"{measured.start_level:.0f} dBFS"
        yield f"starts with a click, the first sample is at {level}"
    if measured.end_level > CLICK:
        level = f"{measured.end_level:.0f} dBFS"
        yield f"ends with a click, the last sample is at {level}"


def _loop_failures(measured: Measured) -> Iterator[str]:
    if measured.seam_jump > 1:
        yield (
            f"the loop jumps at the seam, {measured.seam_jump:.1f} times as far as "
            "between neighbouring samples"
        )
    if measured.seam_step > SEAM_STEP:
        step = f"{measured.seam_step:.1f} dB"
        yield f"the level changes by {step} at the seam of the loop"


def _file_failures(measured: Measured) -> Iterator[str]:
    if measured.size > MOST_FILE:
        yield f"has {measured.size / 1e6:.1f} MB, more than {MOST_FILE / 1e6:.1f} MB"
    if measured.xing:
        yield (
            "has a Xing header, so the game would cut 1105 samples that are not the "
            "delay; encode it with -write_xing 0"
        )


def variant_failures(takes: Mapping[str, tuple[Audio, float]]) -> Iterator[str]:
    """Why the variants of a sound fail; takes: name to sound and loudness."""
    levels = [loudness for _, loudness in takes.values()]
    spread = max(levels) - min(levels)
    if spread > VARIANT_SPREAD:
        yield (
            f"the variants differ by {spread:.1f} dB in loudness, more than "
            f"{VARIANT_SPREAD} dB"
        )
    for (first, (one, _)), (second, (other, _)) in itertools.combinations(
        takes.items(), 2
    ):
        apart = _apart(one, other)
        if apart < VARIANT_DIFFERENCE:
            yield f"{first} and {second} sound alike ({apart:.1f} dB apart)"


def _apart(one: Audio, other: Audio) -> float:
    """By how many dB two sounds differ on average, in their colour or their course.

    Both are taken at the same level, because another level makes no other sound.
    """
    size = max(len(one), len(other))
    first, second = (_mono(sound, size) for sound in (one, other))
    return max(
        _mean_difference(_bands(first), _bands(second)),
        _mean_difference(_course(first), _course(second)),
    )


def _mono(sound: Audio, size: int) -> Audio:
    mono = sound if sound.ndim == 1 else sound.mean(axis=1)
    mono = np.pad(mono, (0, size - len(mono)))
    return np.asarray(mono / (np.sqrt((mono**2).mean()) + 1e-20))


def _bands(sound: Audio) -> Audio:
    """The power of each third of an octave."""
    power = np.abs(np.fft.rfft(sound)) ** 2
    frequencies = np.fft.rfftfreq(len(sound), 1 / RATE)
    edges = 60 * 2 ** (np.arange(26) / 3)
    return np.array(
        [
            power[(frequencies >= low) & (frequencies < high)].sum()
            for low, high in itertools.pairwise(edges)
        ]
    )


def _course(sound: Audio) -> Audio:
    """The power of each moment."""
    frame = round(FRAME * RATE)
    frames = sound[: len(sound) // frame * frame].reshape(-1, frame)
    return np.asarray((frames**2).sum(axis=1))


def _mean_difference(one: Audio, other: Audio) -> float:
    levels = np.stack([shared.decibels(one), shared.decibels(other)])
    floor = levels.max() - AUDIBLE
    audible = (levels > floor).any(axis=0)
    first, second = np.maximum(levels, floor)
    return float(np.abs(first - second)[audible].mean())


def set_failures(size: int) -> Iterator[str]:
    """Why all files together fail."""
    if size > MOST_SET:
        yield (
            f"the files of the modern set have {size / 1e6:.1f} MB, more than "
            f"{MOST_SET / 1e6:.0f} MB; drop variants or shorten loops"
        )


def difference_failures(shipped: Audio, made: Audio) -> Iterator[str]:
    """Why a shipped file is not what its script makes."""
    if len(shipped) != len(made):
        yield (
            f"lasts {len(shipped) / RATE:.3f} s, but its script makes "
            f"{len(made) / RATE:.3f} s"
        )
        return
    difference = _decibels(((shipped - made) ** 2).mean()) - _decibels(
        (shipped**2).mean()
    )
    if difference > SAME:
        yield (
            "differs audibly from what its script makes, the difference is only "
            f"{-difference:.0f} dB below the sound"
        )

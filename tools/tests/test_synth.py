"""The digital sounds: in tune, always the same, and no brighter than they say."""

import itertools

import numpy as np
import pytest

import synth
from synth import RATE, Audio, Sound

# A changed formula in synth.py changes approved pieces without changing their notes or
# settings, so the sounds are pinned here: the levels in dB below 250 Hz, up to 1 kHz,
# up to 4 kHz and above, of a G4 of half a second. Change them only with a new approval.
EDGES = (0, 250, 1000, 4000, 24000)
TOLERANCE = 0.2  # dB, because numpy rounds differently on other processors
QUIET = -60  # dB, below which a level says nothing


def levels(audio: Audio) -> list[float]:
    power = (np.abs(np.fft.rfft(audio, axis=0)) ** 2).sum(1) / RATE
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    return [
        max(QUIET, round(float(10 * np.log10(power[inside].sum() + 1e-12)), 1))
        for low, high in itertools.pairwise(EDGES)
        for inside in [(frequencies >= low) & (frequencies < high)]
    ]


def strongest(audio: Audio) -> float:
    """The loudest frequency in Hz."""
    size = 1 << 18
    return float(np.abs(np.fft.rfft(audio.sum(1), size)).argmax() * RATE / size)


PULSE = synth.Timbre(
    width=0.3,
    voices=(-9, 0, 9),
    spread=0.5,
    cutoff=2600,
    sweep=1.6,
    resonance=0.5,
    vibrato=14,
    body=0.5,
)
SOUNDS: dict[str, tuple[Sound, list[float]]] = {
    "tone": (synth.Timbre(), [-9.2, 37.7, 31.1, 17.4]),
    "pulse": (PULSE, [-3.2, 41.6, 32.7, 21.7]),
    "bell": (synth.Chime(), [-26.7, 36.7, 30.4, -1.9]),
    "kick": (synth.Kick(), [31.6, 18.5, -0.1, -9.4]),
    "snare": (synth.Snare(), [15.7, 17.9, 8.5, 11.3]),
    "clap": (synth.Clap(), [-23.0, 2.3, 13.5, 12.6]),
    "hat": (synth.Hat(), [-40.4, -35.3, -10.5, 6.9]),
    "crash": (synth.Crash(), [-23.8, -5.2, 20.0, 28.2]),
    "boom": (synth.Boom(), [38.8, 16.4, 5.5, -3.0]),
    "tom": (synth.Tom(), [-2.3, 27.2, -2.7, -10.6]),
    "relay": (synth.Relay(), [-23.2, -7.5, 7.5, -5.9]),
    "steam": (synth.Steam(), [-22.2, 2.7, 11.4, 7.9]),
    "press": (synth.Press(), [27.2, 2.5, -4.0, -17.2]),
    "hum": (synth.Transformer(), [-46.8, 39.2, 28.6, -60]),
    "riser": (synth.Riser(), [-18.5, 4.2, 13.7, 18.1]),
}


@pytest.mark.parametrize("name", SOUNDS)
def test_sounds_as_approved(name: str) -> None:
    sound, expected = SOUNDS[name]
    assert levels(sound.sound(67, 0.5, 1)) == pytest.approx(expected, abs=TOLERANCE)


@pytest.mark.parametrize("sound", [synth.Timbre(), synth.Chime()], ids=["tone", "bell"])
def test_plays_the_pitch_that_is_written(sound: Sound) -> None:
    assert strongest(sound.sound(69, 0.8, 1)) == pytest.approx(440, rel=0.002)


def test_plays_no_overtone_above_the_highest() -> None:
    """Overtones above half the sample rate would come back as wrong notes."""
    audio = synth.Timbre(cutoff=20_000).sound(100, 0.5, 1)
    spectrum = np.abs(np.fft.rfft(audio[:, 0]))
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    above = spectrum[frequencies > synth.HIGHEST + 500].max()
    assert above < spectrum.max() * 1e-3


def test_opens_the_filter() -> None:
    closed, opened = (
        levels(synth.Timbre(cutoff=600).sound(55, 0.5, opening))[2]
        for opening in (1, 3)
    )
    assert opened > closed + 6


def test_ends_a_tone_in_silence() -> None:
    assert np.abs(synth.Timbre().sound(60, 0.3, 1)[-20:]).max() < 1e-3


def test_plays_a_riser_as_long_as_it_is_written() -> None:
    assert len(synth.Riser().sound(60, 2, 1)) == 2 * RATE


def test_makes_the_same_noise_each_time() -> None:
    first, second = (synth.Clap().sound(60, 0.1, 1) for _ in range(2))
    assert np.array_equal(first, second)


def test_cuts_what_lies_outside_a_band() -> None:
    t = np.arange(RATE) / RATE
    low, high = np.sin(2 * np.pi * 100 * t), np.sin(2 * np.pi * 5000 * t)
    left = synth.band(low + high, 1000, 20_000)
    assert np.sqrt((left**2).mean() * 2) == pytest.approx(1, abs=0.05)


@pytest.mark.parametrize("voices", [(0,), (-12, 0, 12)])
def test_makes_a_steady_tone_like_one_that_hardly_wanders(
    voices: tuple[float, ...],
) -> None:
    steady = synth.Timbre(voices=voices, sweep=2, resonance=0.5, width=0.3)
    wandering = steady._replace(vibrato=1e-9)
    assert steady.sound(50, 0.7, 1) == pytest.approx(
        wandering.sound(50, 0.7, 1), abs=1e-6
    )

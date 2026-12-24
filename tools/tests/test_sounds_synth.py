"""The building blocks of the sound effects."""

import numpy as np
import pytest

from sounds import synth
from sounds.synth import RATE, Audio, Grain, Layer

SECOND = np.full(RATE, 440.0)


def strongest(audio: Audio) -> float:
    size = 1 << 20
    mono = audio if audio.ndim == 1 else audio.sum(1)
    return float(np.abs(np.fft.rfft(mono, size)).argmax() * RATE / size)


def share_above(audio: Audio, hertz: float) -> float:
    power = np.abs(np.fft.rfft(audio, axis=0)) ** 2
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    return float(power[frequencies > hertz].sum() / (power.sum() + 1e-20))


def test_plays_a_sine_at_its_pitch() -> None:
    assert strongest(synth.tone(SECOND)) == pytest.approx(440, abs=1)


@pytest.mark.parametrize("shape", ["saw", "square"])
def test_gives_a_bright_wave_overtones(shape: str) -> None:
    assert share_above(synth.tone(SECOND, shape), 1000) > 0.01


def test_plays_no_overtone_above_hearing() -> None:
    assert share_above(synth.tone(SECOND * 8, "saw"), 20_000) < 1e-6


def test_keeps_noise_in_its_band() -> None:
    assert share_above(synth.noise(1, 3, 100, 1000), 4000) < 0.01


def test_tilts_noise_towards_the_low_notes() -> None:
    white, brown = (synth.colored(1, 3, tilt) for tilt in (0, -6))
    assert share_above(brown, 2000) < share_above(white, 2000) / 50


def test_makes_the_same_noise_from_the_same_seed() -> None:
    assert np.array_equal(synth.colored(0.1, 3, -3), synth.colored(0.1, 3, -3))


def test_draws_an_envelope_through_its_points() -> None:
    found = synth.envelope(1, (0, 0), (0.5, 1), (1, 0))
    assert found[[0, RATE // 4, RATE // 2]] == pytest.approx([0, 0.5, 1])


@pytest.mark.parametrize(("mode", "hertz"), [("low", 8000), ("high", 100)])
def test_filters_what_lies_beyond_the_cutoff(mode: str, hertz: float) -> None:
    audio = synth.tone(np.full(RATE // 10, hertz))
    found = synth.swept(audio, 1000, 0.7, mode)
    assert np.sqrt((found[RATE // 100 :] ** 2).mean()) < 0.05


def test_passes_a_band_at_the_cutoff() -> None:
    audio = synth.tone(np.full(RATE // 10, 1000.0))
    found = synth.swept(audio, 1000, 2, "band")
    assert np.abs(found[RATE // 20 :]).max() > 0.5


def test_moves_the_colour_of_a_noise() -> None:
    def opening(frequencies: Audio, seconds: Audio) -> Audio:
        return np.where(frequencies > 1000, seconds > 0.5, 1.0)

    found = synth.shaded(synth.noise(1, 3, 100, 10_000), opening)
    first, last = found[: RATE * 2 // 5], found[RATE * 3 // 5 :]
    assert share_above(first, 1500) < share_above(last, 1500) / 500


def test_leaves_a_sound_without_shade_as_it_is() -> None:
    audio = synth.noise(0.2, 3, 100, 10_000)
    found = synth.shaded(audio, lambda _frequencies, _seconds: np.ones(1))
    assert found == pytest.approx(audio, abs=1e-9)


def test_saturates_without_exceeding_full_scale() -> None:
    found = synth.saturate(synth.tone(SECOND), 4)
    assert np.abs(found).max() == pytest.approx(1, abs=0.001)


def test_adds_the_third_harmonic_when_it_saturates() -> None:
    found = synth.saturate(synth.tone(SECOND), 4)
    assert np.abs(np.fft.rfft(found))[1320] > RATE / 20


def test_puts_a_layer_at_its_start_and_level() -> None:
    found = synth.layered(Layer(np.ones(10), start=0.01, level=-20))
    assert (len(found), found[RATE // 100 - 1], round(float(found[-1]), 3)) == (
        RATE // 100 + 10,
        0,
        0.1,
    )


def test_makes_a_stereo_sound_of_a_layer_at_a_side() -> None:
    found = synth.layered(Layer(np.ones(10)), Layer(np.ones(10), side=1))
    assert found[0, 1] > found[0, 0]


def test_shortens_a_loop_by_the_overlap() -> None:
    assert len(synth.looped(synth.noise(1, 3, 100, 1000), 0.25)) == RATE * 3 // 4


def test_joins_the_end_of_a_loop_to_its_start() -> None:
    audio = synth.colored(1, 3, -6)
    found = synth.looped(audio, 0.25)
    assert abs(found[0] - found[-1]) <= np.abs(np.diff(audio)).max()


def test_keeps_the_level_across_the_seam_of_a_loop() -> None:
    found = synth.looped(synth.noise(2, 3, 500, 5000), 0.5)
    window = RATE // 4
    levels = [np.sqrt((part**2).mean()) for part in (found[:window], found[-window:])]
    assert levels[0] == pytest.approx(levels[1], rel=0.15)


def test_scatters_as_many_bursts_as_told() -> None:
    found = synth.grains(1, 3, Grain(20, 1000, 8000, 0.001))
    loud = np.abs(found) > 0.01
    starts = np.flatnonzero(loud[1:] & ~loud[:-1])
    assert len(starts[np.diff(starts, prepend=-RATE) > RATE // 200]) == pytest.approx(
        20, abs=5
    )


def test_scatters_the_same_bursts_from_the_same_seed() -> None:
    grain = Grain(20, 1000, 8000, 0.001)
    assert np.array_equal(synth.grains(0.2, 3, grain), synth.grains(0.2, 3, grain))


def test_brings_a_sound_to_full_scale() -> None:
    assert np.abs(synth.normalized(np.array([0.1, -0.5]))).max() == 1

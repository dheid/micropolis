"""Things that are struck or plucked."""

import numpy as np
import pytest

from sounds import bodies
from sounds.synth import RATE, Audio


def strongest(audio: Audio) -> float:
    size = 1 << 20
    return float(np.abs(np.fft.rfft(audio, size)).argmax() * RATE / size)


def late_share(audio: Audio) -> float:
    late = audio[len(audio) // 2 :]
    return float((late**2).sum() / ((audio**2).sum() + 1e-20))


@pytest.mark.parametrize(
    "body",
    [bodies.WOOD, bodies.TIN, bodies.STEEL, bodies.GLASS, bodies.TINE],
    ids=["wood", "tin", "steel", "glass", "tine"],
)
def test_sounds_at_the_pitch_of_its_first_partial(body: bodies.Body) -> None:
    found = bodies.struck(body, 440, 0.4, 1)
    assert strongest(found) == pytest.approx(440, rel=0.02)


def band(audio: Audio, low: float, high: float) -> Audio:
    # with silence behind it, or the beginning would come back at the end
    size = 2 * len(audio)
    spectrum = np.fft.rfft(audio, size)
    frequencies = np.fft.rfftfreq(size, 1 / RATE)
    spectrum[(frequencies < low) | (frequencies > high)] = 0
    return np.fft.irfft(spectrum, size)[: len(audio)]


def test_lets_steel_ring_longer_than_tin_and_tin_longer_than_wood() -> None:
    wood, tin, steel = (
        late_share(bodies.struck(body, 440, 0.4, 1))
        for body in (bodies.WOOD, bodies.TIN, bodies.STEEL)
    )
    assert steel > 3 * tin > 9 * wood


def test_lets_the_high_partials_die_away_first() -> None:
    found = bodies.struck(bodies.WOOD, 440, 0.2, 1)
    low, high = (band(found, *edges) for edges in ((300, 600), (2000, 9000)))
    assert late_share(high) < late_share(low) / 10


def test_makes_a_hard_beater_brighter_than_a_soft_one() -> None:
    hard, soft = (
        bodies.struck(bodies.STEEL, 440, 0.2, 1, beater)
        for beater in (bodies.HAMMER, bodies.FELT)
    )
    bright = [(band(found, 2000, 20_000) ** 2).sum() for found in (hard, soft)]
    assert bright[0] > 10 * bright[1]


def test_lets_dented_tin_beat() -> None:
    found = bodies.struck(bodies.TIN, 440, 0.4, 1)
    spectrum = np.abs(np.fft.rfft(found * np.hanning(len(found)), 1 << 20))
    near = spectrum[int(420 * (1 << 20) / RATE) : int(460 * (1 << 20) / RATE)]
    peaks = (near[1:-1] > near[:-2]) & (near[1:-1] > near[2:])
    assert (near[1:-1][peaks] > near.max() / 5).sum() == 2


def test_strikes_another_variant_from_another_seed() -> None:
    first, second = (bodies.struck(bodies.WOOD, 440, 0.1, seed) for seed in (1, 2))
    assert not np.array_equal(first, second)


def test_begins_a_stroke_at_once() -> None:
    found = bodies.struck(bodies.WOOD, 440, 0.1, 1)
    assert np.abs(found[: RATE // 500]).max() > 0.3


def test_plucks_a_string_at_its_pitch() -> None:
    found = bodies.plucked(220, 0.5, 1)
    spectrum = np.abs(np.fft.rfft(found, 1 << 20))
    near = slice(int(180 * (1 << 20) / RATE), int(260 * (1 << 20) / RATE))
    assert (spectrum[near].argmax() + near.start) * RATE / (1 << 20) == pytest.approx(
        220, rel=0.01
    )


def test_lets_a_plucked_string_die_away() -> None:
    assert late_share(bodies.plucked(220, 1, 1)) < 0.2


def test_ends_a_stroke_that_is_cut_short_without_a_step() -> None:
    found = np.abs(bodies.struck(bodies.STEEL, 440, 0.05, 1))
    assert found[-RATE // 2000 :].max() < 0.02

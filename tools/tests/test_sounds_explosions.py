"""Explosions: a crack, a round body, falling rubble and a tail, in this order."""

from collections.abc import Callable

import numpy as np
import pytest

from sounds.effects import explosions
from sounds.synth import RATE, Audio

BOTH = [
    pytest.param(make, number, id=f"{make.__name__}-{number}")
    for make in (explosions.small, explosions.large)
    for number in (1, 2)
]
Make = Callable[[int], Audio]


def levels(audio: Audio, step: float = 0.05) -> Audio:
    """In dB below the loudest moment, for each step of so many seconds."""
    size = round(step * RATE)
    frames = audio[: len(audio) // size * size].reshape(-1, size, 2)
    power = (frames**2).mean(axis=(1, 2))
    return np.asarray(10 * np.log10(power / power.max() + 1e-9))


def share(audio: Audio, low: float, high: float) -> float:
    """The share of the energy between two frequencies, in mono."""
    power = np.abs(np.fft.rfft(audio.mean(axis=1))) ** 2
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    return float(power[(frequencies > low) & (frequencies < high)].sum() / power.sum())


@pytest.mark.parametrize(("make", "number"), BOTH)
def test_bursts_at_once(make: Make, number: int) -> None:
    assert levels(make(number)).argmax() <= 2


@pytest.mark.parametrize(("make", "number"), BOTH)
def test_booms_where_small_speakers_can_play_it(make: Make, number: int) -> None:
    boom = make(number)[: round(0.5 * RATE)]
    assert share(boom, 150, 500) > 0.35


@pytest.mark.parametrize(("make", "number"), BOTH)
def test_dies_away_slowly_after_the_boom(make: Make, number: int) -> None:
    after = levels(make(number))[12:20]  # from 0.6 to 1 second
    assert -30 < after.mean() < -10


@pytest.mark.parametrize(("make", "number"), BOTH)
def test_lets_stones_fall_after_the_boom(make: Make, number: int) -> None:
    whole = make(number)
    boom, rubble = whole[RATE // 20 : RATE // 3], whole[RATE // 2 : RATE]
    assert share(rubble, 600, 6000) > 1.5 * share(boom, 600, 6000)


@pytest.mark.parametrize(("make", "number"), BOTH)
def test_is_wide_but_still_whole_in_mono(make: Make, number: int) -> None:
    found = make(number)
    middle, side = found.sum(axis=1), found[:, 0] - found[:, 1]
    assert 0.1 < (side**2).sum() / (middle**2).sum() < 1


def test_lets_the_large_one_last_longer() -> None:
    assert len(explosions.large(1)) > 1.6 * len(explosions.small(1))

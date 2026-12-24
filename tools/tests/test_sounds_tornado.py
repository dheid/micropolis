"""The drama of the tornado: calm, storm, collapse, no air, and a wide tail."""

import numpy as np
import pytest

from sounds.effects import disasters
from sounds.synth import RATE, Audio

STEP = RATE // 10
CLIMAX = 1.2  # seconds, before it the storm only builds up


@pytest.fixture(scope="module")
def storm() -> Audio:
    return disasters.tornado(1)


@pytest.fixture(scope="module")
def levels(storm: Audio) -> Audio:
    """In dB below the loudest moment, for each tenth of a second."""
    frames = storm[: len(storm) // STEP * STEP].reshape(-1, STEP, 2)
    power = (frames**2).mean(axis=(1, 2))
    return np.asarray(10 * np.log10(power / power.max() + 1e-9))


def test_builds_up_to_its_loudest_moment(levels: Audio) -> None:
    assert CLIMAX < levels.argmax() * STEP / RATE < disasters.MOO_AT


def test_begins_far_below_its_climax(levels: Audio) -> None:
    assert levels[:6].max() < -15


def test_loses_its_air_after_the_climax_and_gets_it_back(levels: Audio) -> None:
    after = levels[levels.argmax() :]
    hole = int(after[:12].argmin())
    assert after[hole] < after[hole : hole + 6].max() - 6


def test_breaks_down_where_small_speakers_can_play_it(
    storm: Audio, levels: Audio
) -> None:
    first = int(levels.argmax()) * STEP
    heard = np.abs(np.fft.rfft(storm[first : first + 4 * STEP].mean(axis=1))) ** 2
    frequencies = np.fft.rfftfreq(4 * STEP, 1 / RATE)
    body = (frequencies > 150) & (frequencies < 500)
    assert heard[body].sum() > 0.4 * heard.sum()


def test_is_wide_but_still_whole_in_mono(storm: Audio) -> None:
    middle, side = storm.sum(axis=1), storm[:, 0] - storm[:, 1]
    assert 0.6 < (side**2).sum() / (middle**2).sum() < 1

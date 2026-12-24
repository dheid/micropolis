"""What tells the building sounds apart: each one is the material that is built with."""

import itertools
from collections.abc import Callable

import numpy as np
import pytest

from sounds.effects import building
from sounds.synth import RATE, Audio

SIZE = 1 << 17
FREQUENCIES = np.fft.rfftfreq(SIZE, 1 / RATE)
OCTAVES = 62.5 * 2.0 ** np.arange(9)  # Hz, 62.5 to 16 000
TOOLS = [each.make for each in building.BUILT]
NEW = [each for each in TOOLS if each not in (building.set_stone, building.push)]


def share(audio: Audio, low: float, high: float) -> float:
    """The share of the energy between two frequencies."""
    power = np.abs(np.fft.rfft(audio, SIZE)) ** 2
    inside = (low <= FREQUENCIES) & (high > FREQUENCIES)
    return float(power[inside].sum() / power.sum())


def picture(sound: Callable[[int], Audio]) -> Audio:
    """The level of each octave in each tenth of the first second, as a share."""
    found = np.concatenate([sound(1), np.zeros(RATE)])[:RATE].reshape(10, -1)
    power = np.abs(np.fft.rfft(found, axis=1)) ** 2
    octave = np.digitize(np.fft.rfftfreq(RATE // 10, 1 / RATE), OCTAVES)
    levels = np.sqrt(
        [power[:, octave == each].sum(axis=1) for each in range(1, len(OCTAVES))]
    )
    return np.asarray(levels / levels.sum())


def seconds_down(audio: Audio, decibels: float) -> float:
    """How long a sound is heard until it lies so far below its peak."""
    size = np.abs(audio)
    return float(np.flatnonzero(size > size.max() * 10 ** (-decibels / 20))[-1] / RATE)


@pytest.mark.parametrize("number", [1, 2, 3, 4])
def test_lets_the_rail_ring_like_steel(number: int) -> None:
    ringing = building.lay_rail(number)[round(0.06 * RATE) :]
    line = building.SLEEPERS[number - 1][0]
    assert share(ringing, 0.98 * line, 1.02 * line) > 0.4


@pytest.mark.parametrize("number", [1, 2, 3, 4])
def test_lets_the_wire_buzz_with_the_current(number: int) -> None:
    found = np.abs(building.close_circuit(number))[: round(0.12 * RATE)]
    found = found - found.mean()
    period = round(RATE / building.CURRENTS[number - 1].hertz)
    alike = np.corrcoef(found[:-period], found[period:])[0, 1]
    assert alike > 0.3


@pytest.mark.parametrize("number", [1, 2, 3, 4])
def test_drives_a_peg_that_small_speakers_can_play(number: int) -> None:
    assert share(building.drive_peg(number), 250, 4000) > 0.7


@pytest.mark.parametrize("number", [1, 2])
def test_sets_down_a_building_that_is_heavy(number: int) -> None:
    assert share(building.set_down(number), 80, 500) > 0.6


@pytest.mark.parametrize("sound", NEW)
def test_is_heard_on_small_speakers(sound: Callable[[int], Audio]) -> None:
    assert share(sound(1), 200, 9000) > 0.5


def test_lets_a_building_settle_longer_than_a_stone() -> None:
    house, stone = (
        seconds_down(sound(1), 30) for sound in (building.set_down, building.set_stone)
    )
    assert house > 2 * stone


@pytest.mark.parametrize("number", [1, 2, 3])
def test_plants_a_tree_with_leaves(number: int) -> None:
    after = building.plant(number)[round(0.05 * RATE) :]
    assert share(after, 2000, 9000) > 0.5


def test_gives_every_tool_a_sound_of_its_own() -> None:
    pictures = [picture(sound) for sound in TOOLS]
    apart = [np.abs(a - b).sum() / 2 for a, b in itertools.combinations(pictures, 2)]
    assert min(apart) > 0.2

"""The single vehicles, as long as the game reckons with (CarPasses)."""

import numpy as np
import pytest

from sounds.effects import traffic
from sounds.synth import RATE

LONGEST_CAR, LONGEST_BUS = 3.6, 4.6  # seconds


@pytest.mark.parametrize("seed", [1, 2, 3, 4])
def test_ends_a_car_before_the_next_may_come(seed: int) -> None:
    assert len(traffic.car(seed)) <= round(LONGEST_CAR * RATE)


@pytest.mark.parametrize("seed", [1, 2])
def test_ends_a_bus_before_the_next_may_come(seed: int) -> None:
    assert len(traffic.bus(seed)) <= round(LONGEST_BUS * RATE)


@pytest.mark.parametrize("seed", [1, 2])
def test_keeps_the_buses_in_one_place(seed: int) -> None:
    assert traffic.bus(seed).ndim == 1


@pytest.mark.parametrize("seed", [1, 2])
def test_plays_the_horn_shortly(seed: int) -> None:
    assert len(traffic.horn(seed)) < RATE / 2


def test_leaves_more_quiet_in_a_side_street_than_in_the_centre() -> None:
    depths = []
    for loop in (traffic.light_traffic(1), traffic.dense_traffic(1)):
        level = (loop**2).mean(axis=1).reshape(-1, RATE // 2).mean(axis=1)
        depths.append(np.percentile(level, 15) / level.max())
    assert depths[0] < depths[1]

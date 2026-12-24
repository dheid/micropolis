"""The busy crossing, mixed as the game would."""

import numpy as np
import pytest

from sounds import audition, scenes

RATE = 48_000
CAR, LOOP = 0.2, 0.05


@pytest.fixture
def takes() -> audition.Takes:
    """A steady loop and single sounds that are only heard on the left ear."""
    single = np.full((4 * RATE, 2), CAR)
    return {
        "traffic-dense": [np.full((3 * RATE, 2), LOOP)],
        "car-pass": [single] * 3,
        "bus-pass": [single],
        "brakes": [single[:RATE]],
        "horn": [single[:RATE]],
    }


def test_lasts_half_a_minute(takes: audition.Takes) -> None:
    assert len(scenes.crossing(takes)) == 30 * RATE


def test_lets_no_more_than_three_vehicles_pass_at_once(takes: audition.Takes) -> None:
    passes = scenes.schedule(takes)
    starts = sorted(each.seconds for each in passes if each.name.endswith("-pass"))
    assert max(sum(at <= one < at + 4 for at in starts) for one in starts) <= 3


def test_plays_no_car_twice_in_a_row(takes: audition.Takes) -> None:
    cars = [each.variant for each in scenes.schedule(takes) if each.name == "car-pass"]
    assert all(np.diff(cars))


def test_moves_a_car_from_one_side_to_the_other(takes: audition.Takes) -> None:
    left, right = scenes.moved(takes["car-pass"][0], 1).T
    assert (left[0] > right[0], left[-1] < right[-1]) == (True, True)


def test_never_leaves_an_ear_without_the_car(takes: audition.Takes) -> None:
    assert scenes.moved(takes["car-pass"][0], 1).min() > CAR / 5


def test_lets_the_loop_step_back_while_a_car_passes(takes: audition.Takes) -> None:
    silent = {name: [0 * each for each in sounds] for name, sounds in takes.items()}
    found = scenes.crossing({**silent, "traffic-dense": takes["traffic-dense"]})
    first = scenes.schedule(takes)[0].seconds
    before, during = (found[round(at * RATE), 0] for at in (0, first + 2))
    assert (before, during) == (pytest.approx(LOOP), pytest.approx(LOOP / 2, rel=0.05))

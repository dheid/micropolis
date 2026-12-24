"""The ambience, mixed as the game would."""

import numpy as np
import pytest

from sounds import audition, scenes
from sounds.scenes import Mix, Single

RATE = 48_000
ONE, LOOP = 0.2, 0.05
BED = [Mix(0, {"traffic": 1.0})]


@pytest.fixture
def takes() -> audition.Takes:
    """A steady loop and a single sound of four seconds."""
    return {
        "traffic": [np.full((3 * RATE, 2), LOOP)],
        "birds": [np.full((3 * RATE, 2), LOOP)],
        "car": [np.full((4 * RATE, 2), ONE)],
        "silent": [np.zeros((4 * RATE, 2))],
    }


def test_repeats_a_loop(takes: audition.Takes) -> None:
    found = scenes.played(takes, BED, [], 7)
    assert (len(found), found[-1, 0]) == (7 * RATE, pytest.approx(LOOP))


def test_takes_a_second_to_another_mix(takes: audition.Takes) -> None:
    found = scenes.played(takes, [*BED, Mix(2, {"birds": 0.5})], [], 4)
    levels = [found[round(at * RATE), 0] / LOOP for at in (1.9, 2.5, 3.5)]
    assert levels == pytest.approx([1, 0.75, 0.5], abs=0.01)


def test_shares_one_loudness_among_the_loudest_loops() -> None:
    found = scenes.shared({"a": 1, "b": 1, "c": 0.5, "d": 0.01}, 2)
    assert found == pytest.approx({"a": 0.707, "b": 0.707}, abs=0.001)


def test_lets_the_loops_step_back_under_a_single_sound(takes: audition.Takes) -> None:
    found = scenes.played(takes, BED, [Single(1, "silent", 0)], 4)
    assert found[2 * RATE, 0] == pytest.approx(LOOP / 2, rel=0.01)


def test_brings_the_loops_back_slowly(takes: audition.Takes) -> None:
    found = scenes.played(takes, BED, [Single(0, "silent", 0)], 6)
    assert found[round(4.75 * RATE), 0] == pytest.approx(0.75 * LOOP, rel=0.01)


def test_leaves_no_power_to_too_many_single_sounds(takes: audition.Takes) -> None:
    both = [Single(0, "car", 0), Single(1, "car", 0)]
    alone = scenes.played(takes, [Mix(0, {})], both[:1], 3)
    assert np.allclose(scenes.played(takes, [Mix(0, {})], both, 3), alone)


def test_moves_a_car_from_one_side_to_the_other(takes: audition.Takes) -> None:
    passing = [scenes.car(0, "car", 0, 0)]
    left, right = scenes.played(takes, [Mix(0, {})], passing, 4).T
    assert (left[0] > right[0], left[-1] < right[-1]) == (True, True)


def test_never_leaves_an_ear_without_the_car() -> None:
    found = scenes.car(0, "car", 0, 0.6)
    assert (found.pan, found.end) == pytest.approx((0.1, 0.7))

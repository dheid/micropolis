"""The railway: a train comes, clatters by and is gone."""

import numpy as np
import pytest

from ambience_fixtures import (
    course,
    level,
    made,
    off_key,
    piece,
    share,
    strokes,
    strongest,
)

LONGEST = 6  # seconds


@pytest.mark.parametrize("seed", [1, 2])
def test_comes_and_goes(seed: int) -> None:
    found = made("train-pass", seed)
    third = len(found) // 5
    first, middle, last = (
        level(found[at * third : (at + 1) * third]) for at in (0, 2, 4)
    )
    assert max(first, last) < 0.4 * middle


@pytest.mark.parametrize("seed", [1, 2])
def test_clatters_over_the_joint_of_the_rails(seed: int) -> None:
    assert strokes(made("train-pass", seed), 0.3) >= 5


@pytest.mark.parametrize("seed", [1, 2])
def test_is_brighter_when_it_is_near(seed: int) -> None:
    found = made("train-pass", seed)
    far, near = piece(found, 0.1, 0.5), piece(found, 1.8, 3)
    assert share(near, 1500) > 2 * share(far, 1500)


@pytest.mark.parametrize("seed", [1, 2])
def test_blows_notes_of_the_music(seed: int) -> None:
    found = made("train-horn", seed)
    assert off_key(strongest(piece(found, 0.7, 1.2), 200)) < 30


@pytest.mark.parametrize("seed", [1, 2])
def test_blows_far_away_and_for_small_speakers(seed: int) -> None:
    assert share(made("train-horn", seed), 250, 2000) > 0.9


def test_blows_long_and_the_other_time_short_and_long() -> None:
    gaps = [
        np.count_nonzero(
            course(piece(made("train-horn", seed), 0.2, 0.8), 0.02)
            < 0.4 * course(made("train-horn", seed), 0.02).max()
        )
        for seed in (1, 2)
    ]
    assert gaps[0] < gaps[1]

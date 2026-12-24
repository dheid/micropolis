"""The building site: hammers, a saw and a crane."""

import numpy as np
import pytest

from ambience_fixtures import course, made, piece, share, strokes, strongest


@pytest.mark.parametrize(("seed", "blows"), [(1, 5), (2, 9), (3, 6)])
def test_hammers_so_often(seed: int, blows: int) -> None:
    assert strokes(made("hammering", seed)) == blows


def test_drives_the_nail_in_so_that_it_rings_higher() -> None:
    found = made("hammering", 1)
    first, last = (
        strongest(piece(found, *at), 1000) for at in ((0, 0.1), (1.63, 1.73))
    )
    assert last > 1.08 * first


@pytest.mark.parametrize("seed", [1, 2, 3])
def test_hammers_behind_a_few_houses(seed: int) -> None:
    assert share(made("hammering", seed), 5000) < 0.05


@pytest.mark.parametrize("seed", [1, 2])
def test_saws_there_and_back(seed: int) -> None:
    """There is louder than back, so the levels of the strokes go up and down."""
    found = course(made("saw", seed), 0.03)
    tops = (found[1:-1] > found[:-2]) & (found[1:-1] >= found[2:])
    loud = found[1:-1][tops & (found[1:-1] > 0.2 * found.max())]
    assert len(loud) >= 6


@pytest.mark.parametrize("seed", [1, 2])
def test_saws_without_a_screech(seed: int) -> None:
    assert share(made("saw", seed), 5000) < 0.1


@pytest.mark.parametrize("seed", [1, 2])
def test_saws_wood_and_no_metal(seed: int) -> None:
    assert share(made("saw", seed), 0, 1500) > 0.5


def test_starts_the_winch_and_lets_it_run_down() -> None:
    found = made("crane", 1)
    slow, full, end = (
        strongest(piece(found, *at), 80, 210)
        for at in ((0, 0.2), (1, 1.6), (2.2, 2.34))
    )
    assert (full > 1.2 * slow, full > 1.2 * end) == (True, True)


def test_lets_the_ratchet_click() -> None:
    assert strokes(made("crane", 2), 0.3) > 12


@pytest.mark.parametrize("name", ["hammering", "saw", "crane"])
def test_is_heard_on_small_speakers(name: str) -> None:
    assert np.min([share(made(name, seed), 250) for seed in (1, 2)]) > 0.6

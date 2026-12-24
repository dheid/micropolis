"""The stadium: a stand full of people, a goal and a near miss."""

import numpy as np
import pytest

from ambience_fixtures import course, made, piece, share, strongest


def test_sounds_larger_than_a_street_with_shops() -> None:
    """More voices, so its level flickers less from one syllable to the next."""
    street, stand = (
        np.abs(np.diff(np.log(course(made(name), 0.1)))).mean()
        for name in ("crowd-murmur", "stadium-crowd")
    )
    assert stand < 0.8 * street


def test_breathes_with_the_match() -> None:
    found = course(made("stadium-crowd"), 1)
    assert found.max() > 1.3 * found.min()


def test_rises_at_once_for_a_goal() -> None:
    assert 3 <= int(course(made("stadium-cheer", 1), 0.1).argmax()) <= 18


@pytest.mark.parametrize("seed", [1, 2])
def test_calms_down_again(seed: int) -> None:
    found = course(made("stadium-cheer", seed), 0.1)
    assert found[-3:].max() < 0.12 * found.max()


def test_sighs_down_for_a_near_miss() -> None:
    found = made("stadium-cheer", 2)
    early, late = (
        np.average(np.arange(100, 600), weights=_low(piece(found, *at)))
        for at in ((0.4, 0.9), (1.8, 2.3))
    )
    assert late < 0.92 * early


def _low(audio: np.ndarray) -> np.ndarray:
    return np.asarray(np.abs(np.fft.rfft(audio, 96_000))[100:600] ** 2)


@pytest.mark.parametrize("seed", [1, 2])
def test_cheers_beyond_the_houses(seed: int) -> None:
    assert share(made("stadium-cheer", seed), 4000) < 0.05


@pytest.mark.parametrize("seed", [1, 2])
def test_cheers_with_no_single_tone(seed: int) -> None:
    found = piece(made("stadium-cheer", seed), 0.8, 1.8)
    line = strongest(found)
    assert share(found, line - 4, line + 4) < 0.12

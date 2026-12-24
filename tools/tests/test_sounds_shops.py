"""The street with the shops: people who talk, and two small bells."""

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
from sounds import babble

BELLS = [
    ("shop-door-bell", 1),
    ("shop-door-bell", 2),
    ("bicycle-bell", 1),
    ("bicycle-bell", 2),
]


def test_talks_in_syllables() -> None:
    talk = babble.STREET._replace(syllables=(6, 6), syllable=(0.2, 0.2))
    found = course(babble.phrase(talk, np.random.default_rng(1)), 0.02)
    dips = (found[1:-1] < found[:-2]) & (found[1:-1] <= found[2:])
    assert 5 <= np.count_nonzero(dips & (found[1:-1] < 0.5 * found.max())) <= 7


def test_lets_so_many_talk_at_once() -> None:
    few, many = (
        babble.around(6, babble.STREET._replace(voices=voices), 1) for voices in (3, 12)
    )
    assert level(many) / level(few) == pytest.approx(2, rel=0.25)


def test_lets_nobody_be_followed_in_the_murmur() -> None:
    """The level flickers as speech does, but no single voice stands out."""
    found = course(made("crowd-murmur"), 0.1)
    assert np.percentile(found, 99) < 1.6 * np.median(found)


def test_murmurs_with_friendly_voices() -> None:
    """Deep muttering would be creepy: most of the energy lies above a low voice."""
    assert share(made("crowd-murmur"), 200, 1000) > 0.7


@pytest.mark.parametrize(("name", "seed"), BELLS)
def test_rings_a_note_of_the_music(name: str, seed: int) -> None:
    assert off_key(strongest(made(name, seed), 0, 2000)) < 30


@pytest.mark.parametrize(("name", "seed"), BELLS)
def test_rings_softly_down_the_street(name: str, seed: int) -> None:
    assert share(made(name, seed), 5000) < 0.12


@pytest.mark.parametrize("seed", [1, 2])
def test_tinkles_more_than_once(seed: int) -> None:
    assert strokes(made("shop-door-bell", seed), 0.1) >= 2


def test_rests_between_two_pushes_of_the_thumb() -> None:
    twice = course(made("bicycle-bell", 1), 0.02)
    assert twice[15:21].min() < 0.6 * twice.max()


def test_lets_the_second_bicycle_ring_out() -> None:
    once = course(piece(made("bicycle-bell", 2), 0.5, 0.9), 0.1)
    assert (np.diff(once) < 0).all()

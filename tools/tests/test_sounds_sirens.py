"""The sirens: toys that pass by far away, and no warning of the game."""

import itertools

import numpy as np
import pytest

from ambience_fixtures import course, made, off_key, share
from sounds.effects import sirens

EACH = [("siren-police", 1), ("siren-fire", 1), ("siren-fire", 2)]
FOURTH = 4 / 3  # between the two notes of the horns on real streets in Germany
NOTES = {hertz for tune in (sirens.POLICE, sirens.FIRE) for _, hertz in tune}
PASSING = 0.6  # seconds until a siren is anything but faint
siren = pytest.mark.parametrize(("name", "seed"), EACH)


@siren
def test_comes_softly_and_goes_again(name: str, seed: int) -> None:
    found = course(made(name, seed), 0.2)
    count = round(PASSING / 0.2)
    assert max(found[:count].max(), found[-count:].max()) < 0.45 * found.max()


@siren
def test_stays_dull(name: str, seed: int) -> None:
    assert share(made(name, seed), 2500) < 0.03


@siren
def test_is_heard_on_small_speakers(name: str, seed: int) -> None:
    assert share(made(name, seed), 300, 2500) > 0.9


def test_plays_in_the_key_of_every_piece() -> None:
    assert max(off_key(hertz) for hertz in NOTES) < 1


@pytest.mark.parametrize("tune", [sirens.POLICE, sirens.FIRE])
def test_copies_no_real_siren(tune: tuple[tuple[float, float], ...]) -> None:
    low, high = min(hertz for _, hertz in tune), max(hertz for _, hertz in tune)
    lengths = {round(after - at, 2) for (at, _), (after, _) in itertools.pairwise(tune)}
    assert (abs(high / low - FOURTH) > 0.04, len(lengths) > 1) == (True, True)


@pytest.mark.parametrize("tune", [sirens.POLICE, sirens.FIRE])
def test_never_falls_down_the_stairs_as_a_warning_does(
    tune: tuple[tuple[float, float], ...],
) -> None:
    steps = np.sign(np.diff([hertz for _, hertz in (*tune, *tune)]))
    falling = "".join("x" if step < 0 else " " for step in steps if step).split()
    assert max(map(len, falling)) < 2


def test_tells_the_police_from_the_fire_engine() -> None:
    changes = [tune[-1][0] / len(tune) for tune in (sirens.POLICE, sirens.FIRE)]
    assert changes[0] < 0.7 * changes[1]

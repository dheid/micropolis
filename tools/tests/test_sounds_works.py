"""The works: two halls of machines, steam, iron and the whistle."""

import numpy as np
import pytest

from ambience_fixtures import course, level, made, off_key, piece, share, strongest

HALLS = ["machines-light", "machines-heavy"]
FRAME = 0.02  # seconds
BEATS = (0.3, 1.2)  # seconds between two beats, from 200 to 50 in a minute


def flutter(name: str) -> np.ndarray:
    """How the level moves around its mean."""
    found = np.log(course(made(name), FRAME))
    return np.asarray(found - found.mean())


@pytest.mark.parametrize("name", HALLS)
def test_works_without_a_beat_beside_the_music(name: str) -> None:
    found = flutter(name)
    power = np.abs(np.fft.rfft(found)) ** 2
    alike = np.fft.irfft(power) / power.sum() * (len(found) / 2)
    alike /= alike[0]
    first, last = (round(beat / FRAME) for beat in BEATS)
    assert alike[first:last].max() < 0.35


@pytest.mark.parametrize("name", HALLS)
def test_moves_like_a_machine(name: str) -> None:
    assert flutter(name).std() > 0.15


def test_makes_the_heavy_hall_deeper_than_the_light_one() -> None:
    light, heavy = (share(made(name), 0, 250) for name in HALLS)
    assert heavy > light + 0.15


@pytest.mark.parametrize("name", HALLS)
def test_is_heard_on_small_speakers(name: str) -> None:
    assert share(made(name), 200) > 0.4


@pytest.mark.parametrize("seed", [1, 2])
def test_opens_the_valve_softly(seed: int) -> None:
    found = course(made("steam", seed))
    assert found[0] < 0.6 * found.max()


@pytest.mark.parametrize("seed", [1, 2])
def test_lets_the_steam_get_tired(seed: int) -> None:
    found = course(made("steam", seed))
    assert found[-6:].max() < 0.1 * found.max()


@pytest.mark.parametrize("seed", [1, 2, 3])
def test_damps_the_iron_before_it_becomes_a_bell(seed: int) -> None:
    found = made("metal-clank", seed)
    assert level(piece(found, 0.7, 0.9)) < 0.08 * level(piece(found, 0, 0.2))


@pytest.mark.parametrize("seed", [1, 2, 3])
def test_keeps_the_iron_in_a_far_hall(seed: int) -> None:
    assert share(made("metal-clank", seed), 4000) < 0.1


def test_whistles_a_note_of_the_music() -> None:
    assert off_key(strongest(piece(made("factory-whistle"), 0.8, 1.8))) < 30


def test_whistles_from_afar() -> None:
    assert share(made("factory-whistle"), 200, 2000) > 0.95

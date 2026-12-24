"""What flies: a rotor that flaps far away, and two jets."""

import numpy as np
import pytest

from ambience_fixtures import course, made, piece, share

JETS = ["jet-takeoff", "jet-landing"]


def test_flaps_about_ten_times_per_second() -> None:
    found = course(made("rotor"), 0.01)
    power = np.abs(np.fft.rfft(found - found.mean())) ** 2
    pace = np.fft.rfftfreq(len(found), 0.01)
    assert 8 < pace[np.where(pace > 3, power, 0).argmax()] < 13


def test_flaps_softly_and_never_stops() -> None:
    found = course(made("rotor"), 0.01)
    assert np.percentile(found, 10) > 0.15 * np.percentile(found, 90)


def test_flaps_for_small_speakers_too() -> None:
    assert share(made("rotor"), 200) > 0.35


@pytest.mark.parametrize("name", JETS)
def test_passes_by_like_a_long_breath(name: str) -> None:
    found = course(made(name), 0.25)
    loudest = int(found.argmax())
    ends = max(found[0], found[-1])
    assert (4 <= loudest <= len(found) - 8, ends < 0.15 * found.max()) == (True, True)


@pytest.mark.parametrize("name", JETS)
def test_flies_far_away(name: str) -> None:
    assert share(made(name), 2500) < 0.03


def test_gets_duller_as_it_climbs_away() -> None:
    found = made("jet-takeoff")
    near, gone = share(piece(found, 2, 3), 500), share(piece(found, 4, 5), 500)
    assert gone < 0.6 * near

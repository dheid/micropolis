"""The power plant: a hum on one note, and sparks."""

import numpy as np
import pytest

from ambience_fixtures import course, made, off_key, share, spectrum

LINES = 0.02  # of the strongest line, weaker ones are not heard


def test_hums_only_notes_of_the_chord_of_g() -> None:
    hertz, power = spectrum(made("power-hum"))
    near = [
        round(at)
        for at in hertz[(power > LINES * power.max()) & (hertz > 80)]
        if off_key(float(at)) > 40
    ]
    assert near == []


def test_hums_for_small_speakers_too() -> None:
    assert share(made("power-hum"), 180) > 0.5


def test_never_swells_to_a_warning() -> None:
    found = course(made("power-hum"), 0.5)
    assert found.max() < 1.6 * found.min()


@pytest.mark.parametrize("seed", [1, 2])
def test_crackles_in_single_sparks(seed: int) -> None:
    found = course(made("power-crackle", seed), 0.004)
    assert np.percentile(found, 95) > 5 * np.percentile(found, 40)


@pytest.mark.parametrize("seed", [1, 2])
def test_crackles_without_hurting(seed: int) -> None:
    assert share(made("power-crackle", seed), 6000) < 0.15

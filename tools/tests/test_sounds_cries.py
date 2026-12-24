"""The calls of animals and toy figures."""

import numpy as np
import pytest

from sounds import cries
from sounds.cries import Point
from sounds.synth import RATE

CALL = (Point(0, 1000, 0), Point(0.1, 2000, 1), Point(0.3, 1500, 0))


def test_passes_through_its_points() -> None:
    pitch, level = cries.curves(CALL)
    at = round(0.1 * RATE)
    assert (pitch[at], level[at]) == (pytest.approx(2000, 1e-3), pytest.approx(1, 1e-3))


def test_begins_and_ends_in_silence() -> None:
    found = np.abs(cries.cry(CALL, (1, 0.5)))
    assert max(found[0], found[-1]) < 0.01 * found.max()


def test_glides_in_a_chirp() -> None:
    pitch, _ = cries.curves(cries.chirp(5000, 4000, 0.1))
    assert (pitch[0], pitch[-1]) == (pytest.approx(5000), pytest.approx(4000, 1e-3))

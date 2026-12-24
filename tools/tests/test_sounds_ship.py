"""The horn of a ship: twice, deep, and once more from the other shore."""

import numpy as np
import pytest

from sounds.effects import ship
from sounds.synth import RATE, Audio


@pytest.fixture(scope="module")
def blast() -> Audio:
    return ship.horn(1)


def level(audio: Audio, first: float, last: float) -> float:
    """The level between two seconds."""
    piece = audio[round(first * RATE) : round(last * RATE)]
    return float(np.sqrt((piece**2).mean()))


def test_hums_the_g_of_the_music(blast: Audio) -> None:
    held = blast[round(0.9 * RATE) : round(1.4 * RATE)]
    power = np.abs(np.fft.rfft(held)) ** 2
    frequencies = np.fft.rfftfreq(len(held), 1 / RATE)
    of_g = np.abs(frequencies / ship.G2 - np.round(frequencies / ship.G2)) < 0.04
    of_b = np.abs(frequencies / ship.B2 - np.round(frequencies / ship.B2)) < 0.04
    assert power[of_g | of_b].sum() > 0.8 * power.sum()


def test_draws_breath_between_its_two_blasts(blast: Audio) -> None:
    pause = ship.SHORT + ship.PAUSE / 2
    assert level(blast, pause - 0.03, pause + 0.03) < level(blast, 0.1, 0.3) / 3


def test_comes_back_from_the_other_shore(blast: Audio) -> None:
    over = ship.SHORT + ship.PAUSE + ship.LONG
    echo = level(blast, over + 0.15, over + 0.35) / level(blast, 0.8, 1.2)
    assert 0.05 < echo < 0.4


def test_is_heard_on_small_speakers(blast: Audio) -> None:
    power = np.abs(np.fft.rfft(blast)) ** 2
    frequencies = np.fft.rfftfreq(len(blast), 1 / RATE)
    assert power[frequencies > 200].sum() > 0.6 * power.sum()

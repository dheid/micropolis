"""What the way to the ear does to a sound."""

import numpy as np

from sounds import distance, synth
from sounds.distance import Away
from sounds.synth import RATE

AWAY = Away(highest=2000, echo=-10, seconds=0.5)


def test_takes_the_highs_away() -> None:
    found = distance.far(synth.noise(0.5, 1, 100, 16_000), AWAY)
    power = np.abs(np.fft.rfft(found)) ** 2
    high = np.fft.rfftfreq(len(found), 1 / RATE) > 8000
    assert power[high].sum() < 0.01 * power.sum()


def test_answers_softer_after_the_sound() -> None:
    found = distance.far(synth.noise(0.2, 1, 200, 1500), AWAY)
    loud, echo = found[: RATE // 5], found[RATE // 4 : RATE // 4 + RATE // 10]
    ratio = np.sqrt((echo**2).mean() / (loud**2).mean())
    assert 0.02 < ratio < 0.5

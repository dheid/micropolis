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


def test_goes_on_answering_behind_the_seam_of_a_loop() -> None:
    circle = np.zeros((RATE, 2))
    circle[-RATE // 20 :] = synth.noise(0.05, 1, 200, 1500)[:, None]
    found = distance.around(circle, AWAY)
    start, middle = found[: RATE // 10], found[RATE * 6 // 10 : RATE * 7 // 10]
    assert np.abs(start).max() > 20 * np.abs(middle).max()


def test_keeps_a_loop_from_afar_whole_in_mono() -> None:
    circle = np.repeat(synth.noise(1, 1, 200, 1500)[:, None], 2, axis=1)
    found = distance.around(circle, AWAY._replace(echo=0))
    assert (found.mean(axis=1) ** 2).mean() > 0.8 * (found**2).mean()

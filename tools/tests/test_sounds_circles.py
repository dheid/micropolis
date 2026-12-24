"""Loops that go round."""

import numpy as np
import pytest

from sounds import circles
from sounds.circles import Band
from sounds.synth import RATE, Audio

SECONDS = 4


def level(audio: Audio) -> float:
    return float(np.sqrt((audio**2).mean()))


def test_keeps_a_noise_at_its_colour() -> None:
    found = circles.hiss(SECONDS, 1, circles.bell(800, 0.5))
    power = np.abs(np.fft.rfft(found)) ** 2
    frequencies = np.fft.rfftfreq(len(found), 1 / RATE)
    near = (frequencies > 400) & (frequencies < 1600)
    assert power[near].sum() > 0.8 * power.sum()


def test_leaves_no_seam_in_a_noise() -> None:
    found = circles.hiss(SECONDS, 1, circles.bell(300, 0.5))
    steps = np.abs(np.diff(found))
    assert abs(found[0] - found[-1]) < 1.5 * steps.max()


def test_goes_round_with_a_slow_course() -> None:
    found = circles.wander(SECONDS, 1, 0.5)
    steps = np.abs(np.diff(found))
    assert abs(found[0] - found[-1]) <= 1.1 * steps.max()


def test_wanders_no_quicker_than_told() -> None:
    waves = np.abs(np.fft.rfft(circles.wander(SECONDS, 1, 0.5)))
    assert waves[SECONDS * 2 + 1 :].max() < 1e-6 * waves.max()


def test_differs_between_the_ears_but_is_whole_in_mono() -> None:
    found = circles.wide(SECONDS, 1, circles.bell(300, 0.5))
    assert 0.8 < level(found.mean(axis=1)) / level(found) < 0.95


def test_lets_a_band_swing_with_the_course() -> None:
    course = np.repeat([-1.0, 1.0], SECONDS * RATE // 2)
    found = circles.moving(SECONDS, 1, (Band(600, 0.5, 0, 6),), course)
    soft, loud = np.array_split(found[:, 0], 2)
    assert 20 * np.log10(level(loud) / level(soft)) == pytest.approx(12, abs=0.5)


def test_goes_on_at_the_start_with_what_passes_the_end() -> None:
    circle = np.zeros((SECONDS * RATE, 2))
    circles.put(circle, np.ones(RATE), SECONDS - 0.5)
    assert (circle[0, 0], circle[RATE // 2 + 1, 0], circle[-1, 0]) == (1, 0, 1)


def test_begins_a_circle_where_no_stroke_is() -> None:
    circle = np.full((SECONDS * RATE, 2), 0.1)
    circle[: RATE // 10] = 1
    found = circles.turned(circle)
    assert level(found[: RATE // 10]) == pytest.approx(level(found[-RATE // 10 :]))


def test_turns_a_circle_without_a_change() -> None:
    circle = circles.wide(SECONDS, 1, circles.bell(300, 0.5))
    assert level(circles.turned(circle)) == pytest.approx(level(circle))

"""Gravel and rubble."""

import numpy as np
import pytest

from sounds import debris
from sounds.synth import RATE, Audio

STEADY = np.full(RATE // 2, 40.0)  # stones per second


def middle(audio: Audio) -> float:
    power = np.abs(np.fft.rfft(audio)) ** 2
    return float((power * np.fft.rfftfreq(len(audio), 1 / RATE)).sum() / power.sum())


def test_makes_the_same_heap_from_the_same_seed() -> None:
    first, second = (debris.tumbling(debris.GRAVEL, STEADY, 3) for _ in range(2))
    assert np.array_equal(first, second)


def test_makes_rubble_darker_than_gravel() -> None:
    rubble, gravel = (
        middle(debris.tumbling(heap, STEADY, 3))
        for heap in (debris.RUBBLE, debris.GRAVEL)
    )
    assert rubble < gravel / 1.5


def test_lets_stones_fall_only_when_told() -> None:
    course = np.concatenate([np.zeros(RATE // 4), np.full(RATE // 4, 80.0)])
    found = debris.tumbling(debris.GRAVEL, course, 3)
    assert not found[: RATE // 4].any()


def test_gives_each_stone_a_voice_of_its_own() -> None:
    few = np.full(RATE, 6.0)
    found = debris.tumbling(debris.GRAVEL, few, 3)
    loud = np.flatnonzero(np.abs(found) > 0.02)
    starts = loud[np.diff(loud, prepend=-RATE) > RATE // 50]
    voices = {round(middle(found[at : at + RATE // 100]), -2) for at in starts}
    assert len(voices) > 2


def test_keeps_the_length_and_a_peak_of_1() -> None:
    found = debris.tumbling(debris.RUBBLE, STEADY, 3)
    assert (len(found), np.abs(found).max()) == (len(STEADY), pytest.approx(1))


def test_is_silent_where_no_stone_falls() -> None:
    assert not debris.tumbling(debris.RUBBLE, np.zeros(100), 3).any()


def test_grinds_the_same_grit_from_the_same_seed() -> None:
    first, second = (debris.grinding(debris.SHINGLE, STEADY, 3) for _ in range(2))
    assert np.array_equal(first, second)


def test_grinds_coarse_grit_darker_than_fine() -> None:
    coarse, fine = (
        middle(debris.grinding(grit, STEADY, 3))
        for grit in (debris.WRECKAGE, debris.SHINGLE)
    )
    assert coarse < fine / 1.5


def test_grinds_without_a_gap() -> None:
    found = debris.grinding(debris.SHINGLE, np.ones(RATE // 2), 3)
    frames = found[: RATE // 2 // 1920 * 1920].reshape(-1, 1920)
    levels = np.sqrt((frames**2).mean(axis=1))
    assert levels.min() > levels.max() / 20


def test_grinds_only_while_something_moves() -> None:
    course = np.concatenate([np.zeros(RATE // 4), np.ones(RATE // 4)])
    found = debris.grinding(debris.SHINGLE, course, 3)
    assert not found[: RATE // 4 - RATE // 100].any()

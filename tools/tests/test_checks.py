"""What render.py measures and when it fails, with generated input."""

from typing import Any

import numpy as np
import pytest

import checks
from fakes import RATE, quiet, tone

Written = list[tuple[str, float, float, int]]


def good(changed: dict[str, Any]) -> checks.Measured:
    """The measurements of a piece that passes, with some of them changed."""
    values: dict[str, Any] = {
        "seconds": 270,
        "loudness": -17.0,
        "peak": -2.0,
        "mono_loss": 0.5,
        "bass_mono_loss": 0.5,
        "silence": 0.5,
        "end_level": -90.0,
        "passage": [1, 17],
        "deviation": 1.5,
    }
    return checks.Measured(**(values | changed))


def bars(*contents: int) -> Written:
    """One note per bar, its pitch given by the content."""
    return [("piano", bar * 4.0, 1.0, pitch) for bar, pitch in enumerate(contents)]


@pytest.mark.parametrize(
    ("changed", "seconds"),
    [
        ({}, (240, 300)),
        ({"seconds": 160}, (150, 210)),
        ({"passage": [1, 9, 17]}, (240, 300)),
        ({"seconds": 2, "passage": [1, 9, 17, 25]}, None),
    ],
)
def test_passes(changed: dict[str, Any], seconds: tuple[int, int] | None) -> None:
    assert list(checks.failures(good(changed), seconds)) == []


@pytest.mark.parametrize(
    ("changed", "message"),
    [
        ({"seconds": 239}, "lasts 3:59"),
        ({"seconds": 301}, "lasts 5:01"),
        ({"silence": 2.4}, "2.4 s of silence"),
        ({"passage": [1, 9, 17, 25]}, "bars 1, 9, 17, 25"),
        ({"loudness": -14.0}, "loudness -14.0"),
        ({"peak": 0.3}, "true peak 0.3"),
        ({"mono_loss": 4.0}, "loses 4.0 dB in mono"),
        ({"bass_mono_loss": 5.0}, "below 200 Hz loses 5.0 dB"),
        ({"end_level": -30.0}, "still sounds at the end"),
        ({"deviation": 20.0}, "wrong instrument"),
    ],
)
def test_names_the_failure(changed: dict[str, Any], message: str) -> None:
    assert message in " / ".join(checks.failures(good(changed), (240, 300)))


def test_measures_a_gap_inside() -> None:
    audio = np.concatenate([tone(1), quiet(2.5), tone(1)])
    assert checks.longest_silence(audio, RATE) == pytest.approx(2.5, abs=0.11)


def test_silence_at_the_ends_is_no_gap() -> None:
    audio = np.concatenate([quiet(3), tone(1), quiet(3)])
    assert checks.longest_silence(audio, RATE) == 0


def test_measures_the_level_at_the_end() -> None:
    audio = np.concatenate([quiet(1), tone(1)])
    assert checks.end_level(audio, RATE) == pytest.approx(-9.0, abs=0.1)


def test_finds_a_passage_that_returns() -> None:
    assert checks.repeated_bars(bars(*list(range(60, 68)) * 4)) == [1, 9, 17, 25]


def test_a_passage_with_one_changed_note_is_another() -> None:
    phrase = list(range(60, 68))
    assert len(checks.repeated_bars(bars(*phrase, *phrase[:7], 80))) == 1


def test_a_passage_given_to_another_instrument_is_another() -> None:
    first = bars(*range(60, 68))
    second = [("flute", beat + 32, length, pitch) for _, beat, length, pitch in first]
    assert len(checks.repeated_bars(first + second)) == 1


def test_bass_that_cancels_in_mono_loses_although_the_mix_does_not() -> None:
    bass = tone(2, 60, 0.1)
    bass[:, 1] *= -1
    assert checks.bass_mono_loss(tone(2, 1000) + bass, RATE) > 3


def test_equal_channels_lose_nothing_below_200_hz() -> None:
    assert checks.bass_mono_loss(tone(2, 60), RATE) == pytest.approx(0, abs=0.01)


def test_shares_the_energy_of_the_effects_and_above() -> None:
    audio = sum(tone(2, hertz, 0.2) for hertz in (500, 2000, 6000, 8000))
    found = checks.shares(np.asarray(audio), RATE)
    assert found == pytest.approx((0.25, 0.5), abs=0.005)


def test_finds_the_loudest_section() -> None:
    audio = np.concatenate([tone(1, level=0.1), tone(1)])
    level, name = checks.loudest_section(audio, RATE, [("intro", 0, 1), ("A", 1, 2)])
    assert (round(level), name) == (-9, "A")


def test_compares_a_signal_shorter_than_a_window() -> None:
    assert len(checks.deviation(tone(1), tone(1), RATE)) == 1


def test_measures_the_loss_in_mono() -> None:
    audio = tone(1)
    audio[:, 1] = 0
    assert checks.mono_loss(audio) == pytest.approx(3.0, abs=0.1)


def test_measures_the_melody_range_of_each_section() -> None:
    seconds = np.arange(4 * RATE) / RATE
    bass, melody = (np.sin(2 * np.pi * hertz * seconds) for hertz in (80, 800))
    mono = np.where(seconds < 2, bass, melody)
    low, high = checks.melody_levels(
        np.column_stack([mono, mono]), RATE, [("low", 0, 2), ("high", 2, 4)]
    )
    assert high > 1000 * low

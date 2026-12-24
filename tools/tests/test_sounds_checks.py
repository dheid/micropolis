"""Every check of a sound, and the message with which it fails."""

from pathlib import Path
from typing import Any

import numpy as np
import pytest

from sounds import checks
from sounds.families import AMBIENCE, BUILDING, INTERFACE, NEWS, SCENERY, WARNING
from sounds.synth import Audio

GOOD = checks.Measured(
    seconds=0.4,
    loudness=-20,
    peak=-3,
    onset=0.001,
    start_level=-80,
    end_level=-80,
    mono_loss=0,
    bass_mono_loss=0,
    harsh=0.1,
    highs=-20,
    seam_jump=0,
    seam_step=0,
    size=40_000,
    xing=False,
    side=-200,
)


@pytest.mark.parametrize(
    ("changed", "message"),
    [
        ({"seconds": 2}, "lasts 2.0 s, longer than 1.5 s"),
        ({"loudness": -17}, "loudness -17.0 LUFS instead of -20"),
        ({"peak": -0.5}, "true peak -0.5 dBTP is above -1"),
        ({"onset": 0.03}, "begins after 30 ms"),
        ({"start_level": -10}, "starts with a click"),
        ({"end_level": -10}, "ends with a click"),
        ({"mono_loss": 4}, "loses 4.0 dB in mono"),
        ({"bass_mono_loss": 4}, "below 200 Hz loses 4.0 dB in mono"),
        ({"harsh": 0.6}, "60% of its energy lies above 8 kHz"),
        ({"highs": -75}, "its highs end below 11.5 kHz"),
        ({"size": 2_000_000}, "has 2.0 MB"),
        ({"xing": True}, "has a Xing header"),
        ({"side": -20}, "comes from one place"),
    ],
)
def test_names_the_failure(changed: dict[str, Any], message: str) -> None:
    found = checks.failures(GOOD._replace(**changed), BUILDING)
    assert message in " / ".join(found)


def test_passes_a_good_sound() -> None:
    assert list(checks.failures(GOOD, BUILDING)) == []


@pytest.mark.parametrize(
    ("changed", "message"),
    [
        ({"seconds": 3}, "lasts 3.0 s, shorter than 20 s"),
        ({"seam_jump": 4}, "jumps at the seam"),
        ({"seam_step": 5}, "changes by 5.0 dB at the seam"),
    ],
)
def test_names_the_failure_of_a_loop(changed: dict[str, Any], message: str) -> None:
    measured = GOOD._replace(seconds=24, loudness=-32)._replace(**changed)
    assert message in " / ".join(checks.failures(measured, AMBIENCE))


def test_asks_a_loop_for_no_start_and_end() -> None:
    measured = GOOD._replace(seconds=24, loudness=-32, start_level=-10, onset=1)
    assert list(checks.failures(measured, AMBIENCE)) == []


def test_lets_only_what_is_muffled_go_without_highs() -> None:
    measured = GOOD._replace(highs=-75)
    found = [
        list(checks.failures(measured, BUILDING, muffled=muffled))
        for muffled in (True, False)
    ]
    assert [len(problems) for problems in found] == [0, 1]


def test_lets_what_passes_by_swell() -> None:
    measured = GOOD._replace(seconds=4, loudness=-32, onset=1)
    assert list(checks.failures(measured, SCENERY)) == []


def test_measures_what_differs_between_the_ears(tmp_path: Path) -> None:
    (tmp_path / "one.wav").write_bytes(b"RIFF")
    one = burst(300)
    heard = np.stack([one, 0.5 * one], axis=1)
    found = checks.measure(heard, (-20, -3), tmp_path / "one.wav", loop=False)
    assert found.side == pytest.approx(-9.5, abs=0.1)


def burst(hertz: float, seconds: float = 0.2) -> Audio:
    at = np.arange(int(seconds * 48_000)) / 48_000
    return np.sin(2 * np.pi * hertz * at) * np.exp(-at / 0.05)


def test_takes_variants_that_differ() -> None:
    takes = {"a-1": (burst(300), -20.0), "a-2": (burst(380), -20.4)}
    assert list(checks.variant_failures(takes)) == []


def test_fails_variants_that_sound_alike() -> None:
    takes = {"a-1": (burst(300), -20.0), "a-2": (0.9 * burst(300), -20.0)}
    assert "a-1 and a-2 sound alike" in " ".join(checks.variant_failures(takes))


def test_fails_variants_of_different_loudness() -> None:
    takes = {"a-1": (burst(300), -20.0), "a-2": (burst(600), -18.0)}
    assert "differ by 2.0 dB in loudness" in " ".join(checks.variant_failures(takes))


def test_fails_a_set_that_is_too_large() -> None:
    assert "31.0 MB" in " ".join(checks.set_failures(31_000_000))


def test_passes_a_set_within_the_limit() -> None:
    assert list(checks.set_failures(29_000_000)) == []


def test_passes_what_differs_only_below_hearing() -> None:
    sound = burst(300)
    assert list(checks.difference_failures(sound, sound * 1.0001)) == []


@pytest.mark.parametrize(
    "made", [burst(300) * 1.1, burst(300, 0.1)], ids=["louder", "shorter"]
)
def test_fails_what_differs_audibly_from_the_shipped_file(made: Audio) -> None:
    assert list(checks.difference_failures(burst(300), made))


def test_paces_the_families_as_the_game_does() -> None:
    found = (INTERFACE.pacing, NEWS.pacing, WARNING.pacing, AMBIENCE.pacing)
    assert found == (0.1, 2, 2, 0.5)

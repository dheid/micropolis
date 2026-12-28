"""The recordings are measured and evened."""

from pathlib import Path

import numpy as np
import pytest
from pedalboard.io import AudioFile

import samples
from fakes import RATE, quiet, tone
from sfz import Opcodes, Source

SOURCE = Source("tone.sfz")


def recorded(folder: Path, *parts: np.ndarray) -> Opcodes:
    """A region that plays a file with these parts."""
    path = folder / f"tone{len(list(folder.iterdir()))}.wav"
    audio = np.concatenate(parts)
    with AudioFile(str(path), "w", RATE, audio.shape[1], bit_depth=24) as file:
        file.write(audio.T)
    return {"sample": str(path), "pitch_keycenter": "69"}


def test_makes_all_recordings_equally_loud(tmp_path: Path) -> None:
    quieter, louder = (
        float(
            samples.evened(recorded(tmp_path, tone(1, level=level)), SOURCE)["volume"]
        )
        for level in (0.05, 0.5)
    )
    assert quieter - louder == pytest.approx(20, abs=0.1)


def test_adds_the_level_of_the_source(tmp_path: Path) -> None:
    region = recorded(tmp_path, tone(1))
    plain, lower = (
        float(samples.evened(region, SOURCE._replace(level=level))["volume"])
        for level in (0, -6)
    )
    assert plain - lower == pytest.approx(6)


def test_begins_shortly_before_the_sound(tmp_path: Path) -> None:
    region = recorded(tmp_path, quiet(0.5), tone(1))
    start = int(samples.evened(region, SOURCE)["offset"]) / RATE
    assert start == pytest.approx(0.495, abs=0.004)


def test_begins_later_the_less_counts_as_sound(tmp_path: Path) -> None:
    region = recorded(tmp_path, tone(0.5, level=0.05), tone(1))
    starts = [
        int(samples.evened(region, SOURCE._replace(silent=silent))["offset"])
        for silent in (30, 12)
    ]
    assert starts[1] - starts[0] == pytest.approx(RATE / 2, abs=RATE / 100)


def test_centers_a_recording_that_leans_to_a_side(tmp_path: Path) -> None:
    region = recorded(tmp_path, tone(1) * np.array([1, 0.5], np.float32))
    assert float(samples.evened(region, SOURCE)["pan"]) > 20


def test_leaves_a_wide_instrument_as_it_is(tmp_path: Path) -> None:
    region = recorded(tmp_path, tone(1) * np.array([1, 0.5], np.float32))
    assert "pan" not in samples.evened(region, SOURCE._replace(wide=True))


@pytest.mark.parametrize("cents", [-30, 0, 17])
def test_corrects_a_recording_that_is_out_of_tune(tmp_path: Path, cents: int) -> None:
    region = recorded(tmp_path, tone(1.5, hertz=440 * 2 ** (cents / 1200)))
    tuned = samples.evened(region, SOURCE._replace(tuned=True))
    assert int(tuned["tune"]) == pytest.approx(-cents, abs=1)


def test_repeats_a_part_that_begins_as_it_goes_on(tmp_path: Path) -> None:
    region = recorded(tmp_path, tone(4))
    looped = samples.evened(region, SOURCE._replace(loop=True))
    periods = (int(looped["loop_end"]) - int(looped["loop_start"])) * 440 / RATE
    assert abs(periods - round(periods)) < 0.02


def test_finds_a_loop_in_a_very_short_recording(tmp_path: Path) -> None:
    region = recorded(tmp_path, tone(0.02))
    looped = samples.evened(region, SOURCE._replace(loop=True))
    assert (looped["loop_start"], looped["loop_end"]) == ("0", "959")


def test_begins_a_nearly_empty_recording_at_once(tmp_path: Path) -> None:
    region = recorded(tmp_path, tone(0.001))
    assert samples.evened(region, SOURCE)["offset"] == "0"


def test_takes_a_wave_of_sfizz_as_it_is() -> None:
    region = samples.evened({"sample": "*sine"}, SOURCE._replace(level=-3))
    assert region == {"sample": "*sine", "volume": "-3"}

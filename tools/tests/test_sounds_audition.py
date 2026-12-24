"""The audition file of the maintainer."""

from pathlib import Path

import numpy as np
import pytest

import measure
from fakes import FakePrograms
from sounds import audition
from sounds_fixtures import KNOCK, good

RATE = 48_000


def test_puts_each_sound_at_its_time() -> None:
    one = np.ones((RATE, 2))
    found = audition.mixed([(0, one), (0.5, one)])
    assert (len(found), found[0, 0], found[RATE * 3 // 4, 0]) == (RATE * 3 // 2, 1, 2)


def test_drags_a_tool_ten_times_and_lets_the_variants_take_turns() -> None:
    found = audition.dragged("knock", 3)
    assert [start.variant for start in found] == [0, 1, 2, 0, 1, 2, 0, 1, 2, 0]


def test_plays_no_more_at_once_than_the_game() -> None:
    assert len(audition.busiest([KNOCK])) == 12


def test_repeats_a_sound_no_sooner_than_the_game() -> None:
    starts = [start.seconds for start in audition.busiest([KNOCK])]
    assert np.diff(starts).min() == pytest.approx(KNOCK.family.pacing)


@pytest.fixture
def takes() -> audition.Takes:
    return {"knock": [good()]}


def test_writes_an_mp3_of_320_kbit(
    fake: FakePrograms, takes: audition.Takes, tmp_path: Path
) -> None:
    fake.audio = good()
    audition.write([KNOCK], takes, tmp_path, "tools")
    written = [command for command in fake.commands if "320k" in command]
    assert written[0][-1] == str(tmp_path / "audition-tools.mp3")


def test_fails_when_the_busiest_moment_clips(
    monkeypatch: pytest.MonkeyPatch,
    fake: FakePrograms,
    takes: audition.Takes,
    tmp_path: Path,
) -> None:
    fake.audio = good()
    monkeypatch.setattr(measure, "loudness", lambda _path, *_options: (-10.0, 0.8))
    found = audition.write([KNOCK], takes, tmp_path, "tools")
    assert "the busiest moment clips" in " ".join(found)


def test_plays_the_classic_sound_before_the_new_one(
    fake: FakePrograms, takes: audition.Takes, tmp_path: Path
) -> None:
    fake.audio = good()
    audition.write([KNOCK._replace(replaces="bop.wav")], takes, tmp_path, "tools")
    assert any("bop.wav" in " ".join(command) for command in fake.commands)


def test_bends_the_sum_of_the_effects_as_the_game_does() -> None:
    loud = np.full((100, 2), 0.8)
    found = audition.as_in_the_game([(0.0, loud), (0.0, loud)])
    assert 0.9 < found.max() <= 1


def test_leaves_a_single_quiet_sound_as_it_is() -> None:
    quiet = np.full((100, 2), 0.5)
    assert audition.as_in_the_game([(0.0, quiet)]) == pytest.approx(quiet)

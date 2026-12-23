"""The preview of one piece fading into another."""

from pathlib import Path

import pytest

import render
import transition
from fakes import FakePrograms


@pytest.fixture
def out(monkeypatch: pytest.MonkeyPatch, tmp_path: Path) -> Path:
    monkeypatch.setattr(render, "OUT", tmp_path)
    monkeypatch.setattr("sys.argv", ["transition.py", "a", "b"])
    return tmp_path


def pieces(out: Path) -> None:
    for name in ("a", "b"):
        (out / name).mkdir()
        (out / name / f"{name}.mp3").touch()


def test_fades_the_second_piece_in_8_seconds_before_the_end(
    fake: FakePrograms, tmp_path: Path
) -> None:
    transition.preview(tmp_path / "a", tmp_path / "b", tmp_path / "c.mp3", context=12)
    assert "adelay=4000:all=1" in " ".join(fake.commands[0])


def test_fades_the_first_piece_out_when_a_game_begins(
    fake: FakePrograms, tmp_path: Path
) -> None:
    transition.beginning(tmp_path / "a", tmp_path / "b", tmp_path / "c.mp3", at=60)
    assert "afade=t=out:st=20:d=4" in " ".join(map(str, fake.commands[0]))


def test_names_the_preview_of_a_beginning_game(
    fake: FakePrograms, out: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    pieces(out)
    monkeypatch.setattr("sys.argv", ["transition.py", "a", "b", "--at", "60"])
    transition.main()
    assert fake.commands[0][-1].endswith("a-at-60-to-b.mp3")


@pytest.mark.usefixtures("fake")
def test_writes_the_preview_of_two_rendered_pieces(out: Path) -> None:
    pieces(out)
    transition.main()
    assert (out / "transitions" / "a-to-b.mp3").exists()


@pytest.mark.usefixtures("fake", "out")
def test_asks_to_render_a_missing_piece() -> None:
    with pytest.raises(SystemExit, match="render it first"):
        transition.main()

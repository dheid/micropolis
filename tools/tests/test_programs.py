"""Starting other programs; the Python of the tests stands in for them."""

import sys
from pathlib import Path

import pytest

import programs


def test_returns_both_outputs_as_text() -> None:
    script = "import sys; print('out'); print('err', file=sys.stderr)"
    assert programs.output(sys.executable, "-c", script).split() == ["out", "err"]


def test_fails_with_the_output_of_the_program() -> None:
    with pytest.raises(SystemExit, match="boom"):
        programs.run(sys.executable, "-c", "raise SystemExit('boom')")


def test_names_a_program_that_is_not_installed() -> None:
    with pytest.raises(SystemExit, match="is not installed"):
        programs.run("no-such-program")


def test_takes_the_soundfont_from_the_first_folder_that_has_it(tmp_path: Path) -> None:
    folders = [tmp_path / "system", tmp_path / "user", tmp_path / "other"]
    for folder in folders[1:]:
        folder.mkdir()
        (folder / programs.SOUNDFONT_NAME).touch()
    assert programs.find_soundfont(folders) == folders[1] / programs.SOUNDFONT_NAME


def test_names_the_usual_place_of_a_missing_soundfont(tmp_path: Path) -> None:
    folders = [tmp_path / "system", tmp_path / "user"]
    assert programs.find_soundfont(folders) == folders[0] / programs.SOUNDFONT_NAME

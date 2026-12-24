"""Every shipped piece of music names the script it was made with.

The script is named in its row of SOURCES.md, and without it nobody can make the piece
again (AGENTS.md, section 8).

Without the script nobody can make the piece again (AGENTS.md, section 8).
"""

from pathlib import Path

import pytest
from mutagen.mp3 import MP3

import music_sources
import render

ROOT = Path(__file__).resolve().parent.parent.parent
MUSIC = ROOT / "micropolis-music/src/main/resources/music"
PIECES = ROOT / "tools/music/pieces"
ROW = "| `village-day.mp3` | `village_day.py` | Claude |\n"


@pytest.fixture
def folders(tmp_path: Path) -> tuple[Path, Path]:
    music, pieces = tmp_path / "music", tmp_path / "pieces"
    music.mkdir()
    pieces.mkdir()
    (music / "village-day.mp3").write_bytes(b"mp3")
    (music / "SOURCES.md").write_text(ROW, encoding="utf-8")
    (pieces / "village_day.py").touch()
    return music, pieces


def test_accepts_a_piece_with_a_row_and_a_script(folders: tuple[Path, Path]) -> None:
    assert music_sources.unexplained(*folders) == []


def test_names_a_piece_without_a_row(folders: tuple[Path, Path]) -> None:
    (folders[0] / "SOURCES.md").write_text("", encoding="utf-8")
    assert music_sources.unexplained(*folders) == [
        "village-day.mp3: no row in SOURCES.md"
    ]


def test_names_a_row_without_a_script(folders: tuple[Path, Path]) -> None:
    row = "| `village-day.mp3` | Claude |\n"
    (folders[0] / "SOURCES.md").write_text(row, encoding="utf-8")
    assert music_sources.unexplained(*folders) == [
        "village-day.mp3: its row names no script"
    ]


def test_names_a_script_that_is_missing(folders: tuple[Path, Path]) -> None:
    (folders[1] / "village_day.py").unlink()
    assert music_sources.unexplained(*folders) == [
        "village-day.mp3: the script village_day.py is missing"
    ]


def test_every_shipped_piece_has_its_source() -> None:
    assert music_sources.unexplained(MUSIC, PIECES) == []


def test_every_shipped_piece_has_the_bit_rate_of_a_render() -> None:
    """A higher one makes every download larger without a difference that is heard."""
    others = [
        file.name
        for file in sorted(MUSIC.glob("*.mp3"))
        if MP3(file).info.bitrate != render.BIT_RATE * 1000
    ]
    assert others == []


def test_accepts_a_missing_folder(tmp_path: Path) -> None:
    assert music_sources.unexplained(tmp_path / "music", tmp_path) == []


def test_names_a_file_in_a_subfolder(folders: tuple[Path, Path]) -> None:
    layer = folders[0] / "layers" / "drums.mp3"
    layer.parent.mkdir()
    layer.touch()
    assert music_sources.unexplained(*folders) == [
        "layers/drums.mp3: no row in SOURCES.md"
    ]

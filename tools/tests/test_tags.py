"""What a music player shows about a piece."""

import importlib
import io
from pathlib import Path

import pytest
from mutagen.id3 import ID3
from PIL import Image

import tags

SHIPPED = sorted(tags.MUSIC.glob("*.mp3"))


def _texts(file: Path) -> dict[str, str]:
    frames = [frame for frame in ID3(file).values() if frame.FrameID != "APIC"]
    return {frame.FrameID: tags.text_of(frame) for frame in frames}


def test_the_cover_is_a_small_square() -> None:
    with Image.open(io.BytesIO(tags.cover())) as picture:
        assert (picture.format, picture.size) == ("JPEG", (600, 600))


def test_names_the_piece_and_its_place_on_the_album() -> None:
    found = tags.of_piece("metropolis-night")
    assert (found["TIT2"], found["TRCK"]) == (
        "Metropolis by Night",
        f"1/{len(SHIPPED)}",
    )


def test_takes_the_genre_from_the_table_of_the_direction() -> None:
    assert tags.of_piece("metropolis-night")["TCON"] == "Jazz"


@pytest.mark.parametrize(
    ("name", "scene"),
    [
        ("metropolis-night", "Metropolis at night"),
        ("village-day-2", "Village by day, second piece"),
        ("season-winter", "Winter by day"),
        ("season-winter-night", "Winter at night"),
        ("disaster-fire", "Disaster: fire"),
        ("a-signal", ""),
    ],
)
def test_the_subtitle_says_when_the_game_plays_the_piece(name: str, scene: str) -> None:
    assert tags.of_piece(name)["TIT3"] == scene


def test_the_comment_says_it_too() -> None:
    assert (
        tags.of_piece("metropolis-night")["COMM"]
        == "Metropolis at night. Jazz: smooth jazz. Music of the game Micropolis"
    )


def test_writes_the_key_and_the_tempo_as_players_expect_them() -> None:
    found = tags.of_piece("town-night")
    assert (found["TKEY"], found["TBPM"]) == ("Em", "68")


def test_a_night_of_a_season_has_the_key_of_its_day() -> None:
    night, day = (tags.of_piece(f"season-autumn{end}") for end in ("-night", ""))
    assert night["TKEY"] == day["TKEY"]


def test_knows_the_pieces_of_the_classic_mode() -> None:
    assert tags.of_piece("classic-1")["TKEY"] == "D"


def test_takes_the_year_from_the_sources() -> None:
    assert tags.of_piece("start")["TDRC"] == "2026"


def test_the_game_is_the_composer() -> None:
    assert tags.of_piece("start")["TCOM"] == "Micropolis"


def test_a_piece_without_a_row_has_only_what_all_have() -> None:
    assert "TRCK" not in tags.of_piece("not-shipped")


def test_replaces_all_earlier_tags(tmp_path: Path) -> None:
    file = tmp_path / "start.mp3"
    file.touch()
    tags.write(file, {"TIT2": "Old", "TIT3": "Gone"})
    tags.write(file, {"TIT2": "New"})
    assert _texts(file) == {"TIT2": "New"}


def test_writes_links_and_the_comment_in_their_own_frames(tmp_path: Path) -> None:
    file = tmp_path / "start.mp3"
    file.touch()
    tags.write(file, {"WCOP": "https://example.org", "COMM": "Words"})
    assert _texts(file).keys() == {"WCOP", "COMM"}


def test_tags_the_named_files(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> None:
    file = tmp_path / "start.mp3"
    file.touch()
    monkeypatch.setattr(tags, "MUSIC", tmp_path)
    tags.main()
    assert str(ID3(file)["TIT2"]) == "Skyline"


@pytest.mark.parametrize("file", SHIPPED, ids=lambda file: file.stem)
def test_every_shipped_file_has_a_cover(file: Path) -> None:
    assert len(ID3(file).getall("APIC")) == 1


@pytest.mark.parametrize("file", SHIPPED, ids=lambda file: file.stem)
def test_every_shipped_file_is_tagged(file: Path) -> None:
    assert _texts(file) == tags.of_piece(file.stem)


@pytest.mark.parametrize("file", SHIPPED, ids=lambda file: file.stem)
def test_the_sources_name_the_title_of_the_script(file: Path) -> None:
    piece = importlib.import_module("pieces." + file.stem.replace("-", "_"))
    assert tags.of_piece(file.stem)["TIT2"] == piece.TITLE

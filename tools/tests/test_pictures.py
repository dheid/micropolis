"""The drawing scripts write their pictures and find the ones that differ.

They write into a temporary folder, so that these tests never depend on the pictures of
the repository being up to date.
"""

import shutil
from collections.abc import Callable
from pathlib import Path

import pytest
from PIL import Image

import draw_buildings
import draw_wide_roads
import draw_wood_ends
import flatten_tool_icons


@pytest.fixture
def images(monkeypatch: pytest.MonkeyPatch, tmp_path: Path) -> Path:
    for kind in ("tiles", "icons", "sprites"):
        (tmp_path / kind).mkdir()
    monkeypatch.setattr(draw_buildings, "GAME_IMAGES", tmp_path)
    monkeypatch.setattr(draw_wide_roads, "GAME_IMAGES", tmp_path)
    monkeypatch.setattr(draw_wood_ends, "TARGET", tmp_path / "tiles/wood_ends.png")
    return tmp_path


def run(main: Callable[[], int], monkeypatch: pytest.MonkeyPatch, *words: str) -> int:
    monkeypatch.setattr("sys.argv", ["script", *words])
    return main()


SCRIPTS = [
    (draw_buildings.main, ["museum", "wind", "landmarks"], "tiles/landmarks.png"),
    (draw_wide_roads.main, [], "tiles/wide_roads.png"),
    (draw_wood_ends.main, [], "tiles/wood_ends.png"),
]
IDS = ["buildings", "wide roads", "wood ends"]


@pytest.mark.parametrize(("main", "names", "picture"), SCRIPTS, ids=IDS)
def test_accepts_what_it_has_drawn(
    images: Path,
    monkeypatch: pytest.MonkeyPatch,
    main: Callable[[], int],
    names: list[str],
    picture: str,
) -> None:
    run(main, monkeypatch, *names)
    assert (run(main, monkeypatch, *names, "--check"), (images / picture).exists()) == (
        0,
        True,
    )


@pytest.mark.parametrize(("main", "names", "picture"), SCRIPTS, ids=IDS)
def test_reports_a_picture_that_differs(
    images: Path,
    monkeypatch: pytest.MonkeyPatch,
    main: Callable[[], int],
    names: list[str],
    picture: str,
) -> None:
    run(main, monkeypatch, *names)
    Image.new("RGB", (1, 1)).save(images / picture)
    assert run(main, monkeypatch, *names, "--check") == 1


@pytest.mark.usefixtures("images")
def test_refuses_an_unknown_building(monkeypatch: pytest.MonkeyPatch) -> None:
    with pytest.raises(SystemExit):
        run(draw_buildings.main, monkeypatch, "castle")


def test_updates_only_the_buildings_that_are_there(
    images: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    run(draw_buildings.main, monkeypatch)
    assert list((images / "tiles").iterdir()) == []


def test_draws_the_preview_beside_the_originals(
    tmp_path: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    run(
        draw_buildings.main,
        monkeypatch,
        "museum",
        "wind",
        "landmarks",
        "--preview",
        str(tmp_path),
    )
    found = sorted(path.name for path in tmp_path.iterdir())
    assert found == ["compare.png", "museum-layers.png"]


@pytest.fixture
def icons(monkeypatch: pytest.MonkeyPatch, tmp_path: Path) -> Path:
    """A copy of the icons, because the script writes beside them."""
    for _, plain, selected in flatten_tool_icons.icon_pairs():
        for name in (plain, selected):
            target = tmp_path / name
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy(flatten_tool_icons.RESOURCES / name, target)
    monkeypatch.setattr(flatten_tool_icons, "RESOURCES", tmp_path)
    return tmp_path


@pytest.mark.usefixtures("icons")
def test_accepts_the_flat_icons_it_has_written(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    run(flatten_tool_icons.main, monkeypatch)
    assert run(flatten_tool_icons.main, monkeypatch, "--check") == 0


@pytest.mark.usefixtures("icons")
def test_reports_a_flat_icon_that_is_missing(monkeypatch: pytest.MonkeyPatch) -> None:
    assert run(flatten_tool_icons.main, monkeypatch, "--check") == 1

"""The pictures of the modern set and the example city that shows them."""

import subprocess
from pathlib import Path

import pytest
from PIL import Image

import draw_modern
import modern_city


@pytest.fixture
def pxl(monkeypatch: pytest.MonkeyPatch, tmp_path: Path) -> Path:
    """Stands in for pxl.

    It draws one tile sheet of the doubled size for every art file.
    """
    for name in ("art", "classic/tiles", "modern"):
        (tmp_path / name).mkdir(parents=True)
    (tmp_path / "art/homes.px.js").write_text('include("kit.px.js")')
    (tmp_path / "art/kit.px.js").touch()
    (tmp_path / "pxl.js").touch()
    Image.new("RGBA", (16, 16)).save(tmp_path / "classic/tiles/homes.png")
    for name, value in (
        ("ART", "art"),
        ("BUILD", "build"),
        ("CLASSIC", "classic"),
        ("MODERN", "modern"),
        ("PXL", "pxl.js"),
    ):
        monkeypatch.setattr(draw_modern, name, tmp_path / value)
    monkeypatch.setattr(draw_modern, "run_pxl", draw_tile)
    monkeypatch.setattr("sys.argv", ["draw_modern.py"])
    return tmp_path


# a sprite whose pixels all belong to a slab 7 pixels high
RELIEF = (
    'relief {"sprite": "homes", "w": 32, "h": 32, "owner": [1, 1024],'
    ' "shade": [0, 1024], "bodies": [{"shape": "slab", "numbers": [7],'
    ' "foot": [0, 0], "on": 0}]}'
)


def draw_tile(command: list[str]) -> subprocess.CompletedProcess[str]:
    out = Path(command[command.index("--out") + 1])
    out.mkdir(parents=True, exist_ok=True)
    Image.new("RGBA", (32, 32), "red").save(out / "homes.png")
    Image.new("RGBA", (1, 1)).save(out / "unknown.png")
    return subprocess.CompletedProcess(command, 0, RELIEF, "")


def test_writes_the_pictures_of_the_game(pxl: Path) -> None:
    draw_modern.main()
    assert [path.name for path in (pxl / "modern/tiles").iterdir()] == ["homes.png"]


def test_writes_the_heights_of_a_tile_picture(pxl: Path) -> None:
    draw_modern.main()
    with Image.open(pxl / "modern/heights/homes.png") as heights:
        assert heights.getpixel((3, 3)) == (7, 7, 0, 255)


def test_keeps_the_heights_of_an_earlier_run_apart_from_the_tiles(pxl: Path) -> None:
    draw_modern.main()
    draw_modern.main()
    with Image.open(pxl / "modern/tiles/homes.png") as tiles:
        assert tiles.getpixel((3, 3)) == (255, 0, 0, 255)


@pytest.mark.usefixtures("pxl")
def test_reports_heights_that_are_stale(
    monkeypatch: pytest.MonkeyPatch, capsys: pytest.CaptureFixture[str]
) -> None:
    draw_modern.main()
    monkeypatch.setattr(draw_modern, "BUILD", draw_modern.BUILD / "again")
    monkeypatch.setattr("sys.argv", ["draw_modern.py", "--check"])
    Image.new("RGBA", (32, 32)).save(draw_modern.MODERN / "heights/homes.png")
    draw_modern.main()
    assert "heights/homes.png is not" in capsys.readouterr().out


@pytest.mark.usefixtures("pxl")
def test_accepts_what_it_has_written(monkeypatch: pytest.MonkeyPatch) -> None:
    draw_modern.main()
    monkeypatch.setattr(draw_modern, "BUILD", draw_modern.BUILD / "again")
    monkeypatch.setattr("sys.argv", ["draw_modern.py", "--check"])
    assert draw_modern.main() == 0


@pytest.mark.usefixtures("pxl")
def test_reports_a_picture_that_is_missing(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.setattr("sys.argv", ["draw_modern.py", "--check"])
    assert draw_modern.main() == 1


def test_puts_a_preview_beside_the_classic_picture(
    pxl: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    monkeypatch.setattr("sys.argv", ["draw_modern.py", "--preview", "homes"])
    draw_modern.main()
    with Image.open(pxl / "build/preview/tiles-homes.png") as preview:
        assert preview.size == ((32 * 2 + 8) * 3, 32 * 3)


@pytest.mark.usefixtures("pxl")
def test_refuses_a_picture_of_the_wrong_size(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.setattr(draw_modern, "wrong_sizes", lambda _built: ["too large"])
    with pytest.raises(SystemExit, match="too large"):
        draw_modern.main()


def test_names_a_tile_without_the_doubled_size(tmp_path: Path) -> None:
    Image.new("RGB", (1, 1)).save(tmp_path / "police.png")
    found = draw_modern.wrong_sizes({"tiles/police.png": tmp_path / "police.png"})
    assert found[0].startswith("tiles/police.png has the size (1, 1)")


@pytest.mark.usefixtures("pxl")
def test_asks_for_pxl_when_it_is_missing(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.setattr(draw_modern, "PXL", Path("missing"))
    with pytest.raises(SystemExit, match="pxl is missing"):
        draw_modern.main()


def test_stops_when_pxl_fails(pxl: Path, monkeypatch: pytest.MonkeyPatch) -> None:
    failed = subprocess.CompletedProcess([], 1, str(pxl), "error")
    monkeypatch.setattr(draw_modern, "run_pxl", lambda _command: failed)
    with pytest.raises(SystemExit, match="error"):
        draw_modern.main()


def test_names_node_when_it_is_missing() -> None:
    with pytest.raises(SystemExit, match="no-node is not installed"):
        draw_modern.run_pxl(["no-node"])


def test_draws_the_example_city(
    monkeypatch: pytest.MonkeyPatch, tmp_path: Path
) -> None:
    monkeypatch.setattr(modern_city, "OUT", tmp_path)
    modern_city.main()
    found = sorted(path.name for path in tmp_path.glob("city-*.png"))
    assert found == [
        "city-classic.png",
        "city-day.png",
        "city-minimap.png",
        "city-night.png",
        "city-sizes.png",
        "city-terrain.png",
    ]

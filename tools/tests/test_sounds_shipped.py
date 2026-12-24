"""Every shipped file is made again from its script."""

from pathlib import Path

import pytest

from fakes import FakePrograms
from sounds import checks, files, render, sources
from sounds_fixtures import KNOCK, good

TABLE = """# Sources

| File | Script | Function | Author | Licence |
|------|--------|----------|--------|---------|
| `knock.wav` | `effects/tools.py` | `stroke` | us | GPL-3.0 |
"""


@pytest.fixture
def shipped(monkeypatch: pytest.MonkeyPatch, tmp_path: Path) -> Path:
    folder, scripts = tmp_path / "shipped", tmp_path / "scripts"
    folder.mkdir()
    (scripts / "effects").mkdir(parents=True)
    (scripts / "effects/tools.py").touch()
    (folder / "knock.wav").write_bytes(b"RIFF")
    (folder / "SOURCES.md").write_text(TABLE)
    monkeypatch.setattr(render, "SHIPPED", folder)
    monkeypatch.setattr(render, "HERE", scripts)
    monkeypatch.setattr(sources, "effects_of", lambda _path: [KNOCK])
    return folder


def test_finds_the_function_and_variant_of_a_file(
    shipped: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    table = (shipped / "SOURCES.md").read_text().replace("knock.wav", "knock-2.wav")
    (shipped / "SOURCES.md").write_text(table)
    monkeypatch.setattr(
        sources, "effects_of", lambda _path: [KNOCK._replace(variants=3)]
    )
    found = sources.source(shipped, "knock-2.wav", shipped.parent / "scripts")
    assert found == sources.Source(KNOCK._replace(variants=3), 2)


@pytest.mark.parametrize(
    ("old", "new", "problem"),
    [
        ("knock.wav", "other.wav", "no row in SOURCES.md"),
        ("effects/tools.py", "effects/gone.py", "effects/gone.py is missing"),
        ("`stroke`", "`thud`", "makes no sound with the function thud"),
    ],
)
def test_names_why_no_script_makes_a_file(
    shipped: Path, old: str, new: str, problem: str
) -> None:
    (shipped / "SOURCES.md").write_text(TABLE.replace(old, new))
    found = sources.source(shipped, "knock.wav", shipped.parent / "scripts")
    assert problem in str(found)


@pytest.mark.usefixtures("shipped")
def test_passes_a_file_that_its_script_makes(
    monkeypatch: pytest.MonkeyPatch, fake: FakePrograms
) -> None:
    fake.momentary = -20.0
    monkeypatch.setattr(files, "heard", lambda _path, _channels, **_loop: good())
    monkeypatch.setattr(checks, "failures", lambda _measured, _family, **_muffled: [])
    monkeypatch.setattr(
        files, "write", lambda _audio, folder, stem, **_loop: _empty(folder, stem)
    )
    assert render.check_shipped()


def _empty(folder: Path, stem: str) -> Path:
    path = folder / f"{stem}.wav"
    path.write_bytes(b"RIFF")
    return path


def test_fails_a_file_that_no_script_makes(
    shipped: Path, capsys: pytest.CaptureFixture[str]
) -> None:
    (shipped / "stray.wav").touch()
    (shipped / "knock.wav").unlink()
    render.check_shipped()
    assert "FAILED: stray.wav: no row in SOURCES.md" in capsys.readouterr().out


def test_checks_the_files_of_the_ambience_in_their_folder(
    shipped: Path, capsys: pytest.CaptureFixture[str]
) -> None:
    (shipped / "knock.wav").unlink()
    (shipped / "ambience").mkdir()
    (shipped / "ambience/stray.wav").touch()
    render.check_shipped()
    assert "FAILED: ambience/stray.wav: no row" in capsys.readouterr().out


def test_passes_when_nothing_is_shipped_yet(
    monkeypatch: pytest.MonkeyPatch, tmp_path: Path
) -> None:
    monkeypatch.setattr(render, "SHIPPED", tmp_path / "nothing")
    assert render.check_shipped()


def test_finds_the_script_of_every_shipped_sound() -> None:
    found = [
        sources.source(
            render.SHIPPED, path.relative_to(render.SHIPPED).as_posix(), render.HERE
        )
        for path in render.SHIPPED.rglob("*")
        if path.suffix in render.FORMATS
    ]
    assert [problem for problem in found if isinstance(problem, str)] == []


def test_fails_a_file_of_another_format(
    shipped: Path, fake: FakePrograms, capsys: pytest.CaptureFixture[str]
) -> None:
    fake.momentary = -20.0
    fake.audio = good()
    (shipped / "knock.wav").rename(shipped / "knock.mp3")
    (shipped / "SOURCES.md").write_text(TABLE.replace("knock.wav", "knock.mp3"))
    render.check_shipped()
    assert "its script makes a .wav file" in capsys.readouterr().out


def test_finds_the_sounds_of_a_script() -> None:
    found = sources.effects_of(Path("effects/demo.py"))
    assert [effect.name for effect in found][:2] == ["hammer", "crackle"]


@pytest.mark.parametrize("name", ["knock.wav", "knock-4.wav"])
def test_names_a_file_that_is_no_variant(
    shipped: Path, monkeypatch: pytest.MonkeyPatch, name: str
) -> None:
    (shipped / "SOURCES.md").write_text(TABLE.replace("knock.wav", name))
    monkeypatch.setattr(
        sources, "effects_of", lambda _path: [KNOCK._replace(variants=3)]
    )
    found = sources.source(shipped, name, shipped.parent / "scripts")
    assert "none of the variants 1 to 3" in str(found)

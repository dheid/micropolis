"""The libraries are fetched once, in full and from their fixed versions."""

import hashlib
import tarfile
import zipfile
from pathlib import Path

import pytest

import libraries
import programs
from libraries import Archive, Archives, Repository

REPOSITORY = Repository("https://example.org/flute", "abc", ("/Samples",))


@pytest.fixture
def folder(monkeypatch: pytest.MonkeyPatch, tmp_path: Path) -> Path:
    """An empty place for a single library."""
    monkeypatch.setattr(libraries, "FOLDER", tmp_path)
    monkeypatch.setattr(libraries, "LIBRARIES", {"flute": REPOSITORY})
    monkeypatch.setattr("sys.argv", ["libraries.py"])
    return tmp_path


@pytest.fixture
def git(monkeypatch: pytest.MonkeyPatch) -> list[list[str]]:
    """The commands for Git, which has its own folder from init to checkout."""
    commands: list[list[str]] = []

    def run(*command: object, **_options: float) -> None:
        words = [str(word) for word in command]
        commands.append(words[3:])
        if words[3] == "init":
            (Path(words[2]) / ".git/info").mkdir(parents=True)

    monkeypatch.setattr(programs, "run", run)
    return commands


def packed(folder: Path, name: str) -> Path:
    """An archive that holds the file tone.wav."""
    (folder / "tone.wav").write_text("sound")
    path = folder / name
    if name.endswith(".zip"):
        with zipfile.ZipFile(path, "w") as archive:
            archive.write(folder / "tone.wav", "in/tone.wav")
    else:
        with tarfile.open(path, "w:xz") as archive:
            archive.add(folder / "tone.wav", "in/tone.wav")
    return path


def test_fetches_a_library_only_once(folder: Path, git: list[list[str]]) -> None:
    libraries.main()
    count = len(git)
    libraries.main()
    assert (len(git), libraries.is_complete("flute", folder)) == (count, True)


def test_fetches_a_library_again_in_another_version(
    monkeypatch: pytest.MonkeyPatch, folder: Path, git: list[list[str]]
) -> None:
    libraries.main()
    newer = {"flute": REPOSITORY._replace(commit="def")}
    monkeypatch.setattr(libraries, "LIBRARIES", newer)
    libraries.main()
    assert (git[-1][-1], libraries.is_complete("flute", folder)) == ("def", True)


@pytest.mark.usefixtures("git")
def test_replaces_what_a_cut_off_download_left(folder: Path) -> None:
    (folder / "flute.part").mkdir()
    (folder / "flute.part/half.wav").touch()
    libraries.main()
    assert [path.name for path in (folder / "flute").iterdir()] == [".complete"]


def test_keeps_the_bytes_of_the_recordings(
    monkeypatch: pytest.MonkeyPatch, tmp_path: Path
) -> None:
    attributes = tmp_path / ".git/info/attributes"
    found = []

    def run(*command: object, **_options: float) -> None:
        attributes.parent.mkdir(parents=True, exist_ok=True)
        if "checkout" in command:
            found.append(attributes.read_text())

    monkeypatch.setattr(programs, "run", run)
    REPOSITORY.fetch(tmp_path)
    assert found == ["* -text\n"]


@pytest.mark.parametrize("name", ["choir.zip", "organ.tar.xz"])
def test_unpacks_an_archive_and_removes_it(tmp_path: Path, name: str) -> None:
    path = packed(tmp_path, name)
    libraries.unpack(path, hashlib.sha256(path.read_bytes()).hexdigest())
    assert ((tmp_path / "in/tone.wav").read_text(), path.exists()) == ("sound", False)


def test_refuses_an_archive_with_another_content(tmp_path: Path) -> None:
    with pytest.raises(SystemExit, match="has the checksum"):
        libraries.unpack(packed(tmp_path, "choir.zip"), "0" * 64)


def test_downloads_every_archive_of_a_library(
    monkeypatch: pytest.MonkeyPatch, tmp_path: Path
) -> None:
    downloaded, unpacked = [], []

    def run(*command: object, **_options: float) -> None:
        downloaded.append(command[-1])

    monkeypatch.setattr(programs, "run", run)
    monkeypatch.setattr(libraries, "unpack", lambda path, _: unpacked.append(path.name))
    parts = (
        Archive("https://example.org/a.zip", "1"),
        Archive("https://example.org/b.zip", "2"),
    )
    Archives(parts).fetch(tmp_path)
    assert (unpacked, downloaded) == (["a.zip", "b.zip"], [part[0] for part in parts])


def test_knows_an_archive_by_its_checksums() -> None:
    parts = (Archive("a.zip", "1"), Archive("b.zip", "2"))
    assert Archives(parts).version() == "1\n2"

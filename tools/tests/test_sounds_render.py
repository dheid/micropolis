"""One command makes and checks the sounds."""

from pathlib import Path

import numpy as np
import pytest

import programs
from fakes import FakePrograms
from sounds import audition, checks, files, registry, render
from sounds.families import AMBIENCE, SCENERY
from sounds_fixtures import KNOCK, good


@pytest.fixture
def out(monkeypatch: pytest.MonkeyPatch, tmp_path: Path, fake: FakePrograms) -> Path:
    fake.audio = good()
    fake.momentary = -20.0
    folder = tmp_path / "out"
    monkeypatch.setattr(render, "OUT", folder)
    monkeypatch.setattr(render, "SHIPPED", tmp_path / "shipped")

    def touching(*command: object, timeout: float = 120) -> object:
        found = fake(*command, timeout=timeout)
        last = Path(str(command[-1]))
        if last.suffix in {".wav", ".mp3"}:
            last.write_bytes(b"RIFF")
        return found

    monkeypatch.setattr(programs, "run", touching)
    return folder


def test_passes_a_good_sound(out: Path) -> None:
    assert (render.render([KNOCK]), (out / "knock.wav").exists()) == (True, True)


def test_puts_the_ambience_into_its_folder(out: Path) -> None:
    render.build(KNOCK._replace(family=SCENERY), 1, out)
    assert (out / "ambience/knock.wav").exists()


@pytest.mark.usefixtures("fake")
def test_does_not_count_the_files_of_a_listening_round(
    out: Path, capsys: pytest.CaptureFixture[str]
) -> None:
    (out / "round-1").mkdir(parents=True)
    (out / "round-1/city.mp3").touch()
    render.render([KNOCK])
    assert "the modern set: 1 files" in capsys.readouterr().out


def test_numbers_the_files_of_variants(out: Path) -> None:
    render.render([KNOCK._replace(variants=2)])
    assert sorted(path.name for path in out.iterdir()) == [
        "knock-1.wav",
        "knock-2.wav",
    ]


@pytest.mark.usefixtures("out")
def test_names_why_a_sound_fails(
    fake: FakePrograms, capsys: pytest.CaptureFixture[str]
) -> None:
    fake.momentary = -10.0
    render.render([KNOCK])
    assert "FAILED: knock.wav: loudness -10.0 LUFS" in capsys.readouterr().out


@pytest.mark.usefixtures("out")
def test_fails_variants_that_sound_alike(capsys: pytest.CaptureFixture[str]) -> None:
    render.render([KNOCK._replace(variants=2)])
    assert "knock-1 and knock-2 sound alike" in capsys.readouterr().out


@pytest.mark.usefixtures("out")
def test_prints_the_size_of_the_whole_set(capsys: pytest.CaptureFixture[str]) -> None:
    render.render([KNOCK])
    assert "the modern set: 1 files, 0.0 MB of 30 MB" in capsys.readouterr().out


@pytest.mark.usefixtures("out")
def test_exits_with_1_after_a_failure(
    monkeypatch: pytest.MonkeyPatch, fake: FakePrograms
) -> None:
    fake.momentary = -10.0
    monkeypatch.setattr(registry, "select", lambda _names: [KNOCK])
    assert render.main(["knock"]) == 1


@pytest.mark.usefixtures("out")
def test_exits_with_0_after_an_audition(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.setattr(registry, "select", lambda _names: [KNOCK])
    monkeypatch.setattr(audition, "write", lambda *_arguments: [])
    assert render.main(["--audition", "knock"]) == 0


def test_begins_and_ends_a_sound_without_a_step(
    out: Path, fake: FakePrograms, monkeypatch: pytest.MonkeyPatch
) -> None:
    fake.audio = np.full((4800, 2), 0.5, np.float32)
    written: list[np.ndarray] = []

    def write(audio: np.ndarray, _folder: Path, _stem: str, **_loop: bool) -> Path:
        written.append(audio)
        out.mkdir(exist_ok=True)
        (out / "knock.wav").write_bytes(b"RIFF")
        return out / "knock.wav"

    monkeypatch.setattr(files, "write", write)
    monkeypatch.setattr(files, "leveled", lambda _audio, _loudness: fake.audio)
    render.build(KNOCK, 1, out)
    assert (written[0][0, 0], written[0][-1, 0], written[0][2400, 0]) == (0, 0, 0.5)


def test_keeps_one_period_of_a_loop(
    out: Path, fake: FakePrograms, monkeypatch: pytest.MonkeyPatch
) -> None:
    fake.audio = np.zeros((3 * 4800, 2), np.float32)
    monkeypatch.setattr(files, "leveled", lambda _audio, _loudness: fake.audio)
    lengths: list[int] = []

    def write(audio: np.ndarray, _folder: Path, _stem: str, **_loop: bool) -> Path:
        lengths.append(len(audio))
        out.mkdir(exist_ok=True)
        (out / "knock.mp3").write_bytes(b"ID3")
        return out / "knock.mp3"

    monkeypatch.setattr(files, "write", write)
    monkeypatch.setattr(files, "heard", lambda _path, _channels, **_loop: good())
    render.build(KNOCK._replace(family=AMBIENCE), 1, out)
    assert lengths == [4800]


@pytest.mark.usefixtures("out")
def test_fails_a_set_that_got_too_large(
    monkeypatch: pytest.MonkeyPatch, capsys: pytest.CaptureFixture[str]
) -> None:
    monkeypatch.setattr(checks, "MOST_SET", 1)
    render.render([KNOCK])
    assert "FAILED: the files of the modern set" in capsys.readouterr().out


@pytest.mark.usefixtures("out")
def test_exits_with_1_after_a_failed_audition(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    monkeypatch.setattr(registry, "select", lambda _names: [KNOCK])
    monkeypatch.setattr(audition, "write", lambda *_arguments: ["it clips"])
    assert render.main(["--audition", "knock"]) == 1


@pytest.mark.usefixtures("out")
def test_checks_the_shipped_files_when_asked() -> None:
    assert render.main(["--check"]) == 0

"""The steps of render.py, with fakes for sfizz and ffmpeg."""

import sys
from pathlib import Path
from types import ModuleType

import numpy as np
import pytest
from mutagen.id3 import ID3

import measure
import orchestra
import render
import sampler
import score
from fakes import FakePrograms, tone
from studio import Mix, Track
from synth import Clap, Timbre


@pytest.fixture
def out(monkeypatch: pytest.MonkeyPatch, tmp_path: Path) -> Path:
    monkeypatch.setattr(render, "OUT", tmp_path)
    return tmp_path


@pytest.fixture
def tiny(monkeypatch: pytest.MonkeyPatch) -> ModuleType:
    """A piece of two bars, so that the fakes need only a few seconds of sound."""

    def compose() -> score.Score:
        piece = score.Score(
            [("A", "G"), ("B", "G")], lambda _bar, _bars: 120, swing=0, seed=1
        )
        piece.line("flute", 0, "G4 4|D5 4", 60)
        return piece

    module = ModuleType("pieces.tiny")
    module.__dict__.update(
        compose=compose, TITLE="Tiny", MIX=Mix({"flute": Track(Timbre(), -20)})
    )
    monkeypatch.setitem(sys.modules, "pieces.tiny", module)
    return module


@pytest.fixture
def recorded(monkeypatch: pytest.MonkeyPatch, tiny: ModuleType) -> list[str]:
    """The same piece with recordings, and the instruments that were played."""
    track = Track(score.Instrument("flute", 73, 100, 64), -20)
    tiny.__dict__["MIX"] = Mix({"flute": track})
    played: list[str] = []

    def play(_track: object, instrument: Path, _skip: float) -> np.ndarray:
        played.append(instrument.read_text())
        return tone(3)

    monkeypatch.setattr(orchestra, "text", lambda instrument, _: instrument.part)
    monkeypatch.setattr(sampler, "play", play)
    return played


@pytest.mark.usefixtures("out", "tiny")
def test_needs_only_ffmpeg_besides_the_python_libraries(fake: FakePrograms) -> None:
    render.render("tiny")
    assert {command[0] for command in fake.commands} == {"ffmpeg"}


@pytest.mark.usefixtures("fake", "tiny")
def test_leaves_the_notes_and_the_sound(out: Path) -> None:
    render.render("tiny")
    left = {path.name for path in (out / "tiny").iterdir()}
    assert left == {"tiny.mid", "tiny.mp3", "tiny.wav"}


@pytest.mark.usefixtures("fake", "tiny")
def test_tags_the_mp3_with_the_title_of_the_script(out: Path) -> None:
    render.render("tiny")
    assert str(ID3(out / "tiny" / "tiny.mp3")["TIT2"]) == "Tiny"


@pytest.mark.usefixtures("out", "tiny")
def test_encodes_the_mp3_with_192_kbit(fake: FakePrograms) -> None:
    render.render("tiny")
    command = next(words for words in fake.commands if "libmp3lame" in words)
    assert command[command.index("-b:a") + 1] == "192k"


@pytest.mark.usefixtures("fake", "out", "tiny")
def test_checks_the_length_of_a_piece(capsys: pytest.CaptureFixture[str]) -> None:
    render.render("tiny")
    assert "FAILED: lasts 0:05 instead of 4:00 to 5:00" in capsys.readouterr().out


@pytest.mark.usefixtures("fake", "out")
def test_lets_sfizz_play_a_part_with_a_recorded_instrument(recorded: list[str]) -> None:
    render.render("tiny")
    assert recorded == ["flute"]


@pytest.mark.usefixtures("fake", "recorded")
def test_leaves_no_file_of_an_instrument(out: Path) -> None:
    render.render("tiny")
    assert not list((out / "tiny").glob("*.sfz"))


@pytest.mark.usefixtures("fake", "out")
def test_leaves_the_drums_out_of_the_notes_at_the_edges(
    tiny: ModuleType, capsys: pytest.CaptureFixture[str]
) -> None:
    tiny.__dict__["MIX"] = Mix({"flute": Track(Clap(), -20)})
    render.render("tiny")
    assert "LUFS, notes \n" in capsys.readouterr().out


@pytest.mark.usefixtures("fake", "out", "tiny")
def test_fails_a_piece_that_is_too_short() -> None:
    assert render.render("tiny") is False


@pytest.mark.usefixtures("fake", "out", "tiny")
def test_reports_the_sections_of_a_piece(capsys: pytest.CaptureFixture[str]) -> None:
    render.render("tiny")
    assert "loudest section" in capsys.readouterr().out


@pytest.mark.usefixtures("fake", "out", "tiny")
def test_reports_which_part_leads_each_section(
    capsys: pytest.CaptureFixture[str],
) -> None:
    render.render("tiny")
    assert "A                 flute 100%" in capsys.readouterr().out


@pytest.mark.usefixtures("fake", "tiny")
def test_keeps_the_tracks_if_told(out: Path) -> None:
    render.render("tiny", tracks=True)
    assert np.load(out / "tiny" / "tracks" / "flute.npy").shape[1] == 2


@pytest.mark.usefixtures("fake", "tiny")
def test_removes_the_tracks_of_an_earlier_render(out: Path) -> None:
    render.render("tiny", tracks=True)
    render.render("tiny")
    assert not (out / "tiny" / "tracks").exists()


def test_writes_a_signal_as_wav_with_16_bit(fake: FakePrograms, tmp_path: Path) -> None:
    render.encode_signal(tmp_path / "mix.f32", tmp_path / "signal.wav", ())
    command = fake.commands[-1]
    assert command[command.index("-c:a") + 1] == "pcm_s16le"


@pytest.mark.usefixtures("out")
def test_passes_a_signal_that_is_short(fake: FakePrograms, tiny: ModuleType) -> None:
    tiny.__dict__["SIGNAL"] = True
    fake.audio[-measure.RATE :] = 0
    assert render.render("tiny") is True


@pytest.mark.parametrize(("passed", "code"), [(True, 0), (False, 1)])
def test_ends_with_the_result_of_the_checks(
    monkeypatch: pytest.MonkeyPatch, *, passed: bool, code: int
) -> None:
    monkeypatch.setattr(
        render, "render", lambda _name, *, tracks: passed and not tracks
    )
    monkeypatch.setattr("sys.argv", ["render.py", "metropolis-night"])
    with pytest.raises(SystemExit) as ending:
        render.main()
    assert ending.value.code == code

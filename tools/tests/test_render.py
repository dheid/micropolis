"""The steps of render.py, with fakes for Ardour, FluidSynth and ffmpeg."""

import sys
from pathlib import Path
from types import ModuleType

import mido
import numpy as np
import pytest
from mutagen.id3 import ID3

import measure
import render
import score
from fakes import FakePrograms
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
        compose=compose, TITLE="Tiny", INSTRUMENTS=[score.Instrument("flute", 73, 1, 1)]
    )
    monkeypatch.setitem(sys.modules, "pieces.tiny", module)
    return module


@pytest.fixture
def digital(tiny: ModuleType) -> ModuleType:
    """The same piece with a mix, so that our own synthesizer plays it."""
    del tiny.__dict__["INSTRUMENTS"]
    tiny.__dict__["MIX"] = Mix({"flute": Track(Timbre(), -20)})
    return tiny


@pytest.mark.usefixtures("out", "digital")
def test_needs_no_ardour_for_a_piece_with_a_mix(fake: FakePrograms) -> None:
    render.render("tiny")
    assert {command[0] for command in fake.commands} == {"ffmpeg"}


@pytest.mark.usefixtures("fake", "digital")
def test_leaves_the_same_files_of_a_piece_with_a_mix(out: Path) -> None:
    render.render("tiny")
    left = {path.name for path in (out / "tiny").iterdir()}
    assert left == {"tiny.mid", "tiny.mp3", "tiny.wav"}


@pytest.mark.usefixtures("fake", "digital")
def test_tags_the_mp3_with_the_title_of_the_script(out: Path) -> None:
    render.render("tiny")
    assert str(ID3(out / "tiny" / "tiny.mp3")["TIT2"]) == "Tiny"


@pytest.mark.usefixtures("out", "digital")
def test_encodes_the_mp3_with_192_kbit(fake: FakePrograms) -> None:
    render.render("tiny")
    command = next(words for words in fake.commands if "libmp3lame" in words)
    assert command[command.index("-b:a") + 1] == "192k"


@pytest.mark.usefixtures("fake", "out", "digital")
def test_checks_a_piece_with_a_mix(capsys: pytest.CaptureFixture[str]) -> None:
    render.render("tiny")
    assert "FAILED: lasts 0:05 instead of 4:00 to 5:00" in capsys.readouterr().out


@pytest.mark.usefixtures("fake", "out", "digital")
def test_compares_only_ardour_with_fluidsynth(
    capsys: pytest.CaptureFixture[str],
) -> None:
    render.render("tiny")
    assert "Ardour" not in capsys.readouterr().out


@pytest.mark.usefixtures("out")
def test_lets_fluidsynth_play_the_soundfont_in_a_mix(
    fake: FakePrograms, digital: ModuleType
) -> None:
    track = Track(score.Instrument("flute", 73, 100, 64), -20)
    digital.__dict__["MIX"] = Mix({"flute": track})
    render.render("tiny")
    assert [c[0] for c in fake.commands].count("fluidsynth") == 1


@pytest.mark.usefixtures("fake", "out")
def test_leaves_the_drums_of_a_mix_out_of_the_notes_at_its_edges(
    digital: ModuleType, capsys: pytest.CaptureFixture[str]
) -> None:
    digital.__dict__["MIX"] = Mix({"flute": Track(Clap(), -20)})
    render.render("tiny")
    assert "LUFS, notes \n" in capsys.readouterr().out


@pytest.mark.usefixtures("fake", "out", "tiny")
def test_fails_a_piece_that_is_too_short() -> None:
    assert render.render("tiny") is False


@pytest.mark.usefixtures("fake", "out", "tiny")
def test_reports_the_sections_of_a_piece(capsys: pytest.CaptureFixture[str]) -> None:
    render.render("tiny")
    assert "loudest section" in capsys.readouterr().out


@pytest.mark.usefixtures("fake", "out", "digital")
def test_reports_which_part_leads_each_section(
    capsys: pytest.CaptureFixture[str],
) -> None:
    render.render("tiny")
    assert "A                 flute 100%" in capsys.readouterr().out


@pytest.mark.parametrize("kind", ["tiny", "digital"])
@pytest.mark.usefixtures("fake")
def test_keeps_the_tracks_if_told(
    request: pytest.FixtureRequest, out: Path, kind: str
) -> None:
    request.getfixturevalue(kind)
    render.render("tiny", tracks=True)
    assert np.load(out / "tiny" / "tracks" / "flute.npy").shape[1] == 2


@pytest.mark.usefixtures("fake", "digital")
def test_removes_the_tracks_of_an_earlier_render(out: Path) -> None:
    render.render("tiny", tracks=True)
    render.render("tiny")
    assert not (out / "tiny" / "tracks").exists()


@pytest.mark.usefixtures("fake", "tiny")
def test_leaves_no_session_and_no_wav_of_ardour_behind(out: Path) -> None:
    render.render("tiny")
    left = {path.name for path in (out / "tiny").iterdir()}
    assert left == {"tiny.mid", "tiny.mp3", "tiny.wav"}


def test_writes_a_signal_as_wav_with_16_bit_without_the_lead_in(
    fake: FakePrograms, tmp_path: Path
) -> None:
    render.encode_signal(tmp_path / "ardour.wav", tmp_path / "signal.wav")
    command = fake.commands[-1]
    assert [command[command.index(flag) + 1] for flag in ("-ss", "-c:a")] == [
        "60.25",
        "pcm_s16le",
    ]


@pytest.mark.usefixtures("out")
def test_passes_a_signal_that_is_short(fake: FakePrograms, tiny: ModuleType) -> None:
    tiny.__dict__["SIGNAL"] = True
    fake.audio[-measure.RATE :] = 0
    assert render.render("tiny") is True


def test_tries_again_when_the_export_blocks(fake: FakePrograms, tmp_path: Path) -> None:
    fake.blocked_exports = 1
    render.export(tmp_path, mido.MidiFile())
    assert [c[0] for c in fake.commands].count("ardour9-export") == 2


def test_gives_up_when_every_export_blocks(fake: FakePrograms, tmp_path: Path) -> None:
    fake.blocked_exports = render.EXPORT_ATTEMPTS
    with pytest.raises(SystemExit, match="blocked in every attempt"):
        render.export(tmp_path, mido.MidiFile())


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

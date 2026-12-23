"""The sketches of the leitmotif."""

from pathlib import Path

import mido
import pytest

import leitmotif_sketches
import render
import score


def ringing(sketch: leitmotif_sketches.Sketch, folder: Path) -> float:
    piece = leitmotif_sketches.compose(sketch)
    piece.write(folder / "sketch.mid", [leitmotif_sketches.PIANO])
    end = score.LEAD_IN + score.START + piece.seconds(len(piece.bars) * score.BEATS)
    return float(round(mido.MidiFile(folder / "sketch.mid").length - end, 2))


def test_every_file_goes_on_until_the_last_chord_has_died_away(tmp_path: Path) -> None:
    """FluidSynth stops at the last event, which cut the chord off."""
    found = {ringing(sketch, tmp_path) for sketch in leitmotif_sketches.SKETCHES}
    assert found == {leitmotif_sketches.RINGING}


@pytest.mark.usefixtures("fake")
def test_writes_all_sketches_into_one_file(
    monkeypatch: pytest.MonkeyPatch, tmp_path: Path
) -> None:
    monkeypatch.setattr(render, "OUT", tmp_path)
    leitmotif_sketches.main()
    assert (tmp_path / "leitmotif" / "leitmotif-sketches.mp3").exists()

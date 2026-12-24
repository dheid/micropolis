"""Chords, melodies and the notes of a piece."""

import importlib
from pathlib import Path

import mido
import pytest

import score


def a_piece(chords: str) -> score.Score:
    return score.Score([("A", chords)], lambda _bar, _bars: 120, swing=0, seed=1)


def test_names_the_bass_and_the_tones_of_a_chord() -> None:
    assert score.chord("D/F#") == (6, [2, 6, 9, 4])


@pytest.mark.parametrize(("name", "tones"), [("Em", [4, 7, 11]), ("D#dim", [3, 6, 9])])
def test_knows_plain_dark_chords(name: str, tones: list[int]) -> None:
    assert score.chord(name)[1] == tones


def test_rejects_a_melody_with_a_missing_beat() -> None:
    with pytest.raises(ValueError, match="bar 2"):
        list(score.melody("G4 4|G4 3"))


def test_the_same_seed_gives_the_same_piece(tmp_path: Path) -> None:
    piece = importlib.import_module("pieces.metropolis_night")
    files = [tmp_path / "first.mid", tmp_path / "second.mid"]
    for file in files:
        piece.compose().write(file, piece.INSTRUMENTS)
    assert mido.MidiFile(files[0]).tracks == mido.MidiFile(files[1]).tracks


def test_keeps_the_notes_as_written_without_the_deviations() -> None:
    piece = score.Score([("A", "G")], lambda _bar, _bars: 90, swing=0.09, seed=1)
    piece.line("flute", 0, "G4 .5 r 3.5", 60)
    assert piece.written() == [("flute", 0, 0.48, 67)]


def test_names_the_notes_that_sound_between_two_times() -> None:
    piece = a_piece("G|G")
    touch = score.Touch(jitter=0)
    piece.line("flute", 0, "G4 1 A4 2 B4 1|D5 4", 60, touch)
    assert piece.sounding(0.5, 1.5) == ["A4"]


def test_sorts_sounding_notes_from_low_to_high_and_leaves_parts_out() -> None:
    piece = a_piece("G")
    for part, note in (("flute", "G4"), ("bass", "Bb2"), ("drums", "C2")):
        piece.line(part, 0, f"{note} 4", 60, score.Touch(jitter=0))
    assert piece.sounding(0, 1, without=["drums"]) == ["A#2", "G4"]


def test_strikes_the_soft_keys_of_a_part_harder() -> None:
    velocities = []
    for keys in ((), (score.SoftKeys(67, 69, 1.5),)):
        piece = a_piece("G")
        piece.strike_harder("piano", keys)
        piece.note("piano", score.Stroke(0, 1, 67, 60), jitter=0)
        velocities.append(piece.notes("piano")[0].velocity)
    assert velocities[1] - velocities[0] == 30


def test_bends_a_part(tmp_path: Path) -> None:
    piece = a_piece("G")
    piece.line("flute", 0, "G4 4", 60)
    piece.bend("flute", 0, 100)
    piece.write(tmp_path / "bend.mid", [score.Instrument("flute", 73, 67, 70)])
    pitches = [
        m.pitch
        for m in mido.MidiFile(tmp_path / "bend.mid").tracks[0]
        if m.type == "pitchwheel"
    ]
    assert pitches == [100]


def test_moves_the_voices_of_a_chord_as_little_as_possible() -> None:
    chosen = [(60, 64, 67), (59, 62, 67), (62, 67, 71)]
    assert score.closest(chosen, {7, 11, 2}, (60, 64, 67), 0) == (59, 62, 67)


def test_writes_the_strokes_of_a_drum_in_sixteenths() -> None:
    piece = a_piece("G|G")
    score.steps(piece, "snare", 1, "....X..g")
    assert [beat for _, beat, _, _ in piece.written()] == [5, 5.75]


def test_leaves_out_a_tone_a_semitone_below_a_long_note() -> None:
    harmony = score.Harmony(a_piece("Cmaj7"), {"A": "C5 4"})
    assert harmony(0) == [(0, [0, 4, 7], 0, 4)]

"""The players that every piece with digital sounds needs."""

from pathlib import Path

import mido
import pytest

import arrange
from arrange import LEADING, Band, Drum, Hit
from score import EXPRESSION, Instrument, Score


def song(chords: str) -> Score:
    return Score([("A", chords)], lambda _bar, _bars: 120, swing=0, seed=1)


def test_leaves_the_root_to_the_bass() -> None:
    notes = arrange.voicing([7, 11, 2, 6, 9], 55, None)
    assert 7 not in {note % 12 for note in notes}


def test_moves_to_the_nearest_notes_of_the_next_chord() -> None:
    first = arrange.voicing([0, 4, 7], 55, None)
    second = arrange.voicing([9, 0, 4], 55, first)
    assert sum(abs(a - b) for a, b in zip(first, second, strict=True)) <= 4


def test_strikes_each_chord_of_a_bar_in_the_rhythm() -> None:
    score = song("G Am7")
    Band(score, {}).chords("keys", 0, [Hit(0, 1, 60), Hit(2.5, 1, 60)])
    starts = sorted({beat for _, beat, _, _ in score.written()})
    assert [round(beat, 1) for beat in starts if round(beat % 0.5, 3) == 0] == [0, 2.5]


def test_ends_a_chord_where_the_next_one_begins() -> None:
    score = song("G Am7")
    Band(score, {}).chords("keys", 0, [Hit(0, 4, 60)])
    assert max(beat + length for _, beat, length, _ in score.written()) < 2.1


def test_plays_a_pattern_on_the_notes_of_the_chord() -> None:
    score = song("G")
    Band(score, {}).gears("marimba", 0, "0--3", 60)
    (_, _, _, low), (_, _, _, high) = score.written()
    assert high == low + 12


def test_lets_the_notes_of_a_slow_gear_ring_until_the_chord_changes() -> None:
    score = song("G C")
    Band(score, {}).gears("keys", 0, "0-----1-", 60, held=1.5)
    assert [length for _, _, length, _ in score.written()] == [1.5, 0.5]


def test_leaves_out_a_tone_that_rubs_against_the_melody() -> None:
    score = song("Cmaj7")
    Band(score, {"A": "C5 4"}).gears("marimba", 0, "012", 60)
    assert 11 not in {note % 12 for _, _, _, note in score.written()}


def test_leads_the_bass_to_the_next_chord() -> None:
    score = song("G|C")
    Band(score, {}).bass(0, [Hit(0, 1, 80)], [0], 28)
    Band(score, {}).bass(0, [Hit(3.5, 0.5, 80)], [LEADING], 28)
    assert [note for _, _, _, note in score.written()] == [31, 35]


@pytest.mark.parametrize(("above", "note"), [(7, 38), (10, 42)])
def test_keeps_the_bass_to_the_chord(above: int, note: int) -> None:
    score = song("Gmaj7")
    Band(score, {}).bass(0, [Hit(0, 1, 80)], [above], 28)
    assert score.written()[0][3] == note


def test_replaces_the_pattern_of_a_drum_in_a_fill() -> None:
    score = song("G|G")
    patterns = {"A": {"kick": ["x..............."]}}
    arrange.drums(score, patterns, {("A", 1): {"kick": "....x..........."}})
    assert [beat for _, beat, _, _ in score.written()] == [0, 5]


def test_plays_the_drums_of_a_kit_on_their_keys() -> None:
    score = song("G")
    patterns = {"A": {"snare": ["....x..........."]}}
    arrange.drums(score, patterns, {}, {"snare": 38})
    assert [number for _, _, _, number in score.written()] == [38]


def test_rolls_a_chord_as_slowly_as_asked() -> None:
    score = song("G")
    Band(score, {}).chords("piano", 0, [Hit(1, 1, 60)], roll=0.1)
    starts = [round(beat, 2) for _, beat, _, _ in score.written()]
    assert starts == [1, 1.1, 1.2]


def test_puts_a_lower_voice_on_a_tone_of_the_chord_below_the_melody() -> None:
    score = song("C|G Am7")
    text = "r 1 G4 3|D5 2 E5 2"
    assert arrange.close_voice(score, 0, text, 1) == "r 1 E4 3|B4 2 C5 2"


def test_puts_the_second_voice_below_the_first_one() -> None:
    assert arrange.close_voice(song("C"), 0, "G4 4", 2) == "D4 4"


def test_strikes_a_drum_that_is_tuned_once() -> None:
    score = song("G|G")
    arrange.beat(score, "timpani", Drum("A", 1, 2, "G2", 60))
    assert score.written() == [("timpani", 6, 1.9, 43)]


def test_rolls_a_drum_that_is_tuned_louder_and_louder() -> None:
    score = song("G")
    arrange.beat(score, "timpani", Drum("A", 0, 0, "G2", 100, roll=2))
    notes = score.notes("timpani")
    assert (len(notes), notes[0].velocity < notes[-1].velocity - 40) == (16, True)


def test_moves_the_loudness_of_a_part_in_straight_lines(tmp_path: Path) -> None:
    score = song("G")
    score.line("strings", 0, "G4 4", 60)
    arrange.swell(score, "strings", ((0, 40), (0.5, 80)))
    path = tmp_path / "strings.mid"
    score.write(path, [Instrument("strings", 49, 100, 64)])
    levels = [
        message.value
        for message in mido.MidiFile(path).tracks[0]
        if message.type == "control_change" and message.control == EXPRESSION
    ]
    assert levels[-5:] == [40, 50, 60, 70, 80]

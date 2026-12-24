"""The motors of arrange.py: figures that run through a piece."""

import pytest

from arrange import Motor, motors
from score import Score

FORM = [("A", "Em|F"), ("B", "G")]


def played(motor: Motor, bars: list[str]) -> list[tuple[str, float, float, int]]:
    score = Score(FORM, lambda _bar, _bars: 120, swing=0, seed=1)
    motors(score, {"low": motor}, {"A": {"low": bars}}, {})
    return score.written()


def test_follows_the_root_of_each_bar() -> None:
    written = played(Motor(28), ["0 . . ."])
    assert [note[3] for note in written] == [28, 29]


def test_divides_a_bar_by_the_number_of_its_cells() -> None:
    written = played(Motor(28), ["0 0 0", ""])
    assert [note[1] for note in written] == pytest.approx([0, 4 / 3, 8 / 3])


def test_stacks_a_chord_on_every_stroke() -> None:
    written = played(Motor(28, stack=(0, 1, 6)), ["3 .", ""])
    assert [note[3] for note in written] == [31, 32, 37]


def test_holds_a_stroke_for_several_cells() -> None:
    written = played(Motor(28, held=0.5), ["0:3 . . 0", ""])
    assert [note[2] for note in written] == [1.5, 0.5]


def test_leaves_a_drum_on_its_key() -> None:
    written = played(Motor(36, drum=True), ["0 7"])
    assert [note[3] for note in written] == [36, 43, 36, 43]


def test_strikes_accents_harder() -> None:
    score = Score(FORM, lambda _bar, _bars: 120, swing=0, seed=1)
    motors(score, {"low": Motor(28)}, {"A": {"low": ["0! 0", ""]}}, {})
    hard, soft = score.notes("low")
    assert hard.velocity > soft.velocity + 20


def test_plays_a_fill_instead_of_the_pattern() -> None:
    score = Score(FORM, lambda _bar, _bars: 120, swing=0, seed=1)
    motors(score, {"low": Motor(28)}, {"A": {"low": ["0"]}}, {("A", 1): {"low": "12"}})
    assert [note[3] for note in score.written()] == [28, 41]

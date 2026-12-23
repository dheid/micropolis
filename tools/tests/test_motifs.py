"""The disguises of a motif."""

import pytest

import score

MOTIF = "G4 .5 A4 .5 B4 1 D5 2"


@pytest.mark.parametrize(
    ("found", "expected"),
    [
        (score.step(MOTIF, 1, "G"), "A4 0.5 B4 0.5 C5 1 E5 2"),
        (score.step("C#4 4", 1, "G"), "D#4 4"),
        (score.step("A4 4", 1, "F"), "Bb4 4"),
        (score.invert(MOTIF, "G"), "G4 0.5 F#4 0.5 E4 1 C4 2"),
        (score.backwards("G4 1 r 1 B4 2|D5 4"), "D5 4|B4 2 r 1 G4 1"),
        (score.stretch(MOTIF, 2), "G4 1 A4 1 B4 2|D5 4"),
        (score.stretch("G4 2 r 2", 1.5), "G4 3 r 1|r 4"),
        (score.octaves("G4 2 r 2", -1), "G3 2 r 2"),
    ],
    ids=[
        "on another step of the key",
        "outside the key",
        "in a flat key",
        "upside down",
        "backwards",
        "stretched",
        "filled with a rest",
        "in another octave",
    ],
)
def test_disguises_a_motif(found: str, expected: str) -> None:
    assert found == expected


def test_refuses_to_stretch_a_note_across_a_bar_line() -> None:
    with pytest.raises(ValueError, match="crosses a bar line"):
        score.stretch("G4 1 A4 2 r 1", 2)

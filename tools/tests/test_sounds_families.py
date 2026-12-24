"""The families of the sounds and the document that decides them."""

import re
from pathlib import Path

import pytest

from sounds import audition, families
from sounds.families import Family

DOCUMENT = Path(__file__).resolve().parents[2] / "docs/SOUND_DIRECTION.md"
EVERY = [each for each in vars(families).values() if isinstance(each, Family)]


def row(name: str) -> list[str]:
    """The cells of the table of the families: name, loudness, heard, length, ears."""
    for line in DOCUMENT.read_text(encoding="utf-8").splitlines():
        cells = [cell.strip(" *`") for cell in line.split("|")[1:-1]]
        if cells and cells[0] == name:
            return cells
    return ["", "", "", "", ""]


def number(cell: str) -> float:
    found = re.search(r"-?\d+(\.\d+)?", cell.replace("\N{MINUS SIGN}", "-"))
    return float(found[0]) if found else 0


@pytest.mark.parametrize("family", EVERY, ids=[each.name for each in EVERY])
def test_agrees_with_the_document(family: Family) -> None:
    _, loudness, heard, longest, ears = row(family.name)[:5]
    assert (number(loudness), number(heard), number(longest), ears == "mono") == (
        family.loudness,
        audition.as_heard(family.loudness),
        family.longest,
        family.mono,
    )

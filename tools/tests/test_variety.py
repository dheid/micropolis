"""The tables of docs/MUSIC_DIRECTION.md keep the rules of variety that stand there.

Neighbours are pieces that can follow each other in the game. Two approved pieces are
not compared, because they are not changed any more.
"""

import itertools
import re
from collections import Counter
from collections.abc import Iterator
from pathlib import Path
from typing import NamedTuple

import pytest

DIRECTION = Path(__file__).parents[2] / "docs/MUSIC_DIRECTION.md"
COLUMNS = 9
CLASSES = ("village", "town", "city", "capital", "metropolis", "megalopolis")
TIMES = ("dawn", "day", "dusk", "night")
SEASONS = ("spring", "summer", "autumn", "winter")
# composed before the rules
APPROVED = {"village-day", "village-day-2", "metropolis-night"}
DRUMS = {
    "electronic kit",
    "drum kit",
    "jazz kit",
    "dusty kit",
    "marching drums",
    "brushes",
    "hand percussion",
    "drum machine",
    "timpani",
}
MOST = (
    dict.fromkeys(["strings", "piano"], 10)
    | dict.fromkeys(["synth bass", "acoustic bass", "finger bass", "slap bass"], 7)
    | dict.fromkeys(["fretless bass", "contrabass", "tuba"], 7)
    | dict.fromkeys(DRUMS, 5)
    | {"vibraphone": 6, "pad": 5, "FM piano": 3, "glass": 2, "bell": 2}
)
SHARED = 2  # players
TEMPO = 4  # beats per minute


class Piece(NamedTuple):
    """A row of a table."""

    genre: str
    key: str
    tempo: int
    players: frozenset[str]
    lead: str

    def style(self) -> str:
        """The word before the colon."""
        return self.genre.split(":")[0]


def _pieces() -> dict[str, Piece]:
    rows = (line.strip("| ").split("|") for line in DIRECTION.read_text().splitlines())
    cells = [[cell.strip() for cell in row] for row in rows if len(row) == COLUMNS]
    # the start music has rules of its own
    return {
        name.strip("`"): Piece(
            genre,
            re.split(" →|,", key)[0],
            int(tempo.split(",")[0]),
            frozenset(_player(player) for player in players.split(";")[0].split(",")),
            re.split(",| with", leads)[0],
        )
        for name, genre, key, tempo, players, leads, *_ in cells
        if name.startswith("`") and name != "`start`"
    }


def _player(name: str) -> str:
    """Two ways to play the same instrument are one player."""
    return re.sub("^(fast|slow|tremolo|second) ", "", name.strip())


PIECES = _pieces()


def _neighbours() -> Iterator[tuple[str, str]]:
    following = [
        *((f"{c}-{t}", f"{c}-{n}") for c in CLASSES for t, n in _circle(TIMES)),
        # until there are pieces for dawn and dusk
        *((f"{c}-day", f"{c}-night") for c in CLASSES),
        *(
            (f"{c}-{t}", f"{n}-{t}")
            for c, n in itertools.pairwise(CLASSES)
            for t in TIMES
        ),
        *((f"season-{s}", f"season-{n}") for s, n in _circle(SEASONS)),
        *((f"season-{s}-night", f"season-{n}-night") for s, n in _circle(SEASONS)),
        *((f"season-{s}", f"season-{s}-night") for s in SEASONS),
        *((f"{c}-{t}", f"{c}-{t}") for c in CLASSES for t in TIMES),
    ]
    for first, second in following:
        for pair in itertools.product(_versions(first), _versions(second)):
            if pair[0] != pair[1] and not APPROVED.issuperset(pair):
                yield pair


def _circle(names: tuple[str, ...]) -> Iterator[tuple[str, str]]:
    return zip(names, names[1:] + names[:1], strict=True)


def _versions(name: str) -> list[str]:
    return [version for version in (name, f"{name}-2") if version in PIECES]


NEIGHBOURS = sorted(set(_neighbours()))


@pytest.fixture(params=NEIGHBOURS, ids=" and ".join)
def pair(request: pytest.FixtureRequest) -> tuple[Piece, Piece]:
    first, second = request.param
    return PIECES[first], PIECES[second]


def test_finds_the_pieces() -> None:
    assert {"village-day", "season-winter-night", "disaster-fire"} <= PIECES.keys()


def test_gives_every_piece_a_genre_of_its_own() -> None:
    assert len({piece.genre for piece in PIECES.values()}) == len(PIECES)


def test_repeats_a_style_at_most_four_times() -> None:
    assert max(Counter(piece.style() for piece in PIECES.values()).values()) <= 4


def test_repeats_a_first_lead_at_most_three_times() -> None:
    assert max(Counter(piece.lead for piece in PIECES.values()).values()) <= 3


@pytest.mark.parametrize(("player", "most"), sorted(MOST.items()))
def test_does_not_use_a_player_by_default(player: str, most: int) -> None:
    # a disaster piece uses strings and piano for their hard attack, not by default
    pieces = [piece for name, piece in PIECES.items() if "disaster" not in name]
    assert sum(player in piece.players for piece in pieces) <= most


def test_neighbours_share_few_players(pair: tuple[Piece, Piece]) -> None:
    assert len(pair[0].players & pair[1].players) <= SHARED


def test_neighbours_differ_in_bass_or_drums(pair: tuple[Piece, Piece]) -> None:
    shared = pair[0].players & pair[1].players
    basses = {player for player in shared if player.endswith("bass")} | shared & {
        "tuba"
    }
    assert not (basses and shared & DRUMS)


def test_neighbours_differ_in_style(pair: tuple[Piece, Piece]) -> None:
    assert pair[0].style() != pair[1].style()


def test_neighbours_differ_in_lead(pair: tuple[Piece, Piece]) -> None:
    assert pair[0].lead != pair[1].lead


def test_neighbours_differ_in_tempo(pair: tuple[Piece, Piece]) -> None:
    assert abs(pair[0].tempo - pair[1].tempo) >= TEMPO


@pytest.mark.parametrize(
    ("first", "second"),
    [
        (first, second)
        for first, second in NEIGHBOURS
        # day and night of a class may share it, those of a season do
        if not ("-day" in first and "night" in second)
        and PIECES[first].key != "as by day"
    ],
)
def test_neighbours_differ_in_key(first: str, second: str) -> None:
    assert PIECES[first].key != PIECES[second].key

"""Every piece composes, fits into Ardour and keeps its notes.

An approved piece must not change by accident, so approved_pieces.txt holds a
fingerprint of the MIDI messages of each one. A new piece adds its line there; the
failing test prints it.
"""

import hashlib
import importlib
from pathlib import Path
from types import ModuleType

import mido
import pytest

import session

MUSIC = Path(__file__).resolve().parent.parent / "music"
NAMES = sorted(path.stem for path in (MUSIC / "pieces").glob("*.py"))
APPROVED = dict(
    line.split()
    for line in (Path(__file__).parent / "approved_pieces.txt").read_text().splitlines()
    if line and not line.startswith("#")
)
CHANNELS = 16
DRUM_CHANNEL = 9
# the parts that keep a track of their own, and a channel each for those sharing the
# last one
MAX_PARTS = session.MAX_TRACKS - 1 + CHANNELS - 1


@pytest.fixture(params=NAMES)
def piece(request: pytest.FixtureRequest) -> ModuleType:
    return importlib.import_module(f"pieces.{request.param}")


def composed(piece: ModuleType, folder: Path) -> mido.MidiFile:
    path = folder / "piece.mid"
    piece.compose().write(path, piece.INSTRUMENTS)
    return mido.MidiFile(path)


def fingerprint(file: mido.MidiFile) -> str:
    text = "\n".join(str(message) for track in file.tracks for message in [*track, "-"])
    return hashlib.sha256(text.encode()).hexdigest()


def test_keeps_the_approved_notes(piece: ModuleType, tmp_path: Path) -> None:
    name = piece.__name__.rpartition(".")[2]
    found = fingerprint(composed(piece, tmp_path))
    assert APPROVED.get(name) == found, f"approved_pieces.txt: {name} {found}"


def test_gives_every_written_part_an_instrument(piece: ModuleType) -> None:
    written = {part for part, _, _, _ in piece.compose().written()}
    assert written <= {instrument.part for instrument in piece.INSTRUMENTS}


def test_has_no_more_parts_than_the_session_holds(piece: ModuleType) -> None:
    assert len(piece.INSTRUMENTS) <= MAX_PARTS


def test_leaves_the_drum_channel_to_drums_on_the_shared_track(
    piece: ModuleType,
) -> None:
    shared = piece.INSTRUMENTS[session.MAX_TRACKS - 1 :]
    channel_of_drums = shared[DRUM_CHANNEL : DRUM_CHANNEL + 1]
    assert all(instrument.drums for instrument in channel_of_drums)

"""Every piece composes, fits into Ardour and keeps its notes.

An approved piece must not change by accident, so approved_pieces.txt holds a
fingerprint of the MIDI messages and the mix of each one. A new piece adds its line
there; the failing test prints it.
"""

import hashlib
import importlib
from pathlib import Path
from types import ModuleType

import mido
import pytest

import session
from score import Instrument, Score
from studio import HIGHEST, Mix, Track
from synth import Timbre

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
    piece.compose().write(path, instruments(piece))
    return mido.MidiFile(path)


def instruments(piece: ModuleType) -> list[Instrument]:
    """Those of the piece, or one for each part of a mix, so that MIDI has them all."""
    if hasattr(piece, "MIX"):
        return [Instrument(part, 0, 1, 1) for part in piece.MIX.tracks]
    return list(piece.INSTRUMENTS)


def fingerprint(piece: ModuleType, folder: Path) -> str:
    """Of all notes, and of every setting of a mix.

    How the sounds of synth.py are made is pinned by test_synth.py and test_studio.py.
    """
    file = composed(piece, folder)
    text = "\n".join(str(message) for track in file.tracks for message in [*track, "-"])
    if hasattr(piece, "MIX"):
        # the approved pieces are older than this setting
        text += repr(piece.MIX).replace(f", high={HIGHEST}", "")
    return hashlib.sha256(text.encode()).hexdigest()


def test_keeps_the_approved_notes(piece: ModuleType, tmp_path: Path) -> None:
    name = piece.__name__.rpartition(".")[2]
    found = fingerprint(piece, tmp_path)
    assert APPROVED.get(name) == found, f"approved_pieces.txt: {name} {found}"


def test_gives_every_written_part_an_instrument(piece: ModuleType) -> None:
    written = {part for part, _, _, _ in piece.compose().written()}
    assert written <= {instrument.part for instrument in instruments(piece)}


def test_has_no_more_parts_than_the_session_holds(piece: ModuleType) -> None:
    assert len(getattr(piece, "INSTRUMENTS", [])) <= MAX_PARTS


def test_leaves_the_drum_channel_to_drums_on_the_shared_track(
    piece: ModuleType,
) -> None:
    shared = getattr(piece, "INSTRUMENTS", [])[session.MAX_TRACKS - 1 :]
    channel_of_drums = shared[DRUM_CHANNEL : DRUM_CHANNEL + 1]
    assert all(instrument.drums for instrument in channel_of_drums)


def test_notices_a_changed_sound(tmp_path: Path) -> None:
    score = Score([("A", "G")], lambda _bar, _bars: 120, swing=0, seed=1)
    score.line("pad", 0, "G4 4", 80)
    prints = set()
    for cutoff in (900, 901):
        piece = ModuleType("tiny")
        piece.__dict__["compose"] = lambda: score
        piece.__dict__["MIX"] = Mix({"pad": Track(Timbre(cutoff=cutoff), -20)})
        prints.add(fingerprint(piece, tmp_path))
    assert len(prints) == 2

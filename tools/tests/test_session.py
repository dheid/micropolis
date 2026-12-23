"""Putting the tracks of a MIDI file into a session of Ardour."""

import importlib
from pathlib import Path

import defusedxml.ElementTree
import mido
import pytest

import programs
import session


@pytest.fixture
def night(tmp_path: Path) -> mido.MidiFile:
    piece = importlib.import_module("pieces.metropolis_night")
    piece.compose().write(tmp_path / "piece.mid", piece.INSTRUMENTS)
    return mido.MidiFile(tmp_path / "piece.mid")


def notes(tracks: list[mido.MidiTrack]) -> int:
    return sum(message.type == "note_on" for track in tracks for message in track)


def test_parts_sharing_the_last_track_keep_channels_of_their_own(
    night: mido.MidiFile,
) -> None:
    last = session.tracks_for_ardour(night)[-1]
    assert {m.channel for m in last if m.type == "note_on"} == {0, 1, 9}


def test_no_note_gets_lost_when_parts_share_a_track(night: mido.MidiFile) -> None:
    assert notes(session.tracks_for_ardour(night)) == notes(night.tracks)


@pytest.mark.usefixtures("fake")
def test_adds_a_region_for_every_track_and_the_range(
    night: mido.MidiFile, tmp_path: Path
) -> None:
    folder = tmp_path / "session"
    programs.run("ardour9-lua", "session.lua", folder, "soundfont", session.MAX_TRACKS)
    session.add_notes(folder, night)
    tree = defusedxml.ElementTree.parse(folder / "session.ardour")
    found = [
        len(tree.findall(path)) for path in ("Regions/Region", "Locations/Location")
    ]
    assert found == [session.MAX_TRACKS, 1]

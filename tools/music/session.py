"""Puts the tracks of a MIDI file into a session that session.lua created.

Ardour can import MIDI files only with its editor window. Its session is XML, though, so this writes the files into the
session folder and adds the sources, regions, tempo and range that an import would add.
"""

import xml.etree.ElementTree as ET

import mido

MAX_TRACKS = 7  # with nine tracks the first two stayed silent
TICKS_PER_BEAT = 1920  # of Ardour
AUDIO_UNITS_PER_SECOND = 282_240_000  # Ardour's "superclock"
TAIL = 4  # seconds after the last note, for the reverb


def merge(tracks):
    """Puts several parts on one track, each on a channel of its own, because a synthesizer plays 16 of them."""
    events = []
    for number, track in enumerate(tracks):
        now = 0
        for message in track:
            now += message.time
            if not message.is_meta:
                channel = 9 if message.channel == 9 else number  # drums stay on theirs
                events.append((now, message.copy(channel=channel)))
    merged, now = mido.MidiTrack(), 0
    for tick, message in sorted(events, key=lambda event: event[0]):
        merged.append(message.copy(time=tick - now))
        now = tick
    return merged


def tracks_for_ardour(file):
    tracks = list(file.tracks)
    if len(tracks) > MAX_TRACKS:
        tracks = tracks[: MAX_TRACKS - 1] + [merge(tracks[MAX_TRACKS - 1 :])]
    return tracks


def add_notes(folder, file):
    path = folder / "session.ardour"
    tree = ET.parse(path)
    root = tree.getroot()
    ids = iter(range(int(root.get("id-counter")) + 1000, 10**9))
    midi_folder = folder / "interchange" / folder.name / "midifiles"
    midi_folder.mkdir(parents=True, exist_ok=True)
    playlists = {playlist.get("name"): playlist for playlist in root.iter("Playlist")}
    end = 0
    for number, track in enumerate(tracks_for_ardour(file), 1):
        name = f"part{number}"
        length = _save(midi_folder / f"{name}.mid", track, file.ticks_per_beat)
        end = max(end, length)
        source = str(next(ids))
        ET.SubElement(root.find("Sources"), "Source", _source(f"{name}.mid", source))
        region = _region(name, source, length)
        ET.SubElement(root.find("Regions"), "Region", {**region, "id": str(next(ids)), "whole-file": "1"})
        ET.SubElement(playlists[f"{name}.1"], "Region", {**region, "id": str(next(ids))})
    for tempo in root.iter("Tempo"):
        tempo.set("npm", "120")
        tempo.set("enpm", "120")
    seconds = end / TICKS_PER_BEAT / 2 + TAIL
    ET.SubElement(root.find("Locations"), "Location", _range(str(next(ids)), seconds))
    root.set("id-counter", str(next(ids)))
    tree.write(path, encoding="UTF-8", xml_declaration=True)


def _save(path, track, ticks_per_beat):
    """Writes one track as a file of its own and returns its length."""
    out = mido.MidiFile(type=0, ticks_per_beat=TICKS_PER_BEAT)
    copied, now, last = mido.MidiTrack(), 0, 0
    for message in track:
        now += message.time
        if not message.is_meta:
            tick = round(now * TICKS_PER_BEAT / ticks_per_beat)
            copied.append(message.copy(time=tick - last))
            last = tick
    out.tracks.append(copied)
    out.save(path)
    return last


def _source(name, number):
    return {
        "name": name,
        "type": "midi",
        "flags": "Writable,CanRename",
        "id": number,
        "take-id": "",
        "origin": "",
        "natural-position": "b0",
        "have-natural-position": "0",
    }


def _region(name, source, length):
    return {
        "name": name,
        "muted": "0",
        "opaque": "1",
        "locked": "0",
        "automatic": "0",
        "whole-file": "0",
        "start": "b0",
        "length": f"b{length}@b0",
        "type": "midi",
        "first-edit": "nothing",
        "layering-index": "0",
        "source-0": source,
        "master-source-0": source,
        "channels": "1",
    }


def _range(number, seconds):
    return {
        "id": number,
        "name": "session",
        "start": "a0",
        "end": f"a{int(seconds * AUDIO_UNITS_PER_SECOND)}",
        "flags": "IsSessionRange",
        "locked": "0",
        "timestamp": "0",
    }

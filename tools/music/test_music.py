"""python3 -m unittest discover -s tools/music; needs neither Ardour nor a soundfont."""

import sys
import tempfile
import unittest
from pathlib import Path

import mido

sys.path[:0] = [str(Path(__file__).parent), str(Path(__file__).parent / "pieces")]

import metropolis_night  # noqa: E402
import score  # noqa: E402
import session  # noqa: E402
import village_day  # noqa: E402


def written(piece):
    with tempfile.TemporaryDirectory() as folder:
        path = Path(folder) / "piece.mid"
        piece.compose().write(path, piece.INSTRUMENTS)
        return mido.MidiFile(path)


class ScoreTest(unittest.TestCase):
    def test_chord_names_the_bass_and_the_tones(self):
        self.assertEqual(score.chord("D/F#"), (6, [2, 6, 9, 4]))

    def test_melody_rejects_a_bar_with_a_missing_beat(self):
        with self.assertRaisesRegex(ValueError, "bar 2"):
            list(score.melody("G4 4|G4 3"))

    def test_same_seed_gives_the_same_piece(self):
        self.assertEqual(written(village_day).tracks, written(village_day).tracks)


class SessionTest(unittest.TestCase):
    def test_further_parts_share_the_last_track_on_channels_of_their_own(self):
        last = session.tracks_for_ardour(written(metropolis_night))[-1]
        self.assertEqual({message.channel for message in last if message.type == "note_on"}, {0, 1, 9})

    def test_no_note_gets_lost_when_parts_share_a_track(self):
        file = written(metropolis_night)

        def notes(tracks):
            return sum(message.type == "note_on" for track in tracks for message in track)

        self.assertEqual(notes(session.tracks_for_ardour(file)), notes(file.tracks))


if __name__ == "__main__":
    unittest.main()

"""python3 -m unittest discover -s tools/music; needs neither Ardour nor a soundfont."""

import sys
import tempfile
import unittest
from pathlib import Path

import mido

sys.path[:0] = [str(Path(__file__).parent), str(Path(__file__).parent / "pieces")]

import leitmotif_sketches  # noqa: E402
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


class MotifTest(unittest.TestCase):
    MOTIF = "G4 .5 A4 .5 B4 1 D5 2"

    def test_repeats_a_motif_on_another_step_of_the_key(self):
        self.assertEqual(score.step(self.MOTIF, 1, "G"), "A4 0.5 B4 0.5 C5 1 E5 2")

    def test_keeps_a_note_outside_the_key_as_far_from_it(self):
        self.assertEqual(score.step("C#4 4", 1, "G"), "D#4 4")

    def test_spells_flats_in_a_flat_key(self):
        self.assertEqual(score.step("A4 4", 1, "F"), "Bb4 4")

    def test_turns_a_motif_upside_down_around_its_first_note(self):
        self.assertEqual(score.invert(self.MOTIF, "G"), "G4 0.5 F#4 0.5 E4 1 C4 2")

    def test_plays_a_motif_backwards(self):
        self.assertEqual(score.backwards("G4 1 r 1 B4 2|D5 4"), "D5 4|B4 2 r 1 G4 1")

    def test_stretches_a_motif_over_more_bars(self):
        self.assertEqual(score.stretch(self.MOTIF, 2), "G4 1 A4 1 B4 2|D5 4")

    def test_fills_the_last_bar_of_a_stretched_motif_with_a_rest(self):
        self.assertEqual(score.stretch("G4 2 r 2", 1.5), "G4 3 r 1|r 4")

    def test_refuses_to_stretch_a_note_across_a_bar_line(self):
        with self.assertRaisesRegex(ValueError, "crosses a bar line"):
            score.stretch("G4 1 A4 2 r 1", 2)

    def test_gives_a_motif_to_a_voice_in_another_octave(self):
        self.assertEqual(score.octaves("G4 2 r 2", -1), "G3 2 r 2")

    def test_keeps_the_notes_as_written_without_the_deviations(self):
        piece = score.Score([("A", "G")], lambda bar, bars: 90, swing=0.09, seed=1)
        piece.line("flute", 0, "G4 .5 r 3.5", 60)
        self.assertEqual(piece.written(), [("flute", 0, 0.48, 67)])

    def test_names_the_notes_that_sound_between_two_times(self):
        piece = score.Score([("A", "G|G")], lambda bar, bars: 120, swing=0, seed=1)
        piece.line("flute", 0, "G4 1 A4 2 B4 1|D5 4", 60, jitter=0)
        self.assertEqual(piece.sounding(0.5, 1.5), ["A4"])

    def test_sorts_sounding_notes_from_low_to_high_and_leaves_parts_out(self):
        piece = score.Score([("A", "G")], lambda bar, bars: 120, swing=0, seed=1)
        for part, note in (("flute", "G4"), ("bass", "Bb2"), ("drums", "C2")):
            piece.line(part, 0, f"{note} 4", 60, jitter=0)
        self.assertEqual(piece.sounding(0, 1, without=["drums"]), ["A#2", "G4"])


class LeitmotifSketchesTest(unittest.TestCase):
    def test_every_file_goes_on_until_the_last_chord_has_died_away(self):
        """FluidSynth stops at the last event, which cut the chord off."""

        def ringing(sketch):
            piece = leitmotif_sketches.compose(sketch)
            with tempfile.TemporaryDirectory() as folder:
                path = Path(folder) / "sketch.mid"
                piece.write(path, [leitmotif_sketches.PIANO])
                end = score.LEAD_IN + score.START + piece.seconds(len(piece.bars) * score.BEATS)
                return round(mido.MidiFile(path).length - end, 2)

        self.assertEqual({ringing(sketch) for sketch in leitmotif_sketches.SKETCHES}, {leitmotif_sketches.RINGING})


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

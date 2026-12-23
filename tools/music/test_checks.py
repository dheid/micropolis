"""The checks of render.py with generated input; ffmpeg only for the tests that export."""

import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

import numpy as np

sys.path[:0] = [str(Path(__file__).parent)]

import checks  # noqa: E402
import render  # noqa: E402
import transition  # noqa: E402

RATE = 48_000
FFMPEG = shutil.which("ffmpeg")


def tone(seconds, hertz=440, level=0.5):
    wave = level * np.sin(2 * np.pi * hertz * np.arange(int(seconds * RATE)) / RATE)
    return np.column_stack([wave, wave]).astype(np.float32)


def quiet(seconds):
    return np.zeros((int(seconds * RATE), 2), np.float32)


def good(**changed):
    values = dict(
        seconds=270, loudness=-17.0, peak=-2.0, mono_loss=0.5, bass_mono_loss=0.5,
        silence=0.5, end_level=-90.0, passage=[1, 17], deviation=1.5,
    )  # fmt: skip
    return checks.Measured(**(values | changed))


def bars(*contents):
    """One note per bar, its pitch given by the content."""
    return [("piano", bar * 4.0, 1.0, pitch) for bar, pitch in enumerate(contents)]


class FailureTest(unittest.TestCase):
    def failure(self, seconds=(240, 300), **changed):
        return " / ".join(checks.failures(good(**changed), seconds))

    def test_a_good_piece_passes(self):
        self.assertEqual(self.failure(), "")

    def test_names_a_piece_that_is_too_short(self):
        self.assertIn("lasts 3:59", " / ".join(checks.failures(good(seconds=239), (240, 300))))

    def test_names_a_piece_that_is_too_long(self):
        self.assertIn("lasts 5:01", " / ".join(checks.failures(good(seconds=301), (240, 300))))

    def test_a_piece_can_name_other_limits(self):
        self.assertEqual(" / ".join(checks.failures(good(seconds=160), (150, 210))), "")

    def test_a_signal_has_no_limits_of_length_or_repetition(self):
        self.assertEqual(" / ".join(checks.failures(good(seconds=2, passage=[1, 9, 17, 25]), None)), "")

    def test_names_a_gap(self):
        self.assertIn("2.4 s of silence", self.failure(silence=2.4))

    def test_names_eight_bars_that_return_a_third_time(self):
        self.assertIn("bars 1, 9, 17, 25", self.failure(passage=[1, 9, 17, 25]))

    def test_accepts_eight_bars_that_return_twice(self):
        self.assertEqual(self.failure(passage=[1, 9, 17]), "")

    def test_names_a_wrong_loudness(self):
        self.assertIn("loudness -14.0", self.failure(loudness=-14.0))

    def test_names_clipping(self):
        self.assertIn("true peak 0.3", self.failure(peak=0.3))

    def test_names_a_loss_in_mono(self):
        self.assertIn("loses 4.0 dB in mono", self.failure(mono_loss=4.0))

    def test_names_a_bass_that_loses_in_mono(self):
        self.assertIn("below 200 Hz loses 5.0 dB", self.failure(bass_mono_loss=5.0))

    def test_names_a_reverb_that_is_cut_off(self):
        self.assertIn("still sounds at the end", self.failure(end_level=-30.0))

    def test_names_a_missing_part(self):
        self.assertIn("wrong instrument", self.failure(deviation=20.0))


class MeasurementTest(unittest.TestCase):
    def test_measures_a_gap_inside(self):
        audio = np.concatenate([tone(1), quiet(2.5), tone(1)])
        self.assertAlmostEqual(checks.longest_silence(audio, RATE), 2.5, delta=0.11)

    def test_silence_at_the_ends_is_no_gap(self):
        self.assertEqual(checks.longest_silence(np.concatenate([quiet(3), tone(1), quiet(3)]), RATE), 0)

    def test_measures_the_level_at_the_end(self):
        self.assertAlmostEqual(checks.end_level(np.concatenate([quiet(1), tone(1)]), RATE), -9.0, delta=0.1)

    def test_finds_a_passage_that_returns(self):
        phrase = list(range(60, 68))
        self.assertEqual(checks.repeated_bars(bars(*phrase * 4)), [1, 9, 17, 25])

    def test_a_passage_with_one_changed_note_is_another(self):
        phrase = list(range(60, 68))
        self.assertEqual(len(checks.repeated_bars(bars(*phrase, *phrase[:7], 80))), 1)

    def test_a_passage_given_to_another_instrument_is_another(self):
        first = bars(*range(60, 68))
        second = [("flute", beat + 32, length, pitch) for _, beat, length, pitch in first]
        self.assertEqual(len(checks.repeated_bars(first + second)), 1)

    def test_bass_that_cancels_in_mono_loses_although_the_mix_does_not(self):
        bass = tone(2, 60, 0.1)
        bass[:, 1] *= -1
        self.assertGreater(checks.bass_mono_loss(tone(2, 1000) + bass, RATE), 3)

    def test_equal_channels_lose_nothing_below_200_hz(self):
        self.assertAlmostEqual(checks.bass_mono_loss(tone(2, 60), RATE), 0, delta=0.01)

    def test_shares_of_the_energy_of_the_effects_and_above(self):
        audio = tone(2, 500, 0.2) + tone(2, 2000, 0.2) + tone(2, 6000, 0.2) + tone(2, 8000, 0.2)
        self.assertEqual([round(share, 2) for share in checks.shares(audio, RATE)], [0.25, 0.5])

    def test_finds_the_loudest_section(self):
        audio = np.concatenate([tone(1, level=0.1), tone(1)])
        level, name = checks.loudest_section(audio, RATE, [("intro", 0, 1), ("A", 1, 2)])
        self.assertEqual((round(level), name), (-9, "A"))

    def test_compares_a_signal_shorter_than_a_window(self):
        self.assertEqual(len(checks.deviation(tone(1), tone(1), RATE)), 1)


@unittest.skipUnless(FFMPEG, "needs ffmpeg")
class ExportTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.folder = Path(folder.name)

    def wav(self, name, audio):
        path = self.folder / name
        command = [FFMPEG, "-v", "error", "-y", "-f", "f32le", "-ar", str(RATE), "-ac", "2", "-i", "-"]
        subprocess.run([*command, "-c:a", "pcm_f32le", str(path)], input=audio.tobytes(), check=True)
        return path

    def test_a_signal_is_a_wav_with_16_bit_that_starts_at_once(self):
        source = self.wav("ardour.wav", np.concatenate([quiet(60.25), tone(1)]))
        signal = render.encode_signal(source, self.folder / "signal.wav")
        audio = render.samples(signal)
        self.assertEqual((signal.read_bytes()[34], round(len(audio) / RATE), bool(abs(audio[:4800]).max() > 0.01)), (16, 1, True))

    def test_the_preview_of_a_transition_overlaps_by_eight_seconds(self):
        first, second = self.wav("a.wav", tone(20)), self.wav("b.wav", tone(20, 660))
        preview = transition.preview(first, second, self.folder / "a-to-b.mp3", context=12)
        self.assertAlmostEqual(len(render.samples(preview)) / RATE, 12 + 12 - 8, delta=0.2)


if __name__ == "__main__":
    unittest.main()

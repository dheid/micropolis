"""What finishes a sound: the common room, the effects and the lower sample rate."""

import numpy as np
import pedalboard
import pytest
import scipy.signal

from sounds import finish, synth
from sounds.synth import RATE, Audio

FILE_RATE = 48_000
TONE = 5000  # Hz


def false_tones(audio: Audio) -> float:
    """The strongest partial between the harmonics of the tone, in dB below it."""
    middle = audio[len(audio) // 4 : -len(audio) // 4]
    window = scipy.signal.windows.kaiser(len(middle), 20)
    level = np.abs(np.fft.rfft(middle * window))
    frequencies = np.fft.rfftfreq(len(middle), 1 / FILE_RATE)
    between = np.abs(frequencies - TONE * np.round(frequencies / TONE)) > 200
    return float(20 * np.log10(level[between].max() / level.max() + 1e-20))


def test_folds_no_overtone_back_as_a_false_tone() -> None:
    tone = synth.saturate(synth.tone(np.full(RATE // 2, float(TONE))), 4)
    assert false_tones(finish.to_file_rate(tone)) < -80


def test_brings_a_sound_to_the_rate_of_the_files() -> None:
    assert len(finish.to_file_rate(np.zeros(RATE))) == FILE_RATE


def test_keeps_the_high_notes_up_to_hearing() -> None:
    tone = synth.tone(np.full(RATE // 2, 18_000.0))
    middle = finish.to_file_rate(tone)[FILE_RATE // 8 : -FILE_RATE // 8]
    assert np.sqrt(2 * (middle**2).mean()) == pytest.approx(1, abs=0.02)


def test_lets_the_room_ring_after_a_sound() -> None:
    click = np.zeros(RATE // 100)
    click[0] = 1
    found = finish.in_room(click, 1)
    assert np.abs(found[RATE // 50 :]).max() > 0.001


def test_keeps_the_sound_itself_in_the_room() -> None:
    tone = synth.tone(np.full(RATE // 10, 440.0))
    found = finish.in_room(tone, 0)
    assert found[: len(tone)] == pytest.approx(tone, abs=1e-6)


def test_gives_a_stereo_sound_a_stereo_room() -> None:
    assert finish.in_room(np.ones((100, 2)), 0.5).shape[1] == 2


def test_runs_a_sound_through_the_effects_of_pedalboard() -> None:
    found = finish.finished(np.full(100, 0.5), pedalboard.Gain(gain_db=-6.0206))
    assert found == pytest.approx(np.full(100, 0.25), abs=1e-4)


def test_keeps_the_shape_of_a_stereo_sound() -> None:
    assert finish.finished(np.ones((100, 2)), pedalboard.Gain()).shape == (100, 2)

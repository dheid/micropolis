"""The FM voices of the classic mode: in tune, brighter when told, never harsh."""

import numpy as np
import pytest

import synth
from fm import Envelope, FmVoice, Operator
from synth import RATE, Audio

HELD = Envelope(sustain=1)
VOICE = FmVoice(Operator(envelope=HELD), Operator(2, 1.5, HELD))
OVERTONES = 600  # Hz, above the note C4


def spectrum(audio: Audio) -> Audio:
    """The strength of each frequency, 1 Hz apart."""
    windowed = audio.mean(1) * np.hanning(len(audio))
    return np.abs(np.fft.rfft(windowed, RATE)) / len(audio)


def above(audio: Audio, edge: int) -> float:
    """The share of the energy above a frequency."""
    power = spectrum(audio) ** 2
    return float(power[edge:].sum() / (power.sum() + 1e-20))


@pytest.mark.parametrize("pitch", [45, 69, 81])
def test_plays_the_pitch_that_is_written(pitch: int) -> None:
    strongest = spectrum(VOICE.sound(pitch, 0.9, 1)).argmax()
    assert strongest == pytest.approx(synth.frequency(pitch), abs=1.5)


def test_ends_in_silence() -> None:
    audio = np.abs(VOICE.sound(60, 0.4, 1))
    assert audio.max() * 2e-3 > audio[-10:].max()


def test_dies_away_to_the_level_that_remains() -> None:
    fading = Envelope(attack=0.01, decay=0.05, sustain=0.25)
    assert fading.curve(1, RATE)[RATE // 2] == pytest.approx(0.25, abs=0.01)


def test_adds_no_wrong_notes_to_a_high_tone() -> None:
    """Overtones above half the sample rate would come back between the right ones."""
    strength = spectrum(VOICE.sound(96, 0.9, 1))
    number = np.arange(len(strength)) / synth.frequency(96)
    between = strength[np.abs(number - number.round()) > 0.1].max()
    assert between < strength.max() * 2e-3


def test_bends_the_carrier_with_the_modulator() -> None:
    plain = VOICE._replace(modulator=Operator(2, 0, HELD))
    bent, sine = (above(voice.sound(60, 0.5, 1), OVERTONES) for voice in (VOICE, plain))
    assert bent > sine + 0.1


def test_opens_a_voice() -> None:
    dull, bright = (
        above(VOICE.sound(60, 0.5, opening), OVERTONES) for opening in (0.3, 1.2)
    )
    assert bright > dull + 0.1


def test_roughens_the_modulator_by_feedback() -> None:
    rough = VOICE._replace(feedback=0.9)
    plain, bent = (above(each.sound(60, 0.5, 1), 2000) for each in (VOICE, rough))
    assert bent > 2 * plain


def test_trembles_only_late_in_a_tone() -> None:
    still, moving = (
        VOICE._replace(vibrato=cents).sound(69, 1, 1)[:, 0] for cents in (0, 30)
    )
    first = np.flatnonzero(np.abs(still - moving) > 1e-2).min()
    assert first / RATE == pytest.approx(0.3, abs=0.05)

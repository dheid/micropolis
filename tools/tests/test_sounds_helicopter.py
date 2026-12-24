"""The traffic report: a rotor, a radio and a voice that says no word."""

import numpy as np
import pytest

from sounds.effects import helicopter
from sounds.synth import RATE, Audio

STEP = RATE // 200  # samples, of the levels
SPOKEN = slice(66, 366)  # steps in which the voice is heard, 0.33 to 1.83 seconds


@pytest.fixture(scope="module")
def report() -> Audio:
    return np.asarray(helicopter.report(1).mean(axis=1))


def levels(audio: Audio, low: float, high: float) -> Audio:
    """The level between two frequencies, 200 times a second."""
    spectrum = np.fft.rfft(audio)
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    spectrum[(frequencies < low) | (frequencies > high)] = 0
    found = np.fft.irfft(spectrum, len(audio))
    frames = found[: len(found) // STEP * STEP].reshape(-1, STEP)
    return np.asarray(np.sqrt((frames**2).mean(axis=1)))


def test_opens_with_the_click_of_the_radio(report: Audio) -> None:
    clicking = levels(report, 1000, 12_000)
    assert clicking[:4].max() > 2 * clicking[14:24].max()


def test_beats_the_air_as_often_as_its_blades_pass(report: Audio) -> None:
    beating = levels(report, 40, 330)
    beating = beating - beating.mean()
    period = round(RATE / STEP / helicopter.BLADES)
    assert np.corrcoef(beating[:-period], beating[period:])[0, 1] > 0.4


def test_speaks_in_syllables(report: Audio) -> None:
    speaking = np.convolve(levels(report, 500, 3000)[SPOKEN], np.ones(4) / 4, "same")
    loud = speaking > 0.3 * speaking.max()
    assert np.count_nonzero(loud[1:] & ~loud[:-1]) == len(helicopter.SAID)


def test_lets_the_voice_stand_above_the_rotor(report: Audio) -> None:
    voice, rotor = (
        (levels(report, low, high)[SPOKEN] ** 2).mean()
        for low, high in ((400, 3200), (20, 400))
    )
    assert voice > rotor


def test_lets_the_voice_fall_at_the_end_as_a_statement_does() -> None:
    pitches = [syllable.pitch for syllable in helicopter.SAID]
    assert pitches[-1] == min(pitches)

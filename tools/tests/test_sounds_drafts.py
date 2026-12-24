"""The second concepts of listening round 2a."""

import numpy as np

from sounds.effects import drafts, helicopter
from sounds.synth import RATE, Audio


def middle(audio: Audio) -> float:
    """The mean frequency, in Hz."""
    power = np.abs(np.fft.rfft(audio)) ** 2
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    return float((power * frequencies).sum() / power.sum())


def test_lets_the_high_tones_run_ahead_on_the_wire() -> None:
    wire = drafts.taut_wire(1)
    early, late = wire[: RATE // 50], wire[RATE // 20 : RATE // 10]
    assert middle(early) > 1.5 * middle(late)


def test_plays_the_report_in_the_time_it_takes_to_speak_it() -> None:
    assert len(drafts.trumpet_report(1)) == len(helicopter.report(1))

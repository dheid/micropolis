"""sfizz plays a track, with a wave of its own instead of a recording."""

from pathlib import Path

import mido
import numpy as np
import pytest

import sampler
from measure import RATE, Audio
from score import EXPRESSION, MODULATION, TICKS_PER_SECOND


@pytest.fixture
def sine(tmp_path: Path) -> Path:
    path = tmp_path / "sine.sfz"
    path.write_text(
        "<region> sample=*sine ampeg_release=0.01 "
        f"amplitude_oncc{sampler.INPUTS[EXPRESSION]}=100"
    )
    return path


def track(*events: tuple[float, str, dict[str, int]]) -> mido.MidiTrack:
    """The messages at their times in seconds."""
    messages, last = [], 0.0
    for time, kind, values in events:
        ticks = round((time - last) * TICKS_PER_SECOND)
        messages.append(mido.Message(kind, time=ticks, **values))
        last = time
    return mido.MidiTrack(messages)


LOUD = (0.0, "control_change", {"control": EXPRESSION, "value": 127})
ON = (0.5, "note_on", {"note": 69, "velocity": 100})
OFF = (1.5, "note_off", {"note": 69})


def level(audio: Audio, start: float, end: float) -> float:
    return float(np.abs(audio[round(start * RATE) : round(end * RATE)]).max())


def test_plays_a_note_at_its_time(sine: Path) -> None:
    audio = sampler.play(track(LOUD, ON, OFF), sine)
    assert np.argmax(np.abs(audio).max(1) > 0.01) / RATE == pytest.approx(0.5, abs=0.01)


def test_ends_when_the_last_note_has_rung_out(sine: Path) -> None:
    audio = sampler.play(track(LOUD, ON, OFF), sine)
    assert len(audio) / RATE == pytest.approx(1.5, abs=0.1)


def test_ends_a_note_that_is_struck_with_velocity_0(sine: Path) -> None:
    silent = (1.0, "note_on", {"note": 69, "velocity": 0})
    audio = sampler.play(track(LOUD, ON, silent, OFF), sine)
    assert level(audio, 1.2, 1.4) < 0.001


def test_skips_the_beginning_but_keeps_its_controllers(sine: Path) -> None:
    audio = sampler.play(track(LOUD, ON, OFF), sine, skip=0.4)
    assert (level(audio, 0, 0.09) < 0.001, level(audio, 0.2, 1) > 0.01) == (True, True)


def test_follows_the_expression(sine: Path) -> None:
    softer = (1.0, "control_change", {"control": EXPRESSION, "value": 30})
    audio = sampler.play(track(LOUD, ON, softer, OFF), sine)
    assert level(audio, 1.2, 1.4) < level(audio, 0.7, 0.9) / 2


def test_bends_a_note(sine: Path) -> None:
    up = (0.2, "pitchwheel", {"pitch": 8191})
    audio = sampler.play(track(LOUD, up, ON, OFF), sine)[RATE * 6 // 10 : RATE, 0]
    hertz = np.argmax(np.abs(np.fft.rfft(audio, RATE)))
    assert hertz == pytest.approx(440 * 2 ** (2 / 12), abs=3)


def test_ignores_controllers_that_no_instrument_uses(sine: Path) -> None:
    other = {"control": MODULATION + 1, "value": 9}
    plain, changed = (
        sampler.play(track(LOUD, *more, ON, OFF), sine)
        for more in ((), ((0.1, "control_change", other),))
    )
    np.testing.assert_array_equal(plain, changed)


def test_plays_nothing_of_an_empty_track(sine: Path) -> None:
    assert not sampler.play(track(), sine).any()


def test_refuses_an_instrument_without_a_region(tmp_path: Path) -> None:
    path = tmp_path / "empty.sfz"
    path.write_text("")
    with pytest.raises(SystemExit, match="sfizz cannot play"):
        sampler.play(track(ON), path)

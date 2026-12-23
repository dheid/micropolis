"""The mixer of the pieces that Ardour does not play."""

from collections.abc import Callable

import numpy as np
import pytest

import studio
from score import START, Instrument, Score, Stroke
from studio import Mix, Track
from synth import RATE, Audio, Kick, Timbre

TEMPO = 120  # so that a bar lasts two seconds
BAR = 2


@pytest.fixture
def score() -> Score:
    """Four bars with a held note and a kick in the second one."""
    piece = Score([("A", "G|G"), ("B", "G|G")], lambda _bar, _bars: TEMPO, 0, 1)
    piece.note("pad", Stroke(0, 15.9, 67, 100), 0)
    piece.note("kick", Stroke(4, 0.2, 60, 100), 0)
    return piece


def silent(_part: str) -> Audio:
    raise AssertionError


def mixed(
    score: Score, mix: Mix, soundfont: Callable[[str], Audio] = silent
) -> tuple[Audio, dict[str, float]]:
    return studio.mix_down(
        score, mix, soundfont, lambda _part, audio: studio.loud(audio)
    )


def level(audio: Audio, start: float, end: float) -> float:
    part = audio[int((START + start) * RATE) : int((START + end) * RATE)]
    return float(10 * np.log10((part**2).mean() + 1e-20))


PAD = Track(Timbre(cutoff=900, sustain=1), -20)
KICK = Track(Kick(), -20)
BRIGHT = Track(Timbre(cutoff=9000, sustain=1), -20)


def test_brings_every_track_to_its_level(score: Score) -> None:
    _, levels = mixed(score, Mix({"pad": PAD, "kick": KICK._replace(level=-30)}))
    assert levels == pytest.approx({"pad": -20, "kick": -30}, abs=0.01)


def test_plays_a_part_of_the_soundfont(score: Score) -> None:
    wave = np.sin(2 * np.pi * 392 * np.arange(8 * RATE) / RATE)
    track = Track(Instrument("pad", 89, 100, 64), -20)
    audio, _ = mixed(
        score, Mix({"pad": track}), lambda _part: np.column_stack([wave, wave])
    )
    assert level(audio, 1, 2) > -30


def test_makes_way_for_the_kick(score: Score) -> None:
    quiet_kick = KICK._replace(level=-90)
    mix = Mix({"pad": PAD._replace(duck=0.9), "kick": quiet_kick})
    audio, _ = mixed(score, mix)
    assert level(audio, BAR, BAR + 0.1) < level(audio, 1, 1.5) - 6


def test_moves_the_level_of_the_whole_mix(score: Score) -> None:
    audio, _ = mixed(score, Mix({"pad": PAD}, gains=((0, 0), (2, 0), (2, -12))))
    assert level(audio, 2 * BAR + 0.5, 6) == pytest.approx(
        level(audio, 0.5, 3.5) - 12, abs=1.5
    )


def test_lets_the_filter_follow_the_bars(score: Score) -> None:
    for beat in (1, 13):
        score.note("pluck", Stroke(beat, 0.5, 60, 100), 0)
    track = Track(Timbre(cutoff=400), -20, opening=((0, 1), (3, 6)))
    audio, _ = mixed(score, Mix({"pluck": track}))
    # changes from sample to sample grow with the brightness
    dull, bright = (
        np.abs(np.diff(audio[int((START + at) * RATE) :][: RATE // 4, 0])).max()
        for at in (0.5, 6.5)
    )
    assert bright > 1.5 * dull


def test_repeats_a_note_with_echoes(score: Score) -> None:
    score.note("blip", Stroke(0, 0.1, 79, 100), 0)
    track = Track(Timbre(decay=0.05, sustain=0), -20, echo=studio.Echo(1, 0.7, 1))
    audio, _ = mixed(score, Mix({"blip": track}))
    assert level(audio, 1, 1.1) > level(audio, 0.6, 0.9) + 10


def test_widens_a_track_with_a_chorus(score: Score) -> None:
    audio, _ = mixed(score, Mix({"pad": PAD._replace(chorus=0.002)}))
    assert np.abs(audio[:, 0] - audio[:, 1]).max() > 0.01


def test_lets_the_room_ring_after_the_last_note(score: Score) -> None:
    score.note("blip", Stroke(15, 1, 79, 100), 0)
    dry, wet = (
        level(mixed(score, Mix({"blip": Track(Timbre(), -20, room=room)}))[0], 8.2, 8.6)
        for room in (0, 0.5)
    )
    assert wet > dry + 20


def test_ends_in_silence(score: Score) -> None:
    audio, _ = mixed(score, Mix({"pad": PAD._replace(room=0.5)}, ring=2))
    assert np.abs(audio[-int(0.2 * RATE) :]).max() == 0


def test_mixes_as_approved(score: Score) -> None:
    """The levels of a bar with every effect; see test_synth.py for the reason."""
    track = Track(
        Timbre(voices=(-6, 6), spread=0.6),
        -20,
        room=0.4,
        duck=0.5,
        pan=0.2,
        width=1.2,
        echo=studio.Echo(0.3, 0.5, 0.4),
        chorus=0.002,
    )
    audio, _ = mixed(score, Mix({"pad": track, "kick": KICK}))
    found = [round(level(audio, start, start + 0.5), 1) for start in (0, 2, 2.5, 8)]
    assert found == pytest.approx([-16.2, -15.0, -16.9, -26.7], abs=0.2)


def test_cuts_the_treble_of_a_track(score: Score) -> None:
    # changes from sample to sample grow with the brightness
    bright, dull = (
        np.abs(np.diff(mixed(score, Mix({"pad": track}))[0][RATE : 3 * RATE, 0])).max()
        for track in (BRIGHT, BRIGHT._replace(high=800))
    )
    assert dull < bright / 2

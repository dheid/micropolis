"""The sounds that all pieces share."""

import numpy as np
import pytest

import palette
import synth
from score import Score, steps
from studio import Mix, mix_down


@pytest.mark.parametrize("part", ["kick", "rim", "hat", "relay", "steam", "thud"])
def test_has_a_kit_of_soft_strokes(part: str) -> None:
    assert isinstance(palette.KIT[part].sound, synth.UNPITCHED)


def test_keeps_the_sounds_of_machines_below_the_beat() -> None:
    machines = max(palette.KIT[part].level for part in ("relay", "steam", "thud"))
    assert machines < palette.KIT["kick"].level - 3


def test_keeps_the_peak_of_a_relay_below_the_kick() -> None:
    score = Score([("A", "G|G")], lambda _bar, _bars: 90, swing=0, seed=1)
    for part in ("kick", "relay"):
        steps(score, part, 0, "o...o...o...o...")
    tracks = {part: palette.KIT[part] for part in ("kick", "relay")}
    _, peaks = mix_down(
        score, Mix(tracks), lambda _part: np.empty(0), lambda _part, audio: audio.max()
    )
    assert peaks["relay"] < peaks["kick"]


def test_names_a_part_with_a_recorded_instrument() -> None:
    assert palette.sampled("keys", palette.FM_PIANO).program == 5


def test_repeats_three_sixteenths_later() -> None:
    assert palette.echo(90, 0.4, 0.3).seconds == pytest.approx(0.5)


def test_gives_a_mix_the_kick_to_make_way_for() -> None:
    assert Mix(palette.KIT).kick in palette.KIT

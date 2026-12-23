"""The sounds of the music against those of the game."""

from pathlib import Path

import numpy as np
import pytest

import effects
import palette
import render
from fakes import FakePrograms
from synth import Audio


def quieter(audio: Audio) -> Audio:
    return np.concatenate([np.zeros((3000, 2)), 0.1 * audio])


def test_finds_the_same_sound_at_another_level_and_time() -> None:
    bell = palette.BELL.sound(67, 0.3, 1)
    assert effects.likeness(bell, quieter(bell)) == pytest.approx(1, abs=0.02)


def test_tells_a_relay_from_a_low_stroke() -> None:
    relay, thud = (
        palette.KIT[part].sound.sound(60, 0.2, 1)  # type: ignore[union-attr]
        for part in ("relay", "thud")
    )
    assert effects.likeness(relay, thud) < effects.MOST_ALIKE


@pytest.mark.usefixtures("fake")
def test_passes_when_nothing_is_alike(
    monkeypatch: pytest.MonkeyPatch, tmp_path: Path
) -> None:
    (tmp_path / "hum.wav").touch()
    monkeypatch.setattr(effects, "SOUNDS", tmp_path)
    low = palette.HUM.sound(31, 0.3, 1)
    monkeypatch.setattr(render, "samples", lambda _path: low)
    assert effects.main() == 0


def test_fails_when_an_effect_sounds_like_a_relay(
    monkeypatch: pytest.MonkeyPatch, tmp_path: Path, fake: FakePrograms
) -> None:
    (tmp_path / "click.wav").touch()
    monkeypatch.setattr(effects, "SOUNDS", tmp_path)
    monkeypatch.setattr(render, "samples", lambda _path: effects.sounds()["relay"])
    assert (effects.main(), fake.commands) == (1, [])

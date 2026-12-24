"""All sounds: the scripts, their names and the five demo sounds."""

import numpy as np
import pytest

import programs
from fakes import FakePrograms
from sounds import instruments, registry
from sounds.effects import demo
from sounds.families import Effect
from sounds_fixtures import KNOCK

DEMO = ["hammer", "crackle", "chime", "rumble", "wind"]
ALL = [effect for sounds in registry.scripts().values() for effect in sounds]


def test_finds_the_demo_sounds() -> None:
    assert [effect.name for effect in registry.select(["demo"])] == DEMO


def test_finds_one_sound_by_its_name() -> None:
    assert [effect.name for effect in registry.select(["chime"])] == ["chime"]


def test_names_an_unknown_sound() -> None:
    with pytest.raises(SystemExit, match="no script and no sound 'bell'"):
        registry.select(["bell"])


def test_takes_each_name_once() -> None:
    with pytest.raises(SystemExit, match="two sounds are called knock"):
        registry.unique({"a": [KNOCK], "b": [KNOCK]})


@pytest.fixture
def soundfont(monkeypatch: pytest.MonkeyPatch, fake: FakePrograms) -> None:
    fake.audio = np.ones((96_000 * 3, 2), np.float32)
    monkeypatch.setattr(programs, "run", fake)


@pytest.fixture
def short_loops(monkeypatch: pytest.MonkeyPatch) -> None:
    """The loops of the demo are far too long for loops that nothing compiled."""
    monkeypatch.setattr(demo, "WIND", 1)
    monkeypatch.setattr(demo, "OVERLAP", 0.2)


@pytest.mark.usefixtures("soundfont", "short_loops")
@pytest.mark.parametrize("effect", ALL, ids=[effect.name for effect in ALL])
def test_gives_the_same_sound_twice(effect: Effect) -> None:
    assert np.array_equal(effect.make(1), effect.make(1))


@pytest.mark.usefixtures("soundfont")
def test_hands_the_notes_to_the_soundfont_at_96_khz(fake: FakePrograms) -> None:
    instruments.play([instruments.Note(9, 79, 0, 0.5)], 1)
    command = fake.commands[0]
    assert (command[0], command[command.index("-r") + 1]) == ("fluidsynth", "96000")


@pytest.mark.usefixtures("soundfont")
def test_cuts_the_notes_to_the_length_asked_for() -> None:
    found = instruments.play([instruments.Note(9, 79, 0, 0.5)], 1)
    assert found.shape == (96_000, 2)

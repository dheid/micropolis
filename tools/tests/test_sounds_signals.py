"""The musical signals: a milestone, a scenario that is won and one that is lost."""

from collections.abc import Sequence

import numpy as np
import pytest

from sounds import instruments
from sounds.effects import news, signals
from sounds.families import CROWD, DISASTER, MUSICAL, NEWS
from sounds.instruments import Note
from sounds.synth import RATE, Audio

SAFE = {7, 9, 11, 2, 4}  # G A B D E, which fit every key of the music
EVERY = {"milestone": signals.MILESTONE, "won": signals.WON, "lost": signals.LOST}
G4, A4, B4, D5, E5, G5 = 67, 69, 71, 74, 76, 79
E4 = 64


@pytest.fixture(scope="module")
def heard() -> dict[str, Audio]:
    """The signals, with plain tones for the players of the soundfont."""
    with pytest.MonkeyPatch.context() as patch:
        patch.setattr(instruments, "play", plain)
        return {effect.name: effect.make(1) for effect in signals.SOUNDS}


def plain(notes: Sequence[Note], seconds: float) -> Audio:
    at = np.arange(round(seconds * RATE)) / RATE
    found = np.zeros(len(at))
    for note in notes:
        after = at - note.start
        found += np.sin(2 * np.pi * 440 * at) * (after >= 0) * np.exp(-abs(after) * 4)
    return np.stack([found, found], axis=1)


def melody(form: signals.Signal) -> list[int]:
    return [note.pitch for note in form.melody]


def every_note(form: signals.Signal) -> tuple[signals.Strike, ...]:
    return (*form.melody, *form.band)


def moments(form: signals.Signal, until: float) -> int:
    """How many times something is struck in the first seconds."""
    return len(
        {round(note.start, 3) for note in every_note(form) if note.start < until}
    )


@pytest.mark.parametrize("name", EVERY)
def test_fits_every_key_of_the_music(name: str) -> None:
    tones = {
        n.pitch % 12 for n in every_note(EVERY[name]) if n.player not in signals.DRUMS
    }
    assert tones <= SAFE


def test_sings_the_leitmotif_at_a_milestone() -> None:
    assert melody(signals.MILESTONE)[:4] == [G4, A4, B4, D5]


def test_lets_the_leitmotif_climb_on_when_a_scenario_is_won() -> None:
    assert melody(signals.WON) == [G4, A4, B4, D5, B4, D5, E5, G5]


def test_begins_the_leitmotif_anew_after_a_loss_but_leaves_its_last_note() -> None:
    assert melody(signals.LOST) == [D5, B4, A4, E4, G4, A4, B4]


def test_is_told_apart_by_how_busy_the_first_half_second_is() -> None:
    lost, milestone, won = (
        moments(form, 0.5) for form in (signals.LOST, signals.MILESTONE, signals.WON)
    )
    assert (lost, milestone >= 2, won >= 2 * milestone) == (1, True, True)


def test_takes_twice_as_long_for_a_step_as_the_clockwork_of_the_news() -> None:
    starts = [note.start for note in signals.MILESTONE.melody]
    assert starts[1] >= 2 * news.HURRY


def test_leaves_the_end_of_a_victory_to_the_crowd() -> None:
    last = max(note.start for note in every_note(signals.WON))
    assert signals.WON.playing - last >= 1


@pytest.mark.parametrize(
    ("name", "playing", "whole"),
    # the game holds the music down for the musical part
    [("milestone", 2.5, 4), ("won", 4, 5.5), ("lost", 3.5, 5)],
)
def test_keeps_the_lengths_that_the_game_counts_on(
    name: str, playing: float, whole: float
) -> None:
    form = EVERY[name]
    ends = max(note.start + note.seconds for note in every_note(form))
    assert (form.playing, form.seconds <= whole, ends <= playing + 1e-9) == (
        playing,
        True,
        True,
    )


@pytest.mark.parametrize("name", [effect.name for effect in signals.SOUNDS])
def test_is_there_at_once(heard: dict[str, Audio], name: str) -> None:
    size = np.abs(heard[name]).max(axis=1)
    assert size[: RATE // 100].max() > 0.05 * size.max()


@pytest.mark.parametrize("name", [effect.name for effect in signals.SOUNDS])
def test_dies_away_to_nothing(heard: dict[str, Audio], name: str) -> None:
    size = np.abs(heard[name]).max(axis=1)
    assert size[-RATE // 100 :].max() < 0.001 * size.max()


@pytest.mark.parametrize(
    ("name", "form"),
    [
        ("milestone", signals.MILESTONE),
        ("scenario-won", signals.WON),
        ("scenario-lost", signals.LOST),
    ],
)
def test_is_only_reverb_when_the_music_comes_back(
    heard: dict[str, Audio], name: str, form: signals.Signal
) -> None:
    power = (heard[name] ** 2).sum(axis=1)
    after = round((form.playing + 0.25) * RATE)
    window = RATE // 5
    loudest = np.convolve(power, np.ones(window) / window, "valid").max()
    assert power[after : after + window].mean() < 0.02 * loudest


def test_stands_between_the_news_and_a_disaster() -> None:
    assert max(NEWS.loudness, CROWD.loudness) < MUSICAL.loudness < DISASTER.loudness


def test_is_never_played_again_while_it_is_heard() -> None:
    assert MUSICAL.pacing >= MUSICAL.longest


def test_has_no_variants_because_it_is_recognized() -> None:
    assert {effect.name: effect.variants for effect in signals.SOUNDS} == {
        "milestone": 1,
        "scenario-won": 1,
        "scenario-lost": 1,
    }

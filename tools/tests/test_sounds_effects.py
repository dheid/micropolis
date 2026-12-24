"""The sounds of the game: what must hold for them, whoever changes them."""

from collections.abc import Callable

import numpy as np
import pytest

from sounds.effects import building, growth, interface, news
from sounds.synth import RATE, Audio

SAFE = {7, 9, 11, 2, 4}  # G A B D E, which fit every key of the music


def test_lets_good_news_rise_and_a_warning_fall() -> None:
    rising, falling = (
        np.diff([note.pitch for note in signature.melody])
        for signature in (news.GOOD, news.WARNS)
    )
    assert (min(rising) > 0, max(falling) < 0) == (True, True)


def test_keeps_the_rhythm_of_the_signature() -> None:
    good, warns = (
        np.array([note.start for note in signature.melody])
        for signature in (news.GOOD, news.WARNS)
    )
    assert good / good[-1] == pytest.approx(warns / warns[-1], abs=0.01)


def test_fits_every_key_of_the_music() -> None:
    notes = [
        note.pitch % 12
        for signature in (news.GOOD, news.WARNS)
        for note in (*signature.melody, *signature.harmony)
    ]
    assert set(notes) <= SAFE


EACH = [
    (each.make, number)
    for each in (building.ROAD, building.BULLDOZER)
    for number in range(1, each.variants + 1)
]
BUILT = [each.make for each in (building.ROAD, building.BULLDOZER)]


def course(audio: Audio) -> Audio:
    """The level in steps of 40 ms, longer than two strokes of an engine."""
    step = RATE // 25
    frames = audio[: len(audio) // step * step].reshape(-1, step)
    return np.sqrt((frames**2).mean(axis=1))


@pytest.mark.parametrize("sound", [*BUILT, building.tick, interface.click])
def test_answers_the_hand_at_once(sound: Callable[[int], Audio]) -> None:
    found = np.abs(sound(1))
    assert found[: RATE // 50].max() > 0.2 * found.max()


@pytest.mark.parametrize(("sound", "number"), EACH)
def test_is_one_event_and_no_scene(sound: Callable[[int], Audio], number: int) -> None:
    levels = course(sound(number))
    peak = int(levels.argmax())
    # away from its peak, to both sides, the level goes down and never far up again
    ways = (levels[peak:], levels[peak::-1])
    again = max((way - np.minimum.accumulate(way)).max() for way in ways)
    assert again < levels.max() / 4


@pytest.mark.parametrize(
    ("sound", "seconds"),
    [
        (building.set_stone, 0.3),
        (building.push, 0.4),
        (building.tick, 0.06),
        (growth.brick, 0.8),
        (interface.click, 0.15),
    ],
)
def test_has_no_long_tail(sound: Callable[[int], Audio], seconds: float) -> None:
    found: Audio = np.abs(sound(1))
    assert np.flatnonzero(found > found.max() / 1000)[-1] < seconds * RATE


def test_climbs_a_chord_when_more_buildings_grow() -> None:
    size = 1 << 19
    spectra = [
        np.abs(np.fft.rfft(growth.brick(number), size)) for number in (1, 2, 3, 4)
    ]
    found = [float(each.argmax() * RATE / size) for each in spectra]
    assert found == pytest.approx(growth.CHORD, rel=0.01)

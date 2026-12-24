"""The keys of the interface: what a press, a switch, a dialog and a refusal say."""

from collections.abc import Callable

import numpy as np
import pytest

from sounds.effects import interface
from sounds.synth import RATE, Audio

SIZE = 1 << 18
MAKERS = [each.make for each in interface.SOUNDS]
FIFTH = 3 / 2  # from G up to D


def pitch(audio: Audio) -> float:
    """The strongest frequency, in Hz."""
    return float(np.abs(np.fft.rfft(audio, SIZE)).argmax() * RATE / SIZE)


def step(sound: Callable[[int], Audio]) -> float:
    """The interval from the first to the second key of a sound."""
    found = sound(1)
    second = round(interface.STEP * RATE)
    return pitch(found[second:]) / pitch(found[:second])


@pytest.mark.parametrize("sound", MAKERS)
def test_answers_a_finger_at_once(sound: Callable[[int], Audio]) -> None:
    found = np.abs(sound(1))
    assert found[: RATE // 100].max() > 0.3 * found.max()


@pytest.mark.parametrize("sound", MAKERS)
def test_is_shorter_than_a_glance(sound: Callable[[int], Audio]) -> None:
    found = np.abs(sound(1))
    assert np.flatnonzero(found > found.max() / 1000)[-1] < 0.15 * RATE


def test_opens_a_dialog_with_a_step_up() -> None:
    assert step(interface.opened) == pytest.approx(FIFTH, rel=0.02)


def test_closes_a_dialog_with_the_same_step_down() -> None:
    assert step(interface.closed) == pytest.approx(1 / FIFTH, rel=0.02)


@pytest.mark.parametrize("sound", [interface.opened, interface.closed])
def test_lets_both_keys_of_a_dialog_ring(sound: Callable[[int], Audio]) -> None:
    found = np.abs(sound(1))
    late = round((interface.STEP + 0.03) * RATE)
    assert found[late:].max() > 0.2 * found.max()


def test_refuses_lower_than_it_agrees() -> None:
    assert pitch(interface.refused(1)) < pitch(interface.click(1)) / 2


@pytest.mark.parametrize("number", [1, 2, 3])
def test_throws_a_switch_once(number: int) -> None:
    found = np.abs(interface.toggle(number))
    late = found[round(0.018 * RATE) :]
    assert late.max() < 0.4 * found.max()

"""The till of the town hall: coins that come in, and coins that go."""

from collections.abc import Callable

import numpy as np
import pytest

from sounds.effects import budget, drafts
from sounds.synth import RATE, Audio

SIZE = 1 << 17
LONGEST = 1.5  # seconds
SAFE = {7, 9, 11, 2, 4}  # G A B D E, which fit every key of the music
Make = Callable[[int], Audio]
BOTH = [(budget.surplus, budget.deficit), (drafts.beads_in, drafts.beads_out)]
EACH = [make for pair in BOTH for make in pair]


def middle(audio: Audio) -> float:
    """The mean frequency, in Hz."""
    power = np.abs(np.fft.rfft(audio)) ** 2
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    return float((power * frequencies).sum() / power.sum())


@pytest.mark.parametrize("make", EACH)
def test_is_there_at_once(make: Make) -> None:
    found = np.abs(make(1))
    assert found[: RATE // 100].max() > 0.05 * found.max()


@pytest.mark.parametrize("make", EACH)
def test_is_shorter_than_a_signal_may_be(make: Make) -> None:
    assert len(make(1)) <= LONGEST * RATE


@pytest.mark.parametrize(("good", "bad"), BOTH)
def test_sounds_darker_after_a_loss(good: Make, bad: Make) -> None:
    assert middle(bad(1)) < 0.75 * middle(good(1))


@pytest.mark.parametrize(
    ("notes", "way"),
    [
        (budget.COINS_IN, 1),
        (budget.COINS_OUT, -1),
        (drafts.BEADS_IN, 1),
        (drafts.BEADS_OUT, -1),
    ],
)
def test_rises_with_a_gain_and_falls_with_a_loss(
    notes: tuple[tuple[float, int], ...], way: int
) -> None:
    assert (way * np.diff([pitch for _, pitch in notes])).min() > 0


@pytest.mark.parametrize(
    "notes", [budget.COINS_IN, budget.COINS_OUT, drafts.BEADS_IN, drafts.BEADS_OUT]
)
def test_counts_in_the_notes_of_the_leitmotif(
    notes: tuple[tuple[float, int], ...],
) -> None:
    assert {pitch % 12 for _, pitch in notes} <= SAFE


@pytest.mark.parametrize("make", EACH)
def test_is_no_fanfare_that_ends_at_its_loudest(make: Make) -> None:
    found = make(1)
    third = len(found) // 3
    assert (found[-third:] ** 2).sum() < 0.35 * (found**2).sum()

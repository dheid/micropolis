"""The filters that work in blocks."""

import numpy as np
import pytest

import filters
from filters import BLOCK, MARGIN, Audio, shaped

LOW = 25  # Hz, the lowest edge of a track


def without_the_bass(frequencies: Audio) -> Audio:
    return np.asarray(1 / np.sqrt(1 + (LOW / frequencies) ** 4))


def noise(size: int) -> Audio:
    return np.random.default_rng(1).standard_normal((size, 2))


@pytest.mark.parametrize(
    "size", [BLOCK, 2 * BLOCK, 2 * (BLOCK - 2 * MARGIN), 3 * BLOCK + 1]
)
def test_gives_the_same_sound_in_blocks_as_at_once(
    monkeypatch: pytest.MonkeyPatch, size: int
) -> None:
    sound = noise(size)
    blocks = shaped(sound, without_the_bass)
    monkeypatch.setattr(filters, "BLOCK", 8 * BLOCK)
    # the ends differ: at once, the end of the sound rings into its beginning
    assert blocks == pytest.approx(shaped(sound, without_the_bass), abs=1e-6)


def test_does_not_delay_a_click() -> None:
    click = np.zeros((3 * BLOCK, 2))
    click[BLOCK] = 1
    assert np.abs(shaped(click, without_the_bass)[:, 0]).argmax() == BLOCK


def test_filters_a_sound_with_one_channel_like_both() -> None:
    sound = noise(2 * BLOCK)
    alone = shaped(sound[:, 0], without_the_bass)
    assert alone == pytest.approx(shaped(sound, without_the_bass)[:, 0], abs=1e-12)

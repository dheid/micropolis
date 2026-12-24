"""The monster: a large roar that ends as a yawn."""

import numpy as np
import pytest

from sounds.effects import monster
from sounds.synth import RATE, Audio

STEP = RATE // 10


@pytest.fixture(scope="module")
def roar() -> Audio:
    return monster.roar(1)


def tone(audio: Audio, second: float) -> float:
    """The pitch of the voice at a second, in Hz, from what repeats in it."""
    first = round(second * RATE)
    piece = audio[first : first + round(0.12 * RATE)].mean(axis=1)
    power = np.abs(np.fft.rfft(piece, 1 << 17)) ** 2
    alike = np.fft.irfft(power)
    shortest, longest = RATE // 330, RATE // 45
    return float(RATE / (shortest + alike[shortest:longest].argmax()))


def levels(audio: Audio) -> Audio:
    frames = audio[: len(audio) // STEP * STEP].reshape(-1, STEP, 2)
    return np.asarray(np.sqrt((frames**2).mean(axis=(1, 2))))


def test_puts_its_foot_down_at_once(roar: Audio) -> None:
    size = np.abs(roar).max(axis=1)
    assert size[: RATE // 50].max() > 0.1 * size.max()


def test_grows_before_it_is_loudest(roar: Audio) -> None:
    assert 0.3 < levels(roar).argmax() / 10 < 1.2


def test_sinks_like_a_yawn(roar: Audio) -> None:
    assert tone(roar, 1.7) < 0.65 * tone(roar, 0.6)


def test_has_its_weight_where_small_speakers_can_play_it(roar: Audio) -> None:
    power = np.abs(np.fft.rfft(roar.mean(axis=1))) ** 2
    frequencies = np.fft.rfftfreq(len(roar), 1 / RATE)
    body = (frequencies > 150) & (frequencies < 900)
    assert power[body].sum() > 0.6 * power.sum()


def test_smacks_its_lips_far_below_the_roar(roar: Audio) -> None:
    found = levels(roar)
    smacking = found[round(10 * monster.SMACK) :].max()
    assert 0.02 < smacking / found.max() < 0.2

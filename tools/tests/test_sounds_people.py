"""Toy figures: what their gestures have in common and what tells them apart."""

import numpy as np
import pytest

from sounds import people
from sounds.people import Call, Figure
from sounds.synth import RATE, Audio

MAN = Figure(130, 1.1)


def power(audio: Audio) -> tuple[Audio, Audio]:
    found = np.abs(np.fft.rfft(audio)) ** 2
    return np.fft.rfftfreq(len(audio), 1 / RATE), found / found.sum()


def share(audio: Audio, low: float, high: float) -> float:
    hertz, found = power(audio)
    return float(found[(hertz > low) & (hertz < high)].sum())


def pitch(audio: Audio, second: float) -> float:
    """What repeats in the voice at a second, in Hz."""
    first = round(second * RATE)
    piece = audio[first : first + round(0.08 * RATE)]
    alike = np.fft.irfft(np.abs(np.fft.rfft(piece, 1 << 16)) ** 2)
    # a longer way back overlaps less
    alike[: len(piece)] /= 1 - np.arange(len(piece)) / len(piece) + 0.05
    shortest, longest = RATE // 600, RATE // 70
    return float(RATE / (shortest + alike[shortest:longest].argmax()))


def held(vowel: str) -> Call:
    return Call(((0, 0),), ((0, vowel),), ((0, 1), (0.4, 1)))


def test_lets_a_cheer_leap_up() -> None:
    cheer = people.said(MAN, people.HOORAY, 1)
    assert pitch(cheer, 0.4) > 1.5 * pitch(cheer, 0.05)


def test_lets_a_boo_fall() -> None:
    boo = people.said(MAN, people.BOO, 1)
    assert pitch(boo, 1.2) < 0.7 * pitch(boo, 0.2)


def test_opens_the_mouth_for_a_cheer_and_not_for_a_grumble() -> None:
    mumble = people.mumbled(1.2, np.random.default_rng(1))
    open_mouth, closed = (
        share(people.said(MAN, call, 1), 1100, 6000) for call in (people.HOORAY, mumble)
    )
    assert open_mouth > 4 * closed


def test_gives_a_small_mouth_higher_formants() -> None:
    small, large = (
        share(people.said(MAN._replace(size=size), held("a"), 1), 1000, 1900)
        for size in (1.5, 1)
    )
    assert small > 1.5 * large


def test_lets_every_second_swing_of_a_hoarse_voice_be_weaker() -> None:
    hoarse, clear = (
        share(people.said(MAN._replace(rough=rough), held("a"), 1), 700, 730)
        for rough in (0.6, 0)
    )
    assert hoarse > 5 * clear


def test_is_never_a_pure_tone() -> None:
    boo = people.said(MAN, people.BOO, 1)
    hertz, found = power(boo[round(0.3 * RATE) : round(0.4 * RATE)])
    strongest = hertz[found.argmax()]
    beside = np.abs(hertz - strongest) > 40
    assert found[beside].sum() > 0.4


def test_hums_all_vowels_alike() -> None:
    a, u = (share(people.hummed(MAN, held(each), 1), 1000, 3000) for each in "au")
    assert a == pytest.approx(u, rel=0.05)


def test_makes_the_same_call_from_the_same_seed() -> None:
    first, second = (people.said(MAN, people.YAY, 3) for _ in range(2))
    assert np.array_equal(first, second)


def test_changes_the_pace_of_a_call_for_each_citizen() -> None:
    random = np.random.default_rng(1)
    paces = {people.own_way(people.BOO, random).level[-1][0] for _ in range(8)}
    assert len(paces) == 8


def test_claps_within_a_moment() -> None:
    clap = np.abs(people.clap(1200, 1))
    assert clap[round(0.03 * RATE) :].max() < 0.2


def test_flutters_the_lips_more_slowly_than_any_voice() -> None:
    lips = people.raspberry(1)
    size = RATE // 200
    frames = np.sqrt((lips[: len(lips) // size * size].reshape(-1, size) ** 2).mean(1))
    found = np.abs(np.fft.rfft(frames - frames.mean()))
    assert 25 < np.fft.rfftfreq(len(frames), 1 / 200)[8:][found[8:].argmax()] < 75

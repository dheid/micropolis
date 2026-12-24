"""The citizens: three moods that nobody mixes up, in a village and a metropolis."""

from itertools import combinations

import numpy as np
import pytest

from sounds.crowds import Seat
from sounds.effects import crowd, drafts
from sounds.synth import RATE, Audio

FRAME = RATE // 50
PIECE = RATE // 20
MOODS = ("cheer", "grumble", "boo")
SIZES = ("small", "large")
EVERY = [f"{mood}-{size}" for mood in MOODS for size in SIZES]
VILLAGE = [(mood, number) for mood in MOODS for number in (1, 2, 3)]


@pytest.fixture(scope="module")
def crowds() -> dict[str, Audio]:
    names = {effect.name: effect for effect in crowd.SOUNDS}
    return {name: names[f"crowd-{name}"].make(1) for name in EVERY}


def spectrum(audio: Audio) -> tuple[Audio, Audio]:
    found = (np.abs(np.fft.rfft(audio, axis=0)) ** 2).sum(axis=1)
    return np.fft.rfftfreq(len(audio), 1 / RATE), found / found.sum()


def share(audio: Audio, low: float, high: float) -> float:
    hertz, found = spectrum(audio)
    return float(found[(hertz > low) & (hertz < high)].sum())


def middle(audio: Audio) -> float:
    """The pitch in Hz around which the sound lies, as the ear counts it."""
    hertz, found = spectrum(audio)
    heard = (hertz > 100) & (hertz < 12_000)
    weights = found[heard] / found[heard].sum()
    return float(np.exp((weights * np.log(hertz[heard])).sum()))


def levels(audio: Audio) -> Audio:
    frames = audio[: len(audio) // FRAME * FRAME].reshape(-1, FRAME, 2)
    return np.asarray(np.sqrt((frames**2).mean(axis=(1, 2))))


def between(audio: Audio, first: float, last: float) -> Audio:
    return audio[round(first * RATE) : round(last * RATE)]


def babble(audio: Audio) -> float:
    """How much the level goes up and down with syllables, in the first 1.4 s."""
    course = np.log(levels(between(audio, 0.15, 1.4)) + 1e-9)
    at = np.arange(len(course))
    return float((course - np.polyval(np.polyfit(at, course, 3), at)).std())


def personal(audio: Audio) -> float:
    """How clearly one voice repeats itself, in the first second; 1 is a voice alone."""
    ear = audio[: RATE - RATE % PIECE].mean(axis=1).reshape(-1, PIECE)
    pieces = ear[1:] - ear[1:].mean(axis=1, keepdims=True)
    alike = np.fft.irfft(np.abs(np.fft.rfft(pieces, 2 * PIECE)) ** 2)
    ways = np.arange(RATE // 450, RATE // 90)
    found = alike[:, ways] / alike[:, :1] / (1 - ways / PIECE)
    return float(found.max(axis=1).mean())


@pytest.mark.parametrize("name", EVERY)
def test_answers_at_once(crowds: dict[str, Audio], name: str) -> None:
    size = np.abs(crowds[name]).max(axis=1)
    assert size[: RATE // 100].max() > 0.03 * size.max()


@pytest.mark.parametrize("size", SIZES)
def test_makes_a_cheer_the_brightest(crowds: dict[str, Audio], size: str) -> None:
    cheer, grumble, boo = (middle(crowds[f"{mood}-{size}"]) for mood in MOODS)
    assert cheer > 1.3 * max(grumble, boo)


@pytest.mark.parametrize("size", SIZES)
def test_lets_a_cheer_rise(crowds: dict[str, Audio], size: str) -> None:
    cheer = crowds[f"cheer-{size}"]
    assert middle(between(cheer, 0.4, 0.8)) > 1.25 * middle(between(cheer, 0, 0.2))


@pytest.mark.parametrize("size", SIZES)
def test_lets_a_boo_sink(crowds: dict[str, Audio], size: str) -> None:
    boo = crowds[f"boo-{size}"]
    assert middle(between(boo, 1.3, 1.8)) < 0.85 * middle(between(boo, 0.1, 0.6))


@pytest.mark.parametrize("size", SIZES)
def test_babbles_only_when_it_grumbles(crowds: dict[str, Audio], size: str) -> None:
    assert babble(crowds[f"grumble-{size}"]) > 1.5 * babble(crowds[f"boo-{size}"])


@pytest.mark.parametrize("name", EVERY)
def test_is_heard_on_small_speakers(crowds: dict[str, Audio], name: str) -> None:
    assert share(crowds[name], 250, 8000) > 0.6


@pytest.mark.parametrize("mood", MOODS)
def test_hears_persons_in_the_village_and_a_mass_in_the_metropolis(
    crowds: dict[str, Audio], mood: str
) -> None:
    assert personal(crowds[f"{mood}-small"]) > 1.25 * personal(crowds[f"{mood}-large"])


@pytest.mark.parametrize(("mood", "number"), VILLAGE)
def test_lets_one_of_the_village_be_late(mood: str, number: int) -> None:
    names = {effect.name: effect for effect in crowd.SOUNDS}
    course = levels(names[f"crowd-{mood}-small"].make(number))
    after = course[round(1.1 * 50) : round(2.4 * 50)]
    # the level falls and comes back, by the last one
    comes_back = max(
        after[place:].max() / after[: place + 1].min() for place in range(len(after))
    )
    assert comes_back > 1.6


@pytest.mark.parametrize("cast", [*crowd.CHEERING, *crowd.BOOING])
def test_has_no_unison(cast: tuple[Seat, ...]) -> None:
    pitches = [12 * np.log2(seat.figure.hertz) for seat in cast]
    assert min(abs(one - other) for one, other in combinations(pitches, 2)) > 1.5


def test_hums_the_draft_with_kazoos(crowds: dict[str, Audio]) -> None:
    hummed, said = drafts.booed(1), crowds["boo-small"]
    assert share(hummed, 1200, 6000) > 3 * share(said, 1200, 6000)

"""The arc that every disaster follows: calm, climax, no air, a tail and a wink."""

import numpy as np
import pytest

from sounds import bodies, drama
from sounds.effects import crash, disasters, earthquake, fire, flood, meltdown, riot
from sounds.families import DISASTER
from sounds.synth import RATE, Audio

STEP = RATE // 10
MODULES = (crash, earthquake, fire, flood, meltdown, riot)
MADE = {each.__name__.rsplit(".", 1)[-1]: each.SOUNDS[0].make for each in MODULES}
WINKS = {each.__name__.rsplit(".", 1)[-1]: each.WINK for each in MODULES}
SIZE = 48  # bands of the colour


@pytest.fixture(scope="module")
def sounds() -> dict[str, Audio]:
    return {name: make(1) for name, make in MADE.items()}


def levels(audio: Audio) -> Audio:
    """In dB below the loudest moment, for each tenth of a second."""
    frames = audio[: len(audio) // STEP * STEP].reshape(-1, STEP, 2)
    power = (frames**2).mean(axis=(1, 2))
    return np.asarray(10 * np.log10(power / power.max() + 1e-9))


def colour(audio: Audio) -> Audio:
    """The energy in bands from 60 Hz to 15 kHz, as a vector of length 1."""
    power = np.abs(np.fft.rfft(audio.mean(axis=1))) ** 2
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    edges = np.geomspace(60, 15_000, SIZE + 1)
    bands = np.sqrt(np.histogram(frequencies, edges, weights=power)[0])
    return np.asarray(bands / np.sqrt((bands**2).sum()))


@pytest.mark.parametrize("name", MADE)
def test_answers_the_event_at_once(name: str, sounds: dict[str, Audio]) -> None:
    found = np.abs(sounds[name])
    assert found[: RATE // 100].max() > 0.04 * found.max()


@pytest.mark.parametrize("name", MADE)
def test_begins_far_below_its_climax(name: str, sounds: dict[str, Audio]) -> None:
    assert levels(sounds[name])[:5].max() < -15


@pytest.mark.parametrize("name", MADE)
def test_is_loudest_after_the_first_third(name: str, sounds: dict[str, Audio]) -> None:
    found = levels(sounds[name])
    assert len(found) / 3 - 1 <= found.argmax() < WINKS[name] * RATE / STEP


@pytest.mark.parametrize("name", MADE)
def test_loses_its_air_before_the_tail(name: str, sounds: dict[str, Audio]) -> None:
    found = levels(sounds[name])
    after = found[found.argmax() :]
    hole = int(after[:13].argmin())
    assert after[hole] < after[hole : hole + 6].max() - 6


@pytest.mark.parametrize("name", MADE)
def test_breaks_down_where_small_speakers_can_play_it(
    name: str, sounds: dict[str, Audio]
) -> None:
    first = int(levels(sounds[name]).argmax()) * STEP
    climax = sounds[name][first : first + 4 * STEP].mean(axis=1)
    heard = np.abs(np.fft.rfft(climax)) ** 2
    frequencies = np.fft.rfftfreq(len(climax), 1 / RATE)
    body = (frequencies > 150) & (frequencies < 500)
    assert heard[body].sum() > 0.4 * heard.sum()


@pytest.mark.parametrize("name", MADE)
def test_is_wide_but_still_whole_in_mono(name: str, sounds: dict[str, Audio]) -> None:
    found = sounds[name]
    middle, side = found.sum(axis=1), found[:, 0] - found[:, 1]
    assert 0.15 < (side**2).sum() / (middle**2).sum() < 1


@pytest.mark.parametrize("name", MADE)
def test_keeps_the_wink_small(name: str, sounds: dict[str, Audio]) -> None:
    late = levels(sounds[name])[round(WINKS[name] * RATE / STEP) :]
    assert -32 < late.max() < -10


@pytest.mark.parametrize("name", MADE)
def test_leaves_room_for_the_music(name: str, sounds: dict[str, Audio]) -> None:
    assert len(sounds[name]) <= DISASTER.longest * RATE


def test_enters_like_no_other_disaster(sounds: dict[str, Audio]) -> None:
    every = [*sounds.values(), disasters.tornado(1)]
    entrances = np.stack([colour(each[: RATE // 2]) for each in every])
    alike = entrances @ entrances.T - np.eye(len(every))
    assert alike.max() < 0.8


def test_strikes_each_thing_where_it_is_told() -> None:
    hits = (drama.Hit(0, 300, -3, 0.5), drama.Hit(0.2, 200))
    found = drama.hits(bodies.WOOD, hits, 0.1, 1)
    assert [layer[1:] for layer in found] == [(0, -3, 0.5), (0.2, 0, 0)]

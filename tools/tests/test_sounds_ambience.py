"""The loops of the ambience: nobody hears where they begin, and none of them nags."""

import functools
import itertools

import numpy as np
import pytest

from sounds import registry
from sounds.families import AMBIENCE, Effect
from sounds.synth import RATE, Audio

FRAME = RATE // 10
LOOPS = [
    each
    for script, effects in registry.scripts().items()
    for each in effects
    if each.family is AMBIENCE and script != "demo"
]
NOISES = [each for each in LOOPS if each.name not in {"birds-day", "crickets-night"}]


@functools.cache
def heard(effect: Effect) -> Audio:
    return effect.make(1)


@functools.cache
def frames(effect: Effect) -> Audio:
    """The level in dB of six bands in each tenth of a second."""
    pieces = heard(effect).mean(axis=1).reshape(-1, FRAME)
    power = np.abs(np.fft.rfft(pieces * np.hanning(FRAME), axis=1)) ** 2
    frequencies = np.fft.rfftfreq(FRAME, 1 / RATE)
    edges = (60, 200, 500, 1200, 3000, 7000, 16_000)
    bands = [
        power[:, (frequencies >= low) & (frequencies < high)].sum(axis=1)
        for low, high in itertools.pairwise(edges)
    ]
    floor = 1e-3 * power.sum(axis=1).max()
    return np.asarray(10 * np.log10(np.stack(bands, axis=1) + floor))


def named(effects: list[Effect]) -> pytest.MarkDecorator:
    return pytest.mark.parametrize("loop", effects, ids=[one.name for one in effects])


@named(LOOPS)
def test_changes_no_more_at_the_seam_than_elsewhere(loop: Effect) -> None:
    found = frames(loop)
    changes = np.abs(np.diff(found, axis=0, append=found[:1])).max(axis=1)
    assert changes[-1] <= np.percentile(changes, 98)


@named(LOOPS)
def test_has_no_step_at_the_seam(loop: Effect) -> None:
    audio = heard(loop)
    ordinary = np.percentile(np.abs(np.diff(audio, axis=0)), 99.9, axis=0)
    assert (np.abs(audio[0] - audio[-1]) <= ordinary).all()


@named([each for each in LOOPS if each.name != "birds-day"])
def test_leaves_the_middle_to_the_music(loop: Effect) -> None:
    audio = heard(loop)
    power = (np.abs(np.fft.rfft(audio, axis=0)) ** 2).sum(axis=1)
    frequencies = np.fft.rfftfreq(len(audio), 1 / RATE)
    middle = (frequencies > 1000) & (frequencies < 4000)
    assert power[middle].sum() < 0.15 * power.sum()


@named(NOISES)
def test_holds_no_event_that_is_known_on_its_return(loop: Effect) -> None:
    """The loudest second is not alone: another one far from it is as loud."""
    size = 10
    power = (10 ** (frames(loop) / 10)).sum(axis=1).reshape(-1, size).mean(axis=1)
    loudest = int(power.argmax())
    away = np.abs(np.arange(len(power)) - loudest)
    away = np.minimum(away, len(power) - away)
    assert power[away > 2].max() > 0.6 * power[loudest]


HUMMING = ("traffic", "power-hum")  # the power plant holds a G, test_sounds_powerhouse


@named([each for each in NOISES if not each.name.startswith(HUMMING)])
def test_holds_no_tone(loop: Effect) -> None:
    """No narrow line stands out of the noise around it."""
    pieces = heard(loop).mean(axis=1)
    pieces = pieces[: len(pieces) // RATE * RATE].reshape(-1, RATE)
    power = (np.abs(np.fft.rfft(pieces * np.hanning(RATE), axis=1)) ** 2).mean(axis=0)
    around = [np.median(power[at - 12 : at + 13]) for at in range(100, 4000)]
    assert (power[100:4000] / around).max() < 10


def test_lets_the_birds_rest() -> None:
    birds = next(each for each in LOOPS if each.name == "birds-day")
    level = (heard(birds) ** 2).mean(axis=1).reshape(-1, FRAME).mean(axis=1)
    silent = level < 0.01 * np.percentile(level, 99)
    runs = "".join("x" if each else " " for each in silent).split()
    assert sum(len(run) >= 15 for run in runs) >= 4


def test_excuses_only_what_is_far_and_low_from_having_highs() -> None:
    every = registry.unique(registry.scripts()).values()
    muffled = {effect.name for effect in every if effect.muffled}
    by_the_sea_and_beyond = {"city-hum", "owl-night", "ship-horn", "foghorn"}
    behind_walls = {"machines-heavy", "stadium-crowd", "stadium-cheer"}
    across_the_town = {"factory-whistle", "train-horn", "siren-fire", "siren-police"}
    in_the_sky = {"rotor", "jet-takeoff", "jet-landing"}
    far = by_the_sea_and_beyond | behind_walls | across_the_town | in_the_sky
    assert muffled == far

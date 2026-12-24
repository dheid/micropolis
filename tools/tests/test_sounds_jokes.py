"""A joke lives from its timing: a short expectation, and then the turn."""

import numpy as np
import pytest

from answers_fixtures import JOKES, between, level, onsets, strongest, take
from sounds.effects import jokes, jokes_machines, newmap
from sounds.synth import RATE, Audio

LONGEST = 2  # seconds
# seconds: what one expects, and where the turn is at its loudest
TURNS = {
    "joke-cow": ((0, 0.35), (0.6, 1.2)),
    "joke-duck-sneeze": ((0.36, 0.85), (1.0, 1.2)),
    "joke-shower-song": ((0, 0.8), (0.95, 1.4)),
    "joke-cat": ((0.02, 0.6), (0.9, 1.3)),
    "joke-spring": ((0, 0.65), (0.72, 0.95)),
    "joke-hiccup": ((0, 0.7), (0.74, 0.84)),
    "joke-squeaky-toy": ((0, 1.0), (1.09, 1.27)),
    "joke-bell-bonk": ((0.2, 0.68), (0.72, 0.8)),
}


@pytest.fixture(scope="module")
def machine() -> Audio:
    return newmap.map_made(1)


def test_is_told_in_two_seconds() -> None:
    long = [joke.name for joke in JOKES if len(take(joke.name)) > LONGEST * RATE]
    assert long == []


@pytest.mark.parametrize(("name", "parts"), TURNS.items())
def test_turns_louder_than_what_one_expects(
    name: str, parts: tuple[tuple[float, float], tuple[float, float]]
) -> None:
    expected, turn = (level(take(name), *part) for part in parts)
    assert turn > expected + 1.5


@pytest.mark.parametrize(
    ("name", "pause"),
    [
        ("joke-duck-sneeze", (0.88, 0.96)),
        ("joke-cat", (0.68, 0.77)),
        ("joke-snoring", (0.85, 0.91)),
        ("joke-spring", (0.6, 0.71)),
        ("joke-squeaky-toy", (0.99, 1.07)),
    ],
)
def test_holds_its_breath_before_the_turn(
    name: str, pause: tuple[float, float]
) -> None:
    found = take(name)
    assert level(found, *pause) < level(found, 0, 2) - 12


def test_hiccups_beside_the_beat() -> None:
    step = jokes_machines.CHUGS[1]
    late = (jokes_machines.HICCUPS[0][0] / step) % 1
    assert 0.25 < late < 0.85


def test_waits_longer_before_the_sneeze_than_between_the_gasps() -> None:
    first, second = jokes.GASPS
    assert jokes.SNEEZE_AT - sum(second[:2]) > 1.2 * (second[0] - sum(first[:2]))


def test_misses_the_last_note_of_the_leitmotif() -> None:
    trumpet = take("joke-toy-trumpet")
    first, *_, highest = (hertz for _, _, hertz in jokes_machines.FANFARE)
    end = strongest(between(trumpet, 1.3, 1.6))
    assert (end < first, strongest(between(trumpet, 0.65, 0.82)) > highest) == (
        True,
        True,
    )


def test_climbs_before_it_slides_off() -> None:
    assert np.diff([hertz for _, _, hertz in jokes_machines.FANFARE]).min() > 0


def test_ticks_faster_until_somebody_treads_on_the_toy() -> None:
    assert np.diff(np.diff(jokes_machines.SUSPENSE)).max() < 0.005


def test_bonks_without_ringing() -> None:
    bonk = take("joke-bell-bonk")
    assert level(bonk, 0.95, 1.1) < level(bonk, 0.72, 0.8) - 15


def test_squeaks_up_and_wheezes_down() -> None:
    toy = take("joke-squeaky-toy")
    assert strongest(between(toy, 1.12, 1.25)) > 1.3 * strongest(
        between(toy, 1.5, 1.65)
    )


def test_breathes_out_through_the_whistle() -> None:
    sleeper = take("joke-snoring")
    assert strongest(between(sleeper, 1.1, 1.4)) > 4 * strongest(
        between(sleeper, 0.2, 0.7)
    )


def test_makes_a_map_in_two_seconds(machine: Audio) -> None:
    assert len(machine) <= LONGEST * RATE


def test_rattles_all_the_time(machine: Audio) -> None:
    assert len(onsets(between(machine, 0, newmap.WORKS))) > 10


def test_rattles_unevenly(machine: Audio) -> None:
    works = onsets(between(machine, 0, newmap.WORKS))
    assert np.ptp(np.diff(works)) > 0.02


def test_holds_its_breath_before_the_pling(machine: Audio) -> None:
    pause = level(machine, newmap.PLING_AT - 0.06, newmap.PLING_AT - 0.01)
    assert level(machine, newmap.PLING_AT, newmap.PLING_AT + 0.1) > pause + 15


def test_ends_brighter_than_it_works(machine: Audio) -> None:
    pling = between(machine, newmap.PLING_AT, 1.9)
    assert strongest(pling) > 1100 > strongest(between(machine, 0, newmap.WORKS))

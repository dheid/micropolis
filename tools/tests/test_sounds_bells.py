"""Many places have a bell; each has a register, a material and a rhythm of its own."""

import itertools

import numpy as np
import pytest

from answers_fixtures import level, onsets, spectrum, strongest, take
from sounds.effects import fire, meltdown, voices_services, voices_town

# the bells, and how often each is struck
STRUCK = {
    ("voice-home", 1): 2,
    ("voice-shop", 1): 5,
    ("voice-fire-station", 1): 4,
    ("voice-church", 1): 1,
    ("voice-city-hall", 2): 1,
    ("voice-train-station", 1): 3,
    ("voice-hospital", 1): 2,
    ("voice-airport", 1): 2,
}


@pytest.mark.parametrize(("bell", "often"), STRUCK.items())
def test_strikes_as_often_as_its_place_is_known_for(
    bell: tuple[str, int], often: int
) -> None:
    found = len(onsets(take(*bell)))
    assert found >= often if bell[0] == "voice-shop" else found == often


def test_gives_bells_with_the_same_rhythm_notes_of_their_own() -> None:
    notes = sorted((often, strongest(take(*bell))) for bell, often in STRUCK.items())
    near = [
        (one, other)
        for one, other in itertools.combinations(notes, 2)
        if one[0] == other[0] and abs(np.log2(one[1] / other[1])) < 1 / 6
    ]
    assert near == []


def test_hangs_the_church_bell_deepest_and_the_shop_bell_highest() -> None:
    notes = {bell[0]: strongest(take(*bell)) for bell in STRUCK}
    order = sorted(notes, key=lambda name: notes[name])
    assert (order[0], order[-1]) == ("voice-church", "voice-shop")


def test_rings_the_door_downwards_and_the_departure_upwards() -> None:
    ways = []
    for name in ("voice-home", "voice-airport"):
        found = take(name)
        first, last = (strongest(found[at : at + 24_000]) for at in (2000, 60_000))
        ways.append(np.sign(last - first))
    assert ways == [-1, 1]


def test_strikes_the_gong_of_the_station_in_pairs_unlike_the_bell_of_a_fire() -> None:
    steps = np.diff(voices_services.ALARMS[0])
    assert steps.max() > 2 * steps.min() > 2 * fire.STROKE * 0.9


def test_keeps_the_gong_deeper_than_the_bell_of_a_fire() -> None:
    assert strongest(take("voice-fire-station")) < 0.7 * fire.RINGING


def test_lets_the_till_and_the_desk_have_bells_of_their_own() -> None:
    desk = strongest(take("voice-city-hall", 2))
    assert abs(np.log2(desk / 1174.66)) > 0.5  # D6, the bell of the yearly budget


def test_beeps_softly_and_nearly_pure() -> None:
    frequencies, power = spectrum(take("voice-hospital"))
    near = np.abs(frequencies - voices_services.BEEP) < 60
    assert power[near].sum() > 0.9 * power.sum()


def test_lets_the_church_ring_longest() -> None:
    late = {
        bell[0]: level(take(*bell), 0.9, 1.0) - level(take(*bell), 0, 0.1)
        for bell in STRUCK
        if STRUCK[bell] == 1
    }
    assert late["voice-church"] > late["voice-city-hall"]


def test_whistles_with_a_pea_that_no_kettle_has() -> None:
    whistle = take("voice-police")[4800:43_200]
    envelope = np.abs(whistle).reshape(-1, 192).max(axis=1)
    beats = np.abs(np.fft.rfft(envelope - envelope.mean()))
    often = np.fft.rfftfreq(len(envelope), 1 / 500)[np.argmax(beats)]
    assert often == pytest.approx(voices_services.PEA, abs=3)


def test_ticks_the_counter_without_the_hooter_of_the_meltdown() -> None:
    frequencies, power = spectrum(take("voice-nuclear"))
    hooting = (frequencies > 100) & (frequencies < 260)
    assert power[hooting].sum() < 0.05 * power.sum()


def test_stamps_after_it_has_touched_the_pad() -> None:
    stamp = take("voice-city-hall", 1)
    assert level(stamp, 0.3, 0.34) > level(stamp, 0, 0.04) + 6


def test_blows_the_whistle_of_the_works_on_more_than_one_pipe() -> None:
    frequencies, power = spectrum(take("voice-factory"))
    pipes = [
        power[np.abs(frequencies - hertz) < 15].sum() / power.sum()
        for hertz, _ in voices_town.PIPES
    ]
    assert min(pipes) > 0.04


def test_keeps_the_gong_of_the_egg_timer_apart_from_every_bell() -> None:
    timer = strongest(meltdown.egg_timer(1))
    notes = [strongest(take(*bell)) for bell in STRUCK]
    assert min(abs(np.log2(note / timer)) for note in notes) > 1 / 6

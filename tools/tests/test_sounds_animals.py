"""The single sounds of nature, the water and the playground."""

from collections.abc import Callable

import numpy as np
import pytest

from sounds.effects import playground, waterside, wildlife
from sounds.synth import RATE, Audio


def strongest(audio: Audio) -> float:
    size = 1 << 19
    return float(np.abs(np.fft.rfft(audio, size)).argmax() * RATE / size)


def piece(audio: Audio, first: float, last: float) -> Audio:
    return audio[round(first * RATE) : round(last * RATE)]


def level(audio: Audio) -> float:
    return float(np.sqrt((audio**2).mean()))


def test_lets_the_tit_sing_high_and_low_by_turns() -> None:
    song = wildlife.bird(1)
    found = [strongest(piece(song, *at)) for at in ((0.02, 0.09), (0.13, 0.23))]
    assert found == pytest.approx(wildlife.TIT, rel=0.03)


def test_lets_the_blackbird_sing_lower_than_the_others() -> None:
    songs = [strongest(wildlife.bird(number)) for number in (1, 2, 3, 4)]
    assert int(np.argmin(songs)) == 1


def test_lets_the_chaffinch_run_down_the_stairs() -> None:
    song = wildlife.bird(3)
    pitches = [strongest(piece(song, at, at + 0.2)) for at in (0, 0.5, 0.9)]
    assert max(np.diff(pitches)) < 0


@pytest.mark.parametrize("seed", [1, 2])
def test_lets_the_roll_of_the_woodpecker_die_away(seed: int) -> None:
    roll = wildlife.woodpecker(seed)
    drum = wildlife.DRUMS[seed - 1]
    end = drum.strokes * (drum.first + drum.last) / 2
    assert level(piece(roll, 0.8 * end, end)) < 0.6 * level(piece(roll, 0.1, 0.3))


@pytest.mark.parametrize(("seed", "hertz"), [(1, 493.88), (2, 392)])
def test_hoots_on_a_note_of_the_music(seed: int, hertz: float) -> None:
    assert strongest(wildlife.owl(seed)) == pytest.approx(hertz, rel=0.02)


def test_croaks_in_syllables() -> None:
    croak = wildlife.frog(1)
    called, between = level(piece(croak, 0.05, 0.2)), level(piece(croak, 0.3, 0.33))
    assert between < called / 2


def test_laughs_down_the_stairs() -> None:
    first, last = (playground.LAUGH[number] for number in (0, -1))
    assert (first > last, all(np.diff(playground.LAUGH) < 0)) == (True, True)


def test_puts_no_room_behind_the_children() -> None:
    found = playground.children(2)
    called, silent = piece(found, 0.2, 0.7), piece(found, 0.88, 0.97)
    assert level(silent) < 0.01 * level(called)


@pytest.mark.parametrize("seed", [1, 2, 3])
def test_gives_the_gull_a_hoarse_throat_with_overtones(seed: int) -> None:
    found = waterside.gull(seed)
    power = np.abs(np.fft.rfft(found)) ** 2
    frequencies = np.fft.rfftfreq(len(found), 1 / RATE)
    assert power[frequencies > 1500].sum() > 0.2 * power.sum()


HORNS: list[tuple[Callable[[int], Audio], int]] = [
    (waterside.ship_horn, 1),
    (waterside.ship_horn, 2),
    (waterside.foghorn, 1),
]


@pytest.mark.parametrize(("horn", "seed"), HORNS)
def test_blows_dull_but_for_small_speakers_too(
    horn: Callable[[int], Audio], seed: int
) -> None:
    found = horn(seed)
    power = np.abs(np.fft.rfft(found)) ** 2
    frequencies = np.fft.rfftfreq(len(found), 1 / RATE)
    middle = power[(frequencies > 200) & (frequencies < 2000)].sum()
    sharp = power[frequencies > 2000].sum()
    assert middle > max(0.5 * power.sum(), 100 * sharp)


def test_ends_the_fog_horn_with_a_grunt() -> None:
    found = waterside.foghorn(1)
    whole = np.abs(np.fft.rfft(piece(found, 2.45, 2.8), RATE))
    old, new = (whole[round(4 * hertz)] for hertz in (98.0, 0.747 * 98))
    assert new > 2 * old


def test_rings_the_buoy_out_of_step() -> None:
    gaps = [np.diff([second for second, _ in sways]) for sways in waterside.SWAYS]
    assert min(gap.std() / gap.mean() for gap in gaps) > 0.2

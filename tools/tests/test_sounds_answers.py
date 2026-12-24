"""A queried building answers: at once, shortly, and with a voice of its own."""

import itertools
import re
from pathlib import Path

import numpy as np

from answers_fixtures import (
    EVERY,
    JOKES,
    TAKES,
    above,
    apart,
    begins_at_once,
    between,
    level,
    spectrum,
    take,
)
from sounds.synth import RATE

GAME = (
    Path(__file__).resolve().parents[2]
    / "micropolis-presentation-client/src/main/java/micropolisj/presentation/client"
    / "audio/BuildingVoice.java"
)
KIND = re.compile(r'^  [A-Z_]+\("([a-z-]+)", (?:"([a-z-]+)"|null)\)', re.MULTILINE)
LONGEST = 1.5  # seconds
SMALL = 250  # Hz, from where small speakers play in full
HEARD = 0.45  # share of the energy that they have to play
SOUNDS = [*TAKES, *((joke.name, 1) for joke in JOKES)]
CONFUSED = 9  # dB, colour and course together: below it two voices are mixed up


def test_has_a_sound_for_every_name_of_the_game() -> None:
    kinds = KIND.findall(GAME.read_text(encoding="utf-8"))
    voices = {f"voice-{answer}" for answer, _ in kinds}
    assert voices | {f"joke-{joke}" for _, joke in kinds if joke} == set(EVERY)


def test_answers_within_a_second_and_a_half() -> None:
    late = [each for each in TAKES if len(take(*each)) > LONGEST * RATE]
    assert late == []


def test_answers_the_hand_at_once() -> None:
    late = [each for each in SOUNDS if not begins_at_once(take(*each))]
    assert late == []


def test_is_known_on_small_speakers() -> None:
    deep = [each for each in SOUNDS if above(take(*each), SMALL) < HEARD]
    assert deep == []


def test_gives_every_place_a_voice_of_its_own() -> None:
    alike = [
        (one, other, round(difference, 1))
        for one, other in itertools.combinations(TAKES, 2)
        if one[0] != other[0]
        and (difference := apart(take(*one), take(*other))) < CONFUSED
    ]
    assert alike == []


def test_lets_the_wind_glide_and_the_wire_stand() -> None:
    def ways(name: str) -> float:
        """By how many octaves the middle of the sound moves over a quarter second."""
        middles = []
        for start in np.arange(0.05, 0.8, 0.25):
            frequencies, power = spectrum(between(take(name), start, start + 0.25))
            heard = frequencies > SMALL
            middles.append((frequencies * power)[heard].sum() / power[heard].sum())
        return float(np.ptp(np.log2(middles)))

    assert ways("voice-land") > 2 * ways("voice-power")


def test_lets_two_blades_pass_with_a_rest_between_them() -> None:
    found = take("voice-wind-turbine")
    rest = level(found, 0.34, 0.4)
    assert min(level(found, 0.09, 0.15), level(found, 0.59, 0.65)) > rest + 9


def test_drops_the_fog_horn_into_its_grunt() -> None:
    found = take("voice-seaport")
    early, late = (between(found, at, at + 0.2) for at in (0.3, 0.82))
    tops = [
        frequencies[power > power.max() / 30].max()
        for frequencies, power in map(spectrum, (early, late))
    ]
    assert tops[1] < tops[0]


def test_lets_the_dog_open_its_mouth_twice() -> None:
    dog = take("voice-home", 2)
    pause = level(dog, 0.19, 0.23)
    assert min(level(dog, 0.02, 0.08), level(dog, 0.26, 0.32)) > pause + 10

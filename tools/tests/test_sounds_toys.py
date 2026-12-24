"""The small mouths, reeds and whistles of the answers."""

import numpy as np
import pytest

from answers_fixtures import above, level, strongest
from sounds import bodies, toys
from sounds.synth import RATE
from sounds.toys import Shape, Sound

REED = Sound(
    pitch=((0, 440), (0.3, 440)),
    course=((0, 1), (0.3, 1)),
    mouth=(Shape(0, (440, 900, 2000)),),
)


def test_takes_turns_and_begins_again() -> None:
    assert [toys.variant("ab", seed) for seed in (1, 2, 3)] == ["a", "b", "a"]


def test_glides_in_octaves() -> None:
    assert toys.glide(((0, 100), (0.2, 400)))[RATE // 10] == pytest.approx(
        200, rel=0.01
    )


def test_moves_a_level_until_its_last_point() -> None:
    assert len(toys.curve(((0, 0), (0.1, 1), (0.25, 0)))) == RATE // 4


def test_forms_what_a_mouth_says() -> None:
    noise = np.random.default_rng(1).standard_normal(RATE // 2)
    dark, bright = (
        toys.spoken(noise, (Shape(0, formants),))
        for formants in ((300, 700, 1500), (900, 2200, 3500))
    )
    assert above(bright, 1200) > 2 * above(dark, 1200)


def test_speaks_at_the_pitch_that_it_was_given() -> None:
    assert strongest(toys.voiced(REED, 1)) == pytest.approx(440, abs=3)


def test_rattles_a_rough_voice() -> None:
    smooth, rough = (
        np.abs(toys.voiced(REED._replace(rough=share), 1)).reshape(-1, 960).max(axis=1)
        for share in (0, 0.9)
    )
    assert np.ptp(rough[3:-3]) > 2 * np.ptp(smooth[3:-3])


def test_whistles_a_note_that_closes_softly() -> None:
    note = toys.whistled(((0, 3000), (0.1, 3000)), 1)
    assert level(note, 0.09, 0.1) < level(note, 0.02, 0.05) - 6


def test_blows_air_around_a_pitch() -> None:
    assert strongest(toys.air(((0, 1000), (0.4, 1000)), 0.05, 1)) == pytest.approx(
        1000, rel=0.08
    )


def test_strikes_a_body_when_told() -> None:
    layers = toys.strokes(bodies.WOOD, ((0, 200, 0), (0.1, 300, -6)), 0.1, 1)
    assert [(layer.start, layer.level) for layer in layers] == [(0, 0), (0.1, -6)]


def test_is_gone_at_its_end() -> None:
    layers = toys.strokes(bodies.STEEL, ((0, 400, 0),), 1, 1)
    found = toys.ended(layers, 0.5, 0.2)
    assert (len(found), abs(found[-1]) < 1e-6) == (RATE // 2, True)

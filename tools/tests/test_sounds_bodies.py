"""Things that are struck or plucked."""

import numpy as np
import pytest

from sounds import bodies
from sounds.synth import RATE, Audio


def strongest(audio: Audio) -> float:
    size = 1 << 20
    return float(np.abs(np.fft.rfft(audio, size)).argmax() * RATE / size)


def late_share(audio: Audio) -> float:
    late = audio[len(audio) // 2 :]
    return float((late**2).sum() / ((audio**2).sum() + 1e-20))


@pytest.mark.parametrize(
    "body", [bodies.WOOD, bodies.METAL, bodies.GLASS], ids=["wood", "metal", "glass"]
)
def test_sounds_at_the_pitch_of_its_first_partial(body: bodies.Body) -> None:
    found = bodies.struck(body, 440, 0.4, 1)
    assert strongest(found) == pytest.approx(440, rel=0.02)


def test_lets_metal_ring_longer_than_wood() -> None:
    wood, metal = (
        late_share(bodies.struck(body, 440, 0.4, 1))
        for body in (bodies.WOOD, bodies.METAL)
    )
    assert metal > 10 * wood


def test_strikes_another_variant_from_another_seed() -> None:
    first, second = (bodies.struck(bodies.WOOD, 440, 0.1, seed) for seed in (1, 2))
    assert not np.array_equal(first, second)


def test_begins_a_stroke_at_once() -> None:
    found = bodies.struck(bodies.WOOD, 440, 0.1, 1)
    assert np.abs(found[: RATE // 500]).max() > 0.3


def test_plucks_a_string_at_its_pitch() -> None:
    found = bodies.plucked(220, 0.5, 1)
    spectrum = np.abs(np.fft.rfft(found, 1 << 20))
    near = slice(int(180 * (1 << 20) / RATE), int(260 * (1 << 20) / RATE))
    assert (spectrum[near].argmax() + near.start) * RATE / (1 << 20) == pytest.approx(
        220, rel=0.01
    )


def test_lets_a_plucked_string_die_away() -> None:
    assert late_share(bodies.plucked(220, 1, 1)) < 0.2

"""The painted cars of the wide road keep right and off its middle."""

import itertools

import pytest

import draw_wide_roads
from pixel_art import TILE, WHITE

IMAGES = range(4)


def fronts(ways: str, step: int) -> list[tuple[int, int]]:
    """The white pixels, which show where the cars drive to."""
    picture = draw_wide_roads.cars(ways, step, heavy=False)
    return [
        (x, y)
        for x in range(TILE)
        for y in range(TILE)
        if picture.getpixel((x, y)) == (*WHITE, 255)
    ]


def drawn(ways: str, step: int, *, heavy: bool) -> list[tuple[int, int]]:
    alpha = draw_wide_roads.cars(ways, step, heavy=heavy).getchannel("A")
    return [(x, y) for x in range(TILE) for y in range(TILE) if alpha.getpixel((x, y))]


def test_moves_the_cars_below_the_middle_to_the_east() -> None:
    eastward = [[x for x, y in fronts("EW", step) if y > TILE // 2] for step in IMAGES]
    places = [xs[0] for xs in eastward if xs]
    steps = {(b - a) % TILE for a, b in itertools.pairwise(places)}
    assert steps == {TILE // 4}


@pytest.mark.parametrize("step", IMAGES)
def test_keeps_the_middle_of_a_straight_road_free(step: int) -> None:
    rows = {y for _, y in drawn("EW", step, heavy=True)}
    assert rows.isdisjoint(draw_wide_roads.MIDDLE)


@pytest.mark.parametrize("ways", draw_wide_roads.CAR_ROWS)
def test_shows_more_cars_in_heavy_traffic(ways: str) -> None:
    light, heavy = (
        sum(len(drawn(ways, step, heavy=busy)) for step in IMAGES)
        for busy in (False, True)
    )
    assert heavy > light


@pytest.mark.parametrize("ways", ["NE", "ES", "SW", "NW"])
def test_drives_the_cars_of_a_curve_on_the_road(ways: str) -> None:
    places = [place for step in IMAGES for place in fronts(ways, step)]
    assert all(draw_wide_roads.is_asphalt(ways, x, y) for x, y in places)

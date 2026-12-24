"""The heights that are computed from the bodies of the art files."""

import json
from collections.abc import Sequence

import pytest
from PIL import Image

import relief

SIZE = 12
GROUND = (0, 0, 0, 255)


def sprite(
    bodies: Sequence[dict[str, object]], owner: Sequence[int], shade: Sequence[int]
) -> str:
    record = {
        "sprite": "house",
        "w": SIZE,
        "h": SIZE,
        "bodies": bodies,
        "owner": owner,
        "shade": shade,
    }
    return "relief " + json.dumps(record)


def body(
    shape: str, numbers: Sequence[float], foot: tuple[int, int] = (0, 0), on: int = 0
) -> dict[str, object]:
    return {"shape": shape, "numbers": numbers, "foot": foot, "on": on}


def drawn(
    *bodies: dict[str, object], owner: int = 1, shade: int = 0, sheet: str = ""
) -> Image.Image:
    """A picture whose pixels all belong to one body."""
    everywhere = SIZE * SIZE
    lines = [sprite(bodies, [owner, everywhere], [shade, everywhere]), sheet]
    picture = Image.new("RGBA", (SIZE, SIZE), "red")
    return relief.Reliefs("\n".join(lines)).picture("house", picture)


def height(image: Image.Image, x: int, y: int) -> int:
    return pixel(image, x, y)[0]


def depth(image: Image.Image, x: int, y: int) -> int:
    return pixel(image, x, y)[1]


def pixel(image: Image.Image, x: int, y: int) -> tuple[int, ...]:
    found = image.getpixel((x, y))
    assert isinstance(found, tuple)
    return found


# a block with its front wall on the line 11, 4 deep and 5 high, so that its roof fills
# the rows 2 to 5 and its wall the rows 6 to 10
BLOCK = body("block", [0, 11, SIZE, 4, 5])


def test_a_picture_without_a_body_is_flat() -> None:
    assert pixel(drawn(owner=0), 3, 3) == GROUND


def test_a_picture_that_no_art_file_tells_about_is_flat() -> None:
    picture = Image.new("RGBA", (SIZE, SIZE), "red")
    assert pixel(relief.Reliefs("").picture("road", picture), 3, 3) == GROUND


def test_a_transparent_pixel_stays_transparent() -> None:
    picture = Image.new("RGBA", (SIZE, SIZE))
    assert pixel(relief.Reliefs("").picture("road", picture), 3, 3)[3] == 0


def test_a_roof_is_as_high_as_its_block() -> None:
    assert height(drawn(BLOCK), 3, 4) == 5


def test_a_front_wall_falls_to_the_ground() -> None:
    wall = drawn(BLOCK)
    assert [height(wall, 3, y) for y in range(6, 11)] == [5, 4, 3, 2, 1]


def test_a_block_reaches_as_far_back_behind_its_wall_as_it_is_deep() -> None:
    assert depth(drawn(BLOCK), 3, 8) == 4


def test_a_roof_reaches_back_to_its_far_edge() -> None:
    assert [depth(drawn(BLOCK), 3, y) for y in (2, 5)] == [1, 4]


def test_a_body_on_a_roof_starts_at_the_height_of_the_roof() -> None:
    sign = body("upright", [4, 2], foot=(3, 3), on=1)
    assert height(drawn(BLOCK, sign, owner=2), 3, 1) == 5 + 3


def test_the_painted_shade_is_the_blue_of_the_picture() -> None:
    assert pixel(drawn(owner=0, shade=1), 3, 3) == (0, 0, 255, 255)


# the first row that is higher than those before and after it
@pytest.mark.parametrize(
    ("shape", "numbers", "top", "low"),
    [
        ("gable", [0, 11, SIZE, 6, 3, 2], (5, 3), (5, 2)),
        ("gable_front", [0, 11, SIZE, 4, 3, 3], (6, 2), (0, 2)),
        ("saw_hall", [0, 11, SIZE, 8, 2, 1], (5, 4), (5, 1)),
        ("cylinder", [6, 11, 5, 4, 3], (6, 4), (6, 9)),
        ("ball", [6, 6, 5, 5], (6, 4), (6, 9)),
        ("heap", [6, 11, 6], (6, 7), (1, 10)),
        ("bowl", [6, 6, 5, 4, 2, 4, 3], (6, 3), (6, 6)),
    ],
)
def test_a_shape_is_higher_at_its_top(
    shape: str, numbers: list[float], top: tuple[int, int], low: tuple[int, int]
) -> None:
    image = drawn(body(shape, numbers))
    assert height(image, *top) > height(image, *low)


def test_a_wall_of_a_front_gable_falls_to_the_ground() -> None:
    gable = drawn(body("gable_front", [0, 11, SIZE, 4, 3, 3]))
    assert height(gable, 6, 10) == 1


def test_the_wall_of_a_bowl_falls_from_its_rim() -> None:
    bowl = drawn(body("bowl", [6, 4, 5, 4, 2, 3, 3]))
    assert [height(bowl, 6, y) for y in (8, 9, 10, 11)] == [2, 1, 0, 0]


def test_a_slab_is_as_high_everywhere() -> None:
    assert pixel(drawn(body("slab", [5])), 1, 9) == (5, 5, 0, 255)


def test_a_part_shows_its_piece_of_the_whole() -> None:
    whole = sprite([BLOCK], [1, SIZE * SIZE], [0, SIZE * SIZE])
    part = json.dumps({"sprite": "part", "w": 6, "h": 6, "part": ["house", 0, -5]})
    reliefs = relief.Reliefs(f"{whole}\nrelief {part}")
    image = reliefs.picture("part", Image.new("RGBA", (6, 6), "red"))
    assert height(image, 0, 1) == 5


def test_a_sheet_stacks_its_cells() -> None:
    whole = sprite([BLOCK], [1, SIZE * SIZE], [0, SIZE * SIZE])
    sheet = json.dumps({"sheet": "homes", "cells": ["house", "house"]})
    reliefs = relief.Reliefs(f"{whole}\nrelief {sheet}")
    image = reliefs.picture("homes", Image.new("RGBA", (SIZE, 2 * SIZE), "red"))
    assert height(image, 3, SIZE + 4) == 5


def test_an_unknown_shape_is_named() -> None:
    with pytest.raises(ValueError, match="no shape cube"):
        drawn(body("cube", []))

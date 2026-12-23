#!/usr/bin/env python3
"""Draws the wide road of the modern mode.

It has eleven tiles and tool icons, 16 pixels per tile.

The shapes are those of the roads of the original, in the same order. The wide road
fills its tile up to a light curb where the normal road leaves a strip of earth, and has
a solid double center line instead of a dashed one, so that the two are told apart
without color and when the map is zoomed out.

Run these:

    # draw
    uv run python tools/draw_wide_roads.py
    # exit 1 if a picture differs
    uv run python tools/draw_wide_roads.py --check
"""

import argparse
import sys

from PIL import Image

import pixel_art
from flatten_tool_icons import shows
from pixel_art import (
    DARK,
    EARTH,
    GAME_IMAGES,
    LIGHT,
    NOTHING,
    TILE,
    WHITE,
    YELLOW,
    Color,
)

# the ways of each shape, in the order of the road tiles from the horizontal one to the
# crossing
SHAPES = ("EW", "NS", "NE", "ES", "SW", "NW", "NEW", "NES", "ESW", "NSW", "NESW")

# the asphalt leaves one pixel at each side for the curb
MARGIN = 1
# the two pixels of the double line lie around the middle of the tile
MIDDLE = (TILE // 2 - 1, TILE // 2)
# the outer lanes, marked with dashes
LANES = (4, TILE - 5)
# the dashes of a curve are 3 pixels long with gaps of 3
DASH, DASH_PITCH = 3, 6
# a junction of three or four ways keeps its middle free of lines, out to this distance
# from the edges
JUNCTION_WAYS, JUNCTION_EDGE = 3, 5
# the corner that a curve turns around, as (x, y) of the tile edges
CORNERS = {"NE": (TILE, 0), "ES": (TILE, TILE), "SW": (0, TILE), "NW": (0, 0)}


def inner(value: int) -> bool:
    """Whether a column or row lies within the curbs."""
    return MARGIN <= value < TILE - MARGIN


def arm(way: str, along: int, across: int) -> bool:
    """Whether the pixel lies on the arm towards an edge.

    The arm leads from the middle of the tile to the edge of way.
    """
    half = TILE // 2
    toward = {
        "N": across < half,
        "S": across >= half,
        "W": along < half,
        "E": along >= half,
    }
    return toward[way] and inner(along if way in "NS" else across)


def is_asphalt(ways: str, x: int, y: int) -> bool:
    """Whether the pixel of the shape is road."""
    if ways in CORNERS:
        return MARGIN <= radius(ways, x, y) < TILE - MARGIN
    return (inner(x) and inner(y)) or any(arm(way, x, y) for way in ways)


def radius(ways: str, x: int, y: int) -> float:
    """The distance of a pixel from the corner that a curve turns around."""
    corner_x, corner_y = CORNERS[ways]
    return float(((x + 0.5 - corner_x) ** 2 + (y + 0.5 - corner_y) ** 2) ** 0.5)


def marking(ways: str, x: int, y: int) -> Color | None:
    """The color of the marking at the pixel, or None."""
    if ways in CORNERS:
        distance = radius(ways, x, y)
        if TILE // 2 - 1 <= distance < TILE // 2 + 1:
            return YELLOW
        dashed = (x + y) % DASH_PITCH < DASH
        return (
            WHITE
            if dashed and any(lane <= distance < lane + 1 for lane in LANES)
            else None
        )
    junction = len(ways) >= JUNCTION_WAYS
    for way in ways:
        along, across = (x, y) if way in "EW" else (y, x)
        ahead = along >= TILE // 2 if way in "ES" else along < TILE // 2
        if not ahead or (junction and JUNCTION_EDGE <= along < TILE - JUNCTION_EDGE):
            continue
        if across in MIDDLE:
            return YELLOW
        if not junction and across in LANES and along % 8 in (2, 3, 4):
            return WHITE
    return None


def tile(ways: str) -> Image.Image:
    """One tile of the wide road of the given shape."""
    picture = Image.new("RGB", (TILE, TILE), EARTH)
    asphalt = {
        (x, y) for x in range(TILE) for y in range(TILE) if is_asphalt(ways, x, y)
    }
    for x in range(TILE):
        for y in range(TILE):
            if (x, y) in asphalt:
                picture.putpixel((x, y), marking(ways, x, y) or DARK)
            elif any(
                (x + dx, y + dy) in asphalt for dx in (-1, 0, 1) for dy in (-1, 0, 1)
            ):
                picture.putpixel((x, y), LIGHT)
    return picture


def sheet() -> Image.Image:
    """All shapes below each other, as the game reads them."""
    picture = Image.new("RGB", (TILE, TILE * len(SHAPES)), EARTH)
    for row, ways in enumerate(SHAPES):
        picture.paste(tile(ways), (0, row * TILE))
    return picture


def symbol() -> Image.Image:
    """The wide road of the icon runs across it.

    It is drawn anew, because 16 pixels cannot be enlarged evenly.
    """
    picture = Image.new(
        "RGB", (pixel_art.ICON_PICTURE, pixel_art.ICON_PICTURE), NOTHING
    )
    width = picture.width
    for x in range(width):
        for y in range(3, 21):
            picture.putpixel((x, y), LIGHT if y in (3, 20) else DARK)
        for y in (11, 12):
            picture.putpixel((x, y), YELLOW)
        if x % 8 in (2, 3, 4):
            for y in (7, 16):
                picture.putpixel((x, y), WHITE)
    return picture


def pictures() -> dict[str, Image.Image]:
    """All pictures as {path below game-images: image}."""
    icons = pixel_art.tool_icons(symbol(), (YELLOW, DARK), EARTH)
    result = {"tiles/wide_roads.png": sheet()}
    result |= {
        f"icons/icwideroad{suffix}.png": image for suffix, image in icons.items()
    }
    return result


def main() -> int:
    """Writes or checks the pictures of the wide road."""
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument(
        "--check",
        action="store_true",
        help="report committed pictures that differ, write nothing",
    )
    arguments = parser.parse_args()
    differing = []
    for path, image in pictures().items():
        target = GAME_IMAGES / path
        if target.exists() and shows(target, image.convert("RGBA")):
            continue
        differing.append(path)
        if not arguments.check:
            image.save(target, "PNG", optimize=True)
    if arguments.check and differing:
        print(
            "Pictures that differ from tools/draw_wide_roads.py: "
            + ", ".join(differing)
        )
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())

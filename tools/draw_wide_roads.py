#!/usr/bin/env python3
"""Draws the wide road of the modern mode: its eleven tiles and its tool icons (placeholders until #234).

The shapes are those of the roads of the original, in the same order. The wide road fills its tile up to a light curb
where the normal road leaves a strip of earth, and has a solid double center line instead of a dashed one, so that the
two are told apart without color and when the map is zoomed out.

Setup:  python3 -m pip install -r tools/requirements.txt
Draw:   python3 tools/draw_wide_roads.py
Check:  python3 tools/draw_wide_roads.py --check    (exit 1 if a picture differs)
"""

import argparse
import sys

from PIL import Image

import pixel_art
from flatten_tool_icons import shows
from pixel_art import DARK, EARTH, GAME_IMAGES, LIGHT, NOTHING, TILE, WHITE, YELLOW

# the ways of each shape, in the order of the road tiles from the horizontal one to the crossing
SHAPES = ("EW", "NS", "NE", "ES", "SW", "NW", "NEW", "NES", "ESW", "NSW", "NESW")

# the asphalt leaves one pixel at each side for the curb
MARGIN = 1
# the two pixels of the double line lie around the middle of the tile
MIDDLE = (TILE // 2 - 1, TILE // 2)
# the outer lanes, marked with dashes
LANES = (4, TILE - 5)
# the corner that a curve turns around, as (x, y) of the tile edges
CORNERS = {"NE": (TILE, 0), "ES": (TILE, TILE), "SW": (0, TILE), "NW": (0, 0)}


def inner(value):
    return MARGIN <= value < TILE - MARGIN


def arm(way, along, across):
    """Whether the pixel at (along, across) lies on the arm from the middle of the tile to the edge of way."""
    half = TILE // 2
    toward = {"N": across < half, "S": across >= half, "W": along < half, "E": along >= half}
    return toward[way] and inner(along if way in "NS" else across)


def is_asphalt(ways, x, y):
    if ways in CORNERS:
        return MARGIN <= radius(ways, x, y) < TILE - MARGIN
    return (inner(x) and inner(y)) or any(arm(way, x, y) for way in ways)


def radius(ways, x, y):
    corner_x, corner_y = CORNERS[ways]
    return ((x + 0.5 - corner_x) ** 2 + (y + 0.5 - corner_y) ** 2) ** 0.5


def marking(ways, x, y):
    """The color of the marking at the pixel, or None."""
    if ways in CORNERS:
        distance = radius(ways, x, y)
        if TILE // 2 - 1 <= distance < TILE // 2 + 1:
            return YELLOW
        dashed = (x + y) % 6 < 3
        return WHITE if dashed and any(lane <= distance < lane + 1 for lane in LANES) else None
    # a junction of three or four ways keeps its middle free of lines
    junction = len(ways) > 2
    for way in ways:
        along, across = (x, y) if way in "EW" else (y, x)
        ahead = along >= TILE // 2 if way in "ES" else along < TILE // 2
        if not ahead or (junction and 5 <= along < TILE - 5):
            continue
        if across in MIDDLE:
            return YELLOW
        if not junction and across in LANES and along % 8 in (2, 3, 4):
            return WHITE
    return None


def tile(ways):
    picture = Image.new("RGB", (TILE, TILE), EARTH)
    asphalt = {(x, y) for x in range(TILE) for y in range(TILE) if is_asphalt(ways, x, y)}
    for x in range(TILE):
        for y in range(TILE):
            if (x, y) in asphalt:
                picture.putpixel((x, y), marking(ways, x, y) or DARK)
            elif any((x + dx, y + dy) in asphalt for dx in (-1, 0, 1) for dy in (-1, 0, 1)):
                picture.putpixel((x, y), LIGHT)
    return picture


def sheet():
    picture = Image.new("RGB", (TILE, TILE * len(SHAPES)), EARTH)
    for row, ways in enumerate(SHAPES):
        picture.paste(tile(ways), (0, row * TILE))
    return picture


def symbol():
    """The wide road of the icon runs across it, drawn anew, because 16 pixels cannot be enlarged evenly."""
    picture = Image.new("RGB", (pixel_art.ICON_PICTURE, pixel_art.ICON_PICTURE), NOTHING)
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


def pictures():
    """All pictures as {path below game-images: image}."""
    icons = pixel_art.tool_icons(symbol(), (YELLOW, DARK), EARTH)
    result = {"tiles/wide_roads.png": sheet()}
    result |= {f"icons/icwideroad{suffix}.png": image for suffix, image in icons.items()}
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="report committed pictures that differ, write nothing")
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
        print("Pictures that differ from tools/draw_wide_roads.py: " + ", ".join(differing))
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())

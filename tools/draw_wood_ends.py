#!/usr/bin/env python3
"""Puts the classic picture of the narrow ends of woods together from the forest edges of terrain.png.

Only the modern mode shows these tiles (WoodEdges), but every sheet needs a classic picture, which stands in for a
modern one. Each quarter of an end comes from the corner piece that has woods on the same sides of that quarter.

Setup:  python3 -m pip install -r tools/requirements.txt
Draw:   python3 tools/draw_wood_ends.py
Check:  python3 tools/draw_wood_ends.py --check    (exit 1 if the picture differs)
"""

import argparse
import sys

from PIL import Image

from flatten_tool_icons import shows
from pixel_art import GAME_IMAGES, TILE

# the sides with woods, in the order of drawn_tiles.rc
ENDS = ("", "N", "E", "S", "W", "NS", "EW")
# the tiles with woods on two sides that meet, and how many numbers before them their second variant is
CORNERS = {"NE": 34, "SE": 36, "NW": 32, "SW": 30}
VARIANTS = (0, 8)

TARGET = GAME_IMAGES / "tiles/wood_ends.png"


def corner(sides, vertical, horizontal):
    """The corner piece whose quarter at vertical (N or S) and horizontal (W or E) has woods on the same sides."""
    opposite = {"N": "S", "S": "N", "W": "E", "E": "W"}
    return CORNERS["".join(side if side in sides else opposite[side] for side in (vertical, horizontal))]


def tile(terrain, sides, variant):
    picture = Image.new("RGB", (TILE, TILE))
    half = TILE // 2
    for top, vertical in ((0, "N"), (half, "S")):
        for left, horizontal in ((0, "W"), (half, "E")):
            row = TILE * (corner(sides, vertical, horizontal) - variant)
            picture.paste(terrain.crop((left, row + top, left + half, row + top + half)), (left, top))
    return picture


def sheet():
    terrain = Image.open(GAME_IMAGES / "tiles/terrain.png").convert("RGB")
    tiles = [tile(terrain, sides, variant) for variant in VARIANTS for sides in ENDS]
    picture = Image.new("RGB", (TILE, TILE * len(tiles)))
    for row, image in enumerate(tiles):
        picture.paste(image, (0, row * TILE))
    return picture


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="report whether the committed picture differs, write nothing")
    arguments = parser.parse_args()
    picture = sheet()
    if TARGET.exists() and shows(TARGET, picture.convert("RGBA")):
        return 0
    if arguments.check:
        print("tiles/wood_ends.png differs from tools/draw_wood_ends.py")
        return 1
    picture.save(TARGET, "PNG", optimize=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())

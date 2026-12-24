#!/usr/bin/env python3
"""Draws the wide road of the modern mode.

It has eleven tiles, their cars and tool icons, 16 pixels per tile.

The shapes are those of the roads of the original, in the same order. The wide road
fills its tile up to a light curb where the normal road leaves a strip of earth, and has
a solid double center line instead of a dashed one, so that the two are told apart
without color and when the map is zoomed out.

The cars are layers over the road with the look of those of the original: gray with a
white front and a black shadow. They keep right and move a quarter of a tile per image.

Run these:

    # draw
    uv run python tools/draw_wide_roads.py
    # exit 1 if a picture differs
    uv run python tools/draw_wide_roads.py --check
"""

import argparse
import math
import sys

from PIL import Image

import pixel_art
from flatten_tool_icons import shows
from pixel_art import (
    BLACK,
    DARK,
    EARTH,
    GAME_IMAGES,
    GRAY,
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

# the ways of the cars, a row of the picture each; the last one is the crossing
CAR_ROWS = ("EW", "NS", "NE", "ES", "SW", "NW", "NESW")
# the images of a loop. The game shows their columns in the order 0, 3, 2, 1
IMAGES = 4
STEP = TILE // IMAGES
# the distance of the cars from the middle of the road
LANE = 3.5
CAR_LENGTH, CAR_WIDTH = 4, 2
# where the cars of the two lanes are in the first image, in light and heavy traffic
LIGHT_CARS, HEAVY_CARS = (0,), (0, TILE // 2)
FAR_LANE_START = 9
# the two curves whose lane near the corner starts at their north or south end
INNER_FROM_ABOVE = ("ES", "NW")
# the headings, as (x, y) of a step
EAST, WEST, SOUTH, NORTH = (1, 0), (-1, 0), (0, 1), (0, -1)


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


def draw_car(
    picture: Image.Image, middle: tuple[float, float], heading: tuple[int, int]
) -> None:
    """Draws a car with its shadow, without the pixels beyond the tile."""
    dx = heading[0]
    width, height = (CAR_LENGTH, CAR_WIDTH) if dx else (CAR_WIDTH, CAR_LENGTH)
    left = math.floor(middle[0] - width / 2 + 0.5)
    top = math.floor(middle[1] - height / 2 + 0.5)
    front = {EAST: width - 1, WEST: 0, SOUTH: height - 1, NORTH: 0}[heading]
    for x in range(width + 1):
        for y in range(height + 1):
            along = x if dx else y
            color = WHITE if along == front else GRAY
            if x == width or y == height:
                color = BLACK
            place = (left + x, top + y)
            if 0 <= place[0] < TILE and 0 <= place[1] < TILE:
                picture.putpixel(place, (*color, 255))


def drive_straight(picture: Image.Image, ways: str, places: list[int]) -> None:
    """Draws the cars of both lanes of a straight road, and those that leave the tile.

    places holds how far they have come.
    """
    ahead, back = (EAST, WEST) if ways == "EW" else (SOUTH, NORTH)
    half = TILE / 2
    # keeping right is below the middle to the east, but left of it to the south
    side = LANE if ways == "EW" else -LANE
    for start in places:
        for place in (start, start - TILE, start + TILE):
            far = TILE - (place + FAR_LANE_START)
            for along, across, heading in (
                (place, half + side, ahead),
                (far, half - side, back),
                (far + TILE, half - side, back),
            ):
                middle = (along, across) if ways == "EW" else (across, along)
                draw_car(picture, middle, heading)


def drive_curve(picture: Image.Image, ways: str, places: list[int]) -> None:
    """Draws the cars of both lanes of a curve."""
    corner_x, corner_y = CORNERS[ways]
    sign_x, sign_y = (-1 if corner_x else 1), (-1 if corner_y else 1)
    for distance, start, turns in (
        (TILE / 2 - LANE, 0, ways in INNER_FROM_ABOVE),
        (TILE / 2 + LANE, FAR_LANE_START, ways not in INNER_FROM_ABOVE),
    ):
        for place in places:
            share = ((place + start) % TILE) / TILE
            angle = (share if turns else 1 - share) * math.pi / 2
            middle = (
                corner_x + sign_x * math.cos(angle) * distance,
                corner_y + sign_y * math.sin(angle) * distance,
            )
            forward = 1 if turns else -1
            if math.sin(angle) > math.sqrt(0.5):
                heading = (-sign_x * forward, 0)
            else:
                heading = (0, sign_y * forward)
            draw_car(picture, middle, heading)


def cars(ways: str, step: int, *, heavy: bool) -> Image.Image:
    """The cars on one tile, a transparent layer."""
    picture = Image.new("RGBA", (TILE, TILE))
    if ways == "NESW":
        drive_straight(picture, "EW", [step * STEP])
        if heavy:
            drive_straight(picture, "NS", [(step * STEP + TILE // 2) % TILE])
        return picture
    starts = HEAVY_CARS if heavy else LIGHT_CARS
    places = [(start + step * STEP) % TILE for start in starts]
    (drive_curve if ways in CORNERS else drive_straight)(picture, ways, places)
    return picture


def traffic() -> Image.Image:
    """All cars: four images of light and four of heavy traffic beside each other."""
    picture = Image.new("RGBA", (TILE * IMAGES * 2, TILE * len(CAR_ROWS)))
    for row, ways in enumerate(CAR_ROWS):
        for column in range(IMAGES * 2):
            # the game goes back through the columns
            step = -column % IMAGES
            tile_cars = cars(ways, step, heavy=column >= IMAGES)
            picture.paste(tile_cars, (column * TILE, row * TILE))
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
    result = {"tiles/wide_roads.png": sheet(), "tiles/wide_traffic.png": traffic()}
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

#!/usr/bin/env python3
"""Draws the buildings of the modern mode in the style of the original.

It draws their tiles and their tool icons.

Every building is a function that puts one layer over the other: ground, paths, block
with its shadow, windows, roof, details. How to add one and the rules of the style:
docs/DRAWING.md.

Run these:

    # write these pictures into game-images/
    uv run python tools/draw_buildings.py museum stage
    # write again what is already there
    uv run python tools/draw_buildings.py
    # exit 1 if a picture that is there differs
    uv run python tools/draw_buildings.py --check
    # beside the originals, and layer by layer
    uv run python tools/draw_buildings.py --preview build/drawing museum
"""

import argparse
import math
import sys
from collections.abc import Mapping, Sequence
from pathlib import Path

from PIL import Image, ImageDraw

import pixel_art
from flatten_tool_icons import shows
from landmarks import LANDMARK_COLORS, LANDMARKS
from pixel_art import (
    BLACK,
    BLUE,
    DARK,
    EARTH,
    FOREST,
    GAME_IMAGES,
    GRASS,
    GRAY,
    LIGHT,
    NOTHING,
    ORANGE,
    RED,
    SKY,
    TAN,
    TILE,
    WHITE,
    YELLOW,
    Block,
    Canvas,
    Color,
    Paint,
    Patch,
    Windows,
)

# the path in front of the stage stays free of its seats, which end before the front
STAGE_AISLE = range(20, 27)
STAGE_FRONT = 43
JET_TIP = 9  # the step of a jet of the fountain that is drawn although it lies in a gap
DOOR_TOP, DOOR_WIDTH = 4, 5  # of the doors of the station, from the roof down


def solar(ground: Color = EARTH, specks: Sequence[tuple[Color, int]] = ()) -> Canvas:
    """Panels on both sides of a path to the inverter house.

    Mast and batteries hang on its cable.
    """
    c = Canvas(ground, TAN, YELLOW, 3, specks)
    c.rect(3, 23, 43, 2, LIGHT)
    c.step()
    for y, columns in ((2, 3), (12, 3), (26, 2), (36, 2)):
        for column in range(columns):
            solar_panel(c, 5 + column * 10, y)
    c.step()
    # the cable from the mast over the house to the batteries
    c.rect(42, 2, 1, 11, DARK)
    c.rect(45, 20, 1, 18, DARK)
    c.box(Block(39, 13, 7, 7, 4), Paint(GRAY, LIGHT, DARK, LIGHT))
    c.bolt(39, 14)
    # no blue here: the game lets the sun glint on everything blue of this picture
    c.on_front((39, 19), Patch(2, 1, 3, 4), WHITE)
    c.step()
    for y in (27, 37):
        c.box(Block(32, y, 13, 5, 3), Paint(LIGHT, WHITE, GRAY, WHITE), reach=2)
        for x in (35, 38, 41):
            c.rect(x, y + 2, 2, 1, GRAY)
        c.on_front((32, y + 4), Patch(2, 2, 1, 1), GRASS)
        c.on_front((32, y + 4), Patch(5, 2, 1, 1), GRASS)
    c.rect(40, 3, 5, 1, DARK)
    c.rect(40, 6, 5, 1, DARK)
    c.dots(((40, 2), (44, 2), (40, 5), (44, 5)), ORANGE)
    return c


def solar_panel(c: Canvas, x: int, y: int) -> None:
    """A panel that leans to the front, so it is a parallelogram at 45 degrees."""
    for down in range(6):
        c.rect(x - down + 6, y + down + 3, 8, 1, TAN)
    for down in range(7):
        for along in range(8):
            c.dot(x + 4 - down + along, y + down, BLUE)
        c.dots(((x + 4 - down, y + down), (x + 8 - down, y + down)), SKY)
    for along in range(8):
        c.dot(x + 4 + along, y, WHITE)
        c.dot(x + 1 + along, y + 3, SKY)
        c.dot(x - 2 + along, y + 7, DARK)
    c.dots(((x + 7, y + 1), (x + 6, y + 2)), WHITE)


def museum(
    ground: Color = GRASS, specks: Sequence[tuple[Color, int]] = ((FOREST, 26),)
) -> Canvas:
    """A hall with white columns, skylights and a golden ring."""
    c = Canvas(ground, FOREST, FOREST, 5, specks)
    # the path to the entrance and to the benches under the trees
    c.rect(11, 38, 5, 8, EARTH)
    c.rect(16, 43, 29, 2, EARTH)
    c.step()
    x, y, width, depth, height = 15, 3, 28, 20, 11
    c.box(Block(x, y, width, depth, height), Paint(LIGHT, WHITE, GRAY))
    for along in range(2, depth - 2, 5):
        c.on_left((x, y), Patch(along, 3, 2, 6), SKY)
    c.step()
    # a dark hall behind four white columns, a banner on each side
    front = (x, y + depth - 1)
    c.on_front(front, Patch(7, 2, 14, 10), DARK)
    for along in (7, 11, 15, 19):
        c.on_front(front, Patch(along, 2, 2, 10), WHITE)
    c.on_front(front, Patch(6, 1, 16, 1), WHITE)
    for along in (2, 23):
        c.on_front(front, Patch(along, 2, 3, 7), RED)
        c.on_front(front, Patch(along + 1, 4, 1, 2), YELLOW)
    # a pitched roof: its lit and its dark side, the ridge between them, then the
    # skylights
    c.rect(x + width // 2, y, width - width // 2, depth, GRAY)
    c.rect(x + width // 2 - 1, y, 2, depth, WHITE)
    c.rim(x, y, width, depth, WHITE)
    for down in (3, 9, 15):
        c.rect(x + 4, y + down, 7, 3, SKY)
        c.rect(x + 4, y + down, 7, 1, WHITE)
        c.rect(x + 17, y + down, 7, 3, BLUE)
        c.rect(x + 17, y + down, 7, 1, SKY)
    c.step()
    for step in range(4):
        c.rect(9 - step, 34 + step, 17, 1, (WHITE, LIGHT)[step % 2])
    # a golden ring on its plinth
    c.box(Block(39, 35, 6, 2, 2), Paint(WHITE, LIGHT, GRAY), reach=2)
    c.draw.ellipse((39, 28, 45, 35), outline=ORANGE, width=2)
    c.draw.arc((39, 28, 45, 35), 150, 300, fill=YELLOW)
    c.tree(2, 3)
    c.tree(29, 35)
    for along in (24, 37):
        c.bench(along, 40)
    c.flowers(((3, 40), (6, 43), (18, 39)))
    return c


def stage(
    ground: Color = GRASS, specks: Sequence[tuple[Color, int]] = ((FOREST, 24),)
) -> Canvas:
    """A shell that opens to its musicians, the rows of the audience in front."""
    c = Canvas(ground, FOREST, FOREST, 6, specks)
    c.rect(21, 24, 5, 17, GRAY)
    c.step()
    for radius, color in ((13, RED), (16, LIGHT), (19, RED), (22, LIGHT)):
        for degrees in range(20, 161):
            x = round(23.5 + radius * 1.05 * math.cos(math.radians(degrees)))
            y = round(17 + radius * math.sin(math.radians(degrees)))
            if x not in STAGE_AISLE and y < STAGE_FRONT:
                c.dot(x, y, color)
                c.dot(x, y + 1, DARK)
    c.step()
    c.box(Block(14, 16, 22, 6, 3), Paint(TAN, ORANGE, DARK), reach=2)
    for x in range(14, 36, 3):
        c.rect(x, 16, 1, 6, EARTH)
    # the shell: half a dome that opens to the front, with ribs towards its edge
    c.draw.pieslice((9, 2, 42, 31), 180, 360, fill=FOREST)
    c.draw.pieslice((8, 1, 39, 30), 180, 360, fill=WHITE)
    c.draw.pieslice((10, 3, 39, 30), 180, 360, fill=LIGHT)
    c.draw.pieslice((14, 6, 39, 30), 200, 360, fill=GRAY)
    for degrees in (205, 225, 245, 265, 285, 305, 325):
        across, up = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
        c.draw.line(
            (23 + 15 * across, 15 + 14 * up, 23 + 7 * across, 15 + 6 * up), fill=DARK
        )
    c.draw.pieslice((14, 8, 33, 24), 180, 360, fill=BLACK)
    c.draw.pieslice((15, 10, 32, 23), 180, 360, fill=BLUE)
    c.rect(14, 16, 20, 1, DARK)
    c.step()
    for x, y, color in (
        (17, 14, RED),
        (22, 12, YELLOW),
        (27, 12, GRASS),
        (31, 14, ORANGE),
    ):
        c.dot(x, y, color)
        c.dot(x, y + 1, WHITE)
    # the musicians
    c.rect(20, 18, 2, 2, RED)
    c.dot(20, 17, EARTH)
    c.rect(24, 18, 3, 2, BLACK)
    c.rect(29, 18, 2, 2, BLUE)
    c.dot(29, 17, EARTH)
    for x in (8, 38):
        c.box(Block(x, 17, 3, 5, 3), Paint(DARK, GRAY, BLACK), reach=1)
    for x, y in ((1, 2), (40, 2), (1, 35), (40, 36)):
        c.tree(x, y)
    c.flowers(((11, 43), (16, 44), (21, 43), (26, 43), (31, 44), (35, 43)))
    return c


def large_park(
    ground: Color = GRASS, specks: Sequence[tuple[Color, int]] = ((FOREST, 40),)
) -> Canvas:
    """A fountain with paths, trees, flower beds and benches."""
    c = Canvas(ground, FOREST, FOREST, 9, specks)
    for path in (
        [(0, 34), (9, 33), (16, 36), (24, 40), (34, 38), (47, 33)],
        [(24, 40), (23, 47)],
        [(34, 38), (40, 28), (38, 15), (33, 7), (34, 0)],
    ):
        c.draw.line(path, fill=EARTH, width=3)
    c.step()
    # the fountain as in the classic park: a low basin, lit on the left and dark in
    # front. The water has one tone with a few short waves, because a light side and a
    # dark side make a ball of it
    c.draw.ellipse((7, 13, 28, 31), fill=DARK)
    c.draw.ellipse((6, 12, 27, 30), fill=GRAY)
    c.draw.ellipse((7, 11, 29, 29), fill=LIGHT)
    c.draw.ellipse((9, 13, 27, 27), fill=SKY)
    for x, y, width in (
        (11, 17, 3),
        (13, 18, 2),
        (20, 25, 4),
        (18, 26, 2),
        (12, 23, 2),
        (24, 21, 2),
    ):
        c.rect(x, y, width, 1, BLUE)
    c.step()
    # six jets that rise from the middle, spread and fall back into the basin; height
    # goes to the upper right
    for degrees in range(15, 375, 60):
        for part in range(1, 11):
            height = 12 * 4 * part / 10 * (1 - part / 10)
            jet_x = 17 + 7 * part / 10 * math.cos(math.radians(degrees)) + height
            jet_y = 20 + 5 * part / 10 * math.sin(math.radians(degrees)) - height
            if part % 3 or part == JET_TIP:
                c.dot(round(jet_x), round(jet_y), WHITE)
    c.rect(16, 20, 3, 2, WHITE)
    c.rect(16, 22, 3, 1, DARK)
    for x, y in (
        (2, 2),
        (10, 1),
        (19, 1),
        (26, 2),
        (1, 12),
        (1, 22),
        (39, 3),
        (41, 12),
        (40, 22),
        (41, 40),
        (3, 39),
        (11, 40),
        (30, 41),
    ):
        c.tree(x, y)
        c.rect(x + 3, y + 6, 4, 1, FOREST)
    c.step()
    for x, y, color in (
        (8, 31, RED),
        (11, 32, YELLOW),
        (24, 32, WHITE),
        (27, 30, ORANGE),
        (33, 33, RED),
        (30, 34, YELLOW),
        (28, 32, WHITE),
        (36, 42, RED),
        (38, 44, YELLOW),
    ):
        c.rect(x, y, 2, 1, color)
    # benches
    c.rect(35, 25, 3, 1, ORANGE)
    c.rect(35, 26, 3, 1, DARK)
    c.rect(27, 34, 3, 1, ORANGE)
    return c


def cityhall(
    ground: Color = GRASS, specks: Sequence[tuple[Color, int]] = ((FOREST, 26),)
) -> Canvas:
    """A wide hall with a copper dome, a flag and a paved square."""
    c = Canvas(ground, FOREST, SKY, 8, specks)
    c.square(3, 40, 36, 6)
    c.step()
    c.box(Block(12, 11, 33, 15, 9), Paint(LIGHT, LIGHT, GRAY, WHITE))
    for along in (22, 26, 30):
        c.on_front((12, 25), Patch(along, 3, 2, 4), BLUE)
    c.step()
    # the higher middle with its columns and the coat of arms above them
    c.box(Block(20, 6, 17, 17, 13), Paint(GRAY, WHITE, DARK, WHITE), shadow=False)
    c.dots(((12, 11), (13, 11), (13, 12)), WHITE)
    for along in (3, 8, 13):
        c.on_left((20, 6), Patch(along, 4, 2, 6), BLUE)
    c.on_front((20, 22), Patch(0, 1, 17, 3), LIGHT)
    for along in (0, 5, 10, 15):
        c.on_front((20, 22), Patch(along, 4, 2, 10), WHITE)
    c.on_front((20, 22), Patch(7, 1, 3, 3), RED)
    c.on_front((20, 22), Patch(8, 1, 1, 2), YELLOW)
    c.step()
    # the copper dome: a dark ring, the shaded ball and its lit side
    c.draw.ellipse((21, 8, 34, 21), fill=DARK)
    c.draw.ellipse((21, 7, 33, 19), fill=FOREST)
    c.draw.ellipse((22, 8, 30, 16), fill=GRASS)
    c.draw.ellipse((24, 10, 32, 18), fill=FOREST)
    c.dots(((24, 10), (25, 9), (24, 11), (26, 9)), WHITE)
    # its top lies to the upper right of its middle; there the flag stands on a base of
    # stone
    c.rect(28, 9, 4, 4, LIGHT)
    c.rect(28, 9, 4, 1, WHITE)
    c.rect(28, 12, 4, 1, DARK)
    c.dots([(31 + up, 9 - up) for up in range(8)], WHITE)
    c.dots([(32 + up, 9 - up) for up in range(8)], DARK)
    for down in range(3):
        c.rect(39 - down, 2 + down, 6, 1, RED)
    # wide stairs, benches between the trees and bollards at the front of the square
    for step in range(4):
        c.rect(6 - step, 36 + step, 21, 1, (WHITE, LIGHT)[step % 2])
    for x in (12, 20, 28):
        c.bench(x, 42)
    c.dots([(x, 45) for x in range(5, 38, 4)], DARK)
    c.tree(2, 2)
    c.tree(39, 33)
    c.tree(39, 40)
    return c


def station(ground: Color = EARTH, specks: Sequence[tuple[Color, int]] = ()) -> Canvas:
    """The hall behind a small garden.

    No rails and no train, because the player lays real ones beside it; only the icon
    shows some.
    """
    c = Canvas(ground, TAN, TAN, 4, specks)
    # two lawns leave the ground free as a path to the doors
    c.rect(2, 33, 17, 13, GRASS)
    c.rect(26, 33, 20, 13, GRASS)
    c.step()
    station_hall(c, top=4, depth=16, doors=(11, 18, 25))
    for x, y in ((3, 35), (28, 34), (38, 34)):
        c.tree(x, y)
    for x, y in ((13, 38), (27, 43), (34, 43)):
        c.bench(x, y)
    c.flowers(((13, 34), (4, 44), (10, 44), (41, 43)))
    return c


def station_hall(c: Canvas, top: int, depth: int, doors: Sequence[int] = ()) -> None:
    """The hall with its glass roof and the tower with clock and gate.

    Its roof begins at top and is depth deep.

    Each of the doors begins that many pixels right of the left corner of the front.
    """
    c.box(
        Block(9, top, 36, depth, 8),
        Paint(DARK, RED, RED, RED, left_windows=Windows(TAN, 2, 2)),
    )
    wall = top + depth
    # windows over the whole wall, or one row of them above the doors
    for down in range(2, 4 if doors else 8, 2):
        for along in range(1, 35, 3):
            c.dot(9 - down + along, wall - 1 + down, YELLOW)
            c.dot(10 - down + along, wall - 1 + down, BLACK)
    for door in doors:
        for down in range(DOOR_TOP, DOOR_TOP + DOOR_WIDTH):
            for along in range(DOOR_WIDTH):
                frame = BLACK if along in (0, DOOR_WIDTH - 1) else DARK
                color = WHITE if down == DOOR_TOP else frame
                c.dot(9 - down + door + along, wall - 1 + down, color)
    for along in range(18 if doors else 12, 34, 3):
        c.rect(9 + along, top + 3, 2, depth - 6, SKY)
        c.rect(9 + along, top + 3, 2, 1, WHITE)
        c.rect(9 + along, wall - 4, 2, 1, BLUE)
    c.step()
    tower = wall - 15
    if doors:
        # a cornice around the clock makes it a part of the tower
        c.box(
            Block(13, tower - 1, 13, 12, 12),
            Paint(DARK, ORANGE, RED, LIGHT),
            shadow=False,
        )
    else:
        c.box(
            Block(14, tower, 11, 10, 12), Paint(LIGHT, ORANGE, RED, WHITE), shadow=False
        )
    c.draw.ellipse((15, tower + 1, 23, tower + 8), fill=WHITE, outline=BLACK)
    c.rect(19, tower + 2, 1, 3, BLACK)
    c.rect(19, tower + 4, 3, 1, BLACK)
    for down in range(5, 13):
        for along in range(3, 8):
            c.dot(
                14 - down + along, tower + 9 + down, BLACK if along in (3, 7) else DARK
            )
    c.step()


def station_symbol() -> Image.Image:
    """The station of the icon, at rails with a train.

    So it is told apart from other halls.
    """
    c = Canvas(NOTHING, TAN, TAN, 4)
    for y in (33, 41):
        c.rect(0, y, 48, 5, TAN)
        for x in range(1, 48, 3):
            c.rect(x, y, 1, 5, DARK)
        c.rect(0, y + 1, 48, 1, LIGHT)
        c.rect(0, y + 3, 48, 1, LIGHT)
    c.rect(1, 38, 46, 3, GRAY)
    c.rect(1, 38, 46, 1, YELLOW)
    station_hall(c, top=4, depth=13)
    # the roof of the platform and a train seen from above
    c.rect(1, 26, 46, 1, TAN)
    c.rect(1, 27, 46, 5, LIGHT)
    c.rect(1, 27, 46, 1, WHITE)
    c.rect(1, 31, 46, 1, DARK)
    for x in range(4, 46, 7):
        c.rect(x, 28, 1, 3, GRAY)
    for x in (3, 17):
        c.rect(x, 33, 13, 5, BLUE)
        c.rect(x, 33, 13, 1, SKY)
        c.rect(x + 1, 34, 11, 2, LIGHT)
        c.rect(x, 37, 13, 1, BLACK)
        c.dots(((x + 4, 34), (x + 8, 34)), DARK)
    c.rect(2, 34, 1, 3, YELLOW)
    return pixel_art.half(c.image)


WIND_TOWER = (
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    ".......kk.......",
    ".......kk.......",
    ".......Tt.......",
    ".......Tt.......",
    ".......Tt.......",
    "..g....Tt.......",
    ".......Tt....g..",
    "......TTtt......",
    "......DDDDsss...",
    ".g......sssss...",
)
WIND_BLADES = (
    ".......TL.......",
    ".......TL.......",
    ".......TL.......",
    ".......TL.......",
    ".......TL.......",
    ".......TL.......",
    ".......kk.......",
    ".......kk.......",
    ".....TT..TT.....",
    "...TTLL..LLTT...",
    ".TTLL......LLTT.",
    ".LL..........LL.",
    "................",
    "................",
    "................",
    "................",
)
WIND_COLORS = {
    "T": WHITE,
    "L": LIGHT,
    "t": GRAY,
    "D": DARK,
    "k": BLACK,
    "s": TAN,
    "g": FOREST,
}


def pixels(
    rows: Sequence[str],
    background: Color | tuple[int, int, int, int],
    mode: str = "RGB",
    colors: Mapping[str, Color] = WIND_COLORS,
) -> Image.Image:
    """A picture of one tile, written as text, because every pixel counts."""
    image = Image.new(mode, (TILE, TILE), background)
    for y, row in enumerate(rows):
        for x, sign in enumerate(row):
            if sign in colors:
                image.putpixel((x, y), colors[sign] + (0xFF,) * (len(mode) - 3))
    return image


def wind_tiles() -> dict[str, Image.Image]:
    """The wind plant as one picture, and its tower and blades apart.

    The blades turn.
    """
    tower = pixels(WIND_TOWER, EARTH)
    blades = pixels(WIND_BLADES, (0, 0, 0, 0), "RGBA")
    whole = tower.copy()
    whole.paste(blades, (0, 0), blades)
    return {"wind": whole, "wind_tower": tower, "wind_blades": blades}


def wind_symbol() -> Image.Image:
    """The icon is drawn anew, because a tile of 16 pixels has no details to enlarge."""
    image = Image.new("RGB", (pixel_art.ICON_PICTURE, pixel_art.ICON_PICTURE), NOTHING)
    draw = ImageDraw.Draw(image)
    blades = [((12, 9), (12, 1)), ((12, 9), (3, 14)), ((12, 9), (21, 14))]
    draw.rectangle((14, 22, 20, 23), fill=TAN)
    for blade in blades:
        draw.line(blade, fill=BLACK, width=4)
    draw.rectangle((10, 9, 14, 23), fill=BLACK)
    draw.rectangle((11, 10, 12, 22), fill=WHITE)
    draw.rectangle((13, 10, 13, 22), fill=GRAY)
    for blade in blades:
        draw.line(blade, fill=WHITE, width=2)
    draw.rectangle((11, 8, 13, 10), fill=BLACK)
    draw.point((12, 9), fill=RED)
    draw.rectangle((10, 9, 10, 10), fill=BLACK)
    return image


def landmark_tiles() -> dict[str, Image.Image]:
    """The five landmarks, one below the other."""
    sheet = Image.new("RGB", (TILE, TILE * len(LANDMARKS)))
    for row, landmark in enumerate(LANDMARKS):
        sheet.paste(pixels(landmark, GRASS, colors=LANDMARK_COLORS), (0, row * TILE))
    return {LANDMARK_SHEET: sheet}


def landmark_symbol() -> Image.Image:
    """The arch with a golden star over it, which stands for all five."""
    image = Image.new("RGB", (pixel_art.ICON_PICTURE, pixel_art.ICON_PICTURE), NOTHING)
    draw = ImageDraw.Draw(image)
    draw.rectangle((2, 10, 21, 22), fill=BLACK)
    draw.rectangle((1, 9, 20, 21), fill=WHITE)
    draw.rectangle((18, 13, 20, 21), fill=LIGHT)
    draw.rectangle((1, 12, 20, 12), fill=GRAY)
    draw.rectangle((8, 16, 13, 21), fill=BLACK)
    draw.rectangle((9, 15, 12, 15), fill=BLACK)
    draw.rectangle((0, 21, 7, 22), fill=GRAY)
    draw.rectangle((14, 21, 21, 22), fill=GRAY)
    tips = [
        (
            10.5 + math.cos(angle) * reach,
            5 + math.sin(angle) * reach,
        )
        for angle, reach in (
            (math.pi * (tip / 5 - 0.5), 2 if tip % 2 else 5.5) for tip in range(10)
        )
    ]
    draw.polygon(tips, fill=YELLOW, outline=ORANGE)
    return image


# name: (function, the two colors of the dashed border of the icon, the ground of the
# selected icon)
BUILDINGS = {
    "solar": (solar, (YELLOW, GRAY), EARTH),
    "museum": (museum, (FOREST, WHITE), GRASS),
    "stage": (stage, (FOREST, ORANGE), GRASS),
    "large_park": (large_park, (FOREST, TAN), GRASS),
    "cityhall": (cityhall, (SKY, WHITE), GRASS),
    "station": (station, (TAN, WHITE), EARTH),
}
# icons that show something else than their building
SYMBOLS = {"station": station_symbol}
WIND = "wind"
LANDMARK_SHEET = "landmarks"
# a layer that the map draws by itself lies beside the sprites, not in a sheet of tiles
PLACES = {"wind_blades": "sprites/rotor.png"}
NAMES = (WIND, LANDMARK_SHEET, *BUILDINGS)
# an icon that is not named like its tiles: the tool places one landmark
ICONS = {LANDMARK_SHEET: "iclandmark"}
# drawn pixel by pixel, so there are no layers to show
TEXT_TILES = (WIND, LANDMARK_SHEET)


def pictures(name: str) -> dict[str, Image.Image]:
    """All pictures of a building as {path below game-images: image}."""
    if name == WIND:
        tiles, symbol, border, ground = (
            wind_tiles(),
            wind_symbol(),
            (YELLOW, GRAY),
            EARTH,
        )
    elif name == LANDMARK_SHEET:
        tiles, symbol, border, ground = (
            landmark_tiles(),
            landmark_symbol(),
            (FOREST, YELLOW),
            GRASS,
        )
    else:
        building, border, ground = BUILDINGS[name]
        tiles = {name: building().framed()}
        symbol = (
            SYMBOLS[name]()
            if name in SYMBOLS
            else pixel_art.half(building(ground=NOTHING, specks=()).image)
        )
    icons = pixel_art.tool_icons(symbol, border, ground)
    result = {
        PLACES.get(tile, f"tiles/{tile}.png"): image for tile, image in tiles.items()
    }
    result |= {
        f"icons/{ICONS.get(name, 'ic' + name.replace('_', ''))}{suffix}.png": image
        for suffix, image in icons.items()
    }
    return result


def originals() -> list[Image.Image]:
    """Buildings of the original to compare with.

    Police, fire station, church, houses, offices and a tower.
    """
    sheets = {
        name: Image.open(GAME_IMAGES / f"tiles/{name}.png").convert("RGB")
        for name in ("police", "firestation", "res_zones", "com_zones")
    }
    places = (
        ("police", 0),
        ("firestation", 0),
        ("res_zones", 17),
        ("res_zones", 13),
        ("com_zones", 9),
        ("com_zones", 3),
    )
    return [sheets[name].crop((0, 48 * row, 48, 48 * row + 48)) for name, row in places]


def preview(directory: Path, names: Sequence[str]) -> None:
    """Writes comparison pictures of the buildings.

    compare.png shows the originals, the new pictures, in gray, and at half size as when
    the map is zoomed out.

    <name>-layers.png: how the building is made.
    """
    directory.mkdir(parents=True, exist_ok=True)
    drawn = {name: BUILDINGS[name][0]() for name in names if name not in TEXT_TILES}
    for canvas in drawn.values():
        canvas.steps.append(canvas.framed())
    images = [canvas.image for canvas in drawn.values()]
    if WIND in names:
        images.append(wind_tiles()[WIND])
    if LANDMARK_SHEET in names:
        images.append(landmark_tiles()[LANDMARK_SHEET])
    rows = [
        originals(),
        images,
        [image.convert("L").convert("RGB") for image in images],
        [
            image.resize((image.width // 2, image.height // 2), Image.Resampling.BOX)
            for image in images
        ],
    ]
    contact_sheet(rows).save(directory / "compare.png")
    for name, canvas in drawn.items():
        contact_sheet([canvas.steps]).save(directory / f"{name}-layers.png")


def contact_sheet(
    rows: Sequence[Sequence[Image.Image]], scale: int = 5, gap: int = 6
) -> Image.Image:
    """Rows of pictures, enlarged; a column is as wide as a building."""
    pitch = 3 * TILE * scale + gap
    heights = [max(image.height for image in row) * scale + gap for row in rows]
    width = max((len(row) - 1) * pitch + row[-1].width * scale for row in rows)
    sheet = Image.new("RGB", (width, sum(heights) - gap), DARK)
    for y, row in enumerate(rows):
        for x, image in enumerate(row):
            large = image.resize(
                (image.width * scale, image.height * scale), Image.Resampling.NEAREST
            )
            sheet.paste(large, (x * pitch, sum(heights[:y])))
    return sheet


def main() -> int:
    """Writes, checks or previews the pictures of the buildings."""
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument(
        "names", nargs="*", metavar="building", help="one of " + ", ".join(NAMES)
    )
    parser.add_argument(
        "--check",
        action="store_true",
        help="report committed pictures that differ, write nothing",
    )
    parser.add_argument(
        "--preview",
        type=Path,
        metavar="DIR",
        help="write only comparison pictures into this directory",
    )
    arguments = parser.parse_args()
    unknown = [name for name in arguments.names if name not in NAMES]
    if unknown:
        parser.error("unknown building: " + ", ".join(unknown))
    names = arguments.names or NAMES
    if arguments.preview:
        preview(arguments.preview, names)
        return 0
    differing = []
    for name in names:
        for path, image in pictures(name).items():
            target = GAME_IMAGES / path
            wanted = target.exists() or arguments.names
            if not wanted or shows(target, image.convert("RGBA")):
                continue
            differing.append(path)
            if not arguments.check:
                image.save(target, "PNG", optimize=True)
    if arguments.check and differing:
        print(
            "Pictures that differ from tools/draw_buildings.py: " + ", ".join(differing)
        )
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())

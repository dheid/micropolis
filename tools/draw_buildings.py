#!/usr/bin/env python3
"""Draws the buildings of the modern mode in the style of the original: their tiles and their tool icons.

Every building is a function that puts one layer over the other: ground, paths, block with its shadow, windows, roof,
details. How to add one and the rules of the style: docs/DRAWING.md.

Setup:    python3 -m pip install -r tools/requirements.txt
Draw:     python3 tools/draw_buildings.py museum stage       (writes these pictures into game-images/)
Update:   python3 tools/draw_buildings.py                    (writes again what is already there)
Check:    python3 tools/draw_buildings.py --check            (exit 1 if a picture that is there differs)
Preview:  python3 tools/draw_buildings.py --preview build/drawing museum   (beside the originals, and layer by layer)
"""

import argparse
import math
import sys
from pathlib import Path

from PIL import Image, ImageDraw

import pixel_art
from flatten_tool_icons import shows
from pixel_art import (BLACK, BLUE, DARK, EARTH, FOREST, GAME_IMAGES, GRASS, GRAY, LIGHT, NOTHING, ORANGE, RED, SKY,
                       TAN, TILE, WHITE, YELLOW, Canvas)


def solar(ground=EARTH, specks=((TAN, 14), (FOREST, 8), (GRASS, 6)), drive=False):
    c = Canvas(ground, TAN, YELLOW, 3, specks)
    c.rect(35, 30, 12 if drive else 9, 4, GRAY)
    c.step()
    for row in range(4):
        for column in range(3):
            solar_panel(c, 5 + column * 10, 3 + row * 11)
    c.step()
    # narrow enough to stand beside the panels instead of on them
    c.box(41, 14, 6, 13, 3, GRAY, LIGHT, DARK, LIGHT, left_windows=(DARK, 2, 3), front_windows=(BLACK, 2, 2))
    c.bolt(41, 17)
    c.step()
    c.box(40, 37, 5, 5, 3, DARK, LIGHT, BLACK, LIGHT)
    c.dot(42, 39, RED)
    # the mast of the power line
    c.rect(41, 4, 1, 8, DARK)
    c.rect(39, 5, 5, 1, DARK)
    c.rect(39, 8, 5, 1, DARK)
    c.dots(((39, 4), (43, 4), (39, 7), (43, 7)), ORANGE)
    return c


def solar_panel(c, x, y):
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


def museum(ground=GRASS, specks=((FOREST, 26),), drive=False):
    c = Canvas(ground, FOREST, FOREST, 5, specks)
    if drive:
        c.rect(14, 40, 18, 8, GRAY)
        c.rect(1, 41, 46, 4, GRAY)
        c.dots([(x, 43) for x in range(3, 46, 4)], WHITE)
    else:
        c.square(5, 38, 19, 7)
    c.step()
    x, y, width, depth, height = 15, 4, 28, 20, 11
    c.box(x, y, width, depth, height, LIGHT, WHITE, LIGHT)
    c.step()
    # white columns before a dark hall, slanted like every wall
    for down in range(2, height - 1):
        for along in range(width):
            c.dot(x - down + along, y + depth - 1 + down, WHITE if along % 4 in (0, 1) else DARK)
        for along in range(depth):
            c.dot(x - down, y + down + along, LIGHT if along % 4 in (0, 1) else GRAY)
    # a pitched roof: its lit and its dark side, the ridge between them, then the skylights
    c.rect(x, y, width // 2, depth, LIGHT)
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
        c.rect(x - height + 8 - step, y + depth - 1 + height + step, 12, 1, (WHITE, LIGHT)[step % 2])
    for down in range(2, 8):
        c.dots(((x - down + 6, y + depth - 1 + down), (x - down + 22, y + depth - 1 + down)), RED)
    # a sculpture on the lawn
    c.rect(38, 33, 3, 3, ORANGE)
    c.dot(39, 32, YELLOW)
    c.rect(38, 36, 3, 1, DARK)
    c.tree(2, 3)
    if drive:
        c.dot(3, 45, FOREST)
    else:
        c.tree(29, 40)
        c.tree(39, 40)
        c.flowers(((8, 40), (13, 40), (18, 40)))
    return c


def stage(ground=GRASS, specks=((FOREST, 24),), drive=False):
    c = Canvas(ground, FOREST, FOREST, 6, specks)
    c.rect(21, 24, 5, 24 if drive else 17, GRAY)
    if drive:
        c.rect(1, 43, 46, 3, GRAY)
    c.step()
    for radius, color in ((13, RED), (16, LIGHT), (19, RED), (22, LIGHT)):
        for degrees in range(20, 161):
            x = round(23.5 + radius * 1.05 * math.cos(math.radians(degrees)))
            y = round(17 + radius * math.sin(math.radians(degrees)))
            if not 20 <= x <= 26 and y < 43:
                c.dot(x, y, color)
                c.dot(x, y + 1, DARK)
    c.step()
    c.box(14, 16, 22, 6, 3, TAN, ORANGE, DARK, reach=2)
    for x in range(14, 36, 3):
        c.rect(x, 16, 1, 6, EARTH)
    # the shell: half a dome that opens to the front, with ribs towards its edge
    c.draw.pieslice((9, 2, 42, 31), 180, 360, fill=FOREST)
    c.draw.pieslice((8, 1, 39, 30), 180, 360, fill=WHITE)
    c.draw.pieslice((10, 3, 39, 30), 180, 360, fill=LIGHT)
    c.draw.pieslice((14, 6, 39, 30), 200, 360, fill=GRAY)
    for degrees in (205, 225, 245, 265, 285, 305, 325):
        across, up = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
        c.draw.line((23 + 15 * across, 15 + 14 * up, 23 + 7 * across, 15 + 6 * up), fill=DARK)
    c.draw.pieslice((14, 8, 33, 24), 180, 360, fill=BLACK)
    c.draw.pieslice((15, 10, 32, 23), 180, 360, fill=BLUE)
    c.rect(14, 16, 20, 1, DARK)
    c.step()
    for x, y, color in ((17, 14, RED), (22, 12, YELLOW), (27, 12, GRASS), (31, 14, ORANGE)):
        c.dot(x, y, color)
        c.dot(x, y + 1, WHITE)
    # the musicians
    c.rect(20, 18, 2, 2, RED)
    c.dot(20, 17, EARTH)
    c.rect(24, 18, 3, 2, BLACK)
    c.rect(29, 18, 2, 2, BLUE)
    c.dot(29, 17, EARTH)
    for x in (8, 38):
        c.box(x, 17, 3, 5, 3, DARK, GRAY, BLACK, reach=1)
    for x, y in ((1, 2), (40, 2), (1, 35), (40, 36)):
        c.tree(x, y)
    if drive:
        c.rect(4, 44, 2, 1, YELLOW)
        c.rect(40, 44, 2, 1, YELLOW)
    else:
        c.flowers(((11, 43), (16, 44), (21, 43), (26, 43), (31, 44), (35, 43)))
    return c


def large_park(ground=GRASS, specks=((FOREST, 40),)):
    c = Canvas(ground, FOREST, FOREST, 9, specks)
    for path in ([(0, 34), (9, 33), (16, 36), (24, 40), (34, 38), (47, 33)], [(24, 40), (23, 47)],
                 [(34, 38), (40, 28), (38, 15), (33, 7), (34, 0)]):
        c.draw.line(path, fill=EARTH, width=3)
    c.step()
    # the fountain as in the classic park: a low basin, lit on the left and dark in front. The water has one tone with a
    # few short waves, because a light side and a dark side make a ball of it
    c.draw.ellipse((7, 13, 28, 31), fill=DARK)
    c.draw.ellipse((6, 12, 27, 30), fill=GRAY)
    c.draw.ellipse((7, 11, 29, 29), fill=LIGHT)
    c.draw.ellipse((9, 13, 27, 27), fill=SKY)
    for x, y, width in ((11, 17, 3), (13, 18, 2), (20, 25, 4), (18, 26, 2), (12, 23, 2), (24, 21, 2)):
        c.rect(x, y, width, 1, BLUE)
    c.step()
    # six jets that rise from the middle, spread and fall back into the basin; height goes to the upper right
    for degrees in range(15, 375, 60):
        for part in range(1, 11):
            height = 12 * 4 * part / 10 * (1 - part / 10)
            x = 17 + 7 * part / 10 * math.cos(math.radians(degrees)) + height
            y = 20 + 5 * part / 10 * math.sin(math.radians(degrees)) - height
            if part % 3 or part == 9:
                c.dot(round(x), round(y), WHITE)
    c.rect(16, 20, 3, 2, WHITE)
    c.rect(16, 22, 3, 1, DARK)
    for x, y in ((2, 2), (10, 1), (19, 1), (26, 2), (1, 12), (1, 22), (39, 3), (41, 12), (40, 22), (41, 40), (3, 39),
                 (11, 40), (30, 41)):
        c.tree(x, y)
        c.rect(x + 3, y + 6, 4, 1, FOREST)
    c.step()
    for x, y, color in ((8, 31, RED), (11, 32, YELLOW), (24, 32, WHITE), (27, 30, ORANGE), (33, 33, RED),
                        (30, 34, YELLOW), (28, 32, WHITE), (36, 42, RED), (38, 44, YELLOW)):
        c.rect(x, y, 2, 1, color)
    # benches
    c.rect(35, 25, 3, 1, ORANGE)
    c.rect(35, 26, 3, 1, DARK)
    c.rect(27, 34, 3, 1, ORANGE)
    return c


def cityhall(ground=GRASS, specks=((FOREST, 26),), drive=False):
    c = Canvas(ground, FOREST, SKY, 8, specks)
    if drive:
        c.rect(16, 40, 13, 8, GRAY)
        c.rect(4, 42, 38, 3, GRAY)
        for x, color in ((7, RED), (12, BLUE), (34, YELLOW), (38, WHITE)):
            c.car(x, 42, color)
    else:
        c.square(9, 39, 25, 7)
        c.flowers(((12, 43), (17, 43), (23, 43), (28, 43)))
    c.step()
    c.box(12, 10, 33, 16, 9, GRAY, LIGHT, DARK, WHITE, left_windows=(BLUE, 2, 2), front_windows=(YELLOW, 2, 3))
    c.step()
    # the higher middle with its columns
    c.box(20, 4, 17, 18, 13, LIGHT, WHITE, GRAY, WHITE, left_windows=(BLUE, 3, 3), shadow=False)
    for down in range(3, 13):
        for along in range(17):
            c.dot(20 - down + along, 21 + down, WHITE if along % 3 == 0 else DARK)
    c.step()
    # the copper dome: a dark ring, the shaded ball, its lit side and the lantern
    c.draw.ellipse((21, 5, 35, 19), fill=DARK)
    c.draw.ellipse((21, 4, 34, 17), fill=FOREST)
    c.draw.ellipse((22, 5, 31, 14), fill=GRASS)
    c.draw.ellipse((24, 7, 33, 16), fill=FOREST)
    c.dots(((24, 7), (25, 6), (24, 8), (26, 6)), WHITE)
    c.rect(27, 9, 3, 3, LIGHT)
    c.dot(27, 9, WHITE)
    c.dot(29, 11, BLACK)
    # the flag: its pole rises to the upper right like every edge of a wall; then the steps
    c.dots([(28 + up, 9 - up) for up in range(8)], WHITE)
    c.dots([(29 + up, 9 - up) for up in range(5)], DARK)
    for down in range(3):
        c.rect(36 - down, 2 + down, 6, 1, RED)
    for step in range(3):
        c.rect(9 - step, 35 + step, 17, 1, (WHITE, LIGHT)[step % 2])
    c.rect(12, 38, 12, 2, LIGHT)
    for x, y in ((2, 3), (1, 39), (39, 35)):
        c.tree(x, y)
    return c


def station(ground=EARTH, specks=((TAN, 16), (FOREST, 10), (GRASS, 8))):
    """The hall without rails, because the player lays real ones beside it; only the icon shows some."""
    c = Canvas(ground, TAN, TAN, 4, specks)
    c.square(4, 34, 40, 11)
    c.step()
    station_hall(c, top=5, depth=16, doors=(11, 18, 25))
    # benches, travelers and trees on the square
    for x in (17, 24, 31):
        c.rect(x, 41, 3, 1, ORANGE)
        c.rect(x, 42, 3, 1, DARK)
    c.dots(((9, 37), (13, 39), (21, 37), (28, 38), (15, 42), (35, 36)), BLUE)
    c.dots(((10, 41), (18, 38), (25, 36), (32, 39)), RED)
    c.tree(1, 1)
    c.tree(5, 38)
    c.tree(37, 37)
    return c


def station_hall(c, top, depth, doors=()):
    """The hall with its glass roof and the tower with clock and gate; its roof begins at top and is depth deep. Each of
    the doors begins that many pixels right of the left corner of the front."""
    c.box(9, top, 36, depth, 8, DARK, RED, RED, RED, left_windows=(TAN, 2, 2))
    wall = top + depth
    # windows over the whole wall, or one row of them above the doors
    for down in range(2, 4 if doors else 8, 2):
        for along in range(1, 35, 3):
            c.dot(9 - down + along, wall - 1 + down, YELLOW)
            c.dot(10 - down + along, wall - 1 + down, BLACK)
    for door in doors:
        for down in range(4, 9):
            for along in range(5):
                color = WHITE if down == 4 else BLACK if along in (0, 4) else DARK
                c.dot(9 - down + door + along, wall - 1 + down, color)
    for along in range(12, 34, 3):
        c.rect(9 + along, top + 3, 2, depth - 6, SKY)
        c.rect(9 + along, top + 3, 2, 1, WHITE)
        c.rect(9 + along, wall - 4, 2, 1, BLUE)
    c.step()
    tower = wall - 15
    c.box(14, tower, 11, 10, 12, LIGHT, ORANGE, RED, WHITE, shadow=False)
    c.draw.ellipse((15, tower + 1, 23, tower + 8), fill=WHITE, outline=BLACK)
    c.rect(19, tower + 2, 1, 3, BLACK)
    c.rect(19, tower + 4, 3, 1, BLACK)
    for down in range(5, 13):
        for along in range(3, 8):
            c.dot(14 - down + along, tower + 9 + down, BLACK if along in (3, 7) else DARK)
    c.step()


def station_symbol():
    """The station of the icon stands at rails with a train, so that it is told apart from other halls."""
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
WIND_COLORS = {"T": WHITE, "L": LIGHT, "t": GRAY, "D": DARK, "k": BLACK, "s": TAN, "g": FOREST}


def pixels(rows, background, mode="RGB"):
    """A picture of one tile, written as text, because at this size every pixel counts."""
    image = Image.new(mode, (TILE, TILE), background)
    for y, row in enumerate(rows):
        for x, sign in enumerate(row):
            if sign in WIND_COLORS:
                image.putpixel((x, y), WIND_COLORS[sign] + (0xFF,) * (len(mode) - 3))
    return image


def wind_tiles():
    """The wind plant as one picture, and its tower and blades apart for the turning rotor."""
    tower = pixels(WIND_TOWER, EARTH)
    blades = pixels(WIND_BLADES, (0, 0, 0, 0), "RGBA")
    whole = tower.copy()
    whole.paste(blades, (0, 0), blades)
    return {"wind": whole, "wind_tower": tower, "wind_blades": blades}


def wind_symbol():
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


# name: (function, the two colors of the dashed border of the icon, the ground of the selected icon)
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
# buildings with a drive in their icon only; on the map it would look like a second road beside the real one
DRIVES = ("solar", "museum", "stage", "cityhall")
WIND = "wind"
# a layer that the map draws by itself lies beside the sprites, not in a sheet of tiles
PLACES = {"wind_blades": "sprites/rotor.png"}
NAMES = (WIND, *BUILDINGS)


def pictures(name):
    """All pictures of a building as {path below game-images: image}."""
    if name == WIND:
        tiles, symbol, border, ground = wind_tiles(), wind_symbol(), (YELLOW, GRAY), EARTH
    else:
        building, border, ground = BUILDINGS[name]
        tiles = {name: building().framed()}
        drive = {"drive": True} if name in DRIVES else {}
        symbol = SYMBOLS[name]() if name in SYMBOLS else \
            pixel_art.half(building(ground=NOTHING, specks=(), **drive).image)
    icons = pixel_art.tool_icons(symbol, border, ground)
    result = {PLACES.get(tile, f"tiles/{tile}.png"): image for tile, image in tiles.items()}
    result |= {f"icons/ic{name.replace('_', '')}{suffix}.png": image for suffix, image in icons.items()}
    return result


def originals():
    """Buildings of the original to compare with: police, fire station, church, houses, offices, a tower."""
    sheets = {name: Image.open(GAME_IMAGES / f"tiles/{name}.png").convert("RGB")
              for name in ("police", "firestation", "res_zones", "com_zones")}
    places = (("police", 0), ("firestation", 0), ("res_zones", 17), ("res_zones", 13), ("com_zones", 9),
              ("com_zones", 3))
    return [sheets[name].crop((0, 48 * row, 48, 48 * row + 48)) for name, row in places]


def preview(directory, names):
    """compare.png: the originals, the new pictures, in gray, and at half size as when the map is zoomed out.
    <name>-layers.png: how the building is made."""
    directory.mkdir(parents=True, exist_ok=True)
    drawn = {name: BUILDINGS[name][0]() for name in names if name != WIND}
    for canvas in drawn.values():
        canvas.steps.append(canvas.framed())
    images = [canvas.image for canvas in drawn.values()]
    if WIND in names:
        images.append(wind_tiles()[WIND])
    rows = [originals(), images, [image.convert("L").convert("RGB") for image in images],
            [image.resize((image.width // 2, image.height // 2), Image.Resampling.BOX) for image in images]]
    contact_sheet(rows).save(directory / "compare.png")
    for name, canvas in drawn.items():
        contact_sheet([canvas.steps]).save(directory / f"{name}-layers.png")


def contact_sheet(rows, scale=5, gap=6):
    """Rows of pictures, enlarged; the columns are as wide as a building of three tiles."""
    pitch = 3 * TILE * scale + gap
    heights = [max(image.height for image in row) * scale + gap for row in rows]
    width = max((len(row) - 1) * pitch + row[-1].width * scale for row in rows)
    sheet = Image.new("RGB", (width, sum(heights) - gap), DARK)
    for y, row in enumerate(rows):
        for x, image in enumerate(row):
            large = image.resize((image.width * scale, image.height * scale), Image.Resampling.NEAREST)
            sheet.paste(large, (x * pitch, sum(heights[:y])))
    return sheet


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("names", nargs="*", metavar="building", help="one of " + ", ".join(NAMES))
    parser.add_argument("--check", action="store_true", help="report committed pictures that differ, write nothing")
    parser.add_argument("--preview", type=Path, metavar="DIR", help="write only comparison pictures into this directory")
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
        print("Pictures that differ from tools/draw_buildings.py: " + ", ".join(differing))
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())

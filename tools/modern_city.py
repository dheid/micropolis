#!/usr/bin/env python3
"""Draws an example city with the pictures of the modern set, to judge them on a map (docs/ART_DIRECTION.md).

Usage:  python3 tools/draw_modern.py && python3 tools/modern_city.py    (writes build/art/city-*.png)

It puts tiles together as graphics/tiles.rc describes them and repeats the night tint (NightTint) and the averaging of the
small map (MiniMapTileImages) of the game. The other effects, such as shadows of buildings, smoke and light, are missing.
"""

import math
import re
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
WAITING = ROOT / "tools/art/pictures"
CLASSIC = ROOT / "micropolis-foundation/src/main/resources/game-images"
MODERN = CLASSIC / "modern"
TILES_RC = ROOT / "micropolis-foundation/src/main/resources/graphics/tiles.rc"
OUT = ROOT / "build/art"
TILE = 32
# numbers of TileConstants and NightTint
FIRST_LIT, LAST_LIT = 249, 826
FLAMES = {*range(56, 64), *range(860, 868)}
LIGHT_LUMINANCE = 200
NIGHT = (0.35, 0.40, 0.62)
MINI_TILE = 3
HOUSES = 249
FIRST_ROAD, LIGHT_TRAFFIC, HEAVY_TRAFFIC = 64, 80, 144


def modern_picture(name):
    """Where the modern picture of this name lies: in the game, or among those that wait for their group."""
    return MODERN / name if (MODERN / name).exists() else WAITING / name


class Tiles:
    """The pictures of the tiles by number, from the modern set and the classic one for what it lacks."""

    def __init__(self, modern=True):
        self.modern = modern
        self.specs, self.sheets, self.cache = {}, {}, {}
        for line in TILES_RC.read_text().splitlines():
            match = re.match(r"(\d+)\s+([^\s#].*)", line)
            if match:
                self.specs[int(match[1])] = re.sub(r"\([a-z].*", "", match[2]).replace(" ", "").replace("\t", "")

    def sheet(self, name):
        if name not in self.sheets:
            path = modern_picture(f"tiles/{name}.png")
            if self.modern and path.exists():
                self.sheets[name] = Image.open(path).convert("RGBA")
            else:
                classic = Image.open(CLASSIC / "tiles" / f"{name}.png").convert("RGBA")
                self.sheets[name] = classic.resize((classic.width * 2, classic.height * 2), Image.NEAREST)
        return self.sheets[name]

    def sprite(self, name):
        path = modern_picture(f"sprites/{name}.png")
        if self.modern:
            return Image.open(path).convert("RGBA") if path.exists() else None
        classic = Image.open(CLASSIC / "sprites" / f"{name}.png").convert("RGBA")
        return classic.resize((classic.width * 2, classic.height * 2), Image.NEAREST)

    def picture(self, number, night=False):
        key = (number, night)
        if key not in self.cache:
            image = Image.new("RGBA", (TILE, TILE), (0, 0, 0, 255))
            for layer in self.specs[number].split("|"):
                if layer.startswith("("):
                    part = self.picture(int(layer.strip("()")))
                else:
                    name, place = layer.split("@")
                    x, y = (int(value) * TILE // 16 for value in place.split(","))
                    part = self.sheet(name).crop((x, y, x + TILE, y + TILE))
                image.alpha_composite(part)
            self.cache[key] = darkened(image, number) if night else image
        return self.cache[key]

    def first(self, sheet, lot=0, size=3):
        """The number of the first tile of a building, or of a lot of a sheet of zones."""
        start = f"{sheet}@0,{lot * size * 16}"
        return min(number for number, spec in self.specs.items() if spec.split("|")[0] == start)


def luminance(red, green, blue):
    return (red * 299 + green * 587 + blue * 114) // 1000


def darkened(image, number):
    lit, burns = FIRST_LIT <= number <= LAST_LIT, number in FLAMES
    result = image.copy()
    pixels = result.load()
    for y in range(result.height):
        for x in range(result.width):
            red, green, blue, alpha = pixels[x, y]
            if (lit and luminance(red, green, blue) >= LIGHT_LUMINANCE) or (burns and red >= 240 and blue <= 32):
                continue
            pixels[x, y] = (int(red * NIGHT[0]), int(green * NIGHT[1]), int(blue * NIGHT[2]), alpha)
    return result


class City:
    """A map that is filled with calls and joins its roads, rails, wires, shores and woods by itself."""

    SIDES = {"N": (0, -1), "E": (1, 0), "S": (0, 1), "W": (-1, 0)}
    SHAPES = ["EW", "NS", "NE", "ES", "SW", "NW", "NEW", "NES", "ESW", "NSW", "NESW"]
    SHORE = {"N": 5, "NE": 7, "E": 9, "ES": 11, "S": 13, "SW": 15, "W": 17, "NW": 19}
    WOOD = {"S": 21, "SW": 22, "W": 23, "NW": 24, "N": 25, "NE": 26, "E": 27, "ES": 28}

    def __init__(self, width, height):
        self.width, self.height = width, height
        self.kind = [["land"] * width for _ in range(height)]
        self.tile = [[0] * width for _ in range(height)]
        self.sprites = []

    def fill(self, kind, places):
        for x, y in places:
            if 0 <= x < self.width and 0 <= y < self.height:
                self.kind[y][x] = kind

    def building(self, first, x, y, size=3):
        for row in range(size):
            for column in range(size):
                self.kind[y + row][x + column] = "building"
                self.tile[y + row][x + column] = first + row * size + column

    def put(self, number, x, y, kind="building"):
        self.kind[y][x], self.tile[y][x] = kind, number

    def sprite(self, name, x, y):
        self.sprites.append((name, x, y))

    def sides(self, x, y, wanted):
        """The sides on which a place has a neighbor of these kinds; the edge of the map counts as one."""
        found = ""
        for side in "NESW":
            nx, ny = x + self.SIDES[side][0], y + self.SIDES[side][1]
            if not (0 <= nx < self.width and 0 <= ny < self.height) or self.kind[ny][nx] in wanted:
                found += side
        return found

    def shape(self, ways):
        if ways in self.SHAPES:
            return self.SHAPES.index(ways)
        return 1 if ways in ("N", "S") else 0

    def join(self):
        roads, wires = ("road", "wide", "bridge", "roadwire", "roadrail"), ("wire", "building", "roadwire", "cable")
        for y in range(self.height):
            for x in range(self.width):
                kind = self.kind[y][x]
                if kind == "road":
                    self.tile[y][x] = 66 + self.shape(self.sides(x, y, roads))
                elif kind == "wide":
                    self.tile[y][x] = 1120 + self.shape(self.sides(x, y, roads))
                elif kind == "rail":
                    self.tile[y][x] = 226 + self.shape(self.sides(x, y, ("rail", "roadrail", "tunnel")))
                elif kind == "wire":
                    self.tile[y][x] = 210 + self.shape(self.sides(x, y, wires))
                elif kind == "water":
                    self.tile[y][x] = self.shore(x, y)
                elif kind == "wood":
                    self.tile[y][x] = self.wood(x, y)

    def traffic(self):
        """Cars on the streets, dense on some of them."""
        for y in range(self.height):
            for x in range(self.width):
                if self.kind[y][x] == "road":
                    dense = HEAVY_TRAFFIC if y in (18, 25) or x in (15, 28) else LIGHT_TRAFFIC
                    self.tile[y][x] += dense - FIRST_ROAD

    def shore(self, x, y):
        land = self.sides(x, y, ("land", "wood", "road", "rail", "building", "wire", "wide"))
        land = "".join(side for side in land if self.inside(x, y, side))
        return self.SHORE[land] + (x + y) % 2 if land in self.SHORE else 2 + (x * 7 + y * 3) % 3

    def inside(self, x, y, side):
        return 0 <= x + self.SIDES[side][0] < self.width and 0 <= y + self.SIDES[side][1] < self.height

    def wood(self, x, y):
        side = self.sides(x, y, ("wood",))
        opposite = {"NEW": "N", "NES": "E", "ESW": "S", "NSW": "W"}
        side = opposite.get(side, side)
        return self.WOOD[side] + 8 * ((x + y) % 2) if side in self.WOOD else 37

    def draw(self, tiles, night=False):
        image = Image.new("RGBA", (self.width * TILE, self.height * TILE))
        for y in range(self.height):
            for x in range(self.width):
                image.paste(tiles.picture(self.tile[y][x], night), (x * TILE, y * TILE))
        for name, x, y in self.sprites:
            sprite = tiles.sprite(name)
            if sprite:
                image.alpha_composite(darkened(sprite, 0) if night else sprite, (x - sprite.width // 2, y - sprite.height // 2))
        return image.convert("RGB")

    def small(self, tiles):
        """The small map: every tile averaged to three pixels, as the modern mode shows it."""
        image = Image.new("RGB", (self.width * MINI_TILE, self.height * MINI_TILE))
        for y in range(self.height):
            for x in range(self.width):
                tile = tiles.picture(self.tile[y][x]).convert("RGB").resize((MINI_TILE, MINI_TILE), Image.BOX)
                image.paste(tile, (x * MINI_TILE, y * MINI_TILE))
        return image


def terrain_test():
    """Every shore, wood edge and network piece beside its neighbors."""
    city = City(26, 18)
    lake = [(x, y) for y in range(18) for x in range(26) if ((x - 6) / 5.4) ** 2 + ((y - 6) / 4.6) ** 2 < 1]
    city.fill("water", lake + [(x, y) for x in range(26) for y in (11, 12, 13) if x < 14 or y > 11])
    city.fill("land", [(6, 6), (7, 6), (6, 7), (7, 7)])
    city.fill("wood", [(x, y) for y in range(18) for x in range(26) if ((x - 17) / 4.3) ** 2 + ((y - 5) / 4.2) ** 2 < 1])
    city.fill("wood", [(x, y) for x in range(5) for y in (15, 16, 17)] + [(5, 16), (5, 17), (6, 17)])
    city.fill("road", [(x, 15) for x in range(8, 18)] + [(8, y) for y in range(14, 18)] + [(12, y) for y in range(14, 18)])
    city.fill("wide", [(x, 1) for x in range(22, 26)] + [(22, y) for y in range(1, 8)] + [(x, 7) for x in range(22, 26)] + [(24, y) for y in range(1, 8)] + [(x, 4) for x in range(22, 26)])
    city.fill("rail", [(x, 9) for x in range(12, 26)] + [(21, 10), (20, 16), (21, 16), (22, 16), (22, 15), (20, 15), (21, 15), (21, 14), (21, 17), (23, 9), (23, 8)])
    city.fill("wire", [(x, 16) for x in range(14, 19)] + [(16, 17), (14, 17), (18, 17), (18, 15), (18, 14)])
    city.join()
    for index, park in enumerate((40, 41, 42, 43, 840, 44, 45, 52, 56, 60)):
        city.put(park, 1 + index * 2 if index < 5 else 13 + index * 2 - 10, 0 if index < 5 else 0)
    city.put(1, 1, 14)
    return city


def example_city(tiles):
    """A city with every zone, public building, network, disaster and moving thing of the game."""
    city = City(60, 44)
    lots = [(x, y) for y in (5, 8, 12, 15) for x in (3, 6, 9, 12)]

    def place(sheet, x, y, lot=0, size=3):
        city.building(tiles.first(sheet, lot, size), x, y, size)

    coast = {y: 51 if 25 <= y <= 31 else 51 + round(2.4 * math.sin(y / 4.5) + 1.2 * math.sin(y / 1.9)) for y in range(44)}
    city.fill("water", [(x, y) for y in range(44) for x in range(coast[y], 60)])
    city.fill("water", [(x, y) for x in range(54) for y in range(20 + (x % 17 > 9), 24 + (x % 13 > 6))])
    city.fill("land", [(x, y) for x in (56, 57) for y in range(35, 38)] + [(55, 36), (58, 36)])
    city.fill("wood", [(x, y) for y in (0, 1, 2) for x in range(48) if y < 1 + (math.sin(x / 3) + 1) * 1.1])
    city.fill("wood", [(x, y) for y in (41, 42, 43) for x in range(47) if y > 42 - (math.sin(x / 2.6) + 1) * 0.9])
    # the avenue between home and work, streets and bridges
    for y in (4, 11, 18, 25, 32, 39):
        city.fill("wide" if y == 11 else "road", [(x, y) for x in range(2, 42)])
    for x in (2, 15, 28, 41):
        city.fill("road", [(x, y) for y in range(4, 40)])
    city.fill("road", [(x, 11) for x in range(42, 47)] + [(46, y) for y in range(11, 13)] + [(x, 32) for x in range(42, 50)])
    # homes by the value of the land, the dearest in the north; shops beside them
    for index, (x, y) in enumerate(lots):
        value, density = 3 - index // 4, index % 4
        place("res_zones", x, y, 1 + value * 4 + density)
        place("com_zones", x + 13, y, 1 + value * 5 + density + (density > 1))
    for index, name in enumerate(("cityhall", "museum", "stage", "large_park", "police", "firestation")):
        place(name, *[(x + 26, y) for x, y in lots][index])
    place("res_zones", 35, 8, 17)
    place("res_zones", 38, 8, 18)
    for value in range(4):
        place("com_zones", 29 + value * 3, 12, 1 + value * 5 + 2)
    place("station", 29, 15)
    place("solar", 32, 15)
    place("com_zones", 35, 15, 0)
    place("ind_zones", 38, 15, 0)
    # the works, the power plants, sport and the first settlers south of the river
    for index in range(8):
        place("ind_zones", 3 + index % 4 * 3, 26 + index // 4 * 3, 1 + index)
    for name, x, y in (("coal", 3, 33), ("nuclear", 7, 33), ("stadium2", 16, 26), ("stadium", 20, 26), ("seaport", 47, 26)):
        place(name, x, y, 0, 4)
    place("airport", 43, 4, 0, 6)
    for name, x, y in (("large_park", 12, 33), ("solar", 12, 36), ("station", 42, 26)):
        place(name, x, y)
    city.fill("wood", [(x, y) for y in range(13, 19) for x in range(42, 50) if ((x - 45.5) / 3.6) ** 2 + ((y - 15.6) / 2.6) ** 2 < 1])
    city.fill("wood", [(x, y) for y in range(33, 41) for x in range(42, 52) if ((x - 46) / 3.4) ** 2 + ((y - 36.4) / 3) ** 2 < 1])
    for index in range(8):
        city.put(40 + index % 4 if index != 5 else 840, 3 + index, 37 + index // 8)
    for lot, (x, y) in enumerate(((16, 33), (19, 33), (22, 33), (25, 33), (16, 36), (19, 36))):
        place("res_zones", x, y)
        for index, (dx, dy) in enumerate(((0, 0), (1, 0), (2, 0), (0, 1), (2, 1), (0, 2), (1, 2), (2, 2))):
            if lot < 4 or index % 2 == 0:
                city.put(HOUSES + min(lot, 3) * 3 + (index + lot) % 3, x + dx, y + dy)
    for index, (x, y) in enumerate(((24, 26), (25, 26), (24, 27), (25, 27), (26, 26), (27, 27))):
        city.put(840 if index == 3 else 40 + index % 4, x, y)
    city.fill("wood", [(x, y) for x in range(22, 28) for y in (36, 37, 38)] + [(x, y) for x in range(16, 28) for y in (30, 31)])
    # what goes wrong: fire, rubble, flood, radiation, places without power
    for index, (x, y) in enumerate(((29, 26), (30, 26), (31, 26), (30, 27), (31, 27), (32, 27))):
        city.put(56 + index, x, y)
    for base, x in ((44, 34), (48, 36), (52, 38)):
        for index in range(4):
            city.put(base + index, x + index % 2, 26 + index // 2)
    city.put(827, 40, 27)
    # wind power with its lines, a railway that dives under the river
    for x, y in ((30, 33), (32, 33), (34, 33), (31, 36), (33, 36), (35, 36)):
        city.put(1024, x, y)
    city.fill("wire", [(x, 34) for x in range(29, 38)] + [(x, 37) for x in range(30, 38)] + [(37, 35), (37, 36), (29, 35), (29, 36), (29, 37)])
    city.fill("rail", [(x, 19) for x in range(0, 40)] + [(39, 24)] + [(x, 30) for x in range(29, 50)] + [(39, y) for y in range(25, 31)])
    for x in (2, 15, 28):
        city.put(237, x, 19, "roadrail")
    for x, y in ((41, 30),):
        city.put(237, x, y, "roadrail")
    city.put(238, 39, 25, "roadrail")
    for y in range(20, 25):
        city.put(225, 39, y, "tunnel")
    for x in (2, 15, 28, 41):
        for y in range(19, 25):
            if city.kind[y][x] == "road" and (city.kind[y][x - 1] == "water" or y in (21, 22)):
                city.put(65, x, y, "bridge")
    for x, y in ((21, 21), (21, 22)):
        city.put(209, x, y, "cable")
    city.join()
    city.traffic()
    return city


def add_sprites(city):
    """One of each moving thing where it belongs; the places are pixels."""
    for name, x, y in (
        ("obj1-1", 420, 620), ("obj1-1", 1180, 972), ("obj8-1", 700, 364), ("obj8-0", 916, 480), ("obj8-1", 380, 1036),
        ("obj3-1", 1120, 90), ("obj3-9", 1560, 178), ("obj3-4", 1480, 500), ("obj4-4", 1780, 300), ("obj4-1", 1800, 1010),
        ("obj4-2", 1180, 712), ("obj2-1", 480, 700), ("obj2-3", 1040, 930), ("obj2-6", 1640, 760), ("obj5-3", 980, 1130),
        ("obj6-1", 1180, 1240), ("obj7-2", 1310, 1110),
    ):
        city.sprite(name, x, y)


def sheet_of_sizes(image):
    """A part of the city at 32, 16 and 8 pixels a tile and in gray, to see what stays readable."""
    part = image.crop((64, 128, 64 + 26 * TILE, 128 + 15 * TILE))
    result = Image.new("RGB", (part.width * 2 + 12, part.height + 12 + part.height // 2), "white")
    result.paste(part, (0, 0))
    result.paste(part.convert("L"), (part.width + 12, 0))
    for size, x in ((2, 0), (4, part.width // 2 + 12)):
        result.paste(part.resize((part.width // size, part.height // size), Image.BOX), (x, part.height + 12))
    return result


def main():
    tiles = Tiles()
    OUT.mkdir(parents=True, exist_ok=True)
    terrain_test().draw(tiles).save(OUT / "city-terrain.png")
    city = example_city(tiles)
    add_sprites(city)
    day = city.draw(tiles)
    day.save(OUT / "city-day.png")
    city.draw(tiles, night=True).save(OUT / "city-night.png")
    city.small(tiles).save(OUT / "city-minimap.png")
    sheet_of_sizes(day).save(OUT / "city-sizes.png")
    city.draw(Tiles(modern=False)).save(OUT / "city-classic.png")
    return 0


if __name__ == "__main__":
    sys.exit(main())

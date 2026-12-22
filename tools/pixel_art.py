"""Draws pictures in the style of the original game, layer by layer, as its artists did with a paint program.

The rules behind it (palette, projection, light, frames) are explained in docs/DRAWING.md. tools/draw_buildings.py uses
this module and shows how a building is made.
"""

import random
from pathlib import Path

from PIL import Image, ImageDraw

from flatten_tool_icons import flatten

GAME_IMAGES = Path(__file__).resolve().parent.parent / "micropolis-foundation/src/main/resources/game-images"

# The 14 colors of all tiles of the original; its sprites use 12 of them. There is no other color and no translucency.
BLACK = (0x00, 0x00, 0x00)
DARK = (0x3F, 0x3F, 0x3F)
GRAY = (0x7F, 0x7F, 0x7F)
LIGHT = (0xBF, 0xBF, 0xBF)
WHITE = (0xFF, 0xFF, 0xFF)
EARTH = (0xCC, 0x7F, 0x66)
TAN = (0x99, 0x7F, 0x4C)
GRASS = (0x00, 0xE6, 0x00)
FOREST = (0x00, 0x7F, 0x00)
BLUE = (0x00, 0x00, 0xE6)
SKY = (0x66, 0x66, 0xE6)
RED = (0xFF, 0x00, 0x00)
YELLOW = (0xFF, 0xFF, 0x00)
ORANGE = (0xFF, 0x7F, 0x00)

TILE = 16
ICON_SIZE = 34
ICON_PICTURE = 24
ICON_MARGIN = (ICON_SIZE - ICON_PICTURE) // 2
# stands for "no picture here" while an icon is made, so it must be no color of the palette
NOTHING = (1, 2, 3)

TREE = ("..fff..", ".fgfgf.", "fgfffgf", "ffgfgff", ".ffffk.", "..fkk..")


class Canvas:
    """A picture of a building on its ground. Coordinates count from the top left; what lies outside is not drawn."""

    def __init__(self, ground, shade, frame, seed, specks=(), tiles=3):
        """ground and shade are EARTH and TAN or GRASS and FOREST, frame is the color of the one pixel wide border,
        specks are (color, count) pairs scattered by the seed."""
        self.size = tiles * TILE
        self.image = Image.new("RGB", (self.size, self.size), ground)
        self.draw = ImageDraw.Draw(self.image)
        self.shade = shade
        self.frame = frame
        self.steps = []
        scatter = random.Random(seed)
        for color, count in specks:
            for _ in range(count):
                self.dot(scatter.randrange(1, self.size - 1), scatter.randrange(1, self.size - 1), color)
        self.step()

    def step(self):
        """Keeps the picture as it is now for the preview that shows how the building is made."""
        self.steps.append(self.image.copy())

    def dot(self, x, y, color):
        if 0 <= x < self.size and 0 <= y < self.size:
            self.image.putpixel((x, y), color)

    def dots(self, places, color):
        for x, y in places:
            self.dot(x, y, color)

    def rect(self, x, y, width, height, color):
        self.draw.rectangle((x, y, x + width - 1, y + height - 1), fill=color)

    def shadow(self, x, y, width, depth, height, reach=3):
        """The shadow of a box, to the lower right. x and y are the top left corner of its roof."""
        for down in range(height + 1):
            self.rect(x - down + reach, y + down + reach - 1, width, depth, self.shade)

    def box(self, x, y, width, depth, height, roof, left, front, rim=None, left_windows=None, front_windows=None,
            reach=3, shadow=True):
        """A block. The roof is its ground plan without distortion, width by depth pixels with the top left corner at
        x and y; the left and the front wall run height pixels to the lower left at 45 degrees. Windows are
        (color, step in height, step along the wall)."""
        if shadow:
            self.shadow(x, y, width, depth, height, reach)
        for down in range(height, 0, -1):
            for along in range(depth):
                self.dot(x - down, y + down + along, left)
            for along in range(width):
                self.dot(x - down + along, y + depth - 1 + down, front)
        self.rect(x, y, width, depth, roof)
        if rim:
            self.rim(x, y, width, depth, rim)
        if left_windows:
            color, down_step, along_step = left_windows
            for down in range(2, height, down_step):
                for along in range(1, depth - 1, along_step):
                    self.dot(x - down, y + down + along, color)
        if front_windows:
            color, down_step, along_step = front_windows
            for down in range(2, height, down_step):
                for along in range(1, width - 1, along_step):
                    self.dot(x - down + along, y + depth - 1 + down, color)

    def on_front(self, corner, along, down, width, height, color):
        """A door, window or column on the front wall of a block. corner is the lower left corner of its roof; along and
        down lead from there along the wall and to the ground."""
        for below in range(down, down + height):
            for beside in range(along, along + width):
                self.dot(corner[0] - below + beside, corner[1] + below, color)

    def on_left(self, corner, along, down, width, height, color):
        """The same on the left wall; corner is the upper left corner of the roof, along leads to the front."""
        for below in range(down, down + height):
            for beside in range(along, along + width):
                self.dot(corner[0] - below, corner[1] + below + beside, color)

    def bench(self, x, y):
        self.rect(x, y, 4, 1, ORANGE)
        self.rect(x, y + 1, 4, 1, DARK)

    def rim(self, x, y, width, depth, color):
        """The edge of a roof: lit on three sides, black on the right."""
        self.rect(x, y, width, 1, color)
        self.rect(x, y, 1, depth, color)
        self.rect(x + width - 1, y, 1, depth, BLACK)
        self.rect(x, y + depth - 1, width, 1, color)

    def bolt(self, x, y):
        """The yellow lightning of a power plant."""
        self.dots([(x + a, y + b) for a, b in
                   ((4, 0), (3, 1), (2, 2), (1, 3), (2, 3), (3, 3), (4, 3), (3, 4), (2, 5), (1, 6), (0, 7))], YELLOW)

    def tree(self, x, y):
        self.text(x, y, TREE, {"f": FOREST, "g": GRASS, "k": DARK})

    def text(self, x, y, rows, colors):
        """Draws rows of characters, one per pixel; a character without a color leaves the pixel as it is."""
        for down, row in enumerate(rows):
            for along, sign in enumerate(row):
                if sign in colors:
                    self.dot(x + along, y + down, colors[sign])

    def square(self, x, y, width, height):
        """A paved square inside the lot. It ends before the border, so that nobody takes it for a road."""
        self.rect(x, y, width, height, LIGHT)
        for along in range(x + 5, x + width - 1, 6):
            self.rect(along, y, 1, height, GRAY)
        for down in range(y + 3, y + height - 1, 4):
            self.rect(x, down, width, 1, GRAY)

    def flowers(self, places):
        """Small round beds with a red and a yellow blossom."""
        for x, y in places:
            self.rect(x, y, 3, 2, FOREST)
            self.dot(x, y, RED)
            self.dot(x + 2, y + 1, YELLOW)

    def car(self, x, y, color):
        self.rect(x, y, 2, 3, color)
        self.dot(x, y + 1, WHITE)

    def framed(self):
        """The finished picture, with the border that tells the kind of building."""
        self.draw.rectangle((0, 0, self.size - 1, self.size - 1), outline=self.frame)
        return self.image


def half(image):
    """Every second pixel of a picture of three tiles without its border: keeps hard edges and the palette."""
    inner = image.crop((1, 1, image.width - 1, image.height - 1))
    return inner.resize((ICON_PICTURE, ICON_PICTURE), Image.Resampling.NEAREST)


def tool_icons(picture, border, ground):
    """The three icons of a tool as {suffix: image}: the unselected one on a checkerboard ("", as the originals), the
    selected one on its ground ("hi") and the unselected one on a flat gray ("flat", by flatten_tool_icons.py).

    picture has 24 x 24 pixels with NOTHING where the background shows, border is the pair of colors around it."""
    icons = {}
    for suffix in ("", "hi"):
        # the bevel and the dashes of the border are those of the police station
        icon = Image.open(GAME_IMAGES / f"icons/icpol{suffix}.png").convert("RGBA")
        dash = {(0, 0, 0xFF): border[0], (0, 0xFF, 0): border[1]}
        for x in range(ICON_SIZE):
            for y in range(ICON_SIZE):
                on_border = {x, y} & {1, 2, ICON_SIZE - 3, ICON_SIZE - 2}
                color = icon.getpixel((x, y))[:3]
                if on_border and color in dash:
                    icon.putpixel((x, y), (*dash[color], 0xFF))
        for x in range(ICON_MARGIN, ICON_MARGIN + ICON_PICTURE):
            for y in range(ICON_MARGIN, ICON_MARGIN + ICON_PICTURE):
                color = picture.getpixel((x - ICON_MARGIN, y - ICON_MARGIN))
                if color == NOTHING:
                    color = ground if suffix else (WHITE, BLACK)[(x + y) % 2]
                icon.putpixel((x, y), (*color, 0xFF))
        icons[suffix] = icon
    icons["flat"] = flatten(icons[""], icons["hi"])
    return icons

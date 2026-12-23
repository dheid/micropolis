"""Draws pictures in the style of the original game.

Layer by layer, as its artists did with a paint program.

The rules behind it (palette, projection, light, frames) are explained in
docs/DRAWING.md. tools/draw_buildings.py uses this module and shows how a building is
made.
"""

import random
from collections.abc import Iterable, Mapping, Sequence
from pathlib import Path
from typing import NamedTuple, cast

from PIL import Image, ImageDraw

from flatten_tool_icons import flatten

GAME_IMAGES = (
    Path(__file__).resolve().parent.parent
    / "micropolis-foundation/src/main/resources/game-images"
)

Color = tuple[int, int, int]

# The 14 colors of all tiles of the original; its sprites use 12 of them. There is no
# other color and no translucency.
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
LOT_TILES = 3  # a building of the modern mode covers three by three tiles
ICON_SIZE = 34
ICON_PICTURE = 24
ICON_MARGIN = (ICON_SIZE - ICON_PICTURE) // 2
# stands for "no picture here" while an icon is made, so it must be no color of the
# palette
NOTHING = (1, 2, 3)

TREE = ("..fff..", ".fgfgf.", "fgfffgf", "ffgfgff", ".ffffk.", "..fkk..")


class Block(NamedTuple):
    """The ground plan and height of a block.

    Its roof is width by depth pixels with the top left corner at x and y.
    """

    x: int
    y: int
    width: int
    depth: int
    height: int


class Windows(NamedTuple):
    """Single pixels in a regular grid on a wall."""

    color: Color
    down_step: int  # in height
    along_step: int  # along the wall


class Paint(NamedTuple):
    """The colors of a block.

    Its roof, its left and front wall, the rim of the roof and windows in the left wall.
    """

    roof: Color
    left: Color
    front: Color
    rim: Color | None = None
    left_windows: Windows | None = None


class Patch(NamedTuple):
    """A rectangle on a wall.

    along and down lead from the corner of the roof along the wall and to the ground.
    """

    along: int
    down: int
    width: int
    height: int


class Canvas:
    """A picture of a building on its ground.

    Coordinates count from the top left; what lies outside is not drawn.
    """

    def __init__(
        self,
        ground: Color,
        shade: Color,
        frame: Color,
        seed: int,
        specks: Sequence[tuple[Color, int]] = (),
    ) -> None:
        """Starts with the ground of a lot of three by three tiles.

        Args:
            ground: EARTH or GRASS
            shade: the color of shadows, TAN on EARTH and FOREST on GRASS
            frame: the color of the one pixel wide border
            seed: scatters the specks
            specks: (color, count) pairs
        """
        self.size = LOT_TILES * TILE
        self.image = Image.new("RGB", (self.size, self.size), ground)
        self.draw = ImageDraw.Draw(self.image)
        self.shade = shade
        self.frame = frame
        self.steps: list[Image.Image] = []
        # the same seed draws the same picture, nothing here is secret
        scatter = random.Random(seed)  # noqa: S311
        for color, count in specks:
            for _ in range(count):
                x = scatter.randrange(1, self.size - 1)
                self.dot(x, scatter.randrange(1, self.size - 1), color)
        self.step()

    def step(self) -> None:
        """Keeps the picture, for the preview of how the building is made."""
        self.steps.append(self.image.copy())

    def dot(self, x: int, y: int, color: Color) -> None:
        """Sets one pixel."""
        if 0 <= x < self.size and 0 <= y < self.size:
            self.image.putpixel((x, y), color)

    def dots(self, places: Iterable[tuple[int, int]], color: Color) -> None:
        """Sets the pixels at the places."""
        for x, y in places:
            self.dot(x, y, color)

    def rect(self, x: int, y: int, width: int, height: int, color: Color) -> None:
        """Fills a rectangle."""
        self.draw.rectangle((x, y, x + width - 1, y + height - 1), fill=color)

    def box(
        self, block: Block, paint: Paint, *, reach: int = 3, shadow: bool = True
    ) -> None:
        """A block with its shadow to the lower right, which reaches that far.

        The roof is its ground plan without distortion; the left and the front wall run
        the height of the block to the lower left at 45 degrees.
        """
        x, y, width, depth, height = block
        if shadow:
            for down in range(height + 1):
                self.rect(
                    x - down + reach, y + down + reach - 1, width, depth, self.shade
                )
        for down in range(height, 0, -1):
            for along in range(depth):
                self.dot(x - down, y + down + along, paint.left)
            for along in range(width):
                self.dot(x - down + along, y + depth - 1 + down, paint.front)
        self.rect(x, y, width, depth, paint.roof)
        if paint.rim:
            self.rim(x, y, width, depth, paint.rim)
        if paint.left_windows:
            self._left_windows(block, paint.left_windows)

    def _left_windows(self, block: Block, windows: Windows) -> None:
        for down in range(2, block.height, windows.down_step):
            for along in range(1, block.depth - 1, windows.along_step):
                self.dot(block.x - down, block.y + down + along, windows.color)

    def on_front(self, corner: tuple[int, int], patch: Patch, color: Color) -> None:
        """A door, window or column on the front wall of a block.

        corner is the lower left corner of its roof.
        """
        for below in range(patch.down, patch.down + patch.height):
            for beside in range(patch.along, patch.along + patch.width):
                self.dot(corner[0] - below + beside, corner[1] + below, color)

    def on_left(self, corner: tuple[int, int], patch: Patch, color: Color) -> None:
        """The same on the left wall.

        corner is the upper left corner of the roof, along leads to the front.
        """
        for below in range(patch.down, patch.down + patch.height):
            for beside in range(patch.along, patch.along + patch.width):
                self.dot(corner[0] - below, corner[1] + below + beside, color)

    def bench(self, x: int, y: int) -> None:
        """A bench seen from above."""
        self.rect(x, y, 4, 1, ORANGE)
        self.rect(x, y + 1, 4, 1, DARK)

    def rim(self, x: int, y: int, width: int, depth: int, color: Color) -> None:
        """The edge of a roof: lit on three sides, black on the right."""
        self.rect(x, y, width, 1, color)
        self.rect(x, y, 1, depth, color)
        self.rect(x + width - 1, y, 1, depth, BLACK)
        self.rect(x, y + depth - 1, width, 1, color)

    def bolt(self, x: int, y: int) -> None:
        """The yellow lightning of a power plant."""
        self.dots(
            [
                (x + a, y + b)
                for a, b in (
                    (4, 0),
                    (3, 1),
                    (2, 2),
                    (1, 3),
                    (2, 3),
                    (3, 3),
                    (4, 3),
                    (3, 4),
                    (2, 5),
                    (1, 6),
                    (0, 7),
                )
            ],
            YELLOW,
        )

    def tree(self, x: int, y: int) -> None:
        """A small tree."""
        self.text(x, y, TREE, {"f": FOREST, "g": GRASS, "k": DARK})

    def text(
        self, x: int, y: int, rows: Sequence[str], colors: Mapping[str, Color]
    ) -> None:
        """Draws rows of characters, one per pixel.

        A character without a color leaves the pixel as it is.
        """
        for down, row in enumerate(rows):
            for along, sign in enumerate(row):
                if sign in colors:
                    self.dot(x + along, y + down, colors[sign])

    def square(self, x: int, y: int, width: int, height: int) -> None:
        """A paved square inside the lot.

        It ends before the border, so that nobody takes it for a road.
        """
        self.rect(x, y, width, height, LIGHT)
        for along in range(x + 5, x + width - 1, 6):
            self.rect(along, y, 1, height, GRAY)
        for down in range(y + 3, y + height - 1, 4):
            self.rect(x, down, width, 1, GRAY)

    def flowers(self, places: Iterable[tuple[int, int]]) -> None:
        """Small round beds with a red and a yellow blossom."""
        for x, y in places:
            self.rect(x, y, 3, 2, FOREST)
            self.dot(x, y, RED)
            self.dot(x + 2, y + 1, YELLOW)

    def car(self, x: int, y: int, color: Color) -> None:
        """A car seen from above."""
        self.rect(x, y, 2, 3, color)
        self.dot(x, y + 1, WHITE)

    def framed(self) -> Image.Image:
        """The finished picture, with the border that tells the kind of building."""
        self.draw.rectangle((0, 0, self.size - 1, self.size - 1), outline=self.frame)
        return self.image


def half(image: Image.Image) -> Image.Image:
    """Every second pixel of a picture of three tiles, without border.

    This keeps hard edges and the palette.
    """
    inner = image.crop((1, 1, image.width - 1, image.height - 1))
    return inner.resize((ICON_PICTURE, ICON_PICTURE), Image.Resampling.NEAREST)


def tool_icons(
    picture: Image.Image, border: tuple[Color, Color], ground: Color
) -> dict[str, Image.Image]:
    """The three icons of a tool as {suffix: image}.

    They are the unselected one on a checkerboard ("", as the originals), the selected
    one on its ground ("hi") and the unselected one on a flat gray ("flat", by
    flatten_tool_icons.py).

    picture has 24 x 24 pixels with NOTHING where the background shows, border is the
    pair of colors around it.
    """
    icons = {}
    for suffix in ("", "hi"):
        # the bevel and the dashes of the border are those of the police station
        icon = Image.open(GAME_IMAGES / f"icons/icpol{suffix}.png").convert("RGBA")
        dash = {(0, 0, 0xFF): border[0], (0, 0xFF, 0): border[1]}
        for x in range(ICON_SIZE):
            for y in range(ICON_SIZE):
                on_border = {x, y} & {1, 2, ICON_SIZE - 3, ICON_SIZE - 2}
                color = cast("tuple[int, ...]", icon.getpixel((x, y)))[:3]
                if on_border and color in dash:
                    icon.putpixel((x, y), (*dash[color], 0xFF))
        for x in range(ICON_MARGIN, ICON_MARGIN + ICON_PICTURE):
            for y in range(ICON_MARGIN, ICON_MARGIN + ICON_PICTURE):
                color = cast(
                    "tuple[int, ...]",
                    picture.getpixel((x - ICON_MARGIN, y - ICON_MARGIN)),
                )
                if color == NOTHING:
                    color = ground if suffix else (WHITE, BLACK)[(x + y) % 2]
                icon.putpixel((x, y), (*color, 0xFF))
        icons[suffix] = icon
    icons["flat"] = flatten(icons[""], icons["hi"])
    return icons

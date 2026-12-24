"""Computes the height pictures of the modern tiles.

The art files print what stands up in a picture (tools/art/relief.px.js): the bodies,
the body of every pixel and where a shade is painted. From that this module computes a
picture of the same size (docs/ART_DIRECTION.md, "The height pictures"):

    red    the height of the shown point over the ground, in pixels of the picture
    green  how far the body goes on behind that point, seen from the player
    blue   255 where the picture shows a painted shade, else 0

tools/draw_modern.py calls it, so a changed picture gets its new heights in the same
run.

A place on the ground (x, y) with the height z is drawn at (x, y - z), so the line on
which a wall stands and the row of a pixel tell the height of that pixel.
"""

import json
import math
from collections.abc import Callable, Sequence
from typing import NamedTuple, NotRequired, TypedDict, cast

from PIL import Image

MARK = "relief "
GREATEST = 255
HALF_OPAQUE = 128
# the panes of a saw-tooth roof: how many rows they fill and how steep they are
PANE_ROWS = 4
PANE_FALL = 1.2
SAW_RISE = 5
# how flat a heap lies: its height and its ground plan as shares of its radius
HEAP_HEIGHT = 0.7
HEAP_DEPTH = 0.8
HEAP_BACK = 6
BOWL_BACK = 10


class Point(NamedTuple):
    """The height of a point and how far its body goes on behind it."""

    height: float
    depth: float


Surface = Callable[[int, int], Point]


class Box(NamedTuple):
    """A front wall at x on the line yb, w wide and h high, and the depth d."""

    x: float
    yb: float
    w: float
    d: float
    h: float


class Body(TypedDict):
    """A body as the art files print it."""

    shape: str
    numbers: list[float]
    foot: tuple[int, int]
    on: int


class Record(TypedDict):
    """A line of the art files: a sheet, a part of a sprite or a whole sprite."""

    sheet: NotRequired[str]
    cells: NotRequired[list[str]]
    sprite: NotRequired[str]
    w: NotRequired[int]
    h: NotRequired[int]
    part: NotRequired[tuple[str, int, int]]
    bodies: NotRequired[list[Body]]
    owner: NotRequired[list[int]]
    shade: NotRequired[list[int]]


def _root(value: float) -> float:
    return math.sqrt(max(0.0, value))


def _block(*numbers: float) -> Surface:
    """A flat roof over a front wall."""
    box = Box(*numbers)
    eave = box.yb - box.h

    def surface(_x: int, y: int) -> Point:
        if y >= eave:
            return Point(box.yb - y, box.d)
        return Point(box.h, y - (eave - box.d) + 1)

    return surface


def _gable(*numbers: float) -> Surface:
    """A roof with its ridge from left to right; the last number is its rise."""
    *walls, rise = numbers
    box = Box(*walls)
    eave = box.yb - box.h
    top = eave - box.d
    ridge = eave - round(box.d / 2) - rise

    def surface(_x: int, y: int) -> Point:
        if y >= eave:
            return Point(box.yb - y, box.d)
        share = (
            (y - top) / max(1, ridge - top)
            if y < ridge
            else (eave - y) / (eave - ridge)
        )
        return Point(box.h + rise * max(0.0, share), y - top + 1)

    return surface


def _gable_front(*numbers: float) -> Surface:
    """A roof with its ridge from back to front; the last number is its rise."""
    *walls, rise = numbers
    box = Box(*walls)

    def surface(x: int, y: int) -> Point:
        beside = abs(x + 0.5 - box.x - box.w / 2) / (box.w / 2)
        roof = box.h + rise * max(0.0, 1 - beside)
        if y >= box.yb - roof:
            return Point(box.yb - y, box.d)
        return Point(roof, y - (box.yb - roof - box.d) + 1)

    return surface


def _saw_hall(*numbers: float) -> Surface:
    """A roof of slopes that rise to the front, each ending in a steep row of panes.

    The last number is how many slopes there are.
    """
    *walls, bays = numbers
    box = Box(*walls)
    eave = box.yb - box.h
    top = eave - box.d
    bay = box.d / bays

    def surface(_x: int, y: int) -> Point:
        if y >= eave:
            return Point(box.yb - y, box.d)
        number = max(0, min(int(bays) - 1, math.floor((y - top) / bay)))
        start = round(top + number * bay)
        end = round(top + (number + 1) * bay)
        if y < end - PANE_ROWS:
            rise = SAW_RISE * (y - start) / (end - PANE_ROWS - start)
        else:
            rise = (end - 1 - y) * PANE_FALL
        return Point(box.h + rise, y - top + 1)

    return surface


def _cylinder(cx: float, yb: float, r: float, h: float, ry: float) -> Surface:
    """An upright cylinder whose top is an ellipse of the radii r and ry."""

    def surface(x: int, y: int) -> Point:
        half = ry * _root(1 - ((x + 0.5 - cx) / r) ** 2)
        middle = yb - ry - h
        # the front wall begins at the front edge of the top
        height = h if y + 0.5 <= middle + half else yb - ry + half - y
        return Point(height, min(2 * half, y - (middle - half) + 1))

    return surface


def _ball(cx: float, cy: float, r: float, lift: float) -> Surface:
    """A ball drawn around (cx, cy) whose middle is `lift` over the ground."""

    def surface(x: int, y: int) -> Point:
        # the view goes down as far as it goes back, so u runs along it and v across
        v = y - cy
        u = _root(2 * (r * r - (x - cx) ** 2) - v * v)
        return Point(lift + (u - v) / 2, u)

    return surface


def _heap(cx: float, yb: float, r: float) -> Surface:
    """A cone of loose stuff."""
    h = r * HEAP_HEIGHT

    def surface(x: int, y: int) -> Point:
        across = (y - (yb - h / 2)) / (r * HEAP_DEPTH)
        return Point(h * max(0.0, 1 - math.hypot((x - cx) / r, across)), HEAP_BACK)

    return surface


def _bowl(*numbers: float) -> Surface:
    """The stand of a stadium: a rounded rectangle that falls to the field inside.

    The numbers are the middle, half the width and height, the radius of the corners,
    the height of the rim and the width of the stand.
    """
    cx, cy, half_w, half_h, corner, rim, ring = numbers

    def inside(x: int, y: int) -> float:
        dx = abs(x + 0.5 - cx) - (half_w - corner)
        dy = abs(y + 0.5 - cy) - (half_h - corner)
        return corner - math.hypot(max(0.0, dx), max(0.0, dy)) - min(0.0, max(dx, dy))

    def surface(x: int, y: int) -> Point:
        way = inside(x, y)
        if way > 0:
            return Point(rim * max(0.0, 1 - way / ring), BOWL_BACK)
        below = next((d for d in range(1, int(rim)) if inside(x, y - d) > 0), rim)
        return Point(rim - below, BOWL_BACK)

    return surface


def _upright(yb: float, d: float) -> Surface:
    """A flat thing that faces the player."""
    return lambda _x, y: Point(yb - y, d)


def _slab(h: float) -> Surface:
    """A thing that lies or hovers level."""
    return lambda _x, _y: Point(h, h)


SHAPES: dict[str, Callable[..., Surface]] = {
    "ball": _ball,
    "block": _block,
    "bowl": _bowl,
    "cylinder": _cylinder,
    "gable": _gable,
    "gable_front": _gable_front,
    "heap": _heap,
    "saw_hall": _saw_hall,
    "slab": _slab,
    "upright": _upright,
}


def _surfaces(bodies: Sequence[Body]) -> list[Surface]:
    """The surface of each body, raised by what it stands on; first the ground."""
    surfaces: list[Surface] = [_slab(0)]
    for body in bodies:
        shape = SHAPES.get(body["shape"])
        if shape is None:
            message = f"no shape {body['shape']} in relief.py"
            raise ValueError(message)
        base = surfaces[body["on"]](*body["foot"]).height
        surfaces.append(_raised(shape(*body["numbers"]), base))
    return surfaces


def _raised(surface: Surface, base: float) -> Surface:
    def raised(x: int, y: int) -> Point:
        height, depth = surface(x, y)
        return Point(base + max(0.0, height), max(1.0, depth))

    return raised


def _unpacked(runs: Sequence[int]) -> list[int]:
    """The list that the art file packed as pairs of a value and its count."""
    return [
        value
        for value, count in zip(runs[::2], runs[1::2], strict=True)
        for _ in range(count)
    ]


def _byte(value: float) -> int:
    return max(0, min(GREATEST, round(value)))


class Reliefs:
    """What the art files of one run of pxl print about their pictures."""

    def __init__(self, printed: str) -> None:
        """Reads the lines of the output that tell about a relief."""
        self._sheets: dict[str, list[str]] = {}
        self._sprites: dict[str, Record] = {}
        for line in printed.splitlines():
            if not line.startswith(MARK):
                continue
            record = cast("Record", json.loads(line.removeprefix(MARK)))
            if "sheet" in record:
                self._sheets[record["sheet"]] = record["cells"]
            else:
                self._sprites[record["sprite"]] = record

    def picture(self, name: str, drawn: Image.Image) -> Image.Image:
        """The heights of the picture `drawn` that the art files call `name`."""
        heights = Image.new("RGB", drawn.size)
        top = 0
        for cell in self._sheets.get(name, [name]):
            if cell in self._sprites:
                part = self._sprite(cell)
                heights.paste(part, (0, top))
                top += part.height
        opaque = drawn.getchannel("A").point(
            lambda alpha: GREATEST if alpha >= HALF_OPAQUE else 0
        )
        made = Image.new("RGBA", drawn.size)
        made.paste(heights, mask=opaque)
        return made

    def _sprite(self, name: str) -> Image.Image:
        record = self._sprites[name]
        size = (record["w"], record["h"])
        if "part" in record:
            whole, x, y = record["part"]
            return self._sprite(whole).crop((-x, -y, size[0] - x, size[1] - y))
        surfaces = _surfaces(record["bodies"])
        owners = _unpacked(record["owner"])
        shades = _unpacked(record["shade"])
        image = Image.new("RGB", size)
        for at, (owner, shade) in enumerate(zip(owners, shades, strict=True)):
            if not owner and not shade:
                continue
            y, x = divmod(at, size[0])
            height, depth = surfaces[owner](x, y) if owner else Point(0, 0)
            image.putpixel((x, y), (_byte(height), _byte(depth), shade * GREATEST))
        return image

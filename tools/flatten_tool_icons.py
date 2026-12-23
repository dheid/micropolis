#!/usr/bin/env python3
"""Replaces the checkerboard behind the unselected tool icons with one flat color.

Every tool has two icons (tool.<TOOL>.icon and tool.<TOOL>.selected_icon in
GuiStrings.properties). The unselected one is the selected one with a black-and-white
checkerboard of single pixels laid over the ground. This script finds the checkerboard
automatically and writes a new PNG per tool (tool.<TOOL>.flat_icon) next to the
originals, which stay unchanged. Icons are compared by their pixels, because the PNG
bytes depend on the versions of Pillow and zlib, so running it again changes nothing.

Run these:

    # write the icons
    uv run python tools/flatten_tool_icons.py
    # exit 1 if the pixels of a committed icon differ
    uv run python tools/flatten_tool_icons.py --check
"""

import argparse
import re
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
PROPERTIES = (
    ROOT
    / "micropolis-presentation-client/src/main/resources/strings/GuiStrings.properties"
)
RESOURCES = ROOT / "micropolis-foundation/src/main/resources"

# Light neutral gray: still clearly darker than the white ground of the selected icons,
# and it gives the outlines of the icons a contrast of at least 3:1 for most of their
# pixels (see docs/UI_GUIDELINES.md).
FLAT_BACKGROUND = (0xDC, 0xDC, 0xDC, 0xFF)
BLACK = (0, 0, 0, 0xFF)
WHITE = (0xFF, 0xFF, 0xFF, 0xFF)
NEIGHBORS = ((1, 0), (-1, 0), (0, 1), (0, -1))
MIN_CHECKER_NEIGHBORS = 2
MIN_CHECKER_NEIGHBORS_WITHOUT_DIFFERENCE = 3
KEY = re.compile(r"^tool\.([A-Z_]+)\.(icon|selected_icon)\s*=\s*/(\S+)$", re.MULTILINE)


def icon_pairs() -> list[tuple[str, str, str]]:
    """The tool, unselected and selected file of every tool.

    They are read from the properties file.
    """
    files: dict[str, dict[str, str]] = {}
    for tool, kind, name in KEY.findall(PROPERTIES.read_text(encoding="utf-8")):
        files.setdefault(tool, {})[kind] = name
    return [
        (tool, kinds["icon"], kinds["selected_icon"]) for tool, kinds in files.items()
    ]


def checker_phase(plain: Image.Image, selected: Image.Image) -> int:
    """Parity of x + y of the white checkerboard pixels.

    It is the one whose checkerboard colors match most of the black and white pixels
    that differ between the icons.
    """
    matches = [0, 0]
    for y in range(plain.height):
        for x in range(plain.width):
            pixel = plain.getpixel((x, y))
            if pixel != selected.getpixel((x, y)) and pixel in (BLACK, WHITE):
                for phase in (0, 1):
                    matches[phase] += pixel == checker_color(x, y, phase)
    return 0 if matches[0] >= matches[1] else 1


def checker_color(x: int, y: int, phase: int) -> tuple[int, int, int, int]:
    """The color of the checkerboard at a pixel."""
    return WHITE if (x + y) % 2 == phase else BLACK


def checkerboard(plain: Image.Image, selected: Image.Image) -> set[tuple[int, int]]:
    """Coordinates of the checkerboard pixels of the unselected icon."""
    phase = checker_phase(plain, selected)

    def has_checker_color(x: int, y: int) -> bool:
        """Whether a pixel of the icon has the color of the checkerboard there."""
        return (
            0 <= x < plain.width
            and 0 <= y < plain.height
            and plain.getpixel((x, y)) == checker_color(x, y, phase)
        )

    found = set()
    for y in range(plain.height):
        for x in range(plain.width):
            if not has_checker_color(x, y):
                continue
            neighbors = sum(has_checker_color(x + dx, y + dy) for dx, dy in NEIGHBORS)
            differs = plain.getpixel((x, y)) != selected.getpixel((x, y))
            if neighbors >= MIN_CHECKER_NEIGHBORS and (
                differs or neighbors >= MIN_CHECKER_NEIGHBORS_WITHOUT_DIFFERENCE
            ):
                found.add((x, y))
    return found


def flatten(plain: Image.Image, selected: Image.Image) -> Image.Image:
    """The unselected icon with one flat color instead of the checkerboard."""
    flat = plain.copy()
    for x, y in checkerboard(plain, selected):
        flat.putpixel((x, y), FLAT_BACKGROUND)
    return flat


def flat_name(plain_name: str) -> str:
    """The file name of the flat icon."""
    return plain_name.removesuffix(".png") + "flat.png"


def shows(file: Path, image: Image.Image) -> bool:
    """Whether the PNG file holds exactly this picture, however it is encoded."""
    if not file.exists():
        return False
    with Image.open(file) as committed:
        return (
            committed.size == image.size
            and committed.convert("RGBA").tobytes() == image.tobytes()
        )


def main() -> int:
    """Writes or checks the flat icons of all tools."""
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument(
        "--check",
        action="store_true",
        help="report icons that differ from the committed ones",
    )
    differing = []
    check = parser.parse_args().check
    for _tool, plain_name, selected_name in icon_pairs():
        plain = Image.open(RESOURCES / plain_name).convert("RGBA")
        selected = Image.open(RESOURCES / selected_name).convert("RGBA")
        flat = flatten(plain, selected)
        target = RESOURCES / flat_name(plain_name)
        if shows(target, flat):
            continue
        differing.append(target.name)
        if not check:
            flat.save(target, "PNG", optimize=True)
    if check and differing:
        print(
            "Outdated tool icons, run tools/flatten_tool_icons.py: "
            + ", ".join(differing)
        )
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())

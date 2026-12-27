#!/usr/bin/env python3
"""Builds the pictures of the modern mode from the pxl art files.

The art files are in tools/art/ (docs/ART_DIRECTION.md). Each tile picture gets a height
picture (relief.py) in the same run, so run this after every change of an art file.

Setup, once (tools/prepare-offline.sh does it, too):

    git clone https://github.com/uilianks/pxl.git build/pxl
    git -C build/pxl checkout c1bea5c20e8ed6c0dadaf59a9a1dee3797afce8e

Run these:

    # write every picture
    uv run python tools/draw_modern.py
    # exit 1 if a committed picture differs
    uv run python tools/draw_modern.py --check
    # beside the classic picture, in build/art/preview/, and its heights
    uv run python tools/draw_modern.py --preview roads

PXL_HOME names another checkout of pxl. The pictures lie in game-images/modern/ of the
foundation module.
"""

import argparse
import os
import re
import shutil
import subprocess
import sys
from collections.abc import Sequence
from pathlib import Path

from PIL import Image, ImageChops

from relief import Reliefs

ROOT = Path(__file__).resolve().parent.parent
ART = ROOT / "tools/art"
BUILD = ROOT / "build/art"
CLASSIC = ROOT / "micropolis-foundation/src/main/resources/game-images"
MODERN = CLASSIC / "modern"
PXL = Path(os.environ.get("PXL_HOME", ROOT / "build/pxl")) / "bin/pxl.js"
KINDS = ("tiles", "sprites", "icons")
HEIGHTS = "heights"


def art_files() -> list[Path]:
    """The art files that no other one includes.

    pxl builds the sheets of an included file with the file that includes it.
    """
    files = sorted(ART.glob("*.px.js"))
    included = {
        name
        for path in files
        for name in re.findall(r'include\("([^"]+)"\)', path.read_text())
    }
    return [path for path in files if path.name not in included]


def run_pxl(command: list[str]) -> subprocess.CompletedProcess[str]:
    """Starts node with pxl, the one place where this script starts a program."""
    node = shutil.which(command[0])
    if node is None:
        message = (
            f"{command[0]} is not installed, see the setup in {Path(__file__).name}"
        )
        raise SystemExit(message)
    # the words come from this script, and no shell reads them
    return subprocess.run(  # noqa: S603
        [node, *command[1:]], capture_output=True, text=True, check=False
    )


def build() -> dict[str, Path]:
    """Builds every art file.

    Returns the built picture of each picture of the game and its heights, as
    {path in the set: path}.
    """
    if not PXL.exists():
        sys.exit(f"pxl is missing at {PXL}, see the setup in {Path(__file__).name}")
    built = {}
    for art in art_files():
        out = BUILD / art.name.split(".")[0]
        command = [
            "node",
            str(PXL),
            "build",
            str(art),
            "--out",
            str(out),
            "--no-preview",
        ]
        result = run_pxl(command)
        if result.returncode or "error" in result.stderr:
            sys.exit(result.stdout + result.stderr)
        found = pictures_in(out)
        built.update(found)
        built.update(heights_of(found, Reliefs(result.stdout)))
    return built


def pictures_in(out: Path) -> dict[str, Path]:
    """The pictures of an output folder of pxl that the game has.

    They have the name of a classic picture.
    """
    found = {}
    for path in sorted(out.rglob("*.png")):
        for kind in KINDS:
            if (CLASSIC / kind / path.name).exists():
                found[f"{kind}/{path.name}"] = path
    return found


def heights_of(found: dict[str, Path], reliefs: Reliefs) -> dict[str, Path]:
    """Computes the heights of every tile picture among those found."""
    heights = {}
    for name, path in found.items():
        if not name.startswith("tiles/"):
            continue
        # beside the folders of pxl, whose pictures have the same names
        target = BUILD / HEIGHTS / path.name
        target.parent.mkdir(parents=True, exist_ok=True)
        reliefs.picture(path.stem, load(path)).save(target)
        heights[f"{HEIGHTS}/{path.name}"] = target
    return heights


def classic_of(name: str) -> Path:
    """The classic picture of a picture of the set; for heights that of their tiles."""
    return CLASSIC / name.replace(f"{HEIGHTS}/", "tiles/")


def load(path: Path) -> Image.Image:
    """The picture of a file, which is closed again."""
    with Image.open(path) as image:
        return image.convert("RGBA")


def wrong_sizes(built: dict[str, Path]) -> list[str]:
    """Names the pictures whose size is wrong.

    Tiles and sprites have twice the size of their classic pictures, icons the same one.
    """
    wrong = []
    for name, path in built.items():
        factor = 1 if name.startswith("icons/") else 2
        classic, modern = load(classic_of(name)).size, load(path).size
        if modern != tuple(factor * side for side in classic):
            wrong.append(
                f"{name} has the size {modern}, but its classic picture {classic}"
            )
    return wrong


def same(first: Path, second: Path) -> bool:
    """Whether two PNG files hold the same pixels."""
    one, two = load(first), load(second)
    return (
        one.size == two.size
        and ImageChops.difference(one, two).getbbox(alpha_only=False) is None
    )


def check(built: dict[str, Path]) -> int:
    """Returns 1 and names the committed pictures that differ from the built ones."""
    stale = [
        name
        for name, path in built.items()
        if not (MODERN / name).exists() or not same(path, MODERN / name)
    ]
    for name in stale:
        print(f"{name} is not what its art file draws")
    return 1 if stale else 0


def write(built: dict[str, Path]) -> None:
    """Writes the built pictures into the folder of the modern set."""
    for name, path in built.items():
        target = MODERN / name
        target.parent.mkdir(parents=True, exist_ok=True)
        load(path).save(target, optimize=True)
    print(f"wrote {len(built)} pictures")


def preview(built: dict[str, Path], names: Sequence[str]) -> None:
    """Puts each named picture beside its classic one."""
    folder = BUILD / "preview"
    folder.mkdir(parents=True, exist_ok=True)
    for name, path in built.items():
        if Path(name).stem not in names:
            continue
        modern = load(path)
        classic = load(classic_of(name)).resize(modern.size, Image.Resampling.NEAREST)
        both = Image.new(
            "RGBA", (modern.width * 2 + 8, modern.height), (255, 0, 255, 255)
        )
        both.paste(classic, (0, 0), classic)
        both.paste(modern, (modern.width + 8, 0), modern)
        both.resize((both.width * 3, both.height * 3), Image.Resampling.NEAREST).save(
            folder / f"{name.replace('/', '-')}"
        )


def main() -> int:
    """Builds the art files and writes, checks or previews them."""
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument(
        "--check",
        action="store_true",
        help="compare the committed pictures with a fresh build",
    )
    parser.add_argument(
        "--preview",
        nargs="+",
        metavar="NAME",
        help="put pictures beside the classic ones",
    )
    arguments = parser.parse_args()
    built = build()
    if wrong := wrong_sizes(built):
        sys.exit("\n".join(wrong))
    if arguments.check:
        return check(built)
    if arguments.preview:
        preview(built, arguments.preview)
    else:
        write(built)
    return 0


if __name__ == "__main__":
    sys.exit(main())

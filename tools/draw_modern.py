#!/usr/bin/env python3
"""Builds the pictures of the modern mode from the pxl art files in tools/art/ (docs/ART_DIRECTION.md).

Setup:   git clone https://github.com/uilianks/pxl.git build/pxl
         git -C build/pxl checkout c1bea5c20e8ed6c0dadaf59a9a1dee3797afce8e
         python3 -m pip install -r tools/requirements.txt
Draw:    python3 tools/draw_modern.py                    (writes every picture where it lies)
Check:   python3 tools/draw_modern.py --check            (exit 1 if a committed picture differs)
Preview: python3 tools/draw_modern.py --preview roads    (beside the classic picture, in build/art/preview/)

PXL_HOME names another checkout of pxl. A picture that the game shows lies in game-images/modern/ of the foundation
module, one that waits for its group (#233 to #236) in tools/art/pictures/; #236 removes that second place.
"""

import argparse
import os
import re
import subprocess
import sys
from pathlib import Path

from PIL import Image, ImageChops

ROOT = Path(__file__).resolve().parent.parent
ART = ROOT / "tools/art"
BUILD = ROOT / "build/art"
WAITING = ART / "pictures"
CLASSIC = ROOT / "micropolis-foundation/src/main/resources/game-images"
MODERN = CLASSIC / "modern"
PXL = Path(os.environ.get("PXL_HOME", ROOT / "build/pxl")) / "bin/pxl.js"
KINDS = ("tiles", "sprites", "icons")


def art_files():
    """The art files that no other one includes; pxl builds the sheets of an included file with the file that includes it."""
    files = sorted(ART.glob("*.px.js"))
    included = {name for path in files for name in re.findall(r'include\("([^"]+)"\)', path.read_text())}
    return [path for path in files if path.name not in included]


def build():
    """Builds every art file and returns the built picture of each picture of the game, as {path in the set: path}."""
    if not PXL.exists():
        sys.exit(f"pxl is missing at {PXL}, see the setup in {Path(__file__).name}")
    built = {}
    for art in art_files():
        out = BUILD / art.name.split(".")[0]
        command = ["node", str(PXL), "build", str(art), "--out", str(out), "--no-preview"]
        result = subprocess.run(command, capture_output=True, text=True, check=False)
        if result.returncode or "error" in result.stderr:
            sys.exit(result.stdout + result.stderr)
        built.update(pictures_in(out))
    return built


def pictures_in(out):
    """The pictures below an output folder of pxl that have the name of a classic picture."""
    found = {}
    for path in sorted(out.rglob("*.png")):
        for kind in KINDS:
            if (CLASSIC / kind / path.name).exists():
                found[f"{kind}/{path.name}"] = path
    return found


def wrong_sizes(built):
    """Tiles and sprites have twice the size of their classic pictures, icons the same one."""
    wrong = []
    for name, path in built.items():
        factor = 1 if name.startswith("icons/") else 2
        classic, modern = Image.open(CLASSIC / name).size, Image.open(path).size
        if modern != tuple(factor * side for side in classic):
            wrong.append(f"{name} has the size {modern}, but its classic picture {classic}")
    return wrong


def same(first, second):
    one, two = (Image.open(path).convert("RGBA") for path in (first, second))
    return one.size == two.size and ImageChops.difference(one, two).getbbox(alpha_only=False) is None


def place_of(name):
    """Where a picture is kept: in the modern set once the game shows it, until then among the waiting ones."""
    return MODERN / name if (MODERN / name).exists() else WAITING / name


def check(built):
    stale = [name for name, path in built.items() if not place_of(name).exists() or not same(path, place_of(name))]
    for name in stale:
        print(f"{name} is not what its art file draws")
    return 1 if stale else 0


def write(built):
    for name, path in built.items():
        target = place_of(name)
        target.parent.mkdir(parents=True, exist_ok=True)
        Image.open(path).convert("RGBA").save(target, optimize=True)
    print(f"wrote {len(built)} pictures")


def preview(built, names):
    folder = BUILD / "preview"
    folder.mkdir(parents=True, exist_ok=True)
    for name, path in built.items():
        if Path(name).stem not in names:
            continue
        modern = Image.open(path).convert("RGBA")
        classic = Image.open(CLASSIC / name).convert("RGBA").resize(modern.size, Image.NEAREST)
        both = Image.new("RGBA", (modern.width * 2 + 8, modern.height), (255, 0, 255, 255))
        both.paste(classic, (0, 0), classic)
        both.paste(modern, (modern.width + 8, 0), modern)
        both.resize((both.width * 3, both.height * 3), Image.NEAREST).save(folder / f"{Path(name).stem}.png")


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="compare the committed pictures with a fresh build")
    parser.add_argument("--preview", nargs="+", metavar="NAME", help="put pictures beside the classic ones")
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

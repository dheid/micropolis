"""The table of SOURCES.md beside the shipped sounds: which function made a file.

Its columns are File, Script (relative to tools/sounds/), Function, Author, Licence.
"""

import importlib
import re
from collections.abc import Sequence
from pathlib import Path
from typing import NamedTuple

from sounds.families import Effect

TABLE = "SOURCES.md"
COLUMNS = 3  # that are read: file, script and function
VARIANT = re.compile(r"-(\d+)$")


class Source(NamedTuple):
    """What makes a shipped file."""

    effect: Effect
    variant: int


def source(folder: Path, name: str, scripts: Path) -> Source | str:
    """What makes the file of the shipped folder, or why nothing does."""
    row = _row(folder / TABLE, name)
    if row is None:
        return f"no row in {TABLE}"
    script, function = row
    if not (scripts / script).is_file():
        return f"its script {script} is missing"
    found = [
        effect
        for effect in effects_of(Path(script))
        if getattr(effect.make, "__name__", None) == function
    ]
    if not found:
        return f"{script} makes no sound with the function {function}"
    return _variant(found, Path(name).stem)


def effects_of(script: Path) -> Sequence[Effect]:
    """The sounds that a script below tools/sounds/ makes."""
    module = ".".join(("sounds", *script.with_suffix("").parts))
    sounds: Sequence[Effect] = importlib.import_module(module).SOUNDS
    return sounds


def _row(table: Path, name: str) -> tuple[str, str] | None:
    lines = table.read_text(encoding="utf-8").splitlines() if table.exists() else []
    for line in lines:
        cells = [cell.strip().strip("`") for cell in line.split("|")[1:-1]]
        if len(cells) >= COLUMNS and cells[0] == name:
            return cells[1], cells[2].removesuffix("()")
    return None


def _variant(found: Sequence[Effect], stem: str) -> Source | str:
    """Which of the sounds of a function the file is, and which of its variants."""
    number = VARIANT.search(stem)
    plain = VARIANT.sub("", stem)
    effect = next((each for each in found if each.name in (stem, plain)), found[0])
    if effect.variants == 1:
        return Source(effect, 1)
    if number is None or not 1 <= int(number[1]) <= effect.variants:
        return f"it is none of the variants 1 to {effect.variants} of {effect.name}"
    return Source(effect, int(number[1]))

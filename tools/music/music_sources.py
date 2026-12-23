"""What a folder of shipped music files does not explain.

Every file needs a row in its SOURCES.md whose first cell is the file and that names the
script of the piece.
"""

import re
from pathlib import Path

SOURCES = "SOURCES.md"
ROW_PARTS = 3  # of a row split at |: before the table, the file and the rest
SCRIPT = re.compile(r"[a-z0-9_]+\.py")


def unexplained(music: Path, pieces: Path) -> list[str]:
    """The problems of the files below the music folder; pieces holds the scripts."""
    if not music.exists():
        return []
    sources = music / SOURCES
    rows = sources.read_text(encoding="utf-8").splitlines() if sources.exists() else []
    names = sorted(
        path.relative_to(music).as_posix()
        for path in music.rglob("*")
        if path.is_file() and path != sources
    )
    return [
        f"{name}: {problem}"
        for name in names
        if (problem := _problem(name, rows, pieces))
    ]


def _problem(name: str, rows: list[str], pieces: Path) -> str | None:
    row = next((line for line in rows if _is_row_of(line, name)), None)
    if row is None:
        return f"no row in {SOURCES}"
    script = SCRIPT.search(row)
    if script is None:
        return "its row names no script"
    if not (pieces / script[0]).exists():
        return f"the script {script[0]} is missing"
    return None


def _is_row_of(line: str, name: str) -> bool:
    cells = [cell.strip() for cell in line.split("|")]
    return len(cells) >= ROW_PARTS and cells[1].replace("`", "") == name

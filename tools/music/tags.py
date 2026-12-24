"""The tags of the shipped music: what a player shows about a piece.

Each fact comes from the place where it stands anyway: title, order and year
from SOURCES.md next to the files, genre, key and tempo from the tables of
docs/MUSIC_DIRECTION.md, and the scene, when the game plays the piece, from the name of
the file. render.py tags what it renders; after a change of these files the shipped
pieces get their tags again without being rendered:

    uv run python tools/music/tags.py
"""

import functools
import io
import re
from pathlib import Path
from typing import NamedTuple

from mutagen.id3 import (
    APIC,
    COMM,
    ID3,
    WCOP,
    WOAF,
    Encoding,
    Frame,
    Frames,
)
from PIL import Image

ROOT = Path(__file__).parents[2]
MUSIC = ROOT / "micropolis-presentation-client/src/main/resources/music"
SOURCES = MUSIC / "SOURCES.md"
DIRECTION = ROOT / "docs/MUSIC_DIRECTION.md"
SOURCES_COLUMNS = 7
DIRECTION_COLUMNS = 9
GAME = "Micropolis"
# a city of the modern mode, and the square of it that is the picture of the album
SCREENSHOT = ROOT / "website/src/screenshots/graphics-modern.webp"
SQUARE = (400, 0, 1232, 832)
COVER_SIZE = 600  # pixels
COVER_QUALITY = 85  # percent: under 100 KB, because each file carries it
HOMEPAGE = "https://micropolis.daniel-heid.de"
LICENCE = "https://www.gnu.org/licenses/gpl-3.0.html"
NO_WORDS = "zxx"  # ISO 639-2: no linguistic content
TIMES = {"dawn": "at dawn", "day": "by day", "dusk": "at dusk", "night": "at night"}
SCENES = {
    "start": "Start of the game",
    "disaster-fire": "Disaster: fire",
    "disaster-nature": "Disaster: flood, tornado or earthquake",
    "disaster-monster": "Disaster: monster",
    "classic-1": "Classic mode, first piece",
    "classic-2": "Classic mode, second piece",
    "classic-3": "Classic mode, third piece",
}
CITY = re.compile(rf"(?P<kind>[a-z]+)(?:-(?P<time>{'|'.join(TIMES)}))?(-2)?")
LINKS: dict[str, type[Frame]] = {"WCOP": WCOP, "WOAF": WOAF}


class Style(NamedTuple):
    """What the direction says about a piece."""

    genre: str
    key: str
    tempo: str


# The direction describes these three in sentences instead of a table.
CLASSIC = {
    "classic-1": Style("jazz: smooth jazz and fusion", "D major", "100"),
    "classic-2": Style("funk: dry funk and synth pop", "A minor", "108"),
    "classic-3": Style("lounge", "G major", "88"),
}


def of_piece(name: str) -> dict[str, str]:
    """The text of each ID3 frame of a piece; without a row in a table some miss."""
    style = _style(name)
    words = [scene(name), style.genre if style else "", f"Music of the game {GAME}"]
    found = {
        "TIT3": scene(name),
        "TPE1": GAME,
        "TPE2": GAME,
        "TCOM": GAME,
        "TALB": GAME,
        "TLAN": NO_WORDS,
        "WCOP": LICENCE,
        "WOAF": HOMEPAGE,
        "COMM": ". ".join(word[0].upper() + word[1:] for word in words if word),
    }
    if style:
        found |= {
            "TCON": style.genre.split(":")[0].title(),
            "TKEY": _short(style.key),
            "TBPM": style.tempo,
        }
    return found | _from_sources(name)


def scene(name: str) -> str:
    """When the game plays a piece: the size of the city and the time of day.

    Empty for a name that the game does not know, such as that of a signal.
    """
    found = CITY.fullmatch(name.removeprefix("season-"))
    if name in SCENES or found is None:
        return SCENES.get(name, "")
    time = TIMES[found["time"] or "day"]
    return f"{found['kind'].capitalize()} {time}{', second piece' if found[3] else ''}"


@functools.cache
def cover() -> bytes:
    """The picture of the album as JPEG."""
    with Image.open(SCREENSHOT) as screenshot:
        square = screenshot.convert("RGB").crop(SQUARE)
    picture = io.BytesIO()
    small = square.resize((COVER_SIZE, COVER_SIZE), Image.Resampling.LANCZOS)
    small.save(picture, "JPEG", quality=COVER_QUALITY, optimize=True)
    return picture.getvalue()


def write(file: Path, frames: dict[str, str]) -> None:
    """Replaces the tags of a file and leaves its sound alone."""
    found = ID3()
    for name, text in frames.items():
        found.add(_frame(name, text))
    # its type is the front cover, unless told otherwise
    found.add(APIC(mime="image/jpeg", desc="Cover", data=cover()))
    ID3().delete(file)
    # Windows reads version 2.3 only
    found.update_to_v23()
    # no spare room for later changes, because every player would download it
    found.save(file, v1=0, v2_version=3, padding=lambda _: 0)


def text_of(frame: Frame) -> str:
    """The text of a frame, a link too."""
    return str(getattr(frame, "url", frame))


def main() -> None:
    """Tags all pieces that the game ships."""
    for file in sorted(MUSIC.glob("*.mp3")):
        write(file, of_piece(file.stem))
        print(file.name)


def _frame(name: str, text: str) -> Frame:
    if name in LINKS:
        return LINKS[name](url=text)
    if name == "COMM":
        return COMM(encoding=Encoding.UTF16, lang="eng", desc="", text=text)
    return Frames[name](encoding=Encoding.UTF16, text=text)


def _from_sources(name: str) -> dict[str, str]:
    rows = _rows(SOURCES, SOURCES_COLUMNS)
    names = [row[0] for row in rows]
    if f"{name}.mp3" not in names:
        return {}
    place = names.index(f"{name}.mp3")
    _, _, title, author, *_ = rows[place]
    year = re.findall(r"\b\d{4}\b", author)[0]
    return {
        "TIT2": title,
        "TRCK": f"{place + 1}/{len(rows)}",
        "TDRC": year,
        "TCOP": f"{year} {GAME}, GPL-3.0",
    }


def _style(name: str) -> Style | None:
    styles = CLASSIC | {
        row[0]: Style(row[1], row[2], row[3].split(",")[0])
        for row in _rows(DIRECTION, DIRECTION_COLUMNS)
    }
    style = styles.get(name)
    if style and style.key == "as by day":
        return style._replace(key=styles[name.removesuffix("-night")].key)
    return style


def _short(key: str) -> str:
    """A minor becomes Am, as ID3 writes it."""
    tonic, scale = key.replace("♭", "b").replace(",", " ").split()[:2]
    return tonic + ("m" if scale == "minor" else "")


def _rows(file: Path, columns: int) -> list[list[str]]:
    """The rows of the tables whose first cell is a name in backticks."""
    lines = file.read_text(encoding="utf-8").splitlines()
    rows = [line.strip("| ").split("|") for line in lines if line.startswith("| `")]
    return [
        [cell.strip().strip("`") for cell in row] for row in rows if len(row) == columns
    ]


if __name__ == "__main__":
    main()

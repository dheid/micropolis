"""Builds the SFZ file of an instrument from the files of the libraries.

A library maps its samples in its own way: with other controllers, key switches, and
only over the keys that were recorded. So the regions that an instrument needs are
taken out of the files, with all that they inherit, and written into one flat file with
the settings that hold for every instrument of the music (orchestra.py).
"""

import itertools
import re
from collections.abc import Iterator, Mapping, Sequence
from pathlib import Path
from typing import NamedTuple

Opcodes = dict[str, str]

HEADERS = ("global", "master", "group", "region")  # each one inherits from those before
HIGHEST_KEY = HIGHEST_VALUE = 127
NOTES = {"c": 0, "d": 2, "e": 4, "f": 5, "g": 7, "a": 9, "b": 11}
NOTE = re.compile(r"([a-gA-G])([#b]?)(-?\d)")
COMMENT = re.compile(r"//[^\n]*|/\*.*?\*/", re.DOTALL)
DEFINE = re.compile(r"#define\s+(\$\w+)\s+(\S+)")
INCLUDE = re.compile(r'#include\s+"([^"]+)"')
HEADER = re.compile(r"<(\w+)>")
# a value may hold spaces, so it ends where the next opcode begins
OPCODE = re.compile(r"([\w$]+)=(.*?)(?=\s+[\w$]+=|\s*$)", re.MULTILINE)
SETTING = re.compile(r"set_(hd)?cc(\d+)")
CONTROLLER = re.compile(r"cc(\d+)")
CONDITION = re.compile(r"(lo|hi)cc(\d+)")
RESTING = {7: 100.0, 10: 64.0, 11: 127.0}  # where sfizz has controllers that are not 0
# The controllers that the music moves, because each library has its own idea of the
# usual ones. The regions that orchestra.py takes use neither.
EXPRESSION_INPUT, MODULATION_INPUT = 14, 15
MOVED = {EXPRESSION_INPUT: 127.0, MODULATION_INPUT: 0.0}
# a region plays by itself with these, not when a key is struck
OTHER_TRIGGERS = re.compile(r"on_(lo|hi)cc\d+")
LOT = {"lorand": 0, "hirand": 1}
KEYS = ("lokey", "hikey", "pitch_keycenter", "key", "sw_last", "sw_default")


class Section(NamedTuple):
    """A header and what is written below it."""

    header: str
    opcodes: Opcodes


class Source(NamedTuple):
    """The regions of a file of a library that play a part of an instrument."""

    path: str  # below the folder of the libraries; a folder if there are samples
    keys: tuple[int, int] = (0, HIGHEST_KEY)  # the keys that they play
    transpose: int = 0  # semitones that it sounds higher than the key
    changes: Mapping[str, str] = {}  # opcodes for every region
    named: str = ""  # an expression that the names of the samples match
    drum: int | None = None  # the key of the library that plays, whatever is struck
    controls: Mapping[int, int] = {}  # controllers that stand elsewhere than it says
    level: float = 0  # dB, against the other sources of the instrument
    loop: bool = False  # holds its notes longer than the samples last
    tuned: bool = False  # the samples are not in tune and samples.py corrects them
    wide: bool = False  # low and high keys may come from other sides
    silent: int = 30  # dB below its loudest place, where a sample has not begun yet
    harder: int = 0  # takes the recordings of strokes that are so much harder
    samples: Mapping[int, str] = {}  # the recorded keys, if the library maps none


def number(text: str) -> int:
    """The key of a value such as 60 or C4."""
    found = NOTE.fullmatch(text)
    if found is None:
        return int(text)
    letter, sign, octave = found.groups()
    shift = {"": 0, "#": 1, "b": -1}[sign]
    return NOTES[letter.lower()] + shift + 12 * (int(octave) + 1)


def _text(path: Path, root: Path) -> str:
    """The file with its included files, which are named from the first one."""
    text = COMMENT.sub("", path.read_text(encoding="utf-8-sig", errors="replace"))
    return INCLUDE.sub(
        lambda found: "\n" + _text(root / found[1].replace("\\", "/"), root) + "\n",
        text,
    )


def _defined(text: str) -> str:
    """The text with the values of its variables, the longest names first."""
    lines, values = [], dict[str, str]()
    for line in text.splitlines():
        values |= dict(DEFINE.findall(line))
        filled = DEFINE.sub("", line)
        for name in sorted(values, key=len, reverse=True):
            filled = filled.replace(name, values[name])
        lines.append(filled)
    return "\n".join(lines)


def sections(path: Path) -> Iterator[Section]:
    """The headers of a file in their order."""
    parts = HEADER.split(_defined(_text(path, path.parent)))
    for header, body in zip(parts[1::2], parts[2::2], strict=True):
        yield Section(header, dict(OPCODE.findall(body)))


def regions(path: Path) -> Iterator[Opcodes]:
    """The regions of a file with all they inherit, and the full path of the sample."""
    inherited: dict[str, Opcodes] = {header: {} for header in HEADERS}
    folder = ""
    for header, opcodes in sections(path):
        if header == "control":
            folder = opcodes.get("default_path", folder)
        if header not in HEADERS:
            continue
        inherited[header] = opcodes
        for lower in HEADERS[HEADERS.index(header) + 1 :]:
            inherited[lower] = {}
        if header == "region":
            region = {
                name: value.strip()
                for part in inherited.values()
                for name, value in part.items()
            }
            yield _located(region, path.parent, folder)


def _located(region: Opcodes, home: Path, folder: str) -> Opcodes:
    sample = region.get("sample", "")
    if sample and not sample.startswith("*"):
        region["sample"] = str(home / (folder + sample).replace("\\", "/"))
    for name in KEYS:
        if name in region:
            region[name] = str(number(region[name]))
    if "key" in region:
        key = region.pop("key")
        region = {"lokey": key, "hikey": key, "pitch_keycenter": key} | region
    return region


def settings(path: Path) -> dict[int, float]:
    """Where the controllers of a file stand at the beginning."""
    if not path.is_file():
        return {}
    return {
        # the values of the finer ones go from 0 to 1
        int(found[2]): float(value) * (HIGHEST_VALUE if found[1] else 1)
        for header, opcodes in sections(path)
        if header == "control"
        for name, value in opcodes.items()
        if (found := SETTING.fullmatch(name))
    }


def _standing(source: Source, folder: Path) -> dict[int, float]:
    return RESTING | settings(folder / source.path) | dict(source.controls) | MOVED


def _is_on(region: Opcodes, standing: Mapping[int, float]) -> bool:
    """Whether a region plays while the controllers stand where they do."""
    for name, value in region.items():
        if found := CONDITION.fullmatch(name):
            now = standing.get(int(found[2]), 0)
            limit = float(value)
            if now < limit if found[1] == "lo" else now > limit:
                return False
    return True


def curves(path: Path) -> list[Opcodes]:
    """The curves that the regions of a file refer to."""
    if not path.is_file():
        return []
    return [opcodes for header, opcodes in sections(path) if header == "curve"]


def _recorded(source: Source, folder: Path) -> Iterator[Opcodes]:
    """The regions of the file, or one for each sample up to the next ones."""
    if not source.samples:
        yield from regions(folder / source.path)
        return
    keys = sorted(source.samples)
    lows = [0, *((low + high) // 2 + 1 for low, high in itertools.pairwise(keys))]
    highs = [*(low - 1 for low in lows[1:]), HIGHEST_KEY]
    for key, low, high in zip(keys, lows, highs, strict=True):
        name = source.samples[key]
        yield {
            "sample": name
            if name.startswith("*")
            else f"{folder / source.path / name}",
            "lokey": str(low),
            "hikey": str(high),
            "pitch_keycenter": str(key),
        }


def _low(region: Opcodes) -> int:
    return int(region.get("lokey", 0))


def _high(region: Opcodes) -> int:
    return int(region.get("hikey", HIGHEST_KEY))


def chosen(source: Source, folder: Path) -> list[Opcodes]:
    """The regions of a source over the keys it plays, with its changes."""
    standing = _standing(source, folder)
    found = [
        {name: value for name, value in region.items() if not CONDITION.match(name)}
        for region in _recorded(source, folder)
        if re.search(source.named, region["sample"].rpartition("/")[2])
        and region["sample"] != "*silence"  # only there to end other sounds
        and region.get("trigger", "attack") == "attack"
        and not any(map(OTHER_TRIGGERS.match, region))
        and _high(region) >= 0
        and _is_on(region, standing)
    ]
    if source.drum is not None:
        found = [
            region for region in found if _low(region) <= source.drum <= _high(region)
        ]
        found = [_everywhere(region, source.drum) for region in found]
    if not found:
        message = f"{source.path} has no region for this instrument"
        raise ValueError(message)
    return [
        region
        for original in _stretched(found)
        if (region := _placed(original, source)) is not None
    ]


def _everywhere(region: Opcodes, struck: int) -> Opcodes:
    """The region on all keys, as it sounds when one of them is struck."""
    shift = struck - int(region.get("pitch_keycenter", 60))
    track = float(region.get("pitch_keytrack", 100))
    tune = float(region.get("tune", 0)) + shift * track
    return region | {
        "pitch_keytrack": "0",
        "tune": f"{tune:g}",
        "lokey": "0",
        "hikey": str(HIGHEST_KEY),
    }


def _stretched(found: Sequence[Opcodes]) -> list[Opcodes]:
    """The lowest and the highest samples play what lies beyond them, too."""
    lowest, highest = min(map(_low, found)), max(map(_high, found))
    return [
        region
        | ({"lokey": "0"} if _low(region) == lowest else {})
        | ({"hikey": str(HIGHEST_KEY)} if _high(region) == highest else {})
        for region in found
    ]


def _in_turn(region: Opcodes) -> Opcodes:
    """The recordings that are drawn by lot take turns, so that every take is alike."""
    low, high = (float(region.get(name, end)) for name, end in LOT.items())
    if high - low >= 1:
        return region
    count = round(1 / (high - low))
    turns = {"seq_length": str(count), "seq_position": str(round(low * count) + 1)}
    return {name: value for name, value in region.items() if name not in LOT} | turns


def _softened(region: Opcodes, harder: int) -> Opcodes:
    """The region for softer strokes than it was recorded with."""
    ends = {"lovel": 0, "hivel": HIGHEST_VALUE}
    return region | {
        name: str(int(region[name]) - harder)
        for name, end in ends.items()
        if name in region and int(region[name]) != end
    }


def _placed(region: Opcodes, source: Source) -> Opcodes | None:
    """A region on the keys that the source plays, or nothing if it plays none."""
    low = max(source.keys[0], _low(region) - source.transpose)
    high = min(source.keys[1], _high(region) - source.transpose)
    region = _softened(region, source.harder)
    if low > high or int(region.get("hivel", HIGHEST_VALUE)) < 1:
        return None
    return _in_turn(region) | {
        "lokey": str(low),
        "hikey": str(high),
        "pitch_keycenter": str(
            int(region.get("pitch_keycenter", 60)) - source.transpose
        ),
    }


def flat(regions_of: Sequence[tuple[Source, Sequence[Opcodes]]], folder: Path) -> str:
    """The text of a file with these regions and what they need from their files."""
    lines, standing = ["<control>"], dict[int, float]()
    for source, found in regions_of:
        needed = {
            int(number)
            for region in found
            for name in region
            for number in CONTROLLER.findall(name)
        }
        stands = _standing(source, folder)
        for number in sorted(needed):
            value = stands.get(number, 0)
            if standing.setdefault(number, value) != value:
                message = f"{source.path} needs controller {number} elsewhere"
                raise ValueError(message)
    lines += [
        f"set_cc{number}={value:g}" for number, value in standing.items() if value
    ]
    known = list[Opcodes]()
    for path in dict.fromkeys(source.path for source, _ in regions_of):
        for curve in curves(folder / path):
            if curve not in known:
                known.append(curve)
                lines += ["<curve>", *_lines(curve)]
    for _, found in regions_of:
        for region in found:
            # the sample comes last, because its name may hold spaces
            ordered = {
                name: value for name, value in region.items() if name != "sample"
            }
            lines += ["<region>", *_lines(ordered), f"sample={region['sample']}"]
    return "\n".join(lines) + "\n"


def _lines(opcodes: Opcodes) -> list[str]:
    return [f"{name}={value}" for name, value in opcodes.items()]

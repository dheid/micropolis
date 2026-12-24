# The Python scripts

The scripts in [`tools/`](../tools) draw pictures ([DRAWING.md](DRAWING.md), [ART_DIRECTION.md](ART_DIRECTION.md)),
compose music ([MUSIC.md](MUSIC.md)) and make sound effects ([SOUNDS.md](SOUNDS.md)). Gradle neither reads nor runs them; CI checks them in the job `Python`
([`python.yml`](../.github/workflows/python.yml)).

## Commands

They need [uv](https://docs.astral.sh/uv/), which installs the Python (3.12 or newer) and the packages that
[`uv.lock`](../uv.lock) pins.

```bash
uv run ruff check              # lint (--fix corrects what it can)
uv run ruff format             # format (CI runs it with --check)
uv run mypy                    # types, strict
uv run pytest                  # tests with branch coverage, at least 90 %; numba compiles nothing in them
uv run pytest --no-cov tools/tests/test_sounds_bodies.py   # only the tests of what you change, in seconds
.claude/scripts/python-check.sh   # all four side by side, the tests in up to six processes; prints only failures
uv run python tools/draw_buildings.py --check   # run a script
```

After a change of the packages in [`pyproject.toml`](../pyproject.toml) run `uv lock` and commit `uv.lock`.

## Rules

The settings are in `pyproject.toml`: the rules of ruff that are usual for Python projects, with Google docstrings and
lines of 88 characters, and mypy in strict mode. A finding is fixed, not silenced ([AGENTS.md](../AGENTS.md) 5.3b); a
`noqa` names its reason in the line above. The code rules of AGENTS.md hold here too: test first, one assertion per
test, no magic numbers.

The only rules that are off: `ISC001` (the formatter's own counterpart), and in the tests `S101` (pytest asserts with
`assert`), `D103` (the name of a test describes it) and `PLR2004` (expected values are the point of a test).

## Write it right at once

The checks and what they want, so that the first run is green. The rules at the top of each list caused most of the
findings of agents so far (counted in their logs on 2026-12-23: 534 of ruff, 94 of mypy).

|     Check     |                                                What it wants                                                 |
|---------------|--------------------------------------------------------------------------------------------------------------|
| `ruff check`  | the lint rules below                                                                                         |
| `ruff format` | the layout: let it write (`uv run ruff format <file>`), never by hand                                        |
| `mypy`        | strict: every function is typed, no untyped call, no `Any` that slips out                                    |
| `pytest`      | all tests green, 90 % branch coverage over all scripts, no warning (each one is an error), no unknown marker |

**After writing a file** run `uv run ruff check --fix <file>; uv run ruff format <file>; uv run mypy`. It takes seconds and
fixes imports, quotes, blank lines and simplifications by itself. While you work, run only the test files of what you
change, with `--no-cov`. `python-check.sh` runs once before the commit and again only after a fix, because it runs the tests of all
scripts: one agent ran it eleven times and waited 15 minutes for it.

**Docstrings** (`D205`, `D103`, `D102`, `D101`, `D107`, `D415`): every module, public class, method and function in `tools/`
has one, tests need none. One sentence on the first line that ends with a period; if there is more, a blank line follows.
A sentence that does not fit into the line is too long: shorten it, do not wrap it. A name with a leading underscore needs
no docstring.

**Lines have at most 88 characters** (`E501`), comments and docstrings too; the formatter wraps code, but no text.

**Types** (`ANN001`, `ANN201`, mypy `no-untyped-def`): all parameters and the result, `-> None` too, and in tests and
their fixtures as well.

- Generics name their content: `list[int]`, `dict[str, float]`, `npt.NDArray[np.float64]` (`type-arg`). An empty
  collection says what it will hold: `bars: list[int] = []` (`var-annotated`).
- No `Any` as a type (`ANN401`). A result of numpy is `Any` for mypy: `return np.asarray(...)` or `return float(...)`
  (`no-any-return`).
- What may be `None` is checked before its use, above all `re.search()` (`union-attr`).
- A variable keeps its type: `total = 0.0`, if floats are added (`assignment`).
- Names used only in annotations are imported too (`F821`), from `collections.abc`, not from `typing`.

**Numbers with a meaning are constants** (`PLR2004`): any number but 0 and 1 in a comparison gets a name at the top of the module,
with its unit as comment.

**Functions stay small**: at most 5 parameters (`PLR0913`), complexity 10 (`C901`), 12 branches (`PLR0912`), 50 statements
(`PLR0915`). Group parameters in a `NamedTuple` instead of adding a sixth, and extract a function instead of a comment
above a block.

**Smaller ones**

- A boolean parameter is keyword-only: `def render(name: str, *, tracks: bool = False)` (`FBT001`, `FBT002`).
- `zip(a, b, strict=True)` (`B905`), and `itertools.pairwise(a)` for neighbors (`RUF007`).
- The text of an exception goes into a variable first: `message = f"no {label}"`, then `raise ValueError(message)`
  (`EM101`, `EM102`, `TRY003`).
- No unused parameter (`ARG001`): in a fake it begins with an underscore, and a fixture that a test needs but does not use is
  named with `@pytest.mark.usefixtures("fake")`.
- A loop does not assign to its own variable (`PLW2901`); no mutable default (`B006`) and no mutable class attribute
  (`RUF012`).
- `[*notes, last]` instead of `notes + [last]` (`RUF005`); files through `pathlib` (`PTH`); no `print` left from
  debugging and no commented-out code (`ERA001`).
- The music scripts start other programs only through [`programs.py`](../tools/music/programs.py) (`S603`); random numbers come from
  `np.random.default_rng(seed)` or a seeded generator (`S311`).

A temporary script belongs into the scratch folder, not into `tools/`, because the checks read every script there. This is how a
script looks that passes all of them:

```python
"""Finds the loudest of some sounds."""

import argparse
from typing import NamedTuple

import numpy as np
import numpy.typing as npt

QUIET = -60.0  # dBFS, nobody hears less

Audio = npt.NDArray[np.float64]


class Found(NamedTuple):
    """A sound and its level."""

    name: str
    level: float  # dBFS


def loudest(sounds: dict[str, Audio], *, audible: bool = False) -> Found:
    """The loudest sound.

    With audible it raises a ValueError if nobody hears it.
    """
    levels = [Found(name, _level(sound)) for name, sound in sounds.items()]
    found = max(levels, key=lambda each: each.level)
    if audible and found.level < QUIET:
        message = f"{found.name} is silent"
        raise ValueError(message)
    return found


def _level(sound: Audio) -> float:
    return float(10 * np.log10((sound**2).mean() + 1e-20))


def main() -> int:
    """Prints the loudest of two examples."""
    argparse.ArgumentParser(description=__doc__).parse_args()
    print(loudest({"low": np.full(9, 0.1), "high": np.full(9, 0.5)}))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
```

## Adding

- **A script**: in `tools/`, `tools/music/` or `tools/sounds/`, typed, with a `main()` that returns the exit status.
- **A test**: in [`tools/tests/`](../tools/tests). Tests start no other program and write only into `tmp_path`: the
  music scripts start programs through [`programs.py`](../tools/music/programs.py), which the fixture `fake` replaces,
  and `draw_modern.py` through `run_pxl`. Do not compare with the committed pictures, because a change of only Java or
  pictures runs no Python test.
- **A library without types**: a stub of the used parts in [`tools/typings/`](../tools/typings).
- **A piece of music**: its script in `tools/music/pieces/`. When it is approved, add its line to
  [`approved_pieces.txt`](../tools/tests/approved_pieces.txt); the failing test prints it. From then on a change of its
  MIDI messages fails the test, so change the line only together with a new approval.


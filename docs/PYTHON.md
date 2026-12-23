# The Python scripts

The scripts in [`tools/`](../tools) draw pictures ([DRAWING.md](DRAWING.md), [ART_DIRECTION.md](ART_DIRECTION.md)) and
compose music ([MUSIC.md](MUSIC.md)). Gradle neither reads nor runs them; CI checks them in the job `Python`
([`python.yml`](../.github/workflows/python.yml)).

## Commands

They need [uv](https://docs.astral.sh/uv/), which installs the Python (3.12 or newer) and the packages that
[`uv.lock`](../uv.lock) pins.

```bash
uv run ruff check              # lint (--fix corrects what it can)
uv run ruff format             # format (CI runs it with --check)
uv run mypy                    # types, strict
uv run pytest                  # tests with branch coverage, at least 90 %
.claude/scripts/python-check.sh   # all four side by side, prints only failures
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

## Adding

- **A script**: in `tools/` or `tools/music/`, typed, with a `main()` that returns the exit status.
- **A test**: in [`tools/tests/`](../tools/tests). Tests start no other program and write only into `tmp_path`: the
  music scripts start programs through [`programs.py`](../tools/music/programs.py), which the fixture `fake` replaces,
  and `draw_modern.py` through `run_pxl`. Do not compare with the committed pictures, because a change of only Java or
  pictures runs no Python test.
- **A library without types**: a stub of the used parts in [`tools/typings/`](../tools/typings).
- **A piece of music**: its script in `tools/music/pieces/`. When it is approved, add its line to
  [`approved_pieces.txt`](../tools/tests/approved_pieces.txt); the failing test prints it. From then on a change of its
  MIDI messages fails the test, so change the line only together with a new approval.


"""Makes the sound files from their scripts and checks them.

uv run python tools/sounds/render.py demo     # the sounds of a script, or one sound
uv run python tools/sounds/render.py --audition demo
uv run python tools/sounds/render.py --check  # the shipped files are up to date

The files are written to tools/sounds/out/, which git ignores: a sound is shipped only
after the maintainer has heard and approved it. docs/SOUNDS.md explains the rest.
"""

import argparse
import sys
import tempfile
from collections.abc import Sequence
from pathlib import Path
from typing import NamedTuple

# run as a script, the imports need tools/ and tools/music/ before tools/sounds/, whose
# synth.py would else hide the one of the music
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "music"))
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import numpy as np

import measure
from sounds import audition, checks, files, finish, registry, sources
from sounds.families import AMBIENCE, Effect
from sounds.synth import Audio

HERE = Path(__file__).resolve().parent
OUT = HERE / "out"
# the folder of the resources from which the game plays the modern sounds
SHIPPED = HERE.parents[1] / "micropolis-sounds/src/main/resources/sounds/modern"
FORMATS = (".wav", ".mp3")
TAIL = -70  # dB below the peak, what is quieter at the end is cut off
FADE_IN = 0.001  # seconds, so that no sound starts with a step
FADE_OUT = 0.005  # seconds, nor ends with one at the cut


class Take(NamedTuple):
    """A sound that was made."""

    path: Path
    heard: Audio  # as the game plays it
    measured: checks.Measured
    problems: list[str]


def stem(effect: Effect, variant: int) -> str:
    """The name of a file of a sound, without its ending."""
    return f"{effect.name}-{variant}" if effect.variants > 1 else effect.name


def build(effect: Effect, variant: int, folder: Path) -> Take:
    """Makes one file and measures it."""
    loop = effect.family.loop
    made = effect.make(variant)
    # a loop is finished between copies of itself, so that its seam stays as it is
    audio = finish.to_file_rate(np.concatenate([made] * 3) if loop else made)
    if not loop:
        audio = _trimmed(audio)
    audio = files.leveled(audio, effect.family.loudness)
    if loop:
        third = len(audio) // 3
        audio = audio[third : 2 * third]
    else:
        audio = _faded(audio)
    target = folder / effect.family.folder
    path = files.write(audio, target, stem(effect, variant), loop=loop)
    channels = 2 if path.suffix == ".mp3" else audio.ndim
    heard = files.heard(path, channels, loop=loop)
    measured = checks.measure(heard, measure.momentary(path), path, loop=loop)
    problems = checks.failures(measured, effect.family, muffled=effect.muffled)
    return Take(path, heard, measured, list(problems))


def _trimmed(audio: Audio) -> Audio:
    """Without the silence at the end, which would only make the file larger."""
    size = np.abs(audio) if audio.ndim == 1 else np.abs(audio).max(axis=1)
    heard = np.flatnonzero(size > size.max() * 10 ** (TAIL / 20))
    return audio[: heard[-1] + 1 if len(heard) else len(audio)]


def _faded(audio: Audio) -> Audio:
    """With a short rise at the start and a fall at the end."""
    found = audio.copy()
    # the end rises from silence too, seen backwards
    for part, seconds in ((found, FADE_IN), (found[::-1], FADE_OUT)):
        size = min(round(seconds * measure.RATE), len(found))
        ramp = np.linspace(0, 1, size)
        part[:size] *= ramp if audio.ndim == 1 else ramp[:, None]
    return found


def render(effects: Sequence[Effect]) -> bool:
    """Makes the sounds into OUT and returns whether all of them passed."""
    passed = [_render(effect) for effect in effects]
    return _report_set() and all(passed)


def _render(effect: Effect) -> bool:
    takes: dict[str, tuple[Audio, float]] = {}
    problems: list[str] = []
    for variant in range(1, effect.variants + 1):
        take = build(effect, variant, OUT)
        found = take.measured
        print(
            f"{take.path}\n  {found.seconds:.2f} s, {found.loudness} LUFS, true peak "
            f"{found.peak} dBTP, {found.size / 1000:.0f} KB"
        )
        takes[stem(effect, variant)] = take.heard, found.loudness
        problems += [f"{take.path.name}: {problem}" for problem in take.problems]
    if effect.variants > 1:
        problems += checks.variant_failures(takes)
    for problem in problems:
        print(f"  FAILED: {problem}")
    return not problems


def _report_set() -> bool:
    """The size of all files of the modern set, shipped or not yet."""
    sizes = {
        path.relative_to(folder): path.stat().st_size
        for folder in (SHIPPED, OUT)
        for path in _sound_files(folder)
        if not path.name.startswith("audition-")
    }
    total = sum(sizes.values())
    print(
        f"the modern set: {len(sizes)} files, {total / 1e6:.1f} MB of "
        f"{checks.MOST_SET / 1e6:.0f} MB"
    )
    problems = list(checks.set_failures(total))
    for problem in problems:
        print(f"  FAILED: {problem}")
    return not problems


def _sound_files(folder: Path) -> list[Path]:
    """The files of the set, not those of a listening round in a folder of its own."""
    return sorted(
        path
        for below in (folder, folder / AMBIENCE.folder)
        for path in below.glob("*")
        if path.suffix in FORMATS
    )


def check_shipped() -> bool:
    """Makes every shipped file again and returns whether all of them are the same."""
    shipped = _sound_files(SHIPPED)
    if not shipped:
        print(f"nothing is shipped yet in {SHIPPED}")
        return True
    passed = [_check(path) for path in shipped]
    return _report_set() and all(passed)


def _check(shipped: Path) -> bool:
    name = shipped.relative_to(SHIPPED).as_posix()
    found = sources.source(SHIPPED, name, HERE)
    problems = [found] if isinstance(found, str) else _differences(shipped, found)
    for problem in problems:
        print(f"  FAILED: {name}: {problem}")
    if not problems:
        print(f"{name}: as its script makes it")
    return not problems


def _differences(shipped: Path, source: sources.Source) -> list[str]:
    with tempfile.TemporaryDirectory() as folder:
        take = build(source.effect, source.variant, Path(folder))
        if take.path.suffix != shipped.suffix:
            return [f"its script makes a {take.path.suffix} file"]
        loop = source.effect.family.loop
        old, new = (files.heard(path, 2, loop=loop) for path in (shipped, take.path))
    return [*take.problems, *checks.difference_failures(old, new)]


def _audition(name: str) -> bool:
    effects = registry.select([name])
    takes = {
        effect.name: [
            build(effect, variant, OUT).heard
            for variant in range(1, effect.variants + 1)
        ]
        for effect in effects
    }
    problems = audition.write(effects, takes, OUT, name)
    for problem in problems:
        print(f"  FAILED: {problem}")
    return not problems


def main(arguments: Sequence[str] | None = None) -> int:
    """Runs the command line and returns the exit status."""
    parser = argparse.ArgumentParser(
        description="Makes and checks sound effects in tools/sounds/out/."
    )
    what = parser.add_mutually_exclusive_group(required=True)
    what.add_argument("names", nargs="*", default=[], help="scripts or sounds")
    what.add_argument("--audition", metavar="SCRIPT", help="one file to listen to")
    what.add_argument(
        "--check", action="store_true", help="make the shipped files again and compare"
    )
    wanted = parser.parse_args(arguments)
    if wanted.check:
        passed = check_shipped()
    elif wanted.audition:
        passed = _audition(wanted.audition)
    else:
        passed = render(registry.select(wanted.names))
    return int(not passed)


if __name__ == "__main__":
    sys.exit(main())

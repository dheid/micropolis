"""The place where the music scripts start other programs.

The tests put fakes there.
"""

import shutil
import subprocess
from collections.abc import Sequence
from pathlib import Path

SOUNDFONT_NAME = "FluidR3_GM.sf2"
SOUNDFONT_FOLDERS = (
    Path("/usr/share/sounds/sf2"),  # the package of Debian and Ubuntu
    # the sound banks of a user on macOS, whose /usr/share nobody can write to
    Path.home() / "Library/Audio/Sounds/Banks",
)
SHOWN = 2000  # characters of each output of a failed program


def find_soundfont(folders: Sequence[Path]) -> Path:
    """The soundfont in the first folder that has it, otherwise its usual place."""
    places = [folder / SOUNDFONT_NAME for folder in folders]
    return next((place for place in places if place.is_file()), places[0])


SOUNDFONT = find_soundfont(SOUNDFONT_FOLDERS)


def run(*command: object, timeout: float = 120) -> subprocess.CompletedProcess[bytes]:
    """Runs a program of the PATH and returns what it printed; fails with its output."""
    name, *arguments = (str(word) for word in command)
    program = shutil.which(name)
    if program is None:
        message = f"{name} is not installed, see docs/MUSIC.md"
        raise SystemExit(message)
    # the words come from these scripts and their command line, and no shell reads them
    result = subprocess.run(  # noqa: S603
        [program, *arguments], capture_output=True, timeout=timeout, check=False
    )
    if result.returncode:
        output = result.stdout[-SHOWN:] + result.stderr[-SHOWN:]
        message = f"{name} failed:\n{output.decode(errors='replace')}"
        raise SystemExit(message)
    return result


def output(*command: object, timeout: float = 120) -> str:
    """The same, returning both outputs as text."""
    result = run(*command, timeout=timeout)
    return (result.stdout + result.stderr).decode(errors="replace")

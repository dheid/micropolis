"""The families of sounds and what a sound of one of them has to keep to.

docs/SOUND_DIRECTION.md decides the values and gives the reasons; a test compares the
two. The loudness is that of the loudest 400 ms in the file, beside music at -17 LUFS.
The pacing is that of SoundFamily of the game, except for the musical signals, which
the game spaces by their length (MusicalSignals).
"""

from collections.abc import Callable
from typing import NamedTuple

from sounds.synth import Audio


class Family(NamedTuple):
    """Sounds with the same limits."""

    name: str
    loudness: float  # LUFS
    longest: float  # seconds
    pacing: float  # seconds until the game plays the same sound again
    shortest: float = 0  # seconds
    loop: bool = False  # played over and over, without a gap
    mono: bool = False  # it comes from one place, to which the game may move it
    swells: bool = False  # it comes nearer slowly, instead of answering the hand
    folder: str = ""  # of its files below that of the set


BUILDING = Family("building", loudness=-20, longest=1.5, pacing=0.06, mono=True)
TICK = Family("tick", loudness=-34, longest=0.06, pacing=0.06, mono=True)
REWARD = Family("reward", loudness=-20, longest=0.8, pacing=0.15, mono=True)
INTERFACE = Family("interface", loudness=-28, longest=0.15, pacing=0.1, mono=True)
NEWS = Family("news", loudness=-18, longest=3, pacing=2)
WARNING = Family("warning", loudness=-18, longest=1.5, pacing=2)
# not again while it is heard, because the music gives way to it
MUSICAL = Family("musical", loudness=-17, longest=5.5, pacing=5.5)
DISASTER = Family("disaster", loudness=-14, longest=4, pacing=0.25)
CROWD = Family("crowd", loudness=-20, longest=3, pacing=1)
VOICES = Family("voices", loudness=-20, longest=2, pacing=1, mono=True)
AMBIENCE = Family(
    "ambience",
    loudness=-32,
    longest=40,
    pacing=0.5,
    shortest=20,
    loop=True,
    folder="ambience",
)
SCENERY = Family(
    "scenery",
    loudness=-32,
    longest=6,
    pacing=0.5,
    mono=True,
    swells=True,
    folder="ambience",
)


class Effect(NamedTuple):
    """A sound of the game and the function that makes it from a seed."""

    name: str  # of the file
    family: Family
    make: Callable[[int], Audio]  # at synth.RATE, mono or one column for each ear
    variants: int = 1  # files that take turns, made from the seeds 1, 2 ...
    replaces: str | None = None  # the classic sound, a file name of the game
    often: bool = False  # heard at work with a tool, again and again
    # so far away that nothing above 11.5 kHz arrives; only for what is never heard near
    muffled: bool = False

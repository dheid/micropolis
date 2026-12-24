"""The families of sounds and what a sound of one of them has to keep to.

The loudness is that of the loudest 400 ms, beside music at -17 LUFS, and is a proposal
(#1260) until docs/SOUND_DIRECTION.md decides; so are the lengths. The pacing is that
of SoundFamily of the game.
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


BUILDING = Family("building", loudness=-20, longest=1.5, pacing=0.06)
INTERFACE = Family("interface", loudness=-28, longest=0.5, pacing=0.1)
NEWS = Family("news", loudness=-18, longest=2.5, pacing=2)
WARNING = Family("warning", loudness=-18, longest=3, pacing=2)
DISASTER = Family("disaster", loudness=-14, longest=6, pacing=0.25)
CROWD = Family("crowd", loudness=-20, longest=5, pacing=1)
VOICES = Family("voices", loudness=-20, longest=4, pacing=1)
AMBIENCE = Family(
    "ambience", loudness=-32, longest=40, pacing=0.5, shortest=5, loop=True
)


class Effect(NamedTuple):
    """A sound of the game and the function that makes it from a seed."""

    name: str  # of the file
    family: Family
    make: Callable[[int], Audio]  # at synth.RATE, mono or one column for each ear
    variants: int = 1  # files that take turns, made from the seeds 1, 2 ...
    replaces: str | None = None  # the classic sound, a file name of the game
    often: bool = False  # as often as a tool that is dragged

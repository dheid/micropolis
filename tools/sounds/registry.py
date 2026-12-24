"""All sounds: each script in effects/ names its own in SOUNDS."""

import importlib
from collections.abc import Mapping, Sequence
from pathlib import Path

from sounds.families import Effect

EFFECTS = Path(__file__).resolve().parent / "effects"


def scripts() -> Mapping[str, Sequence[Effect]]:
    """The sounds of each script, by its name."""
    return {
        path.stem: importlib.import_module(f"sounds.effects.{path.stem}").SOUNDS
        for path in sorted(EFFECTS.glob("*.py"))
    }


def select(names: Sequence[str]) -> list[Effect]:
    """The sounds of the named scripts and the named sounds, each one once."""
    found = scripts()
    every = unique(found)
    chosen: dict[str, Effect] = {}
    for name in names:
        if name in found:
            chosen |= {effect.name: effect for effect in found[name]}
        elif name in every:
            chosen[name] = every[name]
        else:
            message = f"there is no script and no sound '{name}'"
            raise SystemExit(message)
    return list(chosen.values())


def unique(found: Mapping[str, Sequence[Effect]]) -> dict[str, Effect]:
    """The sounds by their names, of which each may exist once."""
    every: dict[str, Effect] = {}
    for effect in (effect for sounds in found.values() for effect in sounds):
        if effect.name in every:
            message = f"two sounds are called {effect.name}"
            raise SystemExit(message)
        every[effect.name] = effect
    return every

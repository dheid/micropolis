"""Second concepts of sounds for a listening round; the one not chosen is deleted.

The crowd with kazoos: the same gestures of the same citizens, but hummed, so that no
mouth is heard and nobody can take it for a real voice.
"""

from sounds import people
from sounds.effects import crowd
from sounds.families import CROWD, Effect
from sounds.synth import Audio


def cheered(seed: int) -> Audio:
    """The village cheers on kazoos."""
    return crowd.cheered(seed, people.hummed)


def grumbled(seed: int) -> Audio:
    """The village grumbles into its kazoos."""
    return crowd.grumbled(seed, people.hummed)


def booed(seed: int) -> Audio:
    """The village boos on kazoos."""
    return crowd.booed(seed, people.hummed)


def city_cheered(seed: int) -> Audio:
    """The metropolis cheers on kazoos."""
    return crowd.city_cheered(seed, people.hummed)


def city_grumbled(seed: int) -> Audio:
    """The metropolis grumbles into its kazoos."""
    return crowd.city_grumbled(seed, people.hummed)


def city_booed(seed: int) -> Audio:
    """The metropolis boos on kazoos."""
    return crowd.city_booed(seed, people.hummed)


SOUNDS = (
    Effect("crowd-cheer-small-b", CROWD, cheered),
    Effect("crowd-grumble-small-b", CROWD, grumbled),
    Effect("crowd-boo-small-b", CROWD, booed),
    Effect("crowd-cheer-large-b", CROWD, city_cheered),
    Effect("crowd-grumble-large-b", CROWD, city_grumbled),
    Effect("crowd-boo-large-b", CROWD, city_booed),
)

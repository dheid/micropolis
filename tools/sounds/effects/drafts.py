"""Second concepts for listening round 2b, to be deleted once one of two is chosen."""

import numpy as np

from sounds import bodies, finish, synth
from sounds.effects import budget
from sounds.families import NEWS, Effect
from sounds.synth import RATE, Audio, Layer

# the abacus: seconds and MIDI of its beads, G A B D and back again down to E
BEADS_IN = ((0.06, 67), (0.19, 69), (0.29, 71), (0.5, 74))
BEADS_OUT = ((0.06, 71), (0.25, 69), (0.47, 67), (0.78, 64))
BEAD = bodies.WOOD._replace(loss=0.035, leak=9)
BEADS_LAST = 1.2  # seconds


def beads_in(seed: int) -> Audio:
    """The beads of an abacus are pushed together, four notes up."""
    return _abacus(BEADS_IN, bodies.STICK, seed)


def beads_out(seed: int) -> Audio:
    """The beads go back one by one, down to the last one, which is alone."""
    return _abacus(BEADS_OUT, bodies.Beater(0.0012, 0.12), seed)


def _abacus(
    beads: tuple[tuple[float, int], ...], beater: bodies.Beater, seed: int
) -> Audio:
    """Each bead runs along its wire and knocks on the one before."""
    layers = []
    for number, (start, pitch) in enumerate(beads):
        hertz = budget.hertz(pitch)
        bead = bodies.struck(BEAD, hertz, 0.4, seed + number, beater)
        neighbour = bodies.struck(BEAD, 2 * hertz, 0.15, seed + 9, beater)
        run = synth.grains(0.06, seed + number, synth.Grain(700, 1500, 7000, 0.0012))
        layers += [
            Layer(synth.normalized(run), start - 0.06, -20),
            Layer(bead, start),
            Layer(neighbour, start + 0.016, -10),
        ]
    mix = finish.in_room(synth.layered(*layers), 0.2)[: round(BEADS_LAST * RATE)]
    points = (0, 1), (BEADS_LAST - 0.2, 1), (BEADS_LAST, 0)
    return np.asarray(mix * synth.envelope(BEADS_LAST, *points)[: len(mix)])


SOUNDS = (
    Effect("budget-surplus-b", NEWS, beads_in),
    Effect("budget-deficit-b", NEWS, beads_out),
)

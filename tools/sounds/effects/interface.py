"""The interface: keys and switches of a well made toy, of wood and tin."""

from sounds import bodies, synth
from sounds.families import INTERFACE, Effect
from sounds.synth import Audio, Layer

# a key that is held in its case cannot ring
KEY = bodies.WOOD._replace(loss=0.1, leak=45)
G5, D6 = 783.99, 1174.66  # Hz, of the leitmotif
HARD = bodies.Beater(0.0002, 0.5)
# seconds until the key comes back, how hard it lands and how much its tin is heard
TOUCHES = ((0.024, -7, -13), (0.029, -10, -9), (0.02, -5, -17))


def click(seed: int) -> Audio:
    """A wooden key is pressed and comes back, above it a little tin."""
    back, landing, tin = TOUCHES[(seed - 1) % len(TOUCHES)]
    return synth.layered(
        Layer(bodies.struck(KEY, G5, 0.05, seed, HARD)),
        Layer(bodies.struck(bodies.TIN, 2 * G5, 0.05, seed + 10), level=tin),
        Layer(bodies.struck(KEY, D6, 0.04, seed + 20, HARD), start=back, level=landing),
    )


SOUNDS = (Effect("ui-click", INTERFACE, click, variants=3),)

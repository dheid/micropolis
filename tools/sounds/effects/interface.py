"""The interface: keys and switches of a well made toy, of wood and tin."""

from sounds import bodies, synth
from sounds.families import INTERFACE, Effect
from sounds.synth import Audio, Layer

# a key that is held in its case cannot ring
KEY = bodies.WOOD._replace(loss=0.1, leak=45)
BAR = bodies.WOOD._replace(leak=14)  # the bar of a toy xylophone
BLOCK = bodies.WOOD._replace(loss=0.08, leak=20)
SPRING = bodies.TIN._replace(loss=0.03, leak=60)
D4, G5, D6 = 293.66, 783.99, 1174.66  # Hz, of the leitmotif
HARD = bodies.Beater(0.0002, 0.5)
SOFT = bodies.Beater(0.001, 0.2)
# seconds until the key comes back, how hard it lands and how much its tin is heard
SNAP = 0.006  # seconds until the lever lands
LEVERS = ((587.33, -5), (659.26, -9), (523.25, -3))  # Hz and how much its tin is heard
STEP = 0.055  # seconds between the two keys of a dialog
FADE = 0.012  # seconds in which the first one makes room for the second
LONGEST = 0.145  # seconds of both together
TONGUE = -9  # dB of the tin tongue beside the wood
TOUCHES = ((0.024, -7, -13), (0.029, -10, -9), (0.02, -5, -17))


def click(seed: int) -> Audio:
    """A wooden key is pressed and comes back, above it a little tin."""
    back, landing, tin = TOUCHES[(seed - 1) % len(TOUCHES)]
    return synth.layered(
        Layer(bodies.struck(KEY, G5, 0.05, seed, HARD)),
        Layer(bodies.struck(bodies.TIN, 2 * G5, 0.05, seed + 10), level=tin),
        Layer(bodies.struck(KEY, D6, 0.04, seed + 20, HARD), start=back, level=landing),
    )


def toggle(seed: int) -> Audio:
    """A small lever snaps over, tin on wood, and stays where it is."""
    hertz, tin = LEVERS[(seed - 1) % len(LEVERS)]
    return synth.layered(
        Layer(bodies.struck(SPRING, 4 * hertz, 0.05, seed + 30), level=tin),
        Layer(bodies.struck(KEY, hertz, 0.06, seed + 31, HARD), start=SNAP),
        Layer(bodies.struck(KEY, hertz / 2, 0.06, seed + 32, SOFT), SNAP, -6),
    )


def opened(seed: int) -> Audio:
    """A dialog opens: two keys, a step up."""
    return _step((G5, D6), (-3, 0), seed)


def closed(seed: int) -> Audio:
    """A dialog closes: the same two keys, a step down and a little softer."""
    return _step((D6, G5), (-2, 0), seed)


def _step(keys: tuple[float, float], levels: tuple[float, float], seed: int) -> Audio:
    """Two keys that keep their note for a moment, so that the step is heard."""
    layers = []
    for number, (hertz, level) in enumerate(zip(keys, levels, strict=True)):
        start = number * STEP
        seconds = STEP + FADE if number == 0 else LONGEST - STEP
        bar = bodies.struck(BAR, hertz, seconds, seed + number)
        tongue = bodies.struck(bodies.TINE, hertz, seconds, seed + 10 + number)
        layers.append(Layer(bar, start, level))
        layers.append(Layer(tongue, start, level + TONGUE))
    return synth.layered(*layers)


def refused(seed: int) -> Audio:
    """Not here: a friendly, hollow tock on a wooden block."""
    size = len(synth.times(0.12))
    hollow = synth.tone(D4 * (0.72 + 0.12 * synth.fall(size, 0.02)))
    return synth.layered(
        Layer(bodies.struck(BLOCK, D4, 0.12, seed, SOFT)),
        Layer(hollow * synth.fall(size, 0.016), level=-6),
    )


SOUNDS = (
    Effect("ui-click", INTERFACE, click, variants=3),
    Effect("ui-toggle", INTERFACE, toggle, variants=3),
    Effect("ui-dialog-open", INTERFACE, opened),
    Effect("ui-dialog-close", INTERFACE, closed),
    Effect("bop", INTERFACE, refused, replaces="bop.wav"),
)

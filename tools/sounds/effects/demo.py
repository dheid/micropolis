"""Five very different sounds that show what the tool chain can do.

They are not sounds of the game: each issue that makes some writes them into
effects/<family>.py. A hammer blow in three variants, the crackle of a power line, a
chime on the glockenspiel and vibraphone of the music, the rumble of the ground and a
loop of wind.
"""

import numpy as np

from sounds import bodies, finish, instruments, synth
from sounds.families import AMBIENCE, BUILDING, DISASTER, NEWS, Effect
from sounds.synth import Audio, Grain, Layer

# semitones by which the three variants of the hammer are apart
HAMMER_PITCHES = (1, 1.19, 0.84)
GLOCKENSPIEL, VIBRAPHONE = 9, 11  # General MIDI, counted from 0
WIND = 10  # seconds of the loop
OVERLAP = 2  # seconds that are faded into the start of the loop
RISE = 0.004  # seconds of the start of the rumble


def hammer(seed: int) -> Audio:
    """A nail is driven into a beam: a snap, the wood, the ring of the nail."""
    pitch = HAMMER_PITCHES[(seed - 1) % len(HAMMER_PITCHES)]
    snap = synth.noise(0.012, seed, 1500, 15_000)
    snap *= synth.fall(len(snap), 0.0025)
    drop = 95 * pitch * (1 + 1.2 * synth.fall(len(synth.times(0.2)), 0.012))
    thump = synth.tone(drop) * synth.fall(len(drop), 0.045)
    wood = bodies.struck(bodies.WOOD, 210 * pitch, 0.22, seed)
    nail = bodies.struck(bodies.METAL, 2350 * pitch, 0.16, seed)
    nail *= synth.fall(len(nail), 0.03)
    bounce = bodies.struck(bodies.WOOD, 320 * pitch, 0.1, seed + 10)
    blow = synth.layered(
        Layer(wood, level=-2),
        Layer(thump, level=-3),
        Layer(snap, level=-5),
        Layer(nail, level=-13),
        Layer(bounce, start=0.075 + 0.012 * seed, level=-17),
    )
    pressed = synth.saturate(synth.normalized(blow), 1.6)
    return finish.in_room(pressed, 0.5)


def crackle(seed: int) -> Audio:
    """A power line comes alive: a spark, crackles and the hum of the mains."""
    spark = synth.noise(0.03, seed, 900, 11_000)
    spark *= synth.fall(len(spark), 0.005)
    hum = synth.saturate(synth.tone(np.full(len(synth.times(0.4)), 100.0)), 5)
    hum = synth.swept(hum, 1600, 0.8, "low")
    hum *= synth.envelope(0.4, (0, 0), (0.01, 1), (0.12, 0.35), (0.4, 0))
    sparks = synth.grains(0.42, seed + 1, Grain(75, 1200, 9000, 0.0018))
    sparks *= synth.envelope(0.42, (0, 1), (0.25, 0.7), (0.42, 0))
    last = bodies.struck(bodies.GLASS, 3100, 0.12, seed)
    mix = synth.layered(
        Layer(spark),
        Layer(hum, level=-8),
        Layer(sparks, start=0.015, level=-4),
        Layer(last, start=0.3, level=-22),
    )
    return finish.in_room(synth.saturate(synth.normalized(mix), 1.8), 0.3)


def chime(seed: int) -> Audio:
    """Good news: three notes of the leitmotif rise on the glockenspiel."""
    seconds = 1.6
    notes = [
        instruments.Note(GLOCKENSPIEL, pitch, start, 0.5, velocity)
        for pitch, start, velocity in ((79, 0, 96), (83, 0.11, 100), (86, 0.22, 112))
    ]
    notes += [
        instruments.Note(VIBRAPHONE, pitch, start, 1.1, 78)
        for pitch, start in ((67, 0), (74, 0.22))
    ]
    band = instruments.play(notes, seconds)
    shimmer = bodies.struck(bodies.GLASS, 4700, 0.5, seed)
    shimmer *= synth.fall(len(shimmer), 0.09)
    mix = synth.layered(
        Layer(synth.normalized(band)), Layer(shimmer, start=0.22, level=-24, side=0.4)
    )
    fade = synth.envelope(seconds, (0, 1), (seconds - 0.5, 1), (seconds, 0))
    return finish.in_room(mix[: len(fade)] * fade[:, None], 0.25)


def rumble(seed: int) -> Audio:
    """The ground shakes: a crack, the deep roll, stones and dust that settles."""
    seconds = 3.4
    size = len(synth.times(seconds))
    course = synth.envelope(
        seconds, (0, 0.8), (0.2, 1), (1.1, 0.65), (1.5, 0.85), (seconds, 0)
    )
    crack = synth.noise(0.2, seed, 150, 12_000)
    crack *= synth.fall(len(crack), 0.025)
    drop = 36 + 50 * synth.fall(size, 0.15)
    ground = synth.tone(drop) * course
    roll = synth.swept(synth.colored(seconds, seed + 1, -6), 170, 0.7, "low")
    stones = [
        synth.grains(seconds, seed + side, Grain(28, 180, 3200, 0.014)) * course
        for side in (2, 3, 4)
    ]
    dust = synth.grains(seconds, seed + 5, Grain(55, 4000, 15_000, 0.0012)) * course
    mix = synth.layered(
        Layer(crack, level=-4),
        Layer(ground, level=-4),
        Layer(synth.normalized(roll) * course, level=-3),
        Layer(stones[0], level=-7),
        Layer(stones[1], level=-9, side=-0.8),
        Layer(stones[2], level=-9, side=0.8),
        Layer(dust, level=-17),
    )
    # MP3 would smear a crack that begins at once into a click before it
    mix *= np.minimum(1, synth.times(len(mix) / synth.RATE) / RISE)[:, None]
    return finish.in_room(synth.saturate(synth.normalized(mix), 2), 0.6)


def wind(seed: int) -> Audio:
    """Wind over open land that comes and goes, with a whistle and dry leaves."""
    seconds = WIND + OVERLAP
    at = synth.times(seconds)
    turn = 2 * np.pi * at / WIND
    gust = 0.55 + 0.25 * np.sin(turn) + 0.2 * np.sin(3 * turn + 1)
    ears = []
    for ear in (0, 1):
        breeze = synth.swept(
            synth.colored(seconds, seed + ear, -3), 180 + 700 * gust, 0.9, "low"
        )
        whistle = synth.swept(
            synth.colored(seconds, seed + 10 + ear, -3), 700 + 600 * gust, 9, "band"
        )
        leaves = synth.grains(seconds, seed + 20 + ear, Grain(90, 5000, 15_000, 0.002))
        ears.append(
            synth.normalized(breeze) * (0.4 + 0.6 * gust)
            + 0.35 * synth.normalized(whistle) * gust**2
            + 0.07 * leaves * gust**3
        )
    far = synth.swept(synth.colored(seconds, seed + 30, -6), 260, 0.7, "low")
    both = 0.6 * synth.normalized(far)[:, None] + 0.6 * np.stack(ears, axis=1)
    return synth.looped(both, OVERLAP)


SOUNDS = (
    Effect("hammer", BUILDING, hammer, variants=3, replaces="tool-res.wav", often=True),
    Effect("crackle", BUILDING, crackle, replaces="tool-wire.wav", often=True),
    Effect("chime", NEWS, chime),
    Effect("rumble", DISASTER, rumble, replaces="explosion-low.wav"),
    Effect("wind", AMBIENCE, wind),
)

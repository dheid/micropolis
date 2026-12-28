"""The sounds that the pieces of the city share, so that they belong to one place.

docs/MUSIC_DIRECTION.md says what each one is for. A piece sets the level, place and
effects of a sound in its MIX, and may vary a sound with _replace(). A change here
changes every piece that uses the sound, and test_pieces.py fails for the approved ones.
"""

from score import Instrument
from studio import Echo, Track
from synth import (
    Chime,
    Hat,
    Kick,
    Press,
    Relay,
    Snare,
    Steam,
    Timbre,
    Transformer,
)

BELL = Chime(bright=2.2, glow=0.9, decay=0.55)
GLASS = Chime(bright=1.6, glow=0.4, decay=0.25)
LEAD = Timbre(
    width=0.42,
    voices=(-6, 6),
    spread=0.4,
    cutoff=2300,
    sweep=1.2,
    fall=0.15,
    resonance=0.4,
    attack=0.012,
    sustain=0.75,
    release=0.16,
    vibrato=12,
    body=0.35,
)
# the same behind a closed filter, for a second voice
VOICE = LEAD._replace(cutoff=700, attack=0.12)
PLUCK = Timbre(
    voices=(-5, 5),
    spread=0.6,
    cutoff=1400,
    sweep=2.6,
    fall=0.05,
    resonance=0.6,
    attack=0.003,
    decay=0.12,
    sustain=0.1,
    release=0.12,
)
BASS = Timbre(
    voices=(0, 6),
    cutoff=380,
    sweep=2,
    fall=0.07,
    resonance=0.4,
    attack=0.005,
    decay=0.25,
    sustain=0.6,
    release=0.07,
    body=1.3,
)
PAD = Timbre(
    voices=(-12, -5, 5, 12),
    spread=1,
    cutoff=1300,
    sustain=0.95,
    attack=0.25,
    release=0.6,
)
HUM = Transformer()

# The beat and the machines, at levels that fit leads at -19 dB. The relays look low,
# but they are so short that at -31 dB their peaks were above those of the kick.
KIT = {
    "kick": Track(Kick(0.3, 0.15), -24),
    "rim": Track(Snare(1.8, 5500), -28.5, room=0.3, low=200, pan=-0.08),
    "hat": Track(Hat(0.018, 9500), -36.5, low=4000, pan=0.2),
    "relay": Track(Relay(), -37, room=0.12, low=400, pan=0.22),
    "steam": Track(Steam(), -32, room=0.25, low=400, pan=-0.2),
    "thud": Track(Press(), -31, room=0.3, low=70, pan=-0.1),
}

# Programs of General MIDI that go with them, for sampled()
FM_PIANO = 5
VIBRAPHONE = 11
MARIMBA = 12


def sampled(part: str, program: int) -> Instrument:
    """A part with a recorded instrument; its track sets the level and the place."""
    return Instrument(part, program, 100, 64)


def echo(tempo: float, feedback: float, level: float) -> Echo:
    """Repeats after three sixteenths, which fall between the beats."""
    return Echo(0.75 * 60 / tempo, feedback, level)

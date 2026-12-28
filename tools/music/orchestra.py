"""The instruments of the pieces: which recordings play a program of General MIDI.

The pieces name an instrument by its number in General MIDI and a drum by its key there,
so that the notes do not depend on the recordings. libraries.py fetches the recordings,
samples.py evens them, and sampler.py plays the files that come from text().
"""

from collections.abc import Mapping, Sequence
from pathlib import Path
from typing import NamedTuple

import samples
import sfz
from score import Instrument
from sfz import EXPRESSION_INPUT, MODULATION_INPUT, Opcodes, Source

# Holds for every region: velocity and expression change the level as General MIDI says,
# and the modulation wheel gives a vibrato of half a semitone at most.
COMMON: Opcodes = {
    "amp_veltrack": "100",
    f"amplitude_oncc{EXPRESSION_INPUT}": "100",
    f"amplitude_curvecc{EXPRESSION_INPUT}": "4",
    "lfo09_freq": "5.2",
    f"lfo09_pitch_oncc{MODULATION_INPUT}": "50",
    "bend_up": "200",
    "bend_down": "-200",
}
# Replaced by the level that samples.py sets and by the settings above.
REPLACED = (
    *("amp_velcurve_", "volume", "amplitude", "gain", "amp_random"),
    # a track of the mix has a place, and samples.py puts the recordings into the middle
    "pan",
    *("group", "off_", "note_polyphony", "polyphony"),
    # the tuning knobs of a drum kit, which stand in the middle
    *("tune_cc", "tune_curvecc"),
)
KEPT = ("amplitude_oncc", "amplitude_curvecc", "volume_oncc")

Drums = dict[int, tuple[Source, ...]]  # those of each key


class Voice(NamedTuple):
    """An instrument as its recordings and what all of them have in common."""

    sources: tuple[Source, ...]
    changes: Mapping[str, str] = {}


def darker(cutoff: int) -> Opcodes:
    """Settings that take 12 dB per octave above a frequency in Hz.

    It holds for the middle C and follows the key, so that all keys sound alike.
    """
    return {
        "fil_type": "lpf_2p",
        "cutoff": str(cutoff),
        "fil_keytrack": "100",
        "fil_keycenter": "60",
    }


def quieter(frequency: int, octaves: float, decibels: float) -> Opcodes:
    """Settings that take the edge off a range around a frequency in Hz."""
    return {
        "eq1_freq": str(frequency),
        "eq1_bw": f"{octaves:g}",
        "eq1_gain": f"{-decibels:g}",
    }


# The keys of violins, violas, cellos and basses.
STRING_KEYS = ((63, 127), (55, 62), (36, 54), (0, 35))
CHOIR_KEYS = ((70, 127), (61, 69), (51, 60), (0, 50))  # from soprano to bass
BOWED = ("ViolinEnsSusVib", "ViolaEnsSusVib", "CelloEnsSusVib", "ContrabassSusVB")
TREMBLING = ("ViolinEnsTrem", "ViolaEnsTrem", "CelloEnsTrem", "ContrabassTrem")
# The pieces were written for instruments that speak as fast as these do with these
# settings: a recording begins at once if its first moment is quiet.
AT_ONCE = 15
DRUM_SILENT = 18  # the stick or the foot may be heard before a drum


def _strings(names: Sequence[str], silent: int) -> tuple[Source, ...]:
    """The sections of a string orchestra, each where it plays best."""
    return tuple(
        Source(f"vsco/{name}.sfz", keys=keys, loop=True, silent=silent)
        for name, keys in zip(names, STRING_KEYS, strict=True)
    )


def _choir(vowel: str, silent: int) -> tuple[Source, ...]:
    """The voices of a choir, each where it was recorded."""
    return tuple(
        Source(
            f"choir/{voice}_{vowel}.sfz",
            keys=keys,
            loop=True,
            tuned=True,
            silent=silent,
        )
        for voice, keys in zip("SATB", CHOIR_KEYS, strict=True)
    )


def _saxophone(name: str) -> tuple[Source, ...]:
    return (Source(f"solo-sax/MTG Solo Saxophones/MTG {name} Sax (NL).sfz"),)


STRUCK = "vcsl/Idiophones/Struck Idiophones"
SKINS = "vcsl/Membranophones/Struck Membranophones"
FREEPATS = "OrganEmulation"
CELESTA = {
    60 + 2 * step: f"{60 + 2 * step:03}_{name}{4 + step // 6}.wav"
    for step, name in enumerate(["C", "D", "E", "Fs", "Gs", "As"] * 4)
} | {108: "108_C8.wav"}

# The keys of each kettle and by how much it was out of tune, in cents.
TIMPANI = {
    (0, 43): "54",
    (44, 47): "-81",
    (48, 50): "-49",
    (51, 52): "-43",
    (53, 127): "-57",
}
# A drum that is played at several pitches; both recordings sound like this key.
BIG_DRUM = {"pitch_keycenter": "41", "pitch_keytrack": "100", "tune": "0"}

MELODIC: dict[int, Voice] = {
    0: Voice(
        (
            Source(
                "vcsl/Chordophones/Zithers/Grand Piano, Steinway B.sfz",
                wide=True,
                harder=20,  # the softest recordings are too dull to lead
            ),
        )
    ),
    4: Voice((Source("rhodes/jRhodes3d-st.sfz"),)),
    5: Voice((Source("fm-piano/FM-Piano1 20190916.sfz"),)),
    7: Voice((Source("vcsl/Electrophones/TX81Z - Clavisynth.sfz"),), darker(450)),
    8: Voice(
        (Source("celesta/samples", samples=CELESTA, tuned=True),),
        {"ampeg_release": "1.2"},
    ),
    11: Voice((Source(f"{STRUCK}/Vibraphone - Soft Mallets.sfz"),)),
    12: Voice((Source(f"{STRUCK}/Marimba.sfz"),)),
    13: Voice((Source(f"{STRUCK}/Xylophone - Medium Mallets.sfz", tuned=True),)),
    16: Voice(
        (
            Source(
                f"drawbar-organ/Drawbar{FREEPATS}-SFZ-20190712/"
                f"Drawbar{FREEPATS}-20190712.sfz"
            ),
        ),
        {"ampeg_release": "0.12"},
    ),
    17: Voice(
        # like the drawbars of the shorter pipes, without which it is too dull to lead
        tuple(
            Source(
                f"percussive-organ/Percussive{FREEPATS}-SFZ-20190715/"
                f"Percussive{FREEPATS}-20190715.sfz",
                transpose=higher,
                level=level,
            )
            for higher, level in ((0, 0), (12, -5), (19, -7), (24, -8))
        ),
        {"ampeg_release": "0.12"},
    ),
    # damped by the envelope, because the muted strokes of the library have no pitch
    28: Voice(
        (Source("guitars/Programs/07-black_twang.sfz"),),
        {"ampeg_decay": "0.16", "ampeg_sustain": "0", "ampeg_release": "0.05"}
        | darker(2400),
    ),
    32: Voice((Source("meatbass/Programs/04_pizz.sfz", tuned=True),)),
    33: Voice((Source("electric-bass/Programs/05-darkblack_pluck.sfz"),)),
    35: Voice(
        (
            Source(
                "fretless-bass",
                samples={
                    36: "00_c2_finger_long_neck.wav",
                    48: "07_c3_finger_long_neck.wav",
                },
            ),
        ),
        {"ampeg_attack": "0.004", "ampeg_release": "0.12"},
    ),
    36: Voice((Source("growly-bass/growlybass_dirty.sfz", tuned=True),)),
    42: Voice(
        (Source("cello/Programs/01- Bowed (velocity layer).sfz", tuned=True),),
        # it was recorded close to the bow
        {"ampeg_attack": "0.12", **quieter(2200, 3, 13)},
    ),
    43: Voice(
        (
            Source(
                "meatbass/Programs/03_arco_5vel.sfz",
                loop=True,
                tuned=True,
                silent=AT_ONCE,
            ),
        ),
        {"ampeg_attack": "0.02"},
    ),
    44: Voice(
        _strings(TREMBLING, 30),
        {"ampeg_release": "0.35"},
    ),
    47: Voice(
        tuple(
            Source("vsco/Timpani.sfz", keys=keys, changes={"tune": tune})
            for keys, tune in TIMPANI.items()
        )
    ),
    48: Voice(
        _strings(BOWED, AT_ONCE),
        {"ampeg_attack": "0.02", "ampeg_release": "0.35"},
    ),
    49: Voice(
        _strings(BOWED, 30),
        {"ampeg_attack": "0.25", "ampeg_release": "0.6"},
    ),
    52: Voice(_choir("ah", 30), {"ampeg_attack": "0.09", **quieter(1800, 2, 6)}),
    53: Voice(_choir("oo", AT_ONCE), {"ampeg_attack": "0.03"}),
    57: Voice((Source("vsco/TromboneSus.sfz", loop=True),), {"ampeg_release": "0.25"}),
    58: Voice((Source("vsco/TubaSus.sfz", loop=True),), {"ampeg_release": "0.25"}),
    59: Voice(
        (Source("vsco/TrumpetHarmonMuteSus.sfz", loop=True),),
        {"ampeg_release": "0.25", **darker(850)},
    ),
    60: Voice((Source("vsco/FHornSus.sfz", loop=True),), {"ampeg_release": "0.35"}),
    61: Voice(
        (
            Source("vsco/TrumpetSus.sfz", loop=True),
            Source("vsco/TromboneSus.sfz", loop=True, level=-2),
            Source("vsco/FHornSus.sfz", loop=True, level=-6),
        ),
        {"ampeg_release": "0.2"},
    ),
    64: Voice(_saxophone("Soprano")),
    65: Voice(_saxophone("Alto")),
    66: Voice(_saxophone("Tenor")),
    67: Voice(_saxophone("Baritone")),
    70: Voice((Source("vsco/BassoonSus.sfz", loop=True),), {"ampeg_release": "0.25"}),
    88: Voice((Source("new-age/NewAge 20190730.sfz"),)),
    89: Voice(
        (Source("", samples={60: "*saw"}),),
        {
            "oscillator_unison": "5",
            "oscillator_detune": "14",
            "ampeg_attack": "0.5",
            "ampeg_release": "0.9",
            "fil_type": "lpf_4p",
            "cutoff": "1100",
        },
    ),
    116: Voice(
        (
            Source(f"{SKINS}/Bass Drum 1.sfz", drum=60, changes=BIG_DRUM),
            Source(f"{SKINS}/Tom 2.sfz", drum=62, changes=BIG_DRUM),
        )
    ),
}

VIRTUOSITY = "virtuosity-drums/Programs"
# without the recordings of its room and the envelope of the stirred brushes
SWIRLY = Source(
    "swirly-drums/Programs/Basic_kit.sfz",
    silent=DRUM_SILENT,
    controls=dict.fromkeys((55, 56, 60, 61, 63, 71), 0),
)
MACHINE = Source("drum-machine/SynthesizerPercussion-20220718.sfz")
OPEN_PEDAL, CLOSED_PEDAL = 0, 127
ONE_AT_A_TIME = {"group": "1", "off_by": "1", "off_mode": "time", "off_time": "0.02"}


def _close_and_far(mic: str, drum: int, far: float) -> tuple[Source, ...]:
    """A drum in its own microphone and in those above the kit."""
    return (
        Source(f"{VIRTUOSITY}/{mic}.sfz", drum=drum, silent=DRUM_SILENT),
        Source(f"{VIRTUOSITY}/05-oh-mic.sfz", drum=drum, level=far, silent=DRUM_SILENT),
    )


def _above(drum: int) -> Source:
    return Source(f"{VIRTUOSITY}/05-oh-mic.sfz", drum=drum, silent=DRUM_SILENT)


def _hat(drum: int, pedal: int) -> tuple[Source, ...]:
    """A hi-hat, whose next sound ends the one before."""
    return (_above(drum)._replace(controls={4: pedal}, changes=ONE_AT_A_TIME),)


def _percussion(name: str, drum: int = 60) -> tuple[Source, ...]:
    return (Source(f"{name}.sfz", drum=drum, silent=DRUM_SILENT),)


KICK = _close_and_far("03-kick-mic", 36, -9)
SNARE = _close_and_far("04-snare-mic", 38, -6)
HAND_DRUMS: Drums = {
    39: _percussion(f"{STRUCK}/Claps"),
    54: _percussion(f"{STRUCK}/Tambourine 1"),
    60: _percussion(f"{SKINS}/Bongos"),
    61: _percussion(f"{SKINS}/Bongos", 63),
    62: _percussion(f"{SKINS}/Conga", 62),
    63: _percussion(f"{SKINS}/Conga", 63),
    64: _percussion(f"{SKINS}/Conga", 65),
    69: _percussion(f"{STRUCK}/Cabasa"),
    70: _percussion(f"{STRUCK}/Shaker, Small", 64),
    73: _percussion(f"{STRUCK}/Guiro", 61),
    77: _percussion(f"{STRUCK}/Woodblock"),
    82: _percussion(f"{STRUCK}/Shaker, Large", 61),
}
STANDARD = HAND_DRUMS | {
    35: KICK,
    36: KICK,
    37: _close_and_far("04-snare-mic", 88, -6),
    38: SNARE,
    42: _hat(42, CLOSED_PEDAL),
    44: _hat(44, OPEN_PEDAL),
    46: _hat(42, OPEN_PEDAL),
    51: (_above(51),),
    57: (_above(49),),
}
STIR = {
    "ampeg_attack": "0.05",
    "ampeg_hold": "0.05",
    "ampeg_decay": "0.35",
    "ampeg_sustain": "0",
    "offset_random": "0",
}
BRUSHED: Drums = {
    36: (SWIRLY._replace(drum=36, named="marching_kick"),),
    38: (SWIRLY._replace(drum=38, named="_top"),),
    # a piece of a long stir around the skin
    40: (SWIRLY._replace(drum=60, named="stir_dl3", changes=STIR),),
    44: (SWIRLY._replace(drum=44, named="hh_foot"),),
    51: (SWIRLY._replace(drum=51),),
}
ELECTRONIC: Drums = {
    key: (MACHINE._replace(drum=drum),)
    for key, drum in {36: 48, 37: 66, 38: 50, 39: 63, 42: 52, 70: 64}.items()
}
KITS: dict[int, Drums] = {
    0: STANDARD,
    8: STANDARD,
    25: STANDARD | ELECTRONIC,
    32: STANDARD,
    40: STANDARD | BRUSHED,
}


def _cleaned(region: Opcodes) -> Opcodes:
    return {
        name: value
        for name, value in region.items()
        if name.startswith(KEPT) or not name.startswith(REPLACED)
    }


def _voice(instrument: Instrument) -> Voice:
    if not instrument.drums:
        return MELODIC[instrument.program]
    return Voice(
        tuple(
            source._replace(keys=(key, key))
            for key, sources in KITS[instrument.program].items()
            for source in sources
        ),
        {"loop_mode": "one_shot"},
    )


def text(instrument: Instrument, folder: Path) -> str:
    """The SFZ file of an instrument, from the recordings in the folder."""
    voice = _voice(instrument)
    found = [
        (
            source,
            [
                samples.evened(_cleaned(region), source)
                | COMMON
                | dict(voice.changes)
                | dict(source.changes)
                for region in sfz.chosen(source, folder)
            ],
        )
        for source in voice.sources
    ]
    return sfz.flat(found, folder)

"""One file in which the maintainer hears the sounds as the game would play them.

Each sound alone, after the classic one that it replaces; the often repeated ones ten
times in a row, as when a tool is dragged; all of them over a piece of the music; and
the busiest moment that the game allows (EffectMixer and SoundPacing of the game), which
must not clip.
"""

import tempfile
from collections.abc import Mapping, Sequence
from pathlib import Path
from typing import NamedTuple

import numpy as np

import measure
import programs
from sounds.families import Effect
from sounds.synth import Audio

ROOT = Path(__file__).resolve().parents[2]
CLASSIC = ROOT / "micropolis-presentation-client/src/main/resources/sounds"
MUSIC = ROOT / "micropolis-music/src/main/resources/music/village-day.mp3"
MUSIC_FROM = 20  # seconds into the piece, where it plays in full
RATE = measure.RATE
MOST_AT_ONCE = 12  # sounds that the game plays together, EffectMixer.LIMIT
TIMES = 10  # that a dragged tool is heard
DRAG = 0.15  # seconds between two of them
GAP = 0.6  # seconds between two sounds
BREAK = 1.2  # seconds between two parts of the file
OVER = 2  # seconds between two sounds over the music
CEILING = 0  # dBTP, above it the effects and the music together clip
KNEE = 0.9  # of SoftKnee, above it the game bends what the effects add up to

Takes = Mapping[str, Sequence[Audio]]  # by sound: its variants as the game plays them


class Start(NamedTuple):
    """A sound at a time."""

    seconds: float
    name: str
    variant: int


def mixed(parts: Sequence[tuple[float, Audio]]) -> Audio:
    """The sounds, each from its second on."""
    starts = [round(second * RATE) for second, _ in parts]
    size = max(
        start + len(audio) for start, (_, audio) in zip(starts, parts, strict=True)
    )
    found = np.zeros((size, 2))
    for start, (_, audio) in zip(starts, parts, strict=True):
        found[start : start + len(audio)] += audio
    return found


def as_in_the_game(parts: Sequence[tuple[float, Audio]]) -> Audio:
    """The sum of the effects, bent towards full scale as SoftKnee of the game does."""
    found = mixed(parts)
    bent = KNEE + (1 - KNEE) * np.tanh((np.abs(found) - KNEE) / (1 - KNEE))
    return np.where(np.abs(found) > KNEE, np.copysign(bent, found), found)


def dragged(name: str, variants: int) -> list[Start]:
    """A tool that is dragged: the sound ten times in a row."""
    return [Start(number * DRAG, name, number % variants) for number in range(TIMES)]


def busiest(effects: Sequence[Effect]) -> list[Start]:
    """As many sounds at once as the game plays, each as often as its pacing lets it.

    The loudest families come first, and a loop plays only once.
    """
    starts = [
        (number * effect.family.pacing, -effect.family.loudness, effect.name, number)
        for effect in effects
        for number in range(1 if effect.family.loop else MOST_AT_ONCE)
    ]
    variants = {effect.name: effect.variants for effect in effects}
    return [
        Start(second, name, number % variants[name])
        for second, _, name, number in sorted(starts)[:MOST_AT_ONCE]
    ]


def write(
    effects: Sequence[Effect], takes: Takes, folder: Path, name: str
) -> list[str]:
    """Writes the audition file and returns why it fails."""
    busy = _over_music(
        [
            (start.seconds, takes[start.name][start.variant])
            for start in busiest(effects)
        ]
    )
    parts = [_alone(effects, takes), *_dragged(effects, takes), _all(effects, takes)]
    silence = np.zeros((round(BREAK * RATE), 2))
    whole = np.concatenate(
        [piece for part in [*parts, busy] for piece in (part, silence)]
    )
    folder.mkdir(parents=True, exist_ok=True)
    target = folder / f"audition-{name}.mp3"
    with tempfile.TemporaryDirectory() as temporary:
        raw = Path(temporary) / "audio.f32"
        options = ("-f", "f32le", "-ar", RATE, "-ac", 2)
        whole.astype(np.float32).tofile(raw)
        source = ("ffmpeg", "-v", "error", "-y", *options, "-i", raw)
        programs.run(*source, "-c:a", "libmp3lame", "-b:a", "320k", target)
        busy.astype(np.float32).tofile(raw)
        peak = measure.loudness(raw, *options)[1]
    print(f"{target}\n  the busiest moment: true peak {peak} dBTP")
    if peak > CEILING:
        return [f"the busiest moment clips, its true peak is {peak} dBTP"]
    return []


def _alone(effects: Sequence[Effect], takes: Takes) -> Audio:
    heard: list[Audio] = []
    for effect in effects:
        if effect.replaces:
            classic = measure.samples(CLASSIC / effect.replaces, channels=1)
            heard.append(np.repeat(classic, 2, axis=1))
        heard.extend(takes[effect.name])
    silence = np.zeros((round(GAP * RATE), 2))
    return np.concatenate([piece for sound in heard for piece in (sound, silence)])


def _dragged(effects: Sequence[Effect], takes: Takes) -> list[Audio]:
    return [
        as_in_the_game(
            [
                (start.seconds, takes[start.name][start.variant])
                for start in dragged(effect.name, effect.variants)
            ]
        )
        for effect in effects
        if effect.often
    ]


def _all(effects: Sequence[Effect], takes: Takes) -> Audio:
    """Every sound over the music, the loops all along."""
    once = [effect for effect in effects if not effect.family.loop]
    parts = [
        (OVER * (number + 1), takes[effect.name][0])
        for number, effect in enumerate(once)
    ]
    loops = [takes[effect.name][0] for effect in effects if effect.family.loop]
    seconds = OVER * (len(once) + 2)
    bed = [(0.0, np.resize(loop, (seconds * RATE, 2))) for loop in loops]
    return _over_music([*parts, *bed])


def _over_music(parts: Sequence[tuple[float, Audio]]) -> Audio:
    sounds = as_in_the_game(parts)
    seconds = len(sounds) / RATE
    music = measure.samples(MUSIC, "-ss", MUSIC_FROM, "-t", seconds)
    return mixed([(0, sounds), (0, music)])

"""One file in which the maintainer hears the sounds as the game would play them.

Each sound alone, after the classic one that it replaces; the building ones as they
are heard at work: the ticks while a tool is dragged and one sound when it is released,
then single clicks at the pace of a hand; all of them over a piece of the music; and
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
from sounds import files
from sounds.families import Effect
from sounds.synth import Audio

ROOT = Path(__file__).resolve().parents[2]
CLASSIC = ROOT / "micropolis-presentation-client/src/main/resources/sounds"
MUSIC = ROOT / "micropolis-music/src/main/resources/music/village-day.mp3"
MUSIC_FROM = 20  # seconds into the piece, where it plays in full
RATE = measure.RATE
MOST_AT_ONCE = 12  # sounds that the game plays together, EffectMixer.LIMIT
TICKING = "drag-tick"  # heard for each further tile while a tool is dragged
# seconds between two of them, the last until the tool is released: a hand is uneven
DRAG = (0.11, 0.09, 0.12, 0.16, 0.1, 0.08, 0.13, 0.19, 0.12, 0.24)
CLICKS = (0.55, 0.42, 0.68, 0.47, 0.61)  # seconds between two single clicks
GAP = 0.6  # seconds between two sounds
BREAK = 1.2  # seconds between two parts of the file
OVER = 2  # seconds between two sounds over the music
CEILING = 0  # dBTP, above it the effects and the music together clip
# the volumes with which the game starts (GameOptions): BackgroundMusic takes the square
# of the share, CitySounds the share itself
MUSIC_GAIN = (60 / 100) ** 2
EFFECTS_GAIN = 80 / 100
# above the knee the sum of the effects is bent towards the top, so that the music on
# its own line has room beside it: 1 - MUSIC_GAIN * the peak of a piece, -1 dBTP
KNEE = 0.5
TOP = 0.66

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


def as_heard(loudness: float) -> float:
    """The loudness of an effect in the game, in LUFS, from that of its file."""
    return round(loudness + 20 * float(np.log10(EFFECTS_GAIN)), 1)


def as_in_the_game(parts: Sequence[tuple[float, Audio]]) -> Audio:
    """The sum of the effects at their volume, bent as docs/SOUND_DIRECTION.md says."""
    found = EFFECTS_GAIN * mixed(parts)
    room = TOP - KNEE
    bent = KNEE + room * np.tanh((np.abs(found) - KNEE) / room)
    return np.where(np.abs(found) > KNEE, np.copysign(bent, found), found)


def over_music(sounds: Audio) -> Audio:
    """The effects over the music, both as loud as the game plays them."""
    seconds = len(sounds) / RATE
    music = measure.samples(MUSIC, "-ss", MUSIC_FROM, "-t", seconds)
    return mixed([(0, sounds), (0, MUSIC_GAIN * music)])


def clicked(name: str, variants: int) -> list[Start]:
    """Single pieces that are built one after the other, at the pace of a hand."""
    return [
        Start(float(second), name, number % variants)
        for number, second in enumerate(np.cumsum((0, *CLICKS)))
    ]


def dragged(name: str, ticks: int) -> list[Start]:
    """A tool that is dragged: it ticks, and builds once when it is released.

    Without variants of the tick only the building is heard.
    """
    if not ticks:
        return [Start(0, name, 0)]
    starts = np.cumsum((0, *DRAG))
    ticking = [
        Start(float(second), TICKING, number % ticks)
        for number, second in enumerate(starts[:-1])
    ]
    return [*ticking, Start(float(starts[-1]), name, 0)]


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
    busy = over_music(
        as_in_the_game(
            [
                (start.seconds, takes[start.name][start.variant])
                for start in busiest(effects)
            ]
        )
    )
    parts = [_alone(effects, takes), *_at_work(effects, takes), _all(effects, takes)]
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


def classic(name: str, loudness: float) -> Audio:
    """A classic sound, as loud as the one that replaces it, so that both compare."""
    audio = measure.samples(CLASSIC / name, channels=1)[:, 0]
    return np.repeat(files.leveled(audio, loudness)[:, None], 2, axis=1)


def _alone(effects: Sequence[Effect], takes: Takes) -> Audio:
    heard: list[Audio] = []
    for effect in effects:
        if effect.replaces:
            heard.append(classic(effect.replaces, effect.family.loudness))
        heard.extend(takes[effect.name])
    silence = np.zeros((round(GAP * RATE), 2))
    return EFFECTS_GAIN * np.concatenate(
        [piece for sound in heard for piece in (sound, silence)]
    )


def _at_work(effects: Sequence[Effect], takes: Takes) -> list[Audio]:
    ticks = len(takes.get(TICKING, ()))
    return [
        as_in_the_game(
            [(start.seconds, takes[start.name][start.variant]) for start in starts]
        )
        for effect in effects
        if effect.often
        for starts in (
            dragged(effect.name, ticks),
            clicked(effect.name, effect.variants),
        )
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
    return over_music(as_in_the_game([*parts, *bed]))

"""Plays and mixes a piece with the sounds of synth.py and recorded instruments.

A piece describes its sound as a Mix: one Track for each part, with a digital sound or
an instrument of orchestra.py. It is data only, so that the fingerprint of an approved
piece covers it. render.py calls mix_down() and does the rest as for every other piece.
"""

import functools
from collections.abc import Callable, Mapping, Sequence
from concurrent.futures import ThreadPoolExecutor
from typing import NamedTuple

import numpy as np

import filters
import synth
from score import BEATS, START, Instrument, Note, Score
from synth import RATE, Audio, Sound

FULL = 100  # the velocity that plays a sound at its own level
TOUCH = 1.6  # how much the level follows the velocity
HIGHEST = 17_000  # Hz, in a track that names no other edge
SILENCE = 0.25  # seconds after the last sound has died away
WORKERS = 6  # tracks at the same time
Points = tuple[tuple[float, float], ...]  # (bar, value), with straight lines between


class Echo(NamedTuple):
    """Repeats that jump from side to side and get darker."""

    seconds: float
    feedback: float
    level: float


class Track(NamedTuple):
    """How a part sounds in the mix."""

    sound: Sound | Instrument
    level: float  # dB as the ear weights it, where the part plays
    room: float = 0  # how much of it goes into the reverb
    duck: float = 0  # how far it makes way for the kick, 0 to 1
    low: float = 25  # Hz, below which it is cut
    pan: float = 0  # -1 to 1
    width: float = 1  # 0 is mono
    opening: Points = ((0, 1),)  # moves the filter of a digital sound
    echo: Echo | None = None
    chorus: float = 0  # seconds the copy wanders
    high: float = HIGHEST  # Hz, above which it is cut


class Mix(NamedTuple):
    """The sound of a piece."""

    tracks: Mapping[str, Track]
    gains: Points = ((0, 0),)  # dB, moves the whole mix
    room: float = 1.5  # seconds of reverb
    return_after: float = 0.42  # seconds until the kick has given the room back
    kick: str = "kick"  # the part the others make way for
    ring: float = 2.6  # seconds after the last bar

    def recorded(self) -> list[Instrument]:
        """The instruments of the parts that recordings play."""
        return [
            track.sound
            for track in self.tracks.values()
            if isinstance(track.sound, Instrument)
        ]


def mix_down[Found](
    score: Score,
    mix: Mix,
    recorded: Callable[[str], Audio],
    measure: Callable[[str, Audio], Found],
) -> tuple[Audio, dict[str, Found]]:
    """The whole piece, and what was measured in each part as it is in the mix.

    recorded plays a part whose sound is an Instrument, measure gets the name of a part
    and its sound. The first beat comes after START, as in the MIDI file.
    """
    seconds = START + score.seconds(len(score.bars) * BEATS) + mix.ring
    size = round(seconds * RATE)
    # not every piece with a mix has a kick
    kicks = score.notes(mix.kick) if mix.kick in mix.tracks else []

    def play(part: str) -> tuple[Audio, Found]:
        track = mix.tracks[part]
        if isinstance(track.sound, Instrument):
            audio = _fitted(recorded(part), size)
        else:
            audio = _strike(score, score.notes(part), track, track.sound, size)
        audio = _treat(audio, track)
        if track.duck:
            hits = [START + note.start for note in kicks]
            audio *= ducking(size, hits, track.duck, mix.return_after)
        return audio, measure(part, audio)

    dry, send = np.zeros((size, 2)), np.zeros((size, 2))
    found = {}
    with ThreadPoolExecutor(WORKERS) as pool:
        for part, (audio, measured) in zip(
            mix.tracks, pool.map(play, mix.tracks), strict=True
        ):
            dry += audio
            send += audio * mix.tracks[part].room
            found[part] = measured
    wet = room(synth.band(send, 180, 9000), mix.room)
    curve = _follow(score, mix.gains, np.arange(size) / RATE - START)
    audio = glue((dry + wet) * 10 ** (curve[:, None] / 20))
    return np.concatenate([_faded(audio), np.zeros((round(SILENCE * RATE), 2))]), found


def _strike(
    score: Score, notes: Sequence[Note], track: Track, sound: Sound, size: int
) -> Audio:
    """The notes of a digital sound, each one made once."""
    voice = functools.lru_cache(maxsize=None)(sound.sound)
    audio = np.zeros((size, 2))
    openings = _follow(score, track.opening, np.array([note.start for note in notes]))
    for note, opening in zip(notes, openings, strict=True):
        tone = voice(note.pitch, round(note.length, 2), round(float(opening), 1))
        start = round((START + note.start) * RATE)
        fitting = min(len(tone), size - start)
        loudness = (note.velocity / FULL) ** TOUCH
        audio[start : start + fitting] += tone[:fitting] * loudness
    return audio


def _treat(audio: Audio, track: Track) -> Audio:
    """The effects of a track, its place and its level."""
    if track.chorus:
        audio = chorus(audio, track.chorus)
    if track.echo:
        audio = echoes(audio, track.echo)
    audio = synth.band(audio, track.low, track.high)
    # in place, because new arrays of this size cost more than the numbers in them
    if track.width != 1:
        middle = audio.mean(1, keepdims=True)
        audio -= middle
        audio *= track.width
        audio += middle
    if track.pan:
        audio *= np.array([1 - track.pan, 1 + track.pan])
    audio *= 10 ** ((track.level - loud(audio)) / 20)
    return audio


def _follow(score: Score, points: Points, seconds: Audio) -> Audio:
    """The value of a line through (bar, value) at some times."""
    times = [score.seconds(bar * BEATS) for bar, _ in points]
    return np.asarray(np.interp(seconds, times, [value for _, value in points]))


def _fitted(audio: Audio, size: int) -> Audio:
    fitted = np.zeros((size, 2))
    fitted[: len(audio)] = audio[:size]
    return fitted


def _faded(audio: Audio) -> Audio:
    """The last second gets silent, whatever still rings."""
    way = np.linspace(1, 0, RATE)[:, None]
    return np.concatenate([audio[:-RATE], audio[-RATE:] * way**2])


def ear(frequencies: Audio) -> Audio:
    """The gain of each frequency in the ear, roughly."""
    above = (frequencies / 1200) ** 2
    rumble = np.sqrt(1 + (60 / frequencies) ** 4)
    return np.asarray(np.sqrt((1 + 2.5 * above) / (1 + above)) / rumble)


def loud(audio: Audio) -> float:
    """The level in dB where the track plays, weighted roughly as the ear does."""
    weighted = filters.shaped(audio, ear)
    block = RATE * 4 // 10
    blocks = weighted[: len(audio) // block * block].reshape(-1, block, 2)
    power = np.einsum("bsc,bsc->b", blocks, blocks) / block
    playing = power[power >= power.max() / 100]
    return float(10 * np.log10(playing.mean() + 1e-20))


def echoes(audio: Audio, echo: Echo, rate: int = RATE) -> Audio:
    """The track with its echoes."""
    result = audio.copy()
    repeat = synth.band(audio, 350, 4500, rate)
    step = round(echo.seconds * rate)
    for number in range(1, 7):
        repeat = repeat[:, ::-1] * echo.feedback
        first, second = (1.25, 0.6) if number % 2 else (0.6, 1.25)
        places = np.array([first, second]) * echo.level
        result[step * number :] += repeat[: max(0, len(audio) - step * number)] * places
    return result


def chorus(audio: Audio, depth: float, rate: int = RATE) -> Audio:
    """The track with a wandering copy of itself, another one on each side."""
    index = np.arange(len(audio))
    result = audio * 0.75
    for side in (0, 1):
        turn = 2 * np.pi * 0.6 * index / rate + side * np.pi / 2
        delay = (0.011 + depth * np.sin(turn)) * rate
        result[:, side] += 0.55 * np.interp(index - delay, index, audio[:, side])
    return np.asarray(result)


def room(audio: Audio, seconds: float, rate: int = RATE) -> Audio:
    """The reverb alone: noise that dies away, the high tones first."""
    size = round(seconds * rate)
    random = np.random.default_rng(14)
    answer = np.zeros((size, 2))
    fall = np.arange(size) / rate / seconds * 6.9  # 60 dB in that time
    for low, high, share in ((220, 900, 1.0), (900, 3000, 0.7), (3000, 8000, 0.4)):
        part = synth.band(random.standard_normal((size, 2)), low, high, rate)
        answer += part * np.exp(-fall / share)[:, None]
    answer = np.concatenate([np.zeros((round(0.018 * rate), 2)), answer])
    answer /= np.sqrt((answer**2).sum(0))
    length = 1 << int(np.ceil(np.log2(len(audio) + len(answer))))
    wet = np.fft.rfft(audio, length, axis=0) * np.fft.rfft(answer, length, axis=0)
    return np.asarray(np.fft.irfft(wet, length, axis=0)[: len(audio)])


def ducking(
    size: int, hits: Sequence[float], depth: float, seconds: float, rate: int = RATE
) -> Audio:
    """The gain of a track that makes way for the kick and comes back."""
    gain = np.ones(size)
    for hit in hits:
        start = round(hit * rate)
        t = np.arange(min(round(seconds * rate), size - start)) / rate
        down = np.minimum(1, t / 0.004)
        dip = 1 - depth * down * (0.5 + 0.5 * np.cos(np.pi * t / seconds))
        gain[start : start + len(t)] = np.minimum(gain[start : start + len(t)], dip)
    return gain[:, None]


def glue(audio: Audio) -> Audio:
    """A slow compressor over the whole mix, then a little warmth."""
    block = 240
    count = len(audio) // block + 1
    padded = np.concatenate([audio, np.zeros((count * block - len(audio), 2))])
    power = (padded.reshape(count, -1) ** 2).mean(1)
    # above -15 dB every 1.6 dB more become 1 dB more
    wanted = np.maximum(0, 10 * np.log10(power + 1e-12) + 15) * (1 - 1 / 1.6)
    reduction = np.zeros(count)
    now = 0.0
    for number, target in enumerate(wanted):
        now += (target - now) * (0.25 if target > now else 0.03)
        reduction[number] = now
    curve = np.interp(np.arange(len(audio)), np.arange(count) * block, reduction)
    pressed = audio * 10 ** (-curve[:, None] / 20)
    return np.asarray(np.tanh(pressed * 0.6 / np.percentile(np.abs(pressed), 99.9)))

"""Turns the script of a piece into a checked file.

Run it as uv run python tools/music/render.py metropolis-night.

A piece becomes an MP3 file, a signal (SIGNAL = True) a WAV file. Python writes the MIDI
file, sfizz plays the recorded instruments (orchestra.py) and our own synthesizer the
others, and studio.py mixes them. ffmpeg sets the loudness and encodes it. The files are
in tools/music/out/<piece>/. docs/MUSIC.md names what has to be installed.
"""

import argparse
import importlib
import shutil
import sys
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from types import ModuleType
from typing import NamedTuple

import mido
import numpy as np

import checks
import libraries
import measure
import orchestra
import programs
import sampler
import studio
import synth
import tags
from measure import RATE, Audio
from score import LEAD_IN, START, Instrument, Score

HERE = Path(__file__).resolve().parent
OUT = HERE / "out"
# kbit/s of the MP3 file (maintainer decision of 2026-12-24): the music is most of the
# download, and 192 instead of 320 takes 40 % off it
BIT_RATE = 192
SECONDS = (240, 300)  # length of a piece; a script can name other limits as SECONDS
# seconds at both ends of a piece, in which another one is heard too (transition.py)
EDGE = 8
HEARD = 0.03  # the smallest share of a part that the report of the balance names


def encode(wav: Path, folder: Path, name: str, options: tuple[object, ...]) -> Path:
    """Changes the loudness by a constant gain.

    Only the highest peaks are limited. The options tell ffmpeg how to read the sound.
    """
    filters = mix_filters(wav, options)
    source = (
        "ffmpeg",
        "-v",
        "error",
        "-y",
        *options,
        "-i",
        wav,
        "-af",
        filters,
        "-ar",
        RATE,
    )
    mp3 = folder / f"{name}.mp3"
    quality = ("-c:a", "libmp3lame", "-b:a", f"{BIT_RATE}k", "-compression_level", 0)
    outputs = (("-c:a", "pcm_s24le", folder / f"{name}.wav"), (*quality, mp3))
    with ThreadPoolExecutor(len(outputs)) as pool:
        # the list waits for both and passes on what went wrong
        list(pool.map(lambda output: programs.run(*source, *output), outputs))
    return mp3


def encode_signal(wav: Path, target: Path, options: tuple[object, ...]) -> Path:
    """A short signal as WAV with 16 bits.

    It has no silence before its first note, because it has to start at once.
    """
    filters = mix_filters(wav, options) + ":osf=s16:dither_method=triangular"
    programs.run(
        "ffmpeg",
        "-v",
        "error",
        "-y",
        *options,
        "-i",
        wav,
        "-af",
        filters,
        "-ar",
        RATE,
        "-c:a",
        "pcm_s16le",
        target,
    )
    return target


def mix_filters(wav: Path, skip: tuple[object, ...]) -> str:
    """The filters of ffmpeg that set the loudness."""
    gain = checks.LOUDNESS - measure.loudness(wav, *skip)[0]
    return (
        # some samples contain an offset or sound below 20 Hz
        f"{measure.HIGHPASS},volume={gain:.2f}dB,{measure.LIMITER}"
    )


class Part(NamedTuple):
    """What stands out in a part."""

    above: float  # the share of its energy above the sound effects
    level: float  # dBFS, of its loudest section
    section: str
    melody: list[float]  # its power in each section where a melody is heard


class Take(NamedTuple):
    """A piece as it was played, before its loudness is set."""

    raw: Path
    options: tuple[object, ...]  # how ffmpeg reads it from the first note
    parts: dict[str, Part]
    drums: list[str]


class Work(NamedTuple):
    """What a piece is played from."""

    piece: ModuleType
    score: Score
    folder: Path
    midi: Path
    spans: list[tuple[str, float, float]]  # the sections, in seconds of the output
    before: float  # seconds of silence before the first note
    tracks: Path | None  # where the sound of each part is kept

    def part(self, name: str, audio: Audio) -> Part:
        """What stands out in the sound of a part, which begins with the output."""
        if self.tracks:
            np.save(self.tracks / f"{name}.npy", audio.astype(np.float32))
        above = checks.shares(audio, RATE)[1]
        level, section = checks.loudest_section(audio, RATE, self.spans)
        melody = checks.melody_levels(audio, RATE, self.spans)
        return Part(above, level, section, melody)


def play(work: Work) -> Take:
    """Our own synthesizer plays the piece, sfizz the parts with recordings."""
    mix: studio.Mix = work.piece.MIX
    instruments = mix.recorded()
    work.score.write(work.midi, instruments)
    file = mido.MidiFile(work.midi)
    numbers = {instrument.part: at for at, instrument in enumerate(instruments)}
    skip = START - work.before

    def recorded(part: str) -> Audio:
        at = numbers[part]
        path = work.folder / f"instrument{at}.sfz"
        path.write_text(orchestra.text(instruments[at], libraries.FOLDER))
        audio = sampler.play(file.tracks[at], path, LEAD_IN)
        path.unlink()
        return audio

    audio, parts = studio.mix_down(
        work.score,
        mix,
        recorded,
        lambda part, audio: work.part(part, audio[round(skip * RATE) :]),
    )
    raw = work.folder / "mix.f32"
    audio.astype(np.float32).tofile(raw)
    drums = [
        part
        for part, track in mix.tracks.items()
        if isinstance(track.sound, synth.UNPITCHED)
        or (isinstance(track.sound, Instrument) and track.sound.drums)
    ]
    options = ("-f", "f32le", "-ac", 2, "-ar", RATE, "-ss", skip)
    return Take(raw, options, parts, drums)


def check(
    work: Work, take: Take, output: Path, seconds: tuple[float, float] | None
) -> list[str]:
    """Prints what was measured and returns why the piece fails."""
    level, peak = measure.loudness(output)
    audio = measure.samples(output)
    measured = checks.Measured(
        seconds=len(audio) / RATE,
        loudness=level,
        peak=peak,
        mono_loss=measure.mono_loss(audio),
        bass_mono_loss=measure.bass_mono_loss(audio, RATE),
        silence=checks.longest_silence(audio, RATE),
        end_level=checks.end_level(audio, RATE),
        passage=checks.repeated_bars(work.score.written()),
    )
    effects, above = checks.shares(audio, RATE)
    print(f"  {measured.seconds:.0f} s, {level} LUFS, true peak {peak} dBTP")
    print(
        f"  mono loss {measured.mono_loss:.1f} dB, "
        f"below {measure.BASS} Hz {measured.bass_mono_loss:.1f} dB"
    )
    repeats = (
        f", the same {checks.PASSAGE} bars heard at most {len(measured.passage)} times"
        if seconds
        else ""
    )
    print(
        f"  longest silence {measured.silence:.1f} s, "
        f"end {measured.end_level:.0f} dBFS{repeats}"
    )
    if seconds:
        report_edges(output, work.score, take.drums, measured.seconds)
        report_sections(audio, work.spans)
    print(f"  energy 1-4 kHz {effects:.1%}, above 4 kHz {above:.1%}")
    print(
        f"  {'part':<12}{'above 4 kHz':>12}  loudest section (before the mix is done)"
    )
    for name, part in take.parts.items():
        print(
            f"  {name:<12}{part.above:>12.1%}  {part.level:6.1f} dBFS in {part.section}"
        )
    if seconds:
        report_balance(take.parts, work.spans)
    return list(checks.failures(measured, seconds))


def report_edges(output: Path, score: Score, drums: list[str], seconds: float) -> None:
    """What is heard while one piece fades into another.

    docs/MUSIC_DIRECTION.md says what it may be.
    """
    first = score.sounding(0, EDGE - START, without=drums)
    last = score.sounding(seconds - EDGE - START, seconds, without=drums)
    print(
        f"  first {EDGE} s {measure.loudness(output, '-t', EDGE)[0]} LUFS, "
        f"notes {' '.join(first)}"
    )
    print(
        f"  last {EDGE} s {measure.loudness(output, '-sseof', -EDGE)[0]} LUFS, "
        f"notes {' '.join(last)}"
    )


def report_sections(audio: Audio, spans: list[tuple[str, float, float]]) -> None:
    """Prints the level and brightness of each section."""
    print(f"  {'section':<12}{'level':>12}{'1-4 kHz':>9}{'above':>7}")
    for name, start, end in spans:
        part = audio[int(start * RATE) : int(end * RATE)]
        effects, above = checks.shares(part, RATE)
        level = measure.decibels((part.astype(np.float64) ** 2).mean())
        print(f"  {name:<12}{level:>7.1f} dBFS{effects:>9.1%}{above:>7.1%}")


def report_balance(
    parts: dict[str, Part], spans: list[tuple[str, float, float]]
) -> None:
    """Prints which parts are heard in the range of the melodies, section by section."""
    low, high = checks.MELODY
    print(f"  {'section':<18}shares of the parts at {low}-{high} Hz")
    for number, (section, _, _) in enumerate(spans):
        powers = {name: part.melody[number] for name, part in parts.items()}
        total = sum(powers.values()) + 1e-20
        heard = sorted(powers, key=lambda name: -powers[name])
        shares = [
            f"{name} {powers[name] / total:.0%}"
            for name in heard
            if powers[name] >= HEARD * total
        ]
        print(f"  {section:<18}{', '.join(shares)}")


def render(name: str, *, tracks: bool = False) -> bool:
    """Returns whether the piece passed the checks.

    With tracks the sound of each part is kept for further measurements.
    """
    piece = importlib.import_module("pieces." + name.replace("-", "_"))
    signal = getattr(piece, "SIGNAL", False)
    folder = OUT / name
    folder.mkdir(parents=True, exist_ok=True)
    kept = folder / "tracks"
    shutil.rmtree(kept, ignore_errors=True)
    if tracks:
        kept.mkdir()
    score = piece.compose()
    before = 0 if signal else START
    spans = [
        (section, start - START + before, end - START + before)
        for section, start, end in score.section_times()
    ]
    midi = folder / f"{name}.mid"
    work = Work(piece, score, folder, midi, spans, before, kept if tracks else None)
    take = play(work)
    if signal:
        output = encode_signal(take.raw, folder / f"{name}.wav", take.options)
    else:
        output = encode(take.raw, folder, name, take.options)
        tags.write(output, tags.of_piece(name) | {"TIT2": piece.TITLE})
    print(f"{name}: {output}")
    seconds = None if signal else getattr(piece, "SECONDS", SECONDS)
    found = check(work, take, output, seconds)
    for problem in found:
        print(f"  FAILED: {problem}")
    take.raw.unlink()
    return not found


def main() -> None:
    """Renders the named pieces and fails if one does not pass the checks."""
    names = sorted(
        path.stem.replace("_", "-") for path in (HERE / "pieces").glob("*.py")
    )
    parser = argparse.ArgumentParser(
        description="Renders pieces of music to tools/music/out/."
    )
    parser.add_argument("piece", nargs="+", choices=names)
    parser.add_argument(
        "--tracks",
        action="store_true",
        help="keep the sound of each part as out/<piece>/tracks/<part>.npy",
    )
    arguments = parser.parse_args()
    passed = [render(name, tracks=arguments.tracks) for name in arguments.piece]
    sys.exit(0 if all(passed) else 1)


if __name__ == "__main__":
    main()

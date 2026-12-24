"""Turns the script of a piece into a checked file.

Run it as uv run python tools/music/render.py metropolis-night.

A piece becomes an MP3 file, a signal (SIGNAL = True) a WAV file. Python writes the MIDI
file, then Ardour plays and mixes a piece with INSTRUMENTS without its window, and our
own synthesizer (studio.py) one with a MIX. ffmpeg sets the loudness and encodes it. The
files are in tools/music/out/<piece>/. docs/MUSIC.md names what has to be installed.
"""

import argparse
import importlib
import re
import shutil
import subprocess
import sys
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from types import ModuleType
from typing import NamedTuple

import mido
import numpy as np

import checks
import programs
import session
import studio
import synth
import tags
from checks import Audio
from score import LEAD_IN, START, Instrument, Score

HERE = Path(__file__).resolve().parent
OUT = HERE / "out"
SOUNDFONT = Path("/usr/share/sounds/sf2/FluidR3_GM.sf2")
RATE = 48_000
# kbit/s of the MP3 file (maintainer decision of 2026-12-24): the music is most of the
# download, and 192 instead of 320 takes 40 % off it
BIT_RATE = 192
SECONDS = (240, 300)  # length of a piece; a script can name other limits as SECONDS
# seconds at both ends of a piece, in which another one is heard too (transition.py)
EDGE = 8
HEARD = 0.03  # the smallest share of a part that the report of the balance names
EXPORT_SECONDS, EXPORT_ATTEMPTS = (
    40,
    3,
)  # the export takes about 10 seconds, but sometimes blocks for good


def export(folder: Path, file: mido.MidiFile) -> Path:
    """Lets Ardour play the MIDI file and returns the WAV file with the lead-in."""
    work, wav = folder / "session", folder / "ardour.wav"
    shutil.rmtree(work, ignore_errors=True)
    tracks = len(session.tracks_for_ardour(file))
    programs.run(
        "ardour9-lua", HERE / "session.lua", work, SOUNDFONT, tracks, timeout=60
    )
    session.add_notes(work, file)
    for _ in range(EXPORT_ATTEMPTS):
        wav.unlink(missing_ok=True)
        if _exported(work, wav):
            return wav
        print("The export blocked, trying again")
    message = "ardour9-export blocked in every attempt"
    raise SystemExit(message)


def _exported(work: Path, wav: Path) -> bool:
    command = ("ardour9-export", "-b", "float", "-o", wav, work, "session")
    try:
        programs.run(*command, timeout=EXPORT_SECONDS)
    except subprocess.TimeoutExpired:
        return False
    return True


def loudness(path: object, *options: object) -> tuple[float, float]:
    """Integrated loudness in LUFS and true peak in dBTP."""
    report = programs.output(
        "ffmpeg",
        "-hide_banner",
        "-nostats",
        *options,
        "-i",
        path,
        "-af",
        "ebur128=peak=true",
        "-f",
        "null",
        "-",
    )
    summary = report[report.rindex("Summary:") :]
    return _value(summary, "I"), _value(summary, "Peak")


def _value(summary: str, label: str) -> float:
    found = re.search(label + r":\s+(-?[\d.]+)", summary)
    if found is None:
        message = f"ffmpeg reported no {label}:\n{summary}"
        raise SystemExit(message)
    return float(found[1])


def encode(
    wav: Path,
    folder: Path,
    name: str,
    options: tuple[object, ...] = ("-ss", LEAD_IN),
) -> Path:
    """Changes the loudness by a constant gain.

    Only the highest peaks are limited. The options tell ffmpeg how to read the sound;
    without them the lead-in of Ardour is cut off.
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


def encode_signal(
    wav: Path, target: Path, options: tuple[object, ...] = ("-ss", LEAD_IN + START)
) -> Path:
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
    gain = checks.LOUDNESS - loudness(wav, *skip)[0]
    return (
        # some samples contain an offset or sound below 20 Hz
        f"highpass=f=25,volume={gain:.2f}dB,aresample=192000,"
        f"alimiter=limit=0.82:attack=3:release=80:level=disabled:latency=1,aresample={RATE}"
    )


def samples(path: object, *options: object) -> Audio:
    """The stereo samples of a sound file."""
    command = [
        "ffmpeg",
        "-v",
        "error",
        *options,
        "-i",
        path,
        "-f",
        "f32le",
        "-ac",
        "2",
        "-ar",
        RATE,
        "-",
    ]
    audio = programs.run(*command).stdout
    return np.frombuffer(audio, np.float32).reshape(-1, 2)


def play_directly(folder: Path, file: mido.MidiFile, number: int, skip: float) -> Audio:
    """Plays one part with FluidSynth alone, without Ardour."""
    single = mido.MidiFile(ticks_per_beat=file.ticks_per_beat)
    single.tracks += [
        mido.MidiTrack([mido.MetaMessage("set_tempo", tempo=mido.bpm2tempo(120))]),
        file.tracks[number],
    ]
    midi, wav = folder / f"part{number}.mid", folder / f"part{number}.wav"
    single.save(midi)
    options = ("-ni", "-R", "0", "-C", "0", "-g", "0.35", "-r", RATE, "-O", "float")
    programs.run("fluidsynth", *options, "-F", wav, SOUNDFONT, midi)
    audio = samples(wav, "-ss", skip)
    midi.unlink()
    wav.unlink()
    return audio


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
    difference: list[float]  # dB, between Ardour and FluidSynth alone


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


def by_ardour(work: Work) -> Take:
    """Ardour plays the piece, and FluidSynth each part alone for comparison."""
    instruments: list[Instrument] = work.piece.INSTRUMENTS
    work.score.write(work.midi, instruments)
    file = mido.MidiFile(work.midi)
    wav = export(work.folder, file)
    shutil.rmtree(work.folder / "session")
    skip = LEAD_IN + START - work.before

    def part(number: int) -> tuple[Audio, Part]:
        audio = play_directly(work.folder, file, number, skip)
        return audio, work.part(instruments[number].part, audio)

    with ThreadPoolExecutor(3) as pool:
        parts = list(pool.map(part, range(len(file.tracks))))
    direct = np.zeros((max(len(audio) for audio, _ in parts), 2), np.float32)
    for audio, _ in parts:
        direct[: len(audio)] += audio
    return Take(
        wav,
        ("-ss", skip),
        {
            instrument.part: found
            for instrument, (_, found) in zip(instruments, parts, strict=True)
        },
        [instrument.part for instrument in instruments if instrument.drums],
        checks.deviation(samples(wav, "-ss", skip), direct, RATE),
    )


def by_studio(work: Work) -> Take:
    """Our own synthesizer plays the piece, FluidSynth the parts of the soundfont."""
    mix: studio.Mix = work.piece.MIX
    instruments = mix.soundfont()
    work.score.write(work.midi, instruments)
    file = mido.MidiFile(work.midi)
    numbers = {instrument.part: at for at, instrument in enumerate(instruments)}
    skip = START - work.before
    audio, parts = studio.mix_down(
        work.score,
        mix,
        lambda part: play_directly(work.folder, file, numbers[part], LEAD_IN),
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
    return Take(raw, options, parts, drums, [])


def check(
    work: Work, take: Take, output: Path, seconds: tuple[float, float] | None
) -> list[str]:
    """Prints what was measured and returns why the piece fails."""
    level, peak = loudness(output)
    audio = samples(output)
    measured = checks.Measured(
        seconds=len(audio) / RATE,
        loudness=level,
        peak=peak,
        mono_loss=checks.mono_loss(audio),
        bass_mono_loss=checks.bass_mono_loss(audio, RATE),
        silence=checks.longest_silence(audio, RATE),
        end_level=checks.end_level(audio, RATE),
        passage=checks.repeated_bars(work.score.written()),
        deviation=max(take.difference, default=0),
    )
    effects, above = checks.shares(audio, RATE)
    print(f"  {measured.seconds:.0f} s, {level} LUFS, true peak {peak} dBTP")
    print(
        f"  mono loss {measured.mono_loss:.1f} dB, "
        f"below {checks.BASS} Hz {measured.bass_mono_loss:.1f} dB"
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
    if take.difference:
        median, highest = np.median(take.difference), max(take.difference)
        print(
            f"  Ardour against FluidSynth alone: median {median:.1f} dB, "
            f"highest {highest:.1f} dB"
        )
    return list(checks.failures(measured, seconds))


def report_edges(output: Path, score: Score, drums: list[str], seconds: float) -> None:
    """What is heard while one piece fades into another.

    docs/MUSIC_DIRECTION.md says what it may be.
    """
    first = score.sounding(0, EDGE - START, without=drums)
    last = score.sounding(seconds - EDGE - START, seconds, without=drums)
    print(
        f"  first {EDGE} s {loudness(output, '-t', EDGE)[0]} LUFS, "
        f"notes {' '.join(first)}"
    )
    print(
        f"  last {EDGE} s {loudness(output, '-sseof', -EDGE)[0]} LUFS, "
        f"notes {' '.join(last)}"
    )


def report_sections(audio: Audio, spans: list[tuple[str, float, float]]) -> None:
    """Prints the level and brightness of each section."""
    print(f"  {'section':<12}{'level':>12}{'1-4 kHz':>9}{'above':>7}")
    for name, start, end in spans:
        part = audio[int(start * RATE) : int(end * RATE)]
        effects, above = checks.shares(part, RATE)
        level = checks.decibels((part.astype(np.float64) ** 2).mean())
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
    take = by_studio(work) if hasattr(piece, "MIX") else by_ardour(work)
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

"""Turns the script of a piece into a checked MP3 file, or of a signal (SIGNAL = True) into a WAV file: python3 tools/music/render.py village-day

Python writes the MIDI file, Ardour plays and mixes it without its window, and ffmpeg sets the loudness and encodes it.
The files are in tools/music/out/<piece>/. docs/MUSIC.md names what has to be installed.
"""

import argparse
import importlib
import re
import shutil
import subprocess
import sys
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import mido
import numpy as np

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE / "pieces")]

import checks  # noqa: E402
import session  # noqa: E402
from score import LEAD_IN, START  # noqa: E402

SOUNDFONT = Path("/usr/share/sounds/sf2/FluidR3_GM.sf2")
RATE = 48_000
SECONDS = (240, 300)  # length of a piece; a script can name other limits as SECONDS
EDGE = 8  # seconds at both ends of a piece, in which another one is heard too (transition.py)
EXPORT_SECONDS, EXPORT_ATTEMPTS = 40, 3  # the export takes about 10 seconds, but sometimes blocks for good


def run(*command, timeout=120, cwd=None):
    result = subprocess.run([str(word) for word in command], capture_output=True, text=True, timeout=timeout, cwd=cwd)
    if result.returncode:
        raise SystemExit(f"{command[0]} failed:\n{result.stdout[-2000:]}{result.stderr[-2000:]}")
    return result.stdout + result.stderr


def export(folder, file):
    """Lets Ardour play the MIDI file and returns the WAV file with the lead-in."""
    work, wav = folder / "session", folder / "ardour.wav"
    shutil.rmtree(work, ignore_errors=True)
    tracks = len(session.tracks_for_ardour(file))
    run("ardour9-lua", HERE / "session.lua", work, SOUNDFONT, tracks, timeout=60)
    session.add_notes(work, file)
    for _ in range(EXPORT_ATTEMPTS):
        wav.unlink(missing_ok=True)
        try:
            run("ardour9-export", "-b", "float", "-o", wav, work, "session", timeout=EXPORT_SECONDS)
            return wav
        except subprocess.TimeoutExpired:
            print("The export blocked, trying again")
    raise SystemExit("ardour9-export blocked in every attempt")


def loudness(path, *options):
    """Integrated loudness in LUFS and true peak in dBTP."""
    report = run(
        "ffmpeg", "-hide_banner", "-nostats", *options, "-i", path, "-af", "ebur128=peak=true", "-f", "null", "-"
    )
    summary = report[report.rindex("Summary:") :]
    return tuple(float(re.search(label + r":\s+(-?[\d.]+)", summary)[1]) for label in ("I", "Peak"))


def encode(wav, title, folder, name):
    """Cuts off the lead-in and changes the loudness by a constant gain; only the highest peaks are limited."""
    skip = ("-ss", LEAD_IN)
    filters = mix_filters(wav, skip)
    source = ("ffmpeg", "-v", "error", "-y", *skip, "-i", wav, "-af", filters, "-ar", RATE)
    mp3 = folder / f"{name}.mp3"
    run(*source, "-c:a", "pcm_s24le", folder / f"{name}.wav")
    tags = ("-metadata", f"title={title}", "-metadata", "album=Micropolis")
    run(*source, "-c:a", "libmp3lame", "-b:a", "320k", "-compression_level", 0, *tags, mp3)
    return mp3


def encode_signal(wav, target):
    """A short signal as WAV with 16 bits, without the silence before its first note, because it has to start at once."""
    skip = ("-ss", LEAD_IN + START)
    filters = mix_filters(wav, skip) + ":osf=s16:dither_method=triangular"
    run("ffmpeg", "-v", "error", "-y", *skip, "-i", wav, "-af", filters, "-ar", RATE, "-c:a", "pcm_s16le", target)
    return target


def mix_filters(wav, skip):
    gain = checks.LOUDNESS - loudness(wav, *skip)[0]
    return (
        f"highpass=f=25,volume={gain:.2f}dB,aresample=192000,"  # some samples contain an offset or sound below 20 Hz
        f"alimiter=limit=0.82:attack=3:release=80:level=disabled:latency=1,aresample={RATE}"
    )


def samples(path, *options):
    command = ["ffmpeg", "-v", "error", *options, "-i", path, "-f", "f32le", "-ac", "2", "-ar", RATE, "-"]
    audio = subprocess.run([str(word) for word in command], capture_output=True, check=True).stdout
    return np.frombuffer(audio, np.float32).reshape(-1, 2)


def play_directly(folder, file, number, skip):
    """Plays one part with FluidSynth alone, without Ardour."""
    single = mido.MidiFile(ticks_per_beat=file.ticks_per_beat)
    single.tracks += [mido.MidiTrack([mido.MetaMessage("set_tempo", tempo=mido.bpm2tempo(120))]), file.tracks[number]]
    midi, wav = folder / f"part{number}.mid", folder / f"part{number}.wav"
    single.save(midi)
    options = ("-ni", "-R", "0", "-C", "0", "-g", "0.35", "-r", RATE, "-O", "float")
    run("fluidsynth", *options, "-F", wav, SOUNDFONT, midi)
    audio = samples(wav, "-ss", skip)
    midi.unlink()
    wav.unlink()
    return audio


def check(output, wav, folder, file, score, instruments, seconds):
    """Prints what was measured and returns why the piece fails."""
    skip = LEAD_IN if seconds else LEAD_IN + START
    lead = START if seconds else 0
    spans = [(name, start - START + lead, end - START + lead) for name, start, end in score.section_times()]

    def part(number):
        audio = play_directly(folder, file, number, skip)
        return audio, checks.shares(audio, RATE)[1], checks.loudest_section(audio, RATE, spans)

    with ThreadPoolExecutor(3) as pool:
        parts = list(pool.map(part, range(len(file.tracks))))
    direct = np.zeros((max(len(audio) for audio, _, _ in parts), 2), np.float32)
    for audio, _, _ in parts:
        direct[: len(audio)] += audio
    difference = checks.deviation(samples(wav, "-ss", skip), direct, RATE)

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
        passage=checks.repeated_bars(score.written()),
        deviation=max(difference),
    )
    effects, above = checks.shares(audio, RATE)
    print(f"  {measured.seconds:.0f} s, {level} LUFS, true peak {peak} dBTP")
    print(f"  mono loss {measured.mono_loss:.1f} dB, below {checks.BASS} Hz {measured.bass_mono_loss:.1f} dB")
    repeats = f", the same {checks.PASSAGE} bars heard at most {len(measured.passage)} times" if seconds else ""
    print(f"  longest silence {measured.silence:.1f} s, end {measured.end_level:.0f} dBFS{repeats}")
    if seconds:
        report_edges(output, score, instruments, measured.seconds)
        report_sections(audio, spans)
    print(f"  energy 1-4 kHz {effects:.1%}, above 4 kHz {above:.1%}")
    print(f"  {'part':<12}{'above 4 kHz':>12}  loudest section (FluidSynth alone)")
    for instrument, (_, share, (loudest, section)) in zip(instruments, parts):
        print(f"  {instrument.part:<12}{share:>12.1%}  {loudest:6.1f} dBFS in {section}")
    print(f"  Ardour against FluidSynth alone: median {np.median(difference):.1f} dB, highest {max(difference):.1f} dB")
    return list(checks.failures(measured, seconds))


def report_edges(output, score, instruments, seconds):
    """What is heard while one piece fades into another; docs/MUSIC_DIRECTION.md says what it may be."""
    drums = [instrument.part for instrument in instruments if instrument.drums]
    first = score.sounding(0, EDGE - START, without=drums)
    last = score.sounding(seconds - EDGE - START, seconds, without=drums)
    print(f"  first {EDGE} s {loudness(output, '-t', EDGE)[0]} LUFS, notes {' '.join(first)}")
    print(f"  last {EDGE} s {loudness(output, '-sseof', -EDGE)[0]} LUFS, notes {' '.join(last)}")


def report_sections(audio, spans):
    print(f"  {'section':<12}{'level':>12}{'1-4 kHz':>9}{'above':>7}")
    for name, start, end in spans:
        part = audio[int(start * RATE) : int(end * RATE)]
        effects, above = checks.shares(part, RATE)
        level = checks.decibels((part.astype(np.float64) ** 2).mean())
        print(f"  {name:<12}{level:>7.1f} dBFS{effects:>9.1%}{above:>7.1%}")


def render(name):
    """Returns whether the piece passed the checks."""
    piece = importlib.import_module(name.replace("-", "_"))
    signal = getattr(piece, "SIGNAL", False)
    folder = HERE / "out" / name
    folder.mkdir(parents=True, exist_ok=True)
    midi = folder / f"{name}.mid"
    score = piece.compose()
    score.write(midi, piece.INSTRUMENTS)
    file = mido.MidiFile(midi)
    wav = export(folder, file)
    if signal:
        output = encode_signal(wav, folder / f"{name}.wav")
    else:
        output = encode(wav, piece.TITLE, folder, name)
    print(f"{name}: {output}")
    seconds = None if signal else getattr(piece, "SECONDS", SECONDS)
    found = check(output, wav, folder, file, score, piece.INSTRUMENTS, seconds)
    for problem in found:
        print(f"  FAILED: {problem}")
    wav.unlink()
    shutil.rmtree(folder / "session")
    return not found


def main():
    names = sorted(path.stem.replace("_", "-") for path in (HERE / "pieces").glob("*.py"))
    parser = argparse.ArgumentParser(description="Renders pieces of music to tools/music/out/.")
    parser.add_argument("piece", nargs="+", choices=names)
    passed = [render(name) for name in parser.parse_args().piece]
    sys.exit(0 if all(passed) else 1)


if __name__ == "__main__":
    main()

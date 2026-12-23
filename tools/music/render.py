"""Turns the script of a piece into a checked MP3 file: python3 tools/music/render.py village-day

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

import session  # noqa: E402
from score import LEAD_IN  # noqa: E402

SOUNDFONT = Path("/usr/share/sounds/sf2/FluidR3_GM.sf2")
RATE = 48_000
LOUDNESS = -17  # LUFS, leaves headroom for the sound effects of the game
LOUDNESS_TOLERANCE = 1
MAX_PEAK = -1  # dBTP, of the MP3, because encoding raises peaks
MAX_MONO_LOSS = 3  # dB
MAX_DEVIATION = 4  # dB, the good renders stayed below 2, one with a wrong instrument was above 20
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
    gain = LOUDNESS - loudness(wav, *skip)[0]
    filters = (
        f"highpass=f=25,volume={gain:.2f}dB,aresample=192000,"  # some samples contain an offset or sound below 20 Hz
        f"alimiter=limit=0.82:attack=3:release=80:level=disabled:latency=1,aresample={RATE}"
    )
    source = ("ffmpeg", "-v", "error", "-y", *skip, "-i", wav, "-af", filters, "-ar", RATE)
    mp3 = folder / f"{name}.mp3"
    run(*source, "-c:a", "pcm_s24le", folder / f"{name}.wav")
    tags = ("-metadata", f"title={title}", "-metadata", "album=Micropolis")
    run(*source, "-c:a", "libmp3lame", "-b:a", "320k", "-compression_level", 0, *tags, mp3)
    return mp3


def samples(path, *options):
    command = ["ffmpeg", "-v", "error", *options, "-i", path, "-f", "f32le", "-ac", "2", "-ar", RATE, "-"]
    audio = subprocess.run([str(word) for word in command], capture_output=True, check=True).stdout
    return np.frombuffer(audio, np.float32).reshape(-1, 2)


def play_directly(folder, file, number):
    """Plays one part with FluidSynth alone, without Ardour."""
    single = mido.MidiFile(ticks_per_beat=file.ticks_per_beat)
    single.tracks += [mido.MidiTrack([mido.MetaMessage("set_tempo", tempo=mido.bpm2tempo(120))]), file.tracks[number]]
    midi, wav = folder / f"part{number}.mid", folder / f"part{number}.wav"
    single.save(midi)
    options = ("-ni", "-R", "0", "-C", "0", "-g", "0.35", "-r", RATE, "-O", "float")
    run("fluidsynth", *options, "-F", wav, SOUNDFONT, midi)
    audio = samples(wav, "-ss", LEAD_IN)
    midi.unlink()
    wav.unlink()
    return audio


def deviation(ardour, direct):
    """By how many dB the spectra differ, for a window of two seconds in every four.

    A wrong instrument shows in no other check: Ardour loses the program of a part or leaves the part out.
    """
    size = 2 * RATE
    frequencies = np.fft.rfftfreq(size, 1 / RATE)
    edges = [80 * 2 ** (third / 3) for third in range(22)]
    window = np.hanning(size)

    def bands(audio, start):
        power = np.abs(np.fft.rfft(audio[start : start + size].mean(1) * window)) ** 2
        sums = [power[(frequencies >= a) & (frequencies < b)].sum() for a, b in zip(edges, edges[1:])]
        return 10 * np.log10(np.array(sums) + 1e-9)

    result = []
    for start in range(size, min(len(ardour), len(direct)) - 4 * size, 2 * size):
        first, second = bands(ardour, start), bands(direct, start)
        audible = second > second.max() - 35
        result.append(float(np.std((first - second)[audible])))
    return result


def problems(mp3, wav, folder, file):
    level, peak = loudness(mp3)
    audio = samples(mp3)
    mono_loss = -10 * np.log10((audio.mean(1) ** 2).mean() / (audio**2).mean())
    with ThreadPoolExecutor(3) as pool:
        parts = list(pool.map(lambda number: play_directly(folder, file, number), range(len(file.tracks))))
    direct = np.zeros((max(map(len, parts)), 2), np.float32)
    for part in parts:
        direct[: len(part)] += part
    difference = deviation(samples(wav, "-ss", LEAD_IN), direct)
    print(f"  {len(audio) / RATE:.0f} s, {level} LUFS, true peak {peak} dBTP, mono loss {mono_loss:.1f} dB")
    print(f"  Ardour against FluidSynth alone: median {np.median(difference):.1f} dB, highest {max(difference):.1f} dB")
    if abs(level - LOUDNESS) > LOUDNESS_TOLERANCE:
        yield f"loudness {level} LUFS instead of {LOUDNESS}"
    if peak > MAX_PEAK:
        yield f"true peak {peak} dBTP is above {MAX_PEAK}"
    if mono_loss > MAX_MONO_LOSS:
        yield f"loses {mono_loss:.1f} dB in mono"
    if max(difference) > MAX_DEVIATION:
        yield "a part is missing or has a wrong instrument in the render of Ardour"


def render(name):
    """Returns whether the piece passed the checks."""
    piece = importlib.import_module(name.replace("-", "_"))
    folder = HERE / "out" / name
    folder.mkdir(parents=True, exist_ok=True)
    midi = folder / f"{name}.mid"
    piece.compose().write(midi, piece.INSTRUMENTS)
    file = mido.MidiFile(midi)
    wav = export(folder, file)
    mp3 = encode(wav, piece.TITLE, folder, name)
    print(mp3)
    found = list(problems(mp3, wav, folder, file))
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

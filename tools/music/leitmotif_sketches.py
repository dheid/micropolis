"""Eight disguises of the leitmotif G A B D as short phrases for piano.

uv run python tools/music/leitmotif_sketches.py

Writes one MP3 file with the plain motif first and prints when each sketch begins. The
sketches are no pieces of the game; docs/MUSIC_DIRECTION.md says where each disguise is
used. FluidSynth plays them alone, with its soundfont.
"""

from pathlib import Path
from typing import NamedTuple

import numpy as np

import measure
import programs
import render
from measure import Audio
from score import BEATS, LEAD_IN, PEDAL, START, Instrument, Score, Touch, melody

MOTIF = "G4 .5 A4 .5 B4 1 D5 2"
PIANO = Instrument("piano", 0, 100, 64)
PAUSE = 2  # seconds between the sketches
RINGING = 2  # seconds after the last bar, in which its chord dies away
SILENCE = 1e-3  # -60 dBFS
ROLL = 0.03  # beats between the notes of a chord
ROOM = (
    "-R",
    1,
    "-o",
    "synth.reverb.room-size=0.5",
    "-o",
    "synth.reverb.level=0.35",
    "-C",
    0,
)


class Sketch(NamedTuple):
    """One disguise of the motif, with its tempo, chords and voices."""

    disguise: str
    tempo: int
    chords: str  # the pedal is changed with them
    voices: list[
        tuple[int, str]
    ]  # (velocity, melody as in score.melody(); C4+E4 is a chord)
    swing: float = 0.05


SKETCHES = [
    Sketch(
        "the plain motif, in the foreground as only the start music may state it",
        84,
        "G|Em7|Cadd6 Am7|D7|G",
        [
            (
                68,
                (
                    f"{MOTIF}|E5 1 D5 .5 B4 .5 G4 2|A4 1 B4 .5 C5 .5 E5 1 C5 1|"
                    "B4 1.5 A4 .5 F#4 1 A4 1|G4 4"
                ),
            ),
            (
                54,
                """\
G2 .5 D3 .5 B3 .5 D3 .5 A3 .5 D3 .5 B3 .5 D3 .5
E2 .5 B2 .5 G3 .5 B2 .5 D3 .5 B2 .5 G3 .5 B2 .5
C3 .5 G3 .5 E4 .5 G3 .5 A2 .5 E3 .5 G3 .5 E3 .5
D3 .5 A3 .5 C4 .5 A3 .5 D3 .5 A3 .5 C4 .5 A3 .5
G2+D3+B3 4""",
            ),
        ],
    ),
    Sketch(
        "in the bass, in slow and even half notes, under another melody",
        80,
        "G Am7|G/B D7|Cmaj7 Cm6|G/D D7|G",
        [
            (
                66,
                """\
r 1 D5 1 C5 1 E5 1|D5 1 G5 1 F#5 1 C5 1
B4 1 E5 1 Eb5 1.5 C5 .5|D5 1 B4 1 A4 1.5 F#4 .5|G4 4""",
            ),
            (66, "G2 2 A2 2|B2 2 D3 2|C3 2 C3 2|D3 2 D2 2|G2 4"),
            (
                50,
                """\
r 1 B3+D4 1 r 1 C4+G4 1|r 1 D4+G4 1 r 1 A3+C4 1
r 1 E4+G4 1 r 1 Eb4+G4 1|r 1 B3+G4 1 r 1 A3+C4 1|B3+D4 4""",
            ),
        ],
    ),
    Sketch(
        "in a middle voice, one note in each bar, between the melody and the bass",
        88,
        "Cmaj7|D|Em7|Bm7|Em9",
        [
            (
                66,
                """\
E5 1.5 D5 .5 B4 2|F#5 1.5 E5 .5 A4 2
G5 1 F#5 1 D5 1 B4 1|A4 1 B4 1 F#5 1 D5 1|E5 4""",
            ),
            (60, "G3 4|A3 4|B3 4|D4 4|r 4"),
            (58, "C2 1 G2 3|D2 1 A2 3|E2 1 B2 3|B1 1 F#2 3|E2 1 B2+G3+B3 3"),
            (46, "r 1 E4 3|r 1 F#4 3|r 1 G4 3|r 1 F#4 3|r 4"),
        ],
    ),
    Sketch(
        "in a syncopated rhythm over other chords, where its notes are the seventh, "
        "root, ninth and eleventh",
        100,
        "Am9|D9|Gmaj9|E7b9|Am7 D9|G",
        [
            (
                66,
                """\
r .5 G4 .5 A4 1 B4 .5 D5 1.5|C5 .5 A4 .5 F#4 1.5 E4 .5 F#4 1
r .5 F#4 .5 A4 1 B4 .5 D5 1.5|D5 .5 B4 .5 G#4 2 r 1
C5 1 B4 .5 A4 .5 F#4 1 E4 1|A4 .5 G4 3.5""",
            ),
            (
                60,
                """\
A2 1.5 E3 .5 E3 1.5 A2 .5|D3 1.5 A2 .5 A2 1.5 D3 .5
G2 1.5 D3 .5 D3 1.5 G2 .5|E2 1.5 B2 .5 B2 1.5 E2 .5|A2 2 D3 2|G2 4""",
            ),
            (
                50,
                """\
G3+C4+E4 1 r .5 G3+C4+E4 1 r .5 G3+C4+E4 1|F#3+C4+E4 1 r .5 F#3+C4+E4 1 r .5 F#3+C4 1
F#3+B3+D4 1 r .5 F#3+B3+D4 1 r .5 F#3+B3+D4 1
G#3+D4+F4 1 r .5 G#3+D4+F4 1 r .5 G#3+D4+F4 1
G3+C4 1 r 1 F#3+C4 1 r 1|D3+B3+D4 4""",
            ),
        ],
        swing=0,
    ),
    Sketch(
        "as the first notes of a longer line in quick eighths, which runs on to its "
        "peak without resting on them",
        92,
        "Em7|A7/C#|Cadd6|D9sus|G",
        [
            (
                66,
                """\
G4 .5 A4 .5 B4 .5 D5 .5 E5 .5 G5 .5 F#5 .5 E5 .5|C#5 1 E5 .5 G5 .5 B5 1 A5 1
G5 .5 E5 .5 D5 .5 B4 .5 E5 1 D5 1|C5 .5 A4 .5 G4 .5 E4 .5 A4 2|B4 4""",
            ),
            (
                54,
                """\
E2 1.5 G3+D4 .5 G3+D4 2|C#3 1.5 G3+E4 .5 G3+E4 2
C3 1.5 G3+E4 .5 G3+E4 2|D3 1.5 G3+C4 .5 G3+C4 2|G2 1 D3+A3+D4 3""",
            ),
        ],
        swing=0.09,
    ),
    Sketch(
        "as the top notes of the broken chords, one in each half bar, below a slow "
        "melody",
        66,
        "C D|Em7 G/B|C Cm6|G",
        [
            (66, "E5 2 F#5 1 E5 1|G5 1 B5 1 A5 1 G5 1|E5 2 Eb5 1 D5 1|D5 4"),
            (58, "r 1.5 G4 .5 r 1.5 A4 .5|r 1.5 B4 .5 r 1.5 D5 .5|r 4|r 4"),
            (
                52,
                """\
C3 .5 G3 .5 E4 1 D3 .5 A3 .5 D4 1|E3 .5 G3 .5 E4 1 B2 .5 G3 .5 D4 1
C3 .5 G3 .5 E4 .5 G4 .5 C3 .5 G3 .5 Eb4 .5 A4 .5|G2 .5 D3 .5 B3 .5 G4 2.5""",
            ),
        ],
    ),
    Sketch(
        "backwards and slowly, D B A G, as the close of another melody",
        80,
        "Am7|D7|G/B Em7|Cm6|G",
        [
            (66, "E5 1.5 C5 .5 B4 1 C5 1|A4 1 C5 1 F#5 1.5 E5 .5|D5 2 B4 2|A4 4|G4 4"),
            (
                52,
                """\
A2 .5 E3 .5 C4 .5 E3 .5 G3 1 E3 1|D3 .5 A3 .5 C4 .5 A3 .5 F#3 1 A3 1
B2 .5 G3 .5 D4 .5 G3 .5 E3 .5 G3 .5 D4 .5 G3 .5
C3 .5 G3 .5 Eb4 .5 G3 .5 C3 .5 G3 .5 Eb4 1
G2+D3+B3 4""",
            ),
        ],
    ),
    Sketch(
        "in minor, low and short, E F# G B, until the last bars turn it to G major "
        "(for the disasters)",
        104,
        "Em9|F|B7|C D|G|G",
        [
            (
                64,
                """\
r 4|r 4|B4 .5 D#5 .5 F#5 1 A5 1.5 F#5 .5
E5 1 G5 1 F#5 1 D5 1|G4 .5 A4 .5 B4 1 D5 2|G5 4""",
            ),
            (
                70,
                """\
E3 .5 F#3 .5 G3 1 B3 2|F3 .5 G3 .5 A3 1 C4 2|B2 1 r 1 B2 1 r 1
C3 2 D3 2|G2 1 D3+B3 3|G2 4""",
            ),
            (
                54,
                """\
r 2 r .5 E4+G4 .5 r .5 E4+G4 .5|r 2 r .5 F4+A4 .5 r .5 F4+A4 .5
r .5 A3+D#4 .5 r 1 r .5 A3+D#4 .5 r 1|G3+C4 2 A3+D4 2|r 4|D3+B3+D4 4""",
            ),
        ],
    ),
    Sketch(
        "divided: G A low, then B D as a bell two octaves higher, both in the rests "
        "of the melody",
        84,
        "Em9|Cmaj7|Am9|D7|G",
        [
            (
                66,
                (
                    "B4 1 F#5 1 r 2|E5 1.5 D5 .5 r 2|C5 1 B4 1 A4 1 E4 1|"
                    "F#4 1 A4 1 C5 2|"
                    "B4 4"
                ),
            ),
            (64, "r 2 G3 .5 A3 1.5|r 4|r 4|r 4|r 4"),
            (54, "r 4|r 2 B5 .5 D6 1.5|r 4|r 4|r 2 D6 2"),
            (54, "E2 1 B2+D4 3|C3 1 G3+E4 3|A2 1 G3+C4 3|D3 1 F#3+C4 3|G2 1 D3+B3 3"),
        ],
    ),
]


def compose(sketch: Sketch) -> Score:
    """The notes of a sketch, with the pedal that joins its chords."""
    score = Score(
        [("sketch", sketch.chords)],
        lambda bar, bars: slowing(sketch.tempo, bar, bars),
        sketch.swing,
        1973,
    )
    for velocity, text in sketch.voices:
        for finger, line in enumerate(split_chords(text)):
            score.line("piano", 0, line, velocity, Touch(late=finger * ROLL))
    for bar in range(len(score.bars)):
        for _, _, at, _ in score.chords(
            bar
        ):  # the pedal of the last chord stays down, so that it dies away
            change = score.seconds(bar * BEATS + at)
            score.control("piano", max(0, change - 0.03), PEDAL, 0)
            score.control("piano", change + 0.06, PEDAL, 100)
    end = score.seconds(len(score.bars) * BEATS) + RINGING
    score.control(
        "piano", end, PEDAL, 0
    )  # FluidSynth stops at the last event of the file
    return score


def slowing(tempo: float, bar: float, bars: int) -> float:
    """The last two bars slow down a little, as a pianist would play them."""
    return tempo * (1 - 0.1 * max(0, min(1, (bar - bars + 2) / 2)))


def split_chords(text: str) -> list[str]:
    """One melody per note of the chords, because Score.line() plays one voice."""
    size = 1 + max(name.count("+") for _, _, name, _ in melody(text))

    def voice(word: str, finger: int) -> str:
        notes = word.split("+")
        return notes[finger] if finger < len(notes) else "r"

    return [
        "|".join(
            " ".join(
                voice(word, finger) if number % 2 == 0 else word
                for number, word in enumerate(bar.split())
            )
            for bar in text.replace("\n", "|").split("|")
        )
        for finger in range(size)
    ]


def play(sketch: Sketch, folder: Path) -> Audio:
    """The sound of a sketch from its first note until the last one has died away."""
    score, midi, wav = compose(sketch), folder / "sketch.mid", folder / "sketch.wav"
    score.write(midi, [PIANO])
    programs.run(
        "fluidsynth",
        "-ni",
        *ROOM,
        "-g",
        0.5,
        "-r",
        measure.RATE,
        "-O",
        "float",
        "-F",
        wav,
        programs.SOUNDFONT,
        midi,
    )
    length = score.seconds(len(score.bars) * BEATS) + RINGING
    audio = measure.samples(wav, "-ss", LEAD_IN + START, "-t", length).copy()
    midi.unlink()
    wav.unlink()
    fade = int(RINGING * measure.RATE)
    audio[-fade:] *= np.linspace(1, 0, fade, dtype=np.float32)[:, None] ** 2
    sounding = np.flatnonzero(np.abs(audio).max(1) > SILENCE * np.abs(audio).max())
    return audio[: sounding[-1] + 1]


def main() -> None:
    """Writes all sketches into one MP3 file and prints when each begins."""
    folder = render.OUT / "leitmotif"
    folder.mkdir(parents=True, exist_ok=True)
    parts, at = [], 0.0
    for number, sketch in enumerate(SKETCHES):
        audio = play(sketch, folder)
        print(
            f"{number}  {at // 60:.0f}:{at % 60:04.1f}  "
            f"{len(audio) / measure.RATE:4.1f} s  {sketch.disguise}"
        )
        parts += [audio, np.zeros((PAUSE * measure.RATE, 2), np.float32)]
        at += len(audio) / measure.RATE + PAUSE
    raw, target = folder / "sketches.f32", folder / "leitmotif-sketches.mp3"
    np.concatenate(parts[:-1]).tofile(raw)
    source = ("-f", "f32le", "-ac", 2, "-ar", measure.RATE)
    wav = folder / "sketches.wav"
    programs.run(
        "ffmpeg", "-v", "error", "-y", *source, "-i", raw, "-c:a", "pcm_f32le", wav
    )
    options = (
        "-c:a",
        "libmp3lame",
        "-b:a",
        "320k",
        "-metadata",
        "title=Leitmotif sketches",
    )
    programs.run(
        "ffmpeg",
        "-v",
        "error",
        "-y",
        "-i",
        wav,
        "-af",
        render.mix_filters(wav, ()),
        *options,
        target,
    )
    raw.unlink()
    wav.unlink()
    level, peak = measure.loudness(target)
    print(f"{target}\n  {level} LUFS, true peak {peak} dBTP")


if __name__ == "__main__":
    main()

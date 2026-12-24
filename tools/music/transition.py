"""Writes a preview of one rendered piece fading into another.

uv run python tools/music/transition.py start metropolis-night

As the player of the game does it (#157): the next piece starts 8 seconds before the end
of the playing one and fades in with equal power. The playing one is not faded, so that
its ending and its reverb ring out in full. With --at the first piece is cut off there,
as the start music when a game begins: it fades out while the next one fades in.
"""

import argparse
from pathlib import Path

import measure
import programs
import render

FADE = 8  # seconds
FADE_OUT = 4  # seconds, of the start music when a game begins
CONTEXT = 40  # seconds of each piece in the preview


def preview(first: Path, second: Path, target: Path, context: int = CONTEXT) -> Path:
    """The first file with the second one fading in at its end.

    The last seconds of the first one, overlapping by 8 seconds.
    """
    filters = (
        f"[1]afade=t=in:d={FADE}:curve=qsin,"
        f"adelay={(context - FADE) * 1000}:all=1[next];"
        "[0][next]amix=inputs=2:duration=longest:normalize=0"
    )
    inputs = ("-sseof", -context, "-i", first, "-t", context, "-i", second)
    return _mix(inputs, filters, target)


def beginning(
    first: Path, second: Path, target: Path, at: float, context: int = CONTEXT // 2
) -> Path:
    """The first file fading out from a time on, while the second one fades in."""
    filters = (
        f"[0]afade=t=out:st={context}:d={FADE_OUT}:curve=qsin[last];"
        f"[1]afade=t=in:d={FADE}:curve=qsin,adelay={context * 1000}:all=1[next];"
        "[last][next]amix=inputs=2:duration=longest:normalize=0"
    )
    played = ("-ss", at - context, "-t", context + FADE_OUT, "-i", first)
    return _mix((*played, "-t", 2 * context, "-i", second), filters, target)


def _mix(inputs: tuple[object, ...], filters: str, target: Path) -> Path:
    programs.run(
        "ffmpeg",
        "-v",
        "error",
        "-y",
        *inputs,
        "-filter_complex",
        filters,
        "-b:a",
        "320k",
        target,
    )
    return target


def rendered(name: str) -> Path:
    """The MP3 file of a rendered piece."""
    path = render.OUT / name / f"{name}.mp3"
    if not path.exists():
        message = f"{path} is missing, render it first: render.py {name}"
        raise SystemExit(message)
    return path


def main() -> None:
    """Writes the preview of the two named pieces."""
    parser = argparse.ArgumentParser(
        description="Writes previews of transitions to tools/music/out/transitions/."
    )
    parser.add_argument("first", help="the playing piece")
    parser.add_argument("second", help="the piece that fades in")
    parser.add_argument(
        "--at", type=float, help="the second of the first piece when a game begins"
    )
    arguments = parser.parse_args()
    folder = render.OUT / "transitions"
    folder.mkdir(parents=True, exist_ok=True)
    files = rendered(arguments.first), rendered(arguments.second)
    if arguments.at is None:
        target = folder / f"{arguments.first}-to-{arguments.second}.mp3"
        preview(*files, target)
    else:
        cut = f"{arguments.first}-at-{arguments.at:g}"
        target = folder / f"{cut}-to-{arguments.second}.mp3"
        beginning(*files, target, arguments.at)
    level, peak = measure.loudness(target)
    print(f"{target}\n  {level} LUFS, true peak {peak} dBTP")


if __name__ == "__main__":
    main()

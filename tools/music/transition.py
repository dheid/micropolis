"""Writes a preview of one rendered piece fading into another: python3 tools/music/transition.py village-day metropolis-night

As the player of the game does it (#157): the next piece starts 8 seconds before the end of the playing one and fades in
with equal power. The playing one is not faded, so that its ending and its reverb ring out in full.
"""

import argparse
from pathlib import Path

import render

FADE = 8  # seconds
CONTEXT = 40  # seconds of each piece in the preview


def preview(first, second, target, context=CONTEXT):
    """The last seconds of the first file, with the second one fading in over its last 8 seconds."""
    filters = (
        f"[1]afade=t=in:d={FADE}:curve=qsin,adelay={(context - FADE) * 1000}:all=1[next];"
        "[0][next]amix=inputs=2:duration=longest:normalize=0"
    )
    inputs = ("-sseof", -context, "-i", first, "-t", context, "-i", second)
    render.run("ffmpeg", "-v", "error", "-y", *inputs, "-filter_complex", filters, "-b:a", "320k", target)
    return target


def rendered(name):
    path = render.HERE / "out" / name / f"{name}.mp3"
    if not path.exists():
        raise SystemExit(f"{path} is missing, render it first: render.py {name}")
    return path


def main():
    parser = argparse.ArgumentParser(description="Writes previews of transitions to tools/music/out/transitions/.")
    parser.add_argument("first", help="the playing piece")
    parser.add_argument("second", help="the piece that fades in")
    arguments = parser.parse_args()
    folder = render.HERE / "out" / "transitions"
    folder.mkdir(parents=True, exist_ok=True)
    target = folder / f"{arguments.first}-to-{arguments.second}.mp3"
    preview(rendered(arguments.first), rendered(arguments.second), target)
    level, peak = render.loudness(target)
    print(f"{target}\n  {level} LUFS, true peak {peak} dBTP")


if __name__ == "__main__":
    main()

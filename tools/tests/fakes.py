"""Fakes for the programs that the scripts start.

No test needs FluidSynth, ffmpeg, a soundfont or the recorded instruments.
"""

import subprocess
from pathlib import Path

import numpy as np

RATE = 48_000


def tone(seconds: float, hertz: float = 440, level: float = 0.5) -> np.ndarray:
    """A stereo sine wave."""
    wave = level * np.sin(2 * np.pi * hertz * np.arange(int(seconds * RATE)) / RATE)
    return np.column_stack([wave, wave]).astype(np.float32)


def quiet(seconds: float) -> np.ndarray:
    """Stereo silence."""
    return np.zeros((int(seconds * RATE), 2), np.float32)


class FakePrograms:
    """Records every command and answers as the programs would.

    Every sound is a tone.
    """

    def __init__(self) -> None:
        """Every program answers until a test says otherwise."""
        self.commands: list[list[str]] = []
        self.audio = tone(5)
        self.momentary = -17.0

    def __call__(
        self, *command: object, **_options: float
    ) -> subprocess.CompletedProcess[bytes]:
        """Answers one command."""
        words = [str(word) for word in command]
        self.commands.append(words)
        stdout = b""
        if words[0] == "fluidsynth":
            Path(words[words.index("-F") + 1]).touch()
        elif any("ebur128=peak=true" in word for word in words):
            stdout = (
                f"t: 0.4 M: {self.momentary}\n"
                "Summary:\n  I:   -17.0 LUFS\n  Peak:   -2.0 dBFS\n"
            ).encode()
        elif words[-1] == "-":
            stdout = self.audio.tobytes()
        else:
            Path(words[-1]).touch()
        return subprocess.CompletedProcess(words, 0, stdout, b"")

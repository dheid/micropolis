"""Fakes for the programs that the scripts start.

No test needs Ardour, FluidSynth, ffmpeg or a soundfont.
"""

import subprocess
import xml.etree.ElementTree as ET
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
        self.blocked_exports = 0
        self.momentary = -17.0

    def __call__(
        self, *command: object, timeout: float = 120
    ) -> subprocess.CompletedProcess[bytes]:
        """Answers one command."""
        words = [str(word) for word in command]
        self.commands.append(words)
        stdout = b""
        if words[0] == "ardour9-lua":
            _new_session(Path(words[2]), int(words[4]))
        elif words[0] == "ardour9-export":
            self._export(words, timeout)
        elif words[0] == "fluidsynth":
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

    def _export(self, words: list[str], timeout: float) -> None:
        if self.blocked_exports:
            self.blocked_exports -= 1
            raise subprocess.TimeoutExpired(words[0], timeout)
        Path(words[words.index("-o") + 1]).touch()


def _new_session(folder: Path, parts: int) -> None:
    folder.mkdir(parents=True)
    root = ET.Element("Session", {"id-counter": "1"})
    for name in ("Sources", "Regions", "Locations"):
        ET.SubElement(root, name)
    playlists = ET.SubElement(root, "Playlists")
    for part in range(1, parts + 1):
        ET.SubElement(playlists, "Playlist", {"name": f"part{part}.1"})
    ET.SubElement(ET.SubElement(root, "TempoMap"), "Tempo")
    ET.ElementTree(root).write(folder / "session.ardour")

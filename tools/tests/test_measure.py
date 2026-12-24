"""What the music and the sound effects measure in a file."""

import subprocess
from pathlib import Path

import pytest

import measure
import programs
from fakes import RATE, FakePrograms, tone

REPORT = """
[Parsed_ebur128_2 @ 0x1] t: 0.0999   M:-117.7 S:-117.7  I: -70.0 LUFS
[Parsed_ebur128_2 @ 0x1] t: 0.4999   M: -24.1 S:-117.7  I: -24.1 LUFS
[Parsed_ebur128_2 @ 0x1] t: 0.5999   M: -19.3 S:-117.7  I: -22.3 LUFS
[Parsed_ebur128_2 @ 0x1] t: 0.6999   M: -inf S:-117.7  I: -22.3 LUFS
[Parsed_ebur128_2 @ 0x1] Summary:

  Integrated loudness:
    I:         -22.3 LUFS

  True peak:
    Peak:       -3.5 dBFS
"""


def reporting(monkeypatch: pytest.MonkeyPatch, text: str) -> list[list[str]]:
    commands: list[list[str]] = []

    def run(
        *command: object, timeout: float = 120
    ) -> subprocess.CompletedProcess[bytes]:
        words = [str(word) for word in command]
        commands.append([*words, f"timeout={timeout}"])
        return subprocess.CompletedProcess(words, 0, b"", text.encode())

    monkeypatch.setattr(programs, "run", run)
    return commands


def test_finds_the_loudest_moment(monkeypatch: pytest.MonkeyPatch) -> None:
    reporting(monkeypatch, REPORT)
    assert measure.momentary(Path("a.wav")) == (-19.3, -3.5)


def test_hears_a_mono_file_on_both_speakers(monkeypatch: pytest.MonkeyPatch) -> None:
    commands = reporting(monkeypatch, REPORT)
    measure.momentary(Path("a.wav"))
    assert "dualmono=true" in " ".join(commands[0])


def test_fails_without_a_loudness_in_the_report(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    reporting(monkeypatch, "Summary:\n    Peak:  -3.5 dBFS\n")
    with pytest.raises(SystemExit, match="no momentary loudness"):
        measure.momentary(Path("a.wav"))


def test_reads_one_channel(fake: FakePrograms) -> None:
    fake.audio = fake.audio[:, :1]
    assert measure.samples(Path("a.wav"), channels=1).shape == (len(fake.audio), 1)


@pytest.mark.usefixtures("fake")
def test_asks_for_the_rate(fake: FakePrograms) -> None:
    measure.samples(Path("a.wav"), rate=96_000)
    assert fake.commands[0][fake.commands[0].index("-ar") + 1] == "96000"


def test_bass_that_cancels_in_mono_loses_although_the_mix_does_not() -> None:
    bass = tone(2, 60, 0.1)
    bass[:, 1] *= -1
    assert measure.bass_mono_loss(tone(2, 1000) + bass, RATE) > 3


def test_equal_channels_lose_nothing_below_200_hz() -> None:
    assert measure.bass_mono_loss(tone(2, 60), RATE) == pytest.approx(0, abs=0.01)


def test_measures_the_loss_in_mono() -> None:
    audio = tone(1)
    audio[:, 1] = 0
    assert measure.mono_loss(audio) == pytest.approx(3.0, abs=0.1)


def test_fails_without_a_peak_in_the_report(monkeypatch: pytest.MonkeyPatch) -> None:
    reporting(monkeypatch, "M: -20.0\nSummary:\n    I:  -20.0 LUFS\n")
    with pytest.raises(SystemExit, match="no Peak"):
        measure.momentary(Path("a.wav"))


def test_measures_a_sound_shorter_than_the_window() -> None:
    assert measure.bass_mono_loss(tone(0.1, 60), RATE) == pytest.approx(0, abs=0.01)

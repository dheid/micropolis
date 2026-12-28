"""The instruments are complete, and their files hold what sfizz needs."""

import re
from pathlib import Path

import pytest

import libraries
import orchestra
import samples
from orchestra import KITS, MELODIC, Voice
from score import Instrument
from sfz import Source

SOURCES = [
    source
    for voice in (
        *MELODIC.values(),
        *(Voice(drum) for kit in KITS.values() for drum in kit.values()),
    )
    for source in voice.sources
    if source.path  # the others are waves of sfizz
]


@pytest.fixture
def folder(monkeypatch: pytest.MonkeyPatch, tmp_path: Path) -> Path:
    """Two small libraries, whose recordings need no measurement."""
    (tmp_path / "flute.sfz").write_text(
        "<region> sample=a.wav volume=9 pan=-100 pan_oncc21=9 volume_oncc20=6"
    )
    (tmp_path / "kit.sfz").write_text("<region> sample=kick.wav key=36 group=3")
    monkeypatch.setattr(samples, "evened", lambda region, _: region | {"volume": "0"})
    monkeypatch.setitem(
        orchestra.MELODIC, 73, Voice((Source("flute.sfz"),), {"ampeg_release": "0.2"})
    )
    monkeypatch.setitem(
        orchestra.KITS, 0, {key: (Source("kit.sfz", drum=36),) for key in (35, 36)}
    )
    return tmp_path


@pytest.mark.parametrize("source", SOURCES, ids=lambda source: source.path)
def test_takes_every_source_from_a_library(source: Source) -> None:
    assert source.path.partition("/")[0] in libraries.LIBRARIES


@pytest.mark.parametrize("program", sorted(MELODIC))
def test_has_a_source_for_every_key(program: int) -> None:
    covered = {
        key
        for source in MELODIC[program].sources
        for key in range(source.keys[0], source.keys[1] + 1)
    }
    assert covered == set(range(128))


def test_replaces_the_level_and_the_place_of_the_library(folder: Path) -> None:
    text = orchestra.text(Instrument("flute", 73, 100, 64), folder)
    assert re.findall(r"^(?:volume|pan)\w*=.*", text, re.M) == [
        "volume_oncc20=6",
        "volume=0",
    ]


def test_applies_the_settings_of_the_music_and_the_instrument(folder: Path) -> None:
    text = orchestra.text(Instrument("flute", 73, 100, 64), folder)
    assert {"amp_veltrack=100", "ampeg_release=0.2"} <= set(text.splitlines())


def test_gives_every_drum_of_a_kit_its_key(folder: Path) -> None:
    text = orchestra.text(Instrument("kick", 0, 100, 64, drums=True), folder)
    assert re.findall(r"^lokey=(\d+)", text, re.M) == ["35", "36"]


def test_lets_drums_ring_out(folder: Path) -> None:
    text = orchestra.text(Instrument("kick", 0, 100, 64, drums=True), folder)
    assert "loop_mode=one_shot" in text

"""The files of the libraries as they are read, and the flat file made of them."""

from pathlib import Path

import pytest

import sfz
from sfz import Opcodes, Source


def written(folder: Path, text: str, name: str = "piano.sfz") -> Path:
    path = folder / name
    path.write_text(text)
    return path


def chosen(folder: Path, text: str, source: Source) -> list[Opcodes]:
    written(folder, text)
    return sfz.chosen(source, folder)


PIANO = Source("piano.sfz")


@pytest.mark.parametrize(
    ("text", "key"), [("60", 60), ("c4", 60), ("F#3", 54), ("Bb-1", 10)]
)
def test_reads_keys_as_numbers_and_names(text: str, key: int) -> None:
    assert sfz.number(text) == key


def test_gives_a_region_what_the_headers_above_set(tmp_path: Path) -> None:
    text = "<global> tune=5 <group> lokey=40 tune=7 <region> sample=a b.wav hikey=50"
    region = next(sfz.regions(written(tmp_path, text)))
    assert region == {
        "tune": "7",
        "lokey": "40",
        "hikey": "50",
        "sample": f"{tmp_path}/a b.wav",
    }


def test_forgets_a_group_when_the_next_one_begins(tmp_path: Path) -> None:
    text = "<group> tune=5 <region> sample=a <group> <region> sample=b"
    last = list(sfz.regions(written(tmp_path, text)))[-1]
    assert "tune" not in last


def test_follows_includes_and_variables(tmp_path: Path) -> None:
    written(tmp_path, "<region> sample=$NAMELONG.wav key=$NAME", "map.txt")
    text = '#define $NAME 60\n#define $NAMELONG tone\n#include "map.txt" // all'
    region = next(sfz.regions(written(tmp_path, text)))
    assert (region["sample"], region["lokey"]) == (f"{tmp_path}/tone.wav", "60")


def test_puts_the_default_path_before_the_samples(tmp_path: Path) -> None:
    text = "<control> default_path=loud\\ <region> sample=a.wav"
    region = next(sfz.regions(written(tmp_path, text)))
    assert region["sample"] == f"{tmp_path}/loud/a.wav"


def test_reads_where_the_controllers_stand(tmp_path: Path) -> None:
    text = "<control> set_cc20=64 set_hdcc21=0.5"
    assert sfz.settings(written(tmp_path, text)) == {20: 64, 21: 63.5}


def test_knows_no_controllers_of_a_folder(tmp_path: Path) -> None:
    assert sfz.settings(tmp_path) == {}


@pytest.mark.parametrize(
    "unwanted",
    [
        "sample=*silence",
        "sample=b.wav trigger=release",
        "sample=b.wav on_locc64=1",
        "sample=b.wav hikey=-1",
        "sample=b.wav locc20=65",
        "sample=b.wav hicc20=63",
    ],
)
def test_leaves_out_what_no_key_strikes(tmp_path: Path, unwanted: str) -> None:
    text = f"<control> set_cc20=64 <region> sample=a.wav <region> {unwanted}"
    found = chosen(tmp_path, text, PIANO)
    assert [region["sample"] for region in found] == [f"{tmp_path}/a.wav"]


def test_moves_a_controller_if_told(tmp_path: Path) -> None:
    text = "<region> sample=a.wav hicc20=63 <region> sample=b.wav locc20=64"
    found = chosen(tmp_path, text, PIANO._replace(controls={20: 100}))
    assert [region["sample"] for region in found] == [f"{tmp_path}/b.wav"]


def test_stretches_the_outermost_samples(tmp_path: Path) -> None:
    text = "<region> sample=a lokey=40 hikey=50 <region> sample=b lokey=51 hikey=60"
    found = chosen(tmp_path, text, PIANO)
    assert [(region["lokey"], region["hikey"]) for region in found] == [
        ("0", "50"),
        ("51", "127"),
    ]


def test_plays_only_the_wanted_keys(tmp_path: Path) -> None:
    text = "<region> sample=a hikey=50 <region> sample=b lokey=51"
    found = chosen(tmp_path, text, PIANO._replace(keys=(55, 60)))
    assert [(region["lokey"], region["hikey"]) for region in found] == [("55", "60")]


def test_transposes_a_source(tmp_path: Path) -> None:
    text = "<region> sample=a key=60"
    region = chosen(tmp_path, text, PIANO._replace(transpose=12))[0]
    assert region["pitch_keycenter"] == "48"


def test_plays_a_drum_on_every_key_at_its_own_pitch(tmp_path: Path) -> None:
    text = "<region> sample=a key=36 <region> sample=b key=38 pitch_keycenter=36"
    region = chosen(tmp_path, text, PIANO._replace(drum=38))[0]
    assert (region["lokey"], region["hikey"], region["tune"]) == ("0", "127", "200")


def test_lets_recordings_take_turns_that_were_drawn_by_lot(tmp_path: Path) -> None:
    text = "<region> sample=a hirand=0.5 <region> sample=b lorand=0.5"
    found = chosen(tmp_path, text, PIANO)
    assert [(region["seq_position"], region["seq_length"]) for region in found] == [
        ("1", "2"),
        ("2", "2"),
    ]


def test_maps_samples_without_a_file(tmp_path: Path) -> None:
    source = Source("tones", samples={60: "c.wav", 64: "e.wav"})
    found = sfz.chosen(source, tmp_path)
    assert [(region["lokey"], region["hikey"]) for region in found] == [
        ("0", "62"),
        ("63", "127"),
    ]


def test_refuses_a_source_without_a_region(tmp_path: Path) -> None:
    with pytest.raises(ValueError, match="has no region"):
        chosen(tmp_path, "<region> sample=a", PIANO._replace(named="other"))


def test_writes_only_the_controllers_that_are_needed(tmp_path: Path) -> None:
    text = "<control> set_cc20=5 set_cc21=6 <region> volume_oncc20=3 sample=a.wav"
    found = chosen(tmp_path, text, PIANO)
    control = sfz.flat([(PIANO, found)], tmp_path).partition("<region>")[0]
    assert control == "<control>\nset_cc20=5\n"


def test_writes_the_curves_and_the_sample_at_the_end(tmp_path: Path) -> None:
    text = "<region> sample=a.wav tune=3 <curve> curve_index=7 v000=1"
    found = chosen(tmp_path, text, PIANO)
    lines = sfz.flat([(PIANO, found)], tmp_path).splitlines()
    assert (lines[1:4], lines[-1]) == (
        ["<curve>", "curve_index=7", "v000=1"],
        f"sample={tmp_path}/a.wav",
    )


def test_refuses_sources_that_need_a_controller_in_two_places(tmp_path: Path) -> None:
    found = chosen(tmp_path, "<region> volume_oncc20=3 sample=a.wav", PIANO)
    other = PIANO._replace(controls={20: 9})
    with pytest.raises(ValueError, match="controller 20"):
        sfz.flat([(PIANO, found), (other, found)], tmp_path)


def test_takes_the_recordings_of_harder_strokes(tmp_path: Path) -> None:
    text = "<region> sample=a hivel=65 <region> sample=b lovel=66"
    found = chosen(tmp_path, text, PIANO._replace(harder=20))
    assert [(region.get("lovel"), region.get("hivel")) for region in found] == [
        (None, "45"),
        ("46", None),
    ]


def test_leaves_out_recordings_that_are_softer_than_any_stroke(tmp_path: Path) -> None:
    text = "<region> sample=a hivel=20 <region> sample=b lovel=21"
    found = chosen(tmp_path, text, PIANO._replace(harder=20))
    assert [region["sample"] for region in found] == [f"{tmp_path}/b"]

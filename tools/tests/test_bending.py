"""The players who bend their notes: slurs, slides, breath and falls."""

from collections.abc import Callable
from pathlib import Path

import mido
import pytest

from bending import Saxophone, slide_bass
from score import (
    EXPRESSION,
    LEAD_IN,
    MODULATION,
    START,
    TICKS_PER_SECOND,
    Instrument,
    Score,
    Touch,
)

TONE = 8191 / 2  # the bend of one semitone
Read = Callable[[Score, str], list[tuple[float, float]]]


def empty(bars: int = 4) -> Score:
    """Bars at 120 beats per minute."""
    return Score(
        [("A", "|".join(["G"] * bars))], lambda _bar, _bars: 120, swing=0, seed=1
    )


def sung(text: str, falls: tuple[int, ...] = ()) -> Score:
    score = empty()
    Saxophone(score, "sax").play(0, text, 56, falls)
    return score


@pytest.fixture
def read(tmp_path: Path) -> Read:
    """Reads the bends or a controller of the only part, as (seconds, value)."""

    def values(score: Score, kind: str) -> list[tuple[float, float]]:
        part = next(iter({part for part, _, _, _ in score.written()}))
        path = tmp_path / "part.mid"
        score.write(path, [Instrument(part, 65, 110, 64)])
        now = 0
        found: list[tuple[float, float]] = []
        for message in mido.MidiFile(path).tracks[0]:
            now += message.time
            seconds = now / TICKS_PER_SECOND - LEAD_IN - START
            if seconds < -START:
                continue
            if message.type == "pitchwheel" and kind == "bend":
                found.append((seconds, message.pitch))
            if message.type == "control_change" and str(message.control) == kind:
                found.append((seconds, message.value))
        return found

    return values


def test_slurs_neighbors_on_one_stroke() -> None:
    assert len(sung("A4 .5 B4 .5 r 3").notes("sax")) == 1


def test_bends_a_slurred_note_to_its_pitch(read: Read) -> None:
    bends = read(sung("A4 .5 B4 .5 r 3"), "bend")
    assert bends[-1][1] == pytest.approx(2 * TONE, abs=1)


def test_reaches_a_slurred_note_when_it_begins(read: Read) -> None:
    bends = read(sung("A4 .5 G#4 .5 r 3"), "bend")
    assert bends[-1][0] == pytest.approx(0.25, abs=0.06)


@pytest.mark.parametrize(
    "text",
    [
        "A4 .5 E4 .5 r 3",  # too far
        "A4 1 B4 .5 r 2.5",  # after a long note
        "A4 .5 r .5 B4 .5 r 2.5",  # after a breath
        "A4 .5 B4 2 r 1.5",  # a long note has an attack of its own
    ],
)
def test_strikes_other_notes_anew(text: str) -> None:
    assert len(sung(text).notes("sax")) == 2


def test_slurs_at_most_three_notes() -> None:
    assert len(sung("A4 .5 B4 .5 A4 .5 B4 .5 r 2").notes("sax")) == 2


def test_begins_a_struck_note_in_tune_after_a_slur(read: Read) -> None:
    score = sung("A4 .5 B4 .5 E4 1 r 2")
    struck = score.notes("sax")[1].start
    bends = [value for at, value in read(score, "bend") if at > struck + 0.05]
    assert set(bends) == {0}


def test_slides_into_some_phrases(read: Read) -> None:
    bends = read(sung("A4 1 r 3|A4 1 r 3"), "bend")
    assert min(value for _, value in bends) == pytest.approx(-0.9 * TONE, rel=0.02)


def test_lets_a_long_note_swell_and_fade(read: Read) -> None:
    swell = [value for _, value in read(sung("A4 3 r 1"), str(EXPRESSION))]
    assert swell[1] < max(swell) > swell[-1]


def test_trembles_only_late_in_a_long_note(read: Read) -> None:
    trembling = read(sung("A4 3 r 1"), str(MODULATION))
    assert min(at for at, value in trembling if value > 0) > 0.3


def test_does_not_tremble_in_a_short_note(read: Read) -> None:
    trembling = read(sung("A4 1 r 3"), str(MODULATION))
    assert max(value for _, value in trembling) == 0


def test_lets_only_the_chosen_phrase_fall(read: Read) -> None:
    text = "A4 1 r 3|A4 1 r 3"
    ends = [read(sung(text, falls), "bend")[-1][1] for falls in ((), (1,))]
    assert ends == [0, pytest.approx(-1.9 * TONE, abs=2)]


def test_falls_no_further_than_the_wheel_turns(read: Read) -> None:
    bends = read(sung("A4 .5 G4 1 r 2.5", falls=(0,)), "bend")
    assert min(value for _, value in bends) == -8191


def test_accents_the_middle_of_a_phrase() -> None:
    score = empty(bars=40)
    text = "|".join(["E4 1 A4 1 E4 1 r 1"] * 40)
    Saxophone(score, "sax").play(0, text, 56)
    strengths = [note.velocity for note in score.notes("sax")]
    first, middle, last = (sum(strengths[place::3]) for place in range(3))
    assert first < middle > last


def test_slides_the_bass_into_its_long_notes_only(read: Read) -> None:
    score = empty()
    score.line("bass", 0, "G2 1 D2 .25 r 2.75", 80, Touch(jitter=0))
    slide_bass(score, "bass", every=1)
    low = [at for at, value in read(score, "bend") if value < 0]
    assert max(low) < 0.1


def test_slides_the_bass_only_now_and_then(read: Read) -> None:
    score = empty()
    score.line("bass", 0, "G2 1 D2 1 G2 1 D2 1", 80, Touch(jitter=0))
    slide_bass(score, "bass", every=2)
    starts = {round(at * 2) for at, value in read(score, "bend") if value < 0}
    assert starts == {0, 2}

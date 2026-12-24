"""The sisters of the signature: a wish, an emergency and a milestone, told apart."""

import numpy as np
import pytest

from sounds.effects import news
from sounds.families import NEWS, WARNING
from sounds.instruments import Note

SAFE = {7, 9, 11, 2, 4}  # G A B D E, which fit every key of the music
SISTERS = {"wish": news.WISH, "urgent": news.URGENT, "milestone": news.MILESTONE}


def pitches(notes: tuple[Note, ...]) -> list[int]:
    return [note.pitch for note in notes]


def test_wishes_with_two_notes_that_rise_like_a_question() -> None:
    assert np.diff(pitches(news.WISH.melody)).tolist() == [3]


def test_wishes_softer_than_any_other_news() -> None:
    wish = max(note.velocity for note in news.WISH.melody)
    others = (news.GOOD, news.WARNS, news.URGENT, news.MILESTONE)
    assert wish < min(max(note.velocity for note in each.melody) for each in others)


def test_falls_twice_in_an_emergency_the_second_time_an_octave_lower() -> None:
    first, second = np.split(np.array(pitches(news.URGENT.melody)), 2)
    assert (first.tolist(), (first - second).tolist()) == (
        pitches(news.WARNS.melody),
        [12] * 4,
    )


def test_hurries_in_an_emergency() -> None:
    steps = [each.melody[1].start for each in (news.URGENT, news.WARNS)]
    assert steps[0] < 0.8 * steps[1]


def test_begins_a_milestone_as_good_news() -> None:
    assert news.MILESTONE.melody[:4] == tuple(
        note._replace(seconds=news.MILESTONE.melody[0].seconds)
        for note in news.GOOD.melody
    )


def test_opens_the_last_note_of_a_milestone_to_both_sides() -> None:
    goal = news.GOOD.melody[-1].start
    chord = [note for note in news.MILESTONE.band if note.start >= goal]
    late = [note.pitch for note in chord if note.start > goal]
    early = [note.pitch for note in chord if note.start == goal]
    assert min(late) < min(early) <= max(early) < max(late)


@pytest.mark.parametrize("name", SISTERS)
def test_waits_for_the_tock_before_a_last_note(name: str) -> None:
    form = SISTERS[name]
    starts = np.array([note.start for note in form.melody])
    lasts = [starts[starts > tock].min() - tock for tock in form.tocks]
    assert lasts == pytest.approx([form.step] * len(lasts))


@pytest.mark.parametrize("name", SISTERS)
def test_fits_every_key_of_the_music(name: str) -> None:
    form = SISTERS[name]
    assert {note.pitch % 12 for note in (*form.melody, *form.band)} <= SAFE


@pytest.mark.parametrize(
    ("form", "longest"),
    [
        (news.WISH, 1.5),  # a signal, though its family may last longer
        (news.URGENT, WARNING.longest),
        (news.MILESTONE, NEWS.longest),
    ],
)
def test_is_as_short_as_a_signal(form: news.Sister, longest: float) -> None:
    assert form.seconds <= longest


def test_lets_only_the_milestone_be_grand() -> None:
    assert news.MILESTONE.seconds > 1.8 * max(news.WISH.seconds, news.URGENT.seconds)

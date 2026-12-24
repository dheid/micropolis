"""Musical signals: a milestone of the population and the end of a scenario.

Three little moments of music for what happens rarely, played by the band of the start
music: its digital lead with the vibraphone, a toy brass of saw waves, a synthesizer
bass and the kick. The clockwork of the news has none of these players and is twice as
fast, so nobody takes one for the other. All three tell the leitmotif G A B D and use
only the notes G A B D E, which fit every home key of the music:

- a milestone states it once and sets a dot behind it: the city takes a bow
- a victory rushes up two octaves, states it and lets it climb on to the high G
- a defeat takes it backwards and sinks below it, down to E; then it begins anew, softly
  over G major, and leaves its last note to the next attempt

The game lowers the music for the musical part; what comes after it is only reverb.
"""

from collections.abc import Sequence
from typing import NamedTuple

import numpy as np
import scipy.signal

import measure
import palette
import studio
import synth as music
from sounds import instruments, synth
from sounds.families import MUSICAL, Effect
from sounds.instruments import Note
from sounds.synth import RATE, Audio

E2, G2, A2, D3, E3, G3, A3, B3, D4, E4 = 40, 43, 45, 50, 52, 55, 57, 59, 62, 64
G4, A4, B4, D5, E5, G5, A5, B5, D6 = 67, 69, 71, 74, 76, 79, 81, 83, 86


class Player(NamedTuple):
    """An instrument of the band and its place in the mix."""

    sound: music.Sound | int  # of the synthesizer, or a program of General MIDI
    level: float  # dB, of its loudest stroke
    room: float = 0.2  # how much of it goes into the reverb
    side: float = 0
    chorus: float = 0  # seconds that its copies wander
    low: float = 0  # Hz, below which it leaves room for the others
    opening: float = 1  # of the filter of the synthesizer
    echo: studio.Echo | None = None


BRASS = music.Timbre(
    voices=(-9, 0, 9),
    spread=0.7,
    cutoff=1200,
    sweep=3,
    fall=0.16,
    resonance=0.3,
    attack=0.012,
    decay=0.35,
    sustain=0.45,
    release=0.18,
)
STEP = 0.23  # seconds, an eighth
ECHO = studio.Echo(1.5 * STEP, 0.35, 0.22)  # between the beats, as in the start music
BAND = {
    "lead": Player(
        palette.LEAD, -3, 0.25, chorus=0.0022, low=180, opening=1.4, echo=ECHO
    ),
    "voice": Player(
        palette.LEAD._replace(cutoff=900, sweep=0.6, attack=0.05, release=0.3),
        level=-4,
        room=0.4,
        chorus=0.0022,
        low=180,
        opening=1.4,
    ),
    "vibraphone": Player(11, -7, 0.3, low=180),
    "piano": Player(4, -6, 0.3, chorus=0.003, low=120),
    "brass": Player(BRASS, -6, 0.25, chorus=0.002, low=170),
    "pluck": Player(palette.PLUCK, -9, 0.3, low=250),
    "pad": Player(palette.PAD._replace(attack=0.12), -14, 0.35, low=170),
    "bass": Player(palette.BASS, -10, 0.05),
    "kick": Player(music.Kick(0.6), -6, 0.05),
    "tom": Player(music.Tom(0.14), -9, 0.25, side=-0.2),
    "cymbal": Player(music.Crash(1.8), -25, 0.3),
}
DRUMS = ("kick", "cymbal")
HALL = 1.2  # seconds of reverb: the hall of the music, not the small room of a thing
HALL_LOW, HALL_HIGH = 220, 9000  # Hz, of what goes into it
CLOSING = 0.15  # seconds in which the players let go at the end of the musical part


class Strike(NamedTuple):
    """A note of one player."""

    player: str
    pitch: int
    start: float  # seconds
    seconds: float
    velocity: int = 100


class Signal(NamedTuple):
    """A little moment of music."""

    melody: tuple[Strike, ...]
    band: tuple[Strike, ...]
    playing: float  # seconds, the game lowers the music for so long
    seconds: float  # with the reverb
    course: tuple[tuple[float, float], ...]  # (second, level) of all of it


def _line(
    player: str,
    pitches: Sequence[int],
    starts: Sequence[float],
    *,
    end: float,
    velocity: int = 100,
) -> tuple[Strike, ...]:
    """A melody whose notes last until the next one, the last one until the end."""
    ends = (*starts[1:], end)
    return tuple(
        Strike(player, pitch, start, until - start, velocity)
        for pitch, start, until in zip(pitches, starts, ends, strict=True)
    )


def _chord(
    player: str, pitches: Sequence[int], start: float, end: float, velocity: int = 100
) -> tuple[Strike, ...]:
    """Some notes at once."""
    return tuple(
        Strike(player, pitch, start, end - start, velocity) for pitch in pitches
    )


BOW = 3 * STEP  # the long note
DOT = 7 * STEP  # the last stroke
MILESTONE = Signal(
    melody=_line("lead", (G4, A4, B4, D5), (0, STEP, 2 * STEP, BOW), end=DOT - 0.05),
    band=(
        *_line("vibraphone", (G4, A4, B4, D5), (0, STEP, 2 * STEP, BOW), end=2.5),
        # the bass goes down while the melody goes up
        *_line("bass", (G3, E3, D3), (0, STEP, 2 * STEP), end=BOW, velocity=80),
        *_line("bass", (G2, G2), (BOW, DOT), end=2.4),
        *_chord("brass", (G3, B3, D4), 0, 0.17, 70),
        *_chord("brass", (G3, A3, D4), STEP, 2 * STEP - 0.05, 72),
        *_chord("brass", (G3, B3, E4), 2 * STEP, BOW - 0.05, 80),
        *_chord("brass", (G3, B3, D4, G4), BOW, DOT - 0.1),
        *_chord("brass", (G3, B3, D4, E4), DOT, 2.4, 80),
        *_chord("vibraphone", (B4, D5, G5), DOT, 2.5, 90),
        Strike("kick", 0, 0, 0.3, 70),
        Strike("kick", 0, BOW, 0.3),
        Strike("kick", 0, DOT, 0.3, 80),
        Strike("cymbal", 0, BOW, 1.7),
    ),
    playing=2.5,
    seconds=3.8,
    course=((0, 0.85), (BOW - 0.01, 0.85), (BOW, 1), (2.5, 1)),
)

RUSH = 0.058  # seconds, a step of the way up
ARRIVED = 8 * RUSH
AGAIN = ARRIVED + 6 * STEP  # the motif climbs on
HIGH = AGAIN + 3 * STEP  # the last note
WON = Signal(
    melody=_line(
        "lead",
        (G4, A4, B4, D5, B4, D5, E5, G5),
        [
            *(ARRIVED + beat * STEP for beat in (0, 1, 2, 3)),
            *(AGAIN + beat * STEP for beat in (0, 1, 2, 3)),
        ],
        end=3.9,
    ),
    band=(
        *_line(
            "vibraphone",
            (G4, A4, B4, D5, E5, G5, A5, D6, G5),
            [number * RUSH for number in range(9)],
            end=ARRIVED + 0.4,
            velocity=90,
        ),
        *_line(
            "pluck",
            (G4, A4, B4, D5, E5, G5, A5, D6),
            [number * RUSH for number in range(8)],
            end=ARRIVED,
        ),
        *_chord("brass", (D3, G3), 0, ARRIVED - 0.03, 60),
        *(
            Strike("tom", pitch, 2 * number * RUSH, 0.2, 60 + 12 * number)
            for number, pitch in enumerate((G2, A2, D3, G3))
        ),
        *_chord("brass", (G3, B3, E4), ARRIVED, ARRIVED + 2.6 * STEP, 90),
        *_chord("brass", (G3, A3, E4), ARRIVED + 3 * STEP, AGAIN - 0.05, 90),
        *_chord("brass", (A3, D4, G4), AGAIN, HIGH - 0.06, 90),
        *_chord("brass", (G3, B3, D4, G4, B4), HIGH, 3.8),
        *_line(
            "bass",
            (E2, A2, D3, G2),
            (ARRIVED, ARRIVED + 3 * STEP, AGAIN, HIGH),
            end=3.8,
        ),
        *(
            Strike("kick", 0, start, 0.3)
            for start in (ARRIVED, ARRIVED + 3 * STEP, AGAIN, AGAIN + 2 * STEP, HIGH)
        ),
        # the last chord opens upwards
        *_line(
            "vibraphone",
            (G4, B4, D5, G5, B5, D6),
            [HIGH + number * RUSH for number in range(6)],
            end=3.9,
        ),
        Strike("cymbal", 0, ARRIVED, 1.8, 60),
        Strike("cymbal", 0, HIGH, 1.4),
    ),
    playing=4,
    seconds=5.4,
    # after its last stroke it steps back behind the cheers
    course=((0, 0.9), (HIGH + 0.25, 1), (4, 0.4)),
)

SIGH = 0.3  # seconds
SUNK = 4 * SIGH
HOPE = 7.2 * SIGH  # it begins anew
LOST = Signal(
    melody=(
        *_line(
            "voice", (D5, B4, A4, E4), (0, 2 * SIGH, 3 * SIGH, SUNK), end=HOPE - 0.2
        ),
        *_line(
            "vibraphone",
            (G4, A4, B4),
            (HOPE, HOPE + SIGH, HOPE + 2 * SIGH),
            end=3.5,
            velocity=80,
        ),
    ),
    band=(
        *_chord("piano", (E3, G3, B3, D4), 0, SUNK, 74),
        *_chord("piano", (A3, D4, E4), SUNK, HOPE - 0.1, 62),
        *_chord("piano", (G3, B3, D4), HOPE, 3.5, 58),
        *_chord("pad", (E3, G3, B3), 0, SUNK, 100),
        *_chord("pad", (E3, A3, D4), SUNK, HOPE - 0.3, 90),
        *_chord("pad", (D3, G3, B3, D4), HOPE, 3.2, 80),
        *_line("bass", (E2, A2), (0, SUNK), end=HOPE - 0.25, velocity=66),
        Strike("bass", G2, HOPE, 1.1, 80),
        Strike("cymbal", 0, HOPE + 2 * SIGH, 0.7, 40),
    ),
    playing=3.5,
    seconds=4.9,
    course=((0, 1), (SUNK, 0.85), (HOPE - 0.2, 0.35), (HOPE, 0.75), (3.5, 0.7)),
)


def played(form: Signal) -> Audio:
    """The band in its hall, silent when the signal is over."""
    size = round(form.seconds * RATE)
    notes = (*form.melody, *form.band)
    dry, send = np.zeros((size, 2)), np.zeros((size, 2))
    for name in dict.fromkeys(note.player for note in notes):
        player = BAND[name]
        track = _track(player, [each for each in notes if each.player == name], size)
        dry += track
        send += player.room * track
    at = synth.times(form.seconds)
    # the players let go together, so that the music finds only the reverb
    held = np.clip((form.playing + CLOSING - at) / CLOSING, 0, 1)[:, None] ** 2
    held *= synth.envelope(form.seconds, *form.course)[:, None]
    hall = studio.room(music.band(send * held, HALL_LOW, HALL_HIGH, RATE), HALL, RATE)
    gone = np.clip((form.seconds - at) / (form.seconds - form.playing), 0, 1)
    return np.asarray((dry * held + hall) * gone[:, None])


def _track(player: Player, notes: Sequence[Strike], size: int) -> Audio:
    """All notes of a player with its effects, place and level."""
    if isinstance(player.sound, int):
        program = player.sound
        struck = [Note(program, *note[1:]) for note in notes]
        track = instruments.play(struck, size / RATE)
    else:
        track = np.zeros((size, 2))
        for note in notes:
            tone = _tone(player.sound, note.pitch, note.seconds, player.opening)
            start = round(note.start * RATE)
            fitting = min(len(tone), size - start)
            loudness = (note.velocity / studio.FULL) ** studio.TOUCH
            track[start : start + fitting] += loudness * tone[:fitting]
    if player.chorus:
        track = studio.chorus(track, player.chorus, RATE)
    if player.echo:
        track = studio.echoes(track, player.echo, RATE)
    if player.low:
        track = music.band(track, player.low, synth.HIGHEST, RATE)
    return (
        synth.normalized(track) * music.sides(player.side) * 10 ** (player.level / 20)
    )


def _tone(sound: music.Sound, pitch: int, seconds: float, opening: float) -> Audio:
    """A note of the synthesizer of the music, brought to the rate of the effects."""
    coarse = sound.sound(pitch, seconds, opening)
    return np.asarray(scipy.signal.resample_poly(coarse, RATE, measure.RATE, axis=0))


def milestone(_seed: int) -> Audio:
    """A milestone of the population: the leitmotif, proud, with a dot behind it."""
    return played(MILESTONE)


def won(_seed: int) -> Audio:
    """A scenario is won: a rush upwards, and the leitmotif climbs to the high G."""
    return played(WON)


def lost(_seed: int) -> Audio:
    """A scenario is lost: the leitmotif sinks, and begins anew without its end."""
    return played(LOST)


SOUNDS = (
    Effect("milestone", MUSICAL, milestone),
    Effect("scenario-won", MUSICAL, won),
    Effect("scenario-lost", MUSICAL, lost),
)

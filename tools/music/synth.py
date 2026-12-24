"""Digital instruments, made with numpy alone.

A tone is the sum of its overtones. So a filter is a gain for each overtone, which may
move while the tone sounds, and nothing folds back from above half the sample rate.
Every noise comes from a fixed seed, so a piece always sounds the same.

A sound is described by its settings only, so that a fingerprint of these settings
notices every change (test_pieces.py). studio.py mixes the sounds.
"""

from collections.abc import Sequence
from typing import Any, NamedTuple, Protocol

import numpy as np
import numpy.typing as npt

import filters

RATE = 48_000
CONTROL = 96  # samples between two values of a filter
HIGHEST = 15_000  # Hz, the highest overtone
AUDIBLE = 1e-4
SLOPE = 4  # of the filter: 12 dB in an octave
PEAK_WIDTH = 0.35  # octaves, of the resonance of the filter
VIBRATO = 5.3  # Hz
HANDS = (0, 0.011, 0.021, 0.03)  # seconds, when the hands of a clap meet
METAL = (3870, 5230, 6190, 7110, 8370)  # Hz, the tones of a hi-hat

Audio = npt.NDArray[np.floating[Any]]


class Sound(Protocol):
    """An instrument that is made of numbers."""

    def sound(self, pitch: float, seconds: float, opening: float, /) -> Audio:
        """One note in stereo; opening moves the filter of a tone."""


class Overtone(NamedTuple):
    """One of the sine waves that a tone is made of."""

    number: int
    gain: Audio  # at every point of the filter
    phase: float


class Timbre(NamedTuple):
    """A synthesizer tone."""

    width: float = 0  # of a pulse wave, 0 for a saw wave
    voices: tuple[float, ...] = (0,)  # cents each voice is out of tune
    spread: float = 0  # how far the voices are apart, 0 to 1
    cutoff: float = 4000  # Hz
    sweep: float = 0  # how many times higher the filter starts
    fall: float = 0.1  # seconds the filter needs to come down
    resonance: float = 0
    attack: float = 0.004
    decay: float = 0.2
    sustain: float = 0.7
    release: float = 0.08
    vibrato: float = 0  # cents, late in a long tone
    body: float = 0  # level of a sine wave on the same pitch

    def sound(self, pitch: float, seconds: float, opening: float, /) -> Audio:
        """One note, whose filter opens as far as told."""
        size = round((seconds + self.release) * RATE)
        turns = self._turns(size)
        points = np.arange(0, size + CONTROL, CONTROL)
        cutoff = self.cutoff * opening
        cutoffs = cutoff * (1 + self.sweep * np.exp(-points / RATE / self.fall))
        random = np.random.default_rng(round(pitch * 100))
        middle = (len(self.voices) - 1) / 2
        result = np.zeros((size, 2))
        for number, cents in enumerate(self.voices):
            # the first voice begins at zero, which gives the tone its punch
            chance = random if number else None
            wave = self._voice(
                frequency(pitch + cents / 100), turns, points, cutoffs, chance
            )
            side = self.spread * (number - middle) / middle if middle else 0
            result += wave[:, None] * sides(side)
        result /= np.sqrt(len(self.voices))
        result += self.body * np.sin(frequency(pitch) * turns)[:, None]
        return np.asarray(result * self._envelope(seconds, size)[:, None])

    def _turns(self, size: int) -> Audio:
        """The angle of a wave of 1 Hz, with the vibrato in it."""
        t = np.arange(size) / RATE
        late = np.clip((t - 0.25) / 0.3, 0, 1)
        cents = self.vibrato * late * np.sin(2 * np.pi * VIBRATO * t)
        return np.asarray(2 * np.pi * np.cumsum(2 ** (cents / 1200)) / RATE)

    def _voice(
        self,
        base: float,
        turns: Audio,
        points: npt.NDArray[np.int_],
        cutoffs: Audio,
        random: np.random.Generator | None,
    ) -> Audio:
        overtones = []
        for number in range(1, int(HIGHEST / base) + 1):
            strength = 1 / number
            if self.width:
                strength *= 2 * np.sin(np.pi * number * self.width)
            octaves = np.log2(number * base / cutoffs)
            gain = strength / np.sqrt(1 + 2 ** (SLOPE * octaves))
            gain *= 1 + self.resonance * np.exp(-((octaves / PEAK_WIDTH) ** 2))
            phase = random.uniform(0, 2 * np.pi) if random else 0
            if np.abs(gain).max() < AUDIBLE:
                continue
            overtones.append(Overtone(number, gain, phase))
        if self.vibrato:
            return _wandering(overtones, base * turns, points)
        return _steady(overtones, 2 * np.pi * base / RATE, len(turns))

    def _envelope(self, seconds: float, size: int) -> Audio:
        """Attack, decay, sustain and release."""
        t = np.arange(size) / RATE
        after = np.maximum(0, t - self.attack)
        held = self.sustain + (1 - self.sustain) * np.exp(-after / self.decay)
        gone = np.clip((t - seconds) / self.release, 0, 1)
        return np.asarray(np.minimum(1, t / self.attack) * held * (1 - gone) ** 2)


class Chime(NamedTuple):
    """A plucked digital tone: a sine wave bends another, the less the longer."""

    bright: float = 2.4
    glow: float = 0.8  # what remains of the brightness
    decay: float = 0.42
    release: float = 0.5

    def sound(self, pitch: float, seconds: float, opening: float, /) -> Audio:
        """One note."""
        size = round((seconds + self.release) * RATE)
        t = np.arange(size) / RATE
        base = 2 * np.pi * frequency(pitch) * t
        bend = self.bright * np.exp(-t / 0.1) + self.glow * np.exp(-t / 0.6)
        wave = np.sin(base + opening * bend * np.sin(2 * base))
        # a second bell, slightly out of tune
        wave += 0.25 * np.sin(base * 4.003) * np.exp(-t / 0.05)
        wave *= np.minimum(1, t / 0.002) * np.exp(-t / self.decay)
        wave *= (1 - np.clip((t - seconds) / self.release, 0, 1)) ** 2
        return _stereo(wave)


class Kick(NamedTuple):
    """A sine wave that falls from a click to a deep tone."""

    punch: float = 1
    length: float = 0.16

    def sound(self, _pitch: float, _seconds: float, _opening: float, /) -> Audio:
        """One stroke."""
        size = round(0.42 * RATE)
        t = np.arange(size) / RATE
        pitch = 49 + 130 * np.exp(-t / 0.022)
        pitch += 420 * self.punch * np.exp(-t / 0.004)
        wave = np.sin(2 * np.pi * np.cumsum(pitch) / RATE)
        wave *= np.exp(-t / self.length) * np.minimum(1, t / 0.0008)
        click = noise(0.42, 1, 1800, 7000) * _fall(size, 0.003) * 0.35 * self.punch
        return _stereo(np.tanh(1.6 * wave) / np.tanh(1.6) + click)


class Snare(NamedTuple):
    """Two tones of the drum head and the rattle of the wires."""

    tight: float = 1
    highest: float = 8500  # Hz

    def sound(self, _pitch: float, _seconds: float, _opening: float, /) -> Audio:
        """One stroke."""
        size = round(0.3 * RATE)
        t = np.arange(size) / RATE
        head = np.sin(2 * np.pi * (188 * t + 2.2 * (1 - np.exp(-t / 0.012))))
        head += 0.6 * np.sin(2 * np.pi * 331 * t)
        head *= _fall(size, 0.055) * 0.55
        left, right = (
            noise(0.3, seed, 900, self.highest) * _fall(size, 0.075 / self.tight)
            for seed in (2, 3)
        )
        return _stereo(head + 0.8 * left, head + 0.8 * right)


class Clap(NamedTuple):
    """Several hands, which do not meet exactly, and the room behind the last one."""

    highest: float = 5200  # Hz

    def sound(self, _pitch: float, _seconds: float, _opening: float, /) -> Audio:
        """One clap."""
        size = round(0.32 * RATE)
        ears = []
        for ear, seed in enumerate((40, 50)):
            hands = np.zeros(size)
            for number, start in enumerate(HANDS):
                at = int((start + 0.0015 * ear) * RATE)
                fall = _fall(size - at, 0.07 if start == HANDS[-1] else 0.006)
                hand = noise(0.32, seed + number, 850, self.highest)
                hands[at:] += hand[: size - at] * fall
            ears.append(hands)
        return _stereo(*ears)


class Hat(NamedTuple):
    """Metal: noise with a few tones that do not belong together."""

    length: float = 0.03
    highest: float = 12_500  # Hz

    def sound(self, _pitch: float, _seconds: float, _opening: float, /) -> Audio:
        """One stroke."""
        size = round((self.length * 6 + 0.02) * RATE)
        t = np.arange(size) / RATE
        metal = np.sign(np.sin(2 * np.pi * np.outer(METAL, t))).sum(0)
        left, right = (
            band(
                noise(size / RATE, seed, 6500, self.highest) + 0.08 * metal,
                6500,
                self.highest,
            )
            * _fall(size, self.length)
            for seed in (6, 7)
        )
        return _stereo(left, right)


class Crash(NamedTuple):
    """A cymbal to begin a section with."""

    length: float = 1.6
    highest: float = 11_000  # Hz

    def sound(self, _pitch: float, _seconds: float, _opening: float, /) -> Audio:
        """One stroke."""
        size = round(self.length * RATE)
        left, right = (
            noise(self.length, seed, 2800, self.highest) * _fall(size, self.length / 4)
            for seed in (8, 9)
        )
        return _stereo(left, right)


class Tom(NamedTuple):
    """An electronic tom."""

    length: float = 0.11

    def sound(self, pitch: float, _seconds: float, _opening: float, /) -> Audio:
        """One stroke on that pitch."""
        size = round(0.4 * RATE)
        t = np.arange(size) / RATE
        glide = frequency(pitch) * (1 + 0.6 * np.exp(-t / 0.03))
        wave = np.sin(2 * np.pi * np.cumsum(glide) / RATE) * _fall(size, self.length)
        return _stereo(wave + noise(0.4, 10, 400, 3000) * _fall(size, 0.01) * 0.3)


class Riser(NamedTuple):
    """Noise that climbs and swells as long as its note."""

    highest: float = 10_000  # Hz

    def sound(self, _pitch: float, seconds: float, _opening: float, /) -> Audio:
        """The whole climb."""
        size = round(seconds * RATE)
        way = np.linspace(0, 1, size)
        wave = noise(seconds, 11, 500, 1800) * (1 - way)
        wave += noise(seconds, 12, 1500, 4500) * (1 - np.abs(2 * way - 1))
        wave += noise(seconds, 13, 4000, self.highest) * way
        return _stereo(wave * way**2, np.roll(wave, 331) * way**2)


class Relay(NamedTuple):
    """The contact of a relay closes and bounces once: a short, wooden tick."""

    tone: float = 1100  # Hz
    highest: float = 5500

    def sound(
        self, _pitch: float, _seconds: float, _opening: float, rate: int = RATE, /
    ) -> Audio:
        """One stroke."""
        size = round(0.09 * rate)
        t = np.arange(size) / rate
        wave = noise(0.09, 21, 900, self.highest, rate) * _fall(size, 0.004, rate)
        wave += 0.7 * np.sin(2 * np.pi * self.tone * t) * _fall(size, 0.012, rate)
        bounce = round(0.014 * rate)
        wave[bounce:] += 0.4 * wave[:-bounce].copy()
        return _stereo(wave * np.minimum(1, t / 0.0006))


class Steam(NamedTuple):
    """A soft puff of a valve, far below the hiss of a hi-hat."""

    length: float = 0.06
    highest: float = 4200  # Hz

    def sound(
        self, _pitch: float, _seconds: float, _opening: float, rate: int = RATE, /
    ) -> Audio:
        """One puff."""
        size = round(self.length * 6 * rate)
        shape = np.minimum(1, np.arange(size) / rate / 0.018) * _fall(
            size, self.length, rate
        )
        left, right = (
            noise(size / rate, seed, 600, self.highest, rate) * shape
            for seed in (22, 23)
        )
        return _stereo(left, right)


class Press(NamedTuple):
    """A press comes down far away: a low, dull stroke with some weight behind it."""

    tone: float = 104  # Hz, two octaves below the effect bop.wav
    length: float = 0.1

    def sound(
        self, _pitch: float, _seconds: float, _opening: float, rate: int = RATE, /
    ) -> Audio:
        """One stroke."""
        size = round(0.45 * rate)
        t = np.arange(size) / rate
        glide = self.tone * (1 + 0.25 * np.exp(-t / 0.02))
        wave = np.sin(2 * np.pi * np.cumsum(glide) / rate) * _fall(
            size, self.length, rate
        )
        wave += 0.35 * noise(0.45, 24, 250, 1400, rate) * _fall(size, 0.018, rate)
        return _stereo(wave * np.minimum(1, t / 0.002))


class Boom(NamedTuple):
    """Something heavy strikes the ground: a crack, a deep fall and a short rumble."""

    tone: float = 44  # Hz, where the fall ends
    length: float = 0.22  # a longer one is like the explosion of the game
    rumble: float = 0.15  # level of the noise that rolls on
    crack: float = 0.3

    def sound(
        self, _pitch: float, _seconds: float, _opening: float, rate: int = RATE, /
    ) -> Audio:
        """One stroke."""
        seconds = self.length * 6
        size = round(seconds * rate)
        t = np.arange(size) / rate
        glide = self.tone * (1 + 1.6 * np.exp(-t / 0.045))
        wave = np.sin(2 * np.pi * np.cumsum(glide) / rate) * _fall(
            size, self.length, rate
        )
        wave = np.tanh(2 * wave)
        wave += (
            self.crack * noise(seconds, 31, 300, 2600, rate) * _fall(size, 0.03, rate)
        )
        ears = [
            wave
            + self.rumble
            * noise(seconds, seed, 50, 320, rate)
            * _fall(size, 0.45, rate)
            for seed in (32, 33)
        ]
        return _stereo(*(ear * np.minimum(1, t / 0.001) for ear in ears))


class Transformer(NamedTuple):
    """The hum of a transformer, whose 100 Hz are nearly a G2, tuned to its note."""

    overtones: tuple[float, ...] = (1, 0.7, 0.16, 0.3, 0.05, 0.1)
    fade: float = 0.6  # seconds in and out

    def sound(
        self, pitch: float, seconds: float, _opening: float, rate: int = RATE, /
    ) -> Audio:
        """The hum for the length of the note."""
        size = round((seconds + self.fade) * rate)
        t = np.arange(size) / rate
        shape = np.minimum(1, t / self.fade)
        shape *= (1 - np.clip((t - seconds) / self.fade, 0, 1)) ** 2
        shape *= 0.85 + 0.15 * np.sin(2 * np.pi * 0.35 * t)
        left, right = (
            sum(
                strength
                * np.sin(2 * np.pi * frequency(pitch) * number * detuned * t + number)
                for number, strength in enumerate(self.overtones, 1)
            )
            for detuned in (0.9985, 1.0015)
        )
        return _stereo(left * shape, right * shape)


# these have no notes to compare with those of another piece
UNPITCHED = (Kick, Snare, Clap, Hat, Crash, Tom, Riser, Relay, Steam, Press, Boom)


def _wandering(
    overtones: Sequence[Overtone], angle: Audio, points: npt.NDArray[np.int_]
) -> Audio:
    """The sum of the overtones of a wave with any angle, sine by sine."""
    wave = np.zeros(len(angle))
    for number, gain, phase in overtones:
        moving = np.interp(np.arange(len(angle)), points, gain)
        wave += moving * np.sin(number * angle + phase)
    return wave


def _steady(overtones: Sequence[Overtone], turn: float, size: int) -> Audio:
    """The same for a wave that turns by the same angle from sample to sample.

    Between two points of the filter every overtone then goes the same way, only from
    another angle and with another gain. So the sum is a product of two matrices, which
    takes a small part of the time of the sines.
    """
    if not overtones:
        return np.zeros(size)
    numbers = np.array([overtone.number for overtone in overtones])
    gains = np.array([overtone.gain for overtone in overtones])
    phases = np.array([overtone.phase for overtone in overtones])
    within = np.arange(CONTROL)
    first = 1 + CONTROL * np.arange(gains.shape[1] - 1)
    begin = np.exp(1j * (np.outer(first, numbers) * turn + phases))
    way = np.exp(1j * np.outer(numbers, within) * turn)
    rise = np.diff(gains) / CONTROL
    left = np.hstack([begin * gains[:, :-1].T, begin * rise.T])
    right = np.vstack([way, way * within])
    wave = left.real @ right.imag + left.imag @ right.real
    return np.asarray(wave.ravel()[:size])


def frequency(pitch: float) -> float:
    """Hz of a MIDI pitch."""
    return float(440 * 2 ** ((pitch - 69) / 12))


def sides(side: float) -> Audio:
    """The levels left and right for a place from -1 to 1, with equal power."""
    angle = (side + 1) * np.pi / 4
    return np.asarray(np.array([np.cos(angle), np.sin(angle)]) * np.sqrt(2))


def band(audio: Audio, low: float, high: float, rate: int = RATE) -> Audio:
    """Only the frequencies between two edges, which fall off by 12 dB in an octave."""

    def gain(frequencies: Audio) -> Audio:
        below = np.sqrt(1 + (low / frequencies) ** SLOPE)
        return np.asarray(1 / below / np.sqrt(1 + (frequencies / high) ** SLOPE))

    return filters.shaped(audio, gain, rate)


def noise(
    seconds: float, seed: int, low: float, high: float, rate: int = RATE
) -> Audio:
    """Noise between two frequencies, one channel."""
    raw = np.random.default_rng(seed).standard_normal(round(seconds * rate))
    found = band(raw, low, high, rate)
    return np.asarray(found / np.abs(found).max())


def _fall(size: int, seconds: float, rate: int = RATE) -> Audio:
    return np.asarray(np.exp(-np.arange(size) / rate / seconds))


def _stereo(left: Audio, right: Audio | None = None) -> Audio:
    return np.stack([left, left if right is None else right], axis=1)

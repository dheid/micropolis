# The parts of mido that the scripts use, because mido ships no types.
from collections.abc import Iterable
from pathlib import Path

class Message:
    type: str
    time: int
    channel: int
    note: int
    velocity: int
    pitch: int
    program: int
    control: int
    value: int
    @property
    def is_meta(self) -> bool: ...
    def __init__(self, kind: str, /, **arguments: int) -> None: ...
    def copy(self, **overrides: int) -> Message: ...

class MetaMessage(Message):
    def __init__(self, kind: str, /, **arguments: int) -> None: ...

class MidiTrack(list[Message]):
    def __init__(self, messages: Iterable[Message] = ...) -> None: ...

class MidiFile:
    tracks: list[MidiTrack]
    ticks_per_beat: int
    @property
    def length(self) -> float: ...
    def __init__(
        self,
        filename: str | Path | None = None,
        *,
        ticks_per_beat: int = 480,
        **more: int,
    ) -> None: ...
    def save(self, filename: str | Path) -> None: ...

def bpm2tempo(bpm: float) -> int: ...

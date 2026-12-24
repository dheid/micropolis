"""The part of mutagen.id3 that the scripts use; mutagen itself is typed only partly."""

from collections.abc import Callable
from enum import IntEnum
from pathlib import Path

class Encoding(IntEnum):
    UTF16 = 1

class Frame:
    FrameID: str
    def __init__(
        self,
        *,
        encoding: Encoding = ...,
        lang: str = ...,
        desc: str = ...,
        text: str = ...,
        url: str = ...,
        mime: str = ...,
        data: bytes = ...,
    ) -> None: ...

class APIC(Frame):
    mime: str
    data: bytes

class COMM(Frame): ...
class WCOP(Frame): ...
class WOAF(Frame): ...

Frames: dict[str, type[Frame]]

class ID3(dict[str, Frame]):
    def __init__(self, filething: Path = ...) -> None: ...
    def add(self, frame: Frame) -> None: ...
    def getall(self, key: str) -> list[Frame]: ...
    def delete(self, filething: Path) -> None: ...
    def save(
        self,
        filething: Path,
        *,
        v1: int = ...,
        v2_version: int = ...,
        padding: Callable[[object], int] = ...,
    ) -> None: ...
    def update_to_v23(self) -> None: ...

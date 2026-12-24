"""The fixtures of the tests."""

import os

import pytest

import programs
from fakes import FakePrograms

# coverage does not see compiled code, so the loops of the sounds run in Python here
os.environ["NUMBA_DISABLE_JIT"] = "1"


@pytest.fixture
def fake(monkeypatch: pytest.MonkeyPatch) -> FakePrograms:
    fake = FakePrograms()
    monkeypatch.setattr(programs, "run", fake)
    return fake

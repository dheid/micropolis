"""The fixtures of the tests."""

import pytest

import programs
from fakes import FakePrograms


@pytest.fixture
def fake(monkeypatch: pytest.MonkeyPatch) -> FakePrograms:
    fake = FakePrograms()
    monkeypatch.setattr(programs, "run", fake)
    return fake

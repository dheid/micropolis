// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.statistics.History;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class GraphBoardTest {
  private final History history = new History();
  private final RecordingEvents events = new RecordingEvents();
  private final GraphBoard board = new GraphBoard(history, events);

  @Test
  void startsWithTheShortRange() {
    assertThat(board.view().period()).isEqualTo(TimePeriod.TEN_YEARS);
  }

  @Test
  void startsWithMoneyAndPollution() {
    assertThat(board.view().selected()).containsExactly(GraphData.MONEY, GraphData.POLLUTION);
  }

  @Test
  void switchesTheRange() {
    board.setPeriod(TimePeriod.ONETWENTY_YEARS);

    assertThat(board.view().period()).isEqualTo(TimePeriod.ONETWENTY_YEARS);
  }

  @Test
  void addsACurveWhenItsButtonIsToggled() {
    board.toggle(GraphData.CRIME);

    assertThat(board.view().selected())
        .containsExactly(GraphData.MONEY, GraphData.CRIME, GraphData.POLLUTION);
  }

  @Test
  void removesACurveWhenItsButtonIsToggledAgain() {
    board.toggle(GraphData.MONEY);

    assertThat(board.view().selected()).containsExactly(GraphData.POLLUTION);
  }

  @Test
  void listensToTheEventsOfTheNewCityOnly() {
    RecordingEvents next = new RecordingEvents();

    board.showCity(new History(), next);

    assertThat(events.listenerCount()).isZero();
  }

  @Test
  void stopsListeningWhenClosed() {
    board.close();

    assertThat(events.listenerCount()).isZero();
  }

  @Test
  void letsGoOfTheOldCity() {
    ReleaseProbe probe = replaceCity();

    assertThat(probe.isReleased()).isTrue();
  }

  private static ReleaseProbe replaceCity() {
    GraphBoard shown = new GraphBoard(new History(), new RecordingEvents());
    ReleaseProbe probe = new ReleaseProbe(oldCity(shown));
    shown.showCity(new History(), new RecordingEvents());
    return probe;
  }

  private static History oldCity(GraphBoard shown) {
    History old = new History();
    shown.showCity(old, new RecordingEvents());
    return old;
  }
}

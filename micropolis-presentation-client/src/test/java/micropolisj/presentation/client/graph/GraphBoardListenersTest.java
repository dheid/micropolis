// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class GraphBoardListenersTest {
  private final RecordingEvents events = new RecordingEvents();
  private final GraphBoard board = new GraphBoard(new History(), events);

  @Test
  void tellsListenersWhenTheCensusChanges() {
    AtomicInteger calls = new AtomicInteger();
    board.subscribe(calls::incrementAndGet);

    events.changeCensus();

    assertThat(calls).hasValue(1);
  }

  @Test
  void tellsListenersWhenACurveIsToggled() {
    AtomicInteger calls = new AtomicInteger();
    board.subscribe(calls::incrementAndGet);

    board.toggle(GraphData.RESPOP);

    assertThat(calls).hasValue(1);
  }

  @Test
  void stopsTellingAListenerThatLeft() {
    AtomicInteger calls = new AtomicInteger();
    board.subscribe(calls::incrementAndGet).run();

    board.setPeriod(TimePeriod.ONETWENTY_YEARS);

    assertThat(calls).hasValue(0);
  }
}

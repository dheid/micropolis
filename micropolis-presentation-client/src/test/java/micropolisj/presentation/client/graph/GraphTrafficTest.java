// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class GraphTrafficTest {
  private final History history = new History();
  private final RecordingEvents events = new RecordingEvents();
  private final AtomicBoolean modern = new AtomicBoolean(true);
  private final GraphBoard board = new GraphBoard(history, events, modern::get);

  private GraphCurve traffic(TimePeriod period) {
    board.toggle(GraphData.TRAFFIC);
    board.setPeriod(period);
    return board.view().curves().stream()
        .filter(curve -> curve.data() == GraphData.TRAFFIC)
        .findFirst()
        .orElseThrow();
  }

  @Test
  void offersSixCurvesInTheClassicMode() {
    modern.set(false);

    assertThat(board.view().available()).hasSize(6).doesNotContain(GraphData.TRAFFIC);
  }

  @Test
  void offersTrafficAfterTheSixClassicCurvesInTheModernMode() {
    assertThat(board.view().available()).containsSequence(GraphData.POLLUTION, GraphData.TRAFFIC);
  }

  @Test
  void leavesTrafficOutOfAClassicCityEvenWhenItWasSwitchedOn() {
    board.toggle(GraphData.TRAFFIC);
    modern.set(false);

    assertThat(board.view().curves())
        .extracting(GraphCurve::data)
        .doesNotContain(GraphData.TRAFFIC);
  }

  @Test
  void carriesTheNewestTrafficEntryOfTheShortRange() {
    history.getTraffic()[0] = 90;

    assertThat(traffic(TimePeriod.TEN_YEARS).latestValue()).isEqualTo(90);
  }

  @Test
  void carriesTheNewestTrafficEntryOfTheLongRange() {
    history.getTraffic()[120] = 33;

    assertThat(traffic(TimePeriod.ONETWENTY_YEARS).latestValue()).isEqualTo(33);
  }

  @Test
  void countsTheTrafficChangeSinceTheOldestShownEntry() {
    history.getTraffic()[0] = 40;
    history.getTraffic()[119] = 100;

    assertThat(traffic(TimePeriod.TEN_YEARS).change()).isEqualTo(-60);
  }

  @Test
  void scalesTrafficLikeCrimeAndPollution() {
    history.getTraffic()[0] = 128;

    assertThat(traffic(TimePeriod.TEN_YEARS).latest()).isEqualTo(0.5);
  }

  @Test
  void tellsItsListenersWhenTheModeChanges() {
    AtomicInteger calls = new AtomicInteger();
    board.subscribe(calls::incrementAndGet);

    events.changeOptions();

    assertThat(calls).hasValue(1);
  }

  @Test
  void followsAClassicCityLoadedWhileTheGraphIsOpen() {
    board.showCity(new History(), new RecordingEvents(), () -> false);

    assertThat(board.view().available()).doesNotContain(GraphData.TRAFFIC);
  }
}

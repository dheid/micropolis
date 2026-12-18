// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class GraphViewTest {
  private static final double SCALE = 256.0;

  private final History history = new History();

  private static List<Double> moneyOf(GraphBoard board) {
    return board.view().curves().stream()
        .filter(curve -> curve.data() == GraphData.MONEY)
        .findFirst()
        .orElseThrow()
        .heights();
  }

  private GraphBoard board() {
    return new GraphBoard(history, new RecordingEvents());
  }

  @Test
  void drawsTheNewestEntryAtTheRightEndOfTheShortRange() {
    history.getMoney()[0] = 128;

    assertThat(moneyOf(board()).get(119)).isEqualTo(128 / SCALE);
  }

  @Test
  void drawsTheOldestShownEntryAtTheLeftEndOfTheShortRange() {
    history.getMoney()[119] = 64;

    assertThat(moneyOf(board()).get(0)).isEqualTo(64 / SCALE);
  }

  @Test
  void drawsTheLongRangeFromTheSecondHalfOfTheHistory() {
    history.getMoney()[239] = 32;
    GraphBoard board = board();
    board.setPeriod(TimePeriod.ONETWENTY_YEARS);

    assertThat(moneyOf(board).get(0)).isEqualTo(32 / SCALE);
  }

  @Test
  void scalesToTheLargestValueOfAnyCurveWhenItExceedsTheMinimum() {
    history.getRes()[10] = 512;
    history.getMoney()[0] = 256;

    assertThat(moneyOf(board()).get(119)).isEqualTo(0.5);
  }

  @Test
  void listsTheCurveEndingLowestFirst() {
    history.getMoney()[0] = 100;
    history.getPollution()[0] = 50;

    assertThat(board().view().curves())
        .extracting(GraphCurve::data)
        .containsExactly(GraphData.POLLUTION, GraphData.MONEY);
  }

  @Test
  void keepsTheOrderOfTheDataForCurvesThatEndEqually() {
    GraphBoard board = board();
    board.toggle(GraphData.RESPOP);

    assertThat(board.view().curves())
        .extracting(GraphCurve::data)
        .containsExactly(GraphData.RESPOP, GraphData.MONEY, GraphData.POLLUTION);
  }
}

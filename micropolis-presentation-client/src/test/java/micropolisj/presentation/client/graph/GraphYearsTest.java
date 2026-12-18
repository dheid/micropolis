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
import org.junit.jupiter.api.Test;

class GraphYearsTest {
  private final History history = new History();

  private GraphBoard board() {
    return new GraphBoard(history, new RecordingEvents());
  }

  @Test
  void marksAYearEveryTwelveCensusesInTheShortRange() {
    history.setCityTime(4 * 119 + 4 * 12 * 5);

    assertThat(board().view().years())
        .extracting(YearMark::year)
        .containsExactly(1905, 1906, 1907, 1908, 1909, 1910, 1911, 1912, 1913, 1914);
  }

  @Test
  void marksADecadeEveryTenYearsInTheLongRange() {
    history.setCityTime(4 * 12 * 119);
    GraphBoard board = board();
    board.setPeriod(TimePeriod.ONETWENTY_YEARS);

    assertThat(board.view().years())
        .extracting(YearMark::year)
        .containsExactly(1900, 1910, 1920, 1930, 1940, 1950, 1960, 1970, 1980, 1990, 2000, 2010);
  }

  @Test
  void placesNeighboringYearsInDifferentRows() {
    history.setCityTime(4 * 119);

    assertThat(board().view().years())
        .extracting(YearMark::row)
        .containsExactly(1, 0, 1, 0, 1, 0, 1, 0, 1, 0);
  }

  @Test
  void placesAYearAtTheStepOfItsCensus() {
    history.setCityTime(4 * 120);

    assertThat(board().view().years().get(0).step()).isEqualTo(11);
  }
}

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

class GraphDataTest {

  @Test
  void residentialSeriesIsResidentialPopulation() {
    History history = new History();
    history.getRes()[0] = 7;

    assertThat(GraphData.RESPOP.series(history)).containsExactly(history.getRes());
  }

  @Test
  void moneySeriesIsMoneyHistory() {
    History history = new History();
    history.getMoney()[3] = 42;

    assertThat(GraphData.MONEY.series(history)[3]).isEqualTo(42);
  }

  @Test
  void pollutionSeriesIsPollutionHistory() {
    History history = new History();
    history.getPollution()[5] = 9;

    assertThat(GraphData.POLLUTION.series(history)[5]).isEqualTo(9);
  }

  @Test
  void compopSeriesIsCommercialPopulation() {
    History history = new History();
    history.getCom()[2] = 3;

    assertThat(GraphData.COMPOP.series(history)[2]).isEqualTo(3);
  }

  @Test
  void indpopSeriesIsIndustrialPopulation() {
    History history = new History();
    history.getInd()[4] = 6;

    assertThat(GraphData.INDPOP.series(history)[4]).isEqualTo(6);
  }

  @Test
  void crimeSeriesIsCrimeHistory() {
    History history = new History();
    history.getCrime()[1] = 11;

    assertThat(GraphData.CRIME.series(history)[1]).isEqualTo(11);
  }
}

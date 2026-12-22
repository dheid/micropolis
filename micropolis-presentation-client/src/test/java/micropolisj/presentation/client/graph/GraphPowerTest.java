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
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class GraphPowerTest {
  private final History history = new History();
  private final AtomicBoolean modern = new AtomicBoolean(true);
  private final GraphBoard board = new GraphBoard(history, new RecordingEvents(), modern::get);

  private GraphCurve power(TimePeriod period) {
    board.toggle(GraphData.POWER);
    board.setPeriod(period);
    return board.view().curves().stream()
        .filter(curve -> curve.data() == GraphData.POWER)
        .findFirst()
        .orElseThrow();
  }

  @Test
  void offersNoPowerCurveInTheClassicMode() {
    modern.set(false);

    assertThat(board.view().available()).doesNotContain(GraphData.POWER);
  }

  @Test
  void addsThePowerCurveWhenTheCityBecomesModern() {
    modern.set(false);
    board.toggle(GraphData.POWER);
    modern.set(true);

    assertThat(board.view().curves()).extracting(GraphCurve::data).contains(GraphData.POWER);
  }

  @Test
  void carriesTheNewestPowerEntryOfTheShortRange() {
    history.getPower()[0] = 90;

    assertThat(power(TimePeriod.TEN_YEARS).latestValue()).isEqualTo(90);
  }

  @Test
  void carriesTheNewestPowerEntryOfTheLongRange() {
    history.getPower()[120] = 33;

    assertThat(power(TimePeriod.ONETWENTY_YEARS).latestValue()).isEqualTo(33);
  }

  @Test
  void countsThePowerChangeSinceTheOldestShownEntry() {
    history.getPower()[0] = 40;
    history.getPower()[119] = 100;

    assertThat(power(TimePeriod.TEN_YEARS).change()).isEqualTo(-60);
  }

  @Test
  void drawsFullPowerUseAtTheFullHeightWhateverTheOtherCurvesAre() {
    history.getMoney()[0] = 1000;
    history.getPower()[0] = 100;

    assertThat(power(TimePeriod.TEN_YEARS).latest()).isEqualTo(1.0);
  }

  @Test
  void removesThePowerCurveWhenAClassicCityIsLoaded() {
    board.toggle(GraphData.POWER);
    board.showCity(new History(), new RecordingEvents(), () -> false);

    assertThat(board.view().curves()).extracting(GraphCurve::data).doesNotContain(GraphData.POWER);
  }
}

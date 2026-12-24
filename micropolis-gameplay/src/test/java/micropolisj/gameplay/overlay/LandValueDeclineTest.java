// This file is part of MicropolisJ.
// Copyright (C) 2026 MicropolisJ contributors
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The count of the years in a row in which the land value of a cell fell. */
class LandValueDeclineTest {

  private final OverlayGrid landValue = new OverlayGrid(8, 8, OverlayGrid.HALF);
  private final LandValueDecline decline = new LandValueDecline(8, 8);

  private int fallingYearsAfter(int... yearlyValues) {
    for (int value : yearlyValues) {
      landValue.setCell(1, 2, value);
      decline.closeYear(landValue);
    }
    return decline.getFallingYears().cellAt(1, 2);
  }

  @Test
  void countsEveryYearInARowInWhichTheValueFell() {
    assertThat(fallingYearsAfter(30, 20, 10)).isEqualTo(2);
  }

  @Test
  void theFirstYearTurnOnlyRemembersTheValue() {
    assertThat(fallingYearsAfter(10, 2)).isOne();
  }

  @Test
  void aRiseEndsTheRun() {
    fallingYearsAfter(30, 20);

    assertThat(fallingYearsAfter(25)).isZero();
  }

  @Test
  void aFallOfFourPointsDoesNotCount() {
    fallingYearsAfter(40, 30);

    assertThat(fallingYearsAfter(26)).isZero();
  }

  @Test
  void aCellWithNothingBuiltCountsNoYear() {
    fallingYearsAfter(30, 20);

    assertThat(fallingYearsAfter(0)).isZero();
  }

  @Test
  void theCountStopsAt255() {
    for (int value = 2000; value > 0; value -= 5) {
      fallingYearsAfter(value);
    }

    assertThat(decline.getFallingYears().cellAt(1, 2)).isEqualTo(255);
  }

  @Test
  void afterForgettingTheNextYearTurnCountsNoFall() {
    fallingYearsAfter(40, 30);
    decline.forget();

    assertThat(fallingYearsAfter(20)).isZero();
  }
}

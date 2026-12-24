// This file is part of MicropolisJ.
// Copyright (C) 2026 MicropolisJ contributors
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.economy.TaxCollector;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * Counts for each cell of the land value how many years in a row its value fell. It only observes:
 * it draws no chance and only the warning of the advisor reads it. A city file does not keep it.
 */
final class LandValueDecline implements Checkpointed {

  /** A fall of the land value by no more than this within a year does not count. */
  private static final int TOLERANCE = 4;

  private static final int MAX_YEARS = 255;

  /** The value of each cell at the last year turn, 0 where nothing was built or none passed. */
  private final OverlayGrid lastYear;

  @Getter(AccessLevel.PACKAGE)
  private final OverlayGrid fallingYears;

  LandValueDecline(int cityWidth, int cityHeight) {
    lastYear = new OverlayGrid(cityWidth, cityHeight, OverlayGrid.HALF);
    fallingYears = new OverlayGrid(cityWidth, cityHeight, OverlayGrid.HALF);
  }

  /** Closes the year if the finished land value scan is that of the week in which it turns. */
  void observe(OverlayView landValue, int cityTime) {
    if (cityTime % TaxCollector.TAXFREQ == 0) {
      closeYear(landValue);
    }
  }

  /**
   * Compares the land value with that of the last year turn and remembers it for the next one. A
   * cell without a value then, or without one now, has nothing to fall from.
   */
  void closeYear(OverlayView landValue) {
    for (int column = 0; column < fallingYears.getColumns(); column++) {
      for (int row = 0; row < fallingYears.getRows(); row++) {
        int now = landValue.cellAt(column, row);
        int before = lastYear.cellAt(column, row);
        boolean fell = before != 0 && now != 0 && before - now > TOLERANCE;
        int years = fell ? Math.min(fallingYears.cellAt(column, row) + 1, MAX_YEARS) : 0;
        fallingYears.setCell(column, row, years);
        lastYear.setCell(column, row, now);
      }
    }
  }

  void forget() {
    lastYear.clear();
    fallingYears.clear();
  }

  @Override
  public void sync(StateCursor state) {
    lastYear.sync(state);
    fallingYears.sync(state);
  }
}

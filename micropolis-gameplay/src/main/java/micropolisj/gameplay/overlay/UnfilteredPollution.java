// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

/**
 * The pollution as it would be without the woods and parks that filter it (#1302). The average is
 * taken over its blocks: over those still polluted, it would rise when greenery cleans the lightly
 * polluted ones. Each scan writes the grids anew, so they are no state.
 */
final class UnfilteredPollution {

  private final PollutionSpread spread;
  private final OverlayGrid emitted;
  private final OverlayGrid smoothed;

  UnfilteredPollution(PollutionSpread spread, int width, int height) {
    this.spread = spread;
    emitted = new OverlayGrid(width, height, OverlayGrid.HALF);
    smoothed = new OverlayGrid(width, height, OverlayGrid.HALF);
  }

  void emit(int column, int row, int level) {
    emitted.setCell(column, row, level);
  }

  /** Spreads what was emitted and counts the blocks it reaches. */
  int spreadAndCount(int cityTime) {
    spread.spread(emitted, smoothed, cityTime);
    int blocks = 0;
    for (int column = 0; column < emitted.getColumns(); column++) {
      for (int row = 0; row < emitted.getRows(); row++) {
        if (emitted.cellAt(column, row) > 0) {
          blocks++;
        }
      }
    }
    return blocks;
  }
}

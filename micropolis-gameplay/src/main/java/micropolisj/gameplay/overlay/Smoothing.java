// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import micropolisj.foundation.view.OverlayView;

/**
 * The ways the original spreads overlay values to the neighboring sections. Each one reads only the
 * source and overwrites every value of the target, which therefore must be another grid.
 */
final class Smoothing {

  private static final int MAX_DIFFUSED = 255;

  private Smoothing() {}

  /** Used for pollution and population density. */
  static void diffuse(OverlayView source, OverlayGrid target) {
    for (int row = 0; row < source.getRows(); row++) {
      for (int column = 0; column < source.getColumns(); column++) {
        int sum = source.cellAt(column, row) + neighbors(source, column, row);
        target.setCell(column, row, Math.min(sum / 4, MAX_DIFFUSED));
      }
    }
  }

  /** Used for the coverage of fire and police stations. */
  static void average(OverlayView source, OverlayGrid target) {
    for (int row = 0; row < source.getRows(); row++) {
      for (int column = 0; column < source.getColumns(); column++) {
        int sum = neighbors(source, column, row) / 4 + source.cellAt(column, row);
        // unsigned shift: the average stays correct if the sum overflows (values are never
        // negative)
        target.setCell(column, row, sum >>> 1);
      }
    }
  }

  /** Used for the natural land features. */
  static void blendTerrain(OverlayView source, OverlayGrid target) {
    for (int row = 0; row < source.getRows(); row++) {
      for (int column = 0; column < source.getColumns(); column++) {
        int value = neighbors(source, column, row) / 4 + source.cellAt(column, row) / 2;
        target.setCell(column, row, value);
      }
    }
  }

  private static int neighbors(OverlayView grid, int column, int row) {
    int sum = 0;
    if (column > 0) {
      sum += grid.cellAt(column - 1, row);
    }
    if (column + 1 < grid.getColumns()) {
      sum += grid.cellAt(column + 1, row);
    }
    if (row > 0) {
      sum += grid.cellAt(column, row - 1);
    }
    if (row + 1 < grid.getRows()) {
      sum += grid.cellAt(column, row + 1);
    }
    return sum;
  }
}

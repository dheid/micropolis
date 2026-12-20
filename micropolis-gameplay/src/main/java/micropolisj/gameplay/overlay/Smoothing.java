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
 * The ways overlay values spread to the neighboring sections, the original ones and those of the
 * modern mode. Each one reads only the source and overwrites every value of the target, which
 * therefore must be another grid.
 */
final class Smoothing {

  private static final int MAX_DIFFUSED = 255;

  /** The binomial weights, close to a Gaussian with a sigma of one cell, that is two tiles. */
  private static final int[] GAUSSIAN_WEIGHTS = {1, 4, 6, 4, 1};

  private static final int GAUSSIAN_TOTAL = 16;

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

  /**
   * The pollution of the modern mode: rows from {@code source} into {@code spare}, columns from
   * there into {@code target}, so that it falls smoothly with the distance.
   */
  static void gaussian(OverlayView source, OverlayGrid spare, OverlayGrid target) {
    weighAlong(source, spare, 1, 0);
    weighAlong(spare, target, 0, 1);
  }

  /** One pass of the kernel; cells outside the map count as 0. */
  private static void weighAlong(
      OverlayView source, OverlayGrid target, int columnStep, int rowStep) {
    int radius = GAUSSIAN_WEIGHTS.length / 2;
    for (int row = 0; row < source.getRows(); row++) {
      for (int column = 0; column < source.getColumns(); column++) {
        int sum = 0;
        for (int i = 0; i < GAUSSIAN_WEIGHTS.length; i++) {
          int x = column + (i - radius) * columnStep;
          int y = row + (i - radius) * rowStep;
          if (x >= 0 && x < source.getColumns() && y >= 0 && y < source.getRows()) {
            sum += GAUSSIAN_WEIGHTS[i] * source.cellAt(x, y);
          }
        }
        target.setCell(column, row, Math.min(sum / GAUSSIAN_TOTAL, MAX_DIFFUSED));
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

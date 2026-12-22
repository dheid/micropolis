// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** Rates the crime of each part of the city (0-250) from land value, density, unrest and police. */
final class CrimeScan implements Checkpointed {

  private static final int BASE = 128;
  private static final int MAX_BEFORE_POLICE = 300;
  private static final int MAX = 250;

  @Getter(AccessLevel.PACKAGE)
  private final OverlayGrid crime;

  private final RandomGenerator random;

  CrimeScan(int width, int height, RandomGenerator random) {
    crime = new OverlayGrid(width, height, OverlayGrid.HALF);
    this.random = random;
  }

  /**
   * Updates the crime of all places with a land value.
   *
   * @param unrest the crime that the unemployment adds to every place, before the police
   * @return the average crime of these places
   */
  int scan(OverlayView landValue, OverlayView density, OverlayView police, int unrest) {
    int count = 0;
    int sum = 0;
    int max = 0;
    int size = crime.getCellSize();
    for (int row = 0; row < crime.getRows(); row++) {
      for (int column = 0; column < crime.getColumns(); column++) {
        int value = landValue.cellAt(column, row);
        if (value == 0) {
          crime.setCell(column, row, 0);
          continue;
        }
        count++;
        int z = Math.min(MAX_BEFORE_POLICE, BASE - value + density.cellAt(column, row) + unrest);
        z -= police.valueAt(column * size, row * size);
        z = Math.max(0, Math.min(MAX, z));
        crime.setCell(column, row, z);

        sum += z;
        // the original keeps the worst place but never uses it; its random draws remain
        if (z > max || (z == max && random.nextInt(4) == 0)) {
          max = z;
        }
      }
    }
    return count == 0 ? 0 : sum / count;
  }

  @Override
  public void sync(StateCursor state) {
    crime.sync(state);
  }
}

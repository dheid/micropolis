// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * How fast each part of the city grows, between -200 and 200. Used for reporting only; the number
 * has no effect on the simulation.
 */
public final class GrowthRateMap implements Checkpointed {

  private static final int LIMIT = 200;

  @Getter(AccessLevel.PACKAGE)
  private final OverlayGrid rates;

  public GrowthRateMap(int width, int height) {
    rates = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
  }

  public void add(int xpos, int ypos, int amount) {
    rates.add(xpos, ypos, amount);
  }

  /** Moves every rate one step towards zero. */
  public void decay() {
    for (int row = 0; row < rates.getRows(); row++) {
      for (int column = 0; column < rates.getColumns(); column++) {
        rates.setCell(column, row, decayed(rates.cellAt(column, row)));
      }
    }
  }

  private static int decayed(int rate) {
    if (rate == 0) {
      return 0;
    }
    int next = rate - Integer.signum(rate);
    // as in the original, a rate beyond the limit is set to the limit instead of counted down
    return Math.abs(rate) > LIMIT ? Integer.signum(rate) * LIMIT : next;
  }

  @Override
  public void sync(StateCursor state) {
    rates.sync(state);
  }
}

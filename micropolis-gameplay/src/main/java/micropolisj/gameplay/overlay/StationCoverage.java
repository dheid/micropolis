// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import lombok.Getter;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The area the fire or police stations of the city protect. */
public final class StationCoverage implements Checkpointed {

  private static final int PASSES = 3;

  /** What the stations of the current cycle add, before and after spreading. */
  private final OverlayGrid stations;

  private final OverlayGrid spare;

  @Getter private final OverlayGrid coverage;

  StationCoverage(int width, int height) {
    stations = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
    spare = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
    coverage = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
  }

  public void addStation(int xpos, int ypos, int strength) {
    stations.add(xpos, ypos, strength);
  }

  /** Forgets the stations, but keeps the coverage. */
  void clearStations() {
    stations.clear();
  }

  void spread() {
    for (int pass = 0; pass < PASSES; pass++) {
      Smoothing.average(stations, spare);
      stations.swap(spare);
    }
    coverage.copyFrom(stations);
  }

  @Override
  public void sync(StateCursor state) {
    stations.sync(state);
    spare.sync(state);
    coverage.sync(state);
  }
}

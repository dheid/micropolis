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

/**
 * The traffic density of each part of the city (0-240). Below 64 no cars are animated, up to 192
 * the traffic is light, above it is heavy.
 */
public final class TrafficMap implements Checkpointed {

  private static final int TRIP = 50;

  /**
   * What a train adds to a cell: a quarter of a car trip, rounded down, because a rail carries
   * about four times what a road does (#1303).
   */
  private static final int RAIL_TRIP = 12;

  private static final int JAM = 240;
  private static final int JAM_ODDS = 6;
  private static final int HEAVY = 200;
  private static final int HEAVY_DECAY = 34;
  private static final int LIGHT_DECAY = 24;

  /** Scales the average density to the value the city evaluation expects. */
  private static final double AVERAGE_SCALE = 2.4;

  @Getter(AccessLevel.PACKAGE)
  private final OverlayGrid density;

  TrafficMap(int width, int height) {
    density = new OverlayGrid(width, height, OverlayGrid.HALF);
  }

  /**
   * Counts a trip through this place.
   *
   * @return true if the place is so jammed that it is worth a police helicopter
   */
  public boolean addTrip(int xpos, int ypos, RandomGenerator random) {
    int value = density.valueAt(xpos, ypos) + TRIP;
    boolean jammed = value > JAM && random.nextInt(JAM_ODDS) == 0;
    // the original caps only when jammed and lets its byte wrap around, so jams looked empty
    density.setValue(xpos, ypos, Math.min(value, JAM));
    return jammed;
  }

  /** Counts a trip over a rail through this place; a rail never calls the police helicopter. */
  public void addRailTrip(int xpos, int ypos) {
    density.setValue(xpos, ypos, Math.min(density.valueAt(xpos, ypos) + RAIL_TRIP, JAM));
  }

  void decay() {
    for (int row = 0; row < density.getRows(); row++) {
      for (int column = 0; column < density.getColumns(); column++) {
        int value = density.cellAt(column, row);
        if (value > HEAVY) {
          density.setCell(column, row, value - HEAVY_DECAY);
        } else if (value != 0) {
          density.setCell(column, row, Math.max(0, value - LIGHT_DECAY));
        }
      }
    }
  }

  /** The average traffic of the tiles that have a land value. */
  int average(OverlayView landValue, int width, int height) {
    int total = 0;
    // the original starts counting at one
    int count = 1;
    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        if (landValue.valueAt(x, y) != 0) {
          total += density.valueAt(x, y);
          count++;
        }
      }
    }
    return (int) Math.round((double) total / count * AVERAGE_SCALE);
  }

  @Override
  public void sync(StateCursor state) {
    density.sync(state);
  }
}

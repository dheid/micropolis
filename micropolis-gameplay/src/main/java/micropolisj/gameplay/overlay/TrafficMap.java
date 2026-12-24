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
import micropolisj.gameplay.state.StateLayout;

/**
 * The traffic density of each part of the city (0-240). Below 64 no cars are animated, up to 192
 * the traffic is light, above it is heavy.
 */
public final class TrafficMap implements Checkpointed {

  private static final int TRIP = 50;

  /**
   * What a trip adds on a wide road: a quarter, rounded down, as on a rail. With half, the main
   * roads of a busy city stayed as jammed as normal ones (#399).
   */
  private static final int WIDE_TRIP = TRIP / 4;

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

  /** The cars on the roads. */
  @Getter(AccessLevel.PACKAGE)
  private final OverlayGrid density;

  /** The trains, apart from the cars, because a rail beside a road lies in the same cell. */
  @Getter(AccessLevel.PACKAGE)
  private final OverlayGrid rails;

  TrafficMap(int width, int height) {
    density = new OverlayGrid(width, height, OverlayGrid.HALF);
    rails = new OverlayGrid(width, height, OverlayGrid.HALF);
  }

  /**
   * Counts a trip through this place.
   *
   * @return true if the place is so jammed that it is worth a police helicopter
   */
  public boolean addTrip(int xpos, int ypos, RandomGenerator random) {
    return addCars(xpos, ypos, TRIP, random);
  }

  /** The same for a trip over a wide road, which fills a quarter as much. */
  public boolean addWideTrip(int xpos, int ypos, RandomGenerator random) {
    return addCars(xpos, ypos, WIDE_TRIP, random);
  }

  private boolean addCars(int xpos, int ypos, int cars, RandomGenerator random) {
    int value = density.valueAt(xpos, ypos) + cars;
    boolean jammed = value > JAM && random.nextInt(JAM_ODDS) == 0;
    // the original caps only when jammed and lets its byte wrap around, so jams looked empty
    density.setValue(xpos, ypos, Math.min(value, JAM));
    return jammed;
  }

  /** Counts a trip over a rail through this place; a rail never calls the police helicopter. */
  public void addRailTrip(int xpos, int ypos) {
    rails.setValue(xpos, ypos, Math.min(rails.valueAt(xpos, ypos) + RAIL_TRIP, JAM));
  }

  void decay() {
    decay(density);
    decay(rails);
  }

  private static void decay(OverlayGrid grid) {
    for (int row = 0; row < grid.getRows(); row++) {
      for (int column = 0; column < grid.getColumns(); column++) {
        int value = grid.cellAt(column, row);
        if (value > HEAVY) {
          grid.setCell(column, row, value - HEAVY_DECAY);
        } else if (value != 0) {
          grid.setCell(column, row, Math.max(0, value - LIGHT_DECAY));
        }
      }
    }
  }

  /** The average of the traffic over the tiles that have a land value. */
  static int average(OverlayView traffic, OverlayView landValue, int width, int height) {
    int total = 0;
    // the original starts counting at one
    int count = 1;
    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        if (landValue.valueAt(x, y) != 0) {
          total += traffic.valueAt(x, y);
          count++;
        }
      }
    }
    return (int) Math.round((double) total / count * AVERAGE_SCALE);
  }

  @Override
  public void sync(StateCursor state) {
    density.sync(state);
    state.since(StateLayout.RAIL_TRAFFIC, rails, rails::clear);
  }
}

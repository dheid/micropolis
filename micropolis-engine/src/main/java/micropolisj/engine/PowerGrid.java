// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.NUCLEAR;
import static micropolisj.engine.map.TileConstants.POWERPLANT;
import static micropolisj.engine.map.TileConstants.isConductive;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import micropolisj.engine.map.CityLocation;

/** Distributes the power of the plants along the conducting tiles. */
final class PowerGrid {
  private static final int NORTH = 0;
  private static final int STAY = 4;

  /** Offsets of the neighbors to the north, east, south and west, and of the tile itself. */
  private static final int[] DX = {0, 1, 0, -1, 0};

  private static final int[] DY = {-1, 0, 1, 0, 0};

  /** A line continues in one direction and may branch off in a second one. */
  private static final int BRANCHING = 2;

  private final Micropolis city;
  private final boolean[][] powered;
  private final List<CityLocation> pending = new ArrayList<>();

  PowerGrid(Micropolis city, int width, int height) {
    this.city = city;
    this.powered = new boolean[height][width];
  }

  /** The power plants that the next {@link #distribute} starts from. */
  List<CityLocation> plants() {
    return pending;
  }

  boolean isPowered(int x, int y) {
    return powered[y][x];
  }

  /**
   * Follows the lines from all plants, using up to {@code capacity} tiles of power.
   *
   * @return false if the capacity did not suffice
   */
  boolean distribute(int capacity) {
    for (boolean[] row : powered) {
      Arrays.fill(row, false);
    }

    // Note: brownouts are based on total number of power plants, not the number
    // of powerplants connected to your city.
    int left = capacity;

    // This is kind of odd algorithm, but I haven't the heart to rewrite it at
    // this time.
    while (left >= 0 && !pending.isEmpty()) {
      left = follow(pending.removeLast(), left);
    }
    return left >= 0;
  }

  /**
   * Powers one line from {@code loc} to its end, queueing the branches.
   *
   * @return the capacity left, negative if it ran out
   */
  private int follow(CityLocation loc, int capacity) {
    int left = capacity;
    int direction = STAY;
    int connections;
    do {
      left--;
      if (left < 0) {
        return left;
      }
      move(loc, direction);
      powered[loc.getY()][loc.getX()] = true;

      connections = 0;
      for (int dir = NORTH; dir < STAY && connections < BRANCHING; dir++) {
        if (needsPower(loc, dir)) {
          connections++;
          direction = dir;
        }
      }
      if (connections == BRANCHING) {
        pending.add(new CityLocation(loc.getX(), loc.getY()));
      }
    } while (connections != 0);
    return left;
  }

  /** Whether the neighbor in the given direction conducts and has not been reached yet. */
  private boolean needsPower(CityLocation loc, int direction) {
    int x = loc.getX();
    int y = loc.getY();

    boolean needed = false;
    if (move(loc, direction)) {
      char tile = city.getTile(loc.getX(), loc.getY());
      needed =
          isConductive(tile)
              && tile != NUCLEAR
              && tile != POWERPLANT
              && !isPowered(loc.getX(), loc.getY());
    }

    loc.setX(x);
    loc.setY(y);
    return needed;
  }

  /** Moves north, east, south, west or not at all, unless that would leave the map. */
  private boolean move(CityLocation loc, int direction) {
    int x = loc.getX() + DX[direction];
    int y = loc.getY() + DY[direction];
    if (!city.testBounds(x, y)) {
      return false;
    }
    loc.setX(x);
    loc.setY(y);
    return true;
  }
}

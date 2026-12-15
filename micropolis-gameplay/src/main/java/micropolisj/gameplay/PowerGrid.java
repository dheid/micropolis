// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static micropolisj.foundation.map.TileConstants.isConductive;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.event.MicropolisMessage;

/** Distributes the power of the plants along the conducting tiles. */
public final class PowerGrid {
  private static final int NORTH = 0;
  private static final int STAY = 4;

  /** Offsets of the neighbors to the north, east, south and west, and of the tile itself. */
  private static final int[] DX = {0, 1, 0, -1, 0};

  private static final int[] DY = {-1, 0, 1, 0, 0};

  /** A line continues in one direction and may branch off in a second one. */
  private static final int BRANCHING = 2;

  /** Tiles that a coal and a nuclear power plant can supply. */
  private static final int COAL_PLANT_CAPACITY = 700;

  private static final int NUCLEAR_PLANT_CAPACITY = 2000;

  private final CityMap map;
  private final Census census;
  private final CityEvents events;
  private final boolean[][] powered;

  @Getter private final List<CityLocation> plants = new ArrayList<>();

  PowerGrid(CityMap map, Census census, CityEvents events) {
    this.map = map;
    this.census = census;
    this.events = events;
    powered = new boolean[map.getHeight()][map.getWidth()];
  }

  /** Distributes the power of the counted plants and reports a brownout if it does not suffice. */
  void scan() {
    int capacity =
        census.get(CensusCounter.COAL_PLANT) * COAL_PLANT_CAPACITY
            + census.get(CensusCounter.NUCLEAR_PLANT) * NUCLEAR_PLANT_CAPACITY;
    if (!distribute(capacity)) {
      events.cityMessage(MicropolisMessage.BROWNOUTS_REPORT, null);
    }
  }

  /** Finds and counts the plants of a loaded map and distributes their power. */
  void restore() {
    census.clear(CensusCounter.COAL_PLANT);
    census.clear(CensusCounter.NUCLEAR_PLANT);
    plants.clear();
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        int tile = map.getTile(x, y);
        if (tile == NUCLEAR) {
          census.count(CensusCounter.NUCLEAR_PLANT);
          plants.add(new CityLocation(x, y));
        } else if (tile == POWERPLANT) {
          census.count(CensusCounter.COAL_PLANT);
          plants.add(new CityLocation(x, y));
        }
      }
    }
    scan();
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
    // of powerplants connected to your map.
    int left = capacity;

    // This is kind of odd algorithm, but I haven't the heart to rewrite it at
    // this time.
    while (left >= 0 && !plants.isEmpty()) {
      left = follow(plants.removeLast(), left);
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
        plants.add(new CityLocation(loc.getX(), loc.getY()));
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
      char tile = map.getTile(loc.getX(), loc.getY());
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
    if (!map.testBounds(x, y)) {
      return false;
    }
    loc.setX(x);
    loc.setY(y);
    return true;
  }
}

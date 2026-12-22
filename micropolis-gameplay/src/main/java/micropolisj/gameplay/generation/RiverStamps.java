// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.generation;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.RIVER;

import micropolisj.gameplay.CityMap;

/** Puts round pieces of river onto the map. */
final class RiverStamps {
  private static final char[][] BIG_STAMP = {
    {0, 0, 0, 3, 3, 3, 0, 0, 0},
    {0, 0, 3, 2, 2, 2, 3, 0, 0},
    {0, 3, 2, 2, 2, 2, 2, 3, 0},
    {3, 2, 2, 2, 2, 2, 2, 2, 3},
    {3, 2, 2, 2, 4, 2, 2, 2, 3},
    {3, 2, 2, 2, 2, 2, 2, 2, 3},
    {0, 3, 2, 2, 2, 2, 2, 3, 0},
    {0, 0, 3, 2, 2, 2, 3, 0, 0},
    {0, 0, 0, 3, 3, 3, 0, 0, 0}
  };
  private static final char[][] SMALL_STAMP = {
    {0, 0, 3, 3, 0, 0},
    {0, 3, 2, 2, 3, 0},
    {3, 2, 2, 2, 2, 3},
    {3, 2, 2, 2, 2, 3},
    {0, 3, 2, 2, 3, 0},
    {0, 0, 3, 3, 0, 0}
  };

  private final CityMap cityMap;
  private final char[][] map;

  RiverStamps(CityMap cityMap) {
    this.cityMap = cityMap;
    map = cityMap.getTiles();
  }

  void big(int left, int top) {
    stamp(BIG_STAMP, left, top);
  }

  void small(int left, int top) {
    stamp(SMALL_STAMP, left, top);
  }

  private void stamp(char[][] matrix, int left, int top) {
    for (int x = 0; x < matrix[0].length; x++) {
      for (int y = 0; y < matrix.length; y++) {
        putOnMap(matrix[y][x], left + x, top + y);
      }
    }
  }

  private void putOnMap(char mapChar, int x, int y) {
    if (mapChar == 0 || !cityMap.testBounds(x, y)) {
      return;
    }

    char tmp = map[y][x];
    if (tmp != DIRT) {
      tmp &= NUMBER_MASK;
      if (tmp == RIVER && mapChar != CHANNEL) {
        return;
      }
      if (tmp == CHANNEL) {
        return;
      }
    }
    map[y][x] = mapChar;
  }
}

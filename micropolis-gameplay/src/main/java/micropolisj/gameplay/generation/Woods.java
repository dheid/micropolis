// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.generation;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.WOODS;
import static micropolisj.foundation.map.TileConstants.isTree;

import java.util.Random;
import micropolisj.gameplay.CityMap;

/** Scatters woods over the land. */
final class Woods {
  private static final char[] TREE_EDGE_TABLE = {
    0, 0, 0, 34,
    0, 0, 36, 35,
    0, 32, 0, 33,
    30, 31, 29, 37
  };

  private final CityMap cityMap;
  private final char[][] map;
  private final Random random;

  Woods(CityMap cityMap, Random random) {
    this.cityMap = cityMap;
    map = cityMap.getTiles();
    this.random = random;
  }

  void plant() {
    int amount = random.nextInt(101) + 50;

    for (int i = 0; i < amount; i++) {
      int x = random.nextInt(map[0].length);
      int y = random.nextInt(map.length);
      splash(x, y);
    }

    smoothEdges();
  }

  private void splash(int startX, int startY) {
    int steps = random.nextInt(151) + 50;
    int x = startX;
    int y = startY;

    for (int z = 0; z < steps; z++) {
      int direction = random.nextInt(8);
      x += Compass.stepX(direction);
      y += Compass.stepY(direction);

      if (!cityMap.testBounds(x, y)) {
        return;
      }

      if ((map[y][x] & NUMBER_MASK) == DIRT) {
        map[y][x] = WOODS;
      }
    }
  }

  /** Replaces the rough edges of the woods with the matching tiles, in two passes. */
  void smoothEdges() {
    smoothEdgesOnce();
    smoothEdgesOnce();
  }

  private void smoothEdgesOnce() {
    for (int y = 0; y < map.length; y++) {
      for (int x = 0; x < map[y].length; x++) {
        if (isTree(map[y][x])) {
          char temp = TREE_EDGE_TABLE[Neighborhood.mask(cityMap, x, y, this::isWooded)];
          if (temp != 0 && temp != WOODS && (x + y & 1) != 0) {
            temp = (char) (temp - 8);
          }
          map[y][x] = temp;
        }
      }
    }
  }

  private boolean isWooded(int x, int y) {
    return isTree(map[y][x]);
  }
}

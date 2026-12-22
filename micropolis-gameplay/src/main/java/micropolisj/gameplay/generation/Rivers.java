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
import static micropolisj.foundation.map.TileConstants.REDGE;
import static micropolisj.foundation.map.TileConstants.RIVEDGE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.WOODS_HIGH;
import static micropolisj.foundation.map.TileConstants.WOODS_LOW;

import java.util.Random;
import micropolisj.gameplay.CityMap;

/** Lets rivers meander over the map and adds lakes. */
final class Rivers {
  private static final char[] RIVER_EDGE_TABLE = {
    RIVEDGE + 8,
    RIVEDGE + 8,
    RIVEDGE + 12,
    RIVEDGE + 10,
    RIVEDGE,
    RIVER,
    RIVEDGE + 14,
    RIVEDGE + 12,
    RIVEDGE + 4,
    RIVEDGE + 6,
    RIVER,
    RIVEDGE + 8,
    RIVEDGE + 2,
    RIVEDGE + 4,
    RIVEDGE,
    RIVER
  };

  /** One step in this many, out of a hundred, turns back to the main direction. */
  private static final int STRAIGHTEN_CHANCE = 10;

  private static final int CHANCE_RANGE = 101;
  private static final int TURN_THRESHOLD = 90;
  private static final int TURN_RANGE = 201;

  private final CityMap cityMap;
  private final char[][] map;
  private final Random random;
  private final RiverStamps stamps;
  private int mapX;
  private int mapY;
  private int dir;
  private int lastDir;

  Rivers(CityMap cityMap, Random random, RiverStamps stamps) {
    this.cityMap = cityMap;
    map = cityMap.getTiles();
    this.random = random;
    this.stamps = stamps;
  }

  /** Carves two big rivers in opposite directions and a small one, all from the given start. */
  void carve(int startX, int startY) {
    mapX = startX;
    mapY = startY;
    lastDir = random.nextInt(4);
    dir = lastDir;
    followBig();

    mapX = startX;
    mapY = startY;
    lastDir ^= 4;
    dir = lastDir;
    followBig();

    mapX = startX;
    mapY = startY;
    lastDir = random.nextInt(4);
    followSmall();
  }

  private void followBig() {
    while (cityMap.testBounds(mapX + 4, mapY + 4)) {
      stamps.big(mapX, mapY);
      meander();
    }
  }

  private void followSmall() {
    while (cityMap.testBounds(mapX + 3, mapY + 3)) {
      stamps.small(mapX, mapY);
      meander();
    }
  }

  private void meander() {
    if (random.nextInt(CHANCE_RANGE) < STRAIGHTEN_CHANCE) {
      dir = lastDir;
    } else {
      if (random.nextInt(TURN_RANGE) > TURN_THRESHOLD) {
        dir++;
      }
      if (random.nextInt(TURN_RANGE) > TURN_THRESHOLD) {
        dir--;
      }
    }
    mapX += Compass.stepX(dir);
    mapY += Compass.stepY(dir);
  }

  void addLakes() {
    int lakes = random.nextInt(11);

    for (int t = 0; t < lakes; t++) {
      int x = random.nextInt(map[0].length - 20) + 10;
      int y = random.nextInt(map.length - 19) + 10;
      int pieces = random.nextInt(13) + 2;

      for (int z = 0; z < pieces; z++) {
        int left = x - 6 + random.nextInt(13);
        int top = y - 6 + random.nextInt(13);

        if (random.nextInt(5) == 0) {
          stamps.big(left, top);
        } else {
          stamps.small(left, top);
        }
      }
    }
  }

  /** Replaces the rough edges of the water with the matching shore tiles. */
  void smoothEdges() {
    for (int y = 0; y < map.length; y++) {
      for (int x = 0; x < map[y].length; x++) {
        if (map[y][x] == REDGE) {
          char temp = RIVER_EDGE_TABLE[Neighborhood.mask(cityMap, x, y, this::isWater)];
          if (temp != RIVER && random.nextInt(2) != 0) {
            temp++;
          }
          map[y][x] = temp;
        }
      }
    }
  }

  private boolean isWater(int x, int y) {
    int tile = map[y][x] & NUMBER_MASK;
    return tile != DIRT && (tile < WOODS_LOW || tile > WOODS_HIGH);
  }
}

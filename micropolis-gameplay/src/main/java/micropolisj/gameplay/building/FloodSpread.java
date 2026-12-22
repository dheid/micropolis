// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FLOOD;
import static micropolisj.foundation.map.TileConstants.WOODS5;
import static micropolisj.foundation.map.TileConstants.isCombustible;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.random.RandomGenerator;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Disasters;
import micropolisj.gameplay.Zones;
import micropolisj.gameplay.disaster.Ruins;

/** A flooded tile spreads to its neighbors while the flood lasts and dries up afterwards. */
final class FloodSpread {
  private static final int[] DX = {0, 1, 0, -1};
  private static final int[] DY = {-1, 0, 1, 0};

  private final CityMap map;
  private final RandomGenerator random;
  private final Disasters disasters;
  private final Zones zones;
  private final Ruins ruins;

  FloodSpread(CityParts parts) {
    map = parts.getMap();
    random = parts.getRandom();
    disasters = parts.getDisasters();
    zones = parts.getZones();
    ruins = new Ruins(parts.getSettings());
  }

  void flow(int xpos, int ypos) {
    if (disasters.getFloodCnt() == 0) {
      if (random.nextInt(16) == 0) {
        map.setTile(xpos, ypos, DIRT);
      }
      return;
    }

    for (int dir = 0; dir < 4; dir++) {
      if (random.nextInt(8) == 0) {
        flood(xpos + DX[dir], ypos + DY[dir]);
      }
    }
  }

  private void flood(int x, int y) {
    if (!map.testBounds(x, y)) {
      return;
    }

    int t = map.getTile(x, y);
    if (isCombustible(t) || t == DIRT || (t >= WOODS5 && t < FLOOD)) {
      if (isZoneCenter(t)) {
        floodZone(x, y, t);
      } else {
        map.setTile(x, y, (char) water());
      }
    }
  }

  /** Floods a zone center, unless it is that of an empty zone that is spared. */
  private void floodZone(int x, int y, int center) {
    if (ruins.isSpared(center)) {
      return;
    }
    zones.kill(x, y, center);
    map.setTile(x, y, (char) ruins.ruinOf(center).orElseGet(this::water));
  }

  private int water() {
    return FLOOD + random.nextInt(3);
  }
}

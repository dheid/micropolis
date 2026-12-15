// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.isCombustible;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.random.RandomGenerator;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Zones;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.sprite.SpriteSpawner;

/** A burning tile spreads to its neighbors and eventually burns out. */
final class FireSpread {
  private static final int[] DX = {0, 1, 0, -1};
  private static final int[] DY = {-1, 0, 1, 0};

  private final CityMap map;
  private final RandomGenerator random;
  private final OverlayScans scans;
  private final Zones zones;
  private final SpriteSpawner spawner;

  FireSpread(CityParts parts) {
    map = parts.getMap();
    random = parts.getRandom();
    scans = parts.getScans();
    zones = parts.getZones();
    spawner = parts.getSpawner();
  }

  void burn(int xpos, int ypos) {
    // one in four times
    if (random.nextInt(4) != 0) {
      return;
    }

    for (int dir = 0; dir < 4; dir++) {
      if (random.nextInt(8) == 0) {
        ignite(xpos + DX[dir], ypos + DY[dir]);
      }
    }

    int cov = scans.getFireCoverage().getCoverage().valueAt(xpos, ypos);
    int rate = cov > 100 ? 1 : cov > 20 ? 2 : cov == 0 ? 10 : 3;

    if (random.nextInt(rate + 1) == 0) {
      map.setTile(xpos, ypos, (char) (RUBBLE + random.nextInt(4)));
    }
  }

  private void ignite(int x, int y) {
    if (!map.testBounds(x, y)) {
      return;
    }

    int c = map.getTile(x, y);
    if (!isCombustible(c)) {
      return;
    }
    if (isZoneCenter(c)) {
      zones.kill(x, y, c);
      if (c > IZB) { // explode
        spawner.explode(x, y);
      }
    }
    map.setTile(x, y, (char) (FIRE + random.nextInt(4)));
  }
}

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
import micropolisj.foundation.timing.Wind;
import micropolisj.foundation.timing.WindDirection;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.SimulationClock;
import micropolisj.gameplay.Zones;
import micropolisj.gameplay.disaster.Ruins;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.overlay.StationCoverage;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.sprite.SpriteSpawner;
import org.jspecify.annotations.Nullable;

/** A burning tile spreads to its neighbors and eventually burns out. */
final class FireSpread {
  private static final int[] DX = {0, 1, 0, -1};
  private static final int[] DY = {-1, 0, 1, 0};

  private final CityMap map;
  private final RandomGenerator random;
  private final OverlayScans scans;
  private final Zones zones;
  private final Ruins ruins;
  private final SpriteSpawner spawner;
  private final CitySettings settings;
  private final SimulationClock clock;

  FireSpread(CityParts parts) {
    map = parts.getMap();
    random = parts.getRandom();
    scans = parts.getScans();
    zones = parts.getZones();
    ruins = new Ruins(parts.getSettings());
    spawner = parts.getSpawner();
    settings = parts.getSettings();
    clock = parts.getClock();
  }

  void burn(int xpos, int ypos) {
    // one in four times
    if (random.nextInt(4) != 0) {
      return;
    }

    int cov = scans.getFireCoverage().getCoverage().valueAt(xpos, ypos);
    boolean contained =
        settings.has(CityRule.FIRE_CONTAINMENT) && cov > StationCoverage.GOOD_COVERAGE;

    spreadToNeighbors(xpos, ypos, contained);

    int rate = cov > StationCoverage.GOOD_COVERAGE ? 1 : cov > 20 ? 2 : cov == 0 ? 10 : 3;

    if (random.nextInt(rate + 1) == 0) {
      map.setTile(xpos, ypos, (char) (RUBBLE + random.nextInt(4)));
    }
  }

  private void spreadToNeighbors(int xpos, int ypos, boolean contained) {
    @Nullable WindDirection wind =
        settings.has(CityRule.WIND_SPREADS_FIRE) ? Wind.blowingAt(clock.getCityTime()) : null;
    for (int dir = 0; dir < 4; dir++) {
      if (random.nextInt(8) < threshold(dir, wind) && (!contained || random.nextInt(2) == 0)) {
        ignite(xpos + DX[dir], ypos + DY[dir]);
      }
    }
  }

  /**
   * How many of the eight draws let the fire jump in a direction: two downwind, none upwind, one to
   * the sides and without a wind.
   */
  private static int threshold(int dir, @Nullable WindDirection wind) {
    return wind == null ? 1 : 1 + DX[dir] * wind.dx() + DY[dir] * wind.dy();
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
      burnZone(x, y, c);
    } else {
      map.setTile(x, y, (char) fire());
    }
  }

  /** Sets a zone center on fire, unless it is that of an empty zone that is spared. */
  private void burnZone(int x, int y, int center) {
    if (ruins.isSpared(center)) {
      return;
    }
    zones.kill(x, y, center);
    if (center > IZB) { // explode
      spawner.explode(x, y);
    }
    map.setTile(x, y, (char) ruins.ruinOf(center).orElseGet(this::fire));
  }

  private int fire() {
    return FIRE + random.nextInt(4);
  }
}

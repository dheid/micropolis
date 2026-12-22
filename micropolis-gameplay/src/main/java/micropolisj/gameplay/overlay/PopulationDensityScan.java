// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.INDBASE;
import static micropolisj.foundation.map.TileConstants.PORTBASE;
import static micropolisj.foundation.map.TileConstants.commercialZonePop;
import static micropolisj.foundation.map.TileConstants.industrialZonePop;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.view.CityCenter;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Zones;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * Finds out how densely the city is populated and where its center is, and from that how attractive
 * each place is for commerce.
 */
final class PopulationDensityScan implements CityCenter, Checkpointed {

  private static final int MAX_ZONE_DENSITY = 254;

  /** Largest distance from the center that still matters, in units of two tiles. */
  private static final int MAX_DISTANCE = 32;

  private static final int MAX_COMMERCIAL_RATE = 64;

  /** With the rule SLOW_CITY_CENTER the most tiles the center moves per scan, in each direction. */
  private static final int MAX_CENTER_STEP = 1;

  private final CityMap map;
  private final Zones cityZones;
  private final CitySettings settings;

  @Getter(AccessLevel.PACKAGE)
  private final OverlayGrid density;

  /** For each part of the city a number up to 64, higher closer to the center. */
  @Getter(AccessLevel.PACKAGE)
  private final OverlayGrid commercialRate;

  private final OverlayGrid zones;
  private final OverlayGrid smoothed;

  /** The center of mass of the zones, in tiles. */
  @Getter private int centerX;

  @Getter private int centerY;

  @Getter(AccessLevel.PACKAGE)
  private final CityCenters cityCenters = new CityCenters();

  PopulationDensityScan(CityMap map, Zones cityZones, CitySettings settings) {
    this.settings = settings;
    this.map = map;
    this.cityZones = cityZones;
    int width = map.getWidth();
    int height = map.getHeight();
    density = new OverlayGrid(width, height, OverlayGrid.HALF);
    commercialRate = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
    zones = new OverlayGrid(width, height, OverlayGrid.HALF);
    smoothed = new OverlayGrid(width, height, OverlayGrid.HALF);
    // as in the original, the center starts at half the map size
    centerX = (width + 1) / 2;
    centerY = (height + 1) / 2;
  }

  /**
   * Manhattan distance from the center, both in units of two tiles, capped at 32. With the rule
   * CITY_HALLS a city hall that is closer counts instead.
   */
  int distanceFromCenter(int x, int y) {
    assert x >= 0 && x <= map.getWidth() / 2;
    assert y >= 0 && y <= map.getHeight() / 2;

    int distance = Math.abs(x - centerX / 2) + Math.abs(y - centerY / 2);
    distance = Math.min(distance, MAX_DISTANCE);
    return settings.has(CityRule.CITY_HALLS) ? cityCenters.distance(x, y, distance) : distance;
  }

  void scan() {
    int width = map.getWidth();
    int height = map.getHeight();
    int xtot = 0;
    int ytot = 0;
    int zoneCount = 0;
    zones.clear();

    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        char tile = map.getTile(x, y);
        if (isZoneCenter(tile)) {
          zones.setValue(x, y, Math.min(population(x, y, tile) * 8, MAX_ZONE_DENSITY));
          xtot += x;
          ytot += y;
          zoneCount++;
        }
      }
    }

    Smoothing.diffuse(zones, smoothed);
    Smoothing.diffuse(smoothed, zones);
    Smoothing.diffuse(zones, smoothed);
    for (int row = 0; row < density.getRows(); row++) {
      for (int column = 0; column < density.getColumns(); column++) {
        density.setCell(column, row, 2 * smoothed.cellAt(column, row));
      }
    }

    // uses the center of the previous scan, as the original does
    rateCommerce();

    moveCenter(zoneCount, xtot, ytot);
  }

  private void moveCenter(int zoneCount, int xtot, int ytot) {
    if (zoneCount == 0) {
      centerX = (map.getWidth() + 1) / 2;
      centerY = (map.getHeight() + 1) / 2;
      cityCenters.getTrust().forget();
      return;
    }
    int meanX = xtot / zoneCount;
    int meanY = ytot / zoneCount;
    if (cityCenters.getTrust().isKnown() && settings.has(CityRule.SLOW_CITY_CENTER)) {
      centerX += Math.clamp(meanX - centerX, -MAX_CENTER_STEP, MAX_CENTER_STEP);
      centerY += Math.clamp(meanY - centerY, -MAX_CENTER_STEP, MAX_CENTER_STEP);
    } else {
      centerX = meanX;
      centerY = meanY;
    }
    cityCenters.getTrust().setKnown(true);
  }

  private void rateCommerce() {
    int step = commercialRate.getCellSize() / OverlayGrid.HALF;
    for (int row = 0; row < commercialRate.getRows(); row++) {
      for (int column = 0; column < commercialRate.getColumns(); column++) {
        int distance = distanceFromCenter(column * step, row * step);
        commercialRate.setCell(column, row, MAX_COMMERCIAL_RATE - distance / 4);
      }
    }
  }

  private int population(int x, int y, char tile) {
    if (tile < COMBASE) {
      return HomePollution.residents(cityZones, x, y, tile);
    }
    if (tile < INDBASE) {
      return commercialZonePop(tile) * 8;
    }
    if (tile < PORTBASE) {
      return industrialZonePop(tile) * 8;
    }
    return 0;
  }

  @Override
  public void sync(StateCursor state) {
    density.sync(state);
    commercialRate.sync(state);
    zones.sync(state);
    smoothed.sync(state);
    centerX = state.sync(centerX);
    centerY = state.sync(centerY);
  }
}

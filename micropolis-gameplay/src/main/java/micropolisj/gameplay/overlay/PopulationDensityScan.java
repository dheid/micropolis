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
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.commercialZonePop;
import static micropolisj.foundation.map.TileConstants.industrialZonePop;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;
import static micropolisj.foundation.map.TileConstants.residentialZonePop;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.view.CityCenter;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.Zones;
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

  private final CityMap map;
  private final Zones cityZones;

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

  PopulationDensityScan(CityMap map, Zones cityZones) {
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

  /** Manhattan distance from the center, both in units of two tiles, capped at 32. */
  int distanceFromCenter(int x, int y) {
    assert x >= 0 && x <= map.getWidth() / 2;
    assert y >= 0 && y <= map.getHeight() / 2;

    int distance = Math.abs(x - centerX / 2) + Math.abs(y - centerY / 2);
    return Math.min(distance, MAX_DISTANCE);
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

    centerX = zoneCount == 0 ? (width + 1) / 2 : xtot / zoneCount;
    centerY = zoneCount == 0 ? (height + 1) / 2 : ytot / zoneCount;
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
    if (tile == RESCLR) {
      return cityZones.countHouses(x, y);
    }
    if (tile < COMBASE) {
      return residentialZonePop(tile);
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

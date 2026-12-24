// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.foundation.map.TileConstants.LARGE_PARK;
import static micropolisj.foundation.map.TileConstants.getZoneSizeFor;
import static micropolisj.foundation.map.TileConstants.isAnimated;
import static micropolisj.foundation.map.TileConstants.isIndestructible;
import static micropolisj.foundation.map.TileConstants.isIndestructible2;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.function.Function;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.BuildingInfo;
import micropolisj.foundation.map.CityDimension;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import micropolisj.gameplay.overlay.GrowthLimits;
import micropolisj.gameplay.overlay.GrowthRateMap;
import micropolisj.gameplay.power.PlantCount;
import org.jspecify.annotations.Nullable;

/** Operations on the zones of a city, which cover several tiles around their center. */
public final class Zones {

  public static final int STADIUM_SIZE = 4;

  private static final int MIN_SIZE = 3;

  /** Loss of the growth rate where a zone is destroyed. */
  private static final int DESTRUCTION_PENALTY = 20;

  private final CityMap map;
  private final PowerGrid powerGrid;

  /** How fast each part of the city grew lately; destroyed zones lower it. */
  @Getter(AccessLevel.PACKAGE)
  private final GrowthRateMap growthRate;

  /** Creates the zones of a city that has not grown yet. */
  Zones(CityMap map, PowerGrid powerGrid) {
    this.map = map;
    this.powerGrid = powerGrid;
    growthRate = new GrowthRateMap(map.getWidth(), map.getHeight());
  }

  /**
   * Makes all component tiles of a zone bulldozable. Should be called whenever the key zone tile of
   * a zone is destroyed, since otherwise the user would no longer have a way of destroying the
   * zone.
   */
  public void kill(int xpos, int ypos, int zoneTile) {
    growthRate.add(xpos, ypos, -DESTRUCTION_PENALTY);

    checkArgument(isZoneCenter(zoneTile), "not the center of a zone: %s", zoneTile);
    CityDimension dim = getZoneSizeFor(zoneTile);

    // this will take care of stopping smoke animations
    shutdown(xpos, ypos, dim);
  }

  /**
   * If a zone has a different image (animation) for when it is powered, switch to that different
   * image here. Note: pollution is not accumulated here; see PollutionLandValueScan instead. A zone
   * at the map border may reach beyond it; those cells are skipped.
   */
  void power(int xpos, int ypos, CityDimension zoneSize) {
    replaceImages(xpos, ypos, zoneSize, TileSpec::getOnPower);
  }

  /**
   * If a zone has a different image (animation) for when it is powered, switch back to the original
   * image. Cells beyond the map border are skipped.
   */
  void shutdown(int xpos, int ypos, CityDimension zoneSize) {
    replaceImages(xpos, ypos, zoneSize, TileSpec::getOnShutdown);
  }

  private void replaceImages(
      int xpos, int ypos, CityDimension zoneSize, Function<TileSpec, @Nullable TileSpec> image) {
    // the center of a building of one tile is that tile, a larger one has it one tile inside
    int left = zoneSize.width() < MIN_SIZE ? xpos : xpos - 1;
    int top = zoneSize.height() < MIN_SIZE ? ypos : ypos - 1;
    for (int dx = 0; dx < zoneSize.width(); dx++) {
      for (int dy = 0; dy < zoneSize.height(); dy++) {
        int x = left + dx;
        int y = top + dy;
        if (!map.testBounds(x, y)) {
          continue;
        }
        TileSpec spec = Tiles.get(map.getTile(x, y));
        TileSpec replacement = spec != null ? image.apply(spec) : null;
        if (replacement != null) {
          map.replaceTileKeepingFlags(x, y, replacement.getTileNumber());
        }
      }
    }
  }

  /**
   * Switches the zone at the given center on or off as the power grid says.
   *
   * @return whether the zone has power; power plants and large parks always have
   */
  public boolean updatePower(int xpos, int ypos, int zoneTile) {
    boolean wasPowered = map.isTilePowered(xpos, ypos);
    // a plant feeds itself, and a large park uses no power at all (#1141)
    boolean powered =
        zoneTile == LARGE_PARK
            || PlantCount.isPlant((char) zoneTile)
            || powerGrid.isPowered(xpos, ypos);

    if (powered && !wasPowered) {
      map.setTilePower(xpos, ypos, /* power= */ true);
      power(xpos, ypos, getZoneSizeFor(zoneTile));
    } else if (!powered && wasPowered) {
      map.setTilePower(xpos, ypos, /* power= */ false);
      shutdown(xpos, ypos, getZoneSizeFor(zoneTile));
    }

    return powered;
  }

  /**
   * Places the zone with the center tile {@code base} around the given position, unless part of it
   * would be off the map, on fire, flooded or radioactive.
   *
   * @return whether the zone was placed
   */
  public boolean plop(int xpos, int ypos, int base) {
    checkArgument(isZoneCenter(base), "not the center of a zone: %s", base);
    BuildingInfo info = checkNotNull(Tiles.require(base).getBuildingInfo());
    assert info.memberCount() == info.width() * info.height();

    if (!isBuildable(xpos - 1, ypos - 1, info)) {
      return false;
    }

    int member = 0;
    for (int y = ypos - 1; y < ypos - 1 + info.height(); y++) {
      for (int x = xpos - 1; x < xpos - 1 + info.width(); x++) {
        map.setTile(x, y, (char) info.member(member));
        member++;
      }
    }
    return true;
  }

  private boolean isBuildable(int left, int top, BuildingInfo info) {
    for (int y = top; y < top + info.height(); y++) {
      for (int x = left; x < left + info.width(); x++) {
        if (!map.testBounds(x, y) || isIndestructible2(map.getTile(x, y))) {
          return false;
        }
      }
    }
    return true;
  }

  /**
   * Regenerates the tiles of a zone, repairing damage from fire and the like. Rubble, radioactive,
   * flooded, burning and animated tiles stay, as do zone centers.
   */
  public void repair(int xpos, int ypos, char zoneCenter, int zoneSize) {
    // the tiles of a zone are numbered row by row, the center being in the second row and column
    int tile = zoneCenter - 1 - zoneSize;

    for (int y = 0; y < zoneSize; y++) {
      for (int x = 0; x < zoneSize; x++, tile++) {
        int xx = xpos - 1 + x;
        int yy = ypos - 1 + y;
        if (map.testBounds(xx, yy) && isRepairable(map.getTile(xx, yy))) {
          map.setTile(xx, yy, (char) tile);
        }
      }
    }
  }

  private static boolean isRepairable(int tile) {
    return !isZoneCenter(tile) && !isAnimated(tile) && !isIndestructible(tile);
  }

  /** Draws the tiles of a full or empty stadium, which stays powered. */
  public void drawStadium(int xpos, int ypos, int zoneCenter) {
    int tile = zoneCenter - 1 - STADIUM_SIZE;

    for (int y = 0; y < STADIUM_SIZE; y++) {
      for (int x = 0; x < STADIUM_SIZE; x++) {
        map.setTile(xpos - 1 + x, ypos - 1 + y, (char) tile);
        tile++;
      }
    }
    map.setTilePower(xpos, ypos, /* power= */ true);
  }

  /** Counts the single houses that make up the population of an empty residential zone. */
  public int countHouses(int xpos, int ypos) {
    return GrowthLimits.countHouses(map, xpos, ypos);
  }
}

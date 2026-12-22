// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.HHTHR;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.LHTHR;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.isRail;
import static micropolisj.foundation.map.TileConstants.isResidentialClear;
import static micropolisj.foundation.map.TileConstants.isResidentialZoneAny;
import static micropolisj.foundation.map.TileConstants.isRoadAny;
import static micropolisj.foundation.map.TileConstants.isRubble;

import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;

/** The single houses of a residential zone, each on one of the tiles around its center. */
@RequiredArgsConstructor
final class ResidentialLots {

  /** Offsets of the lots around the center; index 0 is the center, which holds no house. */
  private static final int[] LOT_DX = {0, -1, 0, 1, -1, 1, -1, 0, 1};

  private static final int[] LOT_DY = {0, -1, -1, -1, 0, 0, 1, 1, 1};

  /** Offsets of the four neighbors of a tile. */
  private static final int[] NEIGHBOR_DX = {0, 1, 0, -1};

  private static final int[] NEIGHBOR_DY = {-1, 0, 1, 0};

  /** Position of a lot in the tiles of an empty zone, in the order the lots are visited. */
  private static final int[] ZONE_TILE_OF_LOT = {0, 3, 6, 1, 4, 7, 2, 5, 8};

  private static final int NO_LOT = 0;
  private static final int TAKEN = -1;
  private static final int HOUSES_PER_VALUE_CLASS = 3;

  /** A lot replaces the best one found so far with one chance in this many on a tie. */
  private static final int TIE_ODDS = 8;

  private final CityMap map;
  private final RandomGenerator random;
  private final CitySettings settings;

  /** Builds a house on the best lot, preferably one next to roads or rails. */
  void buildHouse(int xpos, int ypos, int value) {
    int lot = bestLot(xpos, ypos);
    if (lot != NO_LOT) {
      placeHouse(xpos + LOT_DX[lot], ypos + LOT_DY[lot], value);
    }
  }

  private int bestLot(int xpos, int ypos) {
    int bestLot = NO_LOT;
    // a taken lot scores below this, so it draws no random number
    int bestScore = 0;

    for (int lot = 1; lot < LOT_DX.length; lot++) {
      int score = scoreLot(xpos + LOT_DX[lot], ypos + LOT_DY[lot]);
      if (score > bestScore) {
        bestScore = score;
        bestLot = lot;
      }
      if (score == bestScore && random.nextInt(TIE_ODDS) == 0) {
        bestLot = lot;
      }
    }

    return bestLot;
  }

  /** Turns a full-size zone into eight little houses. */
  void splitIntoHouses(int xpos, int ypos, int value) {
    boolean powered = map.isTilePowered(xpos, ypos);
    map.setTile(xpos, ypos, RESCLR);
    map.setTilePower(xpos, ypos, powered);

    for (int x = xpos - 1; x <= xpos + 1; x++) {
      for (int y = ypos - 1; y <= ypos + 1; y++) {
        if (map.testBounds(x, y) && !(x == xpos && y == ypos)) {
          placeHouse(x, y, value);
        }
      }
    }
  }

  /** Clears the first lot that has a house. */
  void removeHouse(int xpos, int ypos) {
    int lot = 0;

    for (int x = xpos - 1; x <= xpos + 1; x++) {
      for (int y = ypos - 1; y <= ypos + 1; y++) {
        if (map.testBounds(x, y)) {
          int tile = map.getTile(x, y);
          if (tile >= LHTHR && tile <= HHTHR) {
            map.setTile(x, y, (char) (ZONE_TILE_OF_LOT[lot] + RESCLR - 4));
            return;
          }
        }
        lot++;
      }
    }
  }

  /**
   * @return positive for a free lot, higher the more roads and rails are next to it; -1 if it is
   *     taken or off the map
   */
  private int scoreLot(int x, int y) {
    if (!map.testBounds(x, y) || !isFree(x, y)) {
      return TAKEN;
    }

    int score = 1;
    for (int i = 0; i < NEIGHBOR_DX.length; i++) {
      int neighborX = x + NEIGHBOR_DX[i];
      int neighborY = y + NEIGHBOR_DY[i];
      if (map.testBounds(neighborX, neighborY)) {
        int neighbor = map.getTile(neighborX, neighborY);
        if (isRoadAny(neighbor) || isRail(neighbor)) {
          score++;
        }
      }
    }
    return score;
  }

  /**
   * Bare land and the tiles of an empty zone; with the rule that ruined zones regrow, also rubble
   * and what is left of a destroyed large residential building.
   */
  private boolean isFree(int x, int y) {
    int tile = map.getTile(x, y);
    if (tile == DIRT || isResidentialClear(tile)) {
      return true;
    }
    return settings.has(CityRule.RUINED_ZONES_REGROW) && (isRubble(tile) || isLeftover(x, y, tile));
  }

  /** A tile of a large residential building whose center no longer stands where it belongs. */
  private boolean isLeftover(int x, int y, int tile) {
    TileSpec spec = Tiles.require(tile);
    TileSpec owner = spec.getOwner();
    if (owner == null || !isResidentialZoneAny(tile)) {
      return false;
    }
    int centerX = x - spec.getOwnerOffsetX();
    int centerY = y - spec.getOwnerOffsetY();
    return !map.testBounds(centerX, centerY)
        || map.getTile(centerX, centerY) != owner.getTileNumber();
  }

  private void placeHouse(int x, int y, int value) {
    int house = value * HOUSES_PER_VALUE_CLASS + random.nextInt(HOUSES_PER_VALUE_CLASS);
    map.setTile(x, y, (char) (HOUSE + house));
  }
}

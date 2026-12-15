// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.isConductive;
import static micropolisj.foundation.map.TileConstants.isOverWater;

import java.util.random.RandomGenerator;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.economy.CityBudget;

/** Underfunded roads and rails fall apart: to rubble on land, to water on bridges. */
final class TrackDecay {
  /** Below this road funding effect, roads and rails deteriorate. */
  private static final int DETERIORATION_EFFECT = 30;

  private final CityMap map;
  private final RandomGenerator random;
  private final CityBudget budget;

  TrackDecay(CityParts parts) {
    map = parts.getMap();
    random = parts.getRandom();
    budget = parts.getFinances().getBudget();
  }

  /**
   * Lets the road or rail at the given position deteriorate by chance.
   *
   * @return whether the tile was destroyed
   */
  boolean decay(int xpos, int ypos, int tile) {
    // the order of the conditions fixes the sequence of random numbers
    boolean destroyed =
        budget.getRoadEffect() < DETERIORATION_EFFECT
            && random.nextInt(512) == 0
            && !isConductive(tile)
            && budget.getRoadEffect() < random.nextInt(32);
    if (destroyed) {
      map.setTile(xpos, ypos, isOverWater(tile) ? RIVER : (char) (RUBBLE + random.nextInt(4)));
    }
    return destroyed;
  }
}

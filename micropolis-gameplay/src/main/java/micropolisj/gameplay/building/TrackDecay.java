// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.HROADPOWER;
import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LVPOWER;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.isConductive;
import static micropolisj.foundation.map.TileConstants.isOverWater;
import static micropolisj.foundation.map.TileConstants.neutralizeRoad;
import static micropolisj.foundation.map.TileConstants.normalRoadOf;

import java.util.random.RandomGenerator;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.setting.CityRule;

/**
 * Underfunded roads and rails fall apart: to rubble on land, to water on bridges. Where a power
 * line crosses them, they stay, unless {@link CityRule#DECAYING_POWER_CROSSINGS} leaves only the
 * line.
 */
final class TrackDecay {
  /** Below this road funding effect, roads and rails deteriorate. */
  private static final int DETERIORATION_EFFECT = 30;

  private final CityMap map;
  private final RandomGenerator random;
  private final CityBudget budget;
  private final CitySettings settings;

  TrackDecay(CityParts parts) {
    map = parts.getMap();
    random = parts.getRandom();
    budget = parts.getFinances().getBudget();
    settings = parts.getSettings();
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
            && (!isConductive(tile) || settings.has(CityRule.DECAYING_POWER_CROSSINGS))
            && budget.getRoadEffect() < random.nextInt(32);
    if (destroyed) {
      map.setTile(xpos, ypos, remainsOf(tile));
    }
    return destroyed;
  }

  private char remainsOf(int tile) {
    if (isConductive(tile)) {
      return powerLineOf(tile);
    }
    return isOverWater(tile) ? RIVER : (char) (RUBBLE + random.nextInt(4));
  }

  /** The power line across a crossing: vertical over a horizontal road or rail, else horizontal. */
  private static char powerLineOf(int crossing) {
    int base = normalRoadOf(neutralizeRoad(crossing));
    return base == HROADPOWER || base == RAILHPOWERV ? LVPOWER : LHPOWER;
  }
}

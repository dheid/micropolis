// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.industrialZonePop;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.setting.CityRule;

/** An industrial zone. Its value class is random, not taken from the land value. */
final class IndustrialZone extends GrowthZone {

  /** A zone this small becomes empty when it shrinks. */
  private static final int SMALLEST_POPULATION = 1;

  private static final int DENSITIES_PER_VALUE_CLASS = 4;
  private static final int TRAFFIC_ODDS = 6;
  private static final int VALUE_CLASSES = 2;
  private static final int MAX_DENSITY = 4;

  IndustrialZone(CityParts parts) {
    super(parts);
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.INDUSTRIAL_ZONE);

    int population = industrialZonePop(getTile());
    count(CensusCounter.INDUSTRIAL_POPULATION, population);

    int drive = driveResult(population, TRAFFIC_ODDS, ZoneType.INDUSTRIAL);
    if (isAbandoned(drive)) {
      shrink(population, randomValueClass());
    } else if (isEvaluationDue()) {
      int location = clustered(withVisits(ZoneEvaluation.industrial(drive)), getXpos(), getYpos());
      switch (decide(
          getDemand().getIndValve(), location, isSupplied(powered), isGrowthAllowedAfter(drive))) {
        case GROW -> {
          if (isDestinationInReach(population, ZoneType.INDUSTRIAL)) {
            grow(population, randomValueClass());
          }
        }
        case SHRINK -> shrink(population, randomValueClass());
        case STAY -> {}
      }
    }
  }

  /** The score of the place of the zone at the given center. */
  int clustered(int score, int x, int y) {
    return has(CityRule.INDUSTRIAL_CLUSTERS)
        ? ZoneEvaluation.clustered(score, ZoneEvaluation.industrialNeighbors(getMap(), x, y))
        : score;
  }

  private int randomValueClass() {
    return getRandom().nextInt(VALUE_CLASSES);
  }

  private void grow(int population, int value) {
    if (population < MAX_DENSITY) {
      plop(population, value);
      recordGrowth(FULL_ZONE);
    }
  }

  private void shrink(int population, int value) {
    if (population > SMALLEST_POPULATION) {
      plop(population - 2, value);
      recordGrowth(-FULL_ZONE);
    } else if (population == SMALLEST_POPULATION) {
      zonePlop(INDCLR);
      recordGrowth(-FULL_ZONE);
    }
  }

  private void plop(int density, int value) {
    zonePlop((value * DENSITIES_PER_VALUE_CLASS + density) * TILES_PER_ZONE + IZB);
  }
}

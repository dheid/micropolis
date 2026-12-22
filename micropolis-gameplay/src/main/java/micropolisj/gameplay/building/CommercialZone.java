// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.commercialZonePop;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;

/** A commercial zone. */
final class CommercialZone extends GrowthZone {

  /** A zone this small becomes empty when it shrinks. */
  private static final int SMALLEST_POPULATION = 1;

  private static final int DENSITIES_PER_VALUE_CLASS = 5;
  private static final int TRAFFIC_ODDS = 6;
  private static final int LAND_VALUE_PER_DENSITY = 32;
  private static final int MAX_DENSITY = 5;

  CommercialZone(CityParts parts) {
    super(parts);
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.COMMERCIAL_ZONE);

    int population = commercialZonePop(getTile());
    count(CensusCounter.COMMERCIAL_POPULATION, population);

    int drive = driveResult(population, TRAFFIC_ODDS, ZoneType.COMMERCIAL);
    if (isAbandoned(drive)) {
      shrink(population, landValueClass());
    } else if (isEvaluationDue()) {
      int rate = getScans().getCommercialRate(getXpos(), getYpos());
      int location = withVisits(ZoneEvaluation.commercial(drive, rate));
      switch (decide(getDemand().getComValve(), location, isSupplied(powered), drive != 0)) {
        case GROW -> grow(population, landValueClass());
        case SHRINK -> shrink(population, landValueClass());
        case STAY -> renovate(powered);
      }
    }
  }

  private void grow(int population, int value) {
    if (population <= landValue() / LAND_VALUE_PER_DENSITY && population < MAX_DENSITY) {
      plop(population, value);
      recordGrowth(FULL_ZONE);
    }
  }

  private void shrink(int population, int value) {
    if (population > SMALLEST_POPULATION) {
      plop(population - 2, value);
      recordGrowth(-FULL_ZONE);
    } else if (population == SMALLEST_POPULATION) {
      zonePlop(COMCLR);
      recordGrowth(-FULL_ZONE);
    }
  }

  /** Gives a powered full-size building the picture of another value class, if it is due. */
  private void renovate(boolean powered) {
    if (powered && getTile() != COMCLR) {
      int picture = (getTile() - CZB) / TILES_PER_ZONE;
      int value = picture / DENSITIES_PER_VALUE_CLASS;
      int renovated = renovatedClass(value);
      if (renovated != value) {
        plop(picture % DENSITIES_PER_VALUE_CLASS, renovated);
      }
    }
  }

  private void plop(int density, int value) {
    zonePlop((value * DENSITIES_PER_VALUE_CLASS + density) * TILES_PER_ZONE + CZB);
  }
}

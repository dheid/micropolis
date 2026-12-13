// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.COMCLR;
import static micropolisj.engine.map.TileConstants.CZB;
import static micropolisj.engine.map.TileConstants.commercialZonePop;

import micropolisj.engine.map.ZoneType;

/** A commercial zone. */
final class CommercialZone extends GrowthZone {

  /** A zone this small becomes empty when it shrinks. */
  private static final int SMALLEST_POPULATION = 1;

  private static final int DENSITIES_PER_VALUE_CLASS = 5;
  private static final int TRAFFIC_ODDS = 6;
  private static final int LAND_VALUE_PER_DENSITY = 32;
  private static final int MAX_DENSITY = 5;

  /** Edge length in tiles of the sections of the commercial rate map. */
  private static final int COMMERCIAL_RATE_SECTION = 8;

  CommercialZone(Micropolis city) {
    super(city);
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.COMMERCIAL_ZONE);

    int population = commercialZonePop(getTile());
    count(CensusCounter.COMMERCIAL_POPULATION, population);

    int drive = driveResult(population, TRAFFIC_ODDS, ZoneType.COMMERCIAL);
    if (drive == -1) {
      shrink(population, landValueClass());
    } else if (isEvaluationDue()) {
      int rate =
          getCity()
              .getComRate()[getYpos() / COMMERCIAL_RATE_SECTION][
              getXpos() / COMMERCIAL_RATE_SECTION];
      int location = ZoneEvaluation.commercial(drive, rate);
      switch (decide(getCity().getDemand().getComValve(), location, powered, drive != 0)) {
        case GROW -> grow(population, landValueClass());
        case SHRINK -> shrink(population, landValueClass());
        case STAY -> {}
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

  private void plop(int density, int value) {
    zonePlop((value * DENSITIES_PER_VALUE_CLASS + density) * TILES_PER_ZONE + CZB);
  }
}

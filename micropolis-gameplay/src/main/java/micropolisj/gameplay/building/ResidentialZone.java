// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.CHURCH;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RZB;
import static micropolisj.foundation.map.TileConstants.residentialZonePop;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.setting.CityRule;

/**
 * A residential zone: up to eight single houses, or one full-size building. New hospitals and
 * churches are built on empty residential zones.
 */
final class ResidentialZone extends GrowthZone {

  private static final int DENSITIES_PER_VALUE_CLASS = 4;
  private static final int TRAFFIC_ODDS = 36;
  private static final int HOSPITAL_ODDS = 4;

  /** Pollution above which nobody moves in. */
  private static final int MAX_POLLUTION = 128;

  /** Houses of a zone that is ready to become a full-size building. */
  private static final int MAX_HOUSES = 8;

  /** Population density that a full-size building needs. */
  private static final int FULL_SIZE_DENSITY = 64;

  private static final int MAX_POPULATION = 40;

  /** Population of the smallest full-size building. */
  private static final int SMALLEST_BUILDING_POPULATION = 16;

  private static final int POPULATION_PER_DENSITY = 8;

  /** A shrinking building takes the picture for this many people less, as in the original. */
  private static final int DOWNGRADE_OFFSET = 24;

  private final ResidentialLots lots;

  ResidentialZone(CityParts parts) {
    super(parts);
    lots = new ResidentialLots(parts.getMap(), parts.getRandom(), parts.getSettings());
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.RESIDENTIAL_ZONE);

    int population =
        getTile() == RESCLR
            ? getZones().countHouses(getXpos(), getYpos())
            : residentialZonePop(getTile());
    count(CensusCounter.RESIDENTIAL_POPULATION, population);

    int drive = driveResult(population, TRAFFIC_ODDS, ZoneType.RESIDENTIAL);
    if (isAbandoned(drive)) {
      shrink(population, landValueClass());
    } else if (getTile() == RESCLR || isEvaluationDue()) {
      int location = ZoneEvaluation.residential(drive, landValue(), pollution());
      switch (decide(
          getDemand().getResValve(), location, isSupplied(powered), isGrowthAllowedAfter(drive))) {
        case GROW -> {
          if (isDestinationInReach(population, ZoneType.RESIDENTIAL)) {
            growOrBuildService(population);
          }
        }
        case SHRINK -> shrink(population, landValueClass());
        case STAY -> renovate(powered);
      }
    }
  }

  private void growOrBuildService(int population) {
    if (population == 0 && getRandom().nextInt(HOSPITAL_ODDS) == 0) {
      buildNeededServices();
    } else {
      grow(population, landValueClass());
    }
  }

  /**
   * Places the hospital or church the city needs. If it needs both, the church replaces the
   * hospital in the same step, as in the original game, unless {@link
   * micropolisj.gameplay.setting.CityRule#SEPARATE_SERVICE_PLOTS} holds the church back; it then
   * stays needed for the next empty zone.
   */
  private void buildNeededServices() {
    Census census = getCensus();
    boolean hospitalBuilt = false;
    if (census.getNeedHospital() > 0) {
      zonePlop(HOSPITAL);
      census.setNeedHospital(0);
      hospitalBuilt = true;
    }

    // Deliberately no "else if": the original game has this quirk.
    if (census.getNeedChurch() > 0 && !(hospitalBuilt && has(CityRule.SEPARATE_SERVICE_PLOTS))) {
      zonePlop(CHURCH);
      census.setNeedChurch(0);
    }
  }

  private void grow(int population, int value) {
    if (pollution() > MAX_POLLUTION) {
      return;
    }

    if (getTile() == RESCLR) {
      if (population < MAX_HOUSES) {
        lots.buildHouse(getXpos(), getYpos(), value);
        recordGrowth(ONE_HOUSE);
      } else if (has(CityRule.HOUSES_GROW_INTO_BLOCKS) || isDenseNeighborhood()) {
        plop(0, value);
        recordGrowth(FULL_ZONE);
      }
    } else if (population < MAX_POPULATION) {
      plop(population / POPULATION_PER_DENSITY - 1, value);
      recordGrowth(FULL_ZONE);
    }
  }

  private boolean isDenseNeighborhood() {
    return getScans().getPopulationDensity(getXpos(), getYpos()) > FULL_SIZE_DENSITY;
  }

  private void shrink(int population, int value) {
    if (population == 0) {
      return;
    }

    if (population > SMALLEST_BUILDING_POPULATION) {
      plop((population - DOWNGRADE_OFFSET) / POPULATION_PER_DENSITY, value);
      recordGrowth(-FULL_ZONE);
    } else if (population == SMALLEST_BUILDING_POPULATION) {
      lots.splitIntoHouses(getXpos(), getYpos(), value);
      recordGrowth(-FULL_ZONE);
    } else {
      recordGrowth(-ONE_HOUSE);
      lots.removeHouse(getXpos(), getYpos());
    }
  }

  /** Gives a powered full-size building the picture of another value class, if it is due. */
  private void renovate(boolean powered) {
    if (powered && getTile() != RESCLR) {
      int picture = (getTile() - RZB) / TILES_PER_ZONE;
      int value = picture / DENSITIES_PER_VALUE_CLASS;
      int renovated = renovatedClass(value);
      if (renovated != value) {
        plop(picture % DENSITIES_PER_VALUE_CLASS, renovated);
      }
    }
  }

  private void plop(int density, int value) {
    zonePlop((value * DENSITIES_PER_VALUE_CLASS + density) * TILES_PER_ZONE + RZB);
  }
}

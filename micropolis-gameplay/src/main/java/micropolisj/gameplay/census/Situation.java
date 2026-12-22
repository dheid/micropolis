// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.census;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.economy.CityBudget;

/** Everything an {@link Advice} is judged by. */
record Situation(
    CityReadings readings,
    CityBudget budget,
    Demand demand,
    CityCondition city,
    boolean railsCountAsRoads,
    boolean isModern,
    boolean stationsRequired) {

  /** What the original counts as the jobs of one unit of commercial or industrial population. */
  private static final int JOBS_PER_POPULATION_UNIT = 8;

  private static final int POLLUTION_LIMIT = 60;
  private static final int CRIME_LIMIT = 100;
  private static final int TRAFFIC_LIMIT = 60;
  private static final int TAX_LIMIT = 12;
  private static final int POWER_WARNING_PERCENT = 90;
  private static final int FULL_PERCENT = 100;

  CensusView census() {
    return readings.census();
  }

  int zoneCount() {
    return census().get(CensusCounter.RESIDENTIAL_ZONE)
        + census().get(CensusCounter.COMMERCIAL_ZONE)
        + census().get(CensusCounter.INDUSTRIAL_ZONE);
  }

  /** The tiles that connect zones: roads, and rails too when they count as roads. */
  int connectionCount() {
    int roads = census().get(CensusCounter.ROAD);
    return railsCountAsRoads ? roads + census().get(CensusCounter.RAIL) : roads;
  }

  /** Rails that carry no trips, because no station lets one get on. */
  boolean lacksStations() {
    return stationsRequired
        && census().get(CensusCounter.RAIL) > 0
        && hasNo(CensusCounter.TRAIN_STATION);
  }

  boolean hasNo(CensusCounter first, CensusCounter... others) {
    int count = census().get(first);
    for (CensusCounter other : others) {
      count += census().get(other);
    }
    return count == 0;
  }

  /** Residents outnumber the jobs of the commercial and industrial buildings by a quarter. */
  boolean lacksJobs() {
    int jobs =
        (census().get(CensusCounter.COMMERCIAL_POPULATION)
                + census().get(CensusCounter.INDUSTRIAL_POPULATION))
            * JOBS_PER_POPULATION_UNIT;
    return jobs != 0 && census().get(CensusCounter.RESIDENTIAL_POPULATION) * 4L > jobs * 5L;
  }

  boolean isPolluted() {
    return city.pollutionAverage() > POLLUTION_LIMIT;
  }

  boolean isCrimeRidden() {
    return city.crimeAverage() > CRIME_LIMIT;
  }

  /** Crime rose clearly within a year but has not reached the limit of the warning about it. */
  boolean isCrimeRising() {
    return !isCrimeRidden() && RisingTrend.isRising(readings.history().getCrime(), CRIME_LIMIT);
  }

  /** Like {@link #isCrimeRising()}, for the pollution. */
  boolean isPollutionRising() {
    return !isPolluted()
        && RisingTrend.isRising(readings.history().getPollution(), POLLUTION_LIMIT);
  }

  boolean isCongested() {
    return city.trafficAverage() > TRAFFIC_LIMIT;
  }

  boolean isOvertaxed() {
    return budget.getCityTax() > TAX_LIMIT;
  }

  /**
   * The city still has money, but less than it lost last year. The loss is that of the last tax
   * year, so a change of taxes or funding since then does not count yet.
   */
  boolean isFundsRunningLow() {
    return budget.getTotalFunds() > 0 && budget.getTotalFunds() < -budget.getCashFlow();
  }

  /**
   * A grid uses at least 90 % of the capacity of its plants, but not all of it yet, which the
   * brownout report tells. A blackout is left to the advice about it. With separate grids the
   * fullest one counts, so a full grid also silences the warning about another nearly full one.
   */
  boolean isPowerReserveLow() {
    int percent = readings.power().getPowerUsePercent();
    return percent >= POWER_WARNING_PERCENT && percent < FULL_PERCENT && !isBlackout();
  }

  /** Less than 70 % of the zones have power. */
  boolean isBlackout() {
    int powered = census().get(CensusCounter.POWERED_ZONE);
    int zones = census().get(CensusCounter.UNPOWERED_ZONE) + powered;
    return zones != 0 && (double) powered / zones < 0.7;
  }
}

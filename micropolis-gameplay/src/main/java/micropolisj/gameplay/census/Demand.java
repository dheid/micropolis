// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.census;

import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.DemandView;
import micropolisj.gameplay.statistics.History;

/**
 * How much the city wants more residential, commercial and industrial zones ("valves"), and whether
 * a missing building stops one of them from growing.
 */
public final class Demand implements DemandView {
  private static final int MAX_RES_VALVE = 2000;
  private static final int MAX_COM_VALVE = 1500;
  private static final int MAX_IND_VALVE = 1500;

  /** How fast the demand follows the ratio of projected to present population. */
  private static final int VALVE_SPEED = 600;

  private static final double MAX_RATIO = 2.0;

  private static final int[] TAX_TABLE = {
    200, 150, 120, 100, 80, 50, 30, 0, -10, -40, -100, -150, -200, -250, -300, -350, -400, -450,
    -500, -550, -600
  };

  /** The population as of the last update of the valves. */
  @Getter @Setter private int totalPopulation;

  @Getter @Setter private int resValve;
  @Getter @Setter private int comValve;
  @Getter @Setter private int indValve;
  @Getter @Setter private boolean resCap;
  @Getter @Setter private boolean comCap;
  @Getter @Setter private boolean indCap;

  static int countPopulation(CensusView census) {
    return countPopulation(
        census.get(CensusCounter.RESIDENTIAL_POPULATION),
        census.get(CensusCounter.COMMERCIAL_POPULATION),
        census.get(CensusCounter.INDUSTRIAL_POPULATION));
  }

  /** The population that pays taxes, from the populations of the three kinds of zones. */
  public static int countPopulation(int residents, int commerce, int industry) {
    return DemandForecast.normalizedResidents(residents) + commerce + industry;
  }

  /** Moves the valves towards the population the job and housing market would support. */
  public void update(CensusView census, History history, int taxEffect, int gameLevel) {
    totalPopulation = countPopulation(census);
    DemandForecast forecast = DemandForecast.forecast(census, history, gameLevel);
    int taxBonus = TAX_TABLE[Math.min(TAX_TABLE.length - 1, taxEffect + gameLevel)];

    resValve = moved(resValve, forecast.residential(), taxBonus);
    comValve = moved(comValve, forecast.commercial(), taxBonus);
    indValve = moved(indValve, forecast.industrial(), taxBonus);

    clampValves();
    applyCaps();
  }

  /** The fraction is cut off from the new valve, not from its change, as in the original. */
  private static int moved(int valve, double ratio, int taxBonus) {
    return (int) (valve + (Math.min(MAX_RATIO, ratio) - 1) * VALVE_SPEED + taxBonus);
  }

  private void clampValves() {
    resValve = Math.clamp(resValve, -MAX_RES_VALVE, MAX_RES_VALVE);
    comValve = Math.clamp(comValve, -MAX_COM_VALVE, MAX_COM_VALVE);
    indValve = Math.clamp(indValve, -MAX_IND_VALVE, MAX_IND_VALVE);
  }

  private void applyCaps() {
    if (resCap) {
      resValve = Math.min(0, resValve);
    }
    if (comCap) {
      comValve = Math.min(0, comValve);
    }
    if (indCap) {
      indValve = Math.min(0, indValve);
    }
  }

  void assessStadiumNeed(CensusView census) {
    resCap =
        census.get(CensusCounter.RESIDENTIAL_POPULATION) > 500
            && census.get(CensusCounter.STADIUM) == 0;
  }

  void assessSeaportNeed(CensusView census) {
    indCap =
        census.get(CensusCounter.INDUSTRIAL_POPULATION) > 70
            && census.get(CensusCounter.SEAPORT) == 0;
  }

  void assessAirportNeed(CensusView census) {
    comCap =
        census.get(CensusCounter.COMMERCIAL_POPULATION) > 100
            && census.get(CensusCounter.AIRPORT) == 0;
  }

  /** Takes over the valves of a city file, which is untrusted. */
  public void restore(int res, int com, int ind) {
    resValve = res;
    comValve = com;
    indValve = ind;
    clampValves();
    resCap = false;
    comCap = false;
    indCap = false;
  }
}

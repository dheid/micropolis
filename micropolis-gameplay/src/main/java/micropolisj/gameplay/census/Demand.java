// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.census;

import java.util.function.Predicate;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.DemandView;
import micropolisj.gameplay.economy.TaxAppeal;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.statistics.History;
import micropolisj.gameplay.view.DemandBrake;

/**
 * How much the city wants more residential, commercial and industrial zones ("valves"), and whether
 * a missing building stops one of them from growing.
 */
public final class Demand implements DemandView {
  private static final int MAX_COM_VALVE = 1500;
  private static final int MAX_IND_VALVE = 1500;

  /** The population as of the last update of the valves. */
  @Getter @Setter private int totalPopulation;

  @Getter @Setter private int resValve;
  @Getter @Setter private int comValve;
  @Getter @Setter private int indValve;
  @Getter @Setter private boolean resCap;
  @Getter @Setter private boolean comCap;
  @Getter @Setter private boolean indCap;
  @Getter @Setter private DemandBrake resBrake = DemandBrake.NONE;
  @Getter @Setter private DemandBrake comBrake = DemandBrake.NONE;
  @Getter @Setter private DemandBrake indBrake = DemandBrake.NONE;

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
  public void update(
      CensusView census, History history, int taxEffect, int gameLevel, Predicate<CityRule> rules) {
    totalPopulation = countPopulation(census);
    DemandForecast forecast =
        DemandForecast.forecast(census, history, gameLevel, PortTrade.countedIn(census, rules));
    int taxBonus = TaxAppeal.bonus(taxEffect, gameLevel);

    ValveStep step =
        rules.test(CityRule.DEMAND_TURNS_QUICKLY) ? ValveMovement::turned : ValveMovement::moved;
    resValve = step.apply(resValve, forecast.residential(), taxBonus);
    comValve = step.apply(comValve, forecast.commercial(), taxBonus);
    indValve = step.apply(indValve, forecast.industrial(), taxBonus);

    clampValves();
    applyCaps();

    resBrake =
        ZoneDemand.RESIDENTIAL.brake(
            resValve, resCap, new ValvePush(forecast.residential(), taxBonus));
    comBrake =
        ZoneDemand.COMMERCIAL.brake(
            comValve, comCap, new ValvePush(forecast.commercial(), taxBonus));
    indBrake =
        ZoneDemand.INDUSTRIAL.brake(
            indValve, indCap, new ValvePush(forecast.industrial(), taxBonus));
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

  void assessStadiumNeed(CensusView census, CensusCounter stadium) {
    resCap = census.get(CensusCounter.RESIDENTIAL_POPULATION) > 500 && census.get(stadium) == 0;
  }

  void assessSeaportNeed(CensusView census, CensusCounter seaport) {
    indCap = census.get(CensusCounter.INDUSTRIAL_POPULATION) > 70 && census.get(seaport) == 0;
  }

  void assessAirportNeed(CensusView census, CensusCounter airport) {
    comCap = census.get(CensusCounter.COMMERCIAL_POPULATION) > 100 && census.get(airport) == 0;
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
    resBrake = DemandBrake.NONE;
    comBrake = DemandBrake.NONE;
    indBrake = DemandBrake.NONE;
  }
}

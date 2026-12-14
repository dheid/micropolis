// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import micropolisj.engine.census.Census;
import micropolisj.engine.census.Demand;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.evaluation.CityEval;
import micropolisj.engine.overlay.OverlayScans;
import micropolisj.engine.persistence.CityRecord;

/**
 * Copies the values of a city file between its record and the parts of a city, each of which checks
 * the values it owns.
 */
final class CityRecords {

  private CityRecords() {}

  /** The values of the city as they are written to a file. */
  static CityRecord capture(CityParts parts, CityEval evaluation) {
    Census census = parts.getCensus();
    Demand demand = parts.getDemand();
    OverlayScans scans = parts.getScans();
    CityOptions options = parts.getSettings().getOptions();
    CityBudget budget = parts.getFinances().getBudget();
    return new CityRecord(
        census.get(CensusCounter.RESIDENTIAL_POPULATION),
        census.get(CensusCounter.COMMERCIAL_POPULATION),
        census.get(CensusCounter.INDUSTRIAL_POPULATION),
        demand.getResValve(),
        demand.getComValve(),
        demand.getIndValve(),
        parts.getClock().getCityTime(),
        parts.getRecorder().getCrimeRamp(),
        parts.getRecorder().getPolluteRamp(),
        scans.getLandValueAverage(),
        scans.getCrimeAverage(),
        scans.getPollutionAverage(),
        options.gameLevel(),
        evaluation.getCityClass(),
        evaluation.getCityScore(),
        budget.getTotalFunds(),
        options.autoBulldoze(),
        options.autoBudget(),
        options.autoGo(),
        budget.getCityTax(),
        options.simSpeed(),
        budget.getPolicePercent(),
        budget.getFirePercent(),
        budget.getRoadPercent(),
        budget.getTaxYear(),
        parts.getSettings().getFileHeader());
  }

  /** Takes over the values of a loaded city. */
  static void restore(CityRecord city, CityParts parts, CityEval evaluation) {
    Census census = parts.getCensus();
    census.restore(CensusCounter.RESIDENTIAL_POPULATION, city.resPop());
    census.restore(CensusCounter.COMMERCIAL_POPULATION, city.comPop());
    census.restore(CensusCounter.INDUSTRIAL_POPULATION, city.indPop());
    parts.getDemand().restore(city.resValve(), city.comValve(), city.indValve());
    parts.getClock().setCityTime(city.cityTime());
    parts.getRecorder().restore(city.crimeRamp(), city.polluteRamp());
    parts.getScans().restore(city.landValueAverage(), city.crimeAverage(), city.pollutionAverage());
    evaluation.setCityClass(city.cityClass());
    evaluation.setCityScore(city.cityScore());
    parts.getSettings().restore(city);
    restoreBudget(city, parts.getFinances().getBudget());
  }

  private static void restoreBudget(CityRecord city, CityBudget budget) {
    budget.setTotalFunds(city.totalFunds());
    budget.setCityTax(city.cityTax());
    budget.setPolicePercent(city.policePercent());
    budget.setFirePercent(city.firePercent());
    budget.setRoadPercent(city.roadPercent());
    budget.restore(city.taxYear());
    budget.sanitizeLoaded();
  }
}

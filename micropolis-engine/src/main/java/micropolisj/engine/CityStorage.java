// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import java.io.IOException;
import java.nio.file.Path;
import micropolisj.engine.census.Census;
import micropolisj.engine.census.Demand;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.economy.TaxYear;
import micropolisj.engine.evaluation.CityEval;
import micropolisj.engine.overlay.OverlayScans;
import micropolisj.engine.persistence.CityFile;
import micropolisj.engine.persistence.CityRecord;
import micropolisj.engine.persistence.Dozeable;
import micropolisj.engine.scenario.Scenario;
import micropolisj.engine.setting.GameLevel;
import micropolisj.engine.setting.Speed;
import micropolisj.engine.tool.CityToolTarget;
import micropolisj.engine.tool.ToolEffect;
import micropolisj.engine.tool.ToolTarget;

/** Loads and saves a city, and copies the values of its file between the record and its parts. */
public final class CityStorage {

  /** The tax rate a scenario starts with, as {@code LoadScenario} of the original sets it. */
  private static final int SCENARIO_TAX = 7;

  /** A scenario starts with every department fully funded, as {@code InitFundingLevel} does. */
  private static final double FULL_FUNDING = 1.0;

  private CityStorage() {}

  /**
   * Replaces the city with the one stored in a file.
   *
   * @throws micropolisj.engine.persistence.NewerCityFileException if a newer game wrote the file
   * @throws micropolisj.engine.persistence.CityFileFormatException if it is not a city file
   * @throws IOException if the file cannot be read
   */
  public static void open(Path file, Micropolis city) throws IOException {
    CityParts parts = city.getParts();
    restore(read(file, parts), parts, city.getEvaluation());
    opened(city);
  }

  /**
   * Replaces the city with the city of a scenario, which starts in the year, with the funds and
   * with the deadline of that scenario. The options the player chose stay as they are.
   *
   * @throws micropolisj.engine.persistence.NewerCityFileException if a newer game wrote the file
   * @throws micropolisj.engine.persistence.CityFileFormatException if it is not a city file
   * @throws IOException if the file cannot be read
   */
  public static void openScenario(Path file, Scenario toPlay, Micropolis city) throws IOException {
    CityParts parts = city.getParts();
    CityRecord started =
        startingScenario(read(file, parts), toPlay, parts.getSettings().getOptions());
    restore(started, parts, city.getEvaluation());
    opened(city);
  }

  /** Tells the parts and the listeners that the city has been replaced by a loaded one. */
  private static void opened(Micropolis city) {
    CityParts parts = city.getParts();
    parts.getPowerGrid().restore();
    // the original scans when it opens a city; the center and the commerce rates are not saved
    parts.getScans().scanPopulationDensity();
    city.getEvaluation().forgetProgress();

    parts.getMapEvents().wholeMapChanged();
    parts.getCityEvents().demandChanged();
    parts.getCityEvents().fundsChanged();
  }

  private static CityRecord read(Path file, CityParts parts) throws IOException {
    return CityFile.read(file, parts.getMap().getTiles(), parts.getHistory());
  }

  /**
   * The values of a scenario city as it starts: the map, history and census of its city file, but
   * the date, funds, tax rate and funding of the scenario, and the options the player already had.
   * The original reads a scenario with its low-level loader, which ignores those values of the
   * file, and then sets them itself.
   */
  private static CityRecord startingScenario(
      CityRecord loaded, Scenario scenario, CityOptions options) {
    return loaded
        .withCityTime(scenario.startCityTime())
        .withTotalFunds(scenario.getStartFunds())
        .withCityTax(SCENARIO_TAX)
        .withTaxYear(TaxYear.unbooked(SCENARIO_TAX))
        .withGameLevel(GameLevel.MIN_LEVEL)
        // the port plays every city at normal speed, where the original forces its own speed 3
        .withSimSpeed(Speed.NORMAL)
        .withAutoBulldoze(options.autoBulldoze())
        .withAutoBudget(options.autoBudget())
        .withAutoGo(options.autoGo())
        .withPolicePercent(FULL_FUNDING)
        .withFirePercent(FULL_FUNDING)
        .withRoadPercent(FULL_FUNDING)
        .withScenario(scenario.start());
  }

  /** The values of the city as they are written to a file. */
  private static CityRecord capture(CityParts parts, CityEval evaluation) {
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
        evaluation.getScenario().getProgress().orElse(null),
        parts.getSettings().getFileHeader());
  }

  /** Takes over the values of a loaded city. */
  private static void restore(CityRecord city, CityParts parts, CityEval evaluation) {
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
    evaluation.getScenario().setProgress(city.scenario());

    CityBudget budget = parts.getFinances().getBudget();
    budget.setTotalFunds(city.totalFunds());
    budget.setCityTax(city.cityTax());
    budget.setPolicePercent(city.policePercent());
    budget.setFirePercent(city.firePercent());
    budget.setRoadPercent(city.roadPercent());
    budget.restore(city.taxYear());
    budget.sanitizeLoaded();
  }

  /** Saves the city; a failure leaves an existing file as it was. */
  public static void save(Micropolis city, Path file) throws IOException {
    CityParts parts = city.getParts();
    CityFile.write(
        file,
        capture(parts, city.getEvaluation()),
        parts.getHistory(),
        parts.getMap().getTiles(),
        dozeable(parts));
  }

  /** The city as it is written to a file. */
  public static byte[] toBytes(Micropolis city) {
    CityParts parts = city.getParts();
    return CityFile.toBytes(
        capture(parts, city.getEvaluation()),
        parts.getHistory(),
        parts.getMap().getTiles(),
        dozeable(parts));
  }

  /** Tells the writer which tiles the bulldozer would clear, because the file stores that bit. */
  private static Dozeable dozeable(CityParts parts) {
    ToolTarget target = new CityToolTarget(parts);
    return (x, y) -> ToolEffect.isDozeableAt(target, x, y);
  }
}

// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import lombok.Getter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.census.ChronicleRecorder;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.checkpoint.CityCheckpoints;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.evaluation.SizeClass;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.persistence.CityFile;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.persistence.Dozeable;
import micropolisj.gameplay.persistence.MapSanitizer;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.statistics.ChronicleContent;
import micropolisj.gameplay.tool.CityToolTarget;
import micropolisj.gameplay.tool.ToolEffect;
import micropolisj.gameplay.tool.ToolTarget;

/** Loads and saves a city, and copies the values of its file between the record and its parts. */
public final class CityStorage {

  /** The tax rate a scenario starts with, as {@code LoadScenario} of the original sets it. */
  private static final int SCENARIO_TAX = 7;

  /** A scenario starts with every department fully funded, as {@code InitFundingLevel} does. */
  private static final double FULL_FUNDING = 1.0;

  /** The parts of the city that is loaded and saved. */
  private final CityParts parts;

  /** What judges the city, which saves its class, score and scenario. */
  private final CityEval evaluation;

  /** Takes checkpoints of the city, which keep more than its file does. */
  @Getter private final CityCheckpoints checkpoints;

  CityStorage(CityParts parts, CityEval evaluation) {
    this.parts = parts;
    this.evaluation = evaluation;
    checkpoints = new CityCheckpoints(parts, evaluation, this);
  }

  /**
   * Replaces this city with the one read from a stream; the caller closes it.
   *
   * @throws micropolisj.gameplay.persistence.NewerCityFileException if a newer game wrote the file
   * @throws micropolisj.gameplay.persistence.CityFileFormatException if it is not a city file
   * @throws IOException if the stream cannot be read
   */
  public void open(InputStream source) throws IOException {
    CityRecord city = read(source);
    restore(city);
    opened(city);
  }

  /**
   * Replaces this city with the city of a scenario, which starts in the year, with the funds and
   * with the deadline of that scenario. The options the player chose stay as they are, but the mode
   * and its rules are those of the file, so that a shipped scenario, which stores none, gets the
   * modern look with the classic rules whatever mode the player chose for new cities.
   *
   * @throws micropolisj.gameplay.persistence.NewerCityFileException if a newer game wrote the file
   * @throws micropolisj.gameplay.persistence.CityFileFormatException if it is not a city file
   * @throws IOException if the stream cannot be read
   */
  public void openScenario(InputStream source, Scenario toPlay) throws IOException {
    CityRecord started = startingScenario(read(source), toPlay, parts.getSettings().getOptions());
    restore(started);
    opened(started);
    // the files of the scenarios store a class that does not fit their population
    evaluation.setCityClass(SizeClass.forPopulation(evaluation.getCityPop()));
    parts.getCityEvents().evaluationChanged();
  }

  /** Tells the parts and the listeners that the city has been replaced by a loaded one. */
  private void opened(CityRecord city) {
    // after the settings were taken over, so that loading notes no aid on the run of the file
    parts.getRun().setState(city.run());
    parts.getPowerGrid().restore();
    parts.getRecorder().restorePopulation(parts.getAdvisor());
    // the original scans when it opens a city; the center and the commerce rates are not saved
    parts.getScans().scanPopulationDensity();
    evaluation.forgetProgress();
    evaluation.showLoadedCity();
    // a city without a chronicle must not record what it has already
    if (city.chronicle() == null) {
      ChronicleRecorder.takeStock(
          parts.getHistory().getChronicle(),
          parts.getMap(),
          Math.max(evaluation.getCityClass(), SizeClass.forPopulation(evaluation.getCityPop())));
    }

    parts.getMapEvents().wholeMapChanged();
    parts.getCityEvents().demandChanged();
    parts.getCityEvents().fundsChanged();
  }

  /**
   * Reads a city file into the map and the history. A file that breaks off leaves tiles behind, so
   * the map is then reported as changed, lest anything derived from the old tiles is kept; {@link
   * #opened} reports a successful load once everything is restored.
   */
  private CityRecord read(InputStream source) throws IOException {
    try {
      return CityFile.read(source, parts.getMap().getTiles(), parts.getHistory());
    } catch (IOException e) {
      // the read did not get as far as removing unknown tiles, which no listener can show
      MapSanitizer.sanitize(parts.getMap().getTiles());
      parts.getMapEvents().wholeMapChanged();
      throw e;
    }
  }

  /**
   * The values of a scenario city as it starts: the map, history and census of its city file, but
   * the date, funds, tax rate and funding of the scenario, and the options the player already had
   * except for the mode and its rules. The original reads a scenario with its low-level loader,
   * which ignores those values of the file, and then sets them itself.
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
  public CityRecord capture() {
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
        parts.getHistory().getChronicle().getContent(),
        options.mode(),
        options.rules(),
        parts.getFinances().getLoan().getBalance(),
        parts.getSettings().getGoals().progress(),
        parts.getRun().getState().orElse(null),
        parts.getSettings().getFileHeader());
  }

  /** Takes over the values of a loaded city. */
  public void restore(CityRecord city) {
    Census census = parts.getCensus();
    census.restore(CensusCounter.RESIDENTIAL_POPULATION, city.resPop());
    census.restore(CensusCounter.COMMERCIAL_POPULATION, city.comPop());
    census.restore(CensusCounter.INDUSTRIAL_POPULATION, city.indPop());
    parts.getDemand().restore(city.resValve(), city.comValve(), city.indValve());
    parts.getClock().setCityTime(city.cityTime());
    // the file keeps no date of its history, which ends where the city stopped
    parts.getHistory().setCityTime(city.cityTime());
    parts.getRecorder().restore(city.crimeRamp(), city.polluteRamp());
    parts.getScans().restore(city.landValueAverage(), city.crimeAverage(), city.pollutionAverage());
    evaluation.setCityClass(city.cityClass());
    evaluation.setCityScore(city.cityScore());
    parts.getSettings().restore(city);
    evaluation.getScenario().setProgress(city.scenario());
    ChronicleContent chronicle = city.chronicle();
    parts
        .getHistory()
        .getChronicle()
        .restore(chronicle != null ? chronicle : ChronicleContent.EMPTY);
    // no file keeps the rate of the year before; a checkpoint brings its own afterwards
    parts.getHistory().getChronicle().forgetTaxRate();

    CityBudget budget = parts.getFinances().getBudget();
    budget.setTotalFunds(city.totalFunds());
    budget.setCityTax(city.cityTax());
    budget.setPolicePercent(city.policePercent());
    budget.setFirePercent(city.firePercent());
    budget.setRoadPercent(city.roadPercent());
    budget.restore(city.taxYear());
    budget.sanitizeLoaded();
    parts.getFinances().getLoan().restore(city.loan());
    // no file keeps it; a checkpoint brings its own afterwards
    parts.getDisasters().getRespite().forget();
    // the counts of the city before would tell an outage that never happened
    parts.getPowerGrid().getLossNotice().forget();
  }

  /**
   * Writes the city to a stream; the caller closes it. A caller that saves to a file lets {@code
   * AtomicFile} write it, so that a failure leaves an existing file as it was.
   */
  public void save(OutputStream target) throws IOException {
    target.write(toBytes());
  }

  /** The city as it is written to a file. */
  public byte[] toBytes() {
    return CityFile.toBytes(capture(), parts.getHistory(), parts.getMap().getTiles(), dozeable());
  }

  /** Tells the writer which tiles the bulldozer would clear, because the file stores that bit. */
  private Dozeable dozeable() {
    ToolTarget target = new CityToolTarget(parts);
    return (x, y) -> ToolEffect.isDozeableAt(target, x, y);
  }
}

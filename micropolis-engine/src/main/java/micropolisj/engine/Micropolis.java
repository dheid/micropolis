// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import java.io.File;
import java.io.IOException;
import java.util.random.RandomGenerator;
import lombok.Getter;
import micropolisj.engine.census.ReadOnlyCensus;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.evaluation.CityEval;
import micropolisj.engine.evaluation.CityReadings;
import micropolisj.engine.evaluation.ScenarioRun;
import micropolisj.engine.scenario.Scenario;
import micropolisj.engine.simulation.Simulation;
import micropolisj.engine.statistics.History;
import micropolisj.engine.tool.CityToolTarget;
import micropolisj.engine.tool.ToolTarget;
import micropolisj.engine.view.SpriteView;
import micropolisj.engine.view.ZoneQuery;

/**
 * The main simulation engine for Micropolis. The front-end should advance {@link #getSimulation()}
 * periodically to move the simulation forward in time.
 */
public final class Micropolis {
  public static final int CENSUSRATE = 4;

  private final CityParts parts;

  /** What tools act on. */
  @Getter private final ToolTarget toolTarget;

  /** How the city is judged: the yearly evaluation and the scenario it plays, if any. */
  @Getter private final CityEval evaluation;

  /** Moves the simulation of the city forward and tells its time. */
  @Getter private final Simulation simulation;

  /** The numbers of the last map scan. */
  @Getter private final CensusView census;

  /**
   * Creates a city using the given source of randomness. Pass a seeded generator (e.g. {@code new
   * Random(42)}) for a reproducible simulation.
   */
  public Micropolis(RandomGenerator random) {
    this(new CityParts(random));
  }

  /** Creates the city that consists of the given parts. */
  public Micropolis(CityParts parts) {
    this.parts = parts;
    toolTarget = new CityToolTarget(parts);
    census = new ReadOnlyCensus(parts.getCensus());
    evaluation =
        new CityEval(
            new CityReadings(
                census,
                parts.getScans(),
                parts.getDemand(),
                getBudget(),
                parts.getAdvisor()::getCityPopulation),
            new ScenarioRun(parts.getCityEvents(), parts.getDisasters()),
            parts.getCityEvents(),
            parts.getRandom());
    simulation = new Simulation(new SimulationSchedule(parts, evaluation), parts.getClock());
  }

  public CityBudget getBudget() {
    return parts.getFinances().getBudget();
  }

  public History getHistory() {
    return parts.getHistory();
  }

  public RandomGenerator getRandom() {
    return parts.getRandom();
  }

  /** How much the city wants more zones. */
  public DemandView getDemand() {
    return parts.getDemand();
  }

  /** The map of the city, for work that needs nothing else of it. */
  public CityMap getCityMap() {
    return parts.getMap();
  }

  public CityOverlays getOverlays() {
    return parts.getScans().getViews();
  }

  /** Tells the city listeners what happens in the city. */
  public CityEvents getCityEvents() {
    return parts.getCityEvents();
  }

  /** Tells the map and earthquake listeners what moves and changes on the map. */
  public MapEvents getMapEvents() {
    return parts.getMapEvents();
  }

  /** The current choices of the player. */
  public CitySettings getSettings() {
    return parts.getSettings();
  }

  /** Disasters the player can start. */
  public Disasters getDisasters() {
    return parts.getDisasters();
  }

  public int getCityPopulation() {
    return parts.getAdvisor().getCityPopulation();
  }

  /** Calculate the current budget numbers. */
  public BudgetNumbers generateBudget() {
    return parts.getFinances().generateBudget();
  }

  /**
   * Replaces this city with the one stored in a file.
   *
   * @throws micropolisj.engine.persistence.NewerCityFileException if a newer game wrote the file
   * @throws micropolisj.engine.persistence.CityFileFormatException if it is not a city file
   * @throws IOException if the file cannot be read
   */
  public void load(File filename) throws IOException {
    CityRecords.open(filename.toPath(), parts, evaluation);
    opened();
  }

  /**
   * Replaces this city with the city of a scenario, which starts in the year, with the funds and
   * with the deadline of that scenario. The options the player chose stay as they are.
   *
   * @throws micropolisj.engine.persistence.NewerCityFileException if a newer game wrote the file
   * @throws micropolisj.engine.persistence.CityFileFormatException if it is not a city file
   * @throws IOException if the file cannot be read
   */
  public void startScenario(File filename, Scenario toPlay) throws IOException {
    CityRecords.openScenario(filename.toPath(), toPlay, parts, evaluation);
    opened();
  }

  /** Tells the parts and the listeners that the city has been replaced by a loaded one. */
  private void opened() {
    parts.getPowerGrid().restore();
    // the original scans when it opens a city; the center and the commerce rates are not saved
    parts.getScans().scanPopulationDensity();
    evaluation.forgetProgress();

    parts.getMapEvents().wholeMapChanged();
    parts.getCityEvents().demandChanged();
    parts.getCityEvents().fundsChanged();
  }

  /** Saves the city; a failure leaves an existing file as it was. */
  public void save(File filename) throws IOException {
    CityRecords.write(filename.toPath(), parts, evaluation);
  }

  /** The city as it is written to a file. */
  public byte[] toBytes() {
    return CityRecords.toBytes(parts, evaluation);
  }

  public SpriteView[] getSprites() {
    return parts.getSprites().toArray();
  }

  /** What the query tool tells about the tiles. */
  public ZoneQuery getZoneQuery() {
    return parts.getZoneStatus();
  }
}

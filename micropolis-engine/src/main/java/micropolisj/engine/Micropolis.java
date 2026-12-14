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
import java.util.List;
import java.util.random.RandomGenerator;
import lombok.Getter;
import micropolisj.engine.census.ReadOnlyCensus;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.economy.TaxCollector;
import micropolisj.engine.evaluation.CityEval;
import micropolisj.engine.scenario.Scenario;
import micropolisj.engine.statistics.FinancialHistory;
import micropolisj.engine.statistics.History;

/**
 * The main simulation engine for Micropolis. The front-end should call animate() periodically to
 * move the simulation forward in time.
 */
public final class Micropolis {
  public static final int CENSUSRATE = 4;

  private final CityParts parts;

  /** How the city is judged: the yearly evaluation and the scenario it plays, if any. */
  @Getter private final CityEval evaluation;

  private final SimulationSchedule schedule;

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
    census = new ReadOnlyCensus(parts.getCensus());
    evaluation = new CityEval(this);
    schedule = new SimulationSchedule(parts, evaluation);
  }

  public CityBudget getBudget() {
    return parts.getFinances().getBudget();
  }

  public History getHistory() {
    return parts.getHistory();
  }

  public List<FinancialHistory> getFinancialHistory() {
    return parts.getFinances().getHistory();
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

  /** The tiles of the city, row by row, with their flags in the upper bits. */
  public char[][] getMap() {
    return parts.getMap().getTiles();
  }

  public CityOverlays getOverlays() {
    return parts.getScans().getViews();
  }

  /** The center of mass of the city, in tiles. */
  public int getCenterMassX() {
    return parts.getScans().getCenterX();
  }

  public int getCenterMassY() {
    return parts.getScans().getCenterY();
  }

  public int getTotalPop() {
    return parts.getDemand().getTotalPopulation();
  }

  public int getCrimeAverage() {
    return parts.getScans().getCrimeAverage();
  }

  public int getPollutionAverage() {
    return parts.getScans().getPollutionAverage();
  }

  public int getLandValueAverage() {
    return parts.getScans().getLandValueAverage();
  }

  public int getTrafficAverage() {
    return parts.getScans().getTrafficAverage();
  }

  public void spend(int amount) {
    parts.getFinances().spend(amount);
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

  public int getWidth() {
    return parts.getMap().getWidth();
  }

  public int getHeight() {
    return parts.getMap().getHeight();
  }

  public char getTile(int xpos, int ypos) {
    return parts.getMap().getTile(xpos, ypos);
  }

  public boolean isTilePowered(int xpos, int ypos) {
    return parts.getMap().isTilePowered(xpos, ypos);
  }

  /** Note: this method clears the PWRBIT of the given location. */
  public void setTile(int xpos, int ypos, char newTile) {
    parts.getMap().setTile(xpos, ypos, newTile);
  }

  public void setTilePower(int xpos, int ypos, boolean power) {
    parts.getMap().setTilePower(xpos, ypos, power);
  }

  public boolean testBounds(int xpos, int ypos) {
    return parts.getMap().testBounds(xpos, ypos);
  }

  /** Checks whether the next call to animate() will collect taxes and process the budget. */
  public boolean isBudgetTime() {
    return parts.getClock().isBudgetTime(TaxCollector.TAXFREQ);
  }

  public void calculateCenterMass() {
    parts.getScans().scanPopulationDensity();
    parts.getMapEvents().reportOverlayChanges();
  }

  public int getLandValue(int xpos, int ypos) {
    return parts.getScans().getLandValue(xpos, ypos);
  }

  public int getTrafficDensity(int xpos, int ypos) {
    return parts.getScans().getTrafficDensity(xpos, ypos);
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
    evaluation.forgetProgress();

    parts.getMapEvents().wholeMapChanged();
    parts.getCityEvents().demandChanged();
    parts.getCityEvents().fundsChanged();
  }

  /** Saves the city; a failure leaves an existing file as it was. */
  public void save(File filename) throws IOException {
    CityRecords.write(filename.toPath(), this, parts, evaluation);
  }

  /** The city as it is written to a file. */
  public byte[] toBytes() {
    return CityRecords.toBytes(this, parts, evaluation);
  }

  public int getCityTime() {
    return parts.getClock().getCityTime();
  }

  public int getAcycle() {
    return parts.getClock().getAcycle();
  }

  public void animate() {
    schedule.animate();
  }

  public Sprite[] getSprites() {
    return parts.getSprites().toArray();
  }

  /** What the query tool tells about a tile. */
  public ZoneStatus getZoneStatus(int xpos, int ypos) {
    return parts.getZoneStatus().statusAt(xpos, ypos);
  }
}

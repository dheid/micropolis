// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import lombok.Getter;
import micropolisj.foundation.timing.Wind;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.census.ReadOnlyCensus;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.evaluation.CityReadings;
import micropolisj.gameplay.evaluation.ScenarioRun;
import micropolisj.gameplay.run.CityRun;
import micropolisj.gameplay.simulation.Simulation;
import micropolisj.gameplay.statistics.History;
import micropolisj.gameplay.tool.CityToolTarget;
import micropolisj.gameplay.tool.ToolTarget;
import micropolisj.gameplay.view.ScanNumbers;
import micropolisj.gameplay.view.ZoneQuery;

/**
 * The composition root of a city: it builds the parts, the evaluation, the simulation schedule and
 * the storage of one city and hands them out, each through the narrowest type its users need. It
 * has no logic of its own; only the classes that found, load, switch or paint whole cities know it
 * ({@code CityPartsArchitectureTest}), and they give everything else the parts.
 */
@Getter
public final class City {

  /** Moves the simulation of the city forward and tells its time. */
  private final Simulation simulation;

  /** Loads and saves the city. */
  private final CityStorage storage;

  /** What tools act on. */
  private final ToolTarget toolTarget;

  /** How the city is judged: the yearly evaluation and the scenario it plays, if any. */
  private final CityEval evaluation;

  /** The numbers of the last map scan. */
  private final ScanNumbers census;

  /** What the map views show and listen to. */
  private final MapSource mapSource;

  /** The query tool's answer about a tile. */
  private final ZoneQuery zoneQuery;

  /** The map of the city, for work that needs nothing else of it. */
  private final CityMap cityMap;

  private final CityBudget budget;

  /** Calculates the current budget numbers. */
  private final Supplier<BudgetNumbers> budgetNumbers;

  /** How many people live in the city. */
  private final IntSupplier population;

  /** How much the city wants more zones. */
  private final DemandView demand;

  private final History history;

  /** How the city started and what it had reached after each year, if it is a run. */
  private final CityRun run;

  /** The current choices of the player. */
  private final CitySettings settings;

  /** Disasters the player can start. */
  private final Disasters disasters;

  /** The key word of the original that pays out money. */
  private final Runnable fundCheat;

  /** Tells the city listeners what happens in the city. */
  private final CityEvents cityEvents;

  /** Tells the map and earthquake listeners what moves and changes on the map. */
  private final MapEvents mapEvents;

  /** The source of all chance in the city, for generating its map too. */
  private final RandomGenerator random;

  /**
   * Creates a city using the given source of randomness. Pass a seeded generator (e.g. {@code new
   * Random(42)}) for a reproducible simulation.
   */
  public City(RandomGenerator random) {
    this(new CityParts(random));
  }

  /** Creates the city that consists of the given parts. */
  public City(CityParts parts) {
    budget = parts.getFinances().getBudget();
    budgetNumbers = parts.getFinances()::generateBudget;
    population = parts.getAdvisor()::getCityPopulation;
    census = new ReadOnlyCensus(parts.getCensus(), parts.getPowerGrid());
    demand = parts.getDemand();
    history = parts.getHistory();
    run = parts.getRun();
    settings = parts.getSettings();
    disasters = parts.getDisasters();
    fundCheat = new FundCheat(parts.getFinances(), disasters, run)::use;
    cityEvents = parts.getCityEvents();
    mapEvents = parts.getMapEvents();
    cityMap = parts.getMap();
    random = parts.getRandom();
    zoneQuery = parts.getZoneStatus();
    mapSource =
        new MapSource(
            cityMap,
            parts.getScans().getViews(),
            parts.getSprites()::toArray,
            mapEvents,
            () -> Wind.blowingAt(parts.getClock().getCityTime()));
    toolTarget = new CityToolTarget(parts);
    evaluation =
        new CityEval(
            new CityReadings(
                census,
                parts.getScans(),
                demand,
                budget,
                population,
                () -> settings.getOptions().gameLevel(),
                settings::has),
            new ScenarioRun(cityEvents, disasters),
            cityEvents,
            random);
    simulation = new Simulation(new SimulationSchedule(parts, evaluation), parts.getClock());
    storage = new CityStorage(parts, evaluation);
  }
}

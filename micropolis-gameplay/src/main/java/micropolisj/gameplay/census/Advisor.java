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
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import org.jspecify.annotations.Nullable;

/** Tells the player about growth milestones and the problems of the city. */
@RequiredArgsConstructor
public final class Advisor implements Checkpointed {
  private final CensusView census;
  private final Demand demand;
  private final CityBudget budget;
  private final CityEvents events;
  private final Predicate<CityRule> rules;

  /** The population as of the last check for a milestone. */
  @Getter private int cityPopulation;

  /**
   * The milestone reported last, so that it is not repeated when the population drops and recovers.
   * As in the original, the city file does not keep it.
   */
  private @Nullable MicropolisMessage lastMilestone;

  private final PopulationDrop drop = new PopulationDrop();

  public void advise(CityCondition city) {
    Situation situation =
        new Situation(census, budget, demand, city, rules.test(CityRule.RAILS_COUNT_AS_ROADS));
    if (city.cityTime() % 4 == 0) {
      checkGrowth(situation);
    }

    Advice advice = Advice.ofCityTime(city.cityTime());
    if (advice == null) {
      return;
    }
    assessDemandCap(advice.message());
    if (advice.applies(situation)) {
      report(advice.message());
    }
  }

  /** The city learns that it lacks a building when the advisor looks for it. */
  private void assessDemandCap(MicropolisMessage message) {
    switch (message) {
      case NEED_STADIUM ->
          demand.assessStadiumNeed(
              census, landmark(CensusCounter.STADIUM, CensusCounter.WORKING_STADIUM));
      case NEED_SEAPORT ->
          demand.assessSeaportNeed(
              census, landmark(CensusCounter.SEAPORT, CensusCounter.WORKING_SEAPORT));
      case NEED_AIRPORT ->
          demand.assessAirportNeed(
              census, landmark(CensusCounter.AIRPORT, CensusCounter.WORKING_AIRPORT));
      default -> {
        // no demand is capped by the other problems
      }
    }
  }

  /** With the rule, only a building with power lifts the cap of its demand. */
  private CensusCounter landmark(CensusCounter built, CensusCounter working) {
    return rules.test(CityRule.WORKING_LANDMARKS) ? working : built;
  }

  /** Takes over the zone populations of a loaded city, which counts them again only later. */
  public void restorePopulation(int residential, int commercial, int industrial) {
    cityPopulation = populationOf(residential, commercial, industrial);
  }

  private static int populationOf(int residential, int commercial, int industrial) {
    return (residential + commercial * 8 + industrial * 8) * 20;
  }

  private void checkGrowth(Situation situation) {
    int population =
        populationOf(
            census.get(CensusCounter.RESIDENTIAL_POPULATION),
            census.get(CensusCounter.COMMERCIAL_POPULATION),
            census.get(CensusCounter.INDUSTRIAL_POPULATION));
    if (cityPopulation != 0) {
      MicropolisMessage milestone = milestone(cityPopulation, population);
      if (milestone != null && milestone != lastMilestone) {
        lastMilestone = milestone;
        report(milestone);
      }
      drop.explain(cityPopulation, population, situation).ifPresent(this::report);
    }
    cityPopulation = population;
  }

  /** The highest milestone passed between the two counts. */
  private static @Nullable MicropolisMessage milestone(int before, int now) {
    if (passed(500_000, before, now)) {
      return MicropolisMessage.POP_500K_REACHED;
    }
    if (passed(100_000, before, now)) {
      return MicropolisMessage.POP_100K_REACHED;
    }
    if (passed(50_000, before, now)) {
      return MicropolisMessage.POP_50K_REACHED;
    }
    if (passed(10_000, before, now)) {
      return MicropolisMessage.POP_10K_REACHED;
    }
    return passed(2000, before, now) ? MicropolisMessage.POP_2K_REACHED : null;
  }

  private static boolean passed(int threshold, int before, int now) {
    return before < threshold && now >= threshold;
  }

  private void report(MicropolisMessage message) {
    events.cityMessage(message, null);
  }

  @Override
  public void sync(StateCursor state) {
    cityPopulation = state.sync(cityPopulation);
    lastMilestone = state.sync(lastMilestone, MicropolisMessage.class);
    drop.sync(state);
  }
}

// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.census.ServiceAppeal;
import micropolisj.gameplay.census.Unemployment;
import micropolisj.gameplay.disaster.RandomDisasters;
import micropolisj.gameplay.economy.TaxCollector;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.evaluation.GoalJudge;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.simulation.SimulationStep;
import micropolisj.gameplay.statistics.History;

/**
 * The sixteen phases of a simulated week, one for each simulation step. The table of phases is
 * fixed, so that their order, and with it the outcome of the simulation, cannot change by accident.
 */
final class SimulationSchedule implements SimulationStep {

  /** The map scan takes eight steps, one band of columns each. */
  private static final int BANDS = 8;

  /** The demand is updated every other week. */
  private static final int DEMAND_INTERVAL = 2;

  /** The growth rates decay every fifth week. */
  private static final int GROWTH_DECAY_INTERVAL = 5;

  /** The long-term history records one entry a year. */
  private static final int CENSUSES_PER_YEAR = 12;

  private final CityParts parts;
  private final CityEval evaluation;
  private final GoalJudge goalJudge;
  private final RandomDisasters randomDisasters;
  private final SimulationPhase[] phases;

  SimulationSchedule(CityParts parts, CityEval evaluation) {
    this.parts = parts;
    this.evaluation = evaluation;
    goalJudge = new GoalJudge(parts);
    randomDisasters = new RandomDisasters(parts);
    MapScan mapScan = new MapScan(parts, ModernBuildings.behaviors(parts));
    OverlayScans scans = parts.getScans();
    int width = parts.getMap().getWidth();
    int band = width / BANDS;
    phases =
        new SimulationPhase[] {
          this::beginWeek,
          () -> {
            forgetLastScan();
            mapScan.scan(0, band);
          },
          () -> mapScan.scan(band, 2 * band),
          () -> mapScan.scan(2 * band, 3 * band),
          () -> mapScan.scan(3 * band, 4 * band),
          () -> mapScan.scan(4 * band, 5 * band),
          () -> mapScan.scan(5 * band, 6 * band),
          () -> mapScan.scan(6 * band, 7 * band),
          () -> mapScan.scan(7 * band, width), // the last band takes the remainder
          this::collectStatistics, // step SimulationClock.STATISTICS_STEP
          this::decayAndAdvise,
          this::distributePower,
          () -> scans.scanLand(parts.getClock().getCityTime()),
          () ->
              scans.scanCrime(
                  Unemployment.crimeRating(parts.getCensus(), parts.getSettings()::has)),
          scans::scanPopulationDensity,
          this::spreadFireCoverageAndStrike
        };
  }

  /** Advances one animation frame: the simulation, if it takes a step, the sprites and tiles. */
  @Override
  public void animate() {
    SimulationClock clock = parts.getClock();
    if (clock.animate()) {
      phases[clock.step()].run();
      parts.getMapEvents().reportOverlayChanges();
    }
    parts.getSprites().moveAll();
    parts.getMap().animate();
  }

  private void beginWeek() {
    SimulationClock clock = parts.getClock();
    clock.beginWeek();
    if (clock.getScycle() % DEMAND_INTERVAL == 0) {
      parts
          .getDemand()
          .update(
              parts.getCensus(),
              parts.getHistory(),
              ServiceAppeal.feltTaxEffect(
                  parts.getFinances().getBudget(), parts.getCensus(), parts.getSettings()::has),
              parts.getSettings().getOptions().gameLevel(),
              parts.getSettings()::has);
      parts.getCityEvents().demandChanged();
    }
    forgetLastScan();
  }

  /**
   * Forgets what the scan of the last week found. The first scan of a week does it again, because a
   * loaded city starts with that step and would count its zones twice.
   */
  private void forgetLastScan() {
    parts.getCensus().clear();
    parts.getPowerGrid().forgetPlants();
    parts.getScans().clearStations();
  }

  private void collectStatistics() {
    int cityTime = parts.getClock().getCityTime();
    if (cityTime % History.WEEKS_PER_CENSUS == 0) {
      parts.getRecorder().recordShortTerm();
      if (cityTime % (History.WEEKS_PER_CENSUS * CENSUSES_PER_YEAR) == 0) {
        parts.getRecorder().recordLongTerm();
      }
      parts.getCityEvents().censusChanged();
    }

    int totalPopulation = parts.getDemand().getTotalPopulation();
    parts.getFinances().collectPartial(totalPopulation);

    if (cityTime % TaxCollector.TAXFREQ == 0) {
      parts.getFinances().collect(cityTime);
      if (totalPopulation != 0) { // the evaluation of an empty city keeps the last value
        parts.getScans().updateTrafficAverage();
      }
      parts.getCensus().getTrips().closeYear();
      evaluation.cityEvaluation();
      parts.getRun().yearClosed(cityTime, evaluation.getCityPop(), evaluation.getCityScore());
      goalJudge.judgeYear(evaluation.getCityPop());
    }
  }

  private void decayAndAdvise() {
    parts.getPowerGrid().getLossNotice().watch(parts.getCensus());
    OverlayScans scans = parts.getScans();
    if (parts.getClock().getScycle() % GROWTH_DECAY_INTERVAL == 0) {
      scans.getGrowthRate().decay();
    }
    scans.decayTraffic();
    evaluation.countDownToJudgement();
    parts
        .getAdvisor()
        .advise(
            new CityCondition(
                parts.getClock().getCityTime(),
                parts.getDemand().getTotalPopulation(),
                scans.getPollutionAverage(),
                scans.getCrimeAverage(),
                scans.getTrafficAverage()));
  }

  private void distributePower() {
    parts.getPowerGrid().scan();
    parts.getMapEvents().overlaysChanged();
  }

  private void spreadFireCoverageAndStrike() {
    parts.getScans().spreadFireCoverage();
    parts.getDisasters().recede();
    // a scenario strikes before the random disasters and even when the player switched those off
    evaluation.getScenario().strike();
    randomDisasters.strike();
  }
}

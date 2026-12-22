// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.evaluation;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.DemandView;
import micropolisj.gameplay.economy.BudgetView;

/** How well the mayor is doing right now, from 0 to 1000. */
final class ScoreAssessment {
  private static final int MAX_SCORE = 1000;
  private static final int MAX_AVERAGE_SEVERITY = 256;
  private static final double PENALTY_FACTOR = 0.85;
  private static final int FULL_ROAD_EFFECT = 32;
  private static final int FULL_SERVICE_EFFECT = 1000;
  private static final int LOW_DEMAND = -1000;

  private ScoreAssessment() {}

  static ScoreResult assess(
      CityReadings city, ProblemSurvey survey, int cityPop, int deltaCityPop) {
    int severity = Math.min(MAX_AVERAGE_SEVERITY, survey.totalSeverity() / 3);
    ScoreSteps z = new ScoreSteps();
    z.setScore(clamp((MAX_AVERAGE_SEVERITY - severity) * 4));

    DemandView demand = city.demand();
    z.take(ScoreLoss.MISSING_STADIUM, penalize(z.getScore(), demand.isResCap()));
    z.take(ScoreLoss.MISSING_AIRPORT, penalize(z.getScore(), demand.isComCap()));
    z.take(ScoreLoss.MISSING_SEAPORT, penalize(z.getScore(), demand.isIndCap()));
    fundServices(z, city.budget());
    z.take(
        ScoreLoss.LOW_RESIDENTIAL_DEMAND,
        penalize(z.getScore(), demand.getResValve() < LOW_DEMAND));
    z.take(
        ScoreLoss.LOW_COMMERCIAL_DEMAND, penalize(z.getScore(), demand.getComValve() < LOW_DEMAND));
    z.take(
        ScoreLoss.LOW_INDUSTRIAL_DEMAND, penalize(z.getScore(), demand.getIndValve() < LOW_DEMAND));

    z.take(
        ScoreLoss.SHRINKING_POPULATION,
        z.getScore() * PopulationFactor.factorOf(cityPop, deltaCityPop, city.rules()));
    z.take(ScoreLoss.FIRES, z.getScore() - ProblemSurvey.fireSeverity(city.census()));
    z.take(ScoreLoss.TAXES, z.getScore() - city.budget().getCityTax());
    z.take(ScoreLoss.UNPOWERED_ZONES, z.getScore() * poweredShare(city.census()));

    return new ScoreResult(clamp(z.getScore()), z.greatestLoss());
  }

  private static double clamp(double x) {
    return Math.clamp(x, 0.0, MAX_SCORE);
  }

  private static double penalize(double score, boolean deserved) {
    return deserved ? PENALTY_FACTOR * score : score;
  }

  private static void fundServices(ScoreSteps z, BudgetView budget) {
    if (budget.getRoadEffect() < FULL_ROAD_EFFECT) {
      z.take(
          ScoreLoss.UNDERFUNDED_ROADS, z.getScore() - (FULL_ROAD_EFFECT - budget.getRoadEffect()));
    }
    if (budget.getPoliceEffect() < FULL_SERVICE_EFFECT) {
      z.take(
          ScoreLoss.UNDERFUNDED_POLICE, z.getScore() * (0.9 + budget.getPoliceEffect() / 10_000.1));
    }
    if (budget.getFireEffect() < FULL_SERVICE_EFFECT) {
      z.take(
          ScoreLoss.UNDERFUNDED_FIRE_DEPARTMENT,
          z.getScore() * (0.9 + budget.getFireEffect() / 10_000.1));
    }
  }

  private static double poweredShare(CensusView census) {
    int powered = census.get(CensusCounter.POWERED_ZONE);
    int zones = census.get(CensusCounter.UNPOWERED_ZONE) + powered;
    return zones == 0 ? 1.0 : (double) powered / zones;
  }
}

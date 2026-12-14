// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.evaluation;

import micropolisj.engine.CensusCounter;
import micropolisj.engine.DemandView;
import micropolisj.engine.Micropolis;
import micropolisj.engine.economy.CityBudget;

/** How well the mayor is doing right now, from 0 to 1000. */
final class ScoreAssessment {
  private static final int MAX_SCORE = 1000;
  private static final int MAX_AVERAGE_SEVERITY = 256;
  private static final double PENALTY_FACTOR = 0.85;
  private static final int FULL_ROAD_EFFECT = 32;
  private static final int FULL_SERVICE_EFFECT = 1000;
  private static final int LOW_DEMAND = -1000;

  private ScoreAssessment() {}

  static double assess(Micropolis engine, ProblemSurvey survey, int cityPop, int deltaCityPop) {
    int severity = Math.min(MAX_AVERAGE_SEVERITY, survey.totalSeverity() / 3);
    double z = clamp((MAX_AVERAGE_SEVERITY - severity) * 4);

    DemandView demand = engine.getDemand();
    z = penalize(z, demand.isResCap());
    z = penalize(z, demand.isComCap());
    z = penalize(z, demand.isIndCap());
    z = fundServices(z, engine.getBudget());
    z = penalize(z, demand.getResValve() < LOW_DEMAND);
    z = penalize(z, demand.getComValve() < LOW_DEMAND);
    z = penalize(z, demand.getIndValve() < LOW_DEMAND);

    z *= growthFactor(cityPop, deltaCityPop);
    z -= ProblemSurvey.fireSeverity(engine);
    z -= engine.getBudget().getCityTax();
    z *= poweredShare(engine);

    return clamp(z);
  }

  private static double clamp(double x) {
    return Math.clamp(x, 0.0, MAX_SCORE);
  }

  private static double penalize(double score, boolean deserved) {
    return deserved ? PENALTY_FACTOR * score : score;
  }

  private static double fundServices(double score, CityBudget budget) {
    double z = score;
    if (budget.getRoadEffect() < FULL_ROAD_EFFECT) {
      z -= FULL_ROAD_EFFECT - budget.getRoadEffect();
    }
    if (budget.getPoliceEffect() < FULL_SERVICE_EFFECT) {
      z *= 0.9 + budget.getPoliceEffect() / 10_000.1;
    }
    if (budget.getFireEffect() < FULL_SERVICE_EFFECT) {
      z *= 0.9 + budget.getFireEffect() / 10_000.1;
    }
    return z;
  }

  private static double growthFactor(int cityPop, int deltaCityPop) {
    double factor = 1.0;
    if (deltaCityPop != cityPop) {
      if (deltaCityPop > 0) {
        factor = (double) deltaCityPop / cityPop + 1.0;
      } else if (deltaCityPop < 0) {
        factor = 0.95 + (double) deltaCityPop / (cityPop - deltaCityPop);
      }
    }
    return factor;
  }

  private static double poweredShare(Micropolis engine) {
    int powered = engine.getCensus().get(CensusCounter.POWERED_ZONE);
    int zones = engine.getCensus().get(CensusCounter.UNPOWERED_ZONE) + powered;
    return zones == 0 ? 1.0 : (double) powered / zones;
  }
}

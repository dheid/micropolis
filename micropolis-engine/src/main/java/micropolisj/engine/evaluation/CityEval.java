// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.evaluation;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.random.RandomGenerator;
import lombok.Getter;
import lombok.Setter;
import micropolisj.engine.CensusCounter;
import micropolisj.engine.Micropolis;

/** Contains the code for performing a city evaluation. */
public final class CityEval {
  private static final CityProblem[] NO_CITY_PROBLEMS = new CityProblem[0];

  private final Micropolis engine;

  private final RandomGenerator random;

  /** Score for various problems. */
  private final Map<CityProblem, Integer> problemTable = new EnumMap<>(CityProblem.class);

  /** The score of a city that has not been judged yet. */
  private static final int NEUTRAL_SCORE = 500;

  /** Percentage of population "approving" the mayor. Derived from cityScore. */
  @Getter private int cityYes;

  /** Percentage of population "disapproving" the mayor. Derived from cityScore. */
  @Getter private int cityNo;

  /** City assessment value. */
  @Getter private int cityAssValue;

  /** Player's score, 0-1000. */
  @Getter @Setter private int cityScore = NEUTRAL_SCORE;

  /** Change in cityScore since last evaluation. */
  @Getter private int deltaCityScore;

  /** City population as of current evaluation. */
  @Getter private int cityPop;

  /** Change in cityPopulation since last evaluation. */
  @Getter private int deltaCityPop;

  /** Classification of city size. 0==village, 1==town, etc. */
  @Getter @Setter private int cityClass; // 0..5

  /** City's top 4 (or fewer) problems as reported by citizens. */
  @Getter private CityProblem[] problemOrder = NO_CITY_PROBLEMS;

  /** Number of votes given for the various problems identified by problemOrder[]. */
  @Getter private EnumMap<CityProblem, Integer> problemVotes = new EnumMap<>(CityProblem.class);

  public CityEval(Micropolis engine) {
    this.engine = engine;
    random = engine.getRandom();

    assert random != null;
  }

  private static double clamp(double x) {
    return Math.clamp(x, 0.0, 1000.0);
  }

  /** Perform an evaluation. */
  public void cityEvaluation() {
    if (engine.getTotalPop() == 0) {
      evalInit();
    } else {
      calculateAssValue();
      doPopNum();
      doProblems();
      calculateScore();
      doVotes();
    }
    engine.fireEvaluationChanged();
  }

  /** Evaluate an empty city. */
  private void evalInit() {
    cityYes = 0;
    cityNo = 0;
    cityAssValue = 0;
    cityClass = 0;
    cityScore = NEUTRAL_SCORE;
    deltaCityScore = 0;
    problemVotes.clear();
    problemOrder = NO_CITY_PROBLEMS;
  }

  private void calculateAssValue() {
    int z = 0;
    z += engine.getCensus().get(CensusCounter.ROAD) * 5;
    z += engine.getCensus().get(CensusCounter.RAIL) * 10;
    z += engine.getCensus().get(CensusCounter.POLICE_STATION) * 1000;
    z += engine.getCensus().get(CensusCounter.FIRE_STATION) * 1000;
    z += engine.getCensus().get(CensusCounter.HOSPITAL) * 400;
    z += engine.getCensus().get(CensusCounter.STADIUM) * 3000;
    z += engine.getCensus().get(CensusCounter.SEAPORT) * 5000;
    z += engine.getCensus().get(CensusCounter.AIRPORT) * 10_000;
    z += engine.getCensus().get(CensusCounter.COAL_PLANT) * 3000;
    z += engine.getCensus().get(CensusCounter.NUCLEAR_PLANT) * 6000;
    cityAssValue = z * 1000;
  }

  private void doPopNum() {
    int oldCityPop = cityPop;
    cityPop = engine.getCityPopulation();
    deltaCityPop = cityPop - oldCityPop;

    cityClass =
        cityPop > 500_000
            ? 5
            : // megalopolis
            cityPop > 100_000
                ? 4
                : // metropolis
                cityPop > 50_000
                    ? 3
                    : // capital
                    cityPop > 10_000
                        ? 2
                        : // city
                        cityPop > 2000
                            ? 1
                            : // town
                            0; // village
  }

  private void doProblems() {
    problemTable.clear();
    problemTable.put(CityProblem.CRIME, engine.getCrimeAverage());
    problemTable.put(CityProblem.POLLUTION, engine.getPollutionAverage());
    problemTable.put(CityProblem.HOUSING, (int) Math.round(engine.getLandValueAverage() * 0.7));
    problemTable.put(CityProblem.TAXES, engine.getBudget().getCityTax() * 10);
    problemTable.put(CityProblem.TRAFFIC, averageTrf());
    problemTable.put(CityProblem.UNEMPLOYMENT, getUnemployment());
    problemTable.put(CityProblem.FIRE, getFire());

    problemVotes = voteProblems(problemTable);

    CityProblem[] probOrder = CityProblem.values();
    Arrays.sort(probOrder, (a, b) -> Integer.compare(votesFor(b), votesFor(a)));

    int c = 0;
    while (c < probOrder.length && votesFor(probOrder[c]) != 0 && c < 4) {
      c++;
    }

    problemOrder = new CityProblem[c];
    System.arraycopy(probOrder, 0, problemOrder, 0, c);
  }

  private int votesFor(CityProblem problem) {
    return problemVotes.getOrDefault(problem, 0);
  }

  private EnumMap<CityProblem, Integer> voteProblems(Map<CityProblem, Integer> probTab) {
    CityProblem[] pp = CityProblem.values();
    int[] votes = new int[pp.length];

    int countVotes = 0;
    for (int i = 0; i < 600; i++) {
      if (random.nextInt(301) < probTab.getOrDefault(pp[i % pp.length], 0)) {
        votes[i % pp.length]++;
        countVotes++;
        if (countVotes >= 100) {
          break;
        }
      }
    }

    EnumMap<CityProblem, Integer> rv = new EnumMap<>(CityProblem.class);
    for (int i = 0; i < pp.length; i++) {
      rv.put(pp[i], votes[i]);
    }
    return rv;
  }

  private int averageTrf() {
    int count = 1;
    int total = 0;

    for (int y = 0; y < engine.getHeight(); y++) {
      for (int x = 0; x < engine.getWidth(); x++) {
        // only consider tiles that have nonzero landvalue
        if (engine.getLandValue(x, y) != 0) {
          total += engine.getTrafficDensity(x, y);
          count++;
        }
      }
    }

    engine.setTrafficAverage((int) Math.round((double) total / count * 2.4));
    return engine.getTrafficAverage();
  }

  private int getUnemployment() {
    int b =
        (engine.getCensus().get(CensusCounter.COMMERCIAL_POPULATION)
                + engine.getCensus().get(CensusCounter.INDUSTRIAL_POPULATION))
            * 8;
    if (b == 0) {
      return 0;
    }

    double r = (double) engine.getCensus().get(CensusCounter.RESIDENTIAL_POPULATION) / b;
    b = (int) Math.floor((r - 1.0) * 255);
    if (b > 255) {
      b = 255;
    }
    return b;
  }

  private int getFire() {
    int z = engine.getCensus().get(CensusCounter.FIRE) * 5;
    return Math.min(255, z);
  }

  private void calculateScore() {
    int oldCityScore = cityScore;

    int x = 0;
    for (Integer z : problemTable.values()) {
      x += z;
    }

    x /= 3;
    x = Math.min(256, x);

    double z = clamp((256 - x) * 4);

    if (engine.getDemand().isResCap()) {
      z = 0.85 * z;
    }
    if (engine.getDemand().isComCap()) {
      z = 0.85 * z;
    }
    if (engine.getDemand().isIndCap()) {
      z = 0.85 * z;
    }
    if (engine.getBudget().getRoadEffect() < 32) {
      z -= 32 - engine.getBudget().getRoadEffect();
    }
    if (engine.getBudget().getPoliceEffect() < 1000) {
      z *= 0.9 + engine.getBudget().getPoliceEffect() / 10_000.1;
    }
    if (engine.getBudget().getFireEffect() < 1000) {
      z *= 0.9 + engine.getBudget().getFireEffect() / 10_000.1;
    }
    if (engine.getDemand().getResValve() < -1000) {
      z *= 0.85;
    }
    if (engine.getDemand().getComValve() < -1000) {
      z *= 0.85;
    }
    if (engine.getDemand().getIndValve() < -1000) {
      z *= 0.85;
    }

    double sm = 1.0;
    if (cityPop != 0 || deltaCityPop != 0) {
      if (deltaCityPop != cityPop) {
        if (deltaCityPop > 0) {
          sm = (double) deltaCityPop / cityPop + 1.0;
        } else if (deltaCityPop < 0) {
          sm = 0.95 + (double) deltaCityPop / (cityPop - deltaCityPop);
        }
      }
    }
    z *= sm;
    z -= getFire();
    z -= engine.getBudget().getCityTax();

    int tm =
        engine.getCensus().get(CensusCounter.UNPOWERED_ZONE)
            + engine.getCensus().get(CensusCounter.POWERED_ZONE);
    sm = tm == 0 ? 1.0 : (double) engine.getCensus().get(CensusCounter.POWERED_ZONE) / tm;
    z *= sm;

    z = clamp(z);

    cityScore = (int) Math.round((cityScore + z) / 2.0);
    deltaCityScore = cityScore - oldCityScore;
  }

  private void doVotes() {
    cityYes = cityNo = 0;
    for (int i = 0; i < 100; i++) {
      if (random.nextInt(1001) < cityScore) {
        cityYes++;
      } else {
        cityNo++;
      }
    }
  }
}

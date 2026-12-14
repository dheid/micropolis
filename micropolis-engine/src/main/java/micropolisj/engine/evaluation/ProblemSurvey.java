// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.evaluation;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.random.RandomGenerator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.CensusCounter;
import micropolisj.engine.Micropolis;

/** Asks the citizens which problems of the city bother them most. */
@RequiredArgsConstructor
final class ProblemSurvey {
  private static final CityProblem[] NO_CITY_PROBLEMS = new CityProblem[0];
  private static final int MAX_ATTEMPTS = 600;
  private static final int MAX_VOTES = 100;
  private static final int VOTE_RANGE = 301;
  private static final int REPORTED_PROBLEMS = 4;
  private static final int MAX_SEVERITY = 255;

  private final Micropolis engine;

  private final RandomGenerator random;

  /** Score for various problems. */
  private final Map<CityProblem, Integer> problemTable = new EnumMap<>(CityProblem.class);

  /** The top problems, at most four. */
  @Getter private CityProblem[] problemOrder = NO_CITY_PROBLEMS;

  @Getter private Map<CityProblem, Integer> problemVotes = new EnumMap<>(CityProblem.class);

  /** How bad each problem was at the last survey. */
  Map<CityProblem, Integer> severities() {
    return Collections.unmodifiableMap(problemTable);
  }

  /** The sum of how bad all problems were at the last survey. */
  int totalSeverity() {
    int sum = 0;
    for (int severity : problemTable.values()) {
      sum += severity;
    }
    return sum;
  }

  /** Forgets the problems, as an empty city has none. */
  void clear() {
    problemVotes.clear();
    problemOrder = NO_CITY_PROBLEMS;
  }

  void conduct() {
    problemTable.clear();
    problemTable.put(CityProblem.CRIME, engine.getCrimeAverage());
    problemTable.put(CityProblem.POLLUTION, engine.getPollutionAverage());
    problemTable.put(CityProblem.HOUSING, (int) Math.round(engine.getLandValueAverage() * 0.7));
    problemTable.put(CityProblem.TAXES, engine.getBudget().getCityTax() * 10);
    problemTable.put(CityProblem.TRAFFIC, engine.getTrafficAverage());
    problemTable.put(CityProblem.UNEMPLOYMENT, getUnemployment());
    problemTable.put(CityProblem.FIRE, fireSeverity(engine));

    problemVotes = voteProblems();

    CityProblem[] probOrder = CityProblem.values();
    Arrays.sort(probOrder, (a, b) -> Integer.compare(votesFor(b), votesFor(a)));

    int c = 0;
    while (c < probOrder.length && votesFor(probOrder[c]) != 0 && c < REPORTED_PROBLEMS) {
      c++;
    }

    problemOrder = Arrays.copyOf(probOrder, c);
  }

  static int fireSeverity(Micropolis engine) {
    return Math.min(MAX_SEVERITY, engine.getCensus().get(CensusCounter.FIRE) * 5);
  }

  private int votesFor(CityProblem problem) {
    return problemVotes.getOrDefault(problem, 0);
  }

  private Map<CityProblem, Integer> voteProblems() {
    CityProblem[] pp = CityProblem.values();
    int[] votes = new int[pp.length];

    int countVotes = 0;
    for (int i = 0; i < MAX_ATTEMPTS; i++) {
      if (random.nextInt(VOTE_RANGE) < problemTable.getOrDefault(pp[i % pp.length], 0)) {
        votes[i % pp.length]++;
        countVotes++;
        if (countVotes >= MAX_VOTES) {
          break;
        }
      }
    }

    Map<CityProblem, Integer> rv = new EnumMap<>(CityProblem.class);
    for (int i = 0; i < pp.length; i++) {
      rv.put(pp[i], votes[i]);
    }
    return rv;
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
    return Math.min(MAX_SEVERITY, (int) Math.floor((r - 1.0) * MAX_SEVERITY));
  }
}

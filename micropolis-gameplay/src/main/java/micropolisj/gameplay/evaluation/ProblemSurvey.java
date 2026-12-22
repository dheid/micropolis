// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.evaluation;

import static com.google.common.base.Preconditions.checkState;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.random.RandomGenerator;
import lombok.Getter;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.census.Unemployment;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import micropolisj.gameplay.view.CityAverages;

/** Asks the citizens which problems of the city bother them most. */
final class ProblemSurvey implements Checkpointed {
  private static final CityProblem[] NO_CITY_PROBLEMS = new CityProblem[0];
  private static final int MAX_ATTEMPTS = 600;
  private static final int MAX_VOTES = 100;
  private static final int VOTE_RANGE = 301;
  private static final int REPORTED_PROBLEMS = 4;
  private static final int MAX_SEVERITY = 255;

  /** Score for various problems. */
  private final Map<CityProblem, Integer> problemTable = new EnumMap<>(CityProblem.class);

  /** The top problems, at most four. */
  @Getter private CityProblem[] problemOrder = NO_CITY_PROBLEMS;

  @Getter private Map<CityProblem, Integer> problemVotes = new EnumMap<>(CityProblem.class);

  /** The votes of the survey before the latest one; empty while there was none. */
  private final Map<CityProblem, Integer> earlierVotes = new EnumMap<>(CityProblem.class);

  Map<CityProblem, Integer> getProblemVoteChanges() {
    Map<CityProblem, Integer> changes = new EnumMap<>(CityProblem.class);
    if (!earlierVotes.isEmpty()) {
      for (CityProblem problem : CityProblem.values()) {
        changes.put(problem, votesFor(problem) - earlierVotes.getOrDefault(problem, 0));
      }
    }
    return Collections.unmodifiableMap(changes);
  }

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
    earlierVotes.clear();
    problemOrder = NO_CITY_PROBLEMS;
  }

  /** Rates the problems of the city and lets the citizens vote on them, by the given chance. */
  void conduct(CityReadings city, RandomGenerator random) {
    problemTable.clear();
    CityAverages averages = city.averages();
    problemTable.put(CityProblem.CRIME, averages.getCrimeAverage());
    problemTable.put(CityProblem.POLLUTION, PollutionSeverity.severityOf(city));
    problemTable.put(CityProblem.HOUSING, HousingSeverity.severityOf(city));
    problemTable.put(CityProblem.TAXES, TaxSeverity.severityOf(city));
    problemTable.put(CityProblem.TRAFFIC, averages.getTrafficAverage());
    problemTable.put(CityProblem.UNEMPLOYMENT, Unemployment.rating(city.census()));
    problemTable.put(CityProblem.FIRE, fireSeverity(city.census()));

    earlierVotes.clear();
    earlierVotes.putAll(problemVotes);
    problemVotes =
        city.rules().test(CityRule.EXACT_SURVEYS)
            ? ExactVotes.shares(problemTable)
            : voteProblems(random);

    CityProblem[] probOrder = CityProblem.values();
    Arrays.sort(probOrder, (a, b) -> Integer.compare(votesFor(b), votesFor(a)));

    int c = 0;
    while (c < probOrder.length && votesFor(probOrder[c]) != 0 && c < REPORTED_PROBLEMS) {
      c++;
    }

    problemOrder = Arrays.copyOf(probOrder, c);
  }

  static int fireSeverity(CensusView census) {
    return Math.min(MAX_SEVERITY, census.get(CensusCounter.FIRE) * 5);
  }

  private int votesFor(CityProblem problem) {
    return problemVotes.getOrDefault(problem, 0);
  }

  private Map<CityProblem, Integer> voteProblems(RandomGenerator random) {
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

  @Override
  public void sync(StateCursor state) {
    int length = state.syncCount(problemOrder.length);
    checkState(length <= CityProblem.values().length, "%s problems", length);
    CityProblem[] order = Arrays.copyOf(problemOrder, length);
    for (int i = 0; i < order.length; i++) {
      CityProblem problem = state.sync(order[i], CityProblem.class);
      checkState(problem != null, "a place of the order is empty");
      order[i] = problem;
    }
    problemOrder = order;
    syncVotes(problemTable, state);
    syncVotes(problemVotes, state);
    state.since(
        StateLayout.EARLIER_VOTES, cursor -> syncVotes(earlierVotes, cursor), earlierVotes::clear);
  }

  private static void syncVotes(Map<CityProblem, Integer> votes, StateCursor state) {
    for (CityProblem problem : CityProblem.values()) {
      Integer count = votes.get(problem);
      if (state.sync(count != null)) {
        votes.put(problem, state.sync(count != null ? count : 0));
      } else {
        votes.remove(problem);
      }
    }
  }
}

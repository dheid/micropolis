// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.evaluation;

import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;
import lombok.Getter;
import lombok.Setter;
import micropolisj.engine.CensusCounter;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;

/**
 * Contains the code for performing a city evaluation. It also holds the {@link ScenarioRun} of the
 * city, because a scenario judges the city by the same numbers at its deadline.
 */
public final class CityEval {
  /** The score of a city that has not been judged yet. */
  private static final int NEUTRAL_SCORE = 500;

  /** Population above which a village becomes a town, city, capital, metropolis, megalopolis. */
  private static final int[] CLASS_LIMITS = {2000, 10_000, 50_000, 100_000, 500_000};

  private static final int VOTERS = 100;
  private static final int APPROVAL_RANGE = 1001;

  private final Micropolis engine;

  private final RandomGenerator random;

  private final ProblemSurvey survey;

  /** The scenario the city plays, if any, with its event and its deadline. */
  @Getter private final ScenarioRun scenario;

  private final ProblemProgress progress = new ProblemProgress();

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

  public CityEval(Micropolis engine) {
    this.engine = engine;
    random = engine.getRandom();

    assert random != null;
    survey = new ProblemSurvey(engine, random);
    scenario = new ScenarioRun(engine);
  }

  /** City's top 4 (or fewer) problems as reported by citizens. */
  public CityProblem[] getProblemOrder() {
    return survey.getProblemOrder();
  }

  /** Number of votes given for the various problems identified by getProblemOrder(). */
  public Map<CityProblem, Integer> getProblemVotes() {
    return survey.getProblemVotes();
  }

  /** Forgets what was a problem before, so that the next city earns no praise for old work. */
  public void forgetProgress() {
    progress.forget();
  }

  /** Perform an evaluation. */
  public void cityEvaluation() {
    List<MicropolisMessage> praise = List.of();
    if (engine.getTotalPop() == 0) {
      evalInit();
    } else {
      calculateAssValue();
      doPopNum();
      survey.conduct();
      praise =
          progress.judge(
              List.of(survey.getProblemOrder()), survey.severities(), CityServices.capture(engine));
      calculateScore();
      doVotes();
    }
    engine.getCityEvents().evaluationChanged();
    praise.forEach(message -> engine.getCityEvents().cityMessage(message, null));
  }

  /** Evaluate an empty city. */
  private void evalInit() {
    cityYes = 0;
    cityNo = 0;
    cityAssValue = 0;
    cityClass = 0;
    cityScore = NEUTRAL_SCORE;
    deltaCityScore = 0;
    survey.clear();
    progress.forget();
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

    cityClass = classOf(cityPop);
  }

  private static int classOf(int population) {
    int reached = 0;
    while (reached < CLASS_LIMITS.length && population > CLASS_LIMITS[reached]) {
      reached++;
    }
    return reached;
  }

  private void calculateScore() {
    int oldCityScore = cityScore;
    double z = ScoreAssessment.assess(engine, survey, cityPop, deltaCityPop);
    cityScore = (int) Math.round((cityScore + z) / 2.0);
    deltaCityScore = cityScore - oldCityScore;
  }

  private void doVotes() {
    cityYes = 0;
    cityNo = 0;
    for (int i = 0; i < VOTERS; i++) {
      if (random.nextInt(APPROVAL_RANGE) < cityScore) {
        cityYes++;
      } else {
        cityNo++;
      }
    }
  }
}

// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.evaluation;

import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.scenario.CityStanding;
import micropolisj.gameplay.view.CityAverages;

/**
 * Contains the code for performing a city evaluation. It also holds the {@link ScenarioRun} of the
 * city, because a scenario judges the city by the same numbers at its deadline.
 */
@RequiredArgsConstructor
public final class CityEval implements EvaluationView {
  /** The score of a city that has not been judged yet. */
  private static final int NEUTRAL_SCORE = 500;

  /** Population above which a village becomes a town, city, capital, metropolis, megalopolis. */
  private static final int[] CLASS_LIMITS = {2000, 10_000, 50_000, 100_000, 500_000};

  private static final int VOTERS = 100;
  private static final int APPROVAL_RANGE = 1001;

  /** The parts of the city the numbers are read from. */
  private final CityReadings city;

  /** The scenario the city plays, if any, with its event and its deadline. */
  @Getter private final ScenarioRun scenario;

  /** Where the evaluation tells about a new result and about progress. */
  private final CityEvents events;

  /** Decides the votes of the citizens. */
  private final RandomGenerator random;

  private final ProblemSurvey survey = new ProblemSurvey();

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

  /** City's top 4 (or fewer) problems as reported by citizens. */
  @Override
  public CityProblem[] getProblemOrder() {
    return survey.getProblemOrder();
  }

  /** Number of votes given for the various problems identified by getProblemOrder(). */
  @Override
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
    if (city.demand().getTotalPopulation() == 0) {
      evalInit();
    } else {
      calculateAssValue();
      doPopNum();
      survey.conduct(city, random);
      praise =
          progress.judge(
              List.of(survey.getProblemOrder()), survey.severities(), CityServices.capture(city));
      calculateScore();
      doVotes();
    }
    events.evaluationChanged();
    praise.forEach(message -> events.cityMessage(message, null));
  }

  /**
   * Counts one week down towards the deadline of the scenario and judges the city by the numbers of
   * this evaluation once it is reached. Called once a week, after the evaluation of the same week.
   */
  public void countDownToJudgement() {
    scenario.countDownToJudgement(this::standing);
  }

  /** The numbers the goal of a scenario is judged by. */
  private CityStanding standing() {
    CityAverages averages = city.averages();
    return new CityStanding(
        cityClass, cityScore, averages.getTrafficAverage(), averages.getCrimeAverage());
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
    CensusView census = city.census();
    int z = 0;
    z += census.get(CensusCounter.ROAD) * 5;
    z += census.get(CensusCounter.RAIL) * 10;
    z += census.get(CensusCounter.POLICE_STATION) * 1000;
    z += census.get(CensusCounter.FIRE_STATION) * 1000;
    z += census.get(CensusCounter.HOSPITAL) * 400;
    z += census.get(CensusCounter.STADIUM) * 3000;
    z += census.get(CensusCounter.SEAPORT) * 5000;
    z += census.get(CensusCounter.AIRPORT) * 10_000;
    z += census.get(CensusCounter.COAL_PLANT) * 3000;
    z += census.get(CensusCounter.NUCLEAR_PLANT) * 6000;
    cityAssValue = z * 1000;
  }

  private void doPopNum() {
    int oldCityPop = cityPop;
    cityPop = city.cityPopulation().getAsInt();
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
    double z = ScoreAssessment.assess(city, survey, cityPop, deltaCityPop);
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

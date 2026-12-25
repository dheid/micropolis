// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.evaluation;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.scenario.CityStanding;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import micropolisj.gameplay.view.CityAverages;

/**
 * Contains the code for performing a city evaluation. It also holds the {@link ScenarioRun} of the
 * city, because a scenario judges the city by the same numbers at its deadline.
 */
@RequiredArgsConstructor
public final class CityEval implements EvaluationView, Checkpointed {
  /** The score of a city that has not been judged yet. */
  private static final int NEUTRAL_SCORE = 500;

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

  /** What besides the problems cost the score the most points. */
  @Getter private ScoreLoss greatestLoss = ScoreLoss.NONE;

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

  @Override
  public Map<CityProblem, Integer> getProblemVoteChanges() {
    return survey.getProblemVoteChanges();
  }

  /**
   * Forgets what was a problem before, so that the next city earns no praise for old work and shows
   * no change of the votes against the city before it.
   */
  public void forgetProgress() {
    progress.forget();
    survey.clear();
    greatestLoss = ScoreLoss.NONE;
  }

  /** Perform an evaluation. */
  public void cityEvaluation() {
    List<MicropolisMessage> praise = List.of();
    if (city.demand().getTotalPopulation() == 0) {
      evalInit();
    } else {
      cityAssValue = AssessedValue.assess(city.census());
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
   * Shows the numbers of a city that was just loaded, so that the evaluation does not read zeros
   * until the first week. The survey of the problems stays empty, and the approval is the expected
   * share of the score instead of a vote, so that the random numbers of the simulation stay as they
   * are.
   */
  public void showLoadedCity() {
    cityPop = city.cityPopulation().getAsInt();
    deltaCityPop = 0;
    deltaCityScore = 0;
    cityAssValue = 0;
    if (cityPop > 0) {
      cityAssValue = AssessedValue.assess(city.census());
    }
    cityYes = Approval.expectedYes(cityScore);
    cityNo = Approval.VOTERS - cityYes;
    events.evaluationChanged();
  }

  /**
   * Counts one week down towards the deadline of the scenario and judges the city by the numbers of
   * this evaluation once it is reached. Called once a week, after the evaluation of the same week.
   */
  public void countDownToJudgement() {
    scenario.countDownToJudgement(this::standing);
  }

  /** The averages of the last map scan, which the evaluation reads. */
  public CityAverages getAverages() {
    return city.averages();
  }

  /** The numbers the goal of a scenario is judged by, as they stand today. */
  public CityStanding standing() {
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
    greatestLoss = ScoreLoss.NONE;
    progress.forget();
  }

  private void doPopNum() {
    int oldCityPop = cityPop;
    cityPop = city.cityPopulation().getAsInt();
    deltaCityPop = cityPop - oldCityPop;

    cityClass = SizeClass.forPopulation(cityPop);
  }

  private void calculateScore() {
    int oldCityScore = cityScore;
    ScoreResult result = ScoreAssessment.assess(city, survey, cityPop, deltaCityPop);
    greatestLoss = result.greatestLoss();
    cityScore = (int) Math.round((cityScore + result.score()) / 2.0);
    deltaCityScore = cityScore - oldCityScore;
  }

  private void doVotes() {
    cityYes = Approval.yesVotes(cityScore, city.rules(), random);
    cityNo = Approval.VOTERS - cityYes;
  }

  @Override
  public void sync(StateCursor state) {
    cityYes = state.sync(cityYes);
    cityNo = state.sync(cityNo);
    cityAssValue = state.sync(cityAssValue);
    cityScore = state.sync(cityScore);
    deltaCityScore = state.sync(deltaCityScore);
    cityPop = state.sync(cityPop);
    deltaCityPop = state.sync(deltaCityPop);
    cityClass = state.sync(cityClass);
    survey.sync(state);
    progress.sync(state);
    state.since(
        StateLayout.GREATEST_LOSS,
        cursor -> greatestLoss = checkNotNull(cursor.sync(greatestLoss, ScoreLoss.class)),
        () -> greatestLoss = ScoreLoss.NONE);
  }
}

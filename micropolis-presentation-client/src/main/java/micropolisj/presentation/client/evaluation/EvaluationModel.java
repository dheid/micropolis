// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.evaluation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.HousingWording;
import micropolisj.presentation.client.text.LocalizedBundle;
import micropolisj.presentation.client.text.LocalizedNumbers;

/**
 * What the evaluation shows: the public opinion, the problems the citizens name and the statistics
 * as formatted texts, read from the latest evaluation on every call. A front end only renders it.
 */
@RequiredArgsConstructor
public final class EvaluationModel {
  private static final ResourceBundle CITY_STRINGS = new LocalizedBundle("strings.CityStrings");
  private static final double PERCENT_SCALE = 0.01;

  private final EvaluationView evaluation;
  private final IntSupplier gameLevel;
  private final TripShare trips;

  /** The words for the housing problem, which the other views of the city share. */
  @Getter private final HousingWording housingWording;

  private final ProblemChanges changes;
  private final ScoreLossLine scoreLoss;

  /** An evaluation without the changes of its problems, as the classic mode shows it. */
  public EvaluationModel(
      EvaluationView evaluation,
      IntSupplier gameLevel,
      TripShare trips,
      HousingWording housingWording) {
    this(
        evaluation,
        gameLevel,
        trips,
        housingWording,
        ProblemChanges.hidden(),
        ScoreLossLine.hidden());
  }

  /** An evaluation that calls the housing problem a matter of costs. */
  public EvaluationModel(EvaluationView evaluation, IntSupplier gameLevel, TripShare trips) {
    this(evaluation, gameLevel, trips, HousingWording.costs());
  }

  /** An evaluation without the share of the trips, as the classic mode shows it. */
  public EvaluationModel(EvaluationView evaluation, IntSupplier gameLevel) {
    this(evaluation, gameLevel, new TripShare(new NoTrips(), () -> false));
  }

  /**
   * The evaluation of a city with its game level and, in the modern mode, the share of trips; the
   * settings are asked each time, because the player replaces them.
   */
  public static EvaluationModel create(
      EvaluationView evaluation, CitySettings settings, CensusView census) {
    BooleanSupplier modern = () -> settings.getOptions().mode() == GameMode.MODERN;
    TripShare trips = new TripShare(census.getTrips(), modern);
    return new EvaluationModel(
        evaluation,
        () -> settings.getOptions().gameLevel(),
        trips,
        HousingWording.forCity(() -> settings),
        new ProblemChanges(modern),
        new ScoreLossLine(modern));
  }

  /** Whether any citizen voted on the mayor yet; a new city has no opinion. */
  public boolean hasOpinion() {
    return evaluation.getCityYes() + evaluation.getCityNo() > 0;
  }

  public String getYesText() {
    return percent(evaluation.getCityYes());
  }

  /** The share of the citizens who think the mayor does a good job, in percent. */
  public int getYesShare() {
    return evaluation.getCityYes();
  }

  public String getNoText() {
    return percent(evaluation.getCityNo());
  }

  /** The problems that got votes, most voted first. */
  public List<ProblemRow> getProblems() {
    List<ProblemRow> rows = new ArrayList<>();
    for (CityProblem problem : evaluation.getProblemOrder()) {
      int votes = evaluation.getProblemVotes().getOrDefault(problem, 0);
      if (votes > 0) {
        rows.add(
            new ProblemRow(
                CITY_STRINGS.getString(housingWording.keyFor("problem." + problem.name())),
                percent(votes),
                votes,
                changes.forProblem(evaluation.getProblemVoteChanges(), problem)));
      }
    }
    return rows;
  }

  /** What helps against the problem named most, if the evaluation has a hint for it. */
  public Optional<String> getHint() {
    return HousingHint.hintFor(evaluation, housingWording);
  }

  public String getPopulationText() {
    return number(evaluation.getCityPop());
  }

  public String getMigrationText() {
    return GameFormats.perYear(evaluation.getDeltaCityPop());
  }

  public String getAssessedValueText() {
    return GameFormats.funds(evaluation.getCityAssValue());
  }

  /** The category of the city as a number, from 0 (village) on. */
  public int getCityClass() {
    return evaluation.getCityClass();
  }

  public String getCityClassText() {
    return CITY_STRINGS.getString("class." + getCityClass());
  }

  public String getGameLevelText() {
    return CITY_STRINGS.getString("level." + gameLevel.getAsInt());
  }

  public String getScoreText() {
    return number(evaluation.getCityScore());
  }

  /** The annual change of the score, a rise marked with a plus sign. */
  public String getScoreChangeText() {
    int change = evaluation.getDeltaCityScore();
    return change > 0 ? "+" + number(change) : number(change);
  }

  /** The share of the trips that arrive; empty in the classic mode and while none is known. */
  public Optional<String> getTripsText() {
    return trips.getText();
  }

  /** The change of that share against the evaluation before, in percentage points. */
  public Optional<String> getTripsChangeText() {
    return trips.getChangeText();
  }

  /** What else costs the most points; empty in the classic mode and without such a loss. */
  public Optional<String> getScoreLossText() {
    return scoreLoss.getText(evaluation.getGreatestLoss());
  }

  private static String percent(int whole) {
    return LocalizedNumbers.percent(PERCENT_SCALE * whole);
  }

  private static String number(int value) {
    return LocalizedNumbers.number(value);
  }
}

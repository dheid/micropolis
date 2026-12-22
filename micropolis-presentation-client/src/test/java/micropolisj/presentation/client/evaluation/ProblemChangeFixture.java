// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.evaluation;

import java.util.function.BooleanSupplier;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.presentation.client.text.HousingWording;

/** The change of the crime problem as the evaluation hands it to the front end. */
final class ProblemChangeFixture {
  private final FakeEvaluation evaluation = new FakeEvaluation();

  ProblemChange change(int points) {
    evaluation.changeBy(CityProblem.CRIME, points);
    return change(() -> true);
  }

  ProblemChange change(BooleanSupplier modern) {
    evaluation.rank(CityProblem.CRIME, 30);
    EvaluationModel model =
        new EvaluationModel(
            evaluation,
            () -> 0,
            new TripShare(new NoTrips(), () -> false),
            HousingWording.costs(),
            new ProblemChanges(modern),
            ScoreLossLine.hidden());
    return model.getProblems().get(0).change();
  }

  /** The fake behind the model, for a change that the modern mode would not show. */
  void remember(int points) {
    evaluation.changeBy(CityProblem.CRIME, points);
  }
}

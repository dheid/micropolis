// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.evaluation;

import java.util.Map;
import java.util.function.BooleanSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.evaluation.CityProblem;

/** The changes of the problems, which only the evaluation of the modern mode shows (#1295). */
@RequiredArgsConstructor
public final class ProblemChanges {
  private final BooleanSupplier modern;

  /** No changes, as the classic mode shows the problems. */
  public static ProblemChanges hidden() {
    return new ProblemChanges(() -> false);
  }

  /** The change of {@code problem}, taken from {@code changes} in percentage points. */
  ProblemChange forProblem(Map<CityProblem, Integer> changes, CityProblem problem) {
    Integer points = changes.get(problem);
    return modern.getAsBoolean() && points != null
        ? ProblemChange.forPoints(points)
        : ProblemChange.UNKNOWN;
  }
}

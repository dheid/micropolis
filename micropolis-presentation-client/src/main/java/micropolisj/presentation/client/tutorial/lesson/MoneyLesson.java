// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial.lesson;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.tutorial.Lesson;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.PlayerAction;
import micropolisj.presentation.client.tutorial.PreparedLesson;
import micropolisj.presentation.client.tutorial.Recovery;
import micropolisj.presentation.client.tutorial.StepCondition;

/**
 * The lesson about money, in a town whose costs are higher than its taxes: taxes, the funds of the
 * departments and a loan.
 */
public final class MoneyLesson {
  /** Names the lesson, for example to remember that it was finished. */
  public static final String KEY = "tutorial.money";

  private static final Recovery SHORT_OF_MONEY =
      new Recovery(city -> city.accounts().debt() > city.funds(), KEY + ".recovery.short");

  private static final Lesson LESSON =
      new Lesson(
          KEY,
          List.of(
              step("budget", city -> city.hasDone(PlayerAction.OPENED_BUDGET)),
              step("balance", city -> city.accounts().yearlyBalance() >= 0),
              step(
                  "year",
                  city -> city.accounts().yearlyBalance() >= 0 && city.accounts().cashFlow() >= 0),
              step("borrow", city -> city.accounts().debt() > 0),
              step("repay", city -> city.accounts().debt() == 0, SHORT_OF_MONEY),
              step("evaluation", city -> city.hasDone(PlayerAction.OPENED_EVALUATION))));

  private static final LessonCityFile CITY = new LessonCityFile("money");

  /** The lesson with its city. */
  public static final PreparedLesson PREPARED =
      new PreparedLesson(LESSON, CITY::load, () -> new CityLocation(56, 49));

  private MoneyLesson() {}

  private static LessonStep step(String name, StepCondition completion, Recovery... recoveries) {
    return new LessonStep(KEY + "." + name, null, completion, List.of(recoveries));
  }
}

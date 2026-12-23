// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial.lesson;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tutorial.Lesson;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.PlayerAction;
import micropolisj.presentation.client.tutorial.PreparedLesson;
import micropolisj.presentation.client.tutorial.Recovery;
import micropolisj.presentation.client.tutorial.StepCondition;

/**
 * The lesson about safety, in a town with crime whose police and fire stations are far from the
 * homes and short of funds.
 */
public final class SafetyLesson {
  /** Names the lesson, for example to remember that it was finished. */
  public static final String KEY = "tutorial.safety";

  private static final String RECOVERY = KEY + ".recovery.";

  private static final Lesson LESSON =
      new Lesson(
          KEY,
          List.of(
              step("crime_map", city -> city.hasDone(PlayerAction.SHOWED_CRIME_MAP)),
              new LessonStep(
                  KEY + ".query",
                  MicropolisTool.QUERY,
                  city -> city.hasDone(PlayerAction.ASKED_ABOUT_ZONE),
                  List.of()),
              step(
                  "police",
                  SafetyConditions.policeStoppedTheCrime(),
                  new Recovery(
                      SafetyConditions.policeStationWithoutPower(), RECOVERY + "police_no_power")),
              step("fire_map", city -> city.hasDone(PlayerAction.SHOWED_FIRE_MAP)),
              step(
                  "fire",
                  SafetyConditions.everyHomeCoveredAgainstFire(),
                  new Recovery(
                      SafetyConditions.fireStationWithoutPower(), RECOVERY + "fire_no_power")),
              step("evaluation", city -> city.hasDone(PlayerAction.OPENED_EVALUATION))));

  private static final LessonCityFile CITY = new LessonCityFile("safety");

  /** The lesson with its city. */
  public static final PreparedLesson PREPARED =
      new PreparedLesson(LESSON, CITY::load, () -> new CityLocation(56, 49));

  private SafetyLesson() {}

  private static LessonStep step(String name, StepCondition completion, Recovery... recoveries) {
    return new LessonStep(KEY + "." + name, null, completion, List.of(recoveries));
  }
}

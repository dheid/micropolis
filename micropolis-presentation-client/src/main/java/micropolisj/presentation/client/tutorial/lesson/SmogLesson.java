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
 * The lesson about pollution and traffic, in a town with coal plants beside its homes and one road
 * to its industry.
 */
public final class SmogLesson {
  /** Names the lesson, for example to remember that it was finished. */
  public static final String KEY = "tutorial.smog";

  private static final String RECOVERY = KEY + ".recovery.";

  private static final Lesson LESSON =
      new Lesson(
          KEY,
          List.of(
              step("pollution_map", city -> city.hasDone(PlayerAction.SHOWED_POLLUTION_MAP)),
              new LessonStep(
                  KEY + ".query",
                  MicropolisTool.QUERY,
                  city -> city.hasDone(PlayerAction.ASKED_ABOUT_ZONE),
                  List.of()),
              step("clean_power", AirConditions.powerWithoutSmokeAtHomes()),
              step(
                  "remove_coal",
                  AirConditions.cleanAirAtPoweredHomes(),
                  new Recovery(AirConditions.homesWithoutPower(), RECOVERY + "no_power")),
              step("traffic_map", city -> city.hasDone(PlayerAction.SHOWED_TRAFFIC_MAP)),
              step(
                  "relieve",
                  TrafficConditions.relieved(),
                  new Recovery(
                      TrafficConditions.stationWithoutPower(), RECOVERY + "station_no_power"),
                  new Recovery(TrafficConditions.roadGone(), RECOVERY + "road_gone")),
              step("evaluation", city -> city.hasDone(PlayerAction.OPENED_EVALUATION))));

  private static final LessonCityFile CITY = new LessonCityFile("smog");

  /** The lesson with its city. */
  public static final PreparedLesson PREPARED =
      new PreparedLesson(LESSON, CITY::load, () -> new CityLocation(54, 49));

  private SmogLesson() {}

  private static LessonStep step(String name, StepCondition completion, Recovery... recoveries) {
    return new LessonStep(KEY + "." + name, null, completion, List.of(recoveries));
  }
}

package micropolisj.presentation.client.tutorial.lesson;

import static micropolisj.foundation.map.ZoneType.COMMERCIAL;
import static micropolisj.foundation.map.ZoneType.INDUSTRIAL;
import static micropolisj.foundation.map.ZoneType.RESIDENTIAL;

import java.util.List;
import java.util.stream.Stream;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tutorial.Lesson;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.PlayerAction;
import micropolisj.presentation.client.tutorial.Recovery;
import micropolisj.presentation.client.tutorial.StepCondition;
import org.jspecify.annotations.Nullable;

/**
 * The first lesson, about ten minutes: look around, supply power, zone homes, shops and industry on
 * one road, watch the town grow and find the query tool, the budget and the evaluation. It is
 * played in {@link GettingStartedCity}.
 */
public final class GettingStartedLesson {
  /** Names the lesson, for example to remember that it was finished. */
  public static final String KEY = "tutorial.getting_started";

  private static final String RECOVERY = KEY + ".recovery.";

  /** The people that live in the town once it has grown: a few houses, in two minutes or so. */
  private static final int GOAL = 100;

  private static final StepCondition NO_HOMES_LEFT = CityConditions.zone(RESIDENTIAL).negate();

  private static final Recovery NO_PLANT =
      new Recovery(CityConditions.powerPlant().negate(), RECOVERY + "no_plant");
  private static final Recovery NO_HOMES = new Recovery(NO_HOMES_LEFT, RECOVERY + "no_homes");
  private static final Recovery NO_POWER =
      new Recovery(CityConditions.poweredZone(RESIDENTIAL).negate(), RECOVERY + "no_power");
  private static final Recovery NO_ROAD =
      new Recovery(CityConditions.connectedZone(RESIDENTIAL).negate(), RECOVERY + "no_road");

  private static final Recovery SHOPS_APART =
      new Recovery(
          city ->
              CityConditions.zone(COMMERCIAL).holds(city)
                  && !ZoneLinks.sideBySide(COMMERCIAL, RESIDENTIAL).holds(city),
          RECOVERY + "shops_apart");
  private static final Recovery SHOPS_NO_ROAD =
      new Recovery(
          city ->
              ZoneLinks.sideBySide(COMMERCIAL, RESIDENTIAL).holds(city)
                  && !ZoneLinks.joinedByRoad(COMMERCIAL, RESIDENTIAL).holds(city),
          RECOVERY + "shops_no_road");
  // shops that touch the homes get no power only if the plants supply too little
  private static final Recovery SHOPS_NO_POWER =
      new Recovery(
          city ->
              ZoneLinks.sideBySide(COMMERCIAL, RESIDENTIAL).holds(city)
                  && !CityConditions.poweredZone(COMMERCIAL).holds(city),
          RECOVERY + "shops_no_power");
  private static final Recovery INDUSTRY_NO_POWER =
      new Recovery(
          city ->
              CityConditions.zone(INDUSTRIAL).holds(city)
                  && !CityConditions.poweredZone(INDUSTRIAL).holds(city),
          RECOVERY + "industry_no_power");
  private static final Recovery INDUSTRY_NO_ROAD =
      new Recovery(
          city ->
              CityConditions.zone(INDUSTRIAL).holds(city)
                  && !ZoneLinks.joinedByRoad(INDUSTRIAL, RESIDENTIAL).holds(city),
          RECOVERY + "industry_no_road");
  private static final Recovery NO_JOBS =
      new Recovery(
          city ->
              !ZoneLinks.joinedByRoad(COMMERCIAL, RESIDENTIAL).holds(city)
                  && !ZoneLinks.joinedByRoad(INDUSTRIAL, RESIDENTIAL).holds(city),
          RECOVERY + "no_jobs");
  private static final Recovery NO_ZONE =
      new Recovery(
          city ->
              NO_HOMES_LEFT.holds(city)
                  && !CityConditions.zone(COMMERCIAL).holds(city)
                  && !CityConditions.zone(INDUSTRIAL).holds(city),
          RECOVERY + "no_homes");

  /** The steps in the order the player takes them, each with what can go wrong meanwhile. */
  public static final Lesson LESSON =
      new Lesson(
          KEY,
          List.of(
              step("move", null, city -> city.hasDone(PlayerAction.MOVED_MAP), List.of()),
              step("zoom", null, city -> city.hasDone(PlayerAction.ZOOMED_MAP), List.of()),
              step(
                  "plant",
                  MicropolisTool.POWERPLANT,
                  CityConditions.powerPlant(),
                  List.of(
                      outOfMoney(
                          MicropolisTool.POWERPLANT,
                          MicropolisTool.NUCLEAR,
                          MicropolisTool.WIND,
                          MicropolisTool.SOLAR))),
              step(
                  "homes",
                  MicropolisTool.RESIDENTIAL,
                  CityConditions.zone(RESIDENTIAL),
                  List.of(NO_PLANT, outOfMoney(MicropolisTool.RESIDENTIAL))),
              step(
                  "power",
                  MicropolisTool.WIRE,
                  CityConditions.poweredZone(RESIDENTIAL),
                  List.of(NO_PLANT, NO_HOMES, outOfMoney(MicropolisTool.WIRE))),
              step(
                  "road",
                  MicropolisTool.ROADS,
                  CityConditions.connectedZone(RESIDENTIAL),
                  List.of(NO_PLANT, NO_HOMES, NO_POWER, outOfMoney(MicropolisTool.ROADS))),
              step(
                  "shops",
                  MicropolisTool.COMMERCIAL,
                  ZoneLinks.suppliedBeside(COMMERCIAL, RESIDENTIAL),
                  List.of(
                      NO_PLANT,
                      NO_HOMES,
                      NO_POWER,
                      NO_ROAD,
                      SHOPS_NO_ROAD,
                      SHOPS_NO_POWER,
                      outOfMoney(MicropolisTool.COMMERCIAL),
                      SHOPS_APART)),
              step(
                  "industry",
                  MicropolisTool.INDUSTRIAL,
                  ZoneLinks.suppliedOnTheRoadTo(INDUSTRIAL, RESIDENTIAL),
                  List.of(
                      NO_PLANT,
                      NO_HOMES,
                      NO_POWER,
                      NO_ROAD,
                      INDUSTRY_NO_POWER,
                      INDUSTRY_NO_ROAD,
                      outOfMoney(MicropolisTool.INDUSTRIAL))),
              step(
                  "grow",
                  null,
                  city -> city.population() >= GOAL,
                  List.of(NO_PLANT, NO_HOMES, NO_POWER, NO_ROAD, NO_JOBS)),
              step(
                  "query",
                  MicropolisTool.QUERY,
                  city -> city.hasDone(PlayerAction.ASKED_ABOUT_ZONE),
                  List.of(NO_ZONE)),
              step("budget", null, city -> city.hasDone(PlayerAction.OPENED_BUDGET), List.of()),
              step(
                  "evaluation",
                  null,
                  city -> city.hasDone(PlayerAction.OPENED_EVALUATION),
                  List.of())));

  private GettingStartedLesson() {}

  private static LessonStep step(
      String name,
      @Nullable MicropolisTool tool,
      StepCondition completion,
      List<Recovery> recoveries) {
    return new LessonStep(KEY + "." + name, tool, completion, recoveries);
  }

  /** The money for each of the tools that do the step is missing; a loan or a restart helps. */
  private static Recovery outOfMoney(MicropolisTool... tools) {
    return new Recovery(
        city -> Stream.of(tools).allMatch(tool -> city.funds() < city.costOf(tool)),
        RECOVERY + "no_money");
  }
}

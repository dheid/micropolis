package micropolisj.presentation.client.tutorial;

import java.util.List;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tutorial.lesson.CityConditions;

/** A lesson about the first homes of a city, with every kind of condition. */
public final class SampleLesson {
  public static final String NO_PLANT = "sample.recovery.no_plant";
  public static final String NO_MONEY = "sample.recovery.no_money";
  private static final int COST_OF_A_ZONE = 100;

  public static final LessonStep LOOK =
      new LessonStep("sample.look", null, city -> city.hasDone(PlayerAction.MOVED_MAP), List.of());
  public static final LessonStep PLANT =
      new LessonStep(
          "sample.plant", MicropolisTool.POWERPLANT, CityConditions.powerPlant(), List.of());
  public static final LessonStep HOMES =
      new LessonStep(
          "sample.homes",
          MicropolisTool.RESIDENTIAL,
          CityConditions.zone(ZoneType.RESIDENTIAL),
          List.of());
  public static final LessonStep POWER =
      new LessonStep(
          "sample.power",
          MicropolisTool.WIRE,
          CityConditions.poweredZone(ZoneType.RESIDENTIAL),
          List.of(
              new Recovery(CityConditions.powerPlant().negate(), NO_PLANT),
              new Recovery(city -> city.funds() < COST_OF_A_ZONE, NO_MONEY)));
  public static final LessonStep ROAD =
      new LessonStep(
          "sample.road",
          MicropolisTool.ROADS,
          CityConditions.connectedZone(ZoneType.RESIDENTIAL),
          List.of());
  public static final LessonStep GROWTH =
      new LessonStep("sample.growth", null, city -> city.population() > 0, List.of());

  public static final Lesson WHOLE =
      new Lesson("sample", List.of(LOOK, PLANT, HOMES, POWER, ROAD, GROWTH));

  private SampleLesson() {}

  public static Lesson only(LessonStep... steps) {
    return new Lesson("part", List.of(steps));
  }
}

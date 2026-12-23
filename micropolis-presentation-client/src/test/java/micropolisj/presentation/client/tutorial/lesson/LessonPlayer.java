package micropolisj.presentation.client.tutorial.lesson;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.util.Map.entry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.newcity.NewCities;
import micropolisj.presentation.client.tutorial.LessonTown;
import micropolisj.presentation.client.tutorial.PlayerAction;

/**
 * A player of the first lesson in the city founded for it, who builds with tools as in the window:
 * the power plant left of the start place, then homes, shops and industry along one road.
 */
@Getter
final class LessonPlayer {
  static final int ROW = 50;
  static final int ROAD_ROW = 52;
  static final int PLANT_COLUMN = 50;
  static final int HOMES_COLUMN = 58;
  static final int SHOPS_COLUMN = 61;
  static final int INDUSTRY_COLUMN = 66;
  private static final int STEPS_PER_WEEK = 32;
  private static final int MOST_WEEKS = 200;

  private final LessonTown town;
  private final Map<String, Runnable> actions =
      Map.ofEntries(
          entry("move", () -> report(PlayerAction.MOVED_MAP)),
          entry("zoom", () -> report(PlayerAction.ZOOMED_MAP)),
          entry("plant", () -> build(MicropolisTool.POWERPLANT, PLANT_COLUMN, ROW - 1)),
          entry("homes", () -> build(MicropolisTool.RESIDENTIAL, HOMES_COLUMN, ROW)),
          entry("power", () -> line(MicropolisTool.WIRE, ROW, 53, 56)),
          entry("road", () -> line(MicropolisTool.ROADS, ROAD_ROW, 56, 68)),
          entry("shops", () -> build(MicropolisTool.COMMERCIAL, SHOPS_COLUMN, ROW)),
          entry("industry", this::buildIndustry),
          entry("grow", this::grow),
          entry("query", () -> query(SHOPS_COLUMN, ROW)),
          entry("budget", () -> report(PlayerAction.OPENED_BUDGET)),
          entry("evaluation", () -> report(PlayerAction.OPENED_EVALUATION)));

  LessonPlayer() {
    City city = new NewCities(() -> new City(new Random(1)), () -> GameMode.CLASSIC).get();
    GettingStartedCity.found(city);
    town = new LessonTown(city);
    town.start(GettingStartedLesson.LESSON);
  }

  /** The name of the current step: its key without that of the lesson. */
  String step() {
    return town.shown().step().key().substring(GettingStartedLesson.KEY.length() + 1);
  }

  /** Does what the step of that name asks for. */
  void play(String name) {
    checkNotNull(actions.get(name), "no step %s", name).run();
  }

  /** Plays the steps before the one of that name and moves on to it. */
  LessonPlayer playUpTo(String name) {
    while (!step().equals(name)) {
      play(step());
      town.getTutorial().move(town.shown().forward());
    }
    return this;
  }

  /** Plays the whole lesson; returns the steps that what they ask for did not complete. */
  List<String> playThrough() {
    List<String> unfinished = new ArrayList<>();
    while (town.getTutorial().getStep().isPresent()) {
      play(step());
      if (!town.shown().completed()) {
        unfinished.add(step());
      }
      town.getTutorial().move(town.shown().forward());
    }
    return unfinished;
  }

  void build(MicropolisTool tool, int x, int y) {
    line(tool, y, x, x);
  }

  private void line(MicropolisTool tool, int row, int firstColumn, int lastColumn) {
    town.use(tool, firstColumn, row, lastColumn);
  }

  private void query(int x, int y) {
    town.getTools().query(new CityLocation(x, y));
  }

  private void report(PlayerAction action) {
    town.getTutorial().playerDid(action);
  }

  private void buildIndustry() {
    build(MicropolisTool.INDUSTRIAL, INDUSTRY_COLUMN, ROW);
    line(MicropolisTool.WIRE, ROW, 63, 64);
  }

  // lets the city run until the step is done, but not for ever
  private void grow() {
    for (int week = 0; week < MOST_WEEKS && !town.shown().completed(); week++) {
      town.run(STEPS_PER_WEEK);
    }
  }
}

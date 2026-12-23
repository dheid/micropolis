package micropolisj.presentation.client.tutorial.lesson;

import java.util.Random;
import java.util.function.Consumer;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.newcity.NewCities;
import micropolisj.presentation.client.tutorial.LessonMove;
import micropolisj.presentation.client.tutorial.LessonTown;
import micropolisj.presentation.client.tutorial.PlayerAction;
import micropolisj.presentation.client.tutorial.PreparedLesson;

/** A lesson in its own city, played as a player does it. */
final class PlayedLesson {
  static final int WEEKS_A_YEAR = 48;
  private static final int STEPS_PER_WEEK = 32;

  @Getter private final City city;
  private final LessonTown town;

  PlayedLesson(PreparedLesson lesson, long seed) {
    Random random = new Random(seed);
    city = new NewCities(() -> new City(random), () -> GameMode.CLASSIC).get();
    lesson.found().accept(city);
    // a shipped city brings its own seed; the tests try several ways the town may go on
    random.setSeed(seed);
    town = new LessonTown(city);
    town.start(lesson.lesson());
  }

  /** The name of the current step: its key without that of the lesson. */
  String step() {
    String key = town.shown().step().key();
    return key.substring(town.shown().lesson().key().length() + 1);
  }

  boolean isDone() {
    return town.shown().completed();
  }

  String textKey() {
    return town.shown().textKey();
  }

  /** Skips to the step of that name. */
  void skipTo(String name) {
    while (!step().equals(name)) {
      town.getTutorial().move(town.shown().forward());
    }
  }

  /** Goes on to the next step, and says whether there is one. */
  boolean goesOn() {
    town.getTutorial().move(LessonMove.SKIP);
    return town.getTutorial().getStep().isPresent();
  }

  void use(MicropolisTool tool, int x, int y, int toX, int toY) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), x, y);
    stroke.dragTo(toX, toY);
    town.getTools().apply(stroke);
  }

  /** Changes something in the budget window, which tells the tutorial once it is closed. */
  void inBudget(Consumer<City> change) {
    town.getTutorial().playerDid(PlayerAction.OPENED_BUDGET);
    change.accept(city);
    town.getTutorial().cityChanged();
  }

  void report(PlayerAction action) {
    town.getTutorial().playerDid(action);
  }

  /** Lets the city run until the step is done, at most for that many weeks. */
  void waitFor(int weeks) {
    for (int week = 0; week < weeks && !isDone(); week++) {
      town.run(STEPS_PER_WEEK);
    }
  }

  void run(int weeks) {
    town.run(weeks * STEPS_PER_WEEK);
  }
}

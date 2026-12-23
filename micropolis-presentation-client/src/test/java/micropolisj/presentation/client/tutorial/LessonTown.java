package micropolisj.presentation.client.tutorial;

import java.util.Random;
import java.util.concurrent.CompletableFuture;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolOutcome;
import micropolisj.presentation.client.tool.ToolReactions;

/** A flat modern city in which a player uses tools, as in the window, and a tutorial follows. */
@Getter
final class LessonTown {
  private static final int FUNDS = 20_000;

  private final City city = new City(new Random(1));
  private final Tutorial tutorial = new Tutorial();
  private final ToolOutcome tools =
      new ToolOutcome(
          city::getToolTarget,
          city::getCityMap,
          new ToolReactions(
              warning -> CompletableFuture.completedFuture(true),
              (x, y) -> tutorial.playerDid(PlayerAction.ASKED_ABOUT_ZONE),
              tutorial::cityChanged,
              message -> {},
              (sound, location) -> {},
              (tool, area) -> {},
              () -> {}),
          line -> {},
          stroke -> new DemolitionWarning(0, /* undoable= */ true));

  LessonTown() {
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(x, y, (char) 0);
      }
    }
    city.getSettings().setMode(GameMode.MODERN);
    city.getBudget().setTotalFunds(FUNDS);
  }

  /** The parts of a city that a lesson watches. */
  static LessonCity partsOf(City city) {
    return new LessonCity(
        city.getCityMap(),
        city.getZoneQuery(),
        city.getPopulation(),
        city.getBudget()::getTotalFunds,
        city.getSimulation().time()::getCityTime,
        city.getSettings()::getOptions,
        city.getCityEvents());
  }

  void start(Lesson lesson) {
    tutorial.start(lesson, partsOf(city));
  }

  ShownStep shown() {
    return tutorial.getStep().orElseThrow();
  }

  void buildPlant() {
    use(MicropolisTool.POWERPLANT, 10, 10, 10);
  }

  void bulldozePlant() {
    use(MicropolisTool.BULLDOZER, 10, 10, 10);
  }

  void buildHomes() {
    use(MicropolisTool.RESIDENTIAL, 15, 8, 15);
  }

  void buildLine() {
    use(MicropolisTool.WIRE, 13, 10, 16);
  }

  void buildRoad() {
    use(MicropolisTool.ROADS, 14, 6, 16);
  }

  void run(int frames) {
    for (int i = 0; i < frames; i++) {
      city.getSimulation().step().animate();
    }
  }

  private void use(MicropolisTool tool, int x, int y, int lastX) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), x, y);
    if (lastX != x) {
      stroke.dragTo(lastX, y);
    }
    tools.apply(stroke);
  }
}

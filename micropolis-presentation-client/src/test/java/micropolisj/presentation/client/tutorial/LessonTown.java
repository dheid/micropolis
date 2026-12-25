package micropolisj.presentation.client.tutorial;

import java.util.concurrent.CompletableFuture;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolOutcome;
import micropolisj.presentation.client.tool.ToolReactions;

/** A city in which a player uses tools, as in the window, and a tutorial follows. */
@Getter
public final class LessonTown {
  private final City city;
  private final Tutorial tutorial = new Tutorial();
  private final ToolOutcome tools;

  /** A flat modern city with money. */
  public LessonTown() {
    this(FlatCity.create());
  }

  public LessonTown(City city) {
    this.city = city;
    tools =
        new ToolOutcome(
            city::getToolTarget,
            city::getCityMap,
            TutorialReports.following(
                new ToolReactions(
                    warning -> CompletableFuture.completedFuture(true),
                    (x, y) -> {},
                    () -> {},
                    message -> {},
                    (sound, location) -> {},
                    (tool, location) -> {},
                    at -> {},
                    (tool, area) -> {},
                    () -> {}),
                tutorial),
            line -> {},
            stroke -> new DemolitionWarning(0, /* undoable= */ true),
            move -> {});
  }

  /** The parts of a city that a lesson watches. */
  public static LessonCity partsOf(City city) {
    return new LessonCity(
        city.getCityMap(),
        city.getZoneQuery(),
        city.getPopulation(),
        city.getBudget()::getTotalFunds,
        city.getSimulation().time()::getCityTime,
        city.getSettings()::getOptions,
        city.getCityEvents(),
        city.getMapSource().overlays(),
        new LessonAccounts(city.getBudgetNumbers(), city.getBudget(), city.getBudget().getLoan()));
  }

  public void start(Lesson lesson) {
    tutorial.start(lesson, partsOf(city));
  }

  public ShownStep shown() {
    return tutorial.getStep().orElseThrow();
  }

  public void buildPlant() {
    use(MicropolisTool.POWERPLANT, 10, 10, 10);
  }

  public void bulldozePlant() {
    use(MicropolisTool.BULLDOZER, 10, 10, 10);
  }

  public void buildHomes() {
    use(MicropolisTool.RESIDENTIAL, 15, 8, 15);
  }

  public void buildLine() {
    use(MicropolisTool.WIRE, 13, 10, 16);
  }

  public void buildRoad() {
    use(MicropolisTool.ROADS, 14, 6, 16);
  }

  public void run(int frames) {
    for (int i = 0; i < frames; i++) {
      city.getSimulation().step().animate();
    }
  }

  /** Uses the tool from the first tile along its row to {@code lastX}. */
  public void use(MicropolisTool tool, int x, int y, int lastX) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), x, y);
    if (lastX != x) {
      stroke.dragTo(lastX, y);
    }
    tools.apply(stroke);
  }
}

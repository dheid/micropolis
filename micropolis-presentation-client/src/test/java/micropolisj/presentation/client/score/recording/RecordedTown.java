package micropolisj.presentation.client.score.recording;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.game.GameActions;
import micropolisj.presentation.client.newcity.GeneratedMaps;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.tool.ToolOutcome;

/** A city founded and played through the classes the game uses, with its moves recorded. */
@Getter(AccessLevel.PACKAGE)
final class RecordedTown {
  private final MoveRecorder recorder = new MoveRecorder();
  private final SilentFeedback feedback = new SilentFeedback();
  private final AnsweredPrompts prompts = new AnsweredPrompts();
  private final City city;
  private final ToolOutcome tools;
  private final GameActions actions;

  RecordedTown() {
    city = founded();
    tools =
        new ToolOutcome(
            city::getToolTarget,
            city::getCityMap,
            feedback,
            line -> {},
            stroke -> new DemolitionWarning(18, /* undoable= */ false),
            recorder::note);
    actions =
        new GameActions(
            city::getSettings,
            city::getDisasters,
            new UnsavedChanges(),
            new ImmediateSimulation(),
            new UserSettings(new FakePreferenceStore()),
            message -> {},
            prompts,
            recorder::note);
  }

  /** A new city on a generated map, as the "new city" window founds it. */
  static City founded() {
    City[] played = new City[1];
    AtomicLong numbers = new AtomicLong(7);
    new GeneratedMaps(
            () -> new City(new Random(99)),
            () -> GameMode.MODERN,
            (city, name) -> played[0] = city,
            numbers::incrementAndGet)
        .get()
        .play()
        .accept(0);
    return checkNotNull(played[0]);
  }

  static void follow(MoveRecorder recorder, City city) {
    recorder.follow(
        city.getCityEvents(),
        city.getRun(),
        city.getSettings(),
        city.getSimulation().time(),
        city.getEvaluation().getScenario());
  }

  /** Lets the recorder watch the city from now on. */
  RecordedTown followed() {
    follow(recorder, city);
    return this;
  }

  /** Levels the whole map, which no move tells, so only for tests that replay nothing. */
  RecordedTown levelled() {
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(x, y, (char) 0);
      }
    }
    return this;
  }

  void run(int frames) {
    for (int i = 0; i < frames; i++) {
      city.getSimulation().step().animate();
    }
  }

  /** A stroke from one tile to another. */
  ToolStroke stroke(MicropolisTool tool, int x, int y, int toX, int toY) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), x, y);
    stroke.dragTo(toX, toY);
    return stroke;
  }

  /** A click with a tool. */
  void use(MicropolisTool tool, int x, int y) {
    tools.apply(stroke(tool, x, y, x, y));
  }

  List<LoggedMove> logged() {
    return recorder.getLog().orElseThrow().getMoves();
  }

  List<PlayerMove> moves() {
    return logged().stream().map(LoggedMove::move).toList();
  }
}

package micropolisj.presentation.client.score.recording;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.replay.ReplayForm;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.history.PlayedHistory;
import micropolisj.presentation.client.persistence.CityHost;
import micropolisj.presentation.client.persistence.CityOrigin;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolOutcome;

/** A game whose cities are saved and opened with their moves, as the window does. */
final class SavedTown implements CityHost {
  @Getter(AccessLevel.PACKAGE)
  private final MoveRecorder recorder = new MoveRecorder();

  private final AtomicLong seeds = new AtomicLong(1000);
  private final PlayedHistory history =
      new PlayedHistory(
          this::city, () -> true, recorder::note, new KeptMoves(recorder, seeds::incrementAndGet));

  @Getter(AccessLevel.PACKAGE)
  private final TownFiles files;

  private City shown = new City(new Random(1));
  private ToolOutcome tools;

  SavedTown(Path dir) {
    tools = toolsOf(shown);
    files = new TownFiles(this, history, seeds, dir);
  }

  /** Founds a new city on a generated map. */
  SavedTown founded() {
    files.getCityFiles().started(RecordedTown.founded(), CityOrigin.unnamed());
    return this;
  }

  @Override
  public City city() {
    return shown;
  }

  @Override
  public void play(City city) {
    shown = city;
    tools = toolsOf(city);
    RecordedTown.follow(recorder, city);
    city.getCityEvents().subscribe(new DisasterKeeper(history));
  }

  @Override
  public void named(Optional<String> cityName) {
    // no title to show
  }

  void run(int frames) {
    for (int i = 0; i < frames; i++) {
      shown.getSimulation().step().animate();
      history.stepped();
    }
  }

  /** Builds a little, orders a fire and lets time pass. */
  void build(int x) {
    for (MicropolisTool tool : new MicropolisTool[] {MicropolisTool.ROADS, MicropolisTool.PARK}) {
      use(tool, x, 30);
      use(tool, x, 60);
    }
    run(500);
    recorder.note(new DisasterMove(Disaster.FIRE));
    shown.getDisasters().fire();
    run(300);
  }

  String played() {
    return ReplayForm.sha256Of(shown);
  }

  private void use(MicropolisTool tool, int x, int y) {
    ToolStroke stroke = tool.beginStroke(shown.getToolTarget(), x, y);
    stroke.dragTo(x, y);
    tools.apply(stroke);
  }

  private ToolOutcome toolsOf(City city) {
    return new ToolOutcome(
        city::getToolTarget,
        city::getCityMap,
        new SilentFeedback(),
        line -> {},
        stroke -> new DemolitionWarning(18, /* undoable= */ false),
        recorder::note);
  }
}

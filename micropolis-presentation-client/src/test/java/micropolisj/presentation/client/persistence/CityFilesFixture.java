package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.Executor;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.presentation.client.history.PlayedHistory;
import micropolisj.presentation.client.prompt.FakePrompts;
import micropolisj.presentation.client.prompt.ScenarioChooser;
import micropolisj.presentation.client.scenario.ScenarioAnnouncer;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.keeping.KeptSeenRuns;

/** City files with fakes for the window, the simulation and the recent cities. */
@Getter
final class CityFilesFixture {
  private final FakePrompts prompts = new FakePrompts();
  private final UnsavedChanges changes = new UnsavedChanges();
  private final FakeRecentCities recent = new FakeRecentCities();
  private final City first = new City(new Random(1));
  private final City second = new City(new Random(2));
  private final FakeCityHost host = new FakeCityHost(first);
  private final RunningPause pause = new RunningPause();
  private final Path dir;
  private final List<String> announced = new ArrayList<>();
  private final PlayedHistory timelines;
  private final CityFiles files;

  private final KeptScores scores;
  private final KeptSeenRuns seenRuns;

  CityFilesFixture(Path dir) {
    this(dir, Runnable::run);
  }

  /**
   * @param writer reads and writes the file of the highscores
   */
  CityFilesFixture(Path dir, Executor writer) {
    this.scores = new KeptScores(dir, Clock.systemUTC(), writer);
    this.seenRuns = new KeptSeenRuns(scores, Runnable::run);
    this.dir = dir;
    this.timelines = new PlayedHistory(host::city, () -> true, move -> {});
    Autosave autosave =
        new Autosave(
            () -> new AutosaveFolder(dir),
            InstantSource.system(),
            Runnable::run,
            () -> host.city().getStorage(),
            () -> cityFile -> {},
            () -> seenRuns.savingElsewhere(host.city().getRun()),
            () -> true);
    ScenarioChooser noScenario = () -> completedStage(Optional.empty());
    this.files =
        new CityFiles(
            host,
            prompts,
            pause,
            changes,
            new CityMemories(recent, timelines, seenRuns),
            autosave,
            () -> new City(new Random(3)),
            new ScenarioStarts(noScenario, () -> 1L),
            new ScenarioAnnouncer(() -> true, announced::add));
  }

  File file(String name) {
    return dir.resolve(name).toFile();
  }

  static void writeCity(File file, City city) throws IOException {
    AtomicFile.write(file.toPath(), city.getStorage()::save);
  }
}

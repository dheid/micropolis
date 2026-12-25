package micropolisj.presentation.client.score.recording;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.io.File;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.history.PlayedHistory;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.AutosaveFolder;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.persistence.CityMemories;
import micropolisj.presentation.client.persistence.ScenarioStarts;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.FakePrompts;
import micropolisj.presentation.client.scenario.ScenarioAnnouncer;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.keeping.KeptSeenRuns;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.UserSettings;

/** The files of a town: saving, autosaving and opening them. */
final class TownFiles {
  private final FakePrompts prompts = new FakePrompts();
  private final AtomicReference<Instant> now = new AtomicReference<>(Instant.EPOCH);
  private final Path dir;
  private final Autosave autosave;

  @Getter(AccessLevel.PACKAGE)
  private final CityFiles cityFiles;

  TownFiles(SavedTown town, PlayedHistory kept, AtomicLong seeds, Path dir) {
    this.dir = dir;
    autosave =
        new Autosave(
            () -> new AutosaveFolder(dir.resolve("autosave")),
            now::get,
            Runnable::run,
            () -> town.city().getStorage(),
            kept::snapshot,
            () -> () -> {},
            () -> true);
    cityFiles =
        new CityFiles(
            town,
            prompts,
            new ImmediateSimulation(),
            new UnsavedChanges(),
            new CityMemories(
                new RecentCities(new UserSettings(new FakePreferenceStore()), () -> {}),
                kept,
                new KeptSeenRuns(
                    new KeptScores(dir, Clock.systemUTC(), Runnable::run), Runnable::run)),
            autosave,
            () -> new City(new Random(3)),
            new ScenarioStarts(
                () -> completedStage(Optional.of(Scenario.BERN)), seeds::incrementAndGet),
            new ScenarioAnnouncer(() -> false, text -> {}));
  }

  File file(String name) {
    return dir.resolve(name).toFile();
  }

  /** Saves as a file that does not exist yet. */
  void saveAs(File file) {
    prompts.setFileToSave(Optional.of(file));
    cityFiles.saveAs();
  }

  void save() {
    cityFiles.save();
  }

  CompletionStage<Boolean> open(File file) {
    return cityFiles.openRecent(file);
  }

  /** Lets enough time pass for an autosave and makes it. */
  Path autosaved() {
    now.set(now.get().plusSeconds(3600));
    autosave.cityChanged();
    return autosave.directory().resolve("autosave-1.cty");
  }
}

package micropolisj.presentation.client.game;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.presentation.client.history.PlayedHistory;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.AutosaveFolder;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.persistence.CityHost;
import micropolisj.presentation.client.persistence.CityMemories;
import micropolisj.presentation.client.persistence.NoSeenRuns;
import micropolisj.presentation.client.persistence.ScenarioStarts;
import micropolisj.presentation.client.persistence.SimulationPause;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.FakePrompts;
import micropolisj.presentation.client.scenario.ScenarioAnnouncer;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Continuing a recent city from the "new city" window. */
class NewCityChoiceContinueTest {
  @TempDir private Path dir;

  private final City city = new City(new Random(1));
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());
  private final FakePrompts prompts = new FakePrompts();
  private final List<String> closed = new ArrayList<>();
  private final CityFiles files = filesWithCity(city);
  private final NewCityChoice choice =
      new NewCityChoice(
          settings,
          files,
          prompts,
          () -> completedStage(Optional.empty()),
          TutorialWindow.noLesson(),
          () -> closed.add("closed"),
          /* firstStart= */ false);

  private CityFiles filesWithCity(City shown) {
    CityHost host = new HostShowing(shown);
    SimulationPause pause = new RunningPause();
    Autosave autosave =
        new Autosave(
            () -> new AutosaveFolder(dir),
            InstantSource.system(),
            Runnable::run,
            () -> host.city().getStorage(),
            () -> cityFile -> {},
            () -> () -> {},
            () -> true);
    return new CityFiles(
        host,
        prompts,
        pause,
        new UnsavedChanges(),
        new CityMemories(
            new RecentCities(settings, () -> {}),
            new PlayedHistory(host::city, () -> true, move -> {}),
            new NoSeenRuns()),
        autosave,
        () -> new City(new Random(3)),
        new ScenarioStarts(() -> completedStage(Optional.empty()), () -> 1L),
        new ScenarioAnnouncer(() -> false, text -> {}));
  }

  @Test
  void continuingAMissingCityKeepsTheDialogOpen() {
    settings.addRecentCity("gone.cty");

    assertThat(choice.resume()).isCompletedWithValue(false);
  }

  @Test
  void continuingAMissingCityForgetsIt() {
    settings.addRecentCity("gone.cty");

    choice.resume();

    assertThat(settings.getRecentCities()).isEmpty();
  }

  @Test
  void continuingClosesTheDialog() throws IOException {
    File file = dir.resolve("town.cty").toFile();
    AtomicFile.write(file.toPath(), city.getStorage()::save);
    settings.addRecentCity(file.getPath());

    choice.resume();

    assertThat(closed).hasSize(1);
  }

  @Test
  void continuingAChosenRecentCityClosesTheDialog() throws IOException {
    File file = dir.resolve("older.cty").toFile();
    AtomicFile.write(file.toPath(), city.getStorage()::save);
    settings.addRecentCity(file.getPath());
    settings.addRecentCity("newer.cty");

    choice.continueCity(file.getPath());

    assertThat(closed).hasSize(1);
  }

  @Test
  void continuingAChosenCityThatIsGoneKeepsTheDialogOpen() {
    assertThat(choice.continueCity("gone.cty")).isCompletedWithValue(false);
  }
}

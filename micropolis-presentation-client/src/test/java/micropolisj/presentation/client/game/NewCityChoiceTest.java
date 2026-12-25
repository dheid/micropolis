package micropolisj.presentation.client.game;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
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
import micropolisj.presentation.client.sample.SampleCity;
import micropolisj.presentation.client.scenario.ScenarioAnnouncer;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NewCityChoiceTest {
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
  void playingClosesTheDialog() {
    choice.play(city, "Lakeview");

    assertThat(closed).hasSize(1);
  }

  @Test
  void playingRemembersTheDifficultyForNextTime() {
    city.getSettings().setGameLevel(2);
    choice.play(city, "Lakeview");

    assertThat(settings.getOptions().difficulty()).isEqualTo(2);
  }

  @Test
  void playingTheMapOfTheWeekKeepsTheDifficultyForNextTime() {
    settings.rememberDifficulty(0);
    city.getSettings().setGameLevel(2);

    choice.playFixed(city, "Lakeview");

    assertThat(settings.getOptions().difficulty()).isZero();
  }

  @Test
  void openingASampleCityClosesTheDialog() {
    prompts.setSampleToOpen(Optional.of(SampleCity.RADIAL));

    choice.loadSample();

    assertThat(closed).hasSize(1);
  }

  @Test
  void staysOpenWhenNoSampleCityIsChosen() {
    choice.loadSample();

    assertThat(closed).isEmpty();
  }

  @Test
  void startingAScenarioWithoutChoiceStaysOpen() {
    choice.startScenario();

    assertThat(closed).isEmpty();
  }

  @Test
  void staysOpenWhenNoCityIsLoaded() {
    choice.load();

    assertThat(closed).isEmpty();
  }
}

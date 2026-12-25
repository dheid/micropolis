package micropolisj.presentation.window;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.history.PlayedHistory;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.CityFileNames;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.persistence.CityHost;
import micropolisj.presentation.client.persistence.CityMemories;
import micropolisj.presentation.client.persistence.ScenarioStarts;
import micropolisj.presentation.client.persistence.SimulationPause;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.UserPrompts;
import micropolisj.presentation.client.scenario.ScenarioAnnouncer;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.UserSettings;

/** Builds the city files of the window tests on the fakes of the fixture. */
final class CityFilesFactory {
  private CityFilesFactory() {}

  static String caption(Optional<String> cityName) {
    return CityFileNames.caption(cityName);
  }

  static CityFiles create(
      CityHost host,
      UserPrompts prompts,
      SimulationPause pause,
      UnsavedChanges changes,
      UserSettings settings,
      Autosave autosave) {
    return new CityFiles(
        host,
        prompts,
        pause,
        changes,
        new CityMemories(
            new RecentCities(settings, () -> {}),
            new PlayedHistory(host::city, () -> true, move -> {}),
            new ForgottenRuns()),
        autosave,
        () ->
            new City(
                new Random(2)), // the scenario list is opened by its own tests and not through this
        // fixture
        new ScenarioStarts(() -> completedStage(Optional.empty()), () -> 1L),
        new ScenarioAnnouncer(() -> false, text -> {}));
  }
}

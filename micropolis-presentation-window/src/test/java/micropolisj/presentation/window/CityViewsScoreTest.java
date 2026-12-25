package micropolisj.presentation.window;

import static micropolisj.presentation.window.CityViewsFixture.keptScores;
import static micropolisj.presentation.window.CityViewsFixture.viewsOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.run.RunStart;
import micropolisj.presentation.client.persistence.NewRuns;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The results of the city that the views show enter the list. */
@NullMarked
class CityViewsScoreTest {
  @TempDir private Path folder;

  @Test
  void entersWhatTheShownCityReaches() {
    City city = new City(new Random(1));
    NewRuns.begin(city, RunStart.NEW_MAP, 1, 2);
    viewsOf(
            new City(new Random(2)),
            new UserSettings(new FakePreferenceStore()),
            () -> city,
            Runnable::run,
            keptScores(folder))
        .show(city);

    city.getCityEvents().cityMessage(MicropolisMessage.POP_10K_REACHED, null);

    assertThat(folder.resolve("scores.json")).exists();
  }
}

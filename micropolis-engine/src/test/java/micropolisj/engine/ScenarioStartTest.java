package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import micropolisj.engine.scenario.Scenario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Starting a scenario takes the map, history and census from its city file but the year from the
 * scenario, as {@code LoadScenario} of the original does with its low-level loader, which ignores
 * the date of the file. The options the player chose stay untouched.
 */
class ScenarioStartTest {

  private static final Scenario PLAYED = Scenario.BOSTON;

  @TempDir private Path dir;

  private Path file;

  @BeforeEach
  void writeCityFile() throws IOException {
    Micropolis saved = TestTown.town(5);
    saved.getBudget().setTotalFunds(123_456);
    TestTown.tick(saved, 64);
    file = dir.resolve("scenario-city.cty");
    CityStorage.save(saved, file);
  }

  private Micropolis started() throws IOException {
    Micropolis city = TestTown.flatCity(5);
    CityStorage.openScenario(file, PLAYED, city);
    return city;
  }

  @Test
  void startsInTheYearOfTheScenario() throws IOException {
    assertThat(started().getSimulation().time().getCityTime()).isEqualTo(PLAYED.startCityTime());
  }

  @Test
  void takesTheMapFromTheCityFile() throws IOException {
    Micropolis opened = TestTown.flatCity(5);
    CityStorage.open(file, opened);

    assertThat(started().getCityMap().getTiles()).isEqualTo(opened.getCityMap().getTiles());
  }

  @Test
  void beginsTheScenarioAtItsFirstWeek() throws IOException {
    assertThat(started().getEvaluation().getScenario().getProgress()).contains(PLAYED.start());
  }

  @Test
  void keepsTheOptionsThePlayerHadChosen() throws IOException {
    Micropolis city = TestTown.flatCity(5);
    city.getSettings().toggleAutoBudget();
    boolean chosen = city.getSettings().getOptions().autoBudget();

    CityStorage.openScenario(file, PLAYED, city);

    assertThat(city.getSettings().getOptions().autoBudget()).isEqualTo(chosen);
  }
}

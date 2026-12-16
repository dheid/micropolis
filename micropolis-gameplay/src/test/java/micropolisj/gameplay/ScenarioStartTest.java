package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.scenario.Scenario;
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
    City saved = TownFixture.town(5);
    saved.getBudget().setTotalFunds(123_456);
    TownFixture.tick(saved, 64);
    file = dir.resolve("scenario-city.cty");
    AtomicFile.write(file, saved.getStorage()::save);
  }

  private City started() throws IOException {
    City city = TownFixture.flatCity(5);
    city.getStorage().openScenario(new ByteArrayInputStream(Files.readAllBytes(file)), PLAYED);
    return city;
  }

  @Test
  void startsInTheYearOfTheScenario() throws IOException {
    assertThat(started().getSimulation().time().getCityTime()).isEqualTo(PLAYED.startCityTime());
  }

  @Test
  void takesTheMapFromTheCityFile() throws IOException {
    City opened = TownFixture.flatCity(5);
    opened.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));

    assertThat(started().getCityMap().getTiles()).isEqualTo(opened.getCityMap().getTiles());
  }

  @Test
  void beginsTheScenarioAtItsFirstWeek() throws IOException {
    assertThat(started().getEvaluation().getScenario().getProgress()).contains(PLAYED.start());
  }

  @Test
  void keepsTheOptionsThePlayerHadChosen() throws IOException {
    City city = TownFixture.flatCity(5);
    city.getSettings().toggleAutoBudget();
    boolean chosen = city.getSettings().getOptions().autoBudget();

    city.getStorage().openScenario(new ByteArrayInputStream(Files.readAllBytes(file)), PLAYED);

    assertThat(city.getSettings().getOptions().autoBudget()).isEqualTo(chosen);
  }
}

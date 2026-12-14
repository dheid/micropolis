package micropolisj.gui.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Random;
import micropolisj.engine.CityStorage;
import micropolisj.engine.Micropolis;
import micropolisj.engine.scenario.Scenario;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ShippedScenarioTest {

  private static Micropolis started(Scenario scenario) {
    Micropolis city = new Micropolis(new Random(1));
    ShippedScenario.startIn(city, scenario);
    return city;
  }

  @ParameterizedTest
  @EnumSource(Scenario.class)
  void isAFileOfTheClassicSize(Scenario scenario) throws IOException {
    try (InputStream in = ShippedScenario.shippedFile(scenario)) {
      assertThat(in.readAllBytes()).hasSize(27_120);
    }
  }

  @ParameterizedTest
  @EnumSource(Scenario.class)
  void startsInTheYearOfTheScenario(Scenario scenario) {
    assertThat(started(scenario).getSimulation().time().getCityTime())
        .isEqualTo(scenario.startCityTime());
  }

  @ParameterizedTest
  @EnumSource(Scenario.class)
  void startsWithTheFundsOfTheScenario(Scenario scenario) {
    assertThat(started(scenario).getBudget().getTotalFunds()).isEqualTo(scenario.getStartFunds());
  }

  @ParameterizedTest
  @EnumSource(Scenario.class)
  void playsTheScenarioItStarted(Scenario scenario) {
    assertThat(started(scenario).getEvaluation().getScenario().getScenario()).contains(scenario);
  }

  @ParameterizedTest
  @EnumSource(Scenario.class)
  void canBeSavedAndLoadedAgain(Scenario scenario, @TempDir Path dir) throws IOException {
    Micropolis city = started(scenario);
    Path file = dir.resolve("mine.cty");
    CityStorage.save(city, file);
    Micropolis again = new Micropolis(new Random(2));

    CityStorage.open(file, again);

    assertThat(CityStorage.toBytes(again)).isEqualTo(CityStorage.toBytes(city));
  }

  @ParameterizedTest
  @EnumSource(Scenario.class)
  void keepsPlayingTheScenarioAfterBeingSavedAndLoaded(Scenario scenario, @TempDir Path dir)
      throws IOException {
    Micropolis city = started(scenario);
    Path file = dir.resolve("mine.cty");
    CityStorage.save(city, file);
    Micropolis again = new Micropolis(new Random(2));

    CityStorage.open(file, again);

    assertThat(again.getEvaluation().getScenario().getProgress())
        .contains(city.getEvaluation().getScenario().getProgress().orElseThrow());
  }

  @ParameterizedTest
  @EnumSource(Scenario.class)
  void isBriefed(Scenario scenario) {
    assertThat(ShippedScenario.briefing(scenario)).isNotBlank();
  }
}

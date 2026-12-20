package micropolisj.presentation.client.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.scenario.Scenario;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ShippedScenarioTest {

  private static City started(Scenario scenario) {
    City city = new City(new Random(1));
    ShippedScenario.startIn(city.getStorage(), scenario);
    return city;
  }

  /**
   * Berlin is not of the original and is saved by this game, with sections after the classic data.
   */
  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = "BERLIN")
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
    City city = started(scenario);
    Path file = dir.resolve("mine.cty");
    AtomicFile.write(file, city.getStorage()::save);
    City again = new City(new Random(2));

    again.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));

    assertThat(again.getStorage().toBytes()).isEqualTo(city.getStorage().toBytes());
  }

  @ParameterizedTest
  @EnumSource(Scenario.class)
  void keepsPlayingTheScenarioAfterBeingSavedAndLoaded(Scenario scenario, @TempDir Path dir)
      throws IOException {
    City city = started(scenario);
    Path file = dir.resolve("mine.cty");
    AtomicFile.write(file, city.getStorage()::save);
    City again = new City(new Random(2));

    again.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));

    assertThat(again.getEvaluation().getScenario().getProgress())
        .contains(city.getEvaluation().getScenario().getProgress().orElseThrow());
  }

  @ParameterizedTest
  @EnumSource(Scenario.class)
  void isBriefed(Scenario scenario) {
    assertThat(ShippedScenario.briefing(scenario)).isNotBlank();
  }

  @ParameterizedTest
  @EnumSource(Scenario.class)
  void hasAGoalWithoutMarkup(Scenario scenario) {
    assertThat(ShippedScenario.goal(scenario)).isNotBlank().doesNotContain("<");
  }
}

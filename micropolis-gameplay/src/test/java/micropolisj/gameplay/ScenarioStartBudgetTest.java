package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A scenario starts with the tax rate, funding, difficulty and speed the original gives it, not
 * with those of its city file, which the low-level loader of the original never reads.
 */
class ScenarioStartBudgetTest {

  private static final Scenario PLAYED = Scenario.BOSTON;

  /** The tax rate every scenario of the original starts with. */
  private static final int SCENARIO_TAX = 7;

  /** Every department is funded in full at the start of a scenario. */
  private static final double FULL_FUNDING = 1.0;

  /** A tax rate and funding that the city file carries and the scenario has to replace. */
  private static final int SAVED_TAX = 20;

  private static final double SAVED_FUNDING = 0.25;

  @TempDir private Path dir;

  private City started;

  @BeforeEach
  void startTheScenario() throws IOException {
    City saved = TownFixture.town(5);
    saved.getBudget().setCityTax(SAVED_TAX);
    saved.getBudget().setRoadPercent(SAVED_FUNDING);
    saved.getSettings().setSpeed(Speed.SUPER_FAST);
    saved.getSettings().setGameLevel(2);
    Path file = dir.resolve("scenario-city.cty");
    AtomicFile.write(file, saved.getStorage()::save);

    started = TownFixture.flatCity(5);
    started.getStorage().openScenario(new ByteArrayInputStream(Files.readAllBytes(file)), PLAYED);
  }

  @Test
  void startsWithTheFundsOfTheScenario() {
    assertThat(started.getBudget().getTotalFunds()).isEqualTo(PLAYED.getStartFunds());
  }

  @Test
  void startsWithTheTaxRateOfTheOriginal() {
    assertThat(started.getBudget().getCityTax()).isEqualTo(SCENARIO_TAX);
  }

  @Test
  void startsWithEveryDepartmentFullyFunded() {
    assertThat(started.getBudget().getRoadPercent()).isEqualTo(FULL_FUNDING);
  }

  @Test
  void startsOnTheEasiestDifficulty() {
    assertThat(started.getSettings().getOptions().gameLevel()).isZero();
  }

  @Test
  void startsAtNormalSpeed() {
    assertThat(started.getSettings().getOptions().simSpeed()).isEqualTo(Speed.NORMAL);
  }

  @Test
  void booksNothingOnTheTaxYearYet() {
    assertThat(started.getBudget().getTaxYear().taxFund()).isZero();
  }
}

package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import micropolisj.gameplay.scenario.Scenario;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/**
 * The evaluation of a loaded city shows its numbers at once, not zeros until the first week. The
 * tests only read the loaded cities, so they share them.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LoadedEvaluationTest {

  private City opened;
  private City scenario;
  private int savedClass;

  @BeforeAll
  void openSavedCity() throws IOException {
    City saved = TownFixture.town(5);
    TownFixture.tick(saved, 10_000);
    savedClass = saved.getEvaluation().getCityClass();
    // as in the files of the scenarios, whose class does not fit their population
    saved.getEvaluation().setCityClass(5);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    saved.getStorage().save(bytes);
    opened = TownFixture.flatCity(5);
    opened.getStorage().open(new ByteArrayInputStream(bytes.toByteArray()));
    scenario = TownFixture.flatCity(5);
    scenario
        .getStorage()
        .openScenario(new ByteArrayInputStream(bytes.toByteArray()), Scenario.TOKYO);
  }

  @Test
  void showsThePopulationOfTheLoadedCity() {
    assertThat(opened.getEvaluation().getCityPop()).isPositive();
  }

  @Test
  void showsAnApprovalOfTheLoadedCity() {
    assertThat(opened.getEvaluation().getCityYes() + opened.getEvaluation().getCityNo())
        .isEqualTo(100);
  }

  @Test
  void keepsTheClassStoredInASavedCity() {
    assertThat(opened.getEvaluation().getCityClass()).isEqualTo(5);
  }

  @Test
  void classifiesAScenarioCityByItsPopulation() {
    assertThat(scenario.getEvaluation().getCityClass()).isEqualTo(savedClass);
  }
}

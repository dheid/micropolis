package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.scenario.ScenarioProgress;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * A scenario saved halfway continues where it stopped, because the city file keeps its progress in
 * the section {@code SCEN}. City files are untrusted, so a damaged progress is corrected.
 */
class SavedScenarioTest {

  /** Halfway through the countdown of Rio de Janeiro. */
  private static final int WEEKS_OF_THE_EVENT_LEFT = 40;

  private static final int WEEKS_TO_THE_DEADLINE_LEFT = 120;

  @TempDir private Path dir;

  private City savedAndLoaded(City city) throws IOException {
    Path file = dir.resolve("scenario.cty");
    AtomicFile.write(file, city.getStorage()::save);
    return loaded(file);
  }

  private static City loaded(Path file) throws IOException {
    City city = new City(new Random(3));
    city.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));
    return city;
  }

  /** The city file of a city playing Rio de Janeiro, with the given weeks left in its section. */
  private Path written(int eventWeeks, int deadlineWeeks) throws IOException {
    City city = TownFixture.flatCity(3);
    city.getEvaluation()
        .getScenario()
        .setProgress(
            new ScenarioProgress(
                Scenario.RIO_DE_JANEIRO, /* eventRunning= */ true, eventWeeks, deadlineWeeks));
    Path file = dir.resolve("rio.cty");
    AtomicFile.write(file, city.getStorage()::save);
    return file;
  }

  /** Overwrites the number of the scenario in the section {@code SCEN} of a city file. */
  private static void patchScenarioNumber(Path file, int classicId) throws IOException {
    byte[] content = Files.readAllBytes(file);
    int tag = indexOf(content, "SCEN".getBytes(StandardCharsets.US_ASCII));
    int number = tag + "SCEN".length() + Integer.BYTES;
    content[number] = (byte) (classicId >> 24);
    content[number + 1] = (byte) (classicId >> 16);
    content[number + 2] = (byte) (classicId >> 8);
    content[number + 3] = (byte) classicId;
    Files.write(file, content);
  }

  private static int indexOf(byte[] content, byte[] wanted) {
    for (int start = 0; start <= content.length - wanted.length; start++) {
      if (Arrays.equals(content, start, start + wanted.length, wanted, 0, wanted.length)) {
        return start;
      }
    }
    throw new IllegalStateException("The city file has no scenario section");
  }

  @ParameterizedTest
  @EnumSource(names = {"RIO_DE_JANEIRO", "BERLIN"})
  void keepsTheProgressOfAScenarioOverSavingAndLoading(Scenario scenario) throws IOException {
    City city = TownFixture.flatCity(3);
    ScenarioProgress halfway =
        new ScenarioProgress(
            scenario,
            /* eventRunning= */ true,
            scenario.getEventWeeks(),
            WEEKS_TO_THE_DEADLINE_LEFT);
    city.getEvaluation().getScenario().setProgress(halfway);

    assertThat(savedAndLoaded(city).getEvaluation().getScenario().getProgress()).contains(halfway);
  }

  @Test
  void leavesACityWithoutAScenarioWithoutOne() throws IOException {
    assertThat(savedAndLoaded(TownFixture.flatCity(3)).getEvaluation().getScenario().getProgress())
        .isEmpty();
  }

  @Test
  void dropsAScenarioThatThisGameDoesNotKnow() throws IOException {
    Path file = written(WEEKS_OF_THE_EVENT_LEFT, WEEKS_TO_THE_DEADLINE_LEFT);
    patchScenarioNumber(file, 3);

    assertThat(loaded(file).getEvaluation().getScenario().getProgress()).isEmpty();
  }

  @Test
  void shortensAnEventThatLastsLongerThanItsScenarioAllows() throws IOException {
    Path file = written(Scenario.RIO_DE_JANEIRO.getEventWeeks() + 1, WEEKS_TO_THE_DEADLINE_LEFT);

    assertThat(loaded(file).getEvaluation().getScenario().getProgress().orElseThrow().eventWeeks())
        .isEqualTo(Scenario.RIO_DE_JANEIRO.getEventWeeks());
  }

  @Test
  void shortensADeadlineThatLiesFurtherAwayThanItsScenarioAllows() throws IOException {
    Path file = written(WEEKS_OF_THE_EVENT_LEFT, Scenario.RIO_DE_JANEIRO.deadlineWeeks() + 1);

    assertThat(
            loaded(file).getEvaluation().getScenario().getProgress().orElseThrow().deadlineWeeks())
        .isEqualTo(Scenario.RIO_DE_JANEIRO.deadlineWeeks());
  }
}

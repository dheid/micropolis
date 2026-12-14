package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import micropolisj.engine.scenario.Scenario;
import micropolisj.engine.scenario.ScenarioProgress;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A scenario saved halfway continues where it stopped, because the city file keeps its progress in
 * the section {@code SCEN}. City files are untrusted, so a damaged progress is corrected.
 */
class SavedScenarioTest {

  /** Halfway through the countdown of Rio de Janeiro. */
  private static final int WEEKS_OF_THE_EVENT_LEFT = 40;

  private static final int WEEKS_TO_THE_DEADLINE_LEFT = 120;

  @TempDir private Path dir;

  private Micropolis savedAndLoaded(Micropolis city) throws IOException {
    File file = dir.resolve("scenario.cty").toFile();
    city.save(file);
    return loaded(file);
  }

  private static Micropolis loaded(File file) throws IOException {
    Micropolis city = new Micropolis(new Random(3));
    city.load(file);
    return city;
  }

  /** The city file of a city playing Rio de Janeiro, with the given weeks left in its section. */
  private File written(int eventWeeks, int deadlineWeeks) throws IOException {
    Micropolis city = TestTown.flatCity(3);
    city.getEvaluation()
        .getScenario()
        .setProgress(
            new ScenarioProgress(
                Scenario.RIO_DE_JANEIRO, /* eventRunning= */ true, eventWeeks, deadlineWeeks));
    File file = dir.resolve("rio.cty").toFile();
    city.save(file);
    return file;
  }

  /** Overwrites the number of the scenario in the section {@code SCEN} of a city file. */
  private static void patchScenarioNumber(File file, int classicId) throws IOException {
    byte[] content = Files.readAllBytes(file.toPath());
    int tag = indexOf(content, "SCEN".getBytes(StandardCharsets.US_ASCII));
    int number = tag + "SCEN".length() + Integer.BYTES;
    content[number] = (byte) (classicId >> 24);
    content[number + 1] = (byte) (classicId >> 16);
    content[number + 2] = (byte) (classicId >> 8);
    content[number + 3] = (byte) classicId;
    Files.write(file.toPath(), content);
  }

  private static int indexOf(byte[] content, byte[] wanted) {
    for (int start = 0; start <= content.length - wanted.length; start++) {
      if (Arrays.equals(content, start, start + wanted.length, wanted, 0, wanted.length)) {
        return start;
      }
    }
    throw new IllegalStateException("The city file has no scenario section");
  }

  @Test
  void keepsTheProgressOfAScenarioOverSavingAndLoading() throws IOException {
    Micropolis city = TestTown.flatCity(3);
    ScenarioProgress halfway =
        new ScenarioProgress(
            Scenario.RIO_DE_JANEIRO,
            /* eventRunning= */ true,
            WEEKS_OF_THE_EVENT_LEFT,
            WEEKS_TO_THE_DEADLINE_LEFT);
    city.getEvaluation().getScenario().setProgress(halfway);

    assertThat(savedAndLoaded(city).getEvaluation().getScenario().getProgress()).contains(halfway);
  }

  @Test
  void leavesACityWithoutAScenarioWithoutOne() throws IOException {
    assertThat(savedAndLoaded(TestTown.flatCity(3)).getEvaluation().getScenario().getProgress())
        .isEmpty();
  }

  @Test
  void dropsAScenarioThatThisGameDoesNotKnow() throws IOException {
    File file = written(WEEKS_OF_THE_EVENT_LEFT, WEEKS_TO_THE_DEADLINE_LEFT);
    patchScenarioNumber(file, 3);

    assertThat(loaded(file).getEvaluation().getScenario().getProgress()).isEmpty();
  }

  @Test
  void shortensAnEventThatLastsLongerThanItsScenarioAllows() throws IOException {
    File file = written(Scenario.RIO_DE_JANEIRO.getEventWeeks() + 1, WEEKS_TO_THE_DEADLINE_LEFT);

    assertThat(loaded(file).getEvaluation().getScenario().getProgress().orElseThrow().eventWeeks())
        .isEqualTo(Scenario.RIO_DE_JANEIRO.getEventWeeks());
  }

  @Test
  void shortensADeadlineThatLiesFurtherAwayThanItsScenarioAllows() throws IOException {
    File file = written(WEEKS_OF_THE_EVENT_LEFT, Scenario.RIO_DE_JANEIRO.deadlineWeeks() + 1);

    assertThat(
            loaded(file).getEvaluation().getScenario().getProgress().orElseThrow().deadlineWeeks())
        .isEqualTo(Scenario.RIO_DE_JANEIRO.deadlineWeeks());
  }
}

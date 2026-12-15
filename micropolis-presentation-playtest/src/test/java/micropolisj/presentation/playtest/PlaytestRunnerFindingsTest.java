package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.RunnerFixture.NEGATIVE_FUNDS;
import static micropolisj.presentation.playtest.RunnerFixture.ONE_COMMAND;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import micropolisj.presentation.playtest.check.Check;
import micropolisj.presentation.playtest.check.Observation;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** How the runner reports what is wrong with the game. */
class PlaytestRunnerFindingsTest {

  private final RunnerFixture runner = new RunnerFixture();

  @Test
  void writesAllFindingsIntoTheReportFolder(@TempDir Path folder) throws IOException {
    runner.getGame().setObservation(NEGATIVE_FUNDS);

    runner.run(10, ONE_COMMAND + ONE_COMMAND, ReportFolder.open(folder));

    assertThat(folder.resolve("findings.json"))
        .content()
        .contains("\"id\":\"F1\"", "\"week\":3", "\"count\":2", "\"fingerprint\":");
  }

  @Test
  void namesANewFindingInTheNextAnswerOnly() throws IOException {
    runner.getGame().setObservation(NEGATIVE_FUNDS);

    runner.run(10, ONE_COMMAND + ONE_COMMAND);

    assertThat(runner.output().lines().limit(2))
        .extracting(line -> line.contains("\"findings\":["))
        .containsExactly(true, false);
  }

  @Test
  void aBrokenInvariantIsAFinding() throws IOException {
    runner.getGame().setObservation(NEGATIVE_FUNDS);

    assertThat(runner.run(10, ONE_COMMAND)).isEqualTo(1);
  }

  @Test
  void anAnomalyAloneIsNoFailure() throws IOException {
    runner.getGame().setObservation(Observation.ofCity(Check.SLOW_STEP, "SLOW_STEP", "900 ms"));

    assertThat(runner.run(10, ONE_COMMAND)).isZero();
  }
}

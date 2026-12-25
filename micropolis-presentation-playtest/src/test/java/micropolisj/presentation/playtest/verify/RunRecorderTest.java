package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.replay.ReplayResult;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.replay.SimulationVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/**
 * Records the stored runs anew, which is needed only after a deliberate change of the simulation.
 * Run it with {@code RECORD_RUNS=1 ./gradlew -p micropolis-presentation-playtest test --tests
 * '*RunRecorderTest' --rerun}; it writes the records and {@code expected.properties} into {@code
 * src/test/resources/runs}. Without the variable it is skipped, so a normal build never writes into
 * the source tree.
 */
@EnabledIfEnvironmentVariable(named = "RECORD_RUNS", matches = "1")
class RunRecorderTest {

  @Test
  void recordsTheStoredRunsAnew() throws Exception {
    byte[] town = MoveCodec.encode(new SavedRun(SimulationVersion.CURRENT, TownRecording.record()));
    byte[] scenario =
        MoveCodec.encode(new SavedRun(SimulationVersion.CURRENT, ScenarioRecording.record()));
    Files.createDirectories(RecordedRuns.DIRECTORY);
    Files.write(RecordedRuns.DIRECTORY.resolve(RecordedRuns.TOWN + ".moves"), town);
    Files.write(RecordedRuns.DIRECTORY.resolve(RecordedRuns.SCENARIO + ".moves"), scenario);
    Files.writeString(
        RecordedRuns.DIRECTORY.resolve(RecordedRuns.EXPECTED_FILE),
        expectedValues(RecordedRuns.replay(town), RecordedRuns.replay(scenario)),
        UTF_8);
    assertThat(Files.isRegularFile(RecordedRuns.DIRECTORY.resolve(RecordedRuns.EXPECTED_FILE)))
        .isTrue();
  }

  private static String expectedValues(ReplayResult town, ReplayResult scenario) {
    return RecordedRuns.TOWN_CITY
        + "="
        + town.citySha256()
        + "\n"
        + RecordedRuns.TOWN_POINTS
        + "="
        + town.run().years().get(RecordedRuns.TOWN_YEARS - 1).points()
        + "\n"
        + RecordedRuns.SCENARIO_CITY
        + "="
        + scenario.citySha256()
        + "\n"
        + RecordedRuns.SCENARIO_POINTS
        + "="
        + checkNotNull(scenario.scenarioWin(), "The scenario was not won").value()
        + "\n";
  }
}

package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.RecordedRuns.RENEW_HINT;
import static micropolisj.presentation.playtest.verify.RecordedRuns.SCENARIO;
import static micropolisj.presentation.playtest.verify.RecordedRuns.TOWN;
import static micropolisj.presentation.playtest.verify.RecordedRuns.TOWN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.replay.ReplayedValue;
import micropolisj.gameplay.replay.SimulationVersion;
import org.junit.jupiter.api.Test;

/** Replays the stored runs and compares them with the values the recorder wrote. */
class StoredRunsTest {

  @Test
  void townReplayGivesTheStoredCity() throws Exception {
    assertThat(RecordedRuns.replay(TOWN).citySha256())
        .as(RENEW_HINT)
        .isEqualTo(RecordedRuns.expected(RecordedRuns.TOWN_CITY));
  }

  @Test
  void townReplayGivesTheStoredPointsAfterTenYears() throws Exception {
    assertThat(RecordedRuns.replay(TOWN).run().years().get(TOWN_YEARS - 1).points())
        .as(RENEW_HINT)
        .isEqualTo(Long.parseLong(RecordedRuns.expected(RecordedRuns.TOWN_POINTS)));
  }

  @Test
  void scenarioReplayGivesTheStoredCity() throws Exception {
    assertThat(RecordedRuns.replay(SCENARIO).citySha256())
        .as(RENEW_HINT)
        .isEqualTo(RecordedRuns.expected(RecordedRuns.SCENARIO_CITY));
  }

  @Test
  void scenarioReplayGivesTheStoredWinningPoints() throws Exception {
    assertThat(RecordedRuns.replay(SCENARIO).scenarioWin())
        .as(RENEW_HINT)
        .extracting(ReplayedValue::value)
        .isEqualTo(Integer.parseInt(RecordedRuns.expected(RecordedRuns.SCENARIO_POINTS)));
  }

  @Test
  void storedRunsHoldTheNumberOfTheSimulation() throws Exception {
    assertThat(
            List.of(
                RecordedRuns.saved(TOWN).simulation(), RecordedRuns.saved(SCENARIO).simulation()))
        .as(RENEW_HINT)
        .containsOnly(SimulationVersion.CURRENT);
  }
}

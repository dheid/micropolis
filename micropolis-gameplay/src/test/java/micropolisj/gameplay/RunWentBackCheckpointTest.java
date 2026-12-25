package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunStates;
import org.junit.jupiter.api.Test;

/** Restoring a checkpoint in a city that has a run. */
class RunWentBackCheckpointTest {

  private static final int WEEKS_PER_YEAR = 48;

  private final City city = TownFixture.town(4);

  RunWentBackCheckpointTest() {
    city.getRun().begin(RunStates.fresh());
  }

  private void playUntil(int week) {
    while (city.getSimulation().time().getCityTime() < week) {
      city.getSimulation().step().animate();
    }
  }

  private CityCheckpoint capture() {
    return city.getStorage().getCheckpoints().capture();
  }

  private void restore(CityCheckpoint moment) {
    city.getStorage().getCheckpoints().restore(moment);
  }

  private RunState state() {
    return city.getRun().getState().orElseThrow();
  }

  @Test
  void theYearsAfterTheMomentAreDropped() {
    playUntil(2 * WEEKS_PER_YEAR + 1);
    CityCheckpoint moment = capture();
    playUntil(4 * WEEKS_PER_YEAR + 1);

    restore(moment);

    assertThat(state().years()).hasSize(2);
  }

  @Test
  void aYearThatIsStillToBeClosedAtTheMomentIsDropped() {
    playUntil(2 * WEEKS_PER_YEAR);
    CityCheckpoint moment = capture();
    playUntil(3 * WEEKS_PER_YEAR);

    restore(moment);

    assertThat(state().years()).hasSize(1);
  }

  @Test
  void goingBackIsNoted() {
    CityCheckpoint moment = capture();

    restore(moment);

    assertThat(state().aids()).containsExactly(RunAid.WENT_BACK);
  }

  @Test
  void restoringInACopyLeavesTheRunOfThePlayedCity() {
    playUntil(2 * WEEKS_PER_YEAR + 1);
    CityCheckpoint moment = capture();
    RunState before = state();

    new City(new Random(2)).getStorage().getCheckpoints().restore(moment);

    assertThat(state()).isEqualTo(before);
  }
}

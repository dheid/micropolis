package micropolisj.gameplay.run;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** What going back to an earlier moment does to a run. */
class RunWentBackTest {

  private final CityRun run = new CityRun(new Random(1));

  private void beginWithEightYears(int startWeek) {
    run.begin(
        new RunState(
            1,
            RunStart.NEW_MAP,
            5,
            startWeek,
            0,
            GameMode.CLASSIC,
            Set.of(),
            Collections.nCopies(8, new RunYear(100, 500)),
            Set.of(RunAid.FUNDS_KEYWORD)));
  }

  private RunState state() {
    return run.getState().orElseThrow();
  }

  @Test
  void theYearsAfterTheMomentAreDropped() {
    beginWithEightYears(0);

    run.wentBack(5 * 48);

    assertThat(state().years()).hasSize(5);
  }

  @Test
  void theEarlierAidsStayAndGoingBackJoinsThem() {
    beginWithEightYears(0);

    run.wentBack(5 * 48);

    assertThat(state().aids()).containsExactly(RunAid.FUNDS_KEYWORD, RunAid.WENT_BACK);
  }

  @Test
  void theYearsAreCountedFromTheStartOfTheRun() {
    beginWithEightYears(100);

    run.wentBack(5 * 48);

    assertThat(state().years()).hasSize(3);
  }

  @Test
  void aMomentBeforeTheStartLeavesNoYear() {
    beginWithEightYears(100);

    run.wentBack(-1);

    assertThat(state().years()).isEmpty();
  }

  @Test
  void aCityWithoutARunStaysWithoutOne() {
    run.wentBack(48);

    assertThat(run.getState()).isEmpty();
  }
}

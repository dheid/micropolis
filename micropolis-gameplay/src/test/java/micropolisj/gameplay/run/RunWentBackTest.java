package micropolisj.gameplay.run;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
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
            Set.of(RunAid.FUNDS_KEYWORD),
            0));
  }

  private RunState state() {
    return run.getState().orElseThrow();
  }

  @Test
  void theYearsAfterTheMomentAreDropped() {
    beginWithEightYears(0);

    run.wentBack(null, 5 * 48);

    assertThat(state().years()).hasSize(5);
  }

  @Test
  void theEarlierAidsStayAndGoingBackJoinsThem() {
    beginWithEightYears(0);

    run.wentBack(null, 5 * 48);

    assertThat(state().aids()).containsExactly(RunAid.FUNDS_KEYWORD, RunAid.WENT_BACK);
  }

  @Test
  void theYearsAreCountedFromTheStartOfTheRun() {
    beginWithEightYears(100);

    run.wentBack(null, 5 * 48);

    assertThat(state().years()).hasSize(3);
  }

  @Test
  void aMomentBeforeTheStartLeavesNoYear() {
    beginWithEightYears(100);

    run.wentBack(null, -1);

    assertThat(state().years()).isEmpty();
  }

  @Test
  void aCityWithoutARunStaysWithoutOne() {
    run.wentBack(null, 48);

    assertThat(run.getState()).isEmpty();
  }

  /** A run of another id, with one year and an aid of this game and one of a newer one. */
  private static RunState other() {
    return new RunState(
        9,
        RunStart.WEEKLY,
        6,
        0,
        1,
        GameMode.MODERN,
        Set.of(),
        Collections.nCopies(1, new RunYear(7, 8)),
        Set.of(RunAid.MODS),
        1L << 20);
  }

  @Test
  void theMomentBringsItsRunWithTheAidsOfBoth() {
    beginWithEightYears(0);
    run.wentBack(other(), 5 * 48);

    assertThat(state())
        .isEqualTo(
            new RunState(
                9,
                RunStart.WEEKLY,
                6,
                0,
                1,
                GameMode.MODERN,
                Set.of(),
                other().years(),
                Set.of(RunAid.FUNDS_KEYWORD, RunAid.WENT_BACK, RunAid.MODS),
                1L << 20));
  }

  @Test
  void anAidOfANewerGameCountsAsAnAid() {
    assertThat(
            new RunState(
                    1,
                    RunStart.NEW_MAP,
                    5,
                    0,
                    0,
                    GameMode.CLASSIC,
                    Set.of(),
                    List.of(),
                    Set.of(),
                    1L << 40)
                .hasAids())
        .isTrue();
  }
}

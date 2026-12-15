package micropolisj.gameplay.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pins when the disaster of a scenario strikes, as {@code ScenarioDisaster} in {@code s_disast.c}
 * of the original decides it: the single disasters in the last week of the countdown, the floods of
 * Rio de Janeiro every twenty-four weeks. The event runs one week longer than its counter, so the
 * floods come five times.
 */
class ScenarioEventTimingTest {

  /** The weeks, counted from the first one of the scenario, in which the disaster strikes. */
  private static List<Integer> strikingWeeks(Scenario scenario) {
    List<Integer> weeks = new ArrayList<>();
    ScenarioProgress progress = scenario.start();
    int week = 1;
    while (progress.eventRunning()) {
      if (progress.strikesNow()) {
        weeks.add(week);
      }
      progress = progress.afterEventWeek();
      week++;
    }
    return weeks;
  }

  @Test
  void shakesSanFranciscoInTheLastWeekOfItsCountdown() {
    assertThat(strikingWeeks(Scenario.SAN_FRANCISCO)).containsExactly(10);
  }

  @Test
  void letsTheMonsterRiseOverTokyoInTheThirdWeek() {
    assertThat(strikingWeeks(Scenario.TOKYO)).containsExactly(3);
  }

  @Test
  void meltsTheReactorOfBostonInTheFifthWeek() {
    assertThat(strikingWeeks(Scenario.BOSTON)).containsExactly(5);
  }

  @Test
  void floodsRioDeJaneiroFiveTimesEveryTwentyFourWeeks() {
    assertThat(strikingWeeks(Scenario.RIO_DE_JANEIRO)).containsExactly(1, 25, 49, 73, 97);
  }

  @Test
  void bringsNoDisasterToTheScenariosWithoutOne() {
    assertThat(strikingWeeks(Scenario.DETROIT)).isEmpty();
  }

  @Test
  void endsTheEventOneWeekAfterItsCountdown() {
    assertThat(Scenario.TOKYO.start().afterEventWeek().afterEventWeek().afterEventWeek())
        .isEqualTo(
            new ScenarioProgress(
                Scenario.TOKYO, /* eventRunning= */ true, 0, Scenario.TOKYO.deadlineWeeks()));
  }

  @Test
  void stopsTheEventInTheWeekAfterTheCountdownHasRunOut() {
    assertThat(
            new ScenarioProgress(Scenario.TOKYO, /* eventRunning= */ true, 0, 1)
                .afterEventWeek()
                .eventRunning())
        .isFalse();
  }

  @Test
  void countsOneWeekOffTheDeadline() {
    assertThat(
            new ScenarioProgress(Scenario.BERN, /* eventRunning= */ false, 0, 7)
                .afterDeadlineWeek()
                .deadlineWeeks())
        .isEqualTo(6);
  }

  @Test
  void awaitsTheJudgementUntilTheDeadlineIsReached() {
    assertThat(
            new ScenarioProgress(Scenario.BERN, /* eventRunning= */ false, 0, 1)
                .afterDeadlineWeek())
        .matches(progress -> !progress.isAwaitingJudgement(), "has been judged");
  }
}

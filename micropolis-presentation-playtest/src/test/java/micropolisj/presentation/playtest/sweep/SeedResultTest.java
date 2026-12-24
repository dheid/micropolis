package micropolisj.presentation.playtest.sweep;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.playtest.answer.ByZone;
import micropolisj.presentation.playtest.forecast.Outlook;
import org.junit.jupiter.api.Test;

/** Compares the runs of two scripts with the same seed. */
class SeedResultTest {

  private static final long SEED = 4;
  private static final int STEPS = 100;
  private static final int FINDINGS = 1;
  private static final SeedResult SMALL = played(10, STEPS);
  private static final SeedResult LARGE = played(30, STEPS);
  private static final SeedResult FAILED =
      new SeedResult(SweepLine.failed(SEED, "no"), STEPS, FINDINGS);

  private static Outlook outlook(int value) {
    return new Outlook(value, value, new ByZone(value, value, value), value, value);
  }

  private static SeedResult played(int value, int steps) {
    return new SeedResult(SweepLine.played(SEED, outlook(value)), steps, 0);
  }

  @Test
  void takesTheFirstFromTheSecond() {
    assertThat(SMALL.comparedWith(LARGE).line()).isEqualTo(SweepLine.compared(SEED, outlook(20)));
  }

  @Test
  void comparesNothingWithAFailedFirstRun() {
    assertThat(FAILED.comparedWith(LARGE).line())
        .isEqualTo(SweepLine.failed(SEED, "first script: no"));
  }

  @Test
  void comparesNothingWithAFailedSecondRun() {
    assertThat(SMALL.comparedWith(FAILED).line())
        .isEqualTo(SweepLine.failed(SEED, "second script: no"));
  }

  @Test
  void comparesNoCitiesOfDifferentAge() {
    assertThat(SMALL.comparedWith(played(30, 60)).line())
        .isEqualTo(
            SweepLine.failed(SEED, "first script ended after 100 steps, second script after 60"));
  }

  @Test
  void keepsTheWorseExitCode() {
    assertThat(FAILED.comparedWith(LARGE).exitCode()).isEqualTo(FINDINGS);
  }
}

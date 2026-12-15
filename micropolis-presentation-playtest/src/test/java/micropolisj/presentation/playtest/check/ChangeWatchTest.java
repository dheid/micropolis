package micropolisj.presentation.playtest.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChangeWatchTest {

  private static final long FAST = 1_000_000;

  private final ChangeWatch watch = new ChangeWatch();

  @BeforeEach
  void startWithASmallCity() {
    watch.start(20_000, 10_000);
  }

  @Test
  void ignoresAnOrdinaryStep() {
    assertThat(watch.stepped(19_000, 10_100, FAST)).isEmpty();
  }

  @Test
  void flagsASuddenJumpOfTheFunds() {
    assertThat(watch.stepped(100_000, 10_000, FAST))
        .extracting(Observation::kind)
        .containsExactly("RISE");
  }

  @Test
  void flagsASuddenDropOfThePopulation() {
    assertThat(watch.stepped(20_000, 0, FAST))
        .extracting(Observation::check, Observation::kind)
        .containsExactly(tuple(Check.POPULATION_JUMP, "DROP"));
  }

  @Test
  void reportsAJumpOnlyInTheStepItHappens() {
    watch.stepped(100_000, 10_000, FAST);

    assertThat(watch.stepped(100_000, 10_000, FAST)).isEmpty();
  }

  @Test
  void flagsAStepThatTakesMuchTooLong() {
    assertThat(watch.stepped(20_000, 10_000, 2_000_000_000L))
        .extracting(Observation::check)
        .containsExactly(Check.SLOW_STEP);
  }
}

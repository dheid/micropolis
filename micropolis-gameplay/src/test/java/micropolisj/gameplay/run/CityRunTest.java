package micropolisj.gameplay.run;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.Random;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Test;

class CityRunTest {

  private final Random random = new Random(1);
  private final CityRun run = new CityRun(random);

  @Test
  void aCityStartsWithoutARun() {
    assertThat(run.getState()).isEmpty();
  }

  @Test
  void aRunThatBeganIsHandedOut() {
    run.begin(RunStates.fresh());

    assertThat(run.getState()).contains(RunStates.fresh());
  }

  @Test
  void aRunThatBeganWasFoundedHere() {
    run.begin(RunStates.fresh());

    assertThat(run.isFoundedHere()).isTrue();
  }

  @Test
  void aRunThatAFileBroughtWasNotFoundedHere() {
    run.begin(RunStates.fresh());

    run.setState(RunStates.fresh());

    assertThat(run.isFoundedHere()).isFalse();
  }

  @Test
  void aYearWithoutARunIsForgotten() {
    run.yearClosed(48, 200, 600);

    assertThat(run.getState()).isEmpty();
  }

  @Test
  void aClosedYearJoinsTheRun() {
    run.begin(RunStates.fresh());

    run.yearClosed(48, 200, 600);

    assertThat(run.getState().orElseThrow().years()).containsExactly(new RunYear(200, 600));
  }

  @Test
  void theEvaluationInTheFirstWeekClosesNoYear() {
    run.begin(RunStates.fresh());

    run.yearClosed(0, 0, 500);

    assertThat(run.getState()).contains(RunStates.fresh());
  }

  @Test
  void aPlantedSeedGivesItsSequence() {
    run.plant(5);

    assertThat(random.nextLong()).isEqualTo(new Random(5).nextLong());
  }

  @Test
  void aGeneratorWithoutASeedCannotBePlanted() {
    CityRun unseedable = new CityRun(RandomGenerator.of("L64X128MixRandom"));

    assertThatIllegalStateException().isThrownBy(() -> unseedable.plant(5));
  }
}

package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import org.junit.jupiter.api.Test;

/** How the map measures the time between two steps of the loops. */
class StepClockTest {
  private static final long START = 5_000;
  private static final int STEP = 100;

  private final StepClock clock = new StepClock();

  @Test
  void blendsNothingBeforeTheFirstStep() {
    assertThat(clock.share(START)).isZero();
  }

  @Test
  void blendsNothingBeforeItKnowsTheLengthOfAStep() {
    clock.markStep(START);

    assertThat(clock.share(START + STEP)).isZero();
  }

  @Test
  void startsAStepWithNothingOfTheNextImage() {
    clock.markStep(START);
    clock.markStep(START + STEP);

    assertThat(clock.share(START + STEP)).isZero();
  }

  @Test
  void blendsHalfwayWhenHalfAsMuchTimePassedAsTheLastStepTook() {
    clock.markStep(START);
    clock.markStep(START + STEP);

    assertThat(clock.share(START + STEP + STEP / 2)).isEqualTo(0.5, offset(1e-9));
  }

  @Test
  void takesTheNextImageWhenTheStepIsLate() {
    clock.markStep(START);
    clock.markStep(START + STEP);

    assertThat(clock.share(START + 10 * STEP)).isEqualTo(1.0);
  }

  @Test
  void capsTheLengthOfAStepAfterALongPause() {
    clock.markStep(START);
    clock.markStep(START + 60_000);

    assertThat(clock.share(START + 60_000 + StepClock.MAX_STEP_MILLIS / 2))
        .isEqualTo(0.5, offset(1e-9));
  }

  @Test
  void forgetsTheStepsWhenTheMapIsDrawnAnew() {
    clock.markStep(START);
    clock.markStep(START + STEP);
    clock.reset();

    assertThat(clock.share(START + STEP + STEP / 2)).isZero();
  }
}

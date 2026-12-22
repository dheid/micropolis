package micropolisj.gameplay.building;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Test;

/** The decisions with a band of width 0, the rule STEADY_ZONES. */
class SteadyGrowthDecisionTest {

  private static final int NO_BAND = 0;
  private static final int LOWEST = 0;
  private static final int HIGHEST = 0xffff;

  private static RandomGenerator drawing(int value) {
    return new Random() {
      @Override
      public int nextInt(int bound) {
        return value;
      }
    };
  }

  @Test
  void aPositiveScoreNeverShrinks() {
    assertThat(GrowthDecision.decide(100, /* mayGrow= */ true, NO_BAND, drawing(HIGHEST)))
        .isEqualTo(GrowthDecision.STAY);
  }

  @Test
  void aNegativeScoreNeverGrows() {
    assertThat(GrowthDecision.decide(-100, /* mayGrow= */ true, NO_BAND, drawing(LOWEST)))
        .isEqualTo(GrowthDecision.STAY);
  }

  @Test
  void aPositiveScoreStillGrows() {
    assertThat(GrowthDecision.decide(30_000, /* mayGrow= */ true, NO_BAND, drawing(LOWEST)))
        .isEqualTo(GrowthDecision.GROW);
  }

  @Test
  void aNegativeScoreStillShrinks() {
    assertThat(GrowthDecision.decide(-30_000, /* mayGrow= */ true, NO_BAND, drawing(HIGHEST)))
        .isEqualTo(GrowthDecision.SHRINK);
  }

  @Test
  void aScoreOfZeroStays() {
    assertThat(GrowthDecision.decide(0, /* mayGrow= */ true, NO_BAND, drawing(LOWEST)))
        .isEqualTo(GrowthDecision.STAY);
  }

  @Test
  void aScoreOfZeroDoesNotShrinkEither() {
    assertThat(GrowthDecision.decide(0, /* mayGrow= */ true, NO_BAND, drawing(HIGHEST)))
        .isEqualTo(GrowthDecision.STAY);
  }
}

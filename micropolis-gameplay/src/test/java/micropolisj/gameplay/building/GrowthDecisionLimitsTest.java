package micropolisj.gameplay.building;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Test;

/** The scores next to the limits of the band of 350, where the original draws as before. */
class GrowthDecisionLimitsTest {

  private static final int CLASSIC_BAND = 350;
  private static final int RANDOM_RANGE = 0x10000;

  private static RandomGenerator drawing(int value) {
    return new Random() {
      @Override
      public int nextInt(int bound) {
        return value;
      }
    };
  }

  @Test
  void growsJustAboveTheLowerScoreLimit() {
    assertThat(GrowthDecision.decide(-349, /* mayGrow= */ true, CLASSIC_BAND, drawing(0)))
        .isEqualTo(GrowthDecision.GROW);
  }

  @Test
  void shrinksJustBelowTheUpperScoreLimit() {
    assertThat(GrowthDecision.decide(349, /* mayGrow= */ true, CLASSIC_BAND, drawing(0xffff)))
        .isEqualTo(GrowthDecision.SHRINK);
  }

  @Test
  void drawsOnceAtTheLowerScoreLimit() {
    Random random = new Random(1);
    GrowthDecision.decide(-350, /* mayGrow= */ true, CLASSIC_BAND, random);
    Random expected = new Random(1);
    expected.nextInt(RANDOM_RANGE);

    assertThat(random.nextInt()).isEqualTo(expected.nextInt());
  }

  @Test
  void drawsOnceAtTheUpperScoreLimit() {
    Random random = new Random(1);
    GrowthDecision.decide(350, /* mayGrow= */ true, CLASSIC_BAND, random);
    Random expected = new Random(1);
    expected.nextInt(RANDOM_RANGE);

    assertThat(random.nextInt()).isEqualTo(expected.nextInt());
  }
}

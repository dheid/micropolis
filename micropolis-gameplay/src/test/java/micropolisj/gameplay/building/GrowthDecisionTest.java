package micropolisj.gameplay.building;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Test;

class GrowthDecisionTest {

  private static final int LOWEST = 0;
  private static final int HIGHEST = 0xffff;

  /** A generator that always draws the given value below the bound. */
  private static RandomGenerator drawing(int value) {
    return new Random() {
      @Override
      public int nextInt(int bound) {
        return value;
      }
    };
  }

  @Test
  void growsWhenTheScoreBeatsTheDraw() {
    assertThat(GrowthDecision.decide(0, /* mayGrow= */ true, 350, drawing(LOWEST)))
        .isEqualTo(GrowthDecision.GROW);
  }

  @Test
  void shrinksWhenTheDrawBeatsTheScore() {
    assertThat(GrowthDecision.decide(0, /* mayGrow= */ true, 350, drawing(HIGHEST)))
        .isEqualTo(GrowthDecision.SHRINK);
  }

  @Test
  void staysWhenNeitherSideWins() {
    assertThat(GrowthDecision.decide(0, /* mayGrow= */ true, 350, drawing(0x8000)))
        .isEqualTo(GrowthDecision.STAY);
  }

  @Test
  void neverGrowsAtTheLowerScoreLimit() {
    assertThat(GrowthDecision.decide(-350, /* mayGrow= */ true, 350, drawing(LOWEST)))
        .isEqualTo(GrowthDecision.STAY);
  }

  @Test
  void neverShrinksAtTheUpperScoreLimit() {
    assertThat(GrowthDecision.decide(350, /* mayGrow= */ true, 350, drawing(HIGHEST)))
        .isEqualTo(GrowthDecision.STAY);
  }

  @Test
  void doesNotGrowWhenGrowthIsRuledOut() {
    assertThat(GrowthDecision.decide(1000, /* mayGrow= */ false, 350, drawing(LOWEST)))
        .isEqualTo(GrowthDecision.STAY);
  }

  @Test
  void drawsNoNumberForGrowthThatIsRuledOut() {
    Random random = new Random(1);
    GrowthDecision.decide(1000, /* mayGrow= */ false, 350, random);

    assertThat(random.nextInt()).isEqualTo(new Random(1).nextInt());
  }
}

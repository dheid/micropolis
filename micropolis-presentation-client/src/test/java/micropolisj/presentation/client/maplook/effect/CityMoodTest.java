package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class CityMoodTest {
  private static final float EXACT = 1e-6f;
  private static final CityMood THRIVING = CityMood.forScore(CityMood.BEST_SCORE);
  private static final CityMood FAILING = CityMood.forScore(0);

  @Test
  void isVividAtTheBestScore() {
    assertThat(THRIVING.saturation()).isEqualTo(CityMood.VIVID);
  }

  @Test
  void isPaleAtScoreZero() {
    assertThat(FAILING.saturation()).isEqualTo(CityMood.PALE);
  }

  @Test
  void keepsTheColorsAtTheMiddleScore() {
    assertThat(CityMood.forScore(500).saturation()).isEqualTo(1f);
  }

  @Test
  void isNeutralAtTheMiddleScore() {
    assertThat(CityMood.forScore(500)).isEqualTo(CityMood.NEUTRAL);
  }

  @Test
  void isWarmAtTheBestScore() {
    assertThat(THRIVING.warmth()).isEqualTo(CityMood.WARMTH);
  }

  @Test
  void isCoolAtScoreZero() {
    assertThat(FAILING.warmth()).isEqualTo(-CityMood.WARMTH);
  }

  @Test
  void isLinearBetweenTheMiddleAndTheBest() {
    assertThat(CityMood.forScore(750).saturation())
        .isCloseTo((1f + CityMood.VIVID) / 2, within(EXACT));
  }

  @Test
  void isLinearBetweenScoreZeroAndTheMiddle() {
    assertThat(CityMood.forScore(250).saturation())
        .isCloseTo((1f + CityMood.PALE) / 2, within(EXACT));
  }

  @Test
  void clampsAScoreBeyondTheRange() {
    assertThat(CityMood.forScore(5000)).isEqualTo(THRIVING);
  }

  @Test
  void clampsANegativeScore() {
    assertThat(CityMood.forScore(-30)).isEqualTo(FAILING);
  }
}

package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class CityMoodApproachTest {
  private static final float EXACT = 1e-6f;
  private static final CityMood THRIVING = CityMood.forScore(CityMood.BEST_SCORE);
  private static final CityMood FAILING = CityMood.forScore(0);

  @Test
  void movesTheSaturationByAtMostTheChangePerSecond() {
    CityMood moved = FAILING.approach(THRIVING, 1000);

    assertThat(moved.saturation() - FAILING.saturation())
        .isCloseTo(CityMood.CHANGE_PER_SECOND, within(EXACT));
  }

  @Test
  void movesLessInAShorterTime() {
    CityMood moved = FAILING.approach(THRIVING, 500);

    assertThat(moved.saturation() - FAILING.saturation())
        .isCloseTo(CityMood.CHANGE_PER_SECOND / 2, within(EXACT));
  }

  @Test
  void movesDownwardToo() {
    CityMood moved = THRIVING.approach(FAILING, 1000);

    assertThat(THRIVING.saturation() - moved.saturation())
        .isCloseTo(CityMood.CHANGE_PER_SECOND, within(EXACT));
  }

  @Test
  void movesTheWarmthAlongWithTheSaturation() {
    CityMood moved = FAILING.approach(THRIVING, 1000);

    assertThat(moved.warmth()).isGreaterThan(FAILING.warmth());
  }

  @Test
  void neverOvershootsTheTarget() {
    assertThat(CityMood.NEUTRAL.approach(CityMood.forScore(510), 60_000))
        .isEqualTo(CityMood.forScore(510));
  }

  @Test
  void staysWhereItIsWithoutTime() {
    assertThat(FAILING.approach(THRIVING, 0)).isEqualTo(FAILING);
  }

  @Test
  void staysAtTheTargetOnceItIsThere() {
    assertThat(THRIVING.approach(THRIVING, 1000)).isEqualTo(THRIVING);
  }

  @Test
  void reachesAFarTargetStepByStepNotAtOnce() {
    assertThat(FAILING.approach(THRIVING, 1000)).isNotEqualTo(THRIVING);
  }
}

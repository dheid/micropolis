package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.EnumSet;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class SharedLossFactorTest {
  private static final double TOLERANCE = 1e-9;

  private static double factor(int cityPop, int deltaCityPop) {
    return PopulationFactor.factorOf(
        cityPop, deltaCityPop, EnumSet.of(CityRule.LOSSES_COUNT_BY_SHARE)::contains);
  }

  @Test
  void costsOnlyTheShareThatLeft() {
    assertThat(factor(990, -10)).isCloseTo(0.99, within(TOLERANCE));
  }

  @Test
  void halvesTheScoreOfAHalvedCity() {
    assertThat(factor(500, -500)).isCloseTo(0.5, within(TOLERANCE));
  }

  @Test
  void leavesNothingOfAnAbandonedCity() {
    assertThat(factor(0, -100)).isCloseTo(0.0, within(TOLERANCE));
  }

  @Test
  void rewardsGrowthAsBefore() {
    assertThat(factor(1100, 100)).isCloseTo(1.0 + 100.0 / 1100.0, within(TOLERANCE));
  }

  @Test
  void leavesAStableCityAlone() {
    assertThat(factor(1000, 0)).isCloseTo(1.0, within(TOLERANCE));
  }

  @Test
  void leavesTheFirstEvaluationAlone() {
    assertThat(factor(1000, 1000)).isCloseTo(1.0, within(TOLERANCE));
  }
}

package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.EnumSet;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class PopulationFactorTest {
  private static final double TOLERANCE = 1e-9;

  private static double classicFactor(int cityPop, int deltaCityPop) {
    return PopulationFactor.factorOf(
        cityPop, deltaCityPop, EnumSet.noneOf(CityRule.class)::contains);
  }

  @Test
  void costsFivePercentOnTopOfTheShareThatLeft() {
    assertThat(classicFactor(990, -10)).isCloseTo(0.94, within(TOLERANCE));
  }

  @Test
  void addsTheFlatLossToAHalvedCity() {
    assertThat(classicFactor(500, -500)).isCloseTo(0.45, within(TOLERANCE));
  }

  @Test
  void rewardsGrowthByItsShare() {
    assertThat(classicFactor(1100, 100)).isCloseTo(1.0 + 100.0 / 1100.0, within(TOLERANCE));
  }

  @Test
  void leavesAStableCityAlone() {
    assertThat(classicFactor(1000, 0)).isCloseTo(1.0, within(TOLERANCE));
  }

  @Test
  void leavesTheFirstEvaluationAlone() {
    assertThat(classicFactor(1000, 1000)).isCloseTo(1.0, within(TOLERANCE));
  }
}

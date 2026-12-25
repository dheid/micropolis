package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MeasureRowTest {
  private static int direction(CityMeasure measure, Trend trend) {
    return new MeasureRow(measure, "1", trend).direction();
  }

  @Test
  void pointsDownForCrimeThatGotBetter() {
    assertThat(direction(CityMeasure.CRIME, Trend.BETTER)).isEqualTo(-1);
  }

  @Test
  void pointsUpForPopulationThatGotBetter() {
    assertThat(direction(CityMeasure.POPULATION, Trend.BETTER)).isEqualTo(1);
  }

  @Test
  void pointsUpForTrafficThatGotWorse() {
    assertThat(direction(CityMeasure.TRAFFIC, Trend.WORSE)).isEqualTo(1);
  }

  @Test
  void pointsNowhereWithoutAChange() {
    assertThat(direction(CityMeasure.FUNDS, Trend.UNCHANGED)).isZero();
  }
}

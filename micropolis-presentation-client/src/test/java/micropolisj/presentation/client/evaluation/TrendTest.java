package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TrendTest {
  @Test
  void fallingCrimeIsBetter() {
    assertThat(Trend.between(CityMeasure.CRIME, 80, 60)).isEqualTo(Trend.BETTER);
  }

  @Test
  void fallingPopulationIsWorse() {
    assertThat(Trend.between(CityMeasure.POPULATION, 80, 60)).isEqualTo(Trend.WORSE);
  }

  @Test
  void aValueThatStaysIsUnchanged() {
    assertThat(Trend.between(CityMeasure.FUNDS, 80, 80)).isEqualTo(Trend.UNCHANGED);
  }
}

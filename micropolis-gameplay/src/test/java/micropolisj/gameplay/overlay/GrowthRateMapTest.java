package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GrowthRateMapTest {

  private final GrowthRateMap growth = new GrowthRateMap(16, 16);

  @Test
  void movesAPositiveRateTowardsZero() {
    growth.add(0, 0, 3);

    growth.decay();

    assertThat(growth.getRates().valueAt(0, 0)).isEqualTo(2);
  }

  @Test
  void movesANegativeRateTowardsZero() {
    growth.add(0, 0, -3);

    growth.decay();

    assertThat(growth.getRates().valueAt(0, 0)).isEqualTo(-2);
  }

  @Test
  void limitsAnExtremeRate() {
    growth.add(0, 0, -500);

    growth.decay();

    assertThat(growth.getRates().valueAt(0, 0)).isEqualTo(-200);
  }
}

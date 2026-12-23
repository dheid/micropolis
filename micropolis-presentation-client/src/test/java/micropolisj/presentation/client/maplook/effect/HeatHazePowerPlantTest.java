package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** The warm air above the coal and the nuclear power plant, whose own walls stay straight. */
class HeatHazePowerPlantTest {
  /** The plants are 4 tiles wide and their center lies in the second row. */
  private static final int ROW = 4;

  @Test
  void theTopRowOfACoalPowerPlantIsWarm() {
    assertThat(HeatHaze.heatOf(TileConstants.POWERPLANT - ROW)).isEqualTo(HeatHaze.PLANT_HEAT);
  }

  @Test
  void aCoalPowerPlantIsColdBelowItsTopRow() {
    assertThat(HeatHaze.heatOf(TileConstants.POWERPLANT)).isZero();
  }

  @Test
  void theTopRowOfANuclearPowerPlantIsWarm() {
    assertThat(HeatHaze.heatOf(TileConstants.NUCLEAR - ROW)).isEqualTo(HeatHaze.PLANT_HEAT);
  }

  @Test
  void aNuclearPowerPlantIsColdBelowItsTopRow() {
    assertThat(HeatHaze.heatOf(TileConstants.NUCLEAR)).isZero();
  }

  @Test
  void aFireIsHotterThanAPowerPlant() {
    assertThat(HeatHaze.heatOf(TileConstants.FIRE)).isGreaterThan(HeatHaze.PLANT_HEAT);
  }
}

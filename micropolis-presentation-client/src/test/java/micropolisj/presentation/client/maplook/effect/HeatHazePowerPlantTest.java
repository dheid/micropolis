package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** The warm air above the coal and the nuclear power plant. */
class HeatHazePowerPlantTest {
  /** A tile of the building of the coal power plant that is not its center. */
  private static final int COAL_PLANT_PART = TileConstants.POWERPLANT + 1;

  /** A tile of the building of the nuclear power plant that is not its center. */
  private static final int NUCLEAR_PLANT_PART = TileConstants.NUCLEAR + 1;

  @Test
  void theCenterOfACoalPowerPlantIsWarm() {
    assertThat(HeatHaze.heatOf(TileConstants.POWERPLANT)).isEqualTo(HeatHaze.PLANT_HEAT);
  }

  @Test
  void aPartOfACoalPowerPlantIsWarm() {
    assertThat(HeatHaze.heatOf(COAL_PLANT_PART)).isEqualTo(HeatHaze.PLANT_HEAT);
  }

  @Test
  void theCenterOfANuclearPowerPlantIsWarm() {
    assertThat(HeatHaze.heatOf(TileConstants.NUCLEAR)).isEqualTo(HeatHaze.PLANT_HEAT);
  }

  @Test
  void aPartOfANuclearPowerPlantIsWarm() {
    assertThat(HeatHaze.heatOf(NUCLEAR_PLANT_PART)).isEqualTo(HeatHaze.PLANT_HEAT);
  }

  @Test
  void aFireIsHotterThanAPowerPlant() {
    assertThat(HeatHaze.heatOf(TileConstants.FIRE)).isGreaterThan(HeatHaze.PLANT_HEAT);
  }
}

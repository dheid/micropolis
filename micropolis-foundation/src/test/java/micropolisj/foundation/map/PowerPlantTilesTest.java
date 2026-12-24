package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PowerPlantTilesTest {

  @ParameterizedTest
  @ValueSource(
      chars = {
        TileConstants.POWERPLANT,
        TileConstants.NUCLEAR,
        TileConstants.WIND_PLANT,
        TileConstants.SOLAR_PLANT
      })
  void knowsTheCenterOfEveryPlant(char tile) {
    assertThat(PowerPlantTiles.isCenter(tile)).isTrue();
  }

  @Test
  void rejectsOtherBuildings() {
    assertThat(PowerPlantTiles.isCenter(TileConstants.FIRESTATION)).isFalse();
  }
}

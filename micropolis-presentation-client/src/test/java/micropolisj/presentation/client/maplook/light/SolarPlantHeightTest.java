package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class SolarPlantHeightTest {

  @Test
  void theWholeSolarPlantCastsAShadow() {
    assertThat(TileHeights.heightOf(TileConstants.SOLAR_PLANT - 4)).isPositive();
  }
}

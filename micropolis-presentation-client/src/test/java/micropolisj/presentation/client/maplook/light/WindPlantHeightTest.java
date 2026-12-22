package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class WindPlantHeightTest {

  @Test
  void theWindPlantCastsAShadow() {
    assertThat(TileHeights.heightOf(TileConstants.WIND_PLANT)).isPositive();
  }
}

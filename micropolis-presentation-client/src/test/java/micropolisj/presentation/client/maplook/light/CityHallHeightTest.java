package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class CityHallHeightTest {

  @Test
  void theWholeCityHallCastsAShadow() {
    assertThat(TileHeights.heightOf(TileConstants.CITY_HALL - 4)).isPositive();
  }
}

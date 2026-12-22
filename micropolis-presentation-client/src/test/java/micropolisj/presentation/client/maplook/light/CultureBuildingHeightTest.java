package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class CultureBuildingHeightTest {

  @Test
  void theWholeStageCastsAShadow() {
    assertThat(TileHeights.heightOf(TileConstants.OPEN_AIR_STAGE - 4)).isPositive();
  }

  @Test
  void theTreesOfTheLargeParkCastAShadow() {
    assertThat(TileHeights.heightOf(TileConstants.LARGE_PARK - 4)).isPositive();
  }
}

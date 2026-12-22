package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class MuseumHeightTest {

  @Test
  void theWholeMuseumCastsAShadow() {
    assertThat(TileHeights.heightOf(TileConstants.MUSEUM - 4)).isPositive();
  }
}

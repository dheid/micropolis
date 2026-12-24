package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** How high a sheet without a height picture stands. */
class ShapedLightHeightsTest {
  private static final int FINE_TILE = 32;

  @Test
  void aTileWithoutAHeightPictureIsFlatWhereItsTileIs() {
    assertThat(ShapedLight.pixelsOf(0, FINE_TILE)).isZero();
  }

  @Test
  void theHighestTileIsTwoAndAHalfTilesHighInThePictures() {
    assertThat(ShapedLight.pixelsOf(TileHeights.MAX_HEIGHT, FINE_TILE)).isEqualTo(80);
  }
}

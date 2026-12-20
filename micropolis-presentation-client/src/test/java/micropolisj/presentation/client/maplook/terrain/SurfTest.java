package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.maplook.WaterShimmer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SurfTest {
  private static final int FIRST_SHORE = 5;
  private static final int LAST_SHORE = 20;

  @ParameterizedTest
  @ValueSource(ints = {FIRST_SHORE, 12, LAST_SHORE})
  void aShoreTileHasSurf(int cell) {
    assertThat(Surf.isShore(cell)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(
      ints = {
        TileConstants.DIRT,
        TileConstants.RIVER,
        TileConstants.CHANNEL,
        FIRST_SHORE - 1,
        LAST_SHORE + 1,
        TileConstants.WOODS,
        TileConstants.FLOOD
      })
  void openWaterAndLandHaveNone(int cell) {
    assertThat(Surf.isShore(cell)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {FIRST_SHORE, FIRST_SHORE | TileConstants.PWRBIT})
  void flagsOfTheCellAreIgnored(int cell) {
    assertThat(Surf.isShore(cell)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {FIRST_SHORE, LAST_SHORE})
  void aShoreTileHasTheSurfSurface(int cell) {
    assertThat(Surf.surfaceOf(cell)).isEqualTo(Surf.SURFACE);
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.DIRT, TileConstants.RIVER})
  void otherTilesHaveNoSurface(int cell) {
    assertThat(Surf.surfaceOf(cell)).isEqualTo(WaterShimmer.NONE);
  }

  @Test
  void theSurfaceDiffersFromTheOthersTheShaderKnows() {
    assertThat(Surf.SURFACE)
        .isNotIn(WaterShimmer.NONE, WaterShimmer.OPEN_WATER, WaterShimmer.FLOOD, TreeSway.SURFACE);
  }

  @Test
  void theFoamIsTwoPixelsWide() {
    assertThat(Surf.FOAM_WIDTH).isEqualTo(2);
  }

  @Test
  void theFoamIsNeverFullyOpaque() {
    assertThat(Surf.MAX_FOAM).isEqualTo(0.55f);
  }
}

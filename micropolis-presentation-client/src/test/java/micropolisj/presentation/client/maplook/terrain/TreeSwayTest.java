package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.maplook.WaterShimmer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TreeSwayTest {
  @ParameterizedTest
  @ValueSource(
      ints = {
        TileConstants.WOODS_LOW,
        TileConstants.WOODS,
        TileConstants.WOODS_HIGH,
        TileConstants.WOODS2,
        TileConstants.WOODS5
      })
  void aForestTileSways(int cell) {
    assertThat(TreeSway.isTree(cell)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(
      ints = {
        TileConstants.WOODS_LOW - 1,
        TileConstants.WOODS5 + 1,
        TileConstants.ROADBASE,
        TileConstants.RIVER,
        TileConstants.FOUNTAIN
      })
  void aRoadAHouseAndWaterDoNot(int cell) {
    assertThat(TreeSway.isTree(cell)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.WOODS, TileConstants.WOODS | TileConstants.PWRBIT})
  void flagsOfTheCellAreIgnored(int cell) {
    assertThat(TreeSway.isTree(cell)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.WOODS_LOW, TileConstants.WOODS_HIGH})
  void aForestTileHasTheSwayingSurface(int cell) {
    assertThat(TreeSway.surfaceOf(cell)).isEqualTo(TreeSway.SURFACE);
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.RIVER, TileConstants.ROADBASE})
  void otherTilesHaveNoSurface(int cell) {
    assertThat(TreeSway.surfaceOf(cell)).isEqualTo(WaterShimmer.NONE);
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.WOODS2, TileConstants.WOODS5})
  void aParkStandsStillWithItsPondAndItsBench(int cell) {
    assertThat(TreeSway.surfaceOf(cell)).isEqualTo(WaterShimmer.NONE);
  }

  @ParameterizedTest
  @ValueSource(ints = {WaterShimmer.NONE, WaterShimmer.OPEN_WATER, WaterShimmer.FLOOD})
  void theSurfaceDiffersFromThoseOfWater(int other) {
    assertThat(TreeSway.SURFACE).isNotEqualTo(other);
  }
}

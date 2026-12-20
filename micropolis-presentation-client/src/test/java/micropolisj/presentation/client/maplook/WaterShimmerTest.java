package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class WaterShimmerTest {
  @ParameterizedTest
  @ValueSource(ints = {TileConstants.RIVER, TileConstants.REDGE, TileConstants.CHANNEL})
  void tilesOfWaterOnlyAreOpenWater(int cell) {
    assertThat(WaterShimmer.surfaceOf(cell)).isEqualTo(WaterShimmer.OPEN_WATER);
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.RIVER - 1, TileConstants.CHANNEL + 1})
  void otherTilesHaveNoSurface(int cell) {
    assertThat(WaterShimmer.surfaceOf(cell)).isEqualTo(WaterShimmer.NONE);
  }

  @ParameterizedTest
  @ValueSource(
      ints = {
        TileConstants.FLOOD,
        TileConstants.FLOOD + 1,
        TileConstants.FLOOD + 2,
        TileConstants.FLOOD + 3
      })
  void floodTilesAreFlood(int cell) {
    assertThat(WaterShimmer.surfaceOf(cell)).isEqualTo(WaterShimmer.FLOOD);
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.FLOOD - 1, TileConstants.FLOOD + 4})
  void theTilesAroundTheFloodHaveNoSurface(int cell) {
    assertThat(WaterShimmer.surfaceOf(cell)).isEqualTo(WaterShimmer.NONE);
  }

  @ParameterizedTest
  @CsvSource({"0, 0", "16, 3.1415927", "32, 0", "-1, 6.086836"})
  void phaseRunsOneCircleInACycleOfLoops(int loopFrame, float phase) {
    assertThat(WaterShimmer.phaseOf(loopFrame)).isCloseTo(phase, within(1e-5f));
  }
}

package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SoftBordersTest {
  @ParameterizedTest
  @ValueSource(
      ints = {
        TileConstants.DIRT,
        TileConstants.RIVER,
        TileConstants.REDGE,
        TileConstants.CHANNEL,
        TileConstants.WOODS_LOW,
        TileConstants.WOODS
      })
  void landWoodsAndWaterBend(int cell) {
    assertThat(SoftBorders.bends(cell)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(
      ints = {
        TileConstants.BRWH,
        TileConstants.ROADBASE,
        TileConstants.POWERBASE,
        TileConstants.HRAILROAD,
        TileConstants.WOODS2,
        240,
        423
      })
  void roadsRailsWiresZonesAndParksStayStraight(int cell) {
    assertThat(SoftBorders.bends(cell)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.DIRT, TileConstants.WOODS})
  void flagsDoNotChangeWhatBends(int tile) {
    assertThat(SoftBorders.bends(tile | 0x8000)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.RIVER, TileConstants.DIRT})
  void agreesWithTheGroundVariation(int cell) {
    assertThat(SoftBorders.bends(cell)).isEqualTo(GroundVariation.isNaturalGround(cell));
  }

  @Test
  void aBorderMovesByAFifthOfATileAtMost() {
    assertThat(SoftBorders.MAX_SHIFT).isEqualTo(0.18f);
  }

  @Test
  void theWavesAreSeveralTilesLong() {
    assertThat(SoftBorders.WAVE_TILES).isEqualTo(1.7f);
  }

  @Test
  void theBlendIsNarrowerThanTheShift() {
    assertThat(SoftBorders.BLEND).isEqualTo(0.08f);
  }

  @Test
  void groundFartherFromABorderThanTheReachStaysAsItIs() {
    assertThat(SoftBorders.REACH).isEqualTo(SoftBorders.MAX_SHIFT + SoftBorders.BLEND);
  }
}

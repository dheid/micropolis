package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class WaterDepthTest {
  private static final int FIRST_SHORE = 5;
  private static final int LAST_SHORE = 20;

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.RIVER, TileConstants.REDGE, TileConstants.CHANNEL})
  void openWaterIsWater(int cell) {
    assertThat(WaterDepth.isWater(cell)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {FIRST_SHORE, 12, LAST_SHORE})
  void aShoreIsWater(int cell) {
    assertThat(WaterDepth.isWater(cell)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(
      ints = {
        TileConstants.DIRT,
        TileConstants.WOODS,
        TileConstants.FLOOD,
        TileConstants.HBRIDGE,
        TileConstants.VBRIDGE,
        LAST_SHORE + 1
      })
  void landAndABridgeAreNotWater(int cell) {
    assertThat(WaterDepth.isWater(cell)).isFalse();
  }

  @Test
  void openWaterIsMaskedFully() {
    assertThat(WaterDepth.maskOf(TileConstants.RIVER)).isEqualTo(255);
  }

  @Test
  void aShoreIsMaskedHalf() {
    assertThat(WaterDepth.maskOf(FIRST_SHORE)).isEqualTo(128);
  }

  @Test
  void landIsNotMasked() {
    assertThat(WaterDepth.maskOf(TileConstants.DIRT)).isZero();
  }

  @Test
  void flagsOfTheCellAreIgnored() {
    assertThat(WaterDepth.maskOf(TileConstants.RIVER | TileConstants.PWRBIT)).isEqualTo(255);
  }
}

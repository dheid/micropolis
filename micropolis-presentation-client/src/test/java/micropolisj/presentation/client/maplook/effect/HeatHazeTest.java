package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Which tiles heat the air above them, and how much. */
class HeatHazeTest {
  @Test
  void aFireIsHot() {
    assertThat(HeatHaze.heatOf(TileConstants.FIRE)).isEqualTo(HeatHaze.MAX_HEAT);
  }

  @Test
  void everyImageOfAFireIsEquallyHot() {
    assertThat(HeatHaze.heatOf(TileConstants.FIRE + 5)).isEqualTo(HeatHaze.MAX_HEAT);
  }

  @Test
  void aHouseIsCold() {
    assertThat(HeatHaze.heatOf(TileConstants.LHTHR)).isZero();
  }

  @Test
  void dirtIsCold() {
    assertThat(HeatHaze.heatOf(TileConstants.DIRT)).isZero();
  }

  @Test
  void rubbleIsCold() {
    assertThat(HeatHaze.heatOf(TileConstants.RUBBLE)).isZero();
  }

  @Test
  void aFireStationIsCold() {
    assertThat(HeatHaze.heatOf(TileConstants.FIRESTATION)).isZero();
  }

  @Test
  void ignoresTheStatusBitsOfATile() {
    assertThat(HeatHaze.heatOf(TileConstants.FIRE | TileConstants.PWRBIT))
        .isEqualTo(HeatHaze.MAX_HEAT);
  }

  @Test
  void aNumberThatIsNoTileIsCold() {
    assertThat(HeatHaze.heatOf(-1)).isZero();
  }
}

package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UpscaleChoiceTest {
  @ParameterizedTest
  @ValueSource(ints = {TileConstants.WOODS_LOW, 30, TileConstants.WOODS5})
  void leavesTheDitheredWoodsToSharpBilinear(int tile) {
    assertThat(UpscaleChoice.isUpscaled(tile)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(
      ints = {
        TileConstants.DIRT,
        TileConstants.RIVER,
        TileConstants.WOODS_LOW - 1,
        TileConstants.WOODS5 + 1,
        TileConstants.ROADBASE,
        TileConstants.HOUSE
      })
  void upscalesWaterShoresRoadsAndBuildings(int tile) {
    assertThat(UpscaleChoice.isUpscaled(tile)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.PWRBIT, 1024, TileConstants.ALLBITS})
  void ignoresTheFlagsOfATile(int flag) {
    assertThat(UpscaleChoice.isUpscaled(TileConstants.WOODS_LOW | flag)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.DIRT, TileConstants.RIVER, TileConstants.ROADBASE})
  void marksAnUpscaledTileInTheMask(int tile) {
    assertThat(UpscaleChoice.maskOf(tile)).isEqualTo(UpscaleChoice.UPSCALED_MASK);
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.WOODS_LOW, TileConstants.WOODS5})
  void leavesTheMaskOfTheWoodsEmpty(int tile) {
    assertThat(UpscaleChoice.maskOf(tile)).isZero();
  }

  @ParameterizedTest
  @ValueSource(doubles = {24, 32, 64.5})
  void upscalesFromTilesOfTwentyFourScreenPixels(double tileSize) {
    assertThat(UpscaleChoice.isUpscaledAt(tileSize)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(doubles = {23.9, 16, 4})
  void keepsSharpBilinearBelowTilesOfTwentyFourScreenPixels(double tileSize) {
    assertThat(UpscaleChoice.isUpscaledAt(tileSize)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(doubles = {0, -1, Double.NaN})
  void refusesATileWithoutSize(double tileSize) {
    assertThatThrownBy(() -> UpscaleChoice.isUpscaledAt(tileSize))
        .isInstanceOf(IllegalArgumentException.class);
  }
}

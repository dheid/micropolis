package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GroundVariationTest {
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
  void landWoodsAndWaterAreNaturalGround(int cell) {
    assertThat(GroundVariation.isNaturalGround(cell)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.RUBBLE, TileConstants.FLOOD, TileConstants.BRWH, 240, 423})
  void rubbleFloodRoadsAndHousesAreNot(int cell) {
    assertThat(GroundVariation.isNaturalGround(cell)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.WOODS2, TileConstants.WOODS5})
  void aParkIsBuiltAndNotNatural(int cell) {
    assertThat(GroundVariation.isNaturalGround(cell)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.DIRT, TileConstants.WOODS})
  void flagsDoNotChangeTheKindOfGround(int tile) {
    assertThat(GroundVariation.isNaturalGround(tile | 0x8000)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.DIRT, TileConstants.RIVER})
  void maskIsFullOnNaturalGround(int cell) {
    assertThat(GroundVariation.maskOf(cell)).isEqualTo(255);
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.RUBBLE, 423})
  void maskIsEmptyElsewhere(int cell) {
    assertThat(GroundVariation.maskOf(cell)).isZero();
  }
}

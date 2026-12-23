package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.maplook.UpscaleChoice;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The effects of the map treat the ends of woods as they treat all woods. */
class WoodEndsLookTest {
  @ParameterizedTest
  @ValueSource(ints = {TileConstants.WOOD_ENDS, TileConstants.LAST_WOOD_END})
  void anEndSwaysLikeTheWoodItBelongsTo(int cell) {
    assertThat(TreeSway.surfaceOf(cell)).isEqualTo(TreeSway.SURFACE);
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.WOOD_ENDS, TileConstants.LAST_WOOD_END})
  void anEndIsNaturalGround(int cell) {
    assertThat(GroundVariation.isNaturalGround(cell)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.WOOD_ENDS, TileConstants.LAST_WOOD_END})
  void anEndIsNotUpscaled(int cell) {
    assertThat(UpscaleChoice.isUpscaled(cell)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.WOOD_ENDS - 1, TileConstants.LAST_WOOD_END + 1})
  void theNumbersBesideTheEndsAreNoWoods(int cell) {
    assertThat(TreeSway.isTree(cell)).isFalse();
  }
}

package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class MiniMapWaterTest {
  @Test
  void findsOpenWater() {
    assertThat(MiniMapWater.isIn(new UniformTiles(TileConstants.RIVER))).isTrue();
  }

  @Test
  void findsNoWaterOnBareGround() {
    assertThat(MiniMapWater.isIn(new UniformTiles(TileConstants.DIRT))).isFalse();
  }
}

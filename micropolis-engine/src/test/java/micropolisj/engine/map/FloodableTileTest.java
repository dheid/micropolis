package micropolisj.engine.map;

import static micropolisj.engine.map.TileConstants.ROADBASE;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FloodableTileTest {

  @Test
  void floodsDirt() {
    assertThat(TileConstants.isFloodable(TileConstants.DIRT)).isTrue();
  }

  @Test
  void doesNotFloodABridge() {
    assertThat(TileConstants.isFloodable(ROADBASE)).isFalse();
  }
}

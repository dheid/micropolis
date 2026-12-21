package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MapViewTargetTest {
  private final MapView view = MapViews.sized(120, 100, 16, 200, 160);

  @Test
  void targetsItsTileSizeWhenNothingGlides() {
    assertThat(view.getTargetTileSize()).isEqualTo(16);
  }
}

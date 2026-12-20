package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** Whether open water is in view, so that the mirror of the lights needs frames. */
class WaterWatchTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 10;

  private final SmokeMap map = new SmokeMap(4 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(4 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final WaterWatch watch = new WaterWatch();

  WaterWatchTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void seesNoWaterInADryView() {
    assertThat(watch.isWaterInView(map, view)).isFalse();
  }

  @Test
  void seesWaterInView() {
    map.set(5, 5, TileConstants.RIVER);

    assertThat(watch.isWaterInView(map, view)).isTrue();
  }

  @Test
  void seesNoWaterBesideTheView() {
    map.set(VIEW_TILES + 1, 5, TileConstants.RIVER);

    assertThat(watch.isWaterInView(map, view)).isFalse();
  }
}

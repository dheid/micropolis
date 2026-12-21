package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** Whether the light of a fire reaches the view, so that the glow needs frames. */
class FireWatchTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 10;

  private final SmokeMap map = new SmokeMap(4 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(4 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final FireWatch watch = new FireWatch();

  FireWatchTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void seesNoLightInACityWithoutFire() {
    assertThat(watch.isLightingView(map, view)).isFalse();
  }

  @Test
  void seesTheLightOfAFireInView() {
    map.set(5, 5, TileConstants.FIRE);

    assertThat(watch.isLightingView(map, view)).isTrue();
  }

  @Test
  void seesNoLightOfRubble() {
    map.set(5, 5, TileConstants.RUBBLE);

    assertThat(watch.isLightingView(map, view)).isFalse();
  }

  @Test
  void seesTheLightOfAFireJustBesideTheView() {
    map.set(VIEW_TILES + 1, 5, TileConstants.FIRE);

    assertThat(watch.isLightingView(map, view)).isTrue();
  }

  @Test
  void seesNoLightOfAFarFire() {
    map.set(VIEW_TILES + 4, 5, TileConstants.FIRE);

    assertThat(watch.isLightingView(map, view)).isFalse();
  }
}

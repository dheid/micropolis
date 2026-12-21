package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** Whether the glow of radioactive tiles reaches the view, so that it needs frames. */
class RadiationWatchTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 10;

  private final SmokeMap map = new SmokeMap(4 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(4 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final RadiationWatch watch = new RadiationWatch();

  RadiationWatchTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void seesNoGlowInACityWithoutRadiation() {
    assertThat(watch.isGlowingInView(map, view)).isFalse();
  }

  @Test
  void seesTheGlowOfARadioactiveTileInView() {
    map.set(5, 5, TileConstants.RADTILE);

    assertThat(watch.isGlowingInView(map, view)).isTrue();
  }

  @Test
  void seesTheGlowOfATileJustBesideTheView() {
    map.set(VIEW_TILES + 1, 5, TileConstants.RADTILE);

    assertThat(watch.isGlowingInView(map, view)).isTrue();
  }

  @Test
  void seesNoGlowOfAFarTile() {
    map.set(VIEW_TILES + 4, 5, TileConstants.RADTILE);

    assertThat(watch.isGlowingInView(map, view)).isFalse();
  }
}

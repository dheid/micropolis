package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** Whether a tile that blends is in view, so that the map needs frames between two steps. */
class BlendWatchTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 10;
  private static final int SMOKE = 884;
  private static final int ROAD_WITH_CARS = 93;

  private final SmokeMap map = new SmokeMap(4 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(4 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final BlendWatch watch = new BlendWatch();

  BlendWatchTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void seesNothingToBlendInAQuietView() {
    assertThat(watch.isBlendingInView(map, view)).isFalse();
  }

  @Test
  void seesSmokeInView() {
    map.set(5, 5, SMOKE);

    assertThat(watch.isBlendingInView(map, view)).isTrue();
  }

  @Test
  void seesNothingToBlendInARoadWithCars() {
    map.set(5, 5, ROAD_WITH_CARS);

    assertThat(watch.isBlendingInView(map, view)).isFalse();
  }

  @Test
  void seesNoSmokeBesideTheView() {
    map.set(VIEW_TILES + 1, 5, SMOKE);

    assertThat(watch.isBlendingInView(map, view)).isFalse();
  }
}

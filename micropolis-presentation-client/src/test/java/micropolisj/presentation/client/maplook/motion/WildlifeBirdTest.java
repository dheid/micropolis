package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** Whether the tile that is asked about has a bird over it. */
class WildlifeBirdTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;

  private final SmokeMap map =
      new SmokeMap(2 * VIEW_TILES, VIEW_TILES).set(5, 5, TileConstants.RIVER);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final Wildlife wildlife = new Wildlife(() -> map, view, FixedRandom.LOWEST);

  WildlifeBirdTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  /** A flock starts over the water and reaches half of its way, along the row eastwards. */
  private void flyHalfTheWay() {
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);
    wildlife.advance(Wildlife.FLOCK_MILLIS / 2);
  }

  @Test
  void findsTheLeadingBird() {
    flyHalfTheWay();

    assertThat(wildlife.isBirdAt(5 + Wildlife.FLOCK_TILES / 2, 5)).isTrue();
  }

  @Test
  void findsNoBirdFarFromTheFlock() {
    flyHalfTheWay();

    assertThat(wildlife.isBirdAt(5, 15)).isFalse();
  }

  @Test
  void findsNoBirdWhileNoneFlies() {
    assertThat(wildlife.isBirdAt(5, 5)).isFalse();
  }
}

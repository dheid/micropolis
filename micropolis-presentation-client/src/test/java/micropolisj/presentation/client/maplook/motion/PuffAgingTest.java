package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** How a puff of smoke looks while it ages. */
class PuffAgingTest {
  private static final int COAL_SMOKE = 916;
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final int SECOND = 1000;

  private final SmokeMap map = new SmokeMap(VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final ChimneySmoke smoke = new ChimneySmoke(() -> map, view, new Random(1));

  PuffAgingTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
    map.set(5, 5, COAL_SMOKE);
    smoke.advance(ChimneySmoke.PUFF_MILLIS);
  }

  @Test
  void raisesAPuffAsItAges() {
    float younger = oldestPuffAfter(SECOND).y();

    assertThat(oldestPuffAfter(SECOND).y()).isLessThan(younger);
  }

  @Test
  void fadesAPuffAsItAges() {
    int younger = oldestPuffAfter(SECOND).alpha();

    assertThat(oldestPuffAfter(SECOND).alpha()).isLessThan(younger);
  }

  @Test
  void growsAPuffAsItAges() {
    float younger = oldestPuffAfter(SECOND).size();

    assertThat(oldestPuffAfter(SECOND).size()).isGreaterThan(younger);
  }

  @Test
  void removesAPuffAfterItsLife() {
    map.set(5, 5, TileConstants.DIRT);

    smoke.advance(ChimneySmoke.LIFE_MILLIS);

    assertThat(PuffList.puffsOf(smoke)).isEmpty();
  }

  /** The first puff of the chimney, {@code millis} later than when this was last called. */
  private Puff oldestPuffAfter(int millis) {
    smoke.advance(millis);
    return PuffList.puffsOf(smoke).get(0);
  }
}

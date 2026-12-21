package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.random.RandomGenerator;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The flocks of birds that cross woods and water in view. */
class WildlifeTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final int FIRST_MINUTE = 60_000;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);

  WildlifeTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private Wildlife wildlife(RandomGenerator random) {
    return new Wildlife(() -> map, view, random);
  }

  private static List<Puff> birds(Wildlife wildlife) {
    return PuffList.puffsOf(wildlife);
  }

  @Test
  void startsAFlockOverWoodsWithinTheFirstMinute() {
    map.set(5, 5, TileConstants.WOODS);
    Wildlife wildlife = wildlife(FixedRandom.HIGHEST);

    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS + Wildlife.FLOCK_PAUSE_MILLIS / 2);

    assertThat(birds(wildlife)).hasSize(Wildlife.FLOCK_SIZE);
  }

  @Test
  void startsAFlockOverWater() {
    map.set(5, 5, TileConstants.RIVER);
    Wildlife wildlife = wildlife(FixedRandom.LOWEST);

    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);

    assertThat(birds(wildlife)).hasSize(Wildlife.FLOCK_SIZE);
  }

  @Test
  void startsNoFlockBeforeTheShortestPause() {
    map.set(5, 5, TileConstants.WOODS);
    Wildlife wildlife = wildlife(FixedRandom.LOWEST);

    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2 - 1);

    assertThat(birds(wildlife)).isEmpty();
  }

  @Test
  void startsNoFlockOverRoadsOnly() {
    map.set(5, 5, TileConstants.ROADBASE);
    Wildlife wildlife = wildlife(FixedRandom.LOWEST);

    wildlife.advance(FIRST_MINUTE);

    assertThat(birds(wildlife)).isEmpty();
  }

  @Test
  void startsNoFlockOverWoodsOutOfView() {
    map.set(VIEW_TILES + 5, 5, TileConstants.WOODS);
    Wildlife wildlife = wildlife(FixedRandom.LOWEST);

    wildlife.advance(FIRST_MINUTE);

    assertThat(birds(wildlife)).isEmpty();
  }
}

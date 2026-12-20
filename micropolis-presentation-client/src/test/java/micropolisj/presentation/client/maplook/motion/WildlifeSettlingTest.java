package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The birds need no frame while there is no place for a flock and none flies. */
class WildlifeSettlingTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final Wildlife wildlife = new Wildlife(() -> map, view, FixedRandom.LOWEST);

  WildlifeSettlingTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void isSettledWithoutWoodsAndWater() {
    assertThat(wildlife.isSettled()).isTrue();
  }

  @Test
  void isSettledWhileWoodsAreInViewAndNoFlockFlies() {
    map.set(5, 5, TileConstants.WOODS);

    assertThat(wildlife.isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileAFlockFlies() {
    map.set(5, 5, TileConstants.WOODS);
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);

    assertThat(wildlife.isSettled()).isFalse();
  }

  @Test
  void saysWhenTheNextFlockIsDue() {
    assertThat(wildlife.nextChangeInMillis()).hasValue(Wildlife.FLOCK_PAUSE_MILLIS / 2);
  }

  @Test
  void countsTheDueTimeDownAsTimePasses() {
    wildlife.advance(4000);

    assertThat(wildlife.nextChangeInMillis()).hasValue(Wildlife.FLOCK_PAUSE_MILLIS / 2 - 4000);
  }

  @Test
  void saysNothingIsDueWhileAFlockFlies() {
    map.set(5, 5, TileConstants.WOODS);
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);

    assertThat(wildlife.nextChangeInMillis()).isEmpty();
  }

  @Test
  void startsTheFlockWhenTheDueTimeHasPassed() {
    map.set(5, 5, TileConstants.WOODS);

    wildlife.advance((int) wildlife.nextChangeInMillis().getAsLong());

    assertThat(wildlife.isSettled()).isFalse();
  }

  @Test
  void isDueAgainAfterAPauseWithoutPlaceForAFlock() {
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);

    assertThat(wildlife.nextChangeInMillis()).hasValue(Wildlife.FLOCK_PAUSE_MILLIS / 2);
  }

  @Test
  void isNotSettledWhileAFlockFliesOverAClearedView() {
    map.set(5, 5, TileConstants.WOODS);
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);
    map.set(5, 5, 0);

    assertThat(wildlife.isSettled()).isFalse();
  }

  @Test
  void isSettledOnceTheFlockIsGoneFromAClearedView() {
    map.set(5, 5, TileConstants.WOODS);
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);
    map.set(5, 5, 0);
    wildlife.advance(Wildlife.FLOCK_MILLIS);

    assertThat(wildlife.isSettled()).isTrue();
  }
}

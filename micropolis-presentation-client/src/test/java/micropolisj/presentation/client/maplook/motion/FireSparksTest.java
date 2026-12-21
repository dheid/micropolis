package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The sparks that rise from the fires in view. */
class FireSparksTest {
  private static final int FIRE = TileConstants.FIRE;
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final FireSparks sparks = new FireSparks(() -> map, view, new Random(1));

  FireSparksTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private List<Puff> sparksNow() {
    return PuffList.puffsOf(sparks);
  }

  @Test
  void sendsASparkFromAFireAfterTheInterval() {
    map.set(5, 5, FIRE);

    sparks.advance(FireSparks.SPARK_MILLIS);

    assertThat(sparksNow()).hasSize(1);
  }

  @Test
  void sendsNoSparkFromRubble() {
    map.set(5, 5, TileConstants.RUBBLE);

    sparks.advance(FireSparks.SPARK_MILLIS);

    assertThat(sparksNow()).isEmpty();
  }

  @Test
  void sendsASparkFromEveryImageOfTheFireLoop() {
    map.set(5, 5, FIRE + 5);

    sparks.advance(FireSparks.SPARK_MILLIS);

    assertThat(sparksNow()).hasSize(1);
  }

  @Test
  void sendsASparkEveryIntervalFromTheSameFire() {
    map.set(5, 5, FIRE);

    for (int i = 0; i < 3; i++) {
      sparks.advance(FireSparks.SPARK_MILLIS);
    }

    assertThat(sparksNow()).hasSize(3);
  }

  @Test
  void letsOnlyTheNearestFiresSendSparks() {
    for (int i = 0; i < 100; i++) {
      map.set(5 + i % 10, 5 + i / 10, FIRE);
    }

    sparks.advance(FireSparks.SPARK_MILLIS);

    assertThat(sparksNow()).hasSize(FireSparks.MAX_FIRES);
  }

  @Test
  void sendsNoSparkFromAFireOutOfView() {
    map.set(VIEW_TILES + 5, 5, FIRE);

    sparks.advance(FireSparks.SPARK_MILLIS);

    assertThat(sparksNow()).isEmpty();
  }

  @Test
  void sendsSparksFromAFireThatScrollsIntoView() {
    map.set(VIEW_TILES + 5, 5, FIRE);
    view.scrollBy(VIEW_TILES * TILE_SIZE, 0);

    sparks.advance(FireSparks.SPARK_MILLIS);

    assertThat(sparksNow()).hasSize(1);
  }
}

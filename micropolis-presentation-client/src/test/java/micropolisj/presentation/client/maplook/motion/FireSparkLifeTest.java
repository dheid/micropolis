package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** How a spark rises, fades and dies out. */
class FireSparkLifeTest {
  private static final int FIRE = TileConstants.FIRE;
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final FireSparks sparks = new FireSparks(() -> map, view, new Random(1));

  FireSparkLifeTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private List<Puff> sparksNow() {
    return PuffList.puffsOf(sparks);
  }

  @Test
  void aSparkRises() {
    map.set(5, 5, FIRE);
    sparks.advance(FireSparks.SPARK_MILLIS);
    float before = sparksNow().get(0).y();

    sparks.advance(FireSparks.SPARK_MILLIS / 2);

    assertThat(sparksNow().get(0).y()).isLessThan(before);
  }

  @Test
  void aSparkFades() {
    map.set(5, 5, FIRE);
    sparks.advance(FireSparks.SPARK_MILLIS);
    int before = sparksNow().get(0).alpha();

    sparks.advance(FireSparks.SPARK_MILLIS / 2);

    assertThat(sparksNow().get(0).alpha()).isLessThan(before);
  }

  @Test
  void aSparkIsWarmColored() {
    map.set(5, 5, FIRE);
    sparks.advance(FireSparks.SPARK_MILLIS);

    int rgb = sparksNow().get(0).argb();

    assertThat(rgb >> 16 & 0xFF).isGreaterThan(rgb & 0xFF);
  }

  @Test
  void sparksDieOutAfterTheirLifeOnceTheFireIsOut() {
    map.set(5, 5, FIRE);
    sparks.advance(FireSparks.SPARK_MILLIS);
    map.set(5, 5, TileConstants.RUBBLE);

    sparks.advance(FireSparks.LIFE_MILLIS);

    assertThat(sparksNow()).isEmpty();
  }

  @Test
  void showsNothingInAViewWithoutSize() {
    map.set(5, 5, FIRE);
    sparks.advance(FireSparks.SPARK_MILLIS);
    view.resize(0, 0);

    assertThat(sparksNow()).isEmpty();
  }
}

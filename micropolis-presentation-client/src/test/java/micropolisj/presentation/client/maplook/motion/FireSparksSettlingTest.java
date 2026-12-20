package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The sparks needs no frame while no fire is in view and no spark is left. */
class FireSparksSettlingTest {
  private static final int FIRE = TileConstants.FIRE;
  private static final int DIRT = 0;
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final FireSparks sparks = new FireSparks(() -> map, view, new Random(1));

  FireSparksSettlingTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void isSettledWithoutFires() {
    assertThat(sparks.isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileAFireIsInView() {
    map.set(5, 5, FIRE);

    assertThat(sparks.isSettled()).isFalse();
  }

  @Test
  void isSettledForAFireOutOfView() {
    map.set(VIEW_TILES + 5, 5, FIRE);

    assertThat(sparks.isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileASparkLivesAfterTheFireIsGone() {
    map.set(5, 5, FIRE);
    sparks.advance(FireSparks.SPARK_MILLIS);
    map.set(5, 5, DIRT);

    assertThat(sparks.isSettled()).isFalse();
  }

  @Test
  void isSettledOnceTheLastSparkIsGone() {
    map.set(5, 5, FIRE);
    sparks.advance(FireSparks.SPARK_MILLIS);
    map.set(5, 5, DIRT);
    sparks.advance(FireSparks.LIFE_MILLIS);

    assertThat(sparks.isSettled()).isTrue();
  }
}

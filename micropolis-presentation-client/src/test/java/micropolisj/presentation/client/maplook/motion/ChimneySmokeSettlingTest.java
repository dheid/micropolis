package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The smoke needs no frame while no chimney is in view and no puff is left. */
class ChimneySmokeSettlingTest {
  private static final int COAL_SMOKE = 916;
  private static final int DIRT = 0;
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final ChimneySmoke smoke = new ChimneySmoke(() -> map, view, new Random(1));

  ChimneySmokeSettlingTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void isSettledWithoutChimneys() {
    assertThat(smoke.isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileAChimneyIsInView() {
    map.set(5, 5, COAL_SMOKE);

    assertThat(smoke.isSettled()).isFalse();
  }

  @Test
  void isSettledForAChimneyOutOfView() {
    map.set(VIEW_TILES + 5, 5, COAL_SMOKE);

    assertThat(smoke.isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileAPoweredFactoryWithoutASmokeLoopIsInView() {
    map.set(5, 5, 634).power(5, 5).set(6, 4, 632);

    assertThat(smoke.isSettled()).isFalse();
  }

  @Test
  void isNotSettledWhileAPuffLivesAfterTheChimneyIsGone() {
    map.set(5, 5, COAL_SMOKE);
    smoke.advance(ChimneySmoke.PUFF_MILLIS);
    map.set(5, 5, DIRT);

    assertThat(smoke.isSettled()).isFalse();
  }

  @Test
  void isSettledOnceTheLastPuffIsGone() {
    map.set(5, 5, COAL_SMOKE);
    smoke.advance(ChimneySmoke.PUFF_MILLIS);
    map.set(5, 5, DIRT);
    smoke.advance(ChimneySmoke.LIFE_MILLIS);

    assertThat(smoke.isSettled()).isTrue();
  }
}

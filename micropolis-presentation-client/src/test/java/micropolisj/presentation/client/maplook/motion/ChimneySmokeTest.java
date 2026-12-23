package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The smoke of the chimneys in view. */
class ChimneySmokeTest {
  private static final int COAL_SMOKE = 916;
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final ChimneySmoke smoke = new ChimneySmoke(() -> map, view, new Random(1));

  ChimneySmokeTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void sendsAPuffFromACoalPowerPlantAfterTheInterval() {
    map.set(5, 5, COAL_SMOKE);

    smoke.advance(ChimneySmoke.PUFF_MILLIS);

    assertThat(PuffList.puffsOf(smoke)).hasSize(1);
  }

  @Test
  void sendsNoPuffFromAResidentialZone() {
    map.set(5, 5, TileConstants.RZB);

    smoke.advance(ChimneySmoke.PUFF_MILLIS);

    assertThat(PuffList.puffsOf(smoke)).isEmpty();
  }

  @Test
  void sendsAPuffFromAPoweredFactoryWithoutASmokeLoop() {
    map.set(5, 5, 634).power(5, 5).set(6, 4, 632);

    smoke.advance(ChimneySmoke.PUFF_MILLIS);

    assertThat(PuffList.puffsOf(smoke)).hasSize(1);
  }

  @Test
  void letsOnlyTheNearestChimneysSendPuffs() {
    for (int i = 0; i < 100; i++) {
      map.set(5 + i % 10, 5 + i / 10, COAL_SMOKE);
    }

    smoke.advance(ChimneySmoke.PUFF_MILLIS);

    assertThat(PuffList.puffsOf(smoke)).hasSize(ChimneySmoke.MAX_CHIMNEYS);
  }

  @Test
  void sendsNoPuffFromAChimneyOutOfView() {
    map.set(VIEW_TILES + 5, 5, COAL_SMOKE);

    smoke.advance(ChimneySmoke.PUFF_MILLIS);

    assertThat(PuffList.puffsOf(smoke)).isEmpty();
  }

  @Test
  void sendsPuffsFromAChimneyThatScrollsIntoView() {
    map.set(VIEW_TILES + 5, 5, COAL_SMOKE);
    view.scrollBy(VIEW_TILES * TILE_SIZE, 0);

    smoke.advance(ChimneySmoke.PUFF_MILLIS);

    assertThat(PuffList.puffsOf(smoke)).hasSize(1);
  }

  @Test
  void sendsAPuffEveryIntervalFromTheSameChimney() {
    map.set(5, 5, COAL_SMOKE);

    for (int i = 0; i < 3; i++) {
      smoke.advance(ChimneySmoke.PUFF_MILLIS);
    }

    assertThat(PuffList.puffsOf(smoke)).hasSize(3);
  }
}

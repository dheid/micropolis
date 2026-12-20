package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The flashes need no frame while no game is in view and no flash is shown. */
class StadiumFlashesSettlingTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final StadiumFlashes flashes = new StadiumFlashes(() -> map, view, FixedRandom.LOWEST);

  StadiumFlashesSettlingTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void isSettledWithoutAGame() {
    assertThat(flashes.isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileAGameIsInView() {
    map.set(11, 10, TileConstants.FOOTBALLGAME1);

    assertThat(flashes.isSettled()).isFalse();
  }

  @Test
  void isSettledForAGameOutOfView() {
    map.set(VIEW_TILES + 5, 10, TileConstants.FOOTBALLGAME1);

    assertThat(flashes.isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileAFlashIsShownAfterTheGame() {
    map.set(11, 10, TileConstants.FOOTBALLGAME1);
    flashes.advance(StadiumFlashes.SLOT_MILLIS);
    map.set(11, 10, 0);

    assertThat(flashes.isSettled()).isFalse();
  }

  @Test
  void isSettledOnceTheLastFlashIsGone() {
    map.set(11, 10, TileConstants.FOOTBALLGAME1);
    flashes.advance(StadiumFlashes.SLOT_MILLIS);
    map.set(11, 10, 0);
    flashes.advance(1);

    assertThat(flashes.isSettled()).isTrue();
  }
}

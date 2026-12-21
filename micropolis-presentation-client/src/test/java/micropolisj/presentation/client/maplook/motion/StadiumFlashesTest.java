package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The camera flashes in the stands of a stadium that shows a game. */
class StadiumFlashesTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final int GAME_COLUMN = 11;
  private static final int GAME_ROW = 10;
  private static final int SECOND = 1000;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final StadiumFlashes flashes = new StadiumFlashes(() -> map, view, FixedRandom.LOWEST);

  StadiumFlashesTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private void startGame() {
    map.set(GAME_COLUMN, GAME_ROW, TileConstants.FOOTBALLGAME1);
    map.set(GAME_COLUMN, GAME_ROW + 1, TileConstants.FOOTBALLGAME2);
  }

  private List<Puff> flashesNow() {
    return PuffList.puffsOf(flashes);
  }

  @Test
  void flashesInAStadiumThatShowsAGame() {
    startGame();

    flashes.advance(StadiumFlashes.SLOT_MILLIS);

    assertThat(flashesNow()).hasSize(1);
  }

  @Test
  void neverFlashesInAnEmptyStadium() {
    map.set(GAME_COLUMN - 1, GAME_ROW, TileConstants.STADIUM);

    flashes.advance(SECOND);

    assertThat(flashesNow()).isEmpty();
  }

  @Test
  void neverFlashesInAFullStadiumWithoutAGame() {
    map.set(GAME_COLUMN - 1, GAME_ROW, TileConstants.FULLSTADIUM);

    flashes.advance(SECOND);

    assertThat(flashesNow()).isEmpty();
  }

  @Test
  void neverFlashesInAStadiumOutOfView() {
    map.set(VIEW_TILES + 5, GAME_ROW, TileConstants.FOOTBALLGAME1);

    flashes.advance(SECOND);

    assertThat(flashesNow()).isEmpty();
  }
}

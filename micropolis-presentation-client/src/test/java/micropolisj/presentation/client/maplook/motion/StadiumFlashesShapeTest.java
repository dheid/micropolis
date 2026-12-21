package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The look and the rate of the camera flashes. */
class StadiumFlashesShapeTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final int GAME_COLUMN = 11;
  private static final int GAME_ROW = 10;
  private static final int SECOND = 1000;
  private static final int STEP_MILLIS = 10;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final StadiumFlashes flashes = new StadiumFlashes(() -> map, view, FixedRandom.LOWEST);

  StadiumFlashesShapeTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private void startGame() {
    map.set(GAME_COLUMN, GAME_ROW, TileConstants.FOOTBALLGAME1);
    map.set(GAME_COLUMN, GAME_ROW + 1, TileConstants.FOOTBALLGAME2);
  }

  private List<Puff> flashesNow() {
    return PuffList.puffsOf(flashes);
  }

  private int flashesInASecond() {
    int shown = 0;
    for (int step = 0; step < SECOND / STEP_MILLIS; step++) {
      flashes.advance(STEP_MILLIS);
      shown += flashesNow().size();
    }
    return shown;
  }

  @Test
  void flashesAtMostThreeTimesASecond() {
    startGame();

    assertThat(flashesInASecond()).isBetween(1, StadiumFlashes.FLASHES_PER_SECOND);
  }

  @Test
  void showsAFlashForOneFrameOnly() {
    startGame();
    flashes.advance(StadiumFlashes.SLOT_MILLIS);

    flashes.advance(1);

    assertThat(flashesNow()).isEmpty();
  }

  @Test
  void flashesInTheStandsAndNeverOverTheWholeStadium() {
    startGame();
    flashes.advance(StadiumFlashes.SLOT_MILLIS);

    float edge = StadiumFlashes.FLASH_SIZE / 16f * TILE_SIZE / (VIEW_TILES * TILE_SIZE);
    float left = (GAME_COLUMN - 2) / (float) VIEW_TILES;
    float right = (GAME_COLUMN + 2) / (float) VIEW_TILES;
    assertThat(flashesNow().get(0).x()).isBetween(left - edge, right);
  }

  @Test
  void flashesWhite() {
    startGame();
    flashes.advance(StadiumFlashes.SLOT_MILLIS);

    assertThat(flashesNow().get(0).argb()).isEqualTo(0xFFFFFFFF);
  }

  @Test
  void flashesAtTheSameTimesForTheSameSeed() {
    startGame();
    StadiumFlashes twin = new StadiumFlashes(() -> map, view, FixedRandom.LOWEST);
    flashes.advance(StadiumFlashes.SLOT_MILLIS);
    twin.advance(StadiumFlashes.SLOT_MILLIS);

    assertThat(PuffList.puffsOf(twin)).isEqualTo(flashesNow());
  }
}

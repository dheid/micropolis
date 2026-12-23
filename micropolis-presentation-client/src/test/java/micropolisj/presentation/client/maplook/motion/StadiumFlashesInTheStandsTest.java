package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/**
 * The camera flashes lie on the stands that the modern picture of the stadium shows, not on the
 * field and not on the garden left of the stands. All places are in tiles from the middle of the
 * field, which is 2.5 tiles right of the left edge of the stadium and 1.875 below its top.
 */
class StadiumFlashesInTheStandsTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final int GAME_COLUMN = 11;
  private static final int GAME_ROW = 10;
  private static final int SLOTS = 400;
  private static final float MIDDLE_X = GAME_COLUMN - 2 + 2.5f;
  private static final float MIDDLE_Y = GAME_ROW - 1 + 1.875f;

  private final SmokeMap map = new SmokeMap(VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final StadiumFlashes flashes = new StadiumFlashes(() -> map, view, new Random(42));

  StadiumFlashesInTheStandsTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
    map.set(GAME_COLUMN, GAME_ROW, TileConstants.FOOTBALLGAME1);
  }

  private List<Puff> manyFlashes() {
    List<Puff> shown = new ArrayList<>();
    for (int slot = 0; slot < SLOTS; slot++) {
      flashes.advance(StadiumFlashes.SLOT_MILLIS);
      shown.addAll(PuffList.puffsOf(flashes));
    }
    return shown;
  }

  private static float acrossFromMiddle(Puff flash) {
    return Math.abs(flash.x() * VIEW_TILES + StadiumFlashes.FLASH_SIZE / 32 - MIDDLE_X);
  }

  private static float downFromMiddle(Puff flash) {
    return Math.abs(flash.y() * VIEW_TILES + StadiumFlashes.FLASH_SIZE / 32 - MIDDLE_Y);
  }

  @Test
  void neverFlashesBesideTheStands() {
    assertThat(manyFlashes())
        .isNotEmpty()
        .allMatch(flash -> acrossFromMiddle(flash) < 1.375f && downFromMiddle(flash) < 1.625f);
  }

  @Test
  void neverFlashesOnTheField() {
    assertThat(manyFlashes())
        .isNotEmpty()
        .noneMatch(flash -> acrossFromMiddle(flash) < 0.625f && downFromMiddle(flash) < 0.8125f);
  }
}

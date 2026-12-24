package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** Numbers of the modern mode start above the ten bits of the classic file layout. */
class ModernTileNumberTest {
  private static final int MODERN = 1039;

  @Test
  void hasNoDescription() {
    assertThat(TileConstants.getDescriptionNumber(MODERN)).isEqualTo(-1);
  }

  @Test
  void isNoRoadForATrip() {
    assertThat(TripTiles.isPassable(MODERN)).isFalse();
  }

  @Test
  void staysOnTheMapWithTheNextFrame() {
    assertThat(TileLoops.successorOf(MODERN)).isEqualTo(MODERN);
  }

  @Test
  void isNoImageOfALoop() {
    assertThat(TileLoops.isLooping(MODERN)).isFalse();
  }

  @Test
  void showsItselfAfterAnyFrames() {
    assertThat(TileLoops.imageAfter(MODERN, 3)).isEqualTo(MODERN);
  }

  @Test
  void leavesAGapInTheNamesOfTheTiles() {
    assertThat(TileSpec.generateTileNames(Map.of("0", "", "3", "", "house", "")))
        .containsExactly("0", null, null, "3", "house");
  }

  @Test
  void keepsItsNumberInTheTileImages() {
    assertThat(TileFrames.load().tileNumber(MODERN | TileConstants.PWRBIT)).isEqualTo(MODERN);
  }

  @Test
  void showsDirtWithoutImages() {
    assertThat(TileFrames.load().layersOf(MODERN))
        .isEqualTo(TileFrames.load().layersOf(TileConstants.DIRT));
  }

  @Test
  void countsTheNumbersUpToTheHighestTile() {
    assertThat(Tiles.count()).isEqualTo(TileConstants.LAST_WIDE_TRAFFIC + 1);
  }
}

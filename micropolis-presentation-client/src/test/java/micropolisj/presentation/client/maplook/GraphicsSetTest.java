package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GraphicsSetTest {
  private static final GraphicsSet FINE = new GraphicsSet("fine", 32);

  @Test
  void looksForAClassicPictureAtItsClassicPathOnly() {
    assertThat(GraphicsSet.classic().candidates("tiles", "roads.png"))
        .containsExactly("/game-images/tiles/roads.png");
  }

  @Test
  void looksForAModernPictureInItsFolderBeforeTheClassicOne() {
    assertThat(GraphicsSet.modern().candidates("tiles", "roads.png"))
        .containsExactly("/game-images/modern/tiles/roads.png", "/game-images/tiles/roads.png");
  }

  @Test
  void drawsTheClassicTilesWithSixteenPixels() {
    assertThat(GraphicsSet.classic().tileSize()).isEqualTo(16);
  }

  @Test
  void drawsTheModernTilesWithThirtyTwoPixels() {
    assertThat(GraphicsSet.modern().tileSize()).isEqualTo(32);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 8, 24, 64})
  void refusesTilesThatAreNeitherSixteenNorThirtyTwoPixels(int tileSize) {
    assertThatThrownBy(() -> new GraphicsSet("fine", tileSize))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void countsItsOwnPictureWithItsTileSize() {
    assertThat(FINE.tileSizeOf("/game-images/fine/tiles/roads.png")).isEqualTo(32);
  }

  @Test
  void countsAClassicPictureThatStandsInWithSixteenPixels() {
    assertThat(FINE.tileSizeOf("/game-images/tiles/roads.png")).isEqualTo(16);
  }

  @Test
  void averagesPicturesOfMoreThanSixteenPixels() {
    assertThat(FINE.isAveraged()).isTrue();
  }

  @Test
  void leavesPixelsOutOfTheClassicPictures() {
    assertThat(GraphicsSet.classic().isAveraged()).isFalse();
  }
}

package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GraphicsSetTest {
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
}

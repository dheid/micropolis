package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TileRecipeTest {

  @Test
  void offersTheDefinitionOfEveryTileToFrontEnds() {
    assertThat(TileRecipe.load().stringPropertyNames()).contains("0");
  }
}

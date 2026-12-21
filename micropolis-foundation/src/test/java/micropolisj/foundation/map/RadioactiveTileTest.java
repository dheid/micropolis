package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RadioactiveTileTest {

  @Test
  void theLastOfTheFourTilesIsRadioactive() {
    assertThat(TileConstants.isRadioactive(TileConstants.RADTILE + 3)).isTrue();
  }

  @Test
  void theTileAfterThemIsNot() {
    assertThat(TileConstants.isRadioactive(TileConstants.RADTILE + 4)).isFalse();
  }

  @Test
  void theTileBeforeThemIsNot() {
    assertThat(TileConstants.isRadioactive(TileConstants.RADTILE - 1)).isFalse();
  }
}

package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The four pictures of the fountain of the park tool. */
class FountainTileTest {

  @Test
  void theFirstFountainTileIsAFountain() {
    assertThat(TileConstants.isFountain(TileConstants.FOUNTAIN)).isTrue();
  }

  @Test
  void theLastFountainTileIsAFountain() {
    assertThat(TileConstants.isFountain(843)).isTrue();
  }

  @Test
  void theTileBeforeTheFountainIsNot() {
    assertThat(TileConstants.isFountain(839)).isFalse();
  }

  @Test
  void theTileAfterTheFountainIsNot() {
    assertThat(TileConstants.isFountain(844)).isFalse();
  }
}

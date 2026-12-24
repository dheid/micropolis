package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LandmarkTilesTest {

  @ParameterizedTest
  @ValueSource(chars = {LandmarkTiles.FOUNDERS_STATUE, LandmarkTiles.GOLDEN_OBELISK})
  void knowsTheFirstAndTheLastLandmark(char tile) {
    assertThat(LandmarkTiles.isLandmark(tile)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {LandmarkTiles.FOUNDERS_STATUE - 1, LandmarkTiles.GOLDEN_OBELISK + 1})
  void takesNoNeighborForALandmark(int tile) {
    assertThat(LandmarkTiles.isLandmark(tile)).isFalse();
  }

  @Test
  void refusesATileWithItsPowerFlag() {
    assertThatIllegalArgumentException()
        .isThrownBy(
            () -> LandmarkTiles.isLandmark(LandmarkTiles.CLOCK_TOWER | TileConstants.PWRBIT));
  }
}

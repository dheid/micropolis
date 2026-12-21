package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Which tiles of the classic game have a smoking chimney. */
class ChimneyTilesTest {
  private static final int COAL_SMOKE_LEFT = 916;
  private static final int COAL_SMOKE_RIGHT_LAST_FRAME = 923;
  private static final int COAL_SMOKE_LOWER_ROW = 924;
  private static final int INDUSTRIAL_SMOKE = 884;
  private static final int INDUSTRIAL_SMOKE_LOWER_ROW = 888;
  private static final int NUCLEAR_SWIRL = 952;

  @ParameterizedTest
  @ValueSource(ints = {COAL_SMOKE_LEFT, COAL_SMOKE_RIGHT_LAST_FRAME, INDUSTRIAL_SMOKE})
  void findsTheTopOfASmokingChimney(int tile) {
    assertThat(ChimneyTiles.isChimney(tile)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {COAL_SMOKE_LOWER_ROW, INDUSTRIAL_SMOKE_LOWER_ROW, NUCLEAR_SWIRL})
  void findsNoChimneyInTheRestOfTheSmoke(int tile) {
    assertThat(ChimneyTiles.isChimney(tile)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.POWERPLANT, TileConstants.RZB, TileConstants.IZB})
  void findsNoChimneyInABuildingWithoutSmoke(int tile) {
    assertThat(ChimneyTiles.isChimney(tile)).isFalse();
  }

  @Test
  void findsNoChimneyInANumberWithoutTile() {
    assertThat(ChimneyTiles.isChimney(-1)).isFalse();
  }
}

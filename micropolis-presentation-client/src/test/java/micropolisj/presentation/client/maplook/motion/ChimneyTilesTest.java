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
  private static final int SMALL_FACTORY_SMOKE = 852;
  private static final int TWIN_CHIMNEY_SMOKE = 892;
  private static final int REFINERY_SMOKE = 900;
  private static final int LARGE_FACTORY_SMOKE = 908;
  private static final int RADAR = 832;
  private static final int RADAR_LAST_FRAME = 839;

  @ParameterizedTest
  @ValueSource(ints = {COAL_SMOKE_LEFT, COAL_SMOKE_RIGHT_LAST_FRAME, INDUSTRIAL_SMOKE})
  void findsTheTopOfASmokingChimney(int tile) {
    assertThat(smokes(tile)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(
      ints = {SMALL_FACTORY_SMOKE, TWIN_CHIMNEY_SMOKE, REFINERY_SMOKE, LARGE_FACTORY_SMOKE})
  void findsTheChimneysOfEveryKindOfFactory(int tile) {
    assertThat(smokes(tile)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {RADAR, RADAR_LAST_FRAME})
  void findsNoChimneyInTheRadarOfTheAirport(int tile) {
    assertThat(smokes(tile)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {COAL_SMOKE_LOWER_ROW, INDUSTRIAL_SMOKE_LOWER_ROW, NUCLEAR_SWIRL})
  void findsNoChimneyInTheRestOfTheSmoke(int tile) {
    assertThat(smokes(tile)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.POWERPLANT, TileConstants.RZB, TileConstants.IZB})
  void findsNoChimneyInABuildingWithoutSmoke(int tile) {
    assertThat(smokes(tile)).isFalse();
  }

  @Test
  void findsNoChimneyInANumberWithoutTile() {
    assertThat(smokes(Character.MAX_VALUE)).isFalse();
  }

  private static boolean smokes(int tile) {
    return ChimneyTiles.smokes(new SmokeMap(1, 1).set(0, 0, tile), 0, 0);
  }
}

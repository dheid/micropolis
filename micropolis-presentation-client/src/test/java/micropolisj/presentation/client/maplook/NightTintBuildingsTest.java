package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.CITY_HALL;
import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME1;
import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME2;
import static micropolisj.foundation.map.TileConstants.FOUNTAIN;
import static micropolisj.foundation.map.TileConstants.HBRDG0;
import static micropolisj.foundation.map.TileConstants.LARGE_PARK;
import static micropolisj.foundation.map.TileConstants.LAST_WIDE_ROAD;
import static micropolisj.foundation.map.TileConstants.MUSEUM;
import static micropolisj.foundation.map.TileConstants.OPEN_AIR_STAGE;
import static micropolisj.foundation.map.TileConstants.SOLAR_PLANT;
import static micropolisj.foundation.map.TileConstants.TINYEXP;
import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;
import static micropolisj.foundation.map.TileConstants.VBRDG0;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.WIND_PLANT;
import static micropolisj.foundation.map.TileConstants.WIND_TOWER;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Which tiles above the classic zones keep their lights at night. */
class NightTintBuildingsTest {
  private static final int BRIGHT = 0xFFFFFFC0;
  private static final int BRIGHT_AT_NIGHT = 0xFF596677;
  private static final int RADAR = 832;
  private static final int RADAR_LAST_FRAME = 839;
  private static final int FACTORY_SMOKE = 884;
  private static final int COAL_SMOKE = 928;
  private static final int REACTOR = 952;
  private static final int REACTOR_LAST_FRAME = 955;
  private static final int LIGHTNING_BOLT = 827;
  private static final int NO_TILE = 5000;

  /** The number of tiles from the center of a building of 3x3 tiles to its corners. */
  private static final int TO_CORNER = 4;

  private final TileTint night = NightTint.night();

  @ParameterizedTest
  @ValueSource(ints = {SOLAR_PLANT, MUSEUM, OPEN_AIR_STAGE, LARGE_PARK, CITY_HALL, TRAIN_STATION})
  void keepsTheLightsInTheCenterOfAModernBuilding(int center) {
    assertThat(night.colorOf(center, BRIGHT)).isEqualTo(BRIGHT);
  }

  @ParameterizedTest
  @ValueSource(
      ints = {
        SOLAR_PLANT - TO_CORNER,
        MUSEUM + TO_CORNER,
        OPEN_AIR_STAGE - TO_CORNER,
        LARGE_PARK + TO_CORNER,
        CITY_HALL - TO_CORNER,
        TRAIN_STATION + TO_CORNER
      })
  void keepsTheLightsAroundTheCenterOfAModernBuilding(int part) {
    assertThat(night.colorOf(part, BRIGHT)).isEqualTo(BRIGHT);
  }

  @ParameterizedTest
  @ValueSource(
      ints = {
        RADAR,
        RADAR_LAST_FRAME,
        FACTORY_SMOKE,
        COAL_SMOKE,
        FOOTBALLGAME1,
        FOOTBALLGAME2,
        REACTOR,
        REACTOR_LAST_FRAME
      })
  void keepsTheLightsOfAMovingBuildingPart(int part) {
    assertThat(night.colorOf(part, BRIGHT)).isEqualTo(BRIGHT);
  }

  @ParameterizedTest
  @ValueSource(ints = {WIDE_ROADS, LAST_WIDE_ROAD, HBRDG0, VBRDG0})
  void darkensWideRoadsAndBridges(int road) {
    assertThat(night.colorOf(road, BRIGHT)).isEqualTo(BRIGHT_AT_NIGHT);
  }

  @ParameterizedTest
  @ValueSource(ints = {LIGHTNING_BOLT, FOUNTAIN, TINYEXP, WIND_PLANT, WIND_TOWER, NO_TILE})
  void darkensWhatHasNoWindows(int tile) {
    assertThat(night.colorOf(tile, BRIGHT)).isEqualTo(BRIGHT_AT_NIGHT);
  }
}

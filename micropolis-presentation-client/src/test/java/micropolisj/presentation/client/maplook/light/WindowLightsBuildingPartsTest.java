package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.AIRPORT;
import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME2;
import static micropolisj.foundation.map.TileConstants.FULLSTADIUM;
import static micropolisj.foundation.map.TileConstants.MUSEUM;
import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.WIND_PLANT;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Whose power lights the windows of the tiles above the classic zones. */
class WindowLightsBuildingPartsTest {
  private static final int WIDTH = 8;
  private static final int CENTER_X = 4;
  private static final int CENTER_Y = 4;
  private static final int CENTER = CENTER_Y * WIDTH + CENTER_X;
  private static final int RADAR = 832;
  private static final int REACTOR = 952;

  private static ZoneMap museum() {
    return new ZoneMap(WIDTH, WIDTH).zone(CENTER_X, CENTER_Y, MUSEUM);
  }

  private static ZoneMap building(int center) {
    return new ZoneMap(WIDTH, WIDTH).set(CENTER_X, CENTER_Y, center);
  }

  @Test
  void theWindowsOfAModernBuildingWithoutPowerAreDark() {
    assertThat(WindowLights.areDark(museum(), CENTER_X + 1, CENTER_Y - 1)).isTrue();
  }

  @Test
  void theWindowsInTheCenterOfAModernBuildingWithoutPowerAreDark() {
    assertThat(WindowLights.areDark(museum(), CENTER_X, CENTER_Y)).isTrue();
  }

  @Test
  void theWindowsOfAModernBuildingWithPowerAreLit() {
    ZoneMap map = museum().power(CENTER_X, CENTER_Y, /* on= */ true);

    assertThat(WindowLights.areDark(map, CENTER_X + 1, CENTER_Y - 1)).isFalse();
  }

  @Test
  void theRadarTakesItsPowerFromTheAirport() {
    ZoneMap map = building(AIRPORT).set(CENTER_X + 1, CENTER_Y - 1, RADAR);

    assertThat(WindowLights.powerSourceOf(map, CENTER_X + 1, CENTER_Y - 1)).isEqualTo(CENTER);
  }

  @Test
  void theFootballGameTakesItsPowerFromTheStadium() {
    ZoneMap map = building(FULLSTADIUM).set(CENTER_X + 1, CENTER_Y + 1, FOOTBALLGAME2);

    assertThat(WindowLights.powerSourceOf(map, CENTER_X + 1, CENTER_Y + 1)).isEqualTo(CENTER);
  }

  @Test
  void theReactorTakesItsPowerFromTheNuclearPlant() {
    ZoneMap map = building(NUCLEAR).set(CENTER_X, CENTER_Y + 1, REACTOR);

    assertThat(WindowLights.powerSourceOf(map, CENTER_X, CENTER_Y + 1)).isEqualTo(CENTER);
  }

  @Test
  void aWideRoadHasNoPowerSource() {
    assertThat(WindowLights.powerSourceOf(building(WIDE_ROADS), CENTER_X, CENTER_Y))
        .isEqualTo(WindowLights.NO_SOURCE);
  }

  @Test
  void aWindPlantHasNoWindows() {
    assertThat(WindowLights.powerSourceOf(building(WIND_PLANT), CENTER_X, CENTER_Y))
        .isEqualTo(WindowLights.NO_SOURCE);
  }
}

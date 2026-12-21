package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WindowLightsTest {
  private static final int WIDTH = 8;
  private static final int HEIGHT = 8;
  private static final int CENTER_X = 4;
  private static final int CENTER_Y = 4;

  private static ZoneMap commercialZone() {
    return new ZoneMap(WIDTH, HEIGHT).zone(CENTER_X, CENTER_Y, CZB);
  }

  @Test
  void theWindowsOfAZoneWithoutPowerAreDark() {
    assertThat(WindowLights.areDark(commercialZone(), CENTER_X - 1, CENTER_Y - 1)).isTrue();
  }

  @Test
  void theWindowsOfAZoneWithPowerAreLit() {
    ZoneMap map = commercialZone().power(CENTER_X, CENTER_Y, /* on= */ true);

    assertThat(WindowLights.areDark(map, CENTER_X - 1, CENTER_Y - 1)).isFalse();
  }

  @Test
  void theWindowsOfTheOppositeCornerFollowTheCenterToo() {
    ZoneMap map = commercialZone().power(CENTER_X, CENTER_Y, /* on= */ true);

    assertThat(WindowLights.areDark(map, CENTER_X + 1, CENTER_Y + 1)).isFalse();
  }

  @Test
  void theCenterOfAZoneIsItsOwnPowerSource() {
    assertThat(WindowLights.powerSourceOf(commercialZone(), CENTER_X, CENTER_Y))
        .isEqualTo(CENTER_Y * WIDTH + CENTER_X);
  }

  @Test
  void aCornerTileTakesItsPowerFromTheCenter() {
    assertThat(WindowLights.powerSourceOf(commercialZone(), CENTER_X - 1, CENTER_Y + 1))
        .isEqualTo(CENTER_Y * WIDTH + CENTER_X);
  }

  @Test
  void aSmallHouseTakesItsPowerFromItself() {
    ZoneMap map = new ZoneMap(WIDTH, HEIGHT).set(2, 3, HOUSE);

    assertThat(WindowLights.powerSourceOf(map, 2, 3)).isEqualTo(3 * WIDTH + 2);
  }

  @Test
  void aSmallHouseWithPowerHasLitWindows() {
    ZoneMap map = new ZoneMap(WIDTH, HEIGHT).set(2, 3, HOUSE).power(2, 3, /* on= */ true);

    assertThat(WindowLights.areDark(map, 2, 3)).isFalse();
  }

  @Test
  void aRoadHasNoWindowsToDarken() {
    ZoneMap map = new ZoneMap(WIDTH, HEIGHT).set(2, 3, ROADS);

    assertThat(WindowLights.areDark(map, 2, 3)).isFalse();
  }

  @Test
  void aRoadHasNoPowerSource() {
    ZoneMap map = new ZoneMap(WIDTH, HEIGHT).set(2, 3, ROADS);

    assertThat(WindowLights.powerSourceOf(map, 2, 3)).isEqualTo(WindowLights.NO_SOURCE);
  }
}

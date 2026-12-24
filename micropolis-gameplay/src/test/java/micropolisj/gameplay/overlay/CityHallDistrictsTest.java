package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/**
 * Two districts of equal size on the two banks of a river, with the center of mass in the water
 * between them, each with a city hall (#397).
 */
class CityHallDistrictsTest {

  private static final char COMMERCIAL_ZONE_CENTER = 436;
  private static final char RIVER = 2;
  private static final char ROAD = 66;

  private static final int CENTER_X = 64;
  private static final int CENTER_Y = 48;
  private static final int WEST_X = 24;
  private static final int EAST_X = 2 * CENTER_X - WEST_X;

  /** A road block lies this far east of the center and of each hall. */
  private static final int BESIDE = 4;

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();
  private final PopulationDensityScan population =
      new PopulationDensityScan(map, parts.getZones(), parts.getSettings());

  CityHallDistrictsTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.DISTRICT_CENTERS, /* on= */ false);
    for (int x = CENTER_X - 4; x < CENTER_X + 4; x++) {
      for (int y = 0; y < map.getHeight(); y++) {
        map.setTile(x, y, RIVER);
      }
    }
    district(WEST_X);
    district(EAST_X);
    for (int left : new int[] {WEST_X, CENTER_X, EAST_X}) {
      map.setTile(left + BESIDE, CENTER_Y, ROAD);
    }
  }

  private void district(int middle) {
    map.setTile(middle - 6, CENTER_Y, COMMERCIAL_ZONE_CENTER);
    map.setTile(middle + 6, CENTER_Y, COMMERCIAL_ZONE_CENTER);
    map.setTile(middle, CENTER_Y - 6, COMMERCIAL_ZONE_CENTER);
    map.setTile(middle, CENTER_Y + 6, COMMERCIAL_ZONE_CENTER);
  }

  private void halls() {
    population.getCityCenters().addHall(WEST_X, CENTER_Y);
    population.getCityCenters().addHall(EAST_X, CENTER_Y);
  }

  /** The second population scan rates from the center that the first one found. */
  private OverlayGrid landValues() {
    population.scan();
    population.scan();
    int width = map.getWidth();
    int height = map.getHeight();
    PollutionLandValueScan land =
        new PollutionLandValueScan(
            map,
            population,
            new TrafficMap(width, height).getDensity(),
            new TrafficMap(width, height).getDensity(),
            new Random(1),
            parts.getSettings());
    land.scan(new OverlayGrid(width, height, OverlayGrid.HALF), 0);
    return land.getLandValue();
  }

  private static int[] besideTheHalls(OverlayGrid grid) {
    return new int[] {
      grid.valueAt(WEST_X + BESIDE, CENTER_Y), grid.valueAt(EAST_X + BESIDE, CENTER_Y)
    };
  }

  private static int besideTheCenterWithoutHalls(boolean commerce) {
    CityHallDistrictsTest city = new CityHallDistrictsTest();
    OverlayGrid land = city.landValues();
    OverlayGrid grid = commerce ? city.population.getCommercialRate() : land;
    return grid.valueAt(CENTER_X + BESIDE, CENTER_Y);
  }

  @Test
  void theCenterOfMassLiesInTheRiver() {
    population.scan();

    assertThat(map.getTile(population.getCenterX(), population.getCenterY())).isEqualTo(RIVER);
  }

  @Test
  void theLandBesideEachHallIsWorthAsMuchAsBesideTheCenter() {
    int reference = besideTheCenterWithoutHalls(/* commerce= */ false);
    halls();

    assertThat(besideTheHalls(landValues())).containsExactly(reference, reference);
  }

  @Test
  void theShopsAreAsAttractedBesideEachHallAsBesideTheCenter() {
    int reference = besideTheCenterWithoutHalls(/* commerce= */ true);
    halls();
    landValues();

    assertThat(besideTheHalls(population.getCommercialRate()))
        .containsExactly(reference, reference);
  }

  @Test
  void aDistantHallLeavesTheLandBesideTheCenterAlone() {
    int reference = besideTheCenterWithoutHalls(/* commerce= */ false);
    halls();

    assertThat(landValues().valueAt(CENTER_X + BESIDE, CENTER_Y)).isEqualTo(reference);
  }

  @Test
  void theHallsChangeNothingWhileTheRuleIsOff() {
    parts.getSettings().switchRule(CityRule.CITY_HALLS, /* on= */ false);
    halls();

    assertThat(besideTheHalls(landValues()))
        .isEqualTo(besideTheHalls(new CityHallDistrictsTest().landValues()));
  }
}

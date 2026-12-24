package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The land value around a district far from the center of the city (#1398). */
class DistrictCentersLandValueScanTest {

  private static final char COMMERCIAL_ZONE_CENTER = 436;

  /** A tile of the district in the north-western corner. */
  private static final int DISTRICT_X = 7;

  private static final int DISTRICT_Y = 7;

  /** A main town of 64 zones in the south-east and a district of 9 zones in the north-west. */
  private static void buildTwoTowns(CityMap map) {
    buildZones(map, 80, 60, 8);
    buildZones(map, 4, 4, 3);
  }

  private static void buildZones(CityMap map, int left, int top, int side) {
    for (int column = 0; column < side; column++) {
      for (int row = 0; row < side; row++) {
        map.setTile(left + column * 3, top + row * 3, COMMERCIAL_ZONE_CENTER);
      }
    }
  }

  /** The land values of the two towns after one scan of a fresh city. */
  private static OverlayGrid landValues(GameMode mode, boolean districtCenters) {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    city.getSettings().setMode(mode);
    city.getSettings().switchRule(CityRule.DISTRICT_CENTERS, districtCenters);
    buildTwoTowns(parts.getMap());
    PopulationDensityScan population =
        new PopulationDensityScan(parts.getMap(), parts.getZones(), parts.getSettings());
    population.scan();
    int width = parts.getMap().getWidth();
    int height = parts.getMap().getHeight();
    PollutionLandValueScan scan =
        new PollutionLandValueScan(
            parts.getMap(),
            population,
            new TrafficMap(width, height).getDensity(),
            new TrafficMap(width, height).getDensity(),
            city.getRandom(),
            city.getSettings());
    scan.scan(new OverlayGrid(width, height, OverlayGrid.HALF), 0);
    return scan.getLandValue();
  }

  /** How much the rule adds to each cell. */
  private static IntStream gains() {
    OverlayGrid with = landValues(GameMode.MODERN, /* districtCenters= */ true);
    OverlayGrid without = landValues(GameMode.MODERN, /* districtCenters= */ false);
    return IntStream.range(0, with.getRows())
        .flatMap(row ->
            IntStream.range(0, with.getColumns())
                .map(column -> with.cellAt(column, row) - without.cellAt(column, row)));
  }

  @Test
  void aDistantDistrictIsWorthMore() {
    assertThat(
            landValues(GameMode.MODERN, /* districtCenters= */ true)
                .valueAt(DISTRICT_X, DISTRICT_Y))
        .isGreaterThan(
            landValues(GameMode.MODERN, /* districtCenters= */ false)
                .valueAt(DISTRICT_X, DISTRICT_Y));
  }

  @Test
  void noCellLosesValue() {
    assertThat(gains()).allMatch(gain -> gain >= 0);
  }

  @Test
  void theCenterOfTheCityKeepsItsValue() {
    // The middle of the 73 zones lies on a zone of the main town.
    int x = 80;
    int y = 62;

    assertThat(landValues(GameMode.MODERN, /* districtCenters= */ true).valueAt(x, y))
        .isEqualTo(landValues(GameMode.MODERN, /* districtCenters= */ false).valueAt(x, y));
  }

  @Test
  void theClassicModeIgnoresTheRule() {
    // The district is as far from the center as the land value counts, so only the base remains.
    assertThat(
            landValues(GameMode.CLASSIC, /* districtCenters= */ true)
                .valueAt(DISTRICT_X, DISTRICT_Y))
        .isEqualTo(8);
  }
}

package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FIRE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** All nine tiles of a large park filter pollution like park tiles (#1141). */
class LargeParkFilterTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final PollutionLandValueScan scan =
      new PollutionLandValueScan(
          parts.getMap(),
          new PopulationDensityScan(parts.getMap(), parts.getZones(), parts.getSettings()),
          new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
          new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
          city.getRandom(),
          city.getSettings());

  private void fill(int left, int right, int tile) {
    for (int x = left; x < right; x++) {
      for (int y = 20; y < 40; y++) {
        parts.getMap().setTile(x, y, (char) tile);
      }
    }
  }

  /** The average pollution of a row of fires between two belts of the tile. */
  private int average(int belt, boolean rule) {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.GREEN_FILTERS_POLLUTION, /* on= */ rule);
    fill(14, 20, belt);
    fill(20, 22, FIRE);
    fill(22, 28, belt);
    scan.scan(city.getMapSource().overlays().crime(), 0);
    return scan.getPollutionAverage();
  }

  @ParameterizedTest
  @ValueSource(ints = {1090, 1091, 1092, 1093, 1094, 1095, 1096, 1097, 1098})
  void filtersWithTheGreenRule(int tile) {
    int dirt = average(DIRT, /* rule= */ true);

    assertThat(average(tile, /* rule= */ true)).isLessThan(dirt);
  }

  @ParameterizedTest
  @ValueSource(ints = {1090, 1094, 1098})
  void filtersNothingWithoutTheGreenRule(int tile) {
    int dirt = average(DIRT, /* rule= */ false);

    assertThat(average(tile, /* rule= */ false)).isEqualTo(dirt);
  }
}

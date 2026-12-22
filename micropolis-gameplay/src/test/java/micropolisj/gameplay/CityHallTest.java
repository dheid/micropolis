package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A city hall with power is another center of the city (#397). */
class CityHallTest {

  /** The road block far from the town, beside the hall. */
  private static final int BLOCK_X = 100;

  private static final int BLOCK_Y = 70;

  /**
   * A town in the north-west and, far from it, a road with a building beside it, after some weeks
   * of simulation. A fire station in the place of the hall has the same size and moves the center
   * of mass alike, but is no center.
   */
  private static CityParts town(MicropolisTool building, boolean power, boolean rule) {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getSettings().setMode(GameMode.MODERN);
    for (int x = 10; x < 34; x += 3) {
      TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, x, 10);
      TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, x, 13);
    }
    TownFixture.buildOk(city, MicropolisTool.ROADS, BLOCK_X, BLOCK_Y);
    TownFixture.buildOk(city, building, BLOCK_X, BLOCK_Y + 2);
    if (power) {
      TownFixture.buildOk(city, MicropolisTool.SOLAR, BLOCK_X + 3, BLOCK_Y + 2);
    }
    parts.getSettings().switchRule(CityRule.CITY_HALLS, rule);
    TownFixture.tick(city, 200);
    return parts;
  }

  private static int value(MicropolisTool building, boolean power, boolean rule) {
    return town(building, power, rule).getScans().getLandValue(BLOCK_X, BLOCK_Y);
  }

  private static CityParts single() {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.CITY_HALL, 30, 30);
    return parts;
  }

  private static int counted(CensusCounter counter) {
    CityParts parts = single();
    parts.getCensus().clear();
    new MapScan(parts, ModernBuildings.behaviors(parts)).scan(0, parts.getMap().getWidth());
    return parts.getCensus().get(counter);
  }

  @Test
  void raisesTheLandValueOfADistantBlockBesideIt() {
    assertThat(value(MicropolisTool.CITY_HALL, /* power= */ true, /* rule= */ true))
        .isGreaterThan(value(MicropolisTool.FIRE, /* power= */ true, /* rule= */ true));
  }

  @Test
  void changesNothingWithoutPower() {
    assertThat(value(MicropolisTool.CITY_HALL, /* power= */ false, /* rule= */ true))
        .isEqualTo(value(MicropolisTool.FIRE, /* power= */ false, /* rule= */ true));
  }

  @Test
  void changesNothingWhileTheRuleIsOff() {
    assertThat(value(MicropolisTool.CITY_HALL, /* power= */ true, /* rule= */ false))
        .isEqualTo(value(MicropolisTool.FIRE, /* power= */ true, /* rule= */ false));
  }

  @Test
  void isCountedByTheCensus() {
    assertThat(counted(CensusCounter.CITY_HALL)).isEqualTo(1);
  }

  @Test
  void countsAsAZoneWithoutPowerWhileItHasNone() {
    assertThat(counted(CensusCounter.UNPOWERED_ZONE)).isEqualTo(1);
  }

  @Test
  void isNamedByTheQueryWithDescription37() {
    assertThat(new City(single()).getZoneQuery().statusAt(30, 30).getBuilding()).isEqualTo(37);
  }

  @Test
  void repairsATileThatWasCleared() {
    City city = new City(single());
    city.getCityMap().setTile(29, 29, TileConstants.DIRT);
    TownFixture.tick(city, 200);

    assertThat((int) city.getCityMap().getTile(29, 29)).isEqualTo(TileConstants.CITY_HALL - 4);
  }
}

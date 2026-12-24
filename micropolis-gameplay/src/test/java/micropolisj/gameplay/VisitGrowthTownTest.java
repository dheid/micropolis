package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.commercialZonePop;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/**
 * Two equal shops of a modern town, in halves mirrored around the power plant. A gap in the eastern
 * road keeps the homes there from the shop.
 */
class VisitGrowthTownTest {

  private static final int TICKS = 20_000;
  private static final int MIDDLE_X = 60;
  private static final int PLANT_X = 59;
  private static final int PLANT_Y = 60;
  private static final int ROAD_Y = 41;
  private static final int ZONE_Y = 43;
  private static final int WIRE_Y = 45;
  private static final int GAP_X = 72;
  private static final int SHOP_DISTANCE = 17;

  private final City city = TownFixture.flatCity(7);

  VisitGrowthTownTest() {
    city.getSettings().setMode(GameMode.MODERN);
    // The test isolates the visits; steady zones would change the dice they are measured against.
    city.getSettings().switchRule(CityRule.STEADY_ZONES, /* on= */ false);
    // Blocks without density would change the houses the shops are measured against.
    city.getSettings().switchRule(CityRule.HOUSES_GROW_INTO_BLOCKS, /* on= */ false);
    // Exact surveys draw no random number, which would shift the dice the shops are measured
    // against.
    city.getSettings().switchRule(CityRule.EXACT_SURVEYS, /* on= */ false);
    // Fair taxes change the severities and so the dice the votes draw.
    city.getSettings().switchRule(CityRule.FAIR_TAXES_ACCEPTED, /* on= */ false);
    // Homes without a way to the shop would stop growing and leave the halves unequal for that
    // reason alone.
    city.getSettings().switchRule(CityRule.REACHABLE_DESTINATIONS, /* on= */ false);
    // The wind would carry the smoke of the western industry towards its shop, not the eastern one.
    city.getSettings().switchRule(CityRule.WIND_DRIFTS_POLLUTION, /* on= */ false);
    buildPower();
    buildRoads();
    buildHalf(-1);
    buildHalf(1);
  }

  private void buildPower() {
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, PLANT_X, PLANT_Y);
    for (int x = 25; x <= 95; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, WIRE_Y);
    }
    for (int y = WIRE_Y + 1; y < PLANT_Y - 1; y++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT_X, y);
    }
  }

  private void buildRoads() {
    for (int x = 28; x <= 92; x++) {
      if (Math.abs(x - MIDDLE_X) > 3 && x != GAP_X) {
        TownFixture.buildOk(city, MicropolisTool.ROADS, x, ROAD_Y);
      }
    }
  }

  /** Homes, a shop and industry to one side, west with -1 and east with 1. */
  private void buildHalf(int side) {
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, MIDDLE_X + side * 6, ZONE_Y);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, MIDDLE_X + side * 10, ZONE_Y);
    TownFixture.buildOk(city, MicropolisTool.COMMERCIAL, MIDDLE_X + side * SHOP_DISTANCE, ZONE_Y);
    TownFixture.buildOk(city, MicropolisTool.INDUSTRIAL, MIDDLE_X + side * 28, ZONE_Y);
  }

  private int shopPopulation(int side) {
    int x = MIDDLE_X + side * SHOP_DISTANCE;
    return commercialZonePop(city.getCityMap().getTile(x, ZONE_Y));
  }

  @Test
  void theShopThatPeopleReachThrives() {
    long connected = 0;
    long remote = 0;
    for (int tick = 0; tick < TICKS; tick++) {
      TownFixture.tick(city, 1);
      connected += shopPopulation(-1);
      remote += shopPopulation(1);
    }

    assertThat(connected).isGreaterThan(remote);
  }
}

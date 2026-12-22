package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The visits that the passengers of a station at 30/30 bring to the shops around it. */
class StationVisitsTest {

  private static final int STATION = 30;

  /** The farthest center of a zone in reach. */
  private static final int LAST = STATION + 8;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  StationVisitsTest() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  /** The level of the visits of a shop after so many passengers left the train. */
  private int visitsOfShopAt(int x, int passengers) {
    TownFixture.buildOk(city, MicropolisTool.TRAIN_STATION, STATION, STATION);
    TownFixture.buildOk(city, MicropolisTool.COMMERCIAL, x, STATION);
    // building switches the power grid, which has no plant here
    parts.getMap().setTilePower(STATION, STATION, /* power= */ true);
    for (int passenger = 0; passenger < passengers; passenger++) {
      parts.getScans().getVisits().addVisit(STATION, STATION);
    }
    return city.getZoneQuery().statusAt(x, STATION).getVisits();
  }

  @Test
  void passengersVisitTheShopsInReach() {
    assertThat(visitsOfShopAt(LAST, 12)).isGreaterThan(1);
  }

  @Test
  void aShopInReachHasNoVisitsWithoutPassengers() {
    assertThat(visitsOfShopAt(LAST, 0)).isEqualTo(1);
  }

  @Test
  void passengersDoNotVisitTheShopsBeyondIt() {
    assertThat(visitsOfShopAt(LAST + 1, 12)).isEqualTo(1);
  }

  @Test
  void passengersDoNotWalkWithTheRuleOff() {
    parts.getSettings().switchRule(CityRule.WALK_TO_STATIONS, /* on= */ false);

    assertThat(visitsOfShopAt(LAST, 12)).isEqualTo(1);
  }
}

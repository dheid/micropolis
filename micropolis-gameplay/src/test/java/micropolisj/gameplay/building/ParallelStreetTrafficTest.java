package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The trips of a zone between two streets to the same shops, one of them jammed. */
class ParallelStreetTrafficTest {

  private static final int ZONE_X = 30;
  private static final int ZONE_Y = 30;

  /** The street the perimeter of the zone finds first. */
  private static final int OLD_STREET_Y = ZONE_Y - 2;

  private static final int NEW_STREET_Y = ZONE_Y + 2;
  private static final int SHOP_X = ZONE_X + 14;

  /** A column that both streets pass on their way, away from the zone. */
  private static final int MEASURED_X = ZONE_X + 8;

  private final CityParts parts = TownFixture.flatParts(1);
  private final RoadBuilder roads = new RoadBuilder(parts);

  /** The streets have no connection, so that a trip decides at the zone which one it takes. */
  ParallelStreetTrafficTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    for (int y : new int[] {OLD_STREET_Y, NEW_STREET_Y}) {
      roads.row(y, ZONE_X - 1, SHOP_X - 1);
      parts.getMap().setTile(SHOP_X, y, COMBASE);
    }
  }

  private void jamTheOldStreet() {
    for (int x = ZONE_X - 1; x < SHOP_X; x++) {
      roads.jamColumn(x, OLD_STREET_Y, OLD_STREET_Y);
    }
  }

  private int trafficOfTheNewStreetAfterATrip() {
    new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y);
    return parts.getScans().getTrafficDensity(MEASURED_X, NEW_STREET_Y);
  }

  @Test
  void aTripStartsOnTheEmptyStreetRatherThanOnTheJammedOne() {
    jamTheOldStreet();

    assertThat(trafficOfTheNewStreetAfterATrip()).isPositive();
  }

  @Test
  void withoutTheRuleEveryTripStartsOnTheFirstStreet() {
    parts.getSettings().switchRule(CityRule.TRIPS_USE_ALL_ROADS, /* on= */ false);
    jamTheOldStreet();

    assertThat(trafficOfTheNewStreetAfterATrip()).isZero();
  }
}

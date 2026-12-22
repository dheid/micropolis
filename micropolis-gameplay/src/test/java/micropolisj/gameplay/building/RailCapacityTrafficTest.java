package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The trips of a city with {@link CityRule#RAIL_CAPACITY}. */
class RailCapacityTrafficTest {

  private static final int ZONE = 30;
  private static final int RAIL_X = 30;
  private static final int START_Y = 28;
  private static final int LOWER_FORK_Y = 26;
  private static final int UPPER_FORK_Y = 18;

  /** What a trip adds to a cell of a rail. */
  private static final int RAIL_TRIP = 12;

  private final CityParts parts = TownFixture.flatParts(1);
  private final RoadBuilder roads = new RoadBuilder(parts);

  /** Trips start on the rail here, so the station rule is off. */
  RailCapacityTrafficTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.TRAIN_STATIONS, /* on= */ false);
  }

  /** A rail of 8 tiles from the zone to a shop. */
  private void buildRail() {
    roads.railColumn(RAIL_X, 21, START_Y);
    parts.getMap().setTile(RAIL_X, 20, COMBASE);
  }

  /** A jammed rail and an empty road of the same length from the stem to the destination. */
  private void buildJammedRailAndEmptyRoad() {
    roads.column(RAIL_X, LOWER_FORK_Y, START_Y);
    roads.row(LOWER_FORK_Y, RAIL_X - 4, RAIL_X + 4);
    roads.railColumn(RAIL_X - 4, UPPER_FORK_Y + 1, LOWER_FORK_Y - 1);
    roads.column(RAIL_X + 4, UPPER_FORK_Y, LOWER_FORK_Y - 1);
    roads.row(UPPER_FORK_Y, RAIL_X - 4, RAIL_X + 4);
    parts.getMap().setTile(RAIL_X, UPPER_FORK_Y - 1, COMBASE);
    roads.jamRailColumn(RAIL_X - 4, UPPER_FORK_Y + 2, LOWER_FORK_Y - 2);
  }

  private int makeTraffic() {
    return new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE, ZONE);
  }

  private int densityAt(int x, int y) {
    return parts.getScans().getTrafficDensity(x, y);
  }

  @Test
  void aTripAddsAQuarterOfACarTripToTheCellsOfItsSavedRailTiles() {
    buildRail();

    makeTraffic();

    assertThat(densityAt(RAIL_X, 26)).isEqualTo(RAIL_TRIP);
  }

  @Test
  void twentyTripsFillTheCellsOfARail() {
    buildRail();

    for (int trip = 0; trip < 20; trip++) {
      makeTraffic();
    }

    assertThat(densityAt(RAIL_X, 26)).isEqualTo(240);
  }

  @Test
  void withoutTheRuleARailHoldsNoDensity() {
    parts.getSettings().switchRule(CityRule.RAIL_CAPACITY, /* on= */ false);
    buildRail();

    makeTraffic();

    assertThat(densityAt(RAIL_X, 26)).isZero();
  }

  @Test
  void aRandomWalkLeavesTheRailsEmptyWithoutCheapestRoutes() {
    parts.getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);
    buildRail();

    makeTraffic();

    assertThat(densityAt(RAIL_X, 26)).isZero();
  }

  @Test
  void aTripTakesTheEmptyRoadRatherThanAJammedRail() {
    buildJammedRailAndEmptyRoad();

    makeTraffic();

    assertThat(densityAt(RAIL_X + 4, 22)).isPositive();
  }

  @Test
  void withoutTheRuleAJammedRailCostsTheSameAsARoad() {
    parts.getSettings().switchRule(CityRule.RAIL_CAPACITY, /* on= */ false);
    buildJammedRailAndEmptyRoad();

    makeTraffic();

    assertThat(densityAt(RAIL_X + 4, 22)).isZero();
  }
}

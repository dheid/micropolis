package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The trips of a city with {@link CityRule#CONGESTION_COSTS}. */
class CongestionRouteTrafficTest {

  private static final int ZONE = 30;

  /** The road column of the stem; only its first tile, at {@link #START_Y}, touches the zone. */
  private static final int ROAD_X = 30;

  private static final int START_Y = 28;
  private static final int LOWER_FORK_Y = 26;
  private static final int UPPER_FORK_Y = 18;

  private final CityParts parts = TownFixture.flatParts(1);
  private final RoadBuilder roads = new RoadBuilder(parts);

  CongestionRouteTrafficTest() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  /** Two roads of the same length from the stem to the destination, west and east of the stem. */
  private void buildParallelRoads() {
    roads.column(ROAD_X, LOWER_FORK_Y, START_Y);
    roads.row(LOWER_FORK_Y, ROAD_X - 4, ROAD_X + 4);
    roads.column(ROAD_X - 4, UPPER_FORK_Y, LOWER_FORK_Y);
    roads.column(ROAD_X + 4, UPPER_FORK_Y, LOWER_FORK_Y);
    roads.row(UPPER_FORK_Y, ROAD_X - 4, ROAD_X + 4);
    parts.getMap().setTile(ROAD_X, UPPER_FORK_Y - 1, COMBASE);
    roads.jamColumn(ROAD_X - 4, UPPER_FORK_Y + 2, LOWER_FORK_Y - 2);
  }

  /** A jammed direct road of 8 tiles and a detour of {@code 8 + 2 * width} tiles. */
  private void buildJamAndDetour(int width) {
    roads.column(ROAD_X, UPPER_FORK_Y, START_Y);
    roads.row(LOWER_FORK_Y, ROAD_X, ROAD_X + width);
    roads.column(ROAD_X + width, UPPER_FORK_Y, LOWER_FORK_Y);
    roads.row(UPPER_FORK_Y, ROAD_X, ROAD_X + width);
    parts.getMap().setTile(ROAD_X, UPPER_FORK_Y - 1, COMBASE);
    roads.jamColumn(ROAD_X, UPPER_FORK_Y, LOWER_FORK_Y - 1);
  }

  private int makeTraffic() {
    return new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE, ZONE);
  }

  private int densityAt(int x, int y) {
    return parts.getScans().getTrafficDensity(x, y);
  }

  @Test
  void aTripTakesTheEmptyOneOfTwoEqualRoads() {
    buildParallelRoads();

    makeTraffic();

    assertThat(densityAt(ROAD_X + 4, 22)).isPositive();
  }

  @Test
  void withoutTheRuleTheTripTakesTheJammedOne() {
    parts.getSettings().switchRule(CityRule.CONGESTION_COSTS, /* on= */ false);
    buildParallelRoads();

    makeTraffic();

    assertThat(densityAt(ROAD_X + 4, 22)).isZero();
  }

  @Test
  void aTripGoesAroundAJamByADetourThreeTimesAsLong() {
    buildJamAndDetour(8);

    makeTraffic();

    assertThat(densityAt(ROAD_X + 8, 22)).isPositive();
  }

  @Test
  void aTripStaysInAJamRatherThanTakingAFarLongerDetour() {
    buildJamAndDetour(14);

    makeTraffic();

    assertThat(densityAt(ROAD_X + 14, 22)).isZero();
  }

  @Test
  void aLongJamDoesNotStopATrip() {
    roads.column(ROAD_X, 0, START_Y);
    parts.getMap().setTile(ROAD_X + 1, 0, COMBASE);
    roads.jamColumn(ROAD_X, 0, START_Y);

    assertThat(makeTraffic()).isEqualTo(1);
  }
}

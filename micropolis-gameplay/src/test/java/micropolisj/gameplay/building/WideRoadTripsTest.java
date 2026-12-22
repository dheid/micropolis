package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The routes of trips over wide roads with {@link CityRule#WIDE_ROADS} (#399). */
class WideRoadTripsTest {

  private static final int ZONE = 30;
  private static final int ROAD_X = 30;
  private static final int START_Y = 28;
  private static final int LOWER_FORK_Y = 26;
  private static final int UPPER_FORK_Y = 18;
  private static final int SIDE = 4;

  private final CityParts parts = TownFixture.flatParts(1);
  private final RoadBuilder roads = new RoadBuilder(parts);

  WideRoadTripsTest() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  /** Two roads of the same length, a normal one to the west and a wide one to the east. */
  private void buildNormalAndWideRoad() {
    roads.column(ROAD_X, LOWER_FORK_Y, START_Y);
    roads.row(LOWER_FORK_Y, ROAD_X - SIDE, ROAD_X + SIDE);
    roads.column(ROAD_X - SIDE, UPPER_FORK_Y, LOWER_FORK_Y);
    roads.row(UPPER_FORK_Y, ROAD_X - SIDE, ROAD_X + SIDE);
    for (int y = UPPER_FORK_Y + 1; y < LOWER_FORK_Y; y++) {
      parts.getMap().setTile(ROAD_X + SIDE, y, WIDE_ROADS);
    }
    parts.getMap().setTile(ROAD_X, UPPER_FORK_Y - 1, COMBASE);
  }

  private int makeTraffic() {
    return new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE, ZONE);
  }

  private int densityOfTheWideSide() {
    return parts.getScans().getTrafficDensity(ROAD_X + SIDE, 22);
  }

  @Test
  void aTripTakesTheWideOneOfTwoRoadsOfTheSameLength() {
    buildNormalAndWideRoad();

    makeTraffic();

    assertThat(densityOfTheWideSide()).isPositive();
  }

  @Test
  void withoutTheWideRoadRuleTheTripPaysNoAttentionToTheWidth() {
    parts.getSettings().switchRule(CityRule.WIDE_ROADS, /* on= */ false);
    buildNormalAndWideRoad();

    makeTraffic();

    assertThat(densityOfTheWideSide()).isZero();
  }

  @Test
  void withoutCongestionCostsTheTripPaysNoAttentionToTheWidth() {
    parts.getSettings().switchRule(CityRule.CONGESTION_COSTS, /* on= */ false);
    buildNormalAndWideRoad();

    makeTraffic();

    assertThat(densityOfTheWideSide()).isZero();
  }

  /**
   * The wide way to the fork is cheaper but 6 steps longer than the normal one, and the destination
   * lies 57 steps away by the normal one.
   */
  @Test
  void aCheaperWideDetourDoesNotPutADestinationOutOfReach() {
    roads.row(START_Y, 31, 88);
    for (int x = 33; x <= 50; x++) {
      parts.getMap().setTile(x, 25, WIDE_ROADS);
    }
    for (int y = 26; y < START_Y; y++) {
      parts.getMap().setTile(33, y, WIDE_ROADS);
      parts.getMap().setTile(50, y, WIDE_ROADS);
    }
    parts.getMap().setTile(89, START_Y, COMBASE);

    assertThat(makeTraffic()).isEqualTo(1);
  }

  @Test
  void aWideRoadDoesNotTakeATripFurther() {
    for (int x = 31; x <= 92; x++) {
      parts.getMap().setTile(x, START_Y, WIDE_ROADS);
    }
    parts.getMap().setTile(93, START_Y, COMBASE);

    assertThat(makeTraffic()).isZero();
  }
}

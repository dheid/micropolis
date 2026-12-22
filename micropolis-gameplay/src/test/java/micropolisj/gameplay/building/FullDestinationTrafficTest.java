package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The trips of a city with {@link CityRule#FULL_DESTINATIONS}. */
class FullDestinationTrafficTest {

  private static final int ROAD_X = 30;
  private static final int START_Y = 28;
  private static final int NEAR_Y = 22;
  private static final int FAR_Y = 12;

  /** The row of the long road, whose far end lies beyond the 60 steps of a trip. */
  private static final int LONG_ROAD_END_X = 100;

  private static final int NEAR_X = 35;

  private static final int ONE_VISIT = 16;
  private static final int FULL_VISITS = 192;

  private final CityParts parts = TownFixture.flatParts(1);
  private final RoadBuilder roads = new RoadBuilder(parts);
  private final VisitTrips trips = new VisitTrips(parts);

  FullDestinationTrafficTest() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  /** One road with a near and a far shop beside it; trips end on the road tile beside a shop. */
  private void buildRoadWithNearAndFarShop() {
    roads.column(ROAD_X, FAR_Y, START_Y);
    parts.getMap().setTile(ROAD_X + 1, NEAR_Y, COMBASE);
    parts.getMap().setTile(ROAD_X + 1, FAR_Y, COMBASE);
  }

  /** A road of 70 tiles with a near shop and a far one beyond the reach of a trip. */
  private void buildLongRoad() {
    roads.row(START_Y, ROAD_X, LONG_ROAD_END_X);
    parts.getMap().setTile(NEAR_X, START_Y - 1, COMBASE);
    parts.getMap().setTile(LONG_ROAD_END_X, START_Y - 1, COMBASE);
  }

  @Test
  void aTripEndsAtTheNearShop() {
    buildRoadWithNearAndFarShop();

    trips.makeTraffic();

    assertThat(trips.visitsAt(ROAD_X, NEAR_Y)).isEqualTo(ONE_VISIT);
  }

  @Test
  void aTripGoesOnToTheFarShopWhileTheNearOneIsFull() {
    buildRoadWithNearAndFarShop();
    trips.fill(ROAD_X, NEAR_Y);

    trips.makeTraffic();

    assertThat(trips.visitsAt(ROAD_X, FAR_Y)).isEqualTo(ONE_VISIT);
  }

  @Test
  void aTripEndsAtTheNearShopAgainWhenBothAreFull() {
    buildRoadWithNearAndFarShop();
    trips.fill(ROAD_X, NEAR_Y);
    trips.fill(ROAD_X, FAR_Y);

    trips.makeTraffic();

    assertThat(trips.visitsAt(ROAD_X, NEAR_Y)).isEqualTo(FULL_VISITS + ONE_VISIT);
  }

  @Test
  void aTripStillArrivesAtTheFullNearShopWhenTheFreeOneIsOutOfReach() {
    buildLongRoad();
    trips.fill(NEAR_X, START_Y);

    trips.makeTraffic();

    assertThat(trips.visitsAt(NEAR_X, START_Y)).isEqualTo(FULL_VISITS + ONE_VISIT);
  }

  @Test
  void withoutTheRuleATripEndsAtTheFullNearShop() {
    parts.getSettings().switchRule(CityRule.FULL_DESTINATIONS, /* on= */ false);
    buildRoadWithNearAndFarShop();
    trips.fill(ROAD_X, NEAR_Y);

    trips.makeTraffic();

    assertThat(trips.visitsAt(ROAD_X, NEAR_Y)).isEqualTo(FULL_VISITS + ONE_VISIT);
  }

  @Test
  void withoutVisitsDrivingGrowthNoDestinationIsFull() {
    parts.getSettings().switchRule(CityRule.VISITS_DRIVE_GROWTH, /* on= */ false);
    buildRoadWithNearAndFarShop();
    trips.fill(ROAD_X, NEAR_Y);

    trips.makeTraffic();

    assertThat(trips.visitsAt(ROAD_X, FAR_Y)).isZero();
  }
}

package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** What the query tool says about the trips of a zone beside a stub. */
class AllRoadsTripTest {

  private static final int ZONE_X = 30;
  private static final int ZONE_Y = 30;
  private static final int ROAD_Y = ZONE_Y + 2;

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();
  private final TripCheck check = new TripCheck(map, parts.getSettings());
  private final TripRoute route = new TripRoute(map, parts.getScans(), parts.getSettings());

  AllRoadsTripTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    // the tile that the perimeter of the zone finds first
    map.setTile(ZONE_X - 1, ZONE_Y - 2, ROADS);
  }

  private void buildRoadBelow() {
    for (int x = ZONE_X; x <= ZONE_X + 6; x++) {
      map.setTile(x, ROAD_Y, ROADS);
    }
  }

  private void buildShop() {
    map.setTile(ZONE_X + 7, ROAD_Y, COMBASE);
  }

  private List<CityLocation> routeOfTheZone() {
    return route.from(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y);
  }

  private TripOutcome outcome() {
    return check.outcomeFor(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y);
  }

  @Test
  void theCheckFindsTheRoadBeyondAStub() {
    buildRoadBelow();
    buildShop();

    assertThat(outcome()).isEqualTo(TripOutcome.ARRIVED);
  }

  @Test
  void theCheckFindsNoDestinationAtTheEndOfAnyRoad() {
    buildRoadBelow();

    assertThat(outcome()).isEqualTo(TripOutcome.NO_DESTINATION);
  }

  @Test
  void theRouteStartsOnTheRoadThatLeadsThere() {
    buildRoadBelow();
    buildShop();

    assertThat(routeOfTheZone()).startsWith(new CityLocation(ZONE_X + 1, ROAD_Y));
  }

  @Test
  void aRoadThatLeadsThereKeepsItsRouteAlthoughAnotherIsShorter() {
    for (int y = ZONE_Y - 10; y < ZONE_Y - 2; y++) {
      map.setTile(ZONE_X - 1, y, ROADS);
    }
    map.setTile(ZONE_X - 1, ZONE_Y - 11, COMBASE);
    map.setTile(ZONE_X, ROAD_Y, ROADS);
    map.setTile(ZONE_X, ROAD_Y + 1, COMBASE);
    parts.getSettings().switchRule(CityRule.TRIPS_USE_ALL_ROADS, /* on= */ false);
    List<CityLocation> without = routeOfTheZone();
    parts.getSettings().switchRule(CityRule.TRIPS_USE_ALL_ROADS, /* on= */ true);

    assertThat(routeOfTheZone()).isNotEmpty().isEqualTo(without);
  }

  @Test
  void theCheckKeepsToTheFirstRoadWithoutTheRule() {
    parts.getSettings().switchRule(CityRule.TRIPS_USE_ALL_ROADS, /* on= */ false);
    buildRoadBelow();
    buildShop();

    assertThat(outcome()).isEqualTo(TripOutcome.NO_DESTINATION);
  }
}

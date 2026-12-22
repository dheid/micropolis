package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.route.TripRoads;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The trips of a city with {@link CityRule#CHEAPEST_ROUTES}. */
class CheapestRouteTrafficTest {

  private static final int ZONE_X = 30;
  private static final int ZONE_Y = 30;

  /** The road column beside the zone; its tile at {@link #START_Y} touches the zone. */
  private static final int ROAD_X = 29;

  private static final int START_Y = 28;

  /** The easternmost tile that touches the zone, where a trip to the east starts. */
  private static final int LAST_START_X = ZONE_X + 1;

  private static final int BYPASS_X = 15;
  private static final int MAX_ROUTE_STEPS = TripRoads.MAX_ROUTE_STEPS;

  private final CityParts parts = TownFixture.flatParts(1);

  CheapestRouteTrafficTest() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  private void buildColumn(int x, int fromY, int toY, char tile) {
    for (int y = fromY; y <= toY; y++) {
      parts.getMap().setTile(x, y, tile);
    }
  }

  private void buildRow(int y, int fromX, int toX) {
    for (int x = fromX; x <= toX; x++) {
      parts.getMap().setTile(x, y, ROADS);
    }
  }

  private int makeTraffic() {
    return new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y);
  }

  /** The upper left tiles of the overlay cells with traffic, as {@code x,y}, row by row. */
  private static List<String> loadedTiles(CityParts parts) {
    CityMap map = parts.getMap();
    List<String> loaded = new ArrayList<>();
    for (int y = 0; y < map.getHeight(); y += 2) {
      for (int x = 0; x < map.getWidth(); x += 2) {
        if (parts.getScans().getTrafficDensity(x, y) > 0) {
          loaded.add(x + "," + y);
        }
      }
    }
    return loaded;
  }

  @Test
  void aTripLoadsOnlyTheShortWay() {
    buildColumn(ROAD_X, 20, START_Y, ROADS);
    buildRow(26, BYPASS_X, ROAD_X);
    buildColumn(BYPASS_X, 20, 26, ROADS);
    buildRow(20, BYPASS_X, ROAD_X);
    parts.getMap().setTile(ROAD_X, 19, COMBASE);

    makeTraffic();

    assertThat(loadedTiles(parts)).containsExactly("28,20", "28,22", "28,24", "28,26");
  }

  @Test
  void aZoneWithoutARoadFindsNone() {
    assertThat(makeTraffic()).isEqualTo(-1);
  }

  @Test
  void aRoadWithoutDestinationLeadsNowhere() {
    buildColumn(ROAD_X, 20, START_Y, ROADS);

    assertThat(makeTraffic()).isZero();
  }

  @Test
  void theLongestRouteArrives() {
    buildRow(START_Y, LAST_START_X, LAST_START_X + MAX_ROUTE_STEPS);
    parts.getMap().setTile(LAST_START_X + MAX_ROUTE_STEPS + 1, START_Y, COMBASE);

    assertThat(makeTraffic()).isEqualTo(1);
  }

  @Test
  void aLongerRouteLeadsNowhere() {
    buildRow(START_Y, LAST_START_X, LAST_START_X + MAX_ROUTE_STEPS + 1);
    parts.getMap().setTile(LAST_START_X + MAX_ROUTE_STEPS + 2, START_Y, COMBASE);

    assertThat(makeTraffic()).isZero();
  }

  @Test
  void aTripByRailLoadsNoRoadWithoutRailCapacity() {
    parts.getSettings().switchRule(CityRule.RAIL_CAPACITY, /* on= */ false);
    buildColumn(ROAD_X, 20, START_Y, LHRAIL);
    parts.getMap().setTile(ROAD_X, 19, COMBASE);

    makeTraffic();

    assertThat(loadedTiles(parts)).isEmpty();
  }
}

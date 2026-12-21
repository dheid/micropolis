package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;

import java.util.List;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * A modern city with a residential zone whose trips can drive along a straight road to a shop, and
 * a way around that road, for the tests of the route of a zone.
 */
final class RouteTown {
  static final int X = 30;
  static final int Y = 30;

  /** The row of road below the zone, whose tile at {@link #FIRST_X} is where a trip starts. */
  static final int ROAD_Y = Y + 2;

  /** The first and the last tile of the straight road, which has 8 tiles. */
  static final int FIRST_X = X + 1;

  static final int LAST_X = X + 8;

  /** The row of the detour, two tiles below the straight road. */
  private static final int DETOUR_Y = ROAD_Y + 2;

  /** Enough trips to fill a cell of the traffic map. */
  private static final int TRIPS_TO_JAM = 5;

  @Getter private final CityParts parts = TownFixture.flatParts(1);
  @Getter private final City city = new City(parts);

  RouteTown() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);
  }

  /** The route of the zone as the query tool finds it. */
  List<CityLocation> route() {
    return city.getZoneQuery().statusAt(X, Y).getRoute();
  }

  void straightRoadToAShop() {
    for (int x = FIRST_X; x <= LAST_X; x++) {
      parts.getMap().setTile(x, ROAD_Y, ROADS);
    }
    parts.getMap().setTile(LAST_X + 1, ROAD_Y, COMBASE);
  }

  void jamStraightRoad() {
    for (int x = FIRST_X; x <= LAST_X; x++) {
      for (int trip = 0; trip < TRIPS_TO_JAM; trip++) {
        parts.getScans().getTraffic().addTrip(x, ROAD_Y, parts.getRandom());
      }
    }
  }

  /** A way around below the straight road, which ends beside the shop from the south. */
  void detour() {
    for (int y = ROAD_Y + 1; y <= DETOUR_Y; y++) {
      parts.getMap().setTile(FIRST_X, y, ROADS);
    }
    for (int x = FIRST_X; x <= LAST_X + 1; x++) {
      parts.getMap().setTile(x, DETOUR_Y, ROADS);
    }
    parts.getMap().setTile(LAST_X + 1, ROAD_Y + 1, ROADS);
  }
}

package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** The further places around a zone where a trip that failed can start. */
class TripStartsTest {

  private static final int ZONE_X = 30;
  private static final int ZONE_Y = 30;

  private final CityMap map = TownFixture.flatParts(1).getMap();
  private final TripRoads roads = new TripRoads(map);
  private final RouteSearch routes = new RouteSearch(map.getWidth(), map.getHeight());

  /** A road along the north side, which takes the places 0 to 2 of the perimeter. */
  TripStartsTest() {
    for (int x = ZONE_X - 1; x <= ZONE_X + 1; x++) {
      map.setTile(x, ZONE_Y - 2, ROADS);
    }
  }

  private void searchFromTheNorth() {
    routes.search(ZONE_X - 1, ZONE_Y - 2, roads.gridFor(ZoneType.RESIDENTIAL), Integer.MAX_VALUE);
  }

  @Test
  void skipsTheOtherTilesOfARoadThatTheSearchReached() {
    // the place 4 of the perimeter, east of the zone
    map.setTile(ZONE_X + 2, ZONE_Y, ROADS);
    searchFromTheNorth();

    assertThat(roads.nextStart(ZONE_X, ZONE_Y, 0, routes)).isEqualTo(4);
  }

  @Test
  void findsNoneBeforeThePlaceAskedFor() {
    map.setTile(ZONE_X + 2, ZONE_Y, ROADS);
    searchFromTheNorth();

    assertThat(roads.nextStart(ZONE_X, ZONE_Y, 5, routes)).isEqualTo(-1);
  }
}

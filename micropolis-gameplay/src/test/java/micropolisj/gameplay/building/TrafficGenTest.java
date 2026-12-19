package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.RAILVPOWERH;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TrafficGenTest {

  private static final int ZONE_X = 30;
  private static final int ZONE_Y = 30;
  private static final int ROAD_X = ZONE_X - 1;
  private static final int FIRST_ROAD_Y = ZONE_Y - 2;

  @ParameterizedTest
  @ValueSource(ints = {RAILHPOWERV, RAILVPOWERH})
  void railCrossingAPowerLineCountsAsRoadAccess(int crossing) {
    CityParts parts = TownFixture.flatParts(1);
    parts.getMap().setTile(ZONE_X - 1, ZONE_Y - 2, (char) crossing);

    boolean found = new TrafficGen(parts).findPerimeterRoad(ZONE_X, ZONE_Y);

    assertThat(found).isTrue();
  }

  private static void buildRoad(CityParts parts, int length) {
    for (int i = 0; i < length; i++) {
      parts.getMap().setTile(ROAD_X, FIRST_ROAD_Y - i, ROADS);
    }
  }

  private static CityParts routeToDestination() {
    CityParts parts = TownFixture.flatParts(1);
    buildRoad(parts, 5);
    parts.getMap().setTile(ROAD_X, FIRST_ROAD_Y - 5, COMBASE);
    return parts;
  }

  @Test
  void findsNoTrafficWithoutARoadAroundTheZone() {
    CityParts parts = TownFixture.flatParts(1);

    int result = new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y);

    assertThat(result).isEqualTo(-1);
  }

  @Test
  void aRoadWithoutDestinationLeadsNowhere() {
    CityParts parts = TownFixture.flatParts(1);
    buildRoad(parts, 2);

    int result = new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y);

    assertThat(result).isZero();
  }

  @Test
  void aRoadToADestinationArrives() {
    CityParts parts = routeToDestination();

    int result = new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y);

    assertThat(result).isEqualTo(1);
  }

  @Test
  void arrivingTrafficLoadsTheRoadsOfTheRoute() {
    CityParts parts = routeToDestination();

    new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y);

    assertThat(parts.getScans().getTrafficDensity(ROAD_X, FIRST_ROAD_Y - 1)).isPositive();
  }
}

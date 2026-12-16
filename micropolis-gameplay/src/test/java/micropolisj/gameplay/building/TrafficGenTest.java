package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.RAILVPOWERH;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TrafficGenTest {

  private static final int ZONE_X = 30;
  private static final int ZONE_Y = 30;

  @ParameterizedTest
  @ValueSource(ints = {RAILHPOWERV, RAILVPOWERH})
  void railCrossingAPowerLineCountsAsRoadAccess(int crossing) {
    CityParts parts = TownFixture.flatParts(1);
    parts.getMap().setTile(ZONE_X - 1, ZONE_Y - 2, (char) crossing);

    boolean found = new TrafficGen(parts).findPerimeterRoad(ZONE_X, ZONE_Y);

    assertThat(found).isTrue();
  }
}

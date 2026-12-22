package micropolisj.gameplay.building;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** A road and a rail side by side, in the same cells of the traffic map. */
class RailBesideRoadTest {

  private static final int ROAD_X = 30;
  private static final int RAIL_X = 31;
  private static final int Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final RoadBuilder roads = new RoadBuilder(parts);

  RailBesideRoadTest() {
    roads.column(ROAD_X, Y, Y);
    roads.railColumn(RAIL_X, Y, Y);
  }

  @Test
  void theTrainsPutNoCarsOnTheRoad() {
    roads.jamRailColumn(RAIL_X, Y, Y);

    assertThat(parts.getScans().getTrafficDensity(ROAD_X, Y)).isZero();
  }
}

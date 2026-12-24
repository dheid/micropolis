package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.BRWH;
import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.INTERSECTION;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RoadLanesTest {

  @Test
  void leadsAStraightRoadLeftAndRight() {
    RoadMap map = new RoadMap().road(5, 3, 7);

    assertThat(RoadLanes.ways(map, 5, 5)).containsExactlyInAnyOrder(Heading.EAST, Heading.WEST);
  }

  @Test
  void leadsACrossingFourWays() {
    RoadMap map =
        new RoadMap()
            .road(5, 3, 7)
            .set(5, 5, INTERSECTION)
            .set(5, 4, ROADS + 1)
            .set(5, 6, ROADS + 1);

    assertThat(RoadLanes.ways(map, 5, 5)).containsExactlyInAnyOrder(Heading.values());
  }

  @Test
  void leadsADeadEndOneWay() {
    RoadMap map = new RoadMap().road(5, 3, 7);

    assertThat(RoadLanes.ways(map, 3, 5)).containsExactly(Heading.EAST);
  }

  @Test
  void readsTheShapeOfARoadWithTraffic() {
    RoadMap map = new RoadMap().road(5, 3, 7).set(5, 5, LTRFBASE + 2);

    assertThat(RoadLanes.ways(map, 5, 5)).containsExactlyInAnyOrder(Heading.EAST, Heading.WEST);
  }

  @Test
  void crossesARailAlongTheRoad() {
    RoadMap map = new RoadMap().set(5, 4, ROADS + 1).set(5, 5, HRAILROAD).set(5, 6, ROADS + 1);

    assertThat(RoadLanes.ways(map, 5, 5)).containsExactlyInAnyOrder(Heading.NORTH, Heading.SOUTH);
  }

  @Test
  void leadsNoWayOverAnOpenBridge() {
    RoadMap map = new RoadMap().road(5, 3, 7).set(5, 5, BRWH);

    assertThat(RoadLanes.ways(map, 5, 5)).isEmpty();
  }

  @Test
  void keepsARightLaneForEachDirection() {
    assertThat(RoadLanes.laneY(Heading.EAST, ROADS))
        .isPositive()
        .isEqualTo(-RoadLanes.laneY(Heading.WEST, ROADS))
        .isEqualTo(RoadLanes.laneX(Heading.NORTH, ROADS));
  }

  @Test
  void showsAHeavilyTravelledRoadWithoutItsCars() {
    assertThat(RoadLanes.withoutCars(LTRFBASE + 64 + 2)).isEqualTo(ROADS);
  }

  @Test
  void leavesAnOpenBridgeAsItIs() {
    assertThat(RoadLanes.withoutCars(BRWH)).isEqualTo(BRWH);
  }
}

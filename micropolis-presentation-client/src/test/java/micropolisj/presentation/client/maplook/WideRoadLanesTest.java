package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.INTERSECTION;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.WIDE_HEAVY_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_HROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS2;
import static micropolisj.foundation.map.TileConstants.wideRoadOf;
import static micropolisj.presentation.client.maplook.TrafficRuns.cars;
import static micropolisj.presentation.client.maplook.TrafficRuns.run;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import org.junit.jupiter.api.Test;

class WideRoadLanesTest {
  private static final int ROW = 5;
  private static final int HEAVY = 240;

  /** The half of the median strip with its trees on the modern picture: 3 of 32 pixels. */
  private static final float HALF_MEDIAN = 3f / 32;

  /** The half of the width of a car on the modern picture: 2.5 of 32 pixels. */
  private static final float HALF_CAR = 2.5f / 32;

  @Test
  void leadsAWideRoadLeftAndRight() {
    RoadMap map = new RoadMap().wideRoad(ROW, 3, 7);

    assertThat(RoadLanes.ways(map, 5, ROW)).containsExactlyInAnyOrder(Heading.EAST, Heading.WEST);
  }

  @Test
  void leadsAWideCrossingFourWays() {
    RoadMap map =
        new RoadMap()
            .wideRoad(ROW, 3, 7)
            .set(5, ROW, wideRoadOf(INTERSECTION))
            .set(5, ROW - 1, WIDE_ROADS2)
            .set(5, ROW + 1, WIDE_ROADS2);

    assertThat(RoadLanes.ways(map, 5, ROW)).containsExactlyInAnyOrder(Heading.values());
  }

  @Test
  void leadsAWideRoadOnBelowAPowerLine() {
    RoadMap map = new RoadMap().wideRoad(ROW, 3, 7).set(5, ROW, WIDE_HROADPOWER);

    assertThat(RoadLanes.ways(map, 5, ROW)).containsExactlyInAnyOrder(Heading.EAST, Heading.WEST);
  }

  @Test
  void leadsFromANormalRoadToAWideOne() {
    RoadMap map = new RoadMap().road(ROW, 3, 5).wideRoad(ROW, 6, 8);

    assertThat(RoadLanes.ways(map, 5, ROW)).contains(Heading.EAST);
  }

  @Test
  void keepsTheCarsOfAWideRoadOffItsMedianStrip() {
    TrafficFlow flow =
        new TrafficFlow(
            new Random(1), new RoadMap().wideRoad(ROW, 0, 15), new RowDensity().row(ROW, HEAVY));
    run(flow, 600);

    assertThat(cars(flow))
        .isNotEmpty()
        .allMatch(car -> Math.abs(car[1] - ROW - 0.5f) >= HALF_MEDIAN + HALF_CAR);
  }

  @Test
  void showsABusyWideRoadWithoutItsCars() {
    assertThat(RoadLanes.withoutCars(WIDE_HEAVY_TRAFFIC)).isEqualTo(WIDE_ROADS);
  }

  @Test
  void keepsTheLaneOfANormalRoadCloserToItsMiddle() {
    assertThat(RoadLanes.laneY(Heading.EAST, ROADS))
        .isPositive()
        .isLessThan(RoadLanes.laneY(Heading.EAST, wideRoadOf(ROADS)));
  }
}

package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.presentation.client.maplook.TrafficRuns.cars;
import static micropolisj.presentation.client.maplook.TrafficRuns.run;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import org.junit.jupiter.api.Test;

class TrafficFlowTest {
  private static final int HEAVY = 240;
  private static final int LIGHT = 70;

  private final RoadMap map = new RoadMap().road(5, 0, 15);
  private final RowDensity density = new RowDensity();

  private TrafficFlow flow() {
    return new TrafficFlow(new Random(1), map, density);
  }

  private int carsAfter(int densityOfTheRoad) {
    density.row(5, densityOfTheRoad);
    TrafficFlow flow = flow();
    run(flow, 600);
    return flow.getCount();
  }

  @Test
  void putsNoCarOnARoadWithoutTraffic() {
    assertThat(carsAfter(0)).isZero();
  }

  @Test
  void putsMoreCarsOnAHeavilyTravelledRoad() {
    assertThat(carsAfter(HEAVY)).isGreaterThan(carsAfter(LIGHT));
  }

  @Test
  void keepsEveryCarOnTheRoad() {
    density.row(5, HEAVY);
    TrafficFlow flow = flow();
    run(flow, 600);

    assertThat(cars(flow)).isNotEmpty().allMatch(car -> (int) car[1] == 5);
  }

  @Test
  void neverKeepsMoreThanTheMostCars() {
    for (int y = 0; y < RoadMap.SIZE; y++) {
      map.road(y, 0, 15);
      density.row(y, HEAVY);
    }
    TrafficFlow flow = flow();
    run(flow, 2000);

    assertThat(flow.getCount()).isEqualTo(TrafficFlow.MAX_CARS);
  }

  @Test
  void dropsTheCarsThatLeaveTheView() {
    density.row(5, HEAVY);
    TrafficFlow flow = flow();
    run(flow, 100);

    flow.advance(50, 0, 8, RoadMap.SIZE, RoadMap.SIZE);

    assertThat(flow.getCount()).isZero();
  }

  @Test
  void dropsTheCarsOfARoadThatLosesItsTraffic() {
    density.row(5, HEAVY);
    TrafficFlow flow = flow();
    run(flow, 100);
    density.row(5, 0);

    run(flow, 1);

    assertThat(flow.getCount()).isZero();
  }

  @Test
  void drivesSlowerInAJam() {
    assertThat(TrafficFlow.speedAt(255)).isLessThan(TrafficFlow.speedAt(LIGHT) / 3);
  }

  @Test
  void leavesACarlessTileAlone() {
    map.set(3, 3, ROADS);
    density.row(3, HEAVY);
    TrafficFlow flow = flow();
    run(flow, 200);

    assertThat(flow.getCount()).isZero();
  }
}

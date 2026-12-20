package micropolisj.presentation.client.maplook;

import java.util.ArrayList;
import java.util.List;

/** Lets the cars of a flow drive and tells where they are. */
final class TrafficRuns {
  private TrafficRuns() {}

  static void run(TrafficFlow flow, int steps) {
    for (int i = 0; i < steps; i++) {
      flow.advance(50, 0, 0, RoadMap.SIZE, RoadMap.SIZE);
    }
  }

  static List<float[]> cars(TrafficFlow flow) {
    List<float[]> cars = new ArrayList<>();
    flow.forEach((x, y, heading, color) -> cars.add(new float[] {x, y}));
    return cars;
  }
}

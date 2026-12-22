package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

/** The trains of the traffic map in a checkpoint. */
class RailTrafficLayoutTest {

  private static final int X = 30;
  private static final int Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  RailTrafficLayoutTest() {
    parts.getScans().getTraffic().addRailTrip(X, Y);
  }

  private int trains() {
    return parts.getScans().getRailDensity().valueAt(X, Y);
  }

  @Test
  void aCheckpointKeepsTheTrains() {
    int before = trains();
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    parts.getScans().getTraffic().addRailTrip(X, Y);

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(trains()).isEqualTo(before);
  }

  @Test
  void aCheckpointFromBeforeRestoresACityWithoutTrains() throws IOException {
    city.getStorage()
        .getCheckpoints()
        .restore(EarlierLayoutsTest.read(StateLayout.COASTAL_SEAPORTS));

    assertThat(trains()).isZero();
  }
}

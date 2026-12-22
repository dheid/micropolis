package micropolisj.gameplay.checkpoint;

import static micropolisj.gameplay.checkpoint.EarlierLayoutsTest.read;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

/** The series of the history in checkpoints from before the game kept them. */
class EarlierHistoryTest {

  @Test
  void aCheckpointFromBeforeTheTrafficHistoryRestoresAnEmptySeries() throws IOException {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getHistory().getTraffic()[0] = 99;

    city.getStorage().getCheckpoints().restore(read(StateLayout.TRIP_CENSUS));

    assertThat(parts.getHistory().getTraffic()).containsOnly(0);
  }

  @Test
  void aCheckpointFromBeforeThePowerHistoryRestoresAnEmptySeries() throws IOException {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getHistory().getPower()[0] = 99;

    city.getStorage().getCheckpoints().restore(read(StateLayout.DEMAND_BRAKES));

    assertThat(parts.getHistory().getPower()).containsOnly(0);
  }
}

package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

class WorkingCountersLayoutTest {

  @Test
  void aCheckpointFromBeforeTheWorkingCountersRestoresACityWithNoneWorking() throws IOException {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getCensus().count(CensusCounter.WORKING_STADIUM);

    city.getStorage().getCheckpoints().restore(EarlierLayoutsTest.read(StateLayout.TRIP_HISTORY));

    assertThat(parts.getCensus().get(CensusCounter.WORKING_STADIUM)).isZero();
  }

  @Test
  void aCheckpointKeepsTheWorkingCounters() {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getCensus().count(CensusCounter.WORKING_AIRPORT);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    parts.getCensus().clear();

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(parts.getCensus().get(CensusCounter.WORKING_AIRPORT)).isEqualTo(1);
  }
}

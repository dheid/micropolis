package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

class CoastalSeaportLayoutTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  @Test
  void aCheckpointFromBeforeTheCoastalSeaportsTakesEverySeaportAsOne() throws IOException {
    city.getStorage().getCheckpoints().restore(EarlierLayoutsTest.read(StateLayout.CITY_CENTER));

    assertThat(parts.getCensus().get(CensusCounter.COASTAL_SEAPORT))
        .isPositive()
        .isEqualTo(parts.getCensus().get(CensusCounter.SEAPORT));
  }

  @Test
  void aCheckpointKeepsTheCoastalSeaports() {
    parts.getCensus().count(CensusCounter.COASTAL_SEAPORT);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    parts.getCensus().clear();

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(parts.getCensus().get(CensusCounter.COASTAL_SEAPORT)).isEqualTo(1);
  }
}

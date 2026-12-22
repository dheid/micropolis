package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.state.StateLayout;
import micropolisj.gameplay.view.DemandBrake;
import org.junit.jupiter.api.Test;

class DemandBrakeCheckpointTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  @Test
  void aCheckpointRestoresTheBrakes() {
    parts.getDemand().setComBrake(DemandBrake.FEW_CUSTOMERS);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    City restored = new City(new Random(1));

    restored.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(restored.getDemand().getComBrake()).isEqualTo(DemandBrake.FEW_CUSTOMERS);
  }

  @Test
  void aCheckpointFromBeforeTheBrakesRestoresACityWithoutThem() throws IOException {
    parts.getDemand().setResBrake(DemandBrake.FEW_JOBS);

    city.getStorage().getCheckpoints().restore(EarlierLayoutsTest.read(StateLayout.POWER_SUPPLY));

    assertThat(city.getDemand().getResBrake()).isEqualTo(DemandBrake.NONE);
  }
}

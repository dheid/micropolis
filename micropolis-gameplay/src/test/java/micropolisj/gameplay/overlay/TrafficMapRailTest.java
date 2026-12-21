package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TrafficMapRailTest {

  private final TrafficMap traffic = new TrafficMap(8, 8);

  @Test
  void aTrainCountsAQuarterOfACarTrip() {
    traffic.addRailTrip(0, 0);

    assertThat(traffic.getDensity().valueAt(0, 0)).isEqualTo(12);
  }

  @Test
  void trainsNeverExceedTheJamDensity() {
    for (int train = 0; train < 30; train++) {
      traffic.addRailTrip(0, 0);
    }

    assertThat(traffic.getDensity().valueAt(0, 0)).isEqualTo(240);
  }
}

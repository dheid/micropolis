package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class TrafficMapTest {

  private final TrafficMap traffic = new TrafficMap(8, 8);
  private final Random random = new Random(1);

  private void trips(int count) {
    for (int i = 0; i < count; i++) {
      traffic.addTrip(0, 0, random);
    }
  }

  @Test
  void countsEveryTrip() {
    trips(2);

    assertThat(traffic.getDensity().valueAt(1, 1)).isEqualTo(100);
  }

  @Test
  void neverExceedsTheJamDensity() {
    trips(20);

    assertThat(traffic.getDensity().valueAt(0, 0)).isEqualTo(240);
  }

  @Test
  void reportsAJammedPlaceOnEverySixthTrip() {
    trips(5);

    long jams = IntStream.range(0, 6000).filter(i -> traffic.addTrip(0, 0, random)).count();

    assertThat(jams).isBetween(900L, 1100L);
  }

  @Test
  void decaysFasterWhenHeavy() {
    trips(5);

    traffic.decay();

    assertThat(traffic.getDensity().valueAt(0, 0)).isEqualTo(206);
  }

  @Test
  void neverDecaysBelowZero() {
    trips(1);
    for (int i = 0; i < 3; i++) {
      traffic.decay();
    }

    assertThat(traffic.getDensity().valueAt(0, 0)).isZero();
  }

  @Test
  void averagesTheDevelopedPlacesOnly() {
    trips(2);
    OverlayGrid landValue = new OverlayGrid(8, 8, OverlayGrid.HALF);
    landValue.setCell(0, 0, 1);

    // four tiles with 100 each, divided by five as in the original, times 2.4
    assertThat(TrafficMap.average(traffic.getDensity(), landValue, 8, 8)).isEqualTo(192);
  }
}

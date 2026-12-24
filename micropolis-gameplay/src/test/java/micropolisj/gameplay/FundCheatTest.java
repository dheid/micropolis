package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class FundCheatTest {
  private final City city = new City(new Random(1));
  private final AtomicInteger earthquakes = new AtomicInteger();

  private void cheat(int times) {
    city.getMapEvents().addEarthquakeListener(earthquakes::incrementAndGet);
    IntStream.range(0, times).forEach(i -> city.getFundCheat().run());
  }

  @Test
  void paysTenThousandEveryTime() {
    int before = city.getBudget().getTotalFunds();

    cheat(4);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(before + 40_000);
  }

  @Test
  void sparesTheCityFourTimes() {
    cheat(4);

    assertThat(earthquakes).hasValue(0);
  }

  @Test
  void shakesTheCityAtTheFifthUse() {
    cheat(5);

    assertThat(earthquakes).hasValue(1);
  }

  @Test
  void countsAnewAfterTheEarthquake() {
    cheat(10);

    assertThat(earthquakes).hasValue(2);
  }
}

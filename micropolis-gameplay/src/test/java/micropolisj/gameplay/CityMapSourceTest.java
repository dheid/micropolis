package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.timing.WindDirection;
import org.junit.jupiter.api.Test;

class CityMapSourceTest {
  // the sixth month of a year
  private static final int JUNE = 20;

  private final CityParts parts = new CityParts(new Random(1));
  private final City city = new City(parts);

  @Test
  void tellsTheMapsTheWindOfTheMonth() {
    parts.getClock().setCityTime(JUNE);

    assertThat(city.getMapSource().wind().get()).isEqualTo(WindDirection.WEST);
  }
}

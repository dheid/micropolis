package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CityRectTest {

  @Test
  void equalRectanglesHaveEqualHashCodes() {
    CityRect first = new CityRect(1, 2, 3, 4);
    CityRect second = new CityRect(1, 2, 3, 4);

    assertThat(first).hasSameHashCodeAs(second);
  }
}

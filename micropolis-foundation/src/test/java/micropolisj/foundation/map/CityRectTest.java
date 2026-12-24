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

  @Test
  void drawsAHorizontalLineForAWideWay() {
    assertThat(CityRect.lineBetween(new CityLocation(9, 5), new CityLocation(4, 7)))
        .isEqualTo(new CityRect(4, 5, 6, 1));
  }

  @Test
  void drawsAVerticalLineForATallWay() {
    assertThat(CityRect.lineBetween(new CityLocation(9, 5), new CityLocation(7, 1)))
        .isEqualTo(new CityRect(9, 1, 1, 5));
  }
}

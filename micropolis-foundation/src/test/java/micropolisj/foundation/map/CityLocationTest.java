package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CityLocationTest {

  @ParameterizedTest
  @CsvSource({"4, 2, true", "4, 3, false", "3, 2, false"})
  void equalsLocationsWithTheSameCoordinates(int x, int y, boolean expected) {
    assertThat(new CityLocation(4, 2).equals(new CityLocation(x, y))).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"4, 2", "0, 0", "-1, 7"})
  void equalLocationsShareTheHashCode(int x, int y) {
    assertThat(new CityLocation(x, y)).hasSameHashCodeAs(new CityLocation(x, y));
  }
}

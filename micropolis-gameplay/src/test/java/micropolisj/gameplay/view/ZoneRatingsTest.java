package micropolisj.gameplay.view;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ZoneRatingsTest {

  @ParameterizedTest
  @CsvSource({"0, 1", "63, 1", "64, 2", "192, 4"})
  void ratesThePopulationDensity(int value, int level) {
    assertThat(ZoneRatings.ofPopulationDensity(value)).isEqualTo(level);
  }

  @ParameterizedTest
  @CsvSource({"29, 5", "30, 6", "79, 6", "80, 7", "149, 7", "150, 8"})
  void ratesTheLandValue(int value, int level) {
    assertThat(ZoneRatings.ofLandValue(value)).isEqualTo(level);
  }

  @ParameterizedTest
  @CsvSource({"0, 9", "64, 10", "192, 12"})
  void ratesTheCrime(int value, int level) {
    assertThat(ZoneRatings.ofCrime(value)).isEqualTo(level);
  }

  @ParameterizedTest
  @CsvSource({"0, 14", "127, 14", "128, 15", "192, 16"})
  void ratesThePollution(int value, int level) {
    assertThat(ZoneRatings.ofPollution(value)).isEqualTo(level);
  }
}

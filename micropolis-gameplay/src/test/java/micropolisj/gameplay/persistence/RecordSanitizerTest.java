package micropolisj.gameplay.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RecordSanitizerTest {

  /** The values that can never become negative, each with a way to make it negative. */
  private static Stream<Arguments> valuesThatCannotBeNegative() {
    return Stream.of(
        value("city time", city -> city.withCityTime(-5), CityRecord::cityTime),
        value("crime ramp", city -> city.withCrimeRamp(-1), CityRecord::crimeRamp),
        value("pollution ramp", city -> city.withPolluteRamp(-1), CityRecord::polluteRamp),
        value(
            "land value average",
            city -> city.withLandValueAverage(-1),
            CityRecord::landValueAverage),
        value("crime average", city -> city.withCrimeAverage(-1), CityRecord::crimeAverage),
        value(
            "pollution average",
            city -> city.withPollutionAverage(-1),
            CityRecord::pollutionAverage));
  }

  private static Arguments value(
      String name, UnaryOperator<CityRecord> negative, ToIntFunction<CityRecord> value) {
    return Arguments.argumentSet(name, negative, value);
  }

  @Test
  void keepsValuesTheSimulationCanProduce() {
    assertThat(RecordSanitizer.sanitize(ExampleCity.VALUES)).isEqualTo(ExampleCity.VALUES);
  }

  @ParameterizedTest
  @MethodSource("valuesThatCannotBeNegative")
  void negativeValueBecomesZero(
      UnaryOperator<CityRecord> negative, ToIntFunction<CityRecord> value) {
    CityRecord loaded = negative.apply(ExampleCity.VALUES);

    assertThat(value.applyAsInt(RecordSanitizer.sanitize(loaded))).isZero();
  }

  @Test
  void negativeCityClassBecomesVillage() {
    CityRecord loaded = ExampleCity.VALUES.withCityClass(-1);

    assertThat(RecordSanitizer.sanitize(loaded).cityClass()).isZero();
  }

  @Test
  void cityClassAboveMegalopolisBecomesVillage() {
    CityRecord loaded = ExampleCity.VALUES.withCityClass(6);

    assertThat(RecordSanitizer.sanitize(loaded).cityClass()).isZero();
  }

  @Test
  void megalopolisStaysMegalopolis() {
    CityRecord loaded = ExampleCity.VALUES.withCityClass(5);

    assertThat(RecordSanitizer.sanitize(loaded).cityClass()).isEqualTo(5);
  }

  @Test
  void cityScoreBelowOneBecomesNeutral() {
    CityRecord loaded = ExampleCity.VALUES.withCityScore(0);

    assertThat(RecordSanitizer.sanitize(loaded).cityScore()).isEqualTo(500);
  }

  @Test
  void cityScoreAboveNineHundredNinetyNineBecomesNeutral() {
    CityRecord loaded = ExampleCity.VALUES.withCityScore(1000);

    assertThat(RecordSanitizer.sanitize(loaded).cityScore()).isEqualTo(500);
  }

  @Test
  void highestCityScoreStays() {
    CityRecord loaded = ExampleCity.VALUES.withCityScore(999);

    assertThat(RecordSanitizer.sanitize(loaded).cityScore()).isEqualTo(999);
  }
}

package micropolisj.foundation.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class UiScaleTest {

  @ParameterizedTest
  @CsvSource({"0, 0", "-5, 0", "110, 100", "190, 200", "9999, 300"})
  void unsupportedValuesAreNormalized(int percent, int expected) {
    assertThat(UiScale.nearest(percent)).isEqualTo(expected);
  }

  @Test
  void offersTheStepsInBetweenOnEverySystem() {
    assertThat(UiScale.choices())
        .containsExactly(UiScale.AUTOMATIC, 100, 125, 150, 175, 200, 250, 300);
  }
}

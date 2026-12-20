package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SmogShadesTest {
  @ParameterizedTest
  @CsvSource({"0, 0", "39, 0", "40, 15", "255, 96", "999, 96"})
  void thickensTheHazeWithThePollution(int pollution, int alpha) {
    assertThat(SmogShades.alphaOf(pollution)).isEqualTo(alpha);
  }
}

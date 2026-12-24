package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.timing.WindDirection;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TreeSwayLeanTest {
  @ParameterizedTest
  @CsvSource({"EAST, 1", "WEST, -1", "NORTH, 0", "SOUTH, 0"})
  void theCrownsLeanOnlyWithTheSidewaysPartOfTheWind(WindDirection wind, int lean) {
    assertThat(TreeSway.leanOf(wind)).isEqualTo(lean);
  }
}

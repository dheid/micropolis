package micropolisj.gameplay.setting;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TunableTest {
  private static final long MAP_TILES = (long) CityMap.DEFAULT_WIDTH * CityMap.DEFAULT_HEIGHT;

  @Test
  void noTwoValuesShareAKey() {
    assertThat(Tunable.values()).extracting(Tunable::getKey).doesNotHaveDuplicates();
  }

  @ParameterizedTest
  @EnumSource
  void theDefaultLiesInTheRange(Tunable tunable) {
    assertThat(tunable.getDefaultValue()).isBetween(tunable.getMinimum(), tunable.getMaximum());
  }

  @Test
  void clearingAndBuildingOnTheWholeMapNeverOverflows() {
    long dearest =
        MAP_TILES * (Tunable.BULLDOZER_COST.getMaximum() + Tunable.PARK_COST.getMaximum());

    assertThat(dearest).isLessThan(Integer.MAX_VALUE);
  }
}

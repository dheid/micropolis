package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class CloudDriftTest {
  private static final int MINUTE = 60_000;

  @Test
  void theFieldHasMovedSixTilesAfterOneMinute() {
    assertThat(CloudDrift.offsetTiles(MINUTE)).isEqualTo(6f);
  }

  @Test
  void theFieldStandsStillAtTheStart() {
    assertThat(CloudDrift.offsetTiles(0)).isZero();
  }

  @Test
  void theFieldMovesInOneFixedDirection() {
    assertThat(CloudDrift.offsetX(MINUTE) / CloudDrift.offsetY(MINUTE))
        .isCloseTo(CloudDrift.WIND_X / CloudDrift.WIND_Y, within(1e-4f));
  }

  @Test
  void theDirectionIsAUnitVector() {
    assertThat(CloudDrift.WIND_X * CloudDrift.WIND_X + CloudDrift.WIND_Y * CloudDrift.WIND_Y)
        .isCloseTo(1f, within(1e-6f));
  }

  @Test
  void theClockComesRoundAfterAWholeNumberOfPatterns() {
    assertThat(CloudDrift.offsetX(CloudDrift.PERIOD_MILLIS) % CloudDrift.PATTERN_TILES).isZero();
  }

  @Test
  void theClockComesRoundAlongTheOtherAxisToo() {
    assertThat(CloudDrift.offsetY(CloudDrift.PERIOD_MILLIS) % CloudDrift.PATTERN_TILES).isZero();
  }
}

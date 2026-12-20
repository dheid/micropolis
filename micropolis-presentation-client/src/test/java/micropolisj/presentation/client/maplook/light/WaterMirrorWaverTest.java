package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class WaterMirrorWaverTest {
  private static final float EPSILON = 1e-5f;

  @Test
  void theWaverStartsAtZeroPhase() {
    assertThat(WaterMirror.phaseOf(0)).isZero();
  }

  @Test
  void theWaverRepeatsAfterItsPeriod() {
    assertThat(WaterMirror.phaseOf(WaterMirror.WAVER_MILLIS + 300))
        .isCloseTo(WaterMirror.phaseOf(300), within(EPSILON));
  }

  @Test
  void theWaverHasMovedHalfWayAfterHalfAPeriod() {
    assertThat(WaterMirror.phaseOf(WaterMirror.WAVER_MILLIS / 2))
        .isCloseTo((float) Math.PI, within(EPSILON));
  }

  @Test
  void theWaverShiftsByFifteenHundredthsOfATile() {
    assertThat(WaterMirror.WAVER).isEqualTo(0.15f);
  }
}

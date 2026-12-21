package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import org.junit.jupiter.api.Test;

/** The time after which the flicker comes round. */
class FireCycleTest {

  @Test
  void flickerComesRoundAfterTheCycle() {
    assertThat(FireLight.flicker(7, 3, FireLight.CYCLE_MILLIS + 123))
        .isCloseTo(FireLight.flicker(7, 3, 123), offset(1e-4f));
  }

  @Test
  void theCycleHasALength() {
    assertThat(FireLight.CYCLE_MILLIS).isPositive();
  }

  @Test
  void theCycleIsAWholeNumberOfBothPeriods() {
    assertThat(
            FireLight.CYCLE_MILLIS % FireLight.SLOW_PERIOD_MILLIS
                + FireLight.CYCLE_MILLIS % FireLight.FAST_PERIOD_MILLIS)
        .isZero();
  }
}

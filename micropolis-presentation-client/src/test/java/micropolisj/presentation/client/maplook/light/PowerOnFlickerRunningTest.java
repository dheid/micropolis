package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PowerOnFlickerRunningTest {
  private static final int PLACES = 10;
  private static final int PLACE = 3;
  private static final long ARRIVAL = 5_000;

  /** A flicker that saw the place without power and then with it at {@link #ARRIVAL}. */
  private static PowerOnFlicker arrived() {
    PowerOnFlicker flicker = new PowerOnFlicker(PLACES);
    flicker.observe(PLACE, /* powered= */ false, 0);
    flicker.observe(PLACE, /* powered= */ true, ARRIVAL);
    return flicker;
  }

  @Test
  void theFlickerRunsWhilePowerIsNew() {
    PowerOnFlicker flicker = arrived();
    flicker.advance(ARRIVAL + 100);

    assertThat(flicker.getRunningCount()).isEqualTo(1);
  }

  @Test
  void theFlickerEndsAfterItsLength() {
    PowerOnFlicker flicker = arrived();
    flicker.advance(ARRIVAL + PowerOnFlicker.FLICKER_MILLIS);

    assertThat(flicker.getRunningCount()).isZero();
  }

  @Test
  void losingThePowerEndsTheFlickerAndDarkensTheWindows() {
    PowerOnFlicker flicker = arrived();
    flicker.observe(PLACE, /* powered= */ false, ARRIVAL + 50);

    assertThat(flicker.getRunningCount()).isZero();
  }

  @Test
  void settlingLightsTheWindowsAtOnce() {
    PowerOnFlicker flicker = arrived();
    flicker.settle();

    assertThat(flicker.areLit(PLACE, /* powered= */ true, ARRIVAL + 100)).isTrue();
  }

  @Test
  void forgettingTheStateStartsNoFlickerForPowerSeenNext() {
    PowerOnFlicker flicker = new PowerOnFlicker(PLACES);
    flicker.observe(PLACE, /* powered= */ false, 0);
    flicker.forget();
    flicker.observe(PLACE, /* powered= */ true, ARRIVAL);

    assertThat(flicker.areLit(PLACE, /* powered= */ true, ARRIVAL + 100)).isTrue();
  }
}

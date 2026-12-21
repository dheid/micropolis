package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PowerOnFlickerTest {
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
  void aPlaceWithoutPowerHasDarkWindows() {
    PowerOnFlicker flicker = new PowerOnFlicker(PLACES);
    flicker.observe(PLACE, /* powered= */ false, 0);

    assertThat(flicker.areLit(PLACE, /* powered= */ false, 0)).isFalse();
  }

  @Test
  void aPlaceSeenWithPowerFromTheStartIsLitAtOnce() {
    PowerOnFlicker flicker = new PowerOnFlicker(PLACES);
    flicker.observe(PLACE, /* powered= */ true, ARRIVAL);

    assertThat(flicker.areLit(PLACE, /* powered= */ true, ARRIVAL)).isTrue();
  }

  @Test
  void theWindowsAreLitWhenPowerArrives() {
    assertThat(arrived().areLit(PLACE, /* powered= */ true, ARRIVAL)).isTrue();
  }

  @Test
  void theWindowsBlinkOutAfterAHundredMillis() {
    assertThat(arrived().areLit(PLACE, /* powered= */ true, ARRIVAL + 100)).isFalse();
  }

  @Test
  void theWindowsAreLitAgainAfterThreeHundredMillis() {
    assertThat(arrived().areLit(PLACE, /* powered= */ true, ARRIVAL + 300)).isTrue();
  }

  @Test
  void theWindowsStayLitAfterTheFlicker() {
    assertThat(arrived().areLit(PLACE, /* powered= */ true, ARRIVAL + 500)).isTrue();
  }

  @Test
  void aSecondReadingOfTheSamePowerDoesNotRestartTheFlicker() {
    PowerOnFlicker flicker = arrived();
    flicker.observe(PLACE, /* powered= */ true, ARRIVAL + 350);

    assertThat(flicker.areLit(PLACE, /* powered= */ true, ARRIVAL + 100)).isFalse();
  }

  @Test
  void recordingStartsNoFlickerWithReducedMotion() {
    PowerOnFlicker flicker = new PowerOnFlicker(PLACES);
    flicker.observe(PLACE, /* powered= */ false, 0);
    flicker.record(PLACE, /* powered= */ true);

    assertThat(flicker.areLit(PLACE, /* powered= */ true, 0)).isTrue();
  }

  @Test
  void theLengthIsFourHundredMillis() {
    assertThat(PowerOnFlicker.FLICKER_MILLIS).isEqualTo(400);
  }
}

package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.maplook.NightTint;
import micropolisj.presentation.client.maplook.TileTints;
import org.junit.jupiter.api.Test;

class DayLightTintTest {
  private static final int MID_GRAY = 0xFF808080;
  private static final int CELL = 2;
  private static final float MIDDLE_OF_DAY = 0.3f;
  private static final float MIDDLE_OF_DUSK = 0.55f;
  private static final float MIDDLE_OF_NIGHT = 0.8f;
  private static final float MIDDLE_OF_DAWN = 0.05f;

  @Test
  void theMiddleOfTheDayHasNoTint() {
    assertThat(DayLight.tintAt(MIDDLE_OF_DAY)).isSameAs(TileTints.none());
  }

  @Test
  void theMiddleOfTheNightHasTheNightTint() {
    assertThat(DayLight.tintAt(MIDDLE_OF_NIGHT)).isSameAs(NightTint.night());
  }

  @Test
  void duskIsWarmerThanDay() {
    assertThat(red(grayAt(MIDDLE_OF_DUSK)) - blue(grayAt(MIDDLE_OF_DUSK)))
        .isGreaterThan(red(MID_GRAY) - blue(MID_GRAY));
  }

  @Test
  void dawnIsCoolerThanDay() {
    assertThat(blue(grayAt(MIDDLE_OF_DAWN))).isGreaterThan(red(grayAt(MIDDLE_OF_DAWN)));
  }

  @Test
  void betweenDayAndDuskTheBlueLiesBetweenTheTwo() {
    assertThat(blue(grayAt(0.425f))).isBetween(blue(grayAt(MIDDLE_OF_DUSK)), blue(MID_GRAY));
  }

  @Test
  void theStartOfTheDawnStillBlendsFromTheNight() {
    assertThat(red(grayAt(0f))).isLessThan(red(grayAt(MIDDLE_OF_DAWN)));
  }

  private static int grayAt(float partOfDay) {
    return DayLight.tintAt(partOfDay).colorOf(CELL, MID_GRAY);
  }

  private static int red(int argb) {
    return argb >> 16 & 0xFF;
  }

  private static int blue(int argb) {
    return argb & 0xFF;
  }
}

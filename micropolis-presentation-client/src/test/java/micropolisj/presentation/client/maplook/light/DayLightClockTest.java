package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DayLightClockTest {
  private final DayLightClock clock = new DayLightClock();

  @Test
  void theFirstTimeGivesATint() {
    assertThat(clock.mixFor(0)).isPresent();
  }

  @Test
  void theSameTimeAgainGivesNoTint() {
    clock.mixFor(5);
    assertThat(clock.mixFor(5)).isEmpty();
  }

  @Test
  void aNewDayAtTheSameHourGivesNoTint() {
    clock.mixFor(1);
    assertThat(clock.mixFor(1 + DayLight.WEEKS_PER_DAY)).isEmpty();
  }

  @Test
  void anotherPartOfTheDayGivesATint() {
    clock.mixFor(0);
    assertThat(clock.mixFor(1)).isPresent();
  }

  @Test
  void aDayGivesAtMostAsManyTintsAsSteps() {
    int tints = 0;
    for (int week = 0; week < DayLight.WEEKS_PER_DAY; week++) {
      tints += clock.mixFor(week).isPresent() ? 1 : 0;
    }
    assertThat(tints).isLessThanOrEqualTo(DayLight.DAY_LIGHT_STEPS);
  }

  @Test
  void afterAResetTheSameTimeGivesATintAgain() {
    clock.mixFor(3);
    clock.reset();
    assertThat(clock.mixFor(3)).isPresent();
  }
}

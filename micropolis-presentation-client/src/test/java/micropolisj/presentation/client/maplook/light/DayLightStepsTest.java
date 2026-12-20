package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class DayLightStepsTest {
  @Test
  void theLightOfTheDayStartsWithTheDawnAtFiveInTheMorning() {
    assertThat(DayLightSteps.stepOf(LocalTime.of(5, 0))).isZero();
  }

  @Test
  void theLastStepBeginsBeforeTheEndOfTheDay() {
    assertThat(DayLightSteps.stepOf(LocalTime.of(4, 59, 59)))
        .isEqualTo(DayLightSteps.DAY_LIGHT_STEPS - 1);
  }

  @Test
  void aStepLastsAnHour() {
    assertThat(
            DayLightSteps.stepOf(LocalTime.of(6, 0))
                - DayLightSteps.stepOf(LocalTime.of(5, 59, 59)))
        .isEqualTo(1);
  }

  @Test
  void aWholeStepRemainsAtItsBeginning() {
    assertThat(DayLightSteps.millisToNextStep(LocalTime.of(12, 0))).isEqualTo(3_600_000L);
  }

  @Test
  void halfAStepRemainsInTheMiddleOfAnHour() {
    assertThat(DayLightSteps.millisToNextStep(LocalTime.of(12, 30))).isEqualTo(1_800_000L);
  }

  @Test
  void aMillisecondRemainsJustBeforeTheNextStep() {
    assertThat(DayLightSteps.millisToNextStep(LocalTime.of(12, 59, 59, 999_000_000))).isEqualTo(1L);
  }

  @Test
  void theNextStepComesAcrossMidnight() {
    assertThat(DayLightSteps.millisToNextStep(LocalTime.of(23, 59, 59))).isEqualTo(1_000L);
  }
}

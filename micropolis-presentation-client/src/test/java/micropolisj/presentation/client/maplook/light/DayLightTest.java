package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DayLightTest {
  @Test
  void aDayLastsFourWeeks() {
    assertThat(DayLight.partOfDay(6)).isEqualTo(0.5f);
  }

  @Test
  void theDayRepeatsEveryFourWeeks() {
    assertThat(DayLight.partOfDay(1001)).isEqualTo(DayLight.partOfDay(1));
  }

  @Test
  void theSharesOfThePhasesMakeTheWholeDay() {
    int sum = 0;
    for (DayPhase phase : DayPhase.values()) {
      sum += phase.getSharePermille();
    }
    assertThat(sum).isEqualTo(1000);
  }

  @Test
  void dayIsLongerThanDawn() {
    assertThat(DayPhase.DAY.getSharePermille()).isGreaterThan(DayPhase.DAWN.getSharePermille());
  }

  @Test
  void theDayStartsWithTheDawn() {
    assertThat(DayLight.phaseAt(0f)).isEqualTo(DayPhase.DAWN);
  }

  @Test
  void theMiddleOfTheNightIsNight() {
    assertThat(DayLight.phaseAt(0.8f)).isEqualTo(DayPhase.NIGHT);
  }

  @Test
  void theLastStepBeginsBeforeTheEndOfTheDay() {
    assertThat(DayLight.stepOf(DayLight.partOfStep(DayLight.DAY_LIGHT_STEPS - 1)))
        .isEqualTo(DayLight.DAY_LIGHT_STEPS - 1);
  }

  @Test
  void theLastPartOfTheDayIsStillTheLastStep() {
    assertThat(DayLight.stepOf(0.999f)).isEqualTo(DayLight.DAY_LIGHT_STEPS - 1);
  }
}

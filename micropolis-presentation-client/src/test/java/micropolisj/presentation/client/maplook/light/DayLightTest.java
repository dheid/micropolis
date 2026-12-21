package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class DayLightTest {
  private static DayPhase phaseAt(int hour) {
    return DayLight.phaseAt(DayLightSteps.partOfStep(DayLightSteps.stepOf(LocalTime.of(hour, 0))));
  }

  private static boolean isNightAt(int hour) {
    return DayLight.isNight(DayLightSteps.partOfStep(DayLightSteps.stepOf(LocalTime.of(hour, 0))));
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
  void sixInTheMorningIsDawn() {
    assertThat(phaseAt(6)).isEqualTo(DayPhase.DAWN);
  }

  @Test
  void noonIsDay() {
    assertThat(phaseAt(12)).isEqualTo(DayPhase.DAY);
  }

  @Test
  void sixInTheEveningIsDusk() {
    assertThat(phaseAt(18)).isEqualTo(DayPhase.DUSK);
  }

  @Test
  void sevenInTheEveningIsDusk() {
    assertThat(phaseAt(19)).isEqualTo(DayPhase.DUSK);
  }

  @Test
  void midnightIsNight() {
    assertThat(phaseAt(0)).isEqualTo(DayPhase.NIGHT);
  }

  @Test
  void theHeadlightsBurnAtSevenInTheEvening() {
    assertThat(isNightAt(19)).isTrue();
  }

  @Test
  void theHeadlightsStayOffAtNoon() {
    assertThat(isNightAt(12)).isFalse();
  }
}

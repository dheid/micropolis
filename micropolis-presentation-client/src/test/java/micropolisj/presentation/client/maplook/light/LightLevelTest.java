package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LightLevelTest {
  private static LightMix middleOf(DayPhase phase) {
    return new LightMix(phase, phase, 0);
  }

  @Test
  void theLightsAreOffByDay() {
    assertThat(LightLevel.forMix(middleOf(DayPhase.DAY))).isZero();
  }

  @Test
  void theLightsAreFullyOnInTheMiddleOfTheNight() {
    assertThat(LightLevel.forMix(middleOf(DayPhase.NIGHT))).isEqualTo(1f);
  }

  @Test
  void theLightsComeOnAtDusk() {
    assertThat(LightLevel.forMix(middleOf(DayPhase.DUSK))).isBetween(0.1f, 0.9f);
  }

  @Test
  void theLightsFadeInFromDayToDusk() {
    assertThat(LightLevel.forMix(new LightMix(DayPhase.DAY, DayPhase.DUSK, 500)))
        .isBetween(0.01f, LightLevel.forMix(middleOf(DayPhase.DUSK)));
  }

  @Test
  void theLightsGrowFromDuskToNight() {
    assertThat(LightLevel.forMix(new LightMix(DayPhase.DUSK, DayPhase.NIGHT, 500)))
        .isBetween(LightLevel.forMix(middleOf(DayPhase.DUSK)), 1f);
  }

  @Test
  void theLightsFadeAtDawn() {
    assertThat(LightLevel.forMix(new LightMix(DayPhase.NIGHT, DayPhase.DAWN, 500)))
        .isBetween(LightLevel.forMix(middleOf(DayPhase.DAWN)), 1f);
  }

  @Test
  void theLightsGoOutByTheMorning() {
    assertThat(LightLevel.forMix(new LightMix(DayPhase.DAWN, DayPhase.DAY, 1000))).isZero();
  }

  @Test
  void theLightsStayOnWhileTheDuskBecomesNightFully() {
    assertThat(LightLevel.forMix(new LightMix(DayPhase.DUSK, DayPhase.NIGHT, 1000))).isEqualTo(1f);
  }
}

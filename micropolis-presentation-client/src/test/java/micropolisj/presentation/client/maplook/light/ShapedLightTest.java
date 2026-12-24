package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ShapedLightTest {
  private static SunLight middleOf(DayPhase phase) {
    return ShapedLight.forMix(new LightMix(phase, phase, 0));
  }

  @Test
  void addsNoLightByDayBecauseThatIsPainted() {
    assertThat(ShapedLight.byDay().light()).isZero();
  }

  @Test
  void throwsFullShadowsByDay() {
    assertThat(middleOf(DayPhase.DAY)).isEqualTo(ShapedLight.byDay());
  }

  @Test
  void addsTheWarmLightOfTheLowSunAtDusk() {
    assertThat(middleOf(DayPhase.DUSK).light()).isEqualTo(1f);
  }

  @Test
  void theSunIsLowerAtDuskThanByDay() {
    assertThat(middleOf(DayPhase.DUSK).slope()).isLessThan(ShapedLight.byDay().slope());
  }

  @Test
  void dawnLooksAsDusk() {
    assertThat(middleOf(DayPhase.DAWN)).isEqualTo(middleOf(DayPhase.DUSK));
  }

  @Test
  void theNightIsDark() {
    assertThat(middleOf(DayPhase.NIGHT).isDark()).isTrue();
  }

  @Test
  void theDayIsNotDark() {
    assertThat(ShapedLight.byDay().isDark()).isFalse();
  }

  @Test
  void theLightFadesBetweenTwoPhases() {
    assertThat(ShapedLight.forMix(new LightMix(DayPhase.DUSK, DayPhase.NIGHT, 500)).light())
        .isEqualTo(0.5f);
  }
}

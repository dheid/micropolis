package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BuildingShadowTest {
  private static LightMix middleOf(DayPhase phase) {
    return new LightMix(phase, phase, 0);
  }

  @Test
  void theShadowsAreFullByDay() {
    assertThat(BuildingShadow.forMix(middleOf(DayPhase.DAY))).isEqualTo(1f);
  }

  @Test
  void thereAreNoShadowsInTheMiddleOfTheNight() {
    assertThat(BuildingShadow.forMix(middleOf(DayPhase.NIGHT))).isZero();
  }

  @Test
  void theShadowsAreWeakWhereTheSunIsLow() {
    assertThat(BuildingShadow.forMix(middleOf(DayPhase.DUSK))).isBetween(0.1f, 0.9f);
  }

  @Test
  void theShadowsAreAsWeakAtDawnAsAtDusk() {
    assertThat(BuildingShadow.forMix(middleOf(DayPhase.DAWN)))
        .isEqualTo(BuildingShadow.forMix(middleOf(DayPhase.DUSK)));
  }

  @Test
  void theShadowsWeakenFromDayToDusk() {
    assertThat(BuildingShadow.forMix(new LightMix(DayPhase.DAY, DayPhase.DUSK, 500)))
        .isBetween(BuildingShadow.forMix(middleOf(DayPhase.DUSK)), 1f);
  }

  @Test
  void theShadowsFadeOutFromDuskToNight() {
    assertThat(BuildingShadow.forMix(new LightMix(DayPhase.DUSK, DayPhase.NIGHT, 500)))
        .isBetween(0f, BuildingShadow.forMix(middleOf(DayPhase.DUSK)));
  }

  @Test
  void theShadowsGrowAgainFromNightToDawn() {
    assertThat(BuildingShadow.forMix(new LightMix(DayPhase.NIGHT, DayPhase.DAWN, 1000)))
        .isEqualTo(BuildingShadow.forMix(middleOf(DayPhase.DAWN)));
  }
}

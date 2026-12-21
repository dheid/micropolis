package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DayLightMixTest {
  @Test
  void theMiddleOfTheDayIsTheDayAlone() {
    assertThat(DayLight.mixAt(0.3f)).isEqualTo(new LightMix(DayPhase.DAY, DayPhase.DAY, 0));
  }

  @Test
  void halfwayFromDayToDuskIsAHalfMix() {
    assertThat(DayLight.mixAt(0.425f)).isEqualTo(new LightMix(DayPhase.DAY, DayPhase.DUSK, 500));
  }

  @Test
  void theEndOfTheNightBlendsIntoTheDawn() {
    assertThat(DayLight.mixAt(0.95f)).isEqualTo(new LightMix(DayPhase.NIGHT, DayPhase.DAWN, 600));
  }

  @Test
  void theStartOfTheDayStillBlendsFromTheNight() {
    assertThat(DayLight.mixAt(0f)).isEqualTo(new LightMix(DayPhase.NIGHT, DayPhase.DAWN, 800));
  }

  @Test
  void theMiddleOfTheNightIsDark() {
    assertThat(DayLight.isNight(0.8f)).isTrue();
  }

  @Test
  void theMiddleOfTheDayIsNotDark() {
    assertThat(DayLight.isNight(0.3f)).isFalse();
  }

  @Test
  void theFirstHalfOfTheDuskIsStillLight() {
    assertThat(DayLight.isNight(0.52f)).isFalse();
  }

  @Test
  void theSecondHalfOfTheDuskIsDark() {
    assertThat(DayLight.isNight(0.58f)).isTrue();
  }

  @Test
  void theFirstHalfOfTheDawnIsDark() {
    assertThat(DayLight.isNight(0.02f)).isTrue();
  }

  @Test
  void theSecondHalfOfTheDawnIsLight() {
    assertThat(DayLight.isNight(0.08f)).isFalse();
  }
}

package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class EffectQualityTest {
  @Test
  void stepsDownFromHighToLow() {
    assertThat(EffectQuality.HIGH.stepDown()).isEqualTo(EffectQuality.LOW);
  }

  @Test
  void stepsDownFromLowToOff() {
    assertThat(EffectQuality.LOW.stepDown()).isEqualTo(EffectQuality.OFF);
  }

  @Test
  void staysOffWhenSteppingDownFromOff() {
    assertThat(EffectQuality.OFF.stepDown()).isEqualTo(EffectQuality.OFF);
  }

  @Test
  void doesNotStepDownFromACustomChoice() {
    assertThatThrownBy(EffectQuality.CUSTOM::stepDown).isInstanceOf(IllegalStateException.class);
  }

  @Test
  void picksTheLowerOfTwoLevels() {
    assertThat(EffectQuality.HIGH.orLower(EffectQuality.LOW)).isEqualTo(EffectQuality.LOW);
  }

  @Test
  void keepsTheLowerLevelWhenTheOtherIsHigher() {
    assertThat(EffectQuality.OFF.orLower(EffectQuality.HIGH)).isEqualTo(EffectQuality.OFF);
  }
}

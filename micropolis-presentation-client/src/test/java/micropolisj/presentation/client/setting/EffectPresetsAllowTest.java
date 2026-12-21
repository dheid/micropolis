package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EffectPresetsAllowTest {
  @Test
  void allowsEveryEffectUnderTheHighCeiling() {
    assertThat(EffectPresets.allows(EffectQuality.HIGH, MapEffect.DISASTER_EFFECTS)).isTrue();
  }

  @Test
  void holdsAnEffectWithALoopBackUnderTheLowCeiling() {
    assertThat(EffectPresets.allows(EffectQuality.LOW, MapEffect.WILDLIFE)).isFalse();
  }

  @Test
  void allowsAnEffectWithoutALoopUnderTheLowCeiling() {
    assertThat(EffectPresets.allows(EffectQuality.LOW, MapEffect.SMOG)).isTrue();
  }

  @Test
  void holdsEveryPresetEffectBackUnderTheOffCeiling() {
    assertThat(EffectPresets.allows(EffectQuality.OFF, MapEffect.SMOG)).isFalse();
  }

  @Test
  void neverHoldsBackTheNightLookWhateverTheCeiling() {
    assertThat(EffectPresets.allows(EffectQuality.OFF, MapEffect.NIGHT_LOOK)).isTrue();
  }
}

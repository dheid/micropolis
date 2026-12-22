package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class EffectPresetsRecognizeTest {
  @Test
  void recognizesTheHighPreset() {
    assertThat(EffectPresets.qualityOf(EffectPresets.onByDefault())).isEqualTo(EffectQuality.HIGH);
  }

  @Test
  void recognizesTheLowPreset() {
    assertThat(EffectPresets.qualityOf(EffectPresets.effects(EffectQuality.LOW)))
        .isEqualTo(EffectQuality.LOW);
  }

  @Test
  void recognizesNoEffectsAsTheOffPreset() {
    assertThat(EffectPresets.qualityOf(Set.of())).isEqualTo(EffectQuality.OFF);
  }

  @Test
  void callsASetThatMatchesNoPresetCustom() {
    assertThat(EffectPresets.qualityOf(Set.of(MapEffect.SMOG))).isEqualTo(EffectQuality.CUSTOM);
  }

  @Test
  void ignoresTheNightLookAndTheDayLightWhenRecognizingAPreset() {
    assertThat(EffectPresets.qualityOf(EnumSet.of(MapEffect.NIGHT_LOOK, MapEffect.DAY_LIGHT)))
        .isEqualTo(EffectQuality.OFF);
  }

  @ParameterizedTest
  @EnumSource(
      value = EffectQuality.class,
      names = {"OFF", "LOW", "HIGH"})
  void recognizesAPresetItAppliedWhateverTheTwoIndependentSwitchesSay(EffectQuality quality) {
    Set<MapEffect> applied =
        EffectPresets.applying(quality, Set.of(MapEffect.NIGHT_LOOK, MapEffect.DAY_LIGHT));

    assertThat(EffectPresets.qualityOf(applied)).isEqualTo(quality);
  }

  @Test
  void keepsTheNightLookWhenApplyingAPreset() {
    assertThat(EffectPresets.applying(EffectQuality.OFF, Set.of(MapEffect.NIGHT_LOOK)))
        .containsExactly(MapEffect.NIGHT_LOOK);
  }

  @Test
  void leavesTheDayLightOutWhenItWasOffBeforeApplyingAPreset() {
    assertThat(EffectPresets.applying(EffectQuality.HIGH, Set.of()))
        .doesNotContain(MapEffect.DAY_LIGHT);
  }
}

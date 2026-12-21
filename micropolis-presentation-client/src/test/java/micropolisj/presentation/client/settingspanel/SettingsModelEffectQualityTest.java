package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.collect.Sets;
import java.util.Set;
import micropolisj.presentation.client.setting.EffectPresets;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.Test;

class SettingsModelEffectQualityTest {
  private final SettingsModel model = new SettingsModel(GameOptions.defaults());

  @Test
  void switchesTheEffectsOfAChosenPresetOn() {
    model.setEffectQuality(EffectQuality.LOW);

    assertThat(model.getOptions().effectsOn())
        .containsExactlyInAnyOrderElementsOf(
            Sets.union(EffectPresets.effects(EffectQuality.LOW), Set.of(MapEffect.DAY_LIGHT)));
  }

  @Test
  void showsTheChosenQuality() {
    model.setEffectQuality(EffectQuality.OFF);

    assertThat(model.getOptions().effectQuality()).isEqualTo(EffectQuality.OFF);
  }

  @Test
  void showsACustomChoiceAfterChangingASwitch() {
    model.setEffect(MapEffect.SMOG, /* on= */ false);

    assertThat(model.getOptions().effectQuality()).isEqualTo(EffectQuality.CUSTOM);
  }

  @Test
  void returnsToTheHighQualityWithReset() {
    model.setEffectQuality(EffectQuality.OFF);
    model.reset();

    assertThat(model.getOptions().effectQuality()).isEqualTo(EffectQuality.HIGH);
  }
}

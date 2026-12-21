package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

class SettingsChoicesEffectQualityTest {
  @Test
  void offersEveryQuality() {
    assertThat(SettingsChoices.EFFECT_QUALITIES).containsExactly(EffectQuality.values());
  }

  @Test
  void namesAQualityByItsText() {
    assertThat(SettingsChoices.effectQualityName(EffectQuality.LOW))
        .isEqualTo(GuiStrings.STRINGS.getString("settings.effect_quality.LOW"));
  }
}

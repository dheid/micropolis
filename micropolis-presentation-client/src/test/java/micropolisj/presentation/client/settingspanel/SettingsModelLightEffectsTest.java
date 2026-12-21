package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.Test;

class SettingsModelLightEffectsTest {
  private final SettingsModel model = new SettingsModel(GameOptions.defaults());

  @Test
  void showsTheNightLookOffAfterSwitchingTheDayLightOn() {
    model.setEffect(MapEffect.NIGHT_LOOK, /* on= */ true);
    model.setEffect(MapEffect.DAY_LIGHT, /* on= */ true);

    assertThat(model.getOptions().effectsOn()).doesNotContain(MapEffect.NIGHT_LOOK);
  }
}

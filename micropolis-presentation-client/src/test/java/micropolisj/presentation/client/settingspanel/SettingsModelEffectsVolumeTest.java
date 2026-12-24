package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;

class SettingsModelEffectsVolumeTest {
  private final SettingsModel model = new SettingsModel(GameOptions.defaults());

  @Test
  void takesTheVolume() {
    model.setEffectsVolume(25);

    assertThat(model.getOptions().effectsVolume()).isEqualTo(25);
  }
}

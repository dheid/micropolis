package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;

class SettingsModelAmbienceTest {
  private final SettingsModel model = new SettingsModel(GameOptions.defaults());

  @Test
  void switchesTheAmbienceOff() {
    model.setAmbience(false);

    assertThat(model.getOptions().ambience()).isFalse();
  }

  @Test
  void takesTheVolumeOfTheAmbience() {
    model.setAmbienceVolume(25);

    assertThat(model.getOptions().ambienceVolume()).isEqualTo(25);
  }
}

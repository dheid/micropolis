package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;

class SettingsModelMusicTest {
  private final SettingsModel model = new SettingsModel(GameOptions.defaults().withMusic(true));

  @Test
  void switchesTheMusicOff() {
    model.setMusic(false);

    assertThat(model.getOptions().music()).isFalse();
  }

  @Test
  void takesTheVolume() {
    model.setMusicVolume(25);

    assertThat(model.getOptions().musicVolume()).isEqualTo(25);
  }
}

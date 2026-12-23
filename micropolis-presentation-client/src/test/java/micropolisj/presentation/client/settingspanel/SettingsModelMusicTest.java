package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MusicStyle;
import org.junit.jupiter.api.Test;

class SettingsModelMusicTest {
  private final SettingsModel model =
      new SettingsModel(
          GameOptions.defaults()
              .withMusic(true)
              .withClassicModeMusic(false)
              .withMusicStyle(MusicStyle.MODERN));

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

  @Test
  void switchesTheMusicOfTheClassicModeOn() {
    model.setClassicModeMusic(true);

    assertThat(model.getOptions().classicModeMusic()).isTrue();
  }

  @Test
  void takesTheStyle() {
    model.setMusicStyle(MusicStyle.CLASSIC);

    assertThat(model.getOptions().musicStyle()).isEqualTo(MusicStyle.CLASSIC);
  }
}

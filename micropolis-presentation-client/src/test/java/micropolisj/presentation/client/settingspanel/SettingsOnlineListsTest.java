package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;

class SettingsOnlineListsTest {

  @Test
  void switchesTheOnlineListsOn() {
    SettingsModel model = new SettingsModel(GameOptions.defaults());

    model.setOnlineScores(true);

    assertThat(model.getOptions().onlineScores()).isTrue();
  }
}

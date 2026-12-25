package micropolisj.presentation.client.score.comparing;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.Test;

class SettingsSwitchTest {

  private final FakePreferenceStore preferences = new FakePreferenceStore();

  private final UserSettings settings = new UserSettings(preferences);

  @Test
  void isOffAtFirst() {
    assertThat(new SettingsSwitch(settings).isOn()).isFalse();
  }

  @Test
  void followsTheSetting() {
    settings.setOptions(settings.getOptions().withOnlineScores(true));

    assertThat(new SettingsSwitch(settings).isOn()).isTrue();
  }

  @Test
  void keepsTheChoiceToSwitchItOn() {
    new SettingsSwitch(settings).switchOn();

    assertThat(new UserSettings(preferences).getOptions().onlineScores()).isTrue();
  }
}

package micropolisj.presentation.client.score.comparing;

import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.setting.UserSettings;

/** The setting that allows loading the online lists, which the window can switch on. */
@RequiredArgsConstructor
public final class SettingsSwitch implements OnlineSetting {
  private final UserSettings settings;

  @Override
  public boolean isOn() {
    return settings.getOptions().onlineScores();
  }

  @Override
  public void switchOn() {
    settings.setOptions(settings.getOptions().withOnlineScores(true));
    settings.store();
  }
}

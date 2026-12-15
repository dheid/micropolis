package micropolisj.presentation.views.setting;

import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;

/** Creates user settings for tests of other packages, backed by memory instead of the system. */
public final class InMemorySettings {
  private InMemorySettings() {}

  public static UserSettings create() {
    return new UserSettings(new FakePreferenceStore());
  }
}

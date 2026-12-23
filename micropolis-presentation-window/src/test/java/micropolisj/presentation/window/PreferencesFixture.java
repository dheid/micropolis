package micropolisj.presentation.window;

import micropolisj.presentation.client.setting.SettingsActions;

/** The preferences of a {@link GameFixture}, applied to its map and its zoom. */
final class PreferencesFixture {

  private PreferencesFixture() {}

  static SettingsActions preferencesOf(GameFixture game) {
    return new SettingsActions(
        game.getSettings(),
        new SwingSettingsSurface(
            () -> game.city().getSettings(), game.getMap(), game.getZoom(), () -> {}),
        () -> {});
  }
}

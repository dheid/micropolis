package micropolisj.presentation.window;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.setting.UserSettings;

/** The cities the player used last, stored with the settings and shown in the menu. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class RecentCities {
  private final UserSettings settings;
  private final Runnable changed;

  void add(String path) {
    settings.addRecentCity(path);
    store();
  }

  void remove(String path) {
    settings.removeRecentCity(path);
    store();
  }

  void clear() {
    settings.clearRecentCities();
    store();
  }

  private void store() {
    settings.store();
    changed.run();
  }
}

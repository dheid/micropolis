package micropolisj.gui;

import micropolisj.gui.setting.UserSettings;

/** The cities the player used last, stored with the settings and shown in the menu. */
final class RecentCities {
  private final UserSettings settings;
  private final Runnable changed;

  RecentCities(UserSettings settings, Runnable changed) {
    this.settings = settings;
    this.changed = changed;
  }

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

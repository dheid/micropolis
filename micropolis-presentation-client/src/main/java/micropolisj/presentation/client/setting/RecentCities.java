package micropolisj.presentation.client.setting;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.persistence.RecentCityRecorder;

/** The cities the player used last, stored with the settings and shown in the menu. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class RecentCities implements RecentCityRecorder {
  private final UserSettings settings;
  private final Runnable changed;

  @Override
  public void remember(String path) {
    settings.addRecentCity(path);
    store();
  }

  @Override
  public void forget(String path) {
    settings.removeRecentCity(path);
    store();
  }

  public void clear() {
    settings.clearRecentCities();
    store();
  }

  private void store() {
    settings.store();
    changed.run();
  }
}

package micropolisj.gui;

import java.util.prefs.Preferences;

/**
 * A {@link PreferenceStore} backed by the {@link java.util.prefs.Preferences} API
 * (java.util.prefs).
 */
public class PreferencesStore implements PreferenceStore {
  private final Preferences prefs;

  public PreferencesStore(Preferences prefs) {
    this.prefs = prefs;
  }

  @Override
  public String get(String key, String defaultValue) {
    return prefs.get(key, defaultValue);
  }

  @Override
  public void put(String key, String value) {
    prefs.put(key, value);
  }

  @Override
  public boolean getBoolean(String key, boolean defaultValue) {
    return prefs.getBoolean(key, defaultValue);
  }

  @Override
  public void putBoolean(String key, boolean value) {
    prefs.putBoolean(key, value);
  }

  @Override
  public int getInt(String key, int defaultValue) {
    return prefs.getInt(key, defaultValue);
  }

  @Override
  public void putInt(String key, int value) {
    prefs.putInt(key, value);
  }

  @Override
  public void remove(String key) {
    prefs.remove(key);
  }
}

package micropolisj.gui;

import java.util.HashMap;
import java.util.Map;

/**
 * An in-memory {@link PreferenceStore} for tests, so the real {@link java.util.prefs.Preferences}
 * backing store is never touched.
 */
class FakePreferenceStore implements PreferenceStore {
  private final Map<String, Object> values = new HashMap<>();

  @Override
  public String get(String key, String defaultValue) {
    Object value = values.get(key);
    return value == null ? defaultValue : String.valueOf(value);
  }

  @Override
  public void put(String key, String value) {
    values.put(key, value);
  }

  @Override
  public boolean getBoolean(String key, boolean defaultValue) {
    Object value = values.get(key);
    if (value == null) {
      return defaultValue;
    }
    if (value instanceof Boolean) {
      return (Boolean) value;
    }
    return Boolean.parseBoolean(String.valueOf(value));
  }

  @Override
  public void putBoolean(String key, boolean value) {
    values.put(key, value);
  }

  @Override
  public int getInt(String key, int defaultValue) {
    Object value = values.get(key);
    if (value == null) {
      return defaultValue;
    }
    if (value instanceof Number) {
      return ((Number) value).intValue();
    }
    return Integer.parseInt(String.valueOf(value));
  }

  @Override
  public void putInt(String key, int value) {
    values.put(key, value);
  }

  @Override
  public void remove(String key) {
    values.remove(key);
  }
}

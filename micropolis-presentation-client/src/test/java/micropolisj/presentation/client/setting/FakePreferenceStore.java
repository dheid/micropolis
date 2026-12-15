package micropolisj.presentation.client.setting;

import java.util.HashMap;
import java.util.Map;

/**
 * An in-memory {@link PreferenceStore} for tests, so the real {@link java.util.prefs.Preferences}
 * backing store is never touched.
 */
public class FakePreferenceStore implements PreferenceStore {
  private final Map<String, Object> values = new HashMap<>();

  @Override
  public String get(String key, String defaultValue) {
    Object value = values.get(key);
    return value == null ? defaultValue : String.valueOf(value);
  }

  @Override
  public void store(String key, String value) {
    values.put(key, value);
  }

  @Override
  public boolean getBoolean(String key, boolean defaultValue) {
    Object value = values.get(key);
    if (value == null) {
      return defaultValue;
    }
    if (value instanceof Boolean b) {
      return b;
    }
    return Boolean.parseBoolean(String.valueOf(value));
  }

  @Override
  public void storeBoolean(String key, boolean value) {
    values.put(key, value);
  }

  @Override
  public int getInt(String key, int defaultValue) {
    Object value = values.get(key);
    if (value == null) {
      return defaultValue;
    }
    if (value instanceof Number number) {
      return number.intValue();
    }
    return Integer.parseInt(String.valueOf(value));
  }

  @Override
  public void storeInt(String key, int value) {
    values.put(key, value);
  }

  @Override
  public void forget(String key) {
    values.remove(key);
  }
}

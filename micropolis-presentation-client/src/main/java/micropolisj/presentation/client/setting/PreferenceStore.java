package micropolisj.presentation.client.setting;

/**
 * A small key/value store for persistent user settings, so they can be tested without touching the
 * real {@link java.util.prefs.Preferences} backing store.
 */
public interface PreferenceStore {
  String get(String key, String defaultValue);

  void store(String key, String value);

  boolean getBoolean(String key, boolean defaultValue);

  void storeBoolean(String key, boolean value);

  int getInt(String key, int defaultValue);

  void storeInt(String key, int value);

  void forget(String key);

  /** Flushes pending writes to the backing store. In-memory stores need to do nothing. */
  default void flush() {
    // nothing to do
  }
}

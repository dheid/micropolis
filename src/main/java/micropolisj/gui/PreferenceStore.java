package micropolisj.gui;

/**
 * A small key/value store for persistent user settings.
 *
 * <p>Kept as an interface (rather than binding directly to {@link java.util.prefs.Preferences}) so
 * settings can be loaded and stored in tests without touching the real preference backing store.
 */
public interface PreferenceStore {
  String get(String key, String defaultValue);

  void put(String key, String value);

  boolean getBoolean(String key, boolean defaultValue);

  void putBoolean(String key, boolean value);

  int getInt(String key, int defaultValue);

  void putInt(String key, int value);

  void remove(String key);

  /** Flushes pending writes to the backing store. In-memory stores need to do nothing. */
  default void flush() {}
}

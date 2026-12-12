package micropolisj.gui;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/** A {@link PreferenceStore} backed by a {@link Preferences} node. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class JavaPreferenceStore implements PreferenceStore {
  private static final Logger LOGGER = Logger.getLogger(JavaPreferenceStore.class.getName());

  private final Preferences node;

  @Override
  public String get(String key, String defaultValue) {
    return node.get(key, defaultValue);
  }

  @Override
  public void put(String key, String value) {
    node.put(key, value);
  }

  @Override
  public boolean getBoolean(String key, boolean defaultValue) {
    return node.getBoolean(key, defaultValue);
  }

  @Override
  public void putBoolean(String key, boolean value) {
    node.putBoolean(key, value);
  }

  @Override
  public int getInt(String key, int defaultValue) {
    return node.getInt(key, defaultValue);
  }

  @Override
  public void putInt(String key, int value) {
    node.putInt(key, value);
  }

  @Override
  public void remove(String key) {
    node.remove(key);
  }

  @Override
  public void flush() {
    try {
      node.flush();
    } catch (BackingStoreException e) {
      // Losing settings must never prevent the game from closing.
      LOGGER.log(Level.WARNING, "Could not persist user settings", e);
    }
  }
}

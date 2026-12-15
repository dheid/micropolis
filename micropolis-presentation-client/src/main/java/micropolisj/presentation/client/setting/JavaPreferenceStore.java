package micropolisj.presentation.client.setting;

import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** A {@link PreferenceStore} backed by a {@link Preferences} node. */
@RequiredArgsConstructor
public final class JavaPreferenceStore implements PreferenceStore {
  private static final Logger LOGGER = LoggerFactory.getLogger(JavaPreferenceStore.class);

  private final Preferences node;

  @Override
  public String get(String key, String defaultValue) {
    return node.get(key, defaultValue);
  }

  @Override
  public void store(String key, String value) {
    node.put(key, value);
  }

  @Override
  public boolean getBoolean(String key, boolean defaultValue) {
    return node.getBoolean(key, defaultValue);
  }

  @Override
  public void storeBoolean(String key, boolean value) {
    node.putBoolean(key, value);
  }

  @Override
  public int getInt(String key, int defaultValue) {
    return node.getInt(key, defaultValue);
  }

  @Override
  public void storeInt(String key, int value) {
    node.putInt(key, value);
  }

  @Override
  public void forget(String key) {
    node.remove(key);
  }

  @Override
  public void flush() {
    try {
      node.flush();
    } catch (BackingStoreException e) {
      // Losing settings must never prevent the game from closing.
      LOGGER.warn("Could not persist user settings", e);
    }
  }
}

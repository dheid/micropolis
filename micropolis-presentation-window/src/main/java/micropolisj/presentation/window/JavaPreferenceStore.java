package micropolisj.presentation.window;

import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.setting.PreferenceStore;

/** A {@link PreferenceStore} backed by a {@link Preferences} node. */
@RequiredArgsConstructor
public final class JavaPreferenceStore implements PreferenceStore {
  private static final String PLAYER_NODE = "/micropolisj/gui";
  private static final System.Logger LOGGER = System.getLogger(JavaPreferenceStore.class.getName());

  private final Preferences node;

  /**
   * The settings of the player. The node is the one of the package the settings class lived in
   * until 2.3.0; a fixed path keeps existing settings when the class moves.
   */
  public static JavaPreferenceStore ofPlayer() {
    return new JavaPreferenceStore(Preferences.userRoot().node(PLAYER_NODE));
  }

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
      LOGGER.log(System.Logger.Level.WARNING, "Could not persist user settings", e);
    }
  }
}

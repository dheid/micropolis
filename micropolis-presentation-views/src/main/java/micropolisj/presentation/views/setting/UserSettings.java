package micropolisj.presentation.views.setting;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.prefs.Preferences;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.setting.FoundSecretList;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.JavaPreferenceStore;
import micropolisj.presentation.client.setting.PreferenceStore;
import micropolisj.presentation.client.setting.RecentCityList;
import micropolisj.presentation.client.setting.StoredOptions;
import micropolisj.subsystem.platform.DisplayScaling;
import org.jspecify.annotations.Nullable;

/**
 * Persistent user settings: the {@link GameOptions}, the window bounds, the recent cities and the
 * found secrets.
 *
 * <p>Changes are kept in memory until {@link #store()} writes them to the {@link PreferenceStore}.
 */
public class UserSettings {
  /**
   * Where the settings of players are stored. It is the node of the package this class lived in
   * until 2.3.0; a fixed path keeps existing settings when the class moves.
   */
  private static final String PREFERENCES_NODE = "/micropolisj/gui";

  private final PreferenceStore preferences;
  private final RecentCityList recentCities;
  private final FoundSecretList foundSecrets;

  @Getter @Setter private GameOptions options;

  @Getter @Setter private @Nullable WindowBounds windowBounds;

  UserSettings(PreferenceStore preferences) {
    this.preferences = preferences;
    this.options = StoredOptions.read(preferences);
    this.windowBounds = WindowBounds.loadFrom(preferences).orElse(null);
    this.recentCities = RecentCityList.read(preferences);
    this.foundSecrets = FoundSecretList.read(preferences);
  }

  /** Loads the settings from the user preference node. */
  public static UserSettings load() {
    return new UserSettings(new JavaPreferenceStore(Preferences.userRoot().node(PREFERENCES_NODE)));
  }

  /**
   * Makes the chosen language the default locale. Must be called before the first window class is
   * loaded, because the resource bundles are read at that time.
   */
  public void applyLanguage() {
    Locale.setDefault(locale(Locale.getDefault()));
  }

  /**
   * Scales the user interface. Must be called before the first use of AWT.
   *
   * @return the zoom the look and feel has to add, see {@code InterfaceLook#zoom}
   */
  public float applyUiScale() {
    return DisplayScaling.system().apply(options.uiScale());
  }

  Locale locale(Locale system) {
    Locale chosen = Locale.forLanguageTag(options.language());
    boolean sameLanguage = chosen.getLanguage().equals(system.getLanguage());
    boolean sameCountry =
        chosen.getCountry().isEmpty() || chosen.getCountry().equals(system.getCountry());
    if (options.language().isEmpty() || (sameLanguage && sameCountry)) {
      return system;
    }
    return chosen;
  }

  /** Persists the current settings to the store. */
  public void store() {
    if (windowBounds != null) {
      windowBounds.saveTo(preferences);
    }
    StoredOptions.write(preferences, options);
    recentCities.write(preferences);
    foundSecrets.write(preferences);
    preferences.flush();
  }

  /** Recently used city file paths, most recent first. Unmodifiable. */
  public List<String> getRecentCities() {
    return recentCities.paths();
  }

  /** Stores the difficulty as the preselection for the next city. */
  public void rememberDifficulty(int difficulty) {
    setOptions(options.withDifficultyAndZoom(difficulty, options.zoom()));
    store();
  }

  /** Names of the secrets found so far. Unmodifiable. */
  public Set<String> getFoundSecrets() {
    return foundSecrets.names();
  }

  /**
   * Keeps a found secret and stores it at once, so that it is never lost.
   *
   * @return whether it is new
   */
  public boolean rememberSecret(String name) {
    boolean added = foundSecrets.add(name);
    if (added) {
      store();
    }
    return added;
  }

  public void addRecentCity(String path) {
    recentCities.add(path);
  }

  public void removeRecentCity(String path) {
    recentCities.remove(path);
  }

  public void clearRecentCities() {
    recentCities.clear();
  }
}

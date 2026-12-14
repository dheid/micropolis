package micropolisj.gui.setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.prefs.Preferences;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gui.platform.DisplayScaling;
import micropolisj.gui.platform.InterfaceTheme;
import micropolisj.gui.render.InterpolationMode;
import org.jspecify.annotations.Nullable;

/**
 * Persistent user settings: the {@link GameOptions}, the window bounds and the recent cities.
 *
 * <p>Changes are kept in memory until {@link #store()} writes them to the {@link PreferenceStore}.
 */
public class UserSettings {
  /**
   * Where the settings of players are stored. It is the node of the package this class lived in
   * until 2.3.0; a fixed path keeps existing settings when the class moves.
   */
  private static final String PREFERENCES_NODE = "/micropolisj/gui";

  private static final int MAX_RECENT_CITIES = 10;

  private static final String ZOOM_KEY = "zoom";
  private static final String DIFFICULTY_KEY = "difficulty";
  private static final String SOUND_KEY = "sound";
  // written by versions up to 2.x, still read so that muted players stay muted
  private static final String LEGACY_SOUND_KEY = "enable_sounds";
  private static final String LANGUAGE_KEY = "language";
  private static final String INTERPOLATION_KEY = "interpolation_mode";
  private static final String REDUCED_MOTION_KEY = "reduced_motion";
  private static final String UI_SCALE_KEY = "ui_scale";
  private static final String AUTOSAVE_KEY = "autosave";
  private static final String THEME_KEY = "theme";
  private static final String WHEEL_KEY = "wheel";
  private static final String RECENT_COUNT_KEY = "recent.cities.count";
  private static final String RECENT_CITY_KEY_PREFIX = "recent.city.";

  private final PreferenceStore store;
  private final List<String> recentCities = new ArrayList<>();

  @Getter @Setter private GameOptions options;

  @Getter @Setter private @Nullable WindowBounds windowBounds;

  UserSettings(PreferenceStore store) {
    this.store = store;
    this.options = readOptions();
    this.windowBounds = WindowBounds.loadFrom(store).orElse(null);
    readRecentCities();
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

  private GameOptions readOptions() {
    GameOptions defaults = GameOptions.defaults();
    return new GameOptions(
        store.getBoolean(SOUND_KEY, store.getBoolean(LEGACY_SOUND_KEY, defaults.sound())),
        store.getInt(DIFFICULTY_KEY, defaults.difficulty()),
        store.get(LANGUAGE_KEY, defaults.language()),
        store.getInt(ZOOM_KEY, defaults.zoom()),
        readInterpolationMode(defaults.interpolation()),
        store.getBoolean(REDUCED_MOTION_KEY, defaults.reducedMotion()),
        store.getInt(UI_SCALE_KEY, defaults.uiScale()),
        store.getBoolean(AUTOSAVE_KEY, defaults.autosave()),
        readTheme(defaults.theme()),
        readWheelMode(defaults.wheel()));
  }

  private InterpolationMode readInterpolationMode(InterpolationMode fallback) {
    try {
      return InterpolationMode.valueOf(store.get(INTERPOLATION_KEY, fallback.name()));
    } catch (IllegalArgumentException e) {
      return fallback;
    }
  }

  private InterfaceTheme readTheme(InterfaceTheme fallback) {
    try {
      return InterfaceTheme.valueOf(store.get(THEME_KEY, fallback.name()));
    } catch (IllegalArgumentException e) {
      return fallback;
    }
  }

  private WheelMode readWheelMode(WheelMode fallback) {
    try {
      return WheelMode.valueOf(store.get(WHEEL_KEY, fallback.name()));
    } catch (IllegalArgumentException e) {
      return fallback;
    }
  }

  private void readRecentCities() {
    int count = Math.min(store.getInt(RECENT_COUNT_KEY, 0), MAX_RECENT_CITIES);
    for (int i = 0; i < count; i++) {
      String path = store.get(RECENT_CITY_KEY_PREFIX + i, "");
      if (!path.isEmpty()) {
        recentCities.add(path);
      }
    }
  }

  /** Persists the current settings to the store. */
  public void store() {
    if (windowBounds != null) {
      windowBounds.saveTo(store);
    }
    storeOptions();
    storeRecentCities();
    store.flush();
  }

  private void storeOptions() {
    store.putBoolean(SOUND_KEY, options.sound());
    store.putInt(DIFFICULTY_KEY, options.difficulty());
    store.putInt(ZOOM_KEY, options.zoom());
    store.put(INTERPOLATION_KEY, options.interpolation().name());
    store.putBoolean(REDUCED_MOTION_KEY, options.reducedMotion());
    store.putInt(UI_SCALE_KEY, options.uiScale());
    store.putBoolean(AUTOSAVE_KEY, options.autosave());
    store.put(THEME_KEY, options.theme().name());
    store.put(WHEEL_KEY, options.wheel().name());
    if (options.language().isEmpty()) {
      store.remove(LANGUAGE_KEY);
    } else {
      store.put(LANGUAGE_KEY, options.language());
    }
  }

  private void storeRecentCities() {
    store.putInt(RECENT_COUNT_KEY, recentCities.size());
    for (int i = 0; i < MAX_RECENT_CITIES; i++) {
      if (i < recentCities.size()) {
        store.put(RECENT_CITY_KEY_PREFIX + i, recentCities.get(i));
      } else {
        store.remove(RECENT_CITY_KEY_PREFIX + i);
      }
    }
  }

  /** Recently used city file paths, most recent first. Unmodifiable. */
  public List<String> getRecentCities() {
    return Collections.unmodifiableList(recentCities);
  }

  /** Stores the difficulty as the preselection for the next city. */
  public void rememberDifficulty(int difficulty) {
    setOptions(options.withDifficultyAndZoom(difficulty, options.zoom()));
    store();
  }

  public void addRecentCity(String path) {
    recentCities.remove(path);
    recentCities.add(0, path);
    if (recentCities.size() > MAX_RECENT_CITIES) {
      recentCities.remove(MAX_RECENT_CITIES);
    }
  }

  public void removeRecentCity(String path) {
    recentCities.remove(path);
  }

  public void clearRecentCities() {
    recentCities.clear();
  }
}

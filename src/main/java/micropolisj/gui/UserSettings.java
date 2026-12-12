package micropolisj.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import micropolisj.engine.GameLevel;

/**
 * Persistent user settings: window bounds, zoom, difficulty, sound, language, interpolation mode
 * and recent cities.
 *
 * <p>Values are loaded from and stored to a {@link PreferenceStore} (by default the {@link
 * java.util.prefs.Preferences} backing store). The store is injected so the settings can be tested
 * without touching the real preference backing store.
 */
public class UserSettings {
  private static final int MAX_RECENT_CITIES = 10;

  private static final int DEFAULT_ZOOM = 16;
  private static final int DEFAULT_DIFFICULTY = GameLevel.MIN_LEVEL;
  private static final boolean DEFAULT_SOUND = true;
  private static final String DEFAULT_LANGUAGE = Locale.getDefault().getLanguage();
  private static final InterpolationMode DEFAULT_INTERPOLATION = InterpolationMode.BILINEAR;

  private static final String ZOOM_KEY = "zoom";
  private static final String DIFFICULTY_KEY = "difficulty";
  private static final String SOUND_KEY = "sound";
  private static final String LANGUAGE_KEY = "language";
  private static final String INTERPOLATION_KEY = "interpolation_mode";
  private static final String RECENT_COUNT_KEY = "recent.cities.count";
  private static final String RECENT_CITY_KEY_PREFIX = "recent.city.";

  private final PreferenceStore store;
  private WindowBounds windowBounds;
  private int zoom;
  private int difficulty;
  private boolean sound;
  private String language;
  private InterpolationMode interpolationMode;
  private final List<String> recentCities = new ArrayList<>();

  public UserSettings(PreferenceStore store) {
    this.store = store;
    loadFromStore();
  }

  /** Loads the default settings from the user preference node. */
  public static UserSettings load() {
    return new UserSettings(
        new PreferencesStore(java.util.prefs.Preferences.userNodeForPackage(UserSettings.class)));
  }

  private void loadFromStore() {
    windowBounds = WindowBounds.loadFrom(store).orElse(null);
    zoom = store.getInt(ZOOM_KEY, DEFAULT_ZOOM);
    difficulty = clampDifficulty(store.getInt(DIFFICULTY_KEY, DEFAULT_DIFFICULTY));
    sound = store.getBoolean(SOUND_KEY, DEFAULT_SOUND);
    language = store.get(LANGUAGE_KEY, DEFAULT_LANGUAGE);
    interpolationMode = readInterpolationMode();
    int count = Math.max(0, Math.min(store.getInt(RECENT_COUNT_KEY, 0), MAX_RECENT_CITIES));
    for (int i = 0; i < count; i++) {
      String path = store.get(RECENT_CITY_KEY_PREFIX + i, null);
      if (path != null && !path.isEmpty()) {
        recentCities.add(path);
      }
    }
  }

  /** Persists the current settings to the store. */
  public void store() {
    if (windowBounds != null) {
      windowBounds.saveTo(store);
    } else {
      WindowBounds.clear(store);
    }
    store.putInt(ZOOM_KEY, zoom);
    store.putInt(DIFFICULTY_KEY, difficulty);
    store.putBoolean(SOUND_KEY, sound);
    store.put(LANGUAGE_KEY, language);
    store.put(INTERPOLATION_KEY, interpolationMode.name());
    store.putInt(RECENT_COUNT_KEY, recentCities.size());
    for (int i = 0; i < recentCities.size(); i++) {
      store.put(RECENT_CITY_KEY_PREFIX + i, recentCities.get(i));
    }
    // Remove any stale entries beyond the current count.
    int count = store.getInt(RECENT_COUNT_KEY, 0);
    for (int i = count; i < MAX_RECENT_CITIES; i++) {
      store.remove(RECENT_CITY_KEY_PREFIX + i);
    }
    store.flush();
  }

  /** Resets every setting to its default value (in memory; call {@link #store()} to persist). */
  public void resetToDefaults() {
    windowBounds = null;
    zoom = DEFAULT_ZOOM;
    difficulty = DEFAULT_DIFFICULTY;
    sound = DEFAULT_SOUND;
    language = DEFAULT_LANGUAGE;
    interpolationMode = DEFAULT_INTERPOLATION;
    recentCities.clear();
  }

  WindowBounds getWindowBounds() {
    return windowBounds;
  }

  void setWindowBounds(WindowBounds windowBounds) {
    this.windowBounds = windowBounds;
  }

  public int getZoom() {
    return zoom;
  }

  public void setZoom(int zoom) {
    this.zoom = clampZoom(zoom);
  }

  public int getDifficulty() {
    return difficulty;
  }

  public void setDifficulty(int difficulty) {
    this.difficulty = clampDifficulty(difficulty);
  }

  public boolean isSound() {
    return sound;
  }

  public void setSound(boolean sound) {
    this.sound = sound;
  }

  public String getLanguage() {
    return language;
  }

  public void setLanguage(String language) {
    this.language = language == null ? DEFAULT_LANGUAGE : language;
  }

  public InterpolationMode getInterpolationMode() {
    return interpolationMode;
  }

  public void setInterpolationMode(InterpolationMode interpolationMode) {
    this.interpolationMode = interpolationMode == null ? DEFAULT_INTERPOLATION : interpolationMode;
  }

  /** Recently opened city file paths, most recent first. Unmodifiable. */
  public List<String> getRecentCities() {
    return Collections.unmodifiableList(recentCities);
  }

  /** Clears the list of recent cities (in memory; call {@link #store()} to persist). */
  public void clearRecentCities() {
    recentCities.clear();
  }

  /**
   * Records a city file as recently used, keeping the list ordered most-recent-first and bounded in
   * size.
   */
  public void addRecentCity(String path) {
    if (path == null || path.isEmpty()) {
      return;
    }
    recentCities.remove(path);
    recentCities.add(0, path);
    while (recentCities.size() > MAX_RECENT_CITIES) {
      recentCities.remove(recentCities.size() - 1);
    }
  }

  private InterpolationMode readInterpolationMode() {
    try {
      return InterpolationMode.valueOf(store.get(INTERPOLATION_KEY, DEFAULT_INTERPOLATION.name()));
    } catch (IllegalArgumentException e) {
      return DEFAULT_INTERPOLATION;
    }
  }

  private static int clampZoom(int zoom) {
    if (zoom < 8) {
      return 8;
    }
    if (zoom > 32) {
      return 32;
    }
    return zoom;
  }

  private static int clampDifficulty(int difficulty) {
    if (difficulty < GameLevel.MIN_LEVEL) {
      return GameLevel.MIN_LEVEL;
    }
    if (difficulty > GameLevel.MAX_LEVEL) {
      return GameLevel.MAX_LEVEL;
    }
    return difficulty;
  }
}

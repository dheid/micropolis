package micropolisj.presentation.client.setting;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/**
 * Persistent user settings: the {@link GameOptions}, the window bounds, the recent cities, the
 * found secrets and the read hints.
 *
 * <p>Changes are kept in memory until {@link #store()} writes them to the {@link PreferenceStore}.
 */
public class UserSettings {
  private final PreferenceStore preferences;
  private final RecentCityList recentCities;
  private final FoundSecretList foundSecrets;
  private final StoredNames seenHints;

  /** The lessons the player is done with, stored as soon as one is. */
  @Getter private final LessonList lessons;

  // the language "System" returns to, after the player chose another and the default changed
  private final Locale systemLocale = Locale.getDefault();

  @Getter @Setter private GameOptions options;

  @Getter @Setter private @Nullable WindowBounds windowBounds;

  public UserSettings(PreferenceStore preferences) {
    this.preferences = preferences;
    this.options = StoredOptions.read(preferences);
    this.windowBounds = WindowBounds.loadFrom(preferences).orElse(null);
    this.recentCities = RecentCityList.read(preferences);
    this.foundSecrets = FoundSecretList.read(preferences);
    this.seenHints = StoredNames.read(preferences, "hints.seen");
    this.lessons = new LessonList(preferences);
  }

  /**
   * Makes the chosen language the default locale, or the language the system had when these
   * settings were made if none is chosen. The texts follow at once, because they are looked up in
   * the default locale each time ({@code LocalizedBundle}).
   */
  public void applyLanguage() {
    Locale.setDefault(locale(systemLocale));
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
    seenHints.write(preferences);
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

  /** Names of the hints the player has read. Unmodifiable. */
  public Set<String> getSeenHints() {
    return seenHints.names();
  }

  /** Keeps a read hint and stores it at once, so that it does not come again. */
  public void rememberHint(String name) {
    if (seenHints.add(name)) {
      store();
    }
  }

  /** Forgets the read hints, so that they come again, from the next {@link #store()} on. */
  public void forgetHints() {
    seenHints.clear();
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

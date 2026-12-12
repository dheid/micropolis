package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Rectangle;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class UserSettingsTest {

  static {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static PreferenceStore storeWith(String... alternatingKeyValue) {
    FakePreferenceStore store = new FakePreferenceStore();
    for (int i = 0; i + 1 < alternatingKeyValue.length; i += 2) {
      store.put(alternatingKeyValue[i], alternatingKeyValue[i + 1]);
    }
    return store;
  }

  @Test
  void emptyStoreYieldsDefaults() {
    UserSettings settings = new UserSettings(new FakePreferenceStore());

    assertThat(settings.getZoom()).isEqualTo(16);
    assertThat(settings.getDifficulty()).isEqualTo(0);
    assertThat(settings.isSound()).isTrue();
    assertThat(settings.getLanguage()).isEqualTo(Locale.getDefault().getLanguage());
    assertThat(settings.getWindowBounds()).isNull();
    assertThat(settings.getRecentCities()).isEmpty();
  }

  @Test
  void storedValuesSurviveRoundTrip() {
    PreferenceStore store =
        storeWith(
            "zoom", "24",
            "difficulty", "2",
            "sound", "false",
            "language", "de",
            "window.x", "100",
            "window.y", "200",
            "window.width", "900",
            "window.height", "700",
            "recent.cities.count", "2",
            "recent.city.0", "a.cty",
            "recent.city.1", "b.cty");

    UserSettings first = new UserSettings(store);
    assertThat(first.getZoom()).isEqualTo(24);
    assertThat(first.getDifficulty()).isEqualTo(2);
    assertThat(first.isSound()).isFalse();
    assertThat(first.getLanguage()).isEqualTo("de");
    assertThat(first.getWindowBounds()).isEqualTo(new Rectangle(100, 200, 900, 700));
    assertThat(first.getRecentCities()).containsExactly("a.cty", "b.cty");

    UserSettings second = new UserSettings(store);
    assertThat(second.getZoom()).isEqualTo(24);
    assertThat(second.getDifficulty()).isEqualTo(2);
    assertThat(second.isSound()).isFalse();
    assertThat(second.getLanguage()).isEqualTo("de");
    assertThat(second.getWindowBounds()).isEqualTo(new Rectangle(100, 200, 900, 700));
    assertThat(second.getRecentCities()).containsExactly("a.cty", "b.cty");
  }

  @Test
  void storeWritesAllKeys() {
    FakePreferenceStore store = new FakePreferenceStore();
    UserSettings settings = new UserSettings(store);
    settings.setZoom(32);
    settings.setDifficulty(1);
    settings.setSound(false);
    settings.setLanguage("fr");
    settings.setWindowBounds(new Rectangle(10, 20, 800, 600));
    settings.addRecentCity("city1.cty");
    settings.addRecentCity("city2.cty");
    settings.store();

    assertThat(settings.getZoom()).isEqualTo(32);
    assertThat(store.getInt("zoom", -1)).isEqualTo(32);
    assertThat(store.getInt("difficulty", -1)).isEqualTo(1);
    assertThat(store.getBoolean("sound", true)).isFalse();
    assertThat(store.get("language", null)).isEqualTo("fr");
    assertThat(store.getInt("recent.cities.count", -1)).isEqualTo(2);
    assertThat(store.get("recent.city.0", null)).isEqualTo("city2.cty");
    assertThat(store.get("recent.city.1", null)).isEqualTo("city1.cty");
  }

  @Test
  void resetToDefaultsClearsEverything() {
    FakePreferenceStore store = new FakePreferenceStore();
    store.put("zoom", "32");
    store.put("difficulty", "2");
    store.put("sound", "false");
    store.put("language", "sv");
    UserSettings settings = new UserSettings(store);

    settings.resetToDefaults();

    assertThat(settings.getZoom()).isEqualTo(16);
    assertThat(settings.getDifficulty()).isEqualTo(0);
    assertThat(settings.isSound()).isTrue();
    assertThat(settings.getLanguage()).isEqualTo(Locale.getDefault().getLanguage());
    assertThat(settings.getWindowBounds()).isNull();
    assertThat(settings.getRecentCities()).isEmpty();
  }

  @Test
  void addRecentCityKeepsMostRecentFirstAndDeduplicates() {
    FakePreferenceStore store = new FakePreferenceStore();
    UserSettings settings = new UserSettings(store);

    settings.addRecentCity("a.cty");
    settings.addRecentCity("b.cty");
    settings.addRecentCity("a.cty");

    List<String> recent = settings.getRecentCities();
    assertThat(recent).containsExactly("a.cty", "b.cty");
  }

  @Test
  void addRecentCityIsBoundedToMax() {
    FakePreferenceStore store = new FakePreferenceStore();
    UserSettings settings = new UserSettings(store);

    for (int i = 0; i < 12; i++) {
      settings.addRecentCity("city" + i + ".cty");
    }

    List<String> recent = settings.getRecentCities();
    assertThat(recent).hasSize(10);
    assertThat(recent.get(0)).isEqualTo("city11.cty");
  }

  @Test
  void zoomIsClampedToValidRange() {
    FakePreferenceStore store = new FakePreferenceStore();
    UserSettings settings = new UserSettings(store);

    settings.setZoom(4);
    assertThat(settings.getZoom()).isEqualTo(8);
    settings.setZoom(40);
    assertThat(settings.getZoom()).isEqualTo(32);
    settings.setZoom(16);
    assertThat(settings.getZoom()).isEqualTo(16);
  }

  @Test
  void difficultyIsClampedToValidRange() {
    FakePreferenceStore store = new FakePreferenceStore();
    UserSettings settings = new UserSettings(store);

    settings.setDifficulty(-1);
    assertThat(settings.getDifficulty()).isEqualTo(0);
    settings.setDifficulty(9);
    assertThat(settings.getDifficulty()).isEqualTo(2);
    settings.setDifficulty(1);
    assertThat(settings.getDifficulty()).isEqualTo(1);
  }
}

package micropolisj.presentation.views.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import org.junit.jupiter.api.Test;

class SettingsCleanupTest {

  @Test
  void clearingWindowBoundsRemovesTheStoredOnes() {
    FakePreferenceStore store = new FakePreferenceStore();
    new WindowBounds(1, 2, 800, 600, /* maximized= */ true).saveTo(store);

    WindowBounds.clear(store);

    assertThat(WindowBounds.loadFrom(store)).isEmpty();
  }

  @Test
  void clearingRecentCitiesEmptiesTheList() {
    UserSettings settings = new UserSettings(new FakePreferenceStore());
    settings.addRecentCity("a.cty");

    settings.clearRecentCities();

    assertThat(settings.getRecentCities()).isEmpty();
  }

  @Test
  void withoutAChosenLanguageTheDefaultLocaleStays() {
    Locale before = Locale.getDefault();

    new UserSettings(new FakePreferenceStore()).applyLanguage();

    assertThat(Locale.getDefault()).isEqualTo(before);
  }
}

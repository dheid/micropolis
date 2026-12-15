package micropolisj.presentation.views.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import org.junit.jupiter.api.Test;

/** The recently used cities in the settings. */
class RecentCitiesSettingTest {
  private static final String FIRST = "a.cty";
  private static final String SECOND = "b.cty";

  private final FakePreferenceStore store = new FakePreferenceStore();

  private UserSettings reloaded(UserSettings settings) {
    settings.store();
    return new UserSettings(store);
  }

  @Test
  void listsTheMostRecentCityFirstWithoutDuplicates() {
    UserSettings settings = new UserSettings(store);

    List.of(FIRST, SECOND, FIRST).forEach(settings::addRecentCity);

    assertThat(reloaded(settings).getRecentCities()).containsExactly(FIRST, SECOND);
  }

  @Test
  void keepsAtMostTenRecentCities() {
    UserSettings settings = new UserSettings(store);

    IntStream.range(0, 12).forEach(i -> settings.addRecentCity(i + ".cty"));

    assertThat(settings.getRecentCities()).hasSize(10).startsWith("11.cty");
  }

  @Test
  void forgetsARemovedCity() {
    UserSettings settings = new UserSettings(store);
    List.of(FIRST, SECOND).forEach(settings::addRecentCity);
    settings.store();

    settings.removeRecentCity(FIRST);

    assertThat(reloaded(settings).getRecentCities()).containsExactly(SECOND);
  }
}

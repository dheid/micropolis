package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecentCitiesTest {
  private static final String CITY = "a.cty";
  private static final String CHANGE = "changed";
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());
  private final List<String> changes = new ArrayList<>();
  private final RecentCities recent = new RecentCities(settings, () -> changes.add(CHANGE));

  @Test
  void rememberingACityAddsItToTheSettings() {
    recent.remember(CITY);

    assertThat(settings.getRecentCities()).containsExactly(CITY);
  }

  @Test
  void rememberingACityReportsTheChange() {
    recent.remember(CITY);

    assertThat(changes).containsExactly(CHANGE);
  }

  @Test
  void forgettingACityRemovesItFromTheSettings() {
    recent.remember(CITY);
    recent.forget(CITY);

    assertThat(settings.getRecentCities()).isEmpty();
  }

  @Test
  void forgettingACityReportsTheChange() {
    recent.forget(CITY);

    assertThat(changes).containsExactly(CHANGE);
  }

  @Test
  void clearingTheCitiesEmptiesTheSettings() {
    recent.remember(CITY);
    recent.clear();

    assertThat(settings.getRecentCities()).isEmpty();
  }

  @Test
  void clearingTheCitiesReportsTheChange() {
    recent.clear();

    assertThat(changes).containsExactly(CHANGE);
  }
}

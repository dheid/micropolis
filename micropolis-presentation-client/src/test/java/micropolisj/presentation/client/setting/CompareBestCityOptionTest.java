package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The option that compares the city being played with the best one. */
class CompareBestCityOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void isOnByDefault() {
    assertThat(GameOptions.defaults().compareWithBestCity()).isTrue();
  }

  @Test
  void survivesARestart() {
    UserSettings settings = new UserSettings(store);
    settings.setOptions(settings.getOptions().withCompareWithBestCity(false));
    settings.store();

    assertThat(new UserSettings(store).getOptions().compareWithBestCity()).isFalse();
  }
}

package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The option that shows the progress to the next city class. */
class CityClassProgressOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void isOffByDefault() {
    assertThat(GameOptions.defaults().cityClassProgress()).isFalse();
  }

  @Test
  void survivesARestart() {
    UserSettings settings = new UserSettings(store);
    settings.setOptions(settings.getOptions().withCityClassProgress(true));
    settings.store();

    assertThat(new UserSettings(store).getOptions().cityClassProgress()).isTrue();
  }
}

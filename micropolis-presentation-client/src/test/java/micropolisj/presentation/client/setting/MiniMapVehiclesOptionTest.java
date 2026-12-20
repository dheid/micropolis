package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The option that marks vehicles and moving disasters on the small map. */
class MiniMapVehiclesOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void isOffByDefault() {
    assertThat(GameOptions.defaults().miniMapVehicles()).isFalse();
  }

  @Test
  void survivesARestart() {
    UserSettings settings = new UserSettings(store);
    settings.setOptions(settings.getOptions().withMiniMapVehicles(true));
    settings.store();

    assertThat(new UserSettings(store).getOptions().miniMapVehicles()).isTrue();
  }
}

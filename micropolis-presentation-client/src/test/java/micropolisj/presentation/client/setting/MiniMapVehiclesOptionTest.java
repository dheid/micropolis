package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The option that marks vehicles and moving disasters on the small map. */
class MiniMapVehiclesOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void isOnByDefault() {
    assertThat(GameOptions.defaults().miniMapVehicles()).isTrue();
  }

  @Test
  void survivesARestart() {
    UserSettings settings = new UserSettings(store);
    settings.setOptions(settings.getOptions().withMiniMapVehicles(false));
    settings.store();

    assertThat(new UserSettings(store).getOptions().miniMapVehicles()).isFalse();
  }
}

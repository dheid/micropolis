package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class NewCityModeOptionTest {
  private final FakePreferenceStore preferences = new FakePreferenceStore();

  @Test
  void startsNewCitiesInTheModernMode() {
    assertThat(GameOptions.defaults().newCityMode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void startsNewCitiesInTheModernModeWithoutAStoredMode() {
    assertThat(StoredOptions.read(preferences).newCityMode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void keepsTheChosenClassicMode() {
    StoredOptions.write(preferences, GameOptions.defaults().withNewCityMode(GameMode.CLASSIC));

    assertThat(StoredOptions.read(preferences).newCityMode()).isEqualTo(GameMode.CLASSIC);
  }

  @Test
  void readsAnUnknownModeAsModern() {
    preferences.store("new_city_mode", "FUTURE");

    assertThat(StoredOptions.read(preferences).newCityMode()).isEqualTo(GameMode.MODERN);
  }
}

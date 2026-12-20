package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class NewCityModeOptionTest {
  private final FakePreferenceStore preferences = new FakePreferenceStore();

  @Test
  void startsNewCitiesInTheClassicMode() {
    assertThat(GameOptions.defaults().newCityMode()).isEqualTo(GameMode.CLASSIC);
  }

  @Test
  void keepsTheChosenMode() {
    StoredOptions.write(preferences, GameOptions.defaults().withNewCityMode(GameMode.MODERN));

    assertThat(StoredOptions.read(preferences).newCityMode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void readsAnUnknownModeAsClassic() {
    preferences.store("new_city_mode", "FUTURE");

    assertThat(StoredOptions.read(preferences).newCityMode()).isEqualTo(GameMode.CLASSIC);
  }
}

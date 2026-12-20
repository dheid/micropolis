package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The option that tells when the game saves battery. */
class BatterySaverOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void savesOnBatteryByDefault() {
    assertThat(GameOptions.defaults().batterySaver()).isEqualTo(BatterySaver.ON_BATTERY);
  }

  @Test
  void readsTheStoredChoice() {
    store.store("battery_saver", "ALWAYS");

    assertThat(new UserSettings(store).getOptions().batterySaver()).isEqualTo(BatterySaver.ALWAYS);
  }

  @Test
  void keepsTheDefaultForAnUnknownStoredChoice() {
    store.store("battery_saver", "SOMETIMES");

    assertThat(new UserSettings(store).getOptions().batterySaver())
        .isEqualTo(BatterySaver.ON_BATTERY);
  }

  @Test
  void writesTheChoiceUnderItsOwnKey() {
    UserSettings settings = new UserSettings(store);
    settings.setOptions(settings.getOptions().withBatterySaver(BatterySaver.OFF));
    settings.store();

    assertThat(store.get("battery_saver", "")).isEqualTo("OFF");
  }
}

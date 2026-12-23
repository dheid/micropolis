package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Whether the hints are on, and which the player has read. */
class HintSettingsTest {
  private static final String READ = "BROWNOUT";

  private final FakePreferenceStore preferences = new FakePreferenceStore();

  private void playBefore() {
    UserSettings before = new UserSettings(preferences);
    before.addRecentCity("town.cty");
    before.store();
  }

  @Test
  void switchesTheHintsOnForAPlayerWithoutARecentCity() {
    assertThat(new UserSettings(preferences).getOptions().hints()).isTrue();
  }

  @Test
  void leavesTheHintsOffForAPlayerWithARecentCity() {
    RecentCityList recent = RecentCityList.read(preferences);
    recent.add("town.cty");
    recent.write(preferences);

    assertThat(new UserSettings(preferences).getOptions().hints()).isFalse();
  }

  @Test
  void keepsTheChoiceOfAPlayerWhoHasSavedACitySince() {
    playBefore();

    assertThat(new UserSettings(preferences).getOptions().hints()).isTrue();
  }

  @Test
  void keepsTheReadHintsAfterARestart() {
    new UserSettings(preferences).rememberHint(READ);

    assertThat(new UserSettings(preferences).getSeenHints()).containsExactly(READ);
  }

  @Test
  void showsTheHintsAgainOnceThePlayerSavesThat() {
    UserSettings settings = new UserSettings(preferences);
    settings.rememberHint(READ);
    SettingsActions actions =
        new SettingsActions(settings, new RecordingSettingsSurface(0, 16), () -> {});

    actions.apply(new SettingsChoice(settings.getOptions(), /* showHintsAgain= */ true));

    assertThat(new UserSettings(preferences).getSeenHints()).isEmpty();
  }

  @Test
  void keepsTheReadHintsWhenThePlayerSavesOtherSettings() {
    UserSettings settings = new UserSettings(preferences);
    settings.rememberHint(READ);
    SettingsActions actions =
        new SettingsActions(settings, new RecordingSettingsSurface(0, 16), () -> {});

    actions.apply(new SettingsChoice(settings.getOptions(), /* showHintsAgain= */ false));

    assertThat(settings.getSeenHints()).containsExactly(READ);
  }
}

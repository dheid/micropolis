package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Choosing another language while the game runs, and going back to the one of the system. */
class LanguageSwitchTest {
  private static final Locale SYSTEM = Locale.US;
  private static final Locale GERMAN = Locale.GERMAN;

  private final Locale before = Locale.getDefault();
  private UserSettings settings;
  private SettingsActions actions;

  @BeforeEach
  void startOnTheSystemLanguage() {
    Locale.setDefault(SYSTEM);
    // the settings remember the language of the system when they are made
    settings = new UserSettings(new FakePreferenceStore());
    actions = new SettingsActions(settings, new RecordingSettingsSurface(2, 32), () -> {});
  }

  @AfterEach
  void restoreTheLocale() {
    Locale.setDefault(before);
  }

  @Test
  void applyingTheSettingsSwitchesTheDefaultLocale() {
    actions.apply(actions.currentOptions().withLanguage("de"));

    assertThat(Locale.getDefault()).isEqualTo(GERMAN);
  }

  @Test
  void theSystemChoiceReturnsToTheLanguageOfTheSystem() {
    actions.apply(actions.currentOptions().withLanguage("de"));

    actions.apply(actions.currentOptions().withLanguage(""));

    assertThat(Locale.getDefault()).isEqualTo(SYSTEM);
  }

  @Test
  void theLanguageIsInEffectWhenTheListenerLearnsOfTheChange() {
    SettingsActions seen =
        new SettingsActions(
            settings,
            new RecordingSettingsSurface(2, 32),
            () -> assertThat(Locale.getDefault()).isEqualTo(GERMAN));

    seen.apply(seen.currentOptions().withLanguage("de"));

    assertThat(Locale.getDefault()).isEqualTo(GERMAN);
  }
}
